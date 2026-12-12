"""Step 1 of 2: downloads everything the Mandarin recordings need. Needs the internet.

    python tools/download_models.py [folder]     default: models/ in the project (ignored by git)

Each download is timed. Anything already in the folder is skipped, so it is safe to run again.
"""
import os
import pathlib
import shutil
import sys
import time
import urllib.request
import zipfile

PRIMETTS = "https://huggingface.co/Luigi/PrimeTTS/resolve/main/"
PRIMETTS_FILES = [
    "scripts/frontend_bopomofo.py",
    "scripts/text_norm.py",
    "v21_mbistft_16k/primetts_v21_3voice.onnx",
]
G2PW_ZIP = "https://huggingface.co/YC-Chen/g2pW/resolve/main/G2PWModel-v2-onnx.zip"

ROOT = pathlib.Path(__file__).resolve().parent.parent
folder = pathlib.Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else ROOT / "models"
folder.mkdir(parents=True, exist_ok=True)


def say(text):
    print(text, flush=True)


def step(name, done, action):
    if done:
        return say(f"skip  {name} (already there)")
    say(f"start {name}")
    began = time.time()
    action()
    say(f"done  {name} in {time.time() - began:.0f} s")


def fetch(url, target):
    part = target.with_name(target.name + ".part")  # a broken download never looks finished
    with urllib.request.urlopen(url, timeout=60) as response, open(part, "wb") as out:
        total = int(response.headers.get("Content-Length") or 0)
        got, shown = 0, time.time()
        while chunk := response.read(1 << 20):
            out.write(chunk)
            got += len(chunk)
            if time.time() - shown > 5:
                shown = time.time()
                say(f"      {got / 1e6:.0f} of {total / 1e6:.0f} MB")
    part.replace(target)


def g2pw():
    archive = folder / "g2pw.zip"
    fetch(G2PW_ZIP, archive)
    with zipfile.ZipFile(archive) as z:
        top = z.namelist()[0].split("/")[0]
        z.extractall(folder / "unpacked")
    shutil.move(str(folder / "unpacked" / top), str(folder / "G2PWModel"))
    shutil.rmtree(folder / "unpacked")
    archive.unlink()


def tokenizer():
    from transformers import BertTokenizer

    BertTokenizer.from_pretrained("bert-base-chinese").save_pretrained(folder / "bert-base-chinese")


def english_words():
    import nltk

    for name in ("averaged_perceptron_tagger", "averaged_perceptron_tagger_eng", "cmudict"):
        if not nltk.download(name, download_dir=str(folder / "nltk_data"), quiet=True):
            raise SystemExit(f"Could not download {name}")


for path in PRIMETTS_FILES:
    target = folder / os.path.basename(path)
    step(target.name, target.exists(), lambda: fetch(PRIMETTS + path, target))
step("G2PW pronunciation model (about 600 MB)", (folder / "G2PWModel/version").exists(), g2pw)
step("Chinese tokenizer", (folder / "bert-base-chinese/tokenizer.json").exists(), tokenizer)
step("English pronunciation data", (folder / "nltk_data/corpora/cmudict.zip").exists(), english_words)
say("All downloads are ready.")
