# LiquidPhone

Liquid Glass settings and native Phone controls for Samsung One UI 8+.

## What is included

- A full-screen Compose settings app built with the original Backdrop 2.0.1 effect engine.
- Original upstream `LiquidButton`, `LiquidToggle`, `LiquidSlider`, and `LiquidBottomTabs` source files are copied into the build by `scripts/import-liquidglass.sh`.
- The module UI uses Backdrop's real `drawBackdrop`, `lens`, `blur`, `vibrancy`, highlight and shadow APIs, with the upstream wallpaper asset.
- An installed-app picker with search, app icons and stored package targets.
- Per-component Phone settings, lens tuning, surface opacity, corner radius, accent colour and motion presets.
- An LSPosed adapter for Samsung Phone (`com.samsung.android.dialer`), Samsung InCall UI (`com.samsung.android.incallui`) and additional selected packages.

## Native app rendering details

Samsung Phone is a native Android View application. Backdrop's public high-level controls are Compose components, so they cannot simply be assigned as an Android View background. LiquidPhone therefore uses two distinct rendering paths:

1. The LiquidPhone settings and preview UI uses the original Backdrop 2.0.1 Compose renderer directly. Its blur, vibrancy and lens effects operate on the live Compose backdrop.
2. The Xposed adapter captures the target Activity's View tree to a bitmap and feeds that image into an Android RuntimeShader. The native adapter uses the original Backdrop rounded-rectangle refraction formula, with a coordinate-origin bridge for each View. It draws translucent glass and rim highlights over selected native controls.

The native path is genuine AGSL refraction of the captured window image, not a gradient-only imitation. It is a snapshot-based adapter, however: the sampled background is refreshed when the target Activity is resumed/rebuilt, not continuously every frame. It also does not replace every Samsung Phone component or reproduce all Compose Backdrop effects such as the complete interactive highlight system. This distinction is deliberate and should not be described as full live Backdrop rendering inside every native View.

## App picker and LSPosed scope

The Apps page lists launcher-visible installed apps and stores selected package names in LiquidPhone preferences. The picker cannot remotely edit LSPosed's scope database. After selecting an additional package, open LSPosed and add that package to LiquidPhone's scope as well. The built-in suggested scope contains Samsung Phone and Samsung InCall UI.

## Install and activate

1. Install the APK.
2. Enable LiquidPhone in LSPosed.
3. Keep Samsung Phone and Samsung InCall UI in the module scope.
4. For any extra app selected in the Apps page, add that package to the module scope inside LSPosed.
5. Open LiquidPhone, adjust the Module and Studio pages, then tap **Save & restart Phone**.
6. Reopen Samsung Phone.

Root is used only for the optional force-stop/restart action. LSPosed activation and scope are still required for hooks.

## Build

GitHub Actions imports the unchanged upstream Liquid Glass component files and wallpaper from the pinned AndroidLiquidGlass 2.0.1 source, then builds the debug APK. No emulator is used.

## Upstream

The Backdrop engine and components are from [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), version 2.0.1, Apache-2.0. The upstream license is retained as `LICENSE-AndroidLiquidGlass`.

LiquidPhone adapter and settings UI: AvoluProject.
