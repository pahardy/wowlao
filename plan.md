# WowLao — Implementation Plan

## What We're Building

A simple Android app that:
1. Records audio from the device microphone
2. Waits 5 seconds
3. Plays the recorded audio back through the device speakers

That's it for version 1.

---

## Language and Framework Choices

### Kotlin
We'll write everything in Kotlin. It's the official language for Android, recommended by Google, and is cleaner and safer than Java. Android Studio is built around it.

### Jetpack Compose (already in the project)
This project already uses Jetpack Compose, Android's modern way of building UI. Instead of designing screens with XML layout files (the older approach), you describe what the screen looks like directly in Kotlin code. It handles updates automatically when data changes — perfect for showing status like "Recording…" or "Playing…".

---

## Architecture

We'll keep this simple: a single screen with a ViewModel managing state, following a pattern called **MVVM** (Model-View-ViewModel) at a minimal scale. Here's what that means in practice:

```
MainActivity.kt            ← the screen itself (Compose UI)
MainViewModel.kt           ← the brain: holds app state and drives the record/play pipeline
AudioRecorder.kt           ← handles microphone recording
AudioPlayer.kt             ← handles audio playback
```

**Why separate files?** Keeping UI separate from logic makes the code easier to test and reason about. The ViewModel is the single source of truth — it decides what state the app is in and the UI just reflects that.

---

## App State

At any moment, the app is in one of these states:

| State | What the user sees |
|---|---|
| `IDLE` | "Tap to record" button |
| `RECORDING` | "Recording…" indicator |
| `WAITING` | Countdown or "Preparing to play…" |
| `PLAYING` | "Playing…" indicator |
| `ERROR` | A short error message |

The ViewModel manages transitions between these states.

---

## Audio Recording

We'll use Android's built-in **`MediaRecorder`** API to capture audio from the microphone and save it to a temporary file on the device. It requires:
- The `RECORD_AUDIO` permission (we'll request this at runtime)
- A small amount of temporary storage (we'll use the app's private cache directory — no storage permission needed)

**Why `MediaRecorder`?** It's the simplest, most reliable built-in option for recording audio to a file. It handles audio encoding automatically and works well on physical devices.

---

## Audio Playback

We'll use Android's built-in **`MediaPlayer`** API to play back the recorded audio file. It:
- Requires no permissions
- Works entirely offline
- Needs no extra libraries

**Why `MediaPlayer`?** It pairs naturally with `MediaRecorder` — one records to a file, the other plays it back. Simple and reliable.

---

## Permissions

The app needs one runtime permission: `RECORD_AUDIO` (microphone access).

- We'll request it when the user taps the "Record" button (not on app launch)
- If denied, we'll show a clear message explaining why it's needed
- If permanently denied, we'll direct the user to Settings

This follows Android's best practices for permission handling.

---

## Dependencies

No new dependencies are needed beyond what's already in the project. We'll use:

| What | Where it comes from |
|---|---|
| `MediaRecorder` | Android SDK (built-in) |
| `MediaPlayer` | Android SDK (built-in) |
| Permission handling | AndroidX Activity library (already included) |
| UI | Jetpack Compose + Material 3 (already included) |
| State management | `ViewModel` + `StateFlow` from AndroidX Lifecycle (already included) |

We need to add one entry to `libs.versions.toml` and `build.gradle.kts`:
- `androidx.lifecycle:lifecycle-viewmodel-compose` — connects the ViewModel to the Compose UI

---

## UI Design

Simple, functional, no polish required:
- A large status message in the center of the screen (e.g., "Tap to record", "Recording…", "Playing…")
- A single button to start the process
- An error message area at the bottom if something goes wrong

---

## File Structure After Implementation

```
app/src/main/java/com/example/wowlao/
├── MainActivity.kt         ← Compose UI, observes ViewModel
├── MainViewModel.kt        ← App state, coordinates record/play pipeline
├── AudioRecorder.kt        ← Wraps MediaRecorder
└── AudioPlayer.kt          ← Wraps MediaPlayer
```

---

## Testing Strategy

**Manual testing** (on a real device) is the primary strategy for this MVP — automated testing of audio recording and playback is complex and fragile.

Manual tests will cover:
- App launches and shows idle state
- Microphone permission is requested and handled (both granted and denied)
- Tapping record starts recording and shows "Recording…"
- After stopping, the 5-second wait is visible
- The recorded audio plays back audibly and clearly
- Tapping the button again resets and works a second time
- Behavior when nothing is said during recording
- Behavior when the microphone is physically blocked

Automated tests:
- Unit test for ViewModel state transitions (no device needed)
- Possibly a basic Compose UI test to verify the status text appears

Full details will go in `testing.md`.

---

## Risks and Assumptions

| Risk | Mitigation |
|---|---|
| Temporary audio file not cleaned up | Delete the file when a new recording starts or app closes |
| `MediaRecorder` behaves differently across Android versions | Test on one real device; document the tested version |
| Permission permanently denied | Handle with a message directing to Settings |
| Recording stops too soon or too late | We'll add a clear stop mechanism (e.g., tap again to stop, or a fixed duration) |

---

## Recording Control

The user taps the button once to start recording, then taps again to stop. The 5-second wait begins immediately after they stop.

---

## What's Not in This Plan (Future Versions)

- Speech-to-text conversion
- Translation
- Language selection
- Audio level visualization
- Cloud APIs of any kind

---

## Approval Checkpoint

Please review this plan and answer the open question above. Once you approve, implementation will begin in this order:
1. `AudioRecorder.kt`
2. `AudioPlayer.kt`
3. `MainViewModel.kt`
4. Updated `MainActivity.kt`
5. Permission handling
6. Error handling and edge cases
