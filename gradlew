#!/usr/bin/env sh
set -eu
VERSION=8.11.1
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/caches/gary-bootstrap"
DIST="$BASE/gradle-$VERSION"
if [ ! -x "$DIST/bin/gradle" ]; then
  mkdir -p "$BASE"
  ZIP="$BASE/gradle-$VERSION-bin.zip"
  if [ ! -f "$ZIP" ]; then
    echo "Descargando Gradle $VERSION (se reutilizará en compilaciones futuras)..."
    if command -v curl >/dev/null 2>&1; then curl -fL --retry 3 "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
    else wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"; fi
  fi
  unzip -q -o "$ZIP" -d "$BASE"
fi
exec "$DIST/bin/gradle" "$@"
