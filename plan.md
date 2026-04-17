# WowLao — Implementation Plan

## What We're Building

An Android app that listens to English speech, translates it, and speaks the translation aloud in the target language (Lao, currently Thai as an interim while a Lao-compatible TTS service is confirmed).

---

## Current Pipeline

```
Tap Speak
    ↓
Android SpeechRecognizer → English text
    ↓
OpenRouter (Claude 3 Haiku) → translated text
    ↓
Google Cloud TTS → MP3 audio
    ↓
MediaPlayer → audio output
```

---

## Language and Framework Choices

### Kotlin
Official Android language. Cleaner and safer than Java; Android Studio is built around it.

### Jetpack Compose
Modern Android UI toolkit. Describes screens in Kotlin code rather than XML. Handles state changes (e.g. "Listening…" → "Translating…") automatically.

---

## Architecture

```
MainActivity.kt        ← Compose UI; observes ViewModel state
MainViewModel.kt       ← coordinates the full pipeline; holds app state
SpeechTranscriber.kt   ← wraps Android SpeechRecognizer
Translator.kt          ← calls OpenRouter REST API for translation
LaoSpeaker.kt          ← calls Google Cloud TTS; plays returned MP3
```

**Pattern:** MVVM (Model-View-ViewModel). The ViewModel is the single source of truth for app state. The UI reflects that state; it never drives logic directly.

---

## App States

| State | What the user sees |
|---|---|
| `IDLE` | "Tap Speak to begin" |
| `LISTENING` | "Listening… Tap Stop when done" |
| `TRANSCRIBING` | "Processing…" |
| `TRANSLATING` | "Translating…" |
| `SPEAKING` | "Speaking…" |
| `ERROR` | Error message + Try Again button |

---

## Speech-to-Text

**Android `SpeechRecognizer`** — listens live to the microphone and returns a text transcript via Google's speech recognition service.

- Free, no API key needed
- Requires internet (audio sent to Google servers)
- Auto-detects end of speech; user can also tap Stop to finalise early
- Requires `RECORD_AUDIO` and `INTERNET` permissions

---

## Translation

**OpenRouter** (model: `anthropic/claude-3-haiku`) — receives the English transcript and returns the translated text.

- API key stored in `local.properties` (git-ignored), injected via `BuildConfig`
- Simple POST to `https://openrouter.ai/api/v1/chat/completions`
- System prompt: "Translate the following English text to [language]. Return only the translation, nothing else."
- Uses Android's built-in `HttpURLConnection` and `org.json.JSONObject` — no extra libraries needed

---

## Text-to-Speech

**Google Cloud TTS** — receives translated text and returns MP3 audio.

- API key stored in `local.properties`, injected via `BuildConfig`
- POST to `https://texttospeech.googleapis.com/v1/text:synthesize`
- Returns base64-encoded MP3; decoded and written to app cache, then played via `MediaPlayer`
- **Current voice:** `th-TH-Standard-A` (Thai, female) — temporary
- **Target voice:** Lao (`lo-LA`) — blocked; Google Cloud TTS does not support Lao. Will switch when a compatible service is identified (OpenAI TTS is the leading candidate).

---

## API Key Management

Both API keys are stored in `local.properties`, which is git-ignored by default. They are injected into the app at build time as `BuildConfig.OPENROUTER_API_KEY` and `BuildConfig.GOOGLE_TTS_API_KEY`. They are never written into source code.

---

## Dependencies

No third-party libraries were added. Everything uses built-in Android and Java APIs:

| What | Source |
|---|---|
| `SpeechRecognizer` | Android SDK |
| `MediaPlayer` | Android SDK |
| `HttpURLConnection` | Java standard library |
| `org.json.JSONObject` | Android SDK |
| `Base64` | Android SDK |
| `ViewModel` + `StateFlow` + `viewModelScope` | AndroidX Lifecycle (already included) |
| Jetpack Compose + Material 3 | Already included |

---

## Permissions

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | Microphone access for SpeechRecognizer |
| `INTERNET` | Required for SpeechRecognizer (Google servers), OpenRouter, and Google Cloud TTS |

---

## File Structure

```
app/src/main/java/com/example/wowlao/
├── MainActivity.kt         ← Compose UI
├── MainViewModel.kt        ← App state + pipeline coordination
├── SpeechTranscriber.kt    ← Wraps Android SpeechRecognizer
├── Translator.kt           ← OpenRouter translation API call
└── LaoSpeaker.kt           ← Google Cloud TTS + MediaPlayer playback
```

---

## Risks and Known Issues

| Risk | Status |
|---|---|
| Google Cloud TTS does not support Lao | Confirmed. Using Thai (`th-TH`) temporarily. |
| SpeechRecognizer requires internet | Accepted for MVP. App shows error if offline. |
| API keys in local.properties | Keys are never in source code. Safe for personal use; would need a backend proxy for production. |
| SpeechRecognizer auto-stops on silence | Expected behaviour. User can also tap Stop to finalise early. |

---

## Open Items

- [ ] Switch TTS from Thai to Lao once a compatible service is confirmed (OpenAI TTS is the leading candidate)
- [ ] Create `RUNNING.md` with step-by-step device setup instructions
- [ ] Create `CHANGELOG.md`

---

## What's Not in This Plan (Future Versions)

- Lao speech input (speaking Lao → English output)
- Saving or sharing translations
- Offline mode
- Multiple target languages
- User accounts or cloud storage
- Play Store publishing
