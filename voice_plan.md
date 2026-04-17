# WowLao — Bot Voice Playback Plan

## Goal

Replace raw audio playback with a two-step pipeline:
1. **Transcribe** what the user said into text (Speech-to-Text)
2. **Speak it back** in an automated, robotic-sounding bot voice (Text-to-Speech)

The result: the user speaks, and a bot voice repeats what they said.

---

## How the Pipeline Changes

**Current flow:**
```
Record audio → wait 5 seconds → play back raw audio
```

**New flow:**
```
Listen → transcribe to text → speak in bot voice
```

The fixed 5-second wait disappears. The brief delay between stopping and playback is now just the time it takes for transcription to complete (typically 1–2 seconds).

---

## Technology Choices

### Speech-to-Text: Android `SpeechRecognizer`

Android has a built-in speech recognition API that uses Google's servers to convert live microphone audio into text.

- **Free** — no API key needed
- **Accurate** — powered by the same engine as Google Assistant
- **Requires internet** — audio is sent to Google's servers for processing
- **Important limitation:** it listens live — it cannot transcribe a pre-recorded file. This means we replace `MediaRecorder` with `SpeechRecognizer` as the input mechanism entirely.
- Auto-detects when the user stops speaking and returns the final transcript

### Text-to-Speech: Android `TextToSpeech`

Android also has a built-in text-to-speech engine, installed on every device.

- **Free** — no API key needed
- **On-device** — no internet required for this step
- **Sounds robotic** — this is exactly the "bot voice" effect we want
- Simple to use: pass it a string of text and it speaks it aloud

### Why not use the OpenRouter API key here?

OpenRouter routes requests to text-based language models (like GPT-4, Claude, etc.). It does not currently support audio transcription (Whisper) or audio synthesis (TTS) — those would require direct access to OpenAI's API, not OpenRouter.

For this MVP, no API key is needed at all. The OpenRouter key could be introduced **later** as an optional middle step: after transcription, send the text to an LLM via OpenRouter to transform or respond to it, then speak the LLM's response. That would be a meaningful upgrade but is out of scope for now.

---

## App States

The state machine simplifies:

| State | What the user sees |
|---|---|
| `IDLE` | "Tap to speak" |
| `LISTENING` | "Listening…" (replaces RECORDING) |
| `SPEAKING` | "Speaking…" (replaces WAITING + PLAYING) |
| `ERROR` | Error message |

`WAITING` and `PLAYING` are merged into `SPEAKING`. `RECORDING` becomes `LISTENING`.

---

## What Changes in the Code

| File | Change |
|---|---|
| `AudioRecorder.kt` | **Remove** — no longer needed |
| `AudioPlayer.kt` | **Remove** — replaced by TextToSpeech |
| `SpeechRecognizer.kt` (new) | Wraps Android's `SpeechRecognizer`; starts listening, returns transcript via callback |
| `BotSpeaker.kt` (new) | Wraps Android's `TextToSpeech`; speaks a string, calls back when done |
| `MainViewModel.kt` | **Replace** the record/wait/play pipeline with listen/speak; remove the 5-second timer |
| `MainActivity.kt` | Update status text for new states; no structural changes needed |
| `AndroidManifest.xml` | Add `INTERNET` permission (SpeechRecognizer sends audio to Google's servers) |

---

## New Flow in Detail

1. User taps **Speak**
2. `SpeechRecognizer` starts listening (state → `LISTENING`)
3. User speaks into the microphone
4. User taps **Stop** (or silence is detected automatically)
5. Google returns the transcript (e.g. `"hello how are you"`)
6. `TextToSpeech` speaks the transcript in the device's default TTS voice (state → `SPEAKING`)
7. When TTS finishes, state returns to `IDLE`

---

## Risks and Open Questions

| Risk | Note |
|---|---|
| SpeechRecognizer requires internet | App will fail to transcribe when offline. Acceptable for MVP. |
| Google may not recognize the spoken language correctly | Language can be set explicitly — we'll default to the device locale for now |
| TTS voice quality varies by device | Some devices have better TTS engines installed. The default voice will always sound robotic enough for the "bot" effect. |
| SpeechRecognizer auto-stops after silence | This is usually desirable — if the user wants longer input, they may need to stay more active with the mic. Worth testing on device. |
| No partial results shown during listening | We could show partial transcript in real-time, but that's a UI enhancement beyond MVP scope. |

---

## Not in This Plan

- Sending transcript to an LLM via OpenRouter (future step)
- Changing the TTS voice or language
- Showing the transcript text on screen
- Supporting offline transcription

---

## Approval Checkpoint

Please review this plan. Once approved, implementation will begin in this order:
1. `SpeechRecognizer.kt` (new)
2. `BotSpeaker.kt` (new)
3. `MainViewModel.kt` (updated)
4. `MainActivity.kt` (updated state labels)
5. `AndroidManifest.xml` (INTERNET permission)
6. Remove `AudioRecorder.kt` and `AudioPlayer.kt`
