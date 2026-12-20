#!/usr/bin/env sh
# Lightweight bootstrap wrapper. Downloads the pinned Gradle distribution when needed.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
VERSION=8.13
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/manual/gradle-$VERSION"
if [ ! -x "$BASE/bin/gradle" ]; then
  mkdir -p "$(dirname "$BASE")"
  ZIP="${TMPDIR:-/tmp}/gradle-$VERSION-bin.zip"
  if command -v curl >/dev/null 2>&1; then curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
  elif command -v wget >/dev/null 2>&1; then wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
  else echo 'Necesitas curl o wget para descargar Gradle.' >&2; exit 1; fi
  unzip -q "$ZIP" -d "$(dirname "$BASE")"
fi
exec "$BASE/bin/gradle" -p "$ROOT" "$@"
