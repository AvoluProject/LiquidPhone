package io.github.avoluproject.liquidphone

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var settings: LiquidPhoneSettings
    private lateinit var statusText: TextView
    private lateinit var applyButton: Button
    private var previewToggle = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settings = LiquidPhoneSettingsStore.read(this)
        window.statusBarColor = Color.rgb(8, 14, 27)
        window.navigationBarColor = Color.rgb(8, 14, 27)
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() and
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
        setContentView(buildScreen())
    }

    private fun buildScreen(): View {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(Color.rgb(8, 14, 27))
            setPadding(0, dp(8), 0, dp(18))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(20))
        }
        scroll.addView(content, ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        addText(content, "LIQUIDPHONE", 12f, Color.rgb(128, 223, 255), true, 3f)
        addText(content, "Samsung Phone, reimagined.", 27f, Color.rgb(244, 248, 255), true, 2f)
        addText(content, "LSPosed module · One UI 8+ · Backdrop 2.0.1", 12f, Color.rgb(158, 173, 195), false, 18f)

        addCard(content) {
            addSettingRow(this, "Master switch", "Enable or pause all Phone hooks.", settings.enabled) {
                settings = settings.copy(enabled = it)
                changed()
            }
        }

        addSection(content, "LIVE PREVIEW")
        addCard(content) {
            addText(this, "Native glass preview", 15f, Color.WHITE, true, 3f)
            addText(this, "This preview uses Android-native drawing so the settings screen stays stable on One UI.", 12f, Color.rgb(158, 173, 195), false, 10f)
            val sample = TextView(this@MainActivity).apply {
                text = "  Incoming call controls  "
                textSize = 14f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = glassBackground(24f)
                setPadding(dp(18), dp(13), dp(18), dp(13))
            }
            addView(sample, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            val sampleRow = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val sampleLabel = TextView(this@MainActivity).apply {
                text = "Preview toggle"
                textSize = 13f
                setTextColor(Color.rgb(244, 248, 255))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            sampleRow.addView(sampleLabel)
            val demo = Switch(this@MainActivity).apply {
                isChecked = previewToggle
                thumbTintList = switchThumbTint()
                trackTintList = switchTrackTint()
                setOnCheckedChangeListener { _, checked -> previewToggle = checked }
            }
            sampleRow.addView(demo)
            addView(sampleRow)
        }

        addSection(content, "HOOK TARGETS")
        addCard(content) {
            addSettingRow(this, "Phone window navigation bar", "Tint the navigation bar owned by the Phone window.", settings.navigationBar) {
                settings = settings.copy(navigationBar = it); changed()
            }
            addSettingRow(this, "Native buttons and actions", "Call actions and clickable controls.", settings.buttons) {
                settings = settings.copy(buttons = it); changed()
            }
            addSettingRow(this, "Dial pad keys", "Apply the glass treatment to keypad keys.", settings.dialPad) {
                settings = settings.copy(dialPad = it); changed()
            }
            addSettingRow(this, "Switches and toggles", "Tint native Switch and CompoundButton widgets.", settings.switches) {
                settings = settings.copy(switches = it); changed()
            }
            addSettingRow(this, "Sliders", "Tint native SeekBar tracks and thumbs.", settings.sliders) {
                settings = settings.copy(sliders = it); changed()
            }
            addSettingRow(this, "In-call controls", "Apply to controls inside Samsung InCall UI.", settings.inCallControls) {
                settings = settings.copy(inCallControls = it); changed()
            }
        }

        addSection(content, "GLASS MATERIAL")
        addCard(content) {
            addSliderRow(this, "Surface opacity", (settings.surfaceAlpha * 100).toInt(), 8, 48, "%") {
                settings = settings.copy(surfaceAlpha = it / 100f); changed()
            }
            addSliderRow(this, "Rim highlight", (settings.borderStrength * 100).toInt(), 10, 100, "%") {
                settings = settings.copy(borderStrength = it / 100f); changed()
            }
            addSliderRow(this, "Corner radius", settings.cornerRadiusDp.toInt(), 8, 36, " dp") {
                settings = settings.copy(cornerRadiusDp = it.toFloat()); changed()
            }
            addText(this, "Accent colour", 14f, Color.WHITE, true, 8f)
            val colors = listOf(
                0xFF69CFFF.toInt(), 0xFF8B8CFF.toInt(),
                0xFF71DEB5.toInt(), 0xFFFFA6CB.toInt()
            )
            val colorRow = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            colors.forEach { color ->
                val chip = View(this@MainActivity).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(color)
                        setStroke(dp(if (settings.accentColor == color) 2 else 1),
                            if (settings.accentColor == color) Color.WHITE else 0x55FFFFFF)
                    }
                    setOnClickListener {
                        settings = settings.copy(accentColor = color)
                        changed()
                        rebuild()
                    }
                }
                val lp = LinearLayout.LayoutParams(dp(34), dp(34))
                lp.marginEnd = dp(14)
                colorRow.addView(chip, lp)
            }
            addView(colorRow)

            addText(this, "Motion profile", 14f, Color.WHITE, true, 8f)
            val motionRow = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            listOf("Liquid", "Soft", "Static").forEachIndexed { index, label ->
                val chip = TextView(this@MainActivity).apply {
                    text = label
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(dp(14), dp(9), dp(14), dp(9))
                    background = GradientDrawable().apply {
                        cornerRadius = dp(18).toFloat()
                        setColor(if (settings.motionPreset == index) 0x553E9EC7 else 0x332C3B52)
                        setStroke(dp(1), if (settings.motionPreset == index) 0xFF7EDCFF.toInt() else 0x33FFFFFF)
                    }
                    setOnClickListener {
                        settings = settings.copy(motionPreset = index)
                        changed()
                        rebuild()
                    }
                }
                val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.marginEnd = dp(8)
                motionRow.addView(chip, lp)
            }
            addView(motionRow)
        }

        addCard(content) {
            statusText = TextView(this@MainActivity).apply {
                text = "Changes are local until you apply them."
                textSize = 12f
                setTextColor(Color.rgb(158, 173, 195))
                maxLines = 2
            }
            addView(statusText)
            applyButton = Button(this@MainActivity).apply {
                text = "Apply & restart Phone"
                isAllCaps = false
                textSize = 14f
                setTextColor(Color.WHITE)
                background = glassBackground(20f)
                setOnClickListener { applyAndRestart() }
            }
            addView(applyButton, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
            ))
        }

        addText(content, "LSPosed scope: com.samsung.android.dialer · com.samsung.android.incallui",
            10f, Color.rgb(158, 173, 195), false, 0f)
        return scroll
    }

    private fun addCard(parent: LinearLayout, content: LinearLayout.() -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glassBackground(26f)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            content()
        }
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(16)
        parent.addView(card, lp)
    }

    private fun addSection(parent: LinearLayout, title: String) {
        addText(parent, title, 11f, Color.rgb(158, 173, 195), true, 9f)
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, color: Int, bold: Boolean, bottom: Float) {
        val view = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            letterSpacing = if (size <= 12f) 0.08f else 0f
        }
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(bottom.toInt())
        parent.addView(view, lp)
    }

    private fun addSettingRow(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        checked: Boolean,
        onChange: (Boolean) -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        addText(texts, title, 14f, Color.rgb(244, 248, 255), true, 2f)
        addText(texts, subtitle, 11f, Color.rgb(158, 173, 195), false, 0f)
        row.addView(texts)
        val toggle = Switch(this).apply {
            isChecked = checked
            thumbTintList = switchThumbTint()
            trackTintList = switchTrackTint()
            setOnCheckedChangeListener { _, value -> onChange(value) }
        }
        row.addView(toggle)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(12)
        parent.addView(row, lp)
    }

    private fun addSliderRow(
        parent: LinearLayout,
        title: String,
        current: Int,
        minValue: Int,
        maxValue: Int,
        suffix: String,
        onChange: (Int) -> Unit
    ) {
        val block = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val name = TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(Color.rgb(244, 248, 255))
        }
        val value = TextView(this).apply {
            text = "$current$suffix"
            textSize = 12f
            setTextColor(Color.rgb(185, 199, 218))
        }
        labels.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        labels.addView(value)
        block.addView(labels)
        val slider = SeekBar(this).apply {
            max = maxValue - minValue
            progress = (current - minValue).coerceIn(0, max)
            progressTintList = ColorStateList.valueOf(settings.accentColor)
            progressBackgroundTintList = ColorStateList.valueOf(0x66E1EBF8)
            thumbTintList = ColorStateList.valueOf(Color.WHITE)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val next = progress + minValue
                    value.text = "$next$suffix"
                    if (fromUser) onChange(next)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        block.addView(slider)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = dp(12)
        parent.addView(block, lp)
    }

    private fun switchThumbTint() = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
        intArrayOf(Color.WHITE, Color.rgb(215, 222, 232))
    )

    private fun switchTrackTint() = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
        intArrayOf(settings.accentColor, 0x66E1EBF8)
    )

    private fun glassBackground(radiusDp: Float): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0x552A405C, 0x331C2A40, 0x442D4560)
        ).apply {
            cornerRadius = dp(radiusDp.toInt()).toFloat()
            setStroke(dp(1), 0x33FFFFFF)
        }

    private fun changed() {
        if (::statusText.isInitialized) {
            statusText.text = "Unsaved changes"
            statusText.setTextColor(Color.rgb(158, 173, 195))
        }
    }

    private fun rebuild() {
        val scrollY = (findViewById<View>(android.R.id.content) as? ScrollView)?.scrollY ?: 0
        setContentView(buildScreen())
        (findViewById<View>(android.R.id.content) as? ScrollView)?.scrollTo(0, scrollY)
    }

    private fun applyAndRestart() {
        applyButton.isEnabled = false
        if (!LiquidPhoneSettingsStore.persist(this, settings)) {
            statusText.text = "Could not save settings."
            applyButton.isEnabled = true
            return
        }
        statusText.text = "Settings saved. Restarting Phone…"
        Thread {
            val result = runCatching {
                val process = ProcessBuilder(
                    "su", "-c",
                    "am force-stop com.samsung.android.dialer; am force-stop com.samsung.android.incallui"
                ).redirectErrorStream(true).start()
                val output = process.inputStream.bufferedReader().use { it.readText() }
                process.waitFor() to output
            }
            runOnUiThread {
                val (code, output) = result.getOrElse { -1 to (it.message ?: "Unknown error") }
                statusText.text = if (code == 0) {
                    "Applied. Reopen Samsung Phone."
                } else {
                    "Settings saved. Restart failed (root permission required). $output"
                }
                statusText.setTextColor(if (code == 0) Color.rgb(139, 230, 192) else Color.rgb(255, 185, 120))
                applyButton.isEnabled = true
            }
        }.start()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
