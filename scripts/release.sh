#!/usr/bin/env bash
#
# Release TimePhaser: bump version, run checks, commit, tag and push.
#
#   ./scripts/release.sh <version>     e.g. ./scripts/release.sh 1.3.0
#
# Must be run on a clean 'main' branch. Pushing the tag triggers the GitHub Actions
# release workflow (tests, signed APK, GitHub Release).
#
set -euo pipefail

VERSION="${1:-}"
if [[ ! "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Usage: $0 <major.minor.patch>   e.g. $0 1.3.0" >&2
    exit 1
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

GRADLE_FILE="app/build.gradle.kts"
TAG="v$VERSION"

if [[ -n "$(git status --porcelain)" ]]; then
    echo "Working tree is not clean. Commit or stash changes first." >&2
    exit 1
fi

BRANCH="$(git rev-parse --abbrev-ref HEAD)"
if [[ "$BRANCH" != "main" ]]; then
    echo "Release must be cut from 'main' (current branch: $BRANCH)." >&2
    exit 1
fi

if git rev-parse -q --verify "refs/tags/$TAG" >/dev/null; then
    echo "Tag $TAG already exists." >&2
    exit 1
fi

python3 - "$GRADLE_FILE" "$VERSION" <<'PY'
import re
import sys

path, version = sys.argv[1], sys.argv[2]
text = open(path).read()
code_match = re.search(r"versionCode = (\d+)", text)
if not code_match:
    raise SystemExit(f"versionCode not found in {path}")
new_code = int(code_match.group(1)) + 1
text = re.sub(r"versionCode = \d+", f"versionCode = {new_code}", text, count=1)
text = re.sub(r'versionName = "[^"]+"', f'versionName = "{version}"', text, count=1)
open(path, "w").write(text)
print(f"versionCode -> {new_code}, versionName -> {version}")
PY

./rules/check-kotlin-rules.sh app/src
./gradlew :app:testDebugUnitTest --console=plain

git add "$GRADLE_FILE"
git commit -m "Bump version to $VERSION"
git push origin main
git tag -a "$TAG" -m "TimePhaser $VERSION"
git push origin "$TAG"

echo "Released $TAG. Watch the workflow:"
echo "  gh run list --repo AShynkevich/time-phaser --workflow release.yml --limit 1"
