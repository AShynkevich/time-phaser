# iOS / Kotlin Multiplatform spike

Branch: `feature/ios-kmp`

This branch validates the iOS toolchain without changing the Android app behaviour.
It is intentionally a first slice, not a shippable iOS app yet.

## What is in place

- New `:shared` Kotlin Multiplatform module (`shared/`) with:
  - `jvm()` target consumed by the Android app (same package names, no import changes),
  - `iosArm64`, `iosSimulatorArm64`, `iosX64` targets.
- Moved pure logic into `shared/src/commonMain`:
  - `domain/model/*` (Phase, TimerProfile, PhaseStatus),
  - `domain/timer/*` (Clock, TimerEngine),
  - `ui/util/*` (DurationInput, TimeFormat — rewritten without `java.util.Locale`).
- Android app now depends on `implementation(project(":shared"))`; debug build and unit
  tests pass unchanged.
- `.github/workflows/ios.yml` builds the iOS `XCFramework` on a GitHub `macos-15`
  runner (Xcode is preinstalled there) and uploads it as an artifact. No local Xcode
  required for this step.

## What is not here yet

- **No Xcode iOS app project** and therefore no `.ipa`. The next iteration adds a
  minimal SwiftUI (or Compose Multiplatform) iOS app that links `shared.xcframework`.
- **No iOS signing** — certificates, provisioning profiles, TestFlight/App Store
  upload belong in the macOS CI job once the app target exists.
- **Android-only pieces intentionally left in `app/` for now:** Compose UI,
  ViewModels, JSON persistence, `ProfileCopy` (uses `java.util.UUID`), sound/vibration.

## How to test

Locally (Android only):

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

iOS framework (requires macOS + Xcode):

```bash
./gradlew :shared:linkReleaseFrameworkIosArm64 \
  :shared:linkReleaseFrameworkIosSimulatorArm64 \
  :shared:linkReleaseFrameworkIosX64
xcodebuild -create-xcframework \
  -framework shared/build/bin/iosArm64/releaseFramework/shared.framework \
  -framework shared/build/bin/iosSimulatorArm64/releaseFramework/shared.framework \
  -framework shared/build/bin/iosX64/releaseFramework/shared.framework \
  -output shared/build/XCFrameworks/shared.xcframework
```

In GitHub Actions: push to `feature/ios-kmp` or run the **iOS** workflow manually.

## Next steps

1. Add an `iosApp/` Xcode project (SwiftUI skeleton first) linking the XCFramework.
2. Move `Clock`, persistence, and sound/vibration behind `expect`/`actual`.
3. Decide between SwiftUI and Compose Multiplatform for the shared UI.
4. Add macOS CI signing (certificate + profile secrets) and TestFlight upload.
