# WowLao

An Android app that translates spoken English into written Lao. This was done with Claude.

## What it does

Tap **Speak**, say something in English, then tap **Stop**. The app transcribes your speech, translates it to Lao, and displays the result on screen.

## Requirements

- Android 9 (API 28) or higher
- Internet connection (required for speech recognition and translation)
- An OpenRouter API key

## Setup

1. Clone the repo
2. Create or edit `local.properties` in the project root and add your API key:
   ```
   openrouter.api.key=your_key_here
   ```
3. Open in Android Studio and sync Gradle
4. Run on a connected device

## Building

```bash
# Debug APK
./gradlew assembleDebug

# Install to connected device
./gradlew installDebug
```

## Tech

- Kotlin + Jetpack Compose
- Android `SpeechRecognizer` for speech-to-text
- [OpenRouter](https://openrouter.ai) (Claude 3 Haiku) for translation

## Notes

The original intent was to speak the Lao translation aloud using a text-to-speech service. After evaluating Google Cloud TTS, CAMB.ai, and others, no provider was found that supports Lao TTS. Audio output is not implemented; the translation is displayed as text only.
