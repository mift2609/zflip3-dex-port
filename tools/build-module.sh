#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p dist
ZIP="dist/zflip3-dex-port-$(date +%Y%m%d-%H%M).zip"
# Copy donor APKs if present locally (donor/<PackageName>/<PackageName>.apk)
if compgen -G "donor/*/*.apk" > /dev/null; then
  for apk in donor/*/*.apk; do
    pkg="$(basename "$(dirname "$apk")")"
    mkdir -p "module/system/priv-app/$pkg"
    cp "$apk" "module/system/priv-app/$pkg/$pkg.apk"
  done
fi
(cd module && zip -r "../$ZIP" . -x '*.gitkeep' >/dev/null)
echo "$ZIP"
unzip -l "$ZIP"
