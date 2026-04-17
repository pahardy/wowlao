# WowLao — Implementation Plan

## What We're Building

An Android app that listens to English speech, translates it to Lao, and speaks the Lao translation aloud. The app is designed to look and feel like a polished, culturally authentic Lao translation tool.

---

## Current Pipeline

```
Tap Speak
    ↓
Android SpeechRecognizer → English text
    ↓
OpenRouter (Claude 3 Haiku) → Lao text
    ↓
Lao text displayed on screen
```

> **No audio output for Lao.** No TTS service currently supports Lao. The translated text is displayed prominently on screen instead. Audio output will be revisited if a Lao TTS provider becomes available.

---

## Language and Framework Choices

### Kotlin
Official Android language. Cleaner and safer than Java; Android Studio is built around it.

### Jetpack Compose
Modern Android UI toolkit. Describes screens in Kotlin code rather than XML. Handles state changes (e.g. "Listening…" → "Translating…") automatically.

---

## Architecture

```
MainActivity.kt        ← Compose UI + all decorative composables
MainViewModel.kt       ← coordinates the full pipeline; holds app state
SpeechTranscriber.kt   ← wraps Android SpeechRecognizer
Translator.kt          ← calls OpenRouter REST API for translation
Translator.kt          ← calls OpenRouter REST API; returns Lao text
```

**Pattern:** MVVM (Model-View-ViewModel). The ViewModel is the single source of truth for app state. The UI reflects that state; it never drives logic directly.

---

## App States

| State | What the user sees |
|---|---|
| `IDLE` | "Tap Speak to begin" + Speak button |
| `LISTENING` | "Listening… Tap Stop when done" + Stop button |
| `TRANSCRIBING` | "Processing…" |
| `TRANSLATING` | "Translating…" |
| `TRANSLATED` | Lao translation text displayed + Speak Again button |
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
- POST to `https://openrouter.ai/api/v1/chat/completions`
- System prompt: "Translate the following English text to [language]. Return only the translation, nothing else."
- Uses Android's built-in `HttpURLConnection` and `org.json.JSONObject` — no extra libraries needed
- Switching the target language requires only changing the prompt in `Translator.kt`

---

## Text-to-Speech

**Not currently implemented.** No TTS service supports Lao. The translated text is displayed on screen instead.

### What was investigated

| Service | Lao TTS support | Outcome |
|---|---|---|
| Google Cloud TTS | None | `lo-LA` voice does not exist |
| CAMB.ai | Not for TTS | Supports Lao for dubbing/translation/documents only — not real-time TTS |
| OpenAI TTS | Unconfirmed | Not yet evaluated |
| ElevenLabs | Unconfirmed | Not yet evaluated |

If a Lao TTS service becomes available, the integration point is `LaoSpeaker.kt` (currently deleted). A new implementation would follow the same pattern: POST text → receive audio bytes → play via `MediaPlayer`.

---

## UI Design

The UI is themed around traditional Lao Buddhist temple aesthetics.

### Colour Palette

| Name | Hex | Use |
|---|---|---|
| `LaoGold` | `#C9A84C` | Title, borders, button, dividers |
| `LaoGoldLight` | `#E8C97A` | Exit button, highlights |
| `LaoGoldDim` | `#8A6F2E` | Secondary gold elements |
| `LaoDark` | `#140800` | Background (dark end) |
| `LaoDarkSurf` | `#261200` | Surface/card areas |
| `LaoCream` | `#FFF8E7` | Primary text |
| `LayCreamDim` | `#BBAA88` | Subtitle, idle-state text |

### Visual Elements

- **Background:** deep dark brown vertical gradient
- **Diamond border:** canvas-drawn repeating gold diamond pattern at top and bottom
- **Dok Champa:** vector drawable (`ic_dok_champa.xml`) — the national flower of Laos; 5-petal cream design with gold centre; petal colour animates through app states
- **Header:** "WowLao" in gold serif, Lao script subtitle `ຄຳແປພາສາ · Translator`
- **Button:** gold fill, dark text, serif all-caps with letter spacing
- **Exit button:** gold ✕ in top-right corner, above the border row

### State-Driven Flower Colours

| State | Petal colour |
|---|---|
| IDLE | Cream `#FFF8E7` |
| LISTENING | Pale gold `#FFEFB8` |
| TRANSCRIBING | Warm gold `#FFE090` |
| TRANSLATING | Bright gold `#FFD166` |
| SPEAKING | Temple gold `#E8C97A` |
| ERROR | Soft red `#E57373` |

---

## API Key Management

API keys are stored in `local.properties` (git-ignored by default) and injected at build time via `BuildConfig` fields defined in `app/build.gradle.kts`. They are never written into source code.

When a Lao TTS service is added, a new key entry will follow the same pattern.

---

## Dependencies

No third-party libraries. Everything uses built-in Android and Java APIs:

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
| `INTERNET` | SpeechRecognizer (Google), OpenRouter, and Cloud TTS all require network |

---

## Risks and Known Issues

| Risk | Status |
|---|---|
| Google Cloud TTS does not support Lao | Confirmed. Using Thai (`th-TH`) temporarily. |
| Lao TTS provider not yet confirmed | CAMB.ai under evaluation. |
| SpeechRecognizer requires internet | Accepted. App shows error if offline. |
| API keys in local.properties only | Safe for personal use; a backend proxy would be needed for production distribution. |
| SpeechRecognizer auto-stops on silence | Expected behaviour. User can also tap Stop to finalise early. |

---

## Open Items

- [ ] Evaluate CAMB.ai for Lao TTS support and integrate
- [ ] Update `Translator.kt` prompt from Thai → Lao when TTS is confirmed
- [ ] Create `RUNNING.md` with step-by-step device setup instructions
- [ ] Create `CHANGELOG.md`

---

## Future Versions (Out of Current Scope)

- Lao speech input (speaking Lao into the mic → English output)
- Saving or sharing translations
- Offline translation or TTS
- Multiple selectable target languages
- User accounts or cloud storage
- Play Store publishing
