# WowLao — Testing Guide

## Strategy

Manual testing on a real Android device is the primary approach. Audio recording and playback don't lend themselves to automated testing, so the most important verification is hands-on.

Automated unit tests cover ViewModel state transitions (no device needed).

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
**Expected:** Screen shows "Tap to record" and a single button. No errors.

---

### 2. Microphone Permission — First Launch

**Steps:** Tap the record button for the first time.
**Expected:** Android shows a permission dialog asking for microphone access.

---

### 3. Microphone Permission — Denied

**Steps:** When the permission dialog appears, tap "Deny".
**Expected:** App shows a message explaining microphone access is required. Button returns to idle state.

---

### 4. Microphone Permission — Granted

**Steps:** When the permission dialog appears, tap "Allow".
**Expected:** Recording begins immediately. Status changes to "Recording…".

---

### 5. Recording Starts

**Steps:** Tap record (permission already granted).
**Expected:** Status shows "Recording…". Button label changes to indicate tapping will stop recording.

---

### 6. Recording Stops and Wait Begins

**Steps:** While recording, tap the button again.
**Expected:** Status changes to "Preparing to play…" or similar waiting state. Lasts approximately 5 seconds.

---

### 7. Playback

**Steps:** Wait through the 5-second delay after stopping.
**Expected:** Status changes to "Playing…". The recorded audio plays back audibly through the speaker. When playback finishes, status returns to "Idle".

---

### 8. Second Recording (Reset and Reuse)

**Steps:** After playback completes, tap record again and repeat the flow.
**Expected:** App works correctly a second time with no errors or leftover state from the previous recording.

---

### 9. Silent Recording

**Steps:** Record for a few seconds without making any sound, then stop.
**Expected:** Playback still occurs (silence plays back). No crash or error.

---

### 10. Very Short Recording

**Steps:** Tap record, then immediately tap stop.
**Expected:** App handles a near-zero-length recording gracefully — either plays back silence or shows a sensible error.

---

### 11. Permission — Permanently Denied

**Steps:** Deny the permission twice (selecting "Don't ask again" if prompted).
**Expected:** App detects permanent denial and shows a message directing the user to Settings to grant permission manually.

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

- Audio routing (speaker vs. earpiece) is device-dependent and not yet explicitly set. Testing on a single device is sufficient for MVP.
- Automated tests for `AudioRecorder` and `AudioPlayer` are not included in the MVP — they require audio hardware mocking that adds significant complexity.
