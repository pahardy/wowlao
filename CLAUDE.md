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
- **Theme:** `ui/theme/` — Material You dynamic color (Android 12+), light/dark modes
- **Target/Min SDK:** compileSdk 36, minSdk 28 (Android 9+)
- **Dependencies:** Managed centrally in `gradle/libs.versions.toml` (version catalog)
- **Build:** Gradle 9.1.1 with Kotlin DSL (`build.gradle.kts`)
- **No third-party libraries** — all networking uses `HttpURLConnection` + `org.json`

Package root: `com.example.wowlao`

## Application Goal

Listen to English speech, translate it, and speak the translation aloud:

1. User taps **Speak** → Android `SpeechRecognizer` listens
2. User taps **Stop** (or silence is detected) → transcript sent to OpenRouter for translation
3. Translated text sent to Google Cloud TTS → MP3 played back via `MediaPlayer`

**Current target language:** Thai (`th-TH`) — temporary while a Lao-compatible TTS service is identified. Google Cloud TTS does not support Lao. The goal is to switch to Lao once a suitable TTS provider is confirmed.

## App States

`IDLE` → `LISTENING` → `TRANSCRIBING` → `TRANSLATING` → `SPEAKING` → `IDLE`

Error state can occur at any step after `LISTENING`.

## API Keys

Stored in `local.properties` (git-ignored). Never write them into source files.
Injected at build time via `BuildConfig.OPENROUTER_API_KEY` and `BuildConfig.GOOGLE_TTS_API_KEY`.

- **OpenRouter** — translation (Claude 3 Haiku)
- **Google Cloud TTS** — speech synthesis

## File Structure

```
app/src/main/java/com/example/wowlao/
├── MainActivity.kt         ← Compose UI
├── MainViewModel.kt        ← App state + pipeline coordination
├── SpeechTranscriber.kt    ← Wraps Android SpeechRecognizer
├── Translator.kt           ← OpenRouter translation API call
└── LaoSpeaker.kt           ← Google Cloud TTS + MediaPlayer playback
```

## Documentation to Maintain

Always keep these up to date when making changes:
- `plan.md` — architecture, technology choices, known issues
- `testing.md` — test strategy, manual test cases, known limitations
- `translation.md` — requirements and decisions for the translation feature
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

## Definition of Done (Current Phase)

English speech → translated → spoken in Thai ✓ (working)
Switch TTS to Lao once compatible service confirmed → pending
