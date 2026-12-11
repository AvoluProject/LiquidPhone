# LiquidPhone

Liquid Glass controls for Samsung Phone on One UI 8+ (Android 15/16+).

## What this project does

- LSPosed/Xposed module scoped to `com.samsung.android.dialer` and `com.samsung.android.incallui`.
- Hooks Phone activities and styles eligible native buttons, switches and seek bars.
- Applies a translucent app-window navigation bar tint and divider treatment.
- Includes a master app with per-component switches, visual tuning, animation presets and real Backdrop-based previews.
- Uses the original `LiquidToggle`, `LiquidSlider`, `LiquidButton` and helper sources from Kyant0/AndroidLiquidGlass 2.0.1 without rewriting those components. Backdrop 2.0.1 is consumed from Maven Central.

## Important implementation boundary

Samsung Phone is a native View-based app, while the supplied Liquid Glass components are Compose components. The master app and its previews use the original Backdrop engine and components. The Xposed adapter styles existing native Phone controls with a glass drawable and native tint APIs; it does not falsely claim that a Compose backdrop shader is being rendered inside every Samsung View. Android's system navigation bar is owned by SystemUI, so this module can tint the Phone window's navigation bar, not replace SystemUI globally.

## Install / activate

1. Install the APK.
2. Enable **LiquidPhone** in LSPosed.
3. Scope it to Samsung Phone (`com.samsung.android.dialer`). Add Samsung InCall UI (`com.samsung.android.incallui`) for in-call controls.
4. Open LiquidPhone, configure the switches and glass tuning, then tap **Apply & restart Phone**.
5. Reopen Phone.

Root is required for the Apply button's force-stop command. The module still needs LSPosed enabled and scoped to the target package.

## Build

GitHub Actions builds a debug APK on every push to `main`. The workflow imports the exact high-level component/helper source files from the 2.0.1 upstream commit before compiling.

## Upstream credits and license

The Backdrop engine and imported component sources are from [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), release 2.0.1, Apache-2.0. The upstream license is retained in `LICENSE-AndroidLiquidGlass`.

LiquidPhone adapter and master app: AvoluProject.
