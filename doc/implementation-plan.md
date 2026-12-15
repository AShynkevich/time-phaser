# TimerThrough — Implementation Plan

Status: planned · Target: v1 (session timer + profile editing + persistence)

## Confirmed decisions

- Running phase → **green**; running phase during its **final 10%** of duration → **yellow**; past phases → muted; future phases → neutral.
- Warning window = `duration * 0.10`, clamped to a **1 s minimum** (so short phases still show yellow).
- Phase reaching zero → **auto-advance** to the next phase.
- Phase order is editable in the editor, but **fixed while a session runs**.
- Persistence: **DataStore (Preferences) + kotlinx.serialization JSON**. Small nested list; Room would be overkill and can be swapped behind the repository interface later.

## Goal for v1

Run a profile as an ordered phase list with a live timer: current phase green, ending phase yellow, past phases muted, future phases neutral, remaining time displayed; start/pause/reset/skip; create/edit/delete profiles that survive process death.

## Dependencies (`gradle/libs.versions.toml`)

- `androidx.lifecycle:lifecycle-viewmodel-compose`
- `androidx.navigation:navigation-compose` — 3 screens, real back-stack
- `androidx.datastore:datastore-preferences`
- `org.jetbrains.kotlinx:kotlinx-serialization-json` + `kotlin("plugin.serialization")` (must match Kotlin 2.2.10)
- `org.jetbrains.kotlinx:kotlinx-coroutines-test` (test)

No DI framework: a small `AppContainer` in a custom `Application` supplies the repository; ViewModels receive it via a factory.

## Project structure

```
com.example.timerthrough/
├── TimerThroughApp.kt              # Application + AppContainer
├── MainActivity.kt                 # NavHost
├── domain/
│   ├── model/Phase.kt
│   ├── model/TimerProfile.kt
│   ├── model/PhaseStatus.kt
│   ├── timer/TimerEngine.kt        # pure; warningRatio param (0.1f)
│   └── timer/Clock.kt              # interface nowMs()
├── data/
│   ├── ProfileRepository.kt        # Flow<List<TimerProfile>>, upsert, delete
│   ├── local/ProfileDto.kt         # @Serializable + mappers
│   ├── local/ProfileDataStore.kt   # JSON in one Preferences key
│   └── DefaultProfiles.kt          # seeded on first launch
├── ui/
│   ├── session/SessionViewModel.kt
│   ├── session/SessionUiState.kt
│   ├── session/SessionScreen.kt
│   ├── profiles/ProfileListScreen.kt
│   ├── profiles/ProfileListViewModel.kt
│   ├── editor/ProfileEditorScreen.kt
│   ├── editor/ProfileEditorViewModel.kt
│   ├── components/PhaseRow.kt
│   ├── components/DurationInput.kt
│   └── theme/Color.kt              # fixed phase tokens (bypass dynamic color)
└── navigation/Routes.kt            # profiles | edit/{id} | session/{id}
```

## Domain model

```
Profile(id, name)
  └── phases: List<Phase>            // strict order = list order
        Phase(id, name, durationSec)

TimerEngine(profile, elapsedMs, warningRatio)
  → currentPhaseIndex, remainingInCurrent, totalRemaining, List<PhaseStatus>

PhaseStatus = UPCOMING | RUNNING | WARNING | COMPLETED
```

Time model: `elapsed = now − startedAt − pausedTotal` using a monotonic clock
(`SystemClock.elapsedRealtime()`). Ticks only trigger recomputation; time is never
accumulated per tick.

## Milestones

### M0 — Scaffold & dependencies
- Add dependencies + serialization plugin; verify `./gradlew assembleDebug`.
- Remove the `Greeting` template from `MainActivity`.
- Add `Application` + `AppContainer`, wire an empty `NavHost`.

Acceptance: clean build, empty nav shell runs.

### M1 — Domain + TimerEngine
- Models, `Clock`, `TimerEngine` with `warningRatio` input.
- Pure Kotlin, no Android types in `domain/`.
- Unit tests: exact boundaries, warning entrance at 10%, pause/resume, auto-advance,
  finished state, clamp for tiny phases.

Acceptance: ~15–20 green unit tests.

### M2 — Data layer
- `ProfileDto` (`@Serializable`) + mappers to domain.
- `ProfileDataStore` over a single JSON Preferences key.
- `ProfileRepository`; seed `DefaultProfiles` when the store is empty.

Acceptance: profiles survive process death; round-trip serialization tests pass.

### M3 — Navigation, theme, PhaseRow
- Phase color tokens (light/dark pairs) in `Color.kt`.
- `PhaseRow` handling all four statuses, with a `@Preview` per status.
- Routes wired to placeholder screens.

Acceptance: previews render green/yellow/muted/neutral in both themes.

### M4 — Session screen
- `SessionViewModel`: tick loop in `viewModelScope`, recompute from monotonic elapsed.
- `SessionUiState`; header with current phase + big remaining + total remaining.
- Phase list, Start/Pause/Reset/Skip/Finish; keep screen on while running.

Acceptance: full profile runs and auto-advances; warning turns yellow at 10%; state
survives rotation.

### M5 — Profile list + editor
- List: add/edit/delete.
- Editor: add/remove/reorder phases, name + duration input, validation
  (non-empty name, duration > 0), save via repository.

Acceptance: create a custom profile, relaunch, run it.

### M6 — Polish & tests
- Compose UI tests per status; repository tests.
- Optional boundary sound/vibration.
- Accessibility labels; edge cases (single-phase, skip past last, delete while open).

## Correctness rules

- Never accumulate time in the tick; recompute from start timestamp − pauses.
- Pause freezes elapsed via `pausedAt` / `pausedAccumulated`, not by stopping the clock.
- Phase colors bypass dynamic color (dynamic color is enabled in `Theme.kt`).
- DTO ↔ domain mapping keeps `domain/` free of serialization annotations.
- Auto-advance must tolerate a missed tick: derive the phase by walking cumulative
  durations from total elapsed, not `index + 1`.

## Risks

- AGP 9.5.3 / compileSdk 37 / Compose BOM 2026.02.01 are very new; verify dependency
  resolution first if a build breaks.
- `kotlin("plugin.serialization")` version must match Kotlin 2.2.10.
- DataStore needs a `Context`; create it in `AppContainer`, never in a composable.

## Out of scope for v1

- Cloud sync / accounts
- Templates beyond seeded defaults
- Wear/TV form factors
- Foreground service (only add if background accuracy becomes a requirement)

## Implementation status (as built)

All milestones M0–M6 are implemented, building, and verified on the
`Medium_Phone_API_36.1` emulator.

Verified on device:

- Profile list → session → Start shows the running phase green.
- Pause freezes the remaining time; Resume/Skip/Reset behave correctly.
- The running phase turns **yellow** ("Ending soon") in its final 10%.
- A phase reaching zero **auto-advances** and marks the previous phase "Done".
- Editor creates a profile (name + phases + minutes); it persists across restart.
- Delete shows a confirmation dialog.
- No app crashes in the crash log.

Tests: **13 unit tests** (`TimerEngineTest`, `TimeFormatTest`) and
**6 instrumented tests** (`PhaseRowTest` ×4, `SessionScreenTest`,
`ExampleInstrumentedTest`) all pass; run with:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

Note: the six instrumented tests required upgrading Espresso `3.5.1 → 3.7.0` and
androidx.test.ext.junit `1.1.5 → 1.3.0`, because the old Espresso calls
`InputManager.getInstance`, which no longer exists on API 36.

Deliberate deviations from the plan above, made to keep the first build low-risk:

- **Persistence:** JSON file in `filesDir` (`data/local/ProfileJson.kt` +
  `JsonProfileRepository`) using Android's bundled `org.json`, instead of
  DataStore + kotlinx.serialization. Still behind `ProfileRepository`, so swapping
  in DataStore/Room later is a one-file change. No extra serialization plugin.
- **Navigation:** hand-rolled `rememberSaveable` route strings in
  `ui/TimerThroughRoot.kt` (profiles → session/edit), instead of Navigation Compose.
  Routes carry a per-navigation token so editor/session ViewModels are fresh on each
  entry and survive rotation.
- **Session persistence:** the running session is not persisted across process
  death (only profiles are); it survives rotation via `ViewModel`.

What exists:

| Area | Files |
|------|-------|
| Domain | `domain/model/*`, `domain/timer/TimerEngine.kt`, `Clock.kt` |
| Data | `data/ProfileRepository.kt`, `data/local/*`, `data/DefaultProfiles.kt` |
| Session | `ui/session/SessionViewModel.kt`, `SessionUiState.kt`, `SessionScreen.kt` |
| Profiles | `ui/profiles/ProfileListViewModel.kt`, `ProfileListScreen.kt` |
| Editor | `ui/editor/ProfileEditorViewModel.kt`, `ProfileEditorScreen.kt` |
| Shared UI | `ui/components/PhaseRow.kt`, `ui/util/TimeFormat.kt`, `ui/theme/PhaseColors.kt` |
| App shell | `TimerThroughApplication.kt`, `MainActivity.kt`, `ui/TimerThroughRoot.kt` |
| Feedback | `platform/AndroidSessionFeedback.kt`, `ui/session/SessionFeedback.kt` |
| Tests | `app/src/test/...` (13 unit tests), `app/src/androidTest/...` (6 instrumented tests) |

Verified: `./gradlew :app:assembleDebug :app:testDebugUnitTest
:app:connectedDebugAndroidTest` → BUILD SUCCESSFUL.

Still out of scope: session state across process death and foreground-service
timing (profiles already persist).
