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

# Run a single unit test
./gradlew test --tests "com.example.wowlao.ExampleUnitTest.addition_isCorrect"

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

Package root: `com.example.wowlao`

## Application Goal

Create a simple Android app that:
1. Accepts spoken input via the device microphone (speech-to-text)
2. Displays the recognized text in the UI
3. Waits 5 seconds
4. Speaks the recognized text back through the speakers (text-to-speech)

Translation is a **future goal** — not part of MVP.

## MVP Requirements

- Build and run in Android Studio on a real USB-connected Android device
- Request and handle microphone permission correctly
- Capture speech → convert to text → display text
- Wait 5 seconds → speak text back
- Show status: idle, listening, recognized, waiting, speaking, error
- Handle common failure cases gracefully

## Non-Goals for First Version

Do not add without explicit approval: translation, cloud services, user accounts, analytics, complex UI polish, Play Store publishing, advanced architecture.

## Project Phases

1. **Planning** — Create `plan.md` covering language, framework, architecture, dependencies, testing strategy, and rationale. Do not begin implementation until the user approves.
2. **Implementation** — Build MVP first. Keep scope narrow. Document meaningful changes.
3. **Testing** — Create and maintain `testing.md` with manual and automated test cases.
4. **Run Instructions** — Create `RUNNING.md` with step-by-step instructions for Android Studio + USB device.

## Documentation to Maintain

- `plan.md` — implementation plan, tools, dependencies, and rationale
- `testing.md` — test strategy, manual test cases, automated tests, expected outcomes
- `RUNNING.md` — how to build, run, and test on a real device
- `CHANGELOG.md` — concise log of meaningful changes

## Technical Decision Rules

- Prefer official, current, well-supported Android technologies
- Avoid deprecated APIs and outdated libraries
- Minimize third-party dependencies
- Prefer the simplest stable approach that works on a physical device
- Document all major choices and reasons in `plan.md`

## Working Style

- Explain decisions in plain language; avoid assuming Android development experience
- Keep implementation steps small and easy to review
- Ask for approval before: starting implementation after planning, making major architectural changes, adding scope beyond MVP
- When reporting progress: explain what changed, why, how to test it, and any risks or blockers

## Definition of Done for MVP

Code builds → runs on real device → mic permission works → speech converts to text → text displays → 5-second delay → text spoken back → basic errors handled → docs updated → tests documented and executed.
