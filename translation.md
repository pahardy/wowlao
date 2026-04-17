# WowLao — Translation Requirements

## What We're Adding

The app currently listens to English speech and plays it back in a bot voice (same language). The goal is to translate the English input into Lao and speak the Lao translation aloud.

---

## The New Pipeline

```
English speech
    ↓ (already built)
SpeechRecognizer → English text
    ↓ (new)
Translation service → Lao text
    ↓ (new)
Lao-capable TTS → spoken Lao audio
```

---

## Component 1: Translation (English text → Lao text)

This is where an LLM fits in. The app sends the English transcript to an AI service with a prompt such as:

> "Translate the following English text into Lao. Return only the Lao translation, nothing else: [text]"

### Why an LLM rather than a dedicated translation API?

Both approaches work. Here is the trade-off:

| | LLM (e.g. via OpenRouter) | Dedicated translation API (e.g. Google Translate) |
|---|---|---|
| Lao language support | Good — modern LLMs handle Lao well | Good — Google Translate supports Lao |
| Accuracy | High, especially for natural speech | High, especially for short phrases |
| Cost | Pay per token (very cheap for short text) | Pay per character (also very cheap) |
| API key needed | OpenRouter key (you already have this) | Separate Google Cloud key |
| Flexibility | Can also rephrase, adjust tone, add context | Translation only |

**Recommendation:** Use OpenRouter with a capable model (e.g. Claude Haiku or GPT-4o Mini — both cheap and fast). You already have the key, and an LLM gives flexibility to improve prompts later if needed. No new account required.

---

## Component 2: Lao Text-to-Speech (Lao text → spoken audio)

This is the harder problem.

**Android's built-in TTS engine does not support Lao.** If we pass Lao text to the current `BotSpeaker`, it will either refuse to speak or mispronounce it as if it were English letters. A cloud TTS service is required.

### Options

| Service | Lao support | API key needed | Notes |
|---|---|---|---|
| Google Cloud TTS | Yes (voice: `lo-LA`) | Google Cloud key (new account) | High quality, reliable, pay per character |
| OpenAI TTS API | Yes (language auto-detected from text) | OpenAI key (new account) | Natural-sounding voices, pay per character |
| ElevenLabs | Uncertain for Lao | ElevenLabs key | Excellent quality but Lao may not be supported |

**Recommendation:** Google Cloud TTS. It has an explicit Lao voice (`lo-LA-Standard-A`), is well-documented for Android, and is extremely cheap for short phrases. The free tier covers 1 million characters per month — more than enough for this app.

The downside: a new Google Cloud account and API key are required. Setup takes about 10 minutes.

---

## New App States

One new state is needed:

| State | What the user sees |
|---|---|
| `IDLE` | "Tap Speak to begin" |
| `LISTENING` | "Listening…" |
| `TRANSCRIBING` | "Processing…" _(already exists)_ |
| `TRANSLATING` | "Translating…" _(new)_ |
| `SPEAKING` | "Speaking…" |
| `ERROR` | Error message |

---

## New Code Components

| File | Purpose |
|---|---|
| `Translator.kt` (new) | Sends English text to OpenRouter, returns Lao text |
| `LaoSpeaker.kt` (new) | Sends Lao text to Google Cloud TTS, receives audio, plays it |
| `MainViewModel.kt` | Add `TRANSLATING` state; insert translation step between transcription and speaking |
| `BotSpeaker.kt` | Can be removed or kept for fallback |
| `ApiKeys.kt` (new) | Holds API keys — **must not be checked into git** |

---

## Network Calls

Currently the app makes one network call (Google's SpeechRecognizer). After this change it will make two more:

1. **OpenRouter** — send English text, receive Lao text (fast, ~500ms)
2. **Google Cloud TTS** — send Lao text, receive MP3 audio data (fast, ~500ms)

Both require an internet connection. The app should handle network failures gracefully and show a clear error if either call fails.

---

## API Keys Required

| Key | Used for | Where to get it |
|---|---|---|
| OpenRouter API key | Translation (LLM) | Already have this |
| Google Cloud API key | Lao TTS | cloud.google.com — enable "Cloud Text-to-Speech API" |

API keys must be stored securely and **never committed to git**. On Android the standard approach is to store them in `local.properties` (which is already git-ignored) and read them at build time.

---

## Open Questions Before Implementation

1. **Google Cloud account**: Are you able to create one, or would you prefer a different TTS service that reuses the OpenRouter key?
2. **Display the Lao text**: Should the Lao translation be shown on screen as well as spoken, or audio only?
3. **Error language**: If translation or TTS fails, show the error in English (simplest for now)?

---

## What Is Not in This Plan

- Lao speech input (speaking Lao into the mic and getting English out)
- Saving or sharing translations
- Offline translation or TTS
- Multiple target languages
