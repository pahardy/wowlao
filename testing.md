# WowLao — Testing Guide

## Strategy

Manual testing on a real Android device is the primary approach. Speech recognition, translation, and audio playback don't lend themselves to automated testing, so the most important verification is hands-on.

Automated unit tests cover ViewModel state transitions (no device needed).

---

## Current Pipeline

```
Tap Speak → SpeechRecognizer (English) → OpenRouter translation → Lao text displayed on screen
```

> **No audio output.** No TTS service supports Lao. The translation is shown on screen instead of spoken aloud.

---

## Test Environment

| Field | Value |
|---|---|
| Device | _(fill in your device name and model)_ |
| Android version | _(fill in, e.g. Android 13)_ |
| Build type | Debug APK |
| Last tested | _(fill in date)_ |

---

## Manual Test Cases

### 1. App Launch

**Steps:** Open the app.
**Expected:** Screen shows "Tap Speak to begin" and a single "Speak" button. No errors.

---

### 2. Microphone Permission — First Launch

**Steps:** Tap the "Speak" button for the first time.
**Expected:** Android shows a permission dialog asking for microphone access.

---

### 3. Microphone Permission — Denied

**Steps:** When the permission dialog appears, tap "Deny".
**Expected:** App shows a message explaining microphone access is required. Returns to idle.

---

### 4. Microphone Permission — Granted

**Steps:** Tap "Speak" and allow microphone access.
**Expected:** Status changes to "Listening… Tap Stop when done".

---

### 5. Happy Path — Full Translation

**Steps:** Tap "Speak", say a short English phrase (e.g. "Hello, how are you?"), then tap "Stop".
**Expected:**
- Status shows "Processing…" briefly
- Status shows "Translating…" briefly
- Status shows "Speaking…"
- The Lao translation is displayed prominently on screen in gold text
- A "Speak Again" button appears
- Status returns to idle after tapping Speak Again

---

### 6. Auto-Stop (No Manual Stop Needed)

**Steps:** Tap "Speak", say something, then stay silent for a moment without tapping Stop.
**Expected:** The recognizer detects silence and proceeds automatically through "Processing…" → "Translating…" → "Speaking…" without the user needing to tap Stop.

---

### 7. Second Use (Reset and Reuse)

**Steps:** After the translation appears, tap "Speak Again" and repeat the flow.
**Expected:** App works correctly a second time with no errors or leftover state.

---

### 8. No Speech Detected

**Steps:** Tap "Speak", stay silent, then tap "Stop".
**Expected:** App shows a clear error: "No speech detected. Please try again." Tapping "Try Again" returns to idle.

---

### 9. Network Unavailable — Translation Fails

**Steps:** Turn off Wi-Fi and mobile data, then attempt a full translation.
**Expected:** App shows a network error after the transcription step. Does not crash.

---

### 10. Short or Incomplete Phrase

**Steps:** Tap "Speak", say a single word (e.g. "Hello"), tap "Stop".
**Expected:** The word is translated and displayed in Lao correctly.

---

### 11. Long Phrase

**Steps:** Tap "Speak", say a full sentence or two, tap "Stop".
**Expected:** Full translation is spoken. "Translating…" state may be visible slightly longer than for short phrases.

---

### 12. Permission — Permanently Denied

**Steps:** Deny the permission twice (selecting "Don't ask again" if prompted).
**Expected:** App detects permanent denial and shows a message directing the user to Settings.

---

## Automated Tests

### Unit Tests (no device required)

Run with:
```bash
./gradlew test
```

| Test | File | What it checks |
|---|---|---|
| _(none yet)_ | — | ViewModel state transitions will go here |

### Instrumented Tests (requires connected device)

Run with:
```bash
./gradlew connectedAndroidTest
```

| Test | File | What it checks |
|---|---|---|
| _(none yet)_ | — | Compose UI tests will go here |

---

## Known Limitations

- **Requires internet:** Both the OpenRouter translation call and Google Cloud TTS require a network connection. The app will show an error if either is unavailable.
- **Speech recognition language:** `SpeechRecognizer` defaults to the device locale. If the device is not set to English, recognition may be less accurate.
- **No Lao TTS:** No TTS service supports Lao. Output is text-only. Audio output is deferred indefinitely.
- **No offline mode:** All three steps (STT, translation, TTS) require network access.
