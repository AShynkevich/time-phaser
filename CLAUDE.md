# CLAUDE.md

Context file for AI assistants working on **TimePhaser** (Android).

Project conventions: @rules/kotlin-conventions.md

## 1. Product idea

TimePhaser is a **structured session timer**. The user defines reusable *timer profiles*
and runs them; each profile is a named, ordered sequence of *phases* with fixed durations.

Example profile — *Assessment session* (90 min total):

| # | Phase        | Duration |
|---|--------------|----------|
| 1 | Head intro   | 3 min    |
| 2 | Presentation | 3 min    |
| 3 | Candidate    | 10 min   |
| 4 | 1st expert   | 30 min   |
| 5 | 2nd expert   | 20 min   |
| 6 | 3rd expert   | 20 min   |
| 7 | Outro        | 3 min    |

Core behavior when a profile is running:

- Phases are always displayed in their strict configured order (no reordering at runtime).
- The **currently running phase is highlighted green**.
- A phase that is **about to end / is ending is highlighted yellow** (warning).
- Phases before the current one are shown as done; phases after are upcoming.

Primary user value: at a glance, the user (e.g. a facilitator during an assessment)
sees *where they are* in the session and *how much time is left* in the current phase.

## 2. Tech stack (as currently configured)

- **Language:** Kotlin `2.2.10`
- **UI:** Jetpack Compose, Material 3 (`androidx.compose.material3`), Compose BOM `2026.02.01`
- **Build:** AGP `9.5.3`, Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`)
- **SDK:** `compileSdk = 37`, `targetSdk = 37`, `minSdk = 28`
- **Java/Kotlin target:** JVM 11
- **Architecture components available:** `activity-compose`, `lifecycle-runtime-ktx`
- **Testing:** JUnit4, AndroidX Test/JUnit, Espresso, Compose UI Test
- Single module: `:app`, package `com.ashynkevich.timephaser`

Only the default Compose template is implemented so far (`MainActivity.kt` renders a
"Hello Android" `Greeting`). Everything else is greenfield.

## 3. Project structure

```
TimePhaser/
├── app/
│   └── src/main/
│       ├── java/com/ashynkevich/timephaser/
│       │   ├── MainActivity.kt          # single activity, Compose entry point
│       │   └── ui/theme/                # Color.kt, Theme.kt, Type.kt
│       ├── res/                         # values, drawables, mipmaps, xml rules
│       └── AndroidManifest.xml
├── gradle/libs.versions.toml            # single source of truth for dependencies
├── build.gradle.kts / settings.gradle.kts
└── CLAUDE.md
```

## 3.1 Git workflow rule

- **Never run `git commit`, `git push`, `git tag`, or any history-rewriting command
  without the owner's explicit approval for that action.** Editing files and showing
  `git diff` / `git status` is fine; committing and pushing is not.
- **Standing approval:** the owner has approved committing and pushing app-code
  changes to `main` after every verified change — no need to ask each time.
- Tags, releases, and any history rewrite / force-push still require explicit approval.

## 4. Commands

```bash
./gradlew assembleDebug        # build debug APK
./gradlew installDebug         # install on connected device/emulator
./gradlew testDebugUnitTest    # local unit tests
./gradlew connectedDebugAndroidTest  # instrumented tests
./gradlew lint                 # Android Lint
```

Prefer the Android Studio IDE tools for edits (they respect unsaved buffers and undo
history) and for searching; fall back to shell only when needed.

### Device verification

- If a **real (physical) device** is connected via `adb`, install and verify the build
  there **first**. Use the emulator only when no real device is attached.

## 5. Conventions

- **Kotlin + Compose only.** No XML layouts; UI is built with composables in `setContent`.
- **State hoisting:** composables are stateless where practical; state lives in a
  `ViewModel` exposed as `StateFlow<UiState>` and collected with
  `collectAsStateWithLifecycle()`.
- **Immutable state:** model UI state as `data class` with `val` fields; no mutable
  collections in state.
- **Time source:** never read `System.currentTimeMillis()` from the UI layer; inject a
  clock / `TimeSource` so timing logic is testable.
- **Theme:** all colors come from `MaterialTheme.colorScheme` or central tokens in
  `ui/theme/Color.kt`. Phase-state colors (green / yellow / done / upcoming) must be
  defined as named tokens, not inline magic colors.
- **Package-by-feature** for anything beyond trivial: `ui/profile`, `ui/session`,
  `data/`, `domain/`.
- String resources for all user-visible text (no hardcoded strings in composables).
- Use `Preview` composables for every screen-level composable and for phase-row states.

## 6. Proposed domain model

```
Profile(id, name)
  └── phases: List<Phase>            // strict order = list order
        Phase(id, name, durationSec)

SessionRun(profileId, startedAt, currentPhaseIndex, elapsedInPhaseSec)
```

Derived per-phase UI state (computed, not stored):

```
PhaseUiState = Upcoming | Running | Warning | Done
```

- `Running` — current phase, green.
- `Warning` — current phase within its final N seconds (see open question), yellow.
- `Done` — phases with index < currentPhaseIndex.
- `Upcoming` — phases with index > currentPhaseIndex.

Timer ticking: drive from a `ViewModel` coroutine (`delay(1s)` loop with a monotonic
clock for drift protection), not from `LaunchedEffect` inside composables.

## 7. Open questions / decisions to confirm

1. **Yellow semantics.** The brief says "upcoming phase completing should show as
   yellow". Two readings:
   - (a) the **current** phase turns yellow when its time is nearly up (warning), or
   - (b) the **next** phase becomes yellow while the current one nears its end.
   Default assumption: **(a)** — the running phase turns yellow in its final portion.
   Confirm before implementing.
2. **Warning threshold** — fixed (e.g. last 30 s / last 10 %) or per phase?
3. **Phase transition** — auto-advance when a phase hits 0, or require a tap?
4. **Overtime** — what happens after the last phase ends? Pause, loop, or count up?
5. **Persistence** — profiles stored in DataStore/Room? Is a DB dependency needed yet?
6. **Editing profiles** — needed in v1, or v1 only runs hardcoded/built-in profiles?
7. **Notifications/alarms** — sound/vibration at phase boundaries? Foreground service for
   background timing?

## 8. Next steps (suggested order)

1. Confirm the open questions above (especially yellow semantics).
2. Add `lifecycle-viewmodel-compose` and, if needed, `kotlinx-coroutines-test`.
3. Implement `domain` models + `SessionTimerViewModel` with unit tests for phase
   transitions and warning thresholds (inject a fake clock).
4. Build the session screen: ordered phase list, green current phase, yellow warning,
   remaining-time display.
5. Add profile creation/editing and persistence.
6. Add previews + Compose UI tests per phase state.
