# Study Overlay

A standalone Android app (not part of Echo1) with:

- **Floating overlay** — reminders and notes while browsing or working in other apps
- **Camera scan** — point at paper, a worksheet, or a quiz and read the text (OCR)
- **Bring-your-own AI** — add your API key and connect any OpenAI-compatible provider
- **Copy/paste** — copy AI answers and scanned text

## Features

| Feature | What it does |
|---------|----------------|
| Floating panel | Stays on top of other apps for quick notes |
| Camera OCR | Captures text from a physical page |
| Ask AI | Answer one question or **all questions on the page** |
| API key settings | Encrypted on-device storage for your key |
| Reminders | Save notes locally |

## AI setup (required for AI answers)

1. Open the app → **AI Settings**
2. Add your **API key**
3. Set **API base URL** (default: `https://api.openai.com/v1`)
4. Set **model** (default: `gpt-4o-mini`)

Works with OpenAI-compatible APIs such as OpenAI, Groq, and OpenRouter.

## Scan a page

1. Tap **Scan page with camera**
2. Point at the worksheet or quiz
3. Tap **Capture page**
4. Choose **One question** or **All questions**
5. Tap **Answer** → **Copy** the result

## Build

```bash
./gradlew assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Install

1. Enable install from unknown sources on your Android phone
2. Download the latest APK:
   - **Actions:** open the latest green [Build APK](https://github.com/robertrivera863/Secure-Android-floating-assistant-/actions) run → **Artifacts** → `study-overlay-apk`
   - **Or build locally:** `./gradlew assembleDebug`
3. Install the APK
4. Grant **overlay** and **camera** permissions when asked
5. Open **AI Settings** and add your API key

## Honest limits

- OCR needs decent lighting and readable print
- AI answers can be wrong — always verify
- For practice sheets and personal notes, not for cheating on graded exams
- Overlay privacy depends on your device; this does not defeat all screen monitoring

## Separate from Echo1

This repo is a small utility project. Echo1 (witness toolkit, language tutor, chat) lives elsewhere.
