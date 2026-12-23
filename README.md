# TimePhaser

TimePhaser is a simple timer for sessions that are split into phases.

For example, an assessment session can be planned like this:
Head intro (3 min) → Presentation (3 min) → Candidate (10 min) → 1st expert (30 min) → 2nd expert (20 min) → 3rd expert (20 min) → Outro (3 min).

Start the timer and the app shows the phases in a strict order:

- the current phase is **green**,
- it turns **yellow** when only the last 10% of the phase is left,
- finished phases are grey, upcoming phases are plain.

## Demo

![Demo](doc/screenshots/demo.gif)

## Screenshots

Profiles:

![Profiles](doc/screenshots/profiles.png)

Running session:

![Running session](doc/screenshots/session.png)

Edit profile:

![Edit profile](doc/screenshots/editor.png)

## Features

- Create, edit, reorder, duplicate, delete and search timer profiles.
- Set the whole session time and see the actual phases time. A profile whose phases exceed the session time cannot be saved, and the error is shown while you type.
- Start, pause, resume, skip and reset a running session.
- Phase alerts in the background: a notification, sound and vibration when a phase starts or the session ends.
- The active session survives closing or killing the app. You can see it on the profiles list (Running / Paused) and continue where you left off.
- Works in portrait and landscape, supports light and dark theme.

## Download

Get the latest APK from the [Releases](https://github.com/AShynkevich/time-phaser/releases/latest) page.

## Build

Requirements: JDK 17+ and Android SDK (compile SDK 37).

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The debug APK is in `app/build/outputs/apk/debug/app-debug.apk`.

## Tech

Kotlin, Jetpack Compose, Material 3.
Package `com.ashynkevich.timephaser`, minimum Android 9 (API 28).

## Release

Releases are built and signed by GitHub Actions on a `v*` tag. To cut a new release from `main`:

```bash
./scripts/release.sh 1.4.0
```

See [doc/releasing.md](doc/releasing.md) for details.
