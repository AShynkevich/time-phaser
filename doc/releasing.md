# Releasing the APK

Signed release builds and tag-driven publication are handled by
[`.github/workflows/release.yml`](../.github/workflows/release.yml). This follows the
`android-release` skill in `.claude/skills/`.

## 1. Create the keystore once

Keep it and its passwords outside the repository and back them up. Losing the keystore
means installed users can never receive an update.

```bash
mkdir -p keystore
keytool -genkeypair -v \
  -keystore keystore/release.jks \
  -alias timerthrough -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass "<store-password>" -keypass "<key-password>" \
  -dname "CN=TimePhaser, O=<owner>, C=<country>"
```

## 2. Local signed builds (optional)

Create `keystore.properties` in the project root. It is gitignored and the
`guard-sensitive-files` hook refuses edits to it.

```properties
storeFile=keystore/release.jks
storePassword=<store-password>
keyAlias=timerthrough
keyPassword=<key-password>
```

Without the file, `assembleRelease` still builds — just unsigned.

## 3. Repository secrets

Add these under **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | `base64 -i keystore/release.jks \| tr -d '\n'` |
| `KEYSTORE_PASSWORD` | store password (used for both store and key) |
| `KEY_ALIAS` | `timerthrough` |

## 4. Cut a release

One command from a clean `main` (after merging the release branch):

```bash
./scripts/release.sh 1.3.0
```

It bumps `versionCode` (+1) and `versionName`, runs the rules checker and unit tests,
commits and pushes `main`, creates the annotated tag and pushes it — which triggers
the workflow.

Or do it by hand:

1. Bump `versionCode` (monotonically increasing) and `versionName` in
   [`app/build.gradle.kts`](../app/build.gradle.kts).
2. Merge to `main`.
3. Tag and push:

   ```bash
   git tag -a v1.3.0 -m "TimePhaser 1.3.0"
   git push origin v1.3.0
   ```

The workflow runs unit tests, rebuilds the keystore from secrets, runs
`:app:assembleRelease`, uploads the APK as a workflow artifact, and — for `v*` tags —
attaches it to a GitHub Release with generated notes. `workflow_dispatch` builds the
artifact without creating a release.

## 5. Verify the artifact

```bash
apksigner verify --print-certs app-release.apk
aapt2 dump badging app-release.apk | head -1
```

If the certificate differs from the previous release, Android rejects the update —
that means the keystore or password changed, not that the build is broken.
