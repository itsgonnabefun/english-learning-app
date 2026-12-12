# Speaking teacher ("Talk")

A voice lesson with Mimi: choose an age, choose a topic, talk. It is opened with
the **Talk** button on the home screen.

## How it fits the app

The app is Kotlin with screens built in code (no XML layouts, no Compose).

| Existing part | Used by the teacher for |
|---|---|
| `speech/Voice` | speaking, with word highlighting |
| `speech/Listener` | on-device speech recognition |
| `steps/ListeningStep` | microphone button, turn taking |
| `learn/Progress` | local progress (SharedPreferences) |
| `learn/Privacy` | when the microphone or network may be used |
| `ParentActivity` | settings and the parent summary |

New parts:

| File | Job |
|---|---|
| `TeacherActivity` | level, topic and summary screens |
| `steps/TeacherStep` | the conversation screen |
| `teacher/Teacher` | interface: replace it to change the AI |
| `teacher/OfflineTeacher` + `Coach` | teacher that runs on the tablet |
| `teacher/OnlineTeacher` | the only file that uses the network |
| `teacher/Topics` | 20 topics, 3 questions per level |
| `teacher/SafeText`, `PersonalInfo` | filters on what is said and sent |
| `server/teacher_server.py` | asks Claude for replies; holds the credentials |

## Offline and online

| | Tablet only (default) | With the online teacher |
|---|---|---|
| Speech recognition | on the tablet | on the tablet |
| English voice | PrimeTTS v2.1, made on the tablet | same |
| Mandarin voice | PrimeTTS v2.1, recorded in advance | Android system voice for newly written sentences |
| Questions | 3 per topic and level, written in advance | written by Claude as you talk, 6 / 8 / 10 turns |
| Replies | rules: grow short answers, a few grammar and pronunciation fixes, hints | free conversation |
| Network | none | text to your server, then to Anthropic |
| Cost | none | Anthropic API usage |

If the server cannot be reached, or its reply fails the safety check, the tablet
teacher takes over. The small line under the picture says which one is talking.

## Speech: what was chosen and why

- **Recognition:** Android's on-device recognizer (Android 12+), English (`en-US`).
  Audio never leaves the tablet and is never saved.
- **English voice:** PrimeTTS v2.1 (voice "Xinran") runs on the tablet with ONNX
  Runtime, one sentence at a time. On the OPPO Pad SE, 1.5 s of speech took about
  0.4 to 0.5 s to make. The app has its own Kotlin copy of PrimeTTS's English
  front end, checked against the Python one. A sentence with a word that is not
  in the dictionary is said by Android's voice instead.
- **Mandarin voice:** PrimeTTS's Chinese front end is Python only and needs a model
  of about 635 MB, so the tablet teacher's questions are recorded in advance.
  Sentences the online teacher writes use Android's Taiwanese voice (`zh-TW`).
- **Cost in size and memory:** the app is about 170 MB instead of 10 MB, and used
  about 290 MB of memory in a lesson. The model is released on leaving Talk. Only
  64-bit ARM devices are supported.

### Limits to know about

- The recognizer returns **text only**, so true pronunciation scoring is not
  possible. A slip is noticed only when the words come out as a typical mistake
  ("fank" for "thank").
- It tends to tidy up grammar and often mishears young children, so some mistakes
  go unnoticed. The teacher does not correct when it is unsure.
- The tablet teacher understands little of the meaning. Real follow-up questions
  need the online teacher.

## Install

The voice model is not in git. On the computer that builds the app, once:

    python -m pip install -r tools/requirements.txt
    python tools/download_models.py
    python tools/prepare_talk_voice.py     # 117 MB model and English dictionary

Without this the app still builds, and Talk uses Android's voice. Then:

    ./gradlew.bat installDebug

On the tablet, once:

1. Grown-ups page (gear) → allow the microphone.
2. Android Settings → check that an offline **English (US)** voice and recognition
   language, and a **Chinese (Taiwan)** voice, are downloaded.

## Online teacher setup

On a computer with Python:

    python -m pip install -r server/requirements.txt

Give it Anthropic credentials, either way:

    ant auth login              # browser sign-in to a Claude Console account
    # or: set ANTHROPIC_API_KEY=...   (PowerShell: $env:ANTHROPIC_API_KEY="...")

API use is billed to that Console account, separately from a claude.ai plan.

Choose an access code and start the server (PowerShell):

    python -c "import secrets; print(secrets.token_urlsafe(24))"
    $env:TEACHER_TOKEN="<that code>"
    python server/teacher_server.py

### Testing over USB

    adb reverse tcp:8787 tcp:8787

In the app: grown-ups page → **Online AI teacher** → address
`http://127.0.0.1:8787` and the access code.

### Everyday use

The app accepts only `https://` addresses other than the USB one. Put the server
behind something that provides HTTPS, such as `tailscale serve` or a tunnel or
reverse proxy you control. Do not expose the plain HTTP port.

### Server settings

| Variable | Default | |
|---|---|---|
| `TEACHER_TOKEN` | (required) | access code, 16+ characters |
| `TEACHER_HOST`, `TEACHER_PORT` | `127.0.0.1`, `8787` | |
| `TEACHER_MODEL` | `claude-opus-5-5` | |
| `TEACHER_DAILY_LIMIT` | `300` | most replies per day |

Requests use low effort, and for supported models Anthropic's refusal fallbacks
(a declined request may be answered by another Claude model).

**Cost:** a rough, unmeasured estimate for the default model is about US$0.01 per
reply. Check the usage page of your Console account after the first lessons.

## Privacy and safety

- No sound is recorded, saved or sent.
- Online is off until a parent enters an address and code and agrees.
- Silence, "bye", and answers that look like an address, phone number, email,
  password or school name are handled on the tablet and not sent. Her name is
  replaced with `[name]`. **These filters are simple and can miss things.**
- The server writes no conversation to disk or log. Anthropic handles the text
  under your API account's data-retention terms.
- Everything the teacher says is checked first (length, blocked subjects, no web
  addresses, no Simplified characters). A blocklist cannot catch everything, so
  listen to some online lessons yourself.
- Progress keeps counts and lesson words only, never what she said.
## How Talk connects to the internet

By default it does not. Recognition, the teacher and the voice all run on the
tablet. The app holds Android's internet permission only for the online teacher.

With the online teacher on (a parent enters an address and access code and
agrees), each turn is:

1. The tablet turns her speech into text.
2. The app sends an HTTPS `POST /turn` to **your** server, with the access code.
3. The server sends the lesson so far to Anthropic's Claude API with your
   credentials, and returns the reply.
4. The app checks the reply, then speaks it.

| Sent | Not sent |
|---|---|
| topic, its word list, level, turn number | any sound |
| what she and the teacher said in this lesson, as text | her name (replaced with `[name]`) |
| up to three other guesses of what she said | progress, stars, settings |

Your server sees the tablet's IP address. Anthropic sees your server's, not the
tablet's. Android's own speech services may download language packs by themselves.

## COPPA

This is a plain reading, not legal advice.

- COPPA applies to operators of **commercial** websites and online services. An
  app you built for your own niece and do not publish or sell is most likely
  outside it.
- It would likely apply if the app is published or offered to other families.
  A child's words and voice are then personal information issues to handle.

Already in place: no sound kept or sent, online off by default, a parent's
agreement, a microphone off switch, erase-all, local-only progress.

Missing for a published app:

- **Verifiable** parental consent. A button behind a sum is not one of the
  accepted methods (signed form, payment card, ID check, video call and others).
- A direct notice to parents and an online privacy policy.
- A written data retention and security policy, and a way for a parent to see
  and delete what was sent.
- Terms with Anthropic covering children's data, including how long it is kept,
  and meeting its rules for products used by minors.

Sources: [FTC COPPA FAQ](https://www.ftc.gov/business-guidance/resources/complying-coppa-frequently-asked-questions)
(staff guidance; the rule is 16 CFR Part 312, amended 2025). Laws where the child
lives, such as Taiwan's Personal Data Protection Act, may also apply.

## Test on the tablet

1. Home → **Talk** → 4–6 → Animals. Mimi speaks first and the words light up.
2. Answer "dog" to "What animal says moo?": she encourages another try. Answer
   "cow": she moves on.
3. Say "I don't know": the question is repeated in Mandarin.
4. Stay silent three times: she moves on and never gets stuck.
5. Try replay, stop, 中 and Aa; rotate the tablet during a lesson.
6. Finish a lesson: summary appears; grown-ups page shows the counts.
7. Airplane mode: the lesson still works ("Practice teacher · on this tablet").
8. Deny the microphone: ✓ appears and the lesson can still be followed.
9. Online: start the server, set it up, check "AI teacher · online". Stop the
   server mid-lesson: the tablet teacher takes over.

## Troubleshooting

| Problem | Try |
|---|---|
| Always shows ✓ instead of listening | microphone consent and permission; offline English recognition language installed |
| No Mandarin | install a Chinese (Taiwan) voice in Android's text-to-speech settings |
| "Practice teacher" although online is on | server running? same access code? over USB, run `adb reverse` again |
| Server prints "sign-in failed" | `ant auth login`, or set `ANTHROPIC_API_KEY` |
| Server answers 429 | daily limit reached; raise `TEACHER_DAILY_LIMIT` |
| Grammar is not corrected | the recognizer may already have tidied the sentence |

## Tests

    ./gradlew.bat testDebugUnitTest
    python -m unittest discover server

The server tests use a stand-in for the Claude API: no credentials and no cost.
Real Claude replies have not been tried yet.
