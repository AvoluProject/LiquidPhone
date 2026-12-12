package io.github.avoluproject.liquidphone

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidSlider
import com.kyant.backdrop.catalog.components.LiquidToggle
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.RoundedRectangle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        setContent { LiquidPhoneApp(this) }
    }
}

private data class InstalledTargetApp(val label: String, val packageName: String, val icon: Drawable)

private fun loadLaunchableApps(context: Context): List<InstalledTargetApp> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val matches = if (Build.VERSION.SDK_INT >= 33) {
        pm.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()))
    } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(query, PackageManager.MATCH_ALL)
    }
    return matches.mapNotNull { result ->
        val info = result.activityInfo ?: return@mapNotNull null
        val pkg = info.packageName ?: return@mapNotNull null
        if (!info.enabled || pkg == context.packageName) return@mapNotNull null
        runCatching {
            InstalledTargetApp(result.loadLabel(pm)?.toString()?.ifBlank { pkg } ?: pkg, pkg, result.loadIcon(pm))
        }.getOrNull()
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
}

@Composable
private fun LiquidPhoneApp(activity: MainActivity) {
    var settings by remember { mutableStateOf(LiquidPhoneSettingsStore.read(activity)) }
    var page by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Ready · Backdrop 2.0.1 loaded") }
    val backdrop = rememberLayerBackdrop()

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Image(
                androidx.compose.ui.res.painterResource(R.drawable.liquidphone_wallpaper),
                null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0x44202A45),
                        0.5f to Color(0x77303E58),
                        1f to Color(0xCC07101E)
                    )
                )
            )
        }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 9.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    BasicText("LIQUIDPHONE", style = TextStyle(Color(0xFFBCEBFF), 11.sp, FontWeight.Bold, letterSpacing = 2.4.sp))
                    BasicText(
                        listOf("Phone experience", "Choose your apps", "Glass studio")[page],
                        style = TextStyle(Color.White, 24.sp, FontWeight.SemiBold)
                    )
                }
                BasicText(
                    "2.0.1",
                    Modifier.drawBackdrop(
                        backdrop, { RoundedRectangle(18.dp) },
                        effects = { vibrancy(); blur(5.dp.toPx()); lens(12.dp.toPx(), 18.dp.toPx(), depthEffect = true) },
                        highlight = { Highlight.Plain },
                        onDrawSurface = { drawRect(Color.White.copy(alpha = 0.12f)) }
                    ).padding(horizontal = 12.dp, vertical = 8.dp),
                    style = TextStyle(Color.White, 11.sp, FontWeight.Medium)
                )
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (page) {
                    1 -> AppPickerPage(settings, backdrop) { settings = it }
                    2 -> GlassStudioPage(settings, backdrop) { settings = it }
                    else -> ModulePage(activity, settings, backdrop, status, { status = it }) { settings = it }
                }
            }

            LiquidBottomTabs(
                selectedTabIndex = { page },
                onTabSelected = { page = it },
                backdrop = backdrop,
                tabsCount = 3,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp)
            ) {
                LiquidBottomTab({ page = 0 }) {
                    BasicText("◈", style = TextStyle(Color.White, 17.sp))
                    BasicText("Module", style = TextStyle(Color.White, 10.sp))
                }
                LiquidBottomTab({ page = 1 }) {
                    BasicText("▦", style = TextStyle(Color.White, 17.sp))
                    BasicText("Apps", style = TextStyle(Color.White, 10.sp))
                }
                LiquidBottomTab({ page = 2 }) {
                    BasicText("✧", style = TextStyle(Color.White, 17.sp))
                    BasicText("Studio", style = TextStyle(Color.White, 10.sp))
                }
            }
        }
    }
}

@Composable
private fun ModulePage(
    activity: MainActivity,
    settings: LiquidPhoneSettings,
    backdrop: Backdrop,
    status: String,
    onStatus: (String) -> Unit,
    onChange: (LiquidPhoneSettings) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GlassCard(backdrop, settings) {
                BasicText("MASTER CONTROL", style = eyebrow())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText("LiquidPhone hooks", style = heading(18))
                        BasicText("Enable or pause the module for its selected targets.", style = body())
                    }
                    LiquidToggle({ settings.enabled }, { onChange(settings.copy(enabled = it)) }, backdrop)
                }
                BasicText(
                    "${settings.selectedApps.size} extra apps selected · Samsung Phone + InCall UI built in",
                    style = body()
                )
            }
        }
        item {
            GlassCard(backdrop, settings) {
                BasicText("PHONE COMPONENTS", style = eyebrow())
                FeatureRow("Navigation bar tint", "Phone window only", settings.navigationBar, backdrop) { onChange(settings.copy(navigationBar = it)) }
                FeatureRow("Buttons and actions", "Native clickable controls", settings.buttons, backdrop) { onChange(settings.copy(buttons = it)) }
                FeatureRow("Dial pad keys", "Keypad and number controls", settings.dialPad, backdrop) { onChange(settings.copy(dialPad = it)) }
                FeatureRow("Switches and toggles", "Native Switch and CompoundButton", settings.switches, backdrop) { onChange(settings.copy(switches = it)) }
                FeatureRow("Sliders", "Native SeekBar tracks and thumbs", settings.sliders, backdrop) { onChange(settings.copy(sliders = it)) }
                FeatureRow("In-call controls", "Answer, reject and call actions", settings.inCallControls, backdrop) { onChange(settings.copy(inCallControls = it)) }
            }
        }
        item {
            GlassCard(backdrop, settings) {
                BasicText("MODULE STATUS", style = eyebrow())
                BasicText(status, style = body())
                BasicText(
                    "Apps picked here must also be enabled in LiquidPhone's scope inside LSPosed. This screen cannot edit LSPosed scope.",
                    style = TextStyle(Color(0xFFFFD99A), 11.sp)
                )
                LiquidButton(
                    onClick = {
                        if (!LiquidPhoneSettingsStore.persist(activity, settings)) {
                            onStatus("Could not save preferences.")
                        } else {
                            onStatus("Settings saved. Restarting Samsung Phone…")
                            Thread {
                                val result = runCatching {
                                    val process = ProcessBuilder(
                                        "su", "-c",
                                        "am force-stop com.samsung.android.dialer; am force-stop com.samsung.android.incallui"
                                    ).redirectErrorStream(true).start()
                                    val output = process.inputStream.bufferedReader().use { it.readText() }
                                    process.waitFor() to output
                                }
                                activity.runOnUiThread {
                                    val (code, output) = result.getOrElse { -1 to (it.message ?: "Unknown error") }
                                    onStatus(if (code == 0) "Saved. Reopen Samsung Phone." else "Saved; restart needs root permission: $output")
                                }
                            }.start()
                        }
                    },
                    backdrop = backdrop,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicText("Save & restart Phone", style = TextStyle(Color.White, 14.sp, FontWeight.SemiBold))
                }
            }
        }
    }
}

@Composable
private fun AppPickerPage(
    settings: LiquidPhoneSettings,
    backdrop: Backdrop,
    onChange: (LiquidPhoneSettings) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val apps = remember { loadLaunchableApps(context) }
    var query by remember { mutableStateOf("") }
    val filtered = apps.filter {
        query.isBlank() || it.label.contains(query, true) || it.packageName.contains(query, true)
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(backdrop, settings) {
            BasicText("APP TARGET PICKER", style = eyebrow())
            BasicText("Choose installed apps whose native controls should be styled by LiquidPhone.", style = body())
            BasicText(
                "${settings.selectedApps.size} selected · ${apps.size} launchable apps found",
                style = TextStyle(Color(0xFFBDEEFF), 12.sp, FontWeight.SemiBold)
            )
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                cursorBrush = SolidColor(Color.White),
                textStyle = TextStyle(Color.White, 14.sp),
                modifier = Modifier.fillMaxWidth().drawBackdrop(
                    backdrop, { RoundedRectangle(18.dp) },
                    effects = { vibrancy(); blur(7.dp.toPx()); lens(10.dp.toPx(), 16.dp.toPx()) },
                    highlight = { Highlight.Plain },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.10f)) }
                ).padding(horizontal = 14.dp, vertical = 13.dp),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) BasicText("Search apps or package names…", style = body())
                        inner()
                    }
                }
            )
            BasicText(
                "After choosing an app, add it to LiquidPhone's LSPosed scope too. This picker stores targets but cannot change LSPosed permissions.",
                style = TextStyle(Color(0xFFFFD99A), 11.sp)
            )
        }

        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(filtered, key = { it.packageName }) { app ->
                val checked = app.packageName in settings.selectedApps
                Row(
                    Modifier.fillMaxWidth().drawBackdrop(
                        backdrop, { RoundedRectangle(20.dp) },
                        effects = { vibrancy(); blur(8.dp.toPx()); lens(13.dp.toPx(), 20.dp.toPx(), depthEffect = true) },
                        highlight = { Highlight.Plain.copy(alpha = 0.65f) },
                        shadow = { Shadow(radius = 12.dp, color = Color.Black.copy(alpha = 0.14f)) },
                        onDrawSurface = { drawRect(Color.White.copy(alpha = 0.09f)) }
                    ).padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    val bitmap = remember(app.packageName) {
                        runCatching { app.icon.toBitmap(96, 96).asImageBitmap() }.getOrNull()
                    }
                    if (bitmap != null) {
                        Image(bitmap, null, Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        BasicText(app.label, style = TextStyle(Color.White, 13.sp, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicText(app.packageName, style = TextStyle(Color(0xFFCFD9E8), 9.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    LiquidToggle(
                        { checked },
                        { enabled ->
                            val next = if (enabled) settings.selectedApps + app.packageName else settings.selectedApps - app.packageName
                            onChange(settings.copy(selectedApps = next))
                        },
                        backdrop
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassStudioPage(
    settings: LiquidPhoneSettings,
    backdrop: Backdrop,
    onChange: (LiquidPhoneSettings) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GlassCard(backdrop, settings) {
                BasicText("REAL BACKDROP PREVIEW", style = eyebrow())
                BasicText(
                    "This preview uses the original Backdrop 2.0.1 renderer: backdrop sampling, blur, vibrancy, lens refraction, highlights and spring-driven component motion.",
                    style = body()
                )
                LiquidButton({}, backdrop, Modifier.fillMaxWidth(), tint = Color(settings.accentColor)) {
                    BasicText("Original LiquidButton", style = TextStyle(Color.White, 14.sp, FontWeight.Medium))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Original LiquidToggle", Modifier.weight(1f), style = body())
                    var demo by remember { mutableStateOf(true) }
                    LiquidToggle({ demo }, { demo = it }, backdrop)
                }
                var demoValue by remember { mutableStateOf(0.68f) }
                LiquidSlider(
                    { demoValue }, { demoValue = it }, 0f..1f, 0.001f, backdrop,
                    Modifier.fillMaxWidth().height(34.dp)
                )
            }
        }
        item {
            GlassCard(backdrop, settings) {
                BasicText("MATERIAL TUNING", style = eyebrow())
                SliderSetting("Surface opacity", "${(settings.surfaceAlpha * 100).toInt()}%", settings.surfaceAlpha * 100f, 5f..42f, backdrop) {
                    onChange(settings.copy(surfaceAlpha = it / 100f))
                }
                SliderSetting("Edge highlight", "${(settings.borderStrength * 100).toInt()}%", settings.borderStrength * 100f, 10f..100f, backdrop) {
                    onChange(settings.copy(borderStrength = it / 100f))
                }
                SliderSetting("Corner radius", "${settings.cornerRadiusDp.toInt()} dp", settings.cornerRadiusDp, 10f..40f, backdrop) {
                    onChange(settings.copy(cornerRadiusDp = it))
                }
                SliderSetting("Blur", "${settings.blurRadiusDp.toInt()} dp", settings.blurRadiusDp, 0f..24f, backdrop) {
                    onChange(settings.copy(blurRadiusDp = it))
                }
                SliderSetting("Refraction height", "${settings.refractionHeightDp.toInt()} dp", settings.refractionHeightDp, 2f..28f, backdrop) {
                    onChange(settings.copy(refractionHeightDp = it))
                }
                SliderSetting("Refraction amount", "${settings.refractionAmountDp.toInt()} dp", settings.refractionAmountDp, 4f..42f, backdrop) {
                    onChange(settings.copy(refractionAmountDp = it))
                }
            }
        }
        item {
            GlassCard(backdrop, settings) {
                BasicText("ACCENT COLOUR", style = eyebrow())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(0xFF69CFFF.toInt(), 0xFF8B8CFF.toInt(), 0xFF71DEB5.toInt(), 0xFFFFA6CB.toInt()).forEach { color ->
                        LiquidButton(
                            onClick = { onChange(settings.copy(accentColor = color)) },
                            backdrop = backdrop,
                            tint = Color(color)
                        ) {
                            BasicText("●", style = TextStyle(Color.White, 19.sp))
                        }
                    }
                }
                BasicText("Motion profile", style = body())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Liquid", "Soft", "Static").forEachIndexed { index, label ->
                        LiquidButton(
                            onClick = { onChange(settings.copy(motionPreset = index)) },
                            backdrop = backdrop,
                            tint = if (settings.motionPreset == index) Color(settings.accentColor) else Color.Unspecified
                        ) {
                            BasicText(label, style = TextStyle(Color.White, 12.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    backdrop: Backdrop,
    settings: LiquidPhoneSettings,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxWidth().drawBackdrop(
            backdrop,
            { RoundedRectangle(settings.cornerRadiusDp.dp) },
            effects = {
                vibrancy()
                blur(settings.blurRadiusDp.dp.toPx())
                lens(
                    settings.refractionHeightDp.dp.toPx(),
                    settings.refractionAmountDp.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = settings.motionPreset == 0
                )
            },
            highlight = { Highlight.Plain.copy(alpha = settings.borderStrength) },
            shadow = {
                Shadow(radius = 22.dp, color = Color.Black.copy(alpha = 0.20f), alpha = settings.borderStrength)
            },
            onDrawSurface = { drawRect(Color.White.copy(alpha = settings.surfaceAlpha)) }
        ).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
        content = content
    )
}

@Composable
private fun FeatureRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    backdrop: Backdrop,
    onChanged: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(title, style = heading(14))
            BasicText(subtitle, style = body(11))
        }
        LiquidToggle({ checked }, onChanged, backdrop)
    }
}

@Composable
private fun SliderSetting(
    title: String,
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    backdrop: Backdrop,
    onChanged: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, style = heading(13))
            Spacer(Modifier.weight(1f))
            BasicText(label, style = TextStyle(Color(0xFFCDEBFF), 11.sp))
        }
        LiquidSlider(
            { value }, onChanged, range, 0.01f, backdrop,
            Modifier.fillMaxWidth().height(32.dp)
        )
    }
}

private fun eyebrow() = TextStyle(Color(0xFFBCEBFF), 10.sp, FontWeight.Bold, letterSpacing = 1.7.sp)
private fun heading(size: Int) = TextStyle(Color.White, size.sp, FontWeight.SemiBold)
private fun body(size: Int = 12) = TextStyle(Color(0xFFD8E2EF), size.sp, lineHeight = (size + 5).sp)
