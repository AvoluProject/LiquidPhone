package io.github.avoluproject.liquidphone

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.CompoundButton
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

internal data class LiquidPhoneSettings(
    val enabled: Boolean = true,
    val navigationBar: Boolean = true,
    val buttons: Boolean = true,
    val switches: Boolean = true,
    val sliders: Boolean = true,
    val dialPad: Boolean = true,
    val inCallControls: Boolean = true,
    val surfaceAlpha: Float = 0.24f,
    val borderStrength: Float = 0.62f,
    val cornerRadiusDp: Float = 24f,
    val accentColor: Int = 0xFF69CFFF.toInt(),
    val motionPreset: Int = 0,
    val blurRadiusDp: Float = 8f,
    val refractionHeightDp: Float = 14f,
    val refractionAmountDp: Float = 26f,
    val selectedApps: Set<String> = emptySet()
)

internal object LiquidPhoneSettingsStore {
    const val PREFS_NAME = "liquidphone"

    fun read(context: android.content.Context): LiquidPhoneSettings {
        val p = context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
        return LiquidPhoneSettings(
            enabled = p.getBoolean("enabled", true),
            navigationBar = p.getBoolean("navigation_bar", true),
            buttons = p.getBoolean("buttons", true),
            switches = p.getBoolean("switches", true),
            sliders = p.getBoolean("sliders", true),
            dialPad = p.getBoolean("dial_pad", true),
            inCallControls = p.getBoolean("in_call_controls", true),
            surfaceAlpha = p.getFloat("surface_alpha", 0.24f),
            borderStrength = p.getFloat("border_strength", 0.62f),
            cornerRadiusDp = p.getFloat("corner_radius_dp", 24f),
            accentColor = p.getInt("accent_color", 0xFF69CFFF.toInt()),
            motionPreset = p.getInt("motion_preset", 0),
            blurRadiusDp = p.getFloat("blur_radius_dp", 8f),
            refractionHeightDp = p.getFloat("refraction_height_dp", 14f),
            refractionAmountDp = p.getFloat("refraction_amount_dp", 26f),
            selectedApps = p.getStringSet("selected_apps", emptySet())?.toSet().orEmpty()
        )
    }

    fun persist(context: android.content.Context, s: LiquidPhoneSettings): Boolean {
        val saved = context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
            .edit()
            .putBoolean("enabled", s.enabled)
            .putBoolean("navigation_bar", s.navigationBar)
            .putBoolean("buttons", s.buttons)
            .putBoolean("switches", s.switches)
            .putBoolean("sliders", s.sliders)
            .putBoolean("dial_pad", s.dialPad)
            .putBoolean("in_call_controls", s.inCallControls)
            .putFloat("surface_alpha", s.surfaceAlpha.coerceIn(0.08f, 0.48f))
            .putFloat("border_strength", s.borderStrength.coerceIn(0.1f, 1f))
            .putFloat("corner_radius_dp", s.cornerRadiusDp.coerceIn(8f, 36f))
            .putInt("accent_color", s.accentColor)
            .putInt("motion_preset", s.motionPreset.coerceIn(0, 2))
            .putFloat("blur_radius_dp", s.blurRadiusDp.coerceIn(0f, 24f))
            .putFloat("refraction_height_dp", s.refractionHeightDp.coerceIn(2f, 28f))
            .putFloat("refraction_amount_dp", s.refractionAmountDp.coerceIn(4f, 42f))
            .putStringSet("selected_apps", s.selectedApps.toSet())
            .commit()

        runCatching {
            val data = java.io.File(context.applicationInfo.dataDir)
            val prefsDir = java.io.File(data, "shared_prefs")
            val prefsFile = java.io.File(prefsDir, "$PREFS_NAME.xml")
            data.setExecutable(true, false)
            prefsDir.setExecutable(true, false)
            prefsFile.setReadable(true, false)
        }
        return saved
    }
}

class LiquidPhoneEntry : IXposedHookLoadPackage {
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != PHONE_PACKAGE && lpparam.packageName != INCALL_PACKAGE) return
        PhoneHooks.install(lpparam.packageName)
    }

    companion object {
        const val MODULE_PACKAGE = "io.github.avoluproject.liquidphone"
        const val PHONE_PACKAGE = "com.samsung.android.dialer"
        const val INCALL_PACKAGE = "com.samsung.android.incallui"
    }
}

private object PhoneHooks {
    private const val TAG = "LiquidPhone"

    fun install(packageName: String) {
        val startupSettings = readSettings() ?: return
        val isBuiltInTarget =
            packageName == LiquidPhoneEntry.PHONE_PACKAGE ||
            packageName == LiquidPhoneEntry.INCALL_PACKAGE
        if (!startupSettings.enabled || (!isBuiltInTarget && packageName !in startupSettings.selectedApps)) {
            return
        }
        try {
            val activityHook = object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val activity = param.thisObject as? Activity ?: return
                    applyToActivity(activity, packageName)
                }
            }

            XposedHelpers.findAndHookMethod(Activity::class.java, "onCreate", Bundle::class.java, activityHook)
            XposedHelpers.findAndHookMethod(Activity::class.java, "onResume", activityHook)

            XposedHelpers.findAndHookMethod(
                Window::class.java,
                "setNavigationBarColor",
                Int::class.javaPrimitiveType!!,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val settings = readSettings() ?: return
                        if (settings.enabled && settings.navigationBar) {
                            param.args[0] = navigationColor(settings)
                        }
                    }
                }
            )

            // Keep hooks at the Activity lifecycle boundary. Styling every setBackground/addView
            // call causes excessive re-entry in Samsung's custom Phone UI and can destabilize it.
            XposedBridge.log("$TAG: hooks installed for $packageName")
        } catch (t: Throwable) {
            XposedBridge.log(TAG + ": hook installation failed for " + packageName + ": " + t.stackTraceToString())
        }
    }

    private fun applyToActivity(activity: Activity, packageName: String) {
        val settings = readSettings() ?: return
        if (!settings.enabled || activity.isFinishing) return

        if (settings.navigationBar) {
            runCatching {
                val window = activity.window
                window.navigationBarColor = navigationColor(settings)
                if (Build.VERSION.SDK_INT >= 28) {
                    window.navigationBarDividerColor = Color.argb((settings.borderStrength * 145f).toInt(), 255, 255, 255)
                }
                if (Build.VERSION.SDK_INT >= 29) {
                    window.isNavigationBarContrastEnforced = false
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    window.decorView.systemUiVisibility =
                        window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
                }
            }
        }

        val root = activity.window.decorView
        root.post {
            if (!activity.isFinishing && !activity.isDestroyed) {
                // Capture the actual Phone window before installing glass surfaces.
                // Backdrop's original refraction shader samples this window image per native control.
                val snapshot = captureWindowBackdrop(root)
                styleTree(root, settings, packageName, root, snapshot)
                // Samsung inflates some call controls after the first frame.
                root.postDelayed({
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        styleTree(root, settings, packageName, root, snapshot)
                    }
                }, 350L)
            }
        }
    }

    private fun captureWindowBackdrop(root: View): Bitmap? {
        if (root.width <= 0 || root.height <= 0) return null
        return runCatching {
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { bitmap ->
                root.draw(Canvas(bitmap))
            }
        }.onFailure {
            XposedBridge.log("$TAG: window backdrop capture failed: $it")
        }.getOrNull()
    }

    private fun styleTree(
        node: View,
        settings: LiquidPhoneSettings,
        packageName: String,
        windowRoot: View,
        snapshot: Bitmap?
    ) {
        if (!settings.enabled) return
        runCatching { styleView(node, settings, packageName, windowRoot, snapshot) }
            .onFailure { XposedBridge.log("$TAG: skipped unsupported View: $it") }
        if (node is ViewGroup) {
            for (index in 0 until node.childCount) {
                val child = node.getChildAt(index) ?: continue
                styleTree(child, settings, packageName, windowRoot, snapshot)
            }
        }
    }

    private fun styleView(
        view: View,
        s: LiquidPhoneSettings,
        packageName: String,
        windowRoot: View,
        snapshot: Bitmap?
    ) {
        if (!s.enabled) return

        when (view) {
            is SeekBar -> {
                if (!s.sliders) return
                val accent = ColorStateList.valueOf(s.accentColor)
                val track = ColorStateList.valueOf(Color.argb(90, 235, 245, 255))
                view.progressTintList = accent
                view.progressBackgroundTintList = track
                view.thumbTintList = ColorStateList.valueOf(Color.WHITE)
                applyGlassBackground(view, s, windowRoot, snapshot)
                return
            }
            is CompoundButton -> {
                if (!s.switches) return
                val accent = ColorStateList.valueOf(s.accentColor)
                val unchecked = ColorStateList.valueOf(Color.argb(105, 225, 235, 248))
                if (view is Switch) {
                    view.thumbTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(Color.WHITE, Color.rgb(215, 222, 232))
                    )
                    view.trackTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(s.accentColor, Color.argb(105, 225, 235, 248))
                    )
                } else {
                    view.buttonTintList = accent
                    runCatching { XposedHelpers.callMethod(view, "setThumbTintList", accent) }
                    runCatching { XposedHelpers.callMethod(view, "setTrackTintList", unchecked) }
                }
                applyGlassBackground(view, s, windowRoot, snapshot)
                return
            }
        }

        if (!isButtonCandidate(view)) return
        val idName = resourceName(view)
        val isDialKey = idName.contains("dialpad") || idName.contains("keypad") ||
            view.javaClass.name.contains("Dialpad", ignoreCase = true) ||
            view.javaClass.name.contains("Keypad", ignoreCase = true)

        if (isDialKey && !s.dialPad) return
        if (!isDialKey && packageName == LiquidPhoneEntry.INCALL_PACKAGE && !s.inCallControls) return
        if (!isDialKey && packageName == LiquidPhoneEntry.PHONE_PACKAGE && !s.buttons) return
        applyGlassBackground(view, s, windowRoot, snapshot)
    }

    private fun isButtonCandidate(view: View): Boolean {
        if (!(view.isClickable || view.isLongClickable)) return false
        if (view is Button || view is ImageButton) return true
        val className = view.javaClass.name.lowercase()
        val idName = resourceName(view)
        val markers = listOf("button", "dialpad", "keypad", "call_action", "answer", "end_call", "reject", "hangup", "tab", "action_button")
        if (markers.any { className.contains(it) || idName.contains(it) }) return true
        return view is TextView && view.width > 0 && view.height >= 32f * view.resources.displayMetrics.density
    }

    private fun resourceName(view: View): String {
        if (view.id == View.NO_ID) return ""
        return runCatching { view.resources.getResourceEntryName(view.id).lowercase() }.getOrDefault("")
    }

    private fun applyGlassBackground(
        view: View,
        settings: LiquidPhoneSettings,
        windowRoot: View,
        snapshot: Bitmap?
    ) {
        if (view.background is NativeGlassDrawable) return
        val viewLocation = IntArray(2)
        val rootLocation = IntArray(2)
        view.getLocationOnScreen(viewLocation)
        windowRoot.getLocationOnScreen(rootLocation)
        val originX = (viewLocation[0] - rootLocation[0]).toFloat()
        val originY = (viewLocation[1] - rootLocation[1]).toFloat()
        view.background = NativeGlassDrawable(
            settings = settings,
            density = view.resources.displayMetrics.density,
            backdropBitmap = snapshot,
            backdropOriginX = originX,
            backdropOriginY = originY
        )
        view.invalidate()
    }

    private fun navigationColor(settings: LiquidPhoneSettings): Int {
        val alpha = (105f + settings.surfaceAlpha * 210f).toInt().coerceIn(80, 210)
        return Color.argb(alpha, 12, 19, 34)
    }

    private fun readSettings(): LiquidPhoneSettings? {
        return runCatching {
            val prefs = XSharedPreferences(LiquidPhoneEntry.MODULE_PACKAGE, LiquidPhoneSettingsStore.PREFS_NAME)
            prefs.reload()
            LiquidPhoneSettings(
                enabled = prefs.getBoolean("enabled", true),
                navigationBar = prefs.getBoolean("navigation_bar", true),
                buttons = prefs.getBoolean("buttons", true),
                switches = prefs.getBoolean("switches", true),
                sliders = prefs.getBoolean("sliders", true),
                dialPad = prefs.getBoolean("dial_pad", true),
                inCallControls = prefs.getBoolean("in_call_controls", true),
                surfaceAlpha = prefs.getFloat("surface_alpha", 0.24f).coerceIn(0.08f, 0.48f),
                borderStrength = prefs.getFloat("border_strength", 0.62f).coerceIn(0.1f, 1f),
                cornerRadiusDp = prefs.getFloat("corner_radius_dp", 24f).coerceIn(8f, 36f),
                accentColor = prefs.getInt("accent_color", 0xFF69CFFF.toInt()),
                motionPreset = prefs.getInt("motion_preset", 0).coerceIn(0, 2),
                blurRadiusDp = prefs.getFloat("blur_radius_dp", 8f).coerceIn(0f, 24f),
                refractionHeightDp = prefs.getFloat("refraction_height_dp", 14f).coerceIn(2f, 28f),
                refractionAmountDp = prefs.getFloat("refraction_amount_dp", 26f).coerceIn(4f, 42f),
                selectedApps = prefs.getStringSet("selected_apps", emptySet())?.toSet().orEmpty()
            )
        }.onFailure {
            XposedBridge.log(TAG + ": cannot read preferences: " + it.message)
        }.getOrNull()
    }
}

private class NativeGlassDrawable(
    private val settings: LiquidPhoneSettings,
    density: Float,
    backdropBitmap: Bitmap?,
    private val backdropOriginX: Float,
    private val backdropOriginY: Float
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val radius = settings.cornerRadiusDp * density
    private val densityForStroke = density
    private var drawableAlpha = 255
    private var pressed = false

    // API 33+ RuntimeShader is the Android native path for the original Backdrop refraction formula.
    private val refractionShader: RuntimeShader? = if (
        Build.VERSION.SDK_INT >= 33 && backdropBitmap != null
    ) {
        runCatching {
            RuntimeShader(BackdropNativeShader.SOURCE).apply {
                setInputShader(
                    "content",
                    BitmapShader(backdropBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                )
            }
        }.onFailure {
            XposedBridge.log("LiquidPhone: AGSL refraction shader unavailable: $it")
        }.getOrNull()
    } else {
        null
    }

    override fun draw(canvas: Canvas) {
        rect.set(bounds)
        if (rect.isEmpty) return

        val highlightAlpha = (settings.borderStrength * if (pressed) 185f else 125f)
            .toInt().coerceIn(0, 220) * drawableAlpha / 255

        paint.style = Paint.Style.FILL
        val shader = refractionShader
        if (shader != null) {
            shader.setFloatUniform("size", rect.width(), rect.height())
            shader.setFloatUniform("origin", backdropOriginX + rect.left, backdropOriginY + rect.top)
            shader.setFloatUniform("cornerRadii", radius, radius, radius, radius)
            shader.setFloatUniform("refractionHeight", settings.refractionHeightDp * densityForStroke)
            shader.setFloatUniform("refractionAmount", settings.refractionAmountDp * densityForStroke)
            shader.setFloatUniform("depthEffect", 1f)
            paint.shader = shader
            paint.alpha = drawableAlpha
            canvas.drawRoundRect(rect, radius, radius, paint)
            paint.shader = null
            paint.alpha = 255

            // A restrained translucent film sits above the refracted window pixels.
            paint.color = Color.argb(
                ((settings.surfaceAlpha + if (pressed) 0.08f else 0f).coerceIn(0.04f, 0.48f) * 255f).toInt() * drawableAlpha / 255,
                245, 250, 255
            )
            canvas.drawRoundRect(rect, radius, radius, paint)
        } else {
            // Older Android versions keep a safe, non-crashing translucent fallback.
            val alpha = (settings.surfaceAlpha.coerceIn(0.05f, 0.48f) * 255f).toInt() * drawableAlpha / 255
            paint.shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                Color.argb(alpha, 245, 250, 255),
                Color.argb((alpha * 0.55f).toInt(), 75, 105, 145),
                Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, radius, radius, paint)
            paint.shader = null
        }

        val inset = maxOf(1f, densityForStroke)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = maxOf(0.7f * densityForStroke, 0.8f)
        paint.color = Color.argb(highlightAlpha, 255, 255, 255)
        canvas.drawRoundRect(rect, radius, radius, paint)

        val inner = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
        if (inner.width() > 0f && inner.height() > 0f) {
            paint.strokeWidth = 0.55f * densityForStroke
            paint.color = Color.argb((highlightAlpha * 0.32f).toInt(), 255, 255, 255)
            canvas.drawRoundRect(inner, maxOf(0f, radius - inset), maxOf(0f, radius - inset), paint)
        }

        if (pressed && settings.motionPreset != 2) {
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(30 * drawableAlpha / 255, 255, 255, 255)
            canvas.drawRoundRect(rect, radius, radius, paint)
        }
    }

    override fun setAlpha(alpha: Int) {
        drawableAlpha = alpha.coerceIn(0, 255)
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun isStateful(): Boolean = true

    override fun onStateChange(state: IntArray): Boolean {
        val nowPressed = state.any { it == android.R.attr.state_pressed }
        if (nowPressed == pressed) return false
        pressed = nowPressed
        invalidateSelf()
        return true
    }
}
