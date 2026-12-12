#!/usr/bin/env bash
set -euo pipefail
readonly UPSTREAM_REF="65ab177"
readonly UPSTREAM_URL="https://github.com/Kyant0/AndroidLiquidGlass/archive/$UPSTREAM_REF.zip"
readonly TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
curl --fail --location --silent --show-error "$UPSTREAM_URL" -o "$TMP_DIR/upstream.zip"
unzip -q "$TMP_DIR/upstream.zip" -d "$TMP_DIR"
UPSTREAM_ROOT="$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
if [[ -z "$UPSTREAM_ROOT" ]]; then
    echo "Could not locate the extracted AndroidLiquidGlass source." >&2
    exit 1
fi
readonly SOURCE="$UPSTREAM_ROOT/app/src/commonMain/kotlin/com/kyant/backdrop/catalog"
readonly APP_SOURCE="app/src/main/java/com/kyant/backdrop/catalog"
mkdir -p "$APP_SOURCE/components" "$APP_SOURCE/utils"
for name in LiquidButton.kt LiquidToggle.kt LiquidSlider.kt LiquidBottomTabs.kt LiquidBottomTab.kt; do
    cp "$SOURCE/components/$name" "$APP_SOURCE/components/$name"
done
for name in DampedDragAnimation.kt InteractiveHighlight.kt DragGestureInspector.kt; do
    cp "$SOURCE/utils/$name" "$APP_SOURCE/utils/$name"
done
mkdir -p app/src/main/res/drawable-nodpi
cp "$UPSTREAM_ROOT/app/src/commonMain/composeResources/drawable/wallpaper_light.webp" app/src/main/res/drawable-nodpi/liquidphone_wallpaper.webp
cp "$UPSTREAM_ROOT/LICENSE" LICENSE-AndroidLiquidGlass
echo "Imported original Backdrop 2.0.1 sources from $UPSTREAM_REF."
