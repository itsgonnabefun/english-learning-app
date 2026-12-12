"""Step 2 of 2: records the app's Mandarin sentences with PrimeTTS v2.1. Works offline.

Runs on a computer; only the finished .ogg clips go into the app.

1. ./gradlew testDebugUnitTest      writes app/build/zh_lines.txt (with clips present, that test fails until step 3)
2. python tools/download_models.py
3. python tools/make_chinese_voice.py     records new sentences only; --all records everything again

Needs: pip install -r tools/requirements.txt
"""
import hashlib
import os
import pathlib
import re
import sys
import time

import numpy as np
import onnxruntime as ort
import soundfile as sf

RATE = 16000
ROOT = pathlib.Path(__file__).resolve().parent.parent
LINES = ROOT / "app/build/zh_lines.txt"
CLIPS = ROOT / "app/src/main/assets/zh"

def spoken(line):
    """Punctuation the front end does not know becomes a pause or nothing."""
    return re.sub(r"[「」『』（）～~“”\"]", "", re.sub(r"[、：；:;]", "，", line))


def record(frontend, session, line):
    parsed = frontend.text_to_ids(spoken(line))
    unknown = [p for p in parsed["phones"] if p not in frontend.SYM2ID]
    readings = frontend._g2pw(spoken(line))[0]
    silent = [c for c, r in zip(spoken(line), readings) if "一" <= c <= "鿿" and not r]
    if unknown or silent:
        raise SystemExit(f"Cannot pronounce {unknown + silent} in: {line}")

    def blanks(values):  # the model expects 0 between all symbols
        return np.array([[0] + [v for x in values for v in (x, 0)]], dtype=np.int64)

    x = blanks(parsed["phone_ids"])
    wav = session.run(None, {
        "x": x,
        "tone": blanks(parsed["tone_ids"]),
        "lang": blanks(parsed["lang_ids"]),
        "x_lengths": np.array([x.shape[1]], dtype=np.int64),
        "sid": np.array([0], dtype=np.int64),  # voice 0 is Xinran
        "noise_scale": np.array([0.667], dtype=np.float32),
        "length_scale": np.array([1.1], dtype=np.float32),  # a little slower, for a child
    })[0].reshape(-1)

    # Trim the silence at both ends, so highlighting starts with the voice.
    loud = np.flatnonzero(np.abs(wav) > 0.02 * np.abs(wav).max())
    wav = wav[max(loud[0] - RATE // 20, 0): loud[-1] + RATE // 8]
    return wav * (0.9 / np.abs(wav).max())


def say(text):
    print(text, flush=True)


def load(model_dir):
    """Loads the models from the folder download_models.py filled. Nothing is downloaded."""
    needed = ["primetts_v21_3voice.onnx", "frontend_bopomofo.py", "text_norm.py", "G2PWModel/version",
              "bert-base-chinese/tokenizer.json", "nltk_data/corpora/cmudict.zip"]
    missing = [name for name in needed if not (model_dir / name).exists()]
    if missing:
        raise SystemExit(f"Run tools/download_models.py first. Missing: {missing}")
    os.environ["HF_HUB_OFFLINE"] = "1"
    os.environ["NLTK_DATA"] = str(model_dir / "nltk_data")
    sys.path.append(str(model_dir))
    import frontend_bopomofo as frontend  # PrimeTTS's text to phoneme step
    from g2p_en import G2p
    from g2pw import G2PWConverter

    converter = G2PWConverter(model_dir=str(model_dir / "G2PWModel"),
                              model_source=str(model_dir / "bert-base-chinese"))
    # Its default starts helper processes, which on Windows re-run this script and stall.
    converter.num_workers = 0
    frontend._g2pw, frontend._g2pen = converter, G2p()
    return frontend, ort.InferenceSession(str(model_dir / "primetts_v21_3voice.onnx"))


def main():
    folders = [a for a in sys.argv[1:] if a != "--all"]
    began = time.time()
    say("Loading models...")
    frontend, session = load(pathlib.Path(folders[0]).resolve() if folders else ROOT / "models")
    say(f"Models loaded in {time.time() - began:.0f} s")

    CLIPS.mkdir(parents=True, exist_ok=True)
    lines = LINES.read_text(encoding="utf-8").split("\n")
    kept, seconds, began = set(), 0.0, time.time()
    for number, line in enumerate(lines, 1):
        name = hashlib.sha1(line.encode("utf-8")).hexdigest()[:16] + ".ogg"
        kept.add(name)
        if "--all" in sys.argv or not (CLIPS / name).exists():
            wav = record(frontend, session, line)
            sf.write(str(CLIPS / name), wav, RATE, format="OGG", subtype="VORBIS")
        seconds += sf.info(str(CLIPS / name)).duration
        if number <= 5 or number % 20 == 0:
            say(f"{number} of {len(lines)} sentences, {time.time() - began:.0f} s so far")
    for old in CLIPS.glob("*.ogg"):
        if old.name not in kept:
            old.unlink()
    size = sum(f.stat().st_size for f in CLIPS.glob("*.ogg"))
    say(f"{len(kept)} clips, {seconds:.0f} s of speech, {size / 1e6:.1f} MB")


if __name__ == "__main__":
    main()
