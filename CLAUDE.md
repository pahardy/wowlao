# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**WowLao** is a learning-focused Android application. The user is not a professional software developer — act as a technical guide, making most technical decisions while explaining them clearly in beginner-friendly language. Treat this as both a practical build and a learning exercise.

## Build and Development Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Install to connected device
./gradlew installDebug

# Run unit tests (JVM, no device needed)
./gradlew test

# Run instrumented tests (requires connected device or emulator)
./gradlew connectedAndroidTest

# Run lint
./gradlew lintDebug

# Clean build
./gradlew clean
```

Android SDK is at `/Users/patrickhardy/Library/Android/sdk` (configured in `local.properties`).

## Architecture and Tech Stack

- **Language:** Kotlin 2.2.10, Java 11 compilation target
- **UI:** Jetpack Compose (Material 3, `enableEdgeToEdge()`, no XML layouts)
- **Single activity:** `MainActivity.kt` extends `ComponentActivity`; all UI is Compose
- **Theme:** Custom dark Lao-inspired palette (temple gold, deep brown) defined in `ui/theme/`. Dynamic color is disabled — the Lao aesthetic requires a fixed palette.
- **Target/Min SDK:** compileSdk 36, minSdk 28 (Android 9+)
- **Dependencies:** Managed centrally in `gradle/libs.versions.toml` (version catalog)
- **Build:** Gradle 9.1.1 with Kotlin DSL (`build.gradle.kts`)
- **No third-party libraries** — all networking uses `HttpURLConnection` + `org.json`

Package root: `com.example.wowlao`

## Application Goal

Listen to English speech, translate it to Lao, and speak the Lao translation aloud:

1. User taps **Speak** → Android `SpeechRecognizer` listens
2. User taps **Stop** (or silence is detected) → transcript sent to OpenRouter LLM for translation
3. Lao text sent to a Lao-capable TTS service → MP3 played back via `MediaPlayer`

**Output:** No TTS service supports Lao. The Lao translation is displayed on screen instead of spoken. Audio output will be revisited if a Lao TTS provider becomes available.

## App States

`IDLE` → `LISTENING` → `TRANSCRIBING` → `TRANSLATING` → `SPEAKING` → `IDLE`

Error state can occur at any step after `LISTENING`.

## API Keys

Stored in `local.properties` (git-ignored). Never write them into source files.
Injected at build time via `BuildConfig.OPENROUTER_API_KEY` and `BuildConfig.GOOGLE_TTS_API_KEY`.

When a Lao TTS service is added, its key will follow the same pattern with an appropriate `BuildConfig` field name.

- **OpenRouter** — translation (Claude 3 Haiku)

The Google Cloud TTS API key is no longer used and has been removed from the build config.

## File Structure

```
app/src/main/java/com/example/wowlao/
├── MainActivity.kt         ← Compose UI + decorative composables
├── MainViewModel.kt        ← App state + pipeline coordination
├── SpeechTranscriber.kt    ← Wraps Android SpeechRecognizer
├── Translator.kt           ← OpenRouter translation API call
└── Translator.kt           ← OpenRouter translation API call

app/src/main/res/
├── drawable/
│   └── ic_dok_champa.xml   ← Dok Champa flower vector (national flower of Laos)
└── values/
    └── colors.xml          ← (theme colors are in ui/theme/Color.kt, not here)

app/src/main/java/com/example/wowlao/ui/theme/
├── Color.kt                ← Lao-inspired palette (LaoGold, LaoDark, LaoCream…)
├── Theme.kt                ← MaterialTheme with fixed dark colour scheme
└── Type.kt                 ← Typography
```

## UI Design

The UI is themed around traditional Lao temple aesthetics:
- **Background:** deep dark brown gradient
- **Accents:** temple gold (`#C9A84C`) throughout — borders, button, title
- **Dok Champa:** the national flower of Laos, rendered as a vector drawable in the centre; petals animate colour as the app moves through states
- **Borders:** canvas-drawn repeating diamond pattern at top and bottom of screen
- **Typography:** serif font, Lao script subtitle (`ຄຳແປພາສາ`) in the header
- **Exit button:** gold ✕ in the top-right corner, above the diamond border

## Documentation to Maintain

Always keep these up to date when making changes:
- `plan.md` — architecture, technology choices, open items
- `testing.md` — test strategy, manual test cases, known limitations
- `translation.md` — requirements and decisions for the translation feature
- `voice_plan.md` — original plan for the bot-voice pipeline (historical reference)
- `RUNNING.md` — how to build and run on a real device _(not yet created)_
- `CHANGELOG.md` — concise log of meaningful changes _(not yet created)_

## Technical Decision Rules

- Prefer official, current, well-supported Android technologies
- Avoid deprecated APIs and outdated libraries
- Minimize third-party dependencies — use built-in Android/Java APIs first
- Prefer the simplest stable approach that works on a physical device
- Document all major choices and reasons in `plan.md`
- API keys always in `local.properties`, never in source code

## Working Style

- Explain decisions in plain language; avoid assuming Android development experience
- Keep implementation steps small and easy to review
- Ask for approval before making major architectural changes or adding scope
- Always update `testing.md`, `plan.md`, and relevant docs when making changes
- When reporting progress: explain what changed, why, how to test it, and any risks

## Definition of Done

| Milestone | Status |
|---|---|
| English speech → bot voice playback | ✓ Complete |
| English speech → translated → displayed in Lao on screen | ✓ Complete |
| Lao-inspired UI with Dok Champa, gold theme, exit button | ✓ Complete |
| Lao TTS audio output | ✗ No provider supports Lao TTS — deferred |
| `RUNNING.md` created | ☐ Pending |
| `CHANGELOG.md` created | ☐ Pending |
