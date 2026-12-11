package io.github.avoluproject.liquidphone

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.catalog.components.LiquidBottomTab
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidSlider
import com.kyant.backdrop.catalog.components.LiquidToggle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 14, 27)
        window.navigationBarColor = android.graphics.Color.rgb(8, 14, 27)
        setContent { LiquidPhoneMaster(this) }
    }
}

@Composable
private fun LiquidPhoneMaster(activity: Activity) {
    var settings by remember { mutableStateOf(LiquidPhoneSettingsStore.read(activity)) }
    var demoToggle by remember { mutableStateOf(true) }
    var demoSlider by remember { mutableStateOf(62f) }
    var selectedTab by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("Changes are local until you apply them.") }
    var applied by remember { mutableStateOf(false) }

    val backdrop = rememberLayerBackdrop()
    val page = Color(0xFF080E1B)
    val panel = Color(0xB51C2A40)
    val secondary = Color(0xFF9EADC3)
    val white = Color(0xFFF4F8FF)

    fun change(next: LiquidPhoneSettings) {
        settings = next
        applied = false
        status = "Unsaved changes"
    }

    Box(Modifier.fillMaxSize().background(page)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BasicText("LIQUIDPHONE", style = androidx.compose.ui.text.TextStyle(color = Color(0xFF80DFFF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp))
                    BasicText("Samsung Phone, reimagined.", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 27.sp, fontWeight = FontWeight.SemiBold))
                    BasicText("LSPosed module · One UI 8+ · Backdrop 2.0.1", style = androidx.compose.ui.text.TextStyle(color = secondary, fontSize = 12.sp))
                }

                GlassPanel(panel) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BasicText("Master switch", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 17.sp, fontWeight = FontWeight.SemiBold))
                            BasicText("Enable or pause all Phone hooks.", style = androidx.compose.ui.text.TextStyle(color = secondary, fontSize = 12.sp))
                        }
                        LiquidToggle(selected = { settings.enabled }, onSelect = { change(settings.copy(enabled = it)) }, backdrop = backdrop)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("ORIGINAL LIQUID GLASS PREVIEW", secondary)
                    GlassPanel(panel) {
                        BasicText(
                            "These controls are imported from Kyant's 2.0.1 catalog source.",
                            style = androidx.compose.ui.text.TextStyle(color = secondary, fontSize = 12.sp)
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            BasicText("Liquid toggle", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp))
                            LiquidToggle(selected = { demoToggle }, onSelect = { demoToggle = it }, backdrop = backdrop)
                        }
                        BasicText("Liquid slider", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp))
                        LiquidSlider(
                            value = { demoSlider },
                            onValueChange = { demoSlider = it },
                            valueRange = 0f..100f,
                            visibilityThreshold = 0.01f,
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LiquidButton(
                            onClick = { status = "Original LiquidButton interaction is working in the preview." },
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BasicText("Test liquid button", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Medium))
                        }
                    }

                    GlassPanel(panel) {
                        BasicText("Liquid bottom navigation", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                        LiquidBottomTabs(
                            selectedTabIndex = { selectedTab },
                            onTabSelected = { selectedTab = it },
                            backdrop = backdrop,
                            tabsCount = 3,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LiquidBottomTab(onClick = { selectedTab = 0 }) {
                                BasicText("Keypad", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 11.sp))
                            }
                            LiquidBottomTab(onClick = { selectedTab = 1 }) {
                                BasicText("Recents", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 11.sp))
                            }
                            LiquidBottomTab(onClick = { selectedTab = 2 }) {
                                BasicText("Contacts", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 11.sp))
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("HOOK TARGETS", secondary)
                    GlassPanel(panel) {
                        SettingRow("Phone window navigation bar", "Translucent tint on the app window, not global SystemUI.", settings.navigationBar, backdrop) { change(settings.copy(navigationBar = it)) }
                        SettingRow("Native buttons and actions", "Call, keypad action and clickable controls.", settings.buttons, backdrop) { change(settings.copy(buttons = it)) }
                        SettingRow("Dial pad keys", "Apply the native glass drawable to keypad keys.", settings.dialPad, backdrop) { change(settings.copy(dialPad = it)) }
                        SettingRow("Switches and toggles", "Tint native Switch / CompoundButton widgets.", settings.switches, backdrop) { change(settings.copy(switches = it)) }
                        SettingRow("Sliders", "Tint native SeekBar tracks and thumbs.", settings.sliders, backdrop) { change(settings.copy(sliders = it)) }
                        SettingRow("In-call controls", "Apply to buttons inside Samsung InCall UI scope.", settings.inCallControls, backdrop) { change(settings.copy(inCallControls = it)) }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("GLASS MATERIAL", secondary)
                    GlassPanel(panel) {
                        SliderSetting("Surface opacity", (settings.surfaceAlpha * 100).toInt().toString() + "%", settings.surfaceAlpha * 100f, 8f..48f, backdrop) {
                            change(settings.copy(surfaceAlpha = it / 100f))
                        }
                        SliderSetting("Rim highlight", (settings.borderStrength * 100).toInt().toString() + "%", settings.borderStrength * 100f, 10f..100f, backdrop) {
                            change(settings.copy(borderStrength = it / 100f))
                        }
                        SliderSetting("Corner radius", settings.cornerRadiusDp.toInt().toString() + " dp", settings.cornerRadiusDp, 8f..36f, backdrop) {
                            change(settings.copy(cornerRadiusDp = it))
                        }
                        BasicText("Accent colour", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Medium))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            listOf(0xFF69CFFF.toInt(), 0xFF8B8CFF.toInt(), 0xFF71DEB5.toInt(), 0xFFFFA6CB.toInt()).forEach { color ->
                                Box(
                                    Modifier.size(34.dp)
                                        .background(Color(color), CircleShape)
                                        .border(
                                            width = if (settings.accentColor == color) 2.dp else 0.7.dp,
                                            color = Color.White.copy(alpha = if (settings.accentColor == color) 0.95f else 0.32f),
                                            shape = CircleShape
                                        )
                                        .clickable { change(settings.copy(accentColor = color)) }
                                )
                            }
                        }
                        BasicText("Motion profile", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.Medium))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Liquid", "Soft", "Static").forEachIndexed { index, label ->
                                val selected = settings.motionPreset == index
                                Box(
                                    Modifier
                                        .background(if (selected) Color(0x553E9EC7) else Color(0x332C3B52), RoundedCornerShape(18.dp))
                                        .border(1.dp, if (selected) Color(0xFF7EDCFF) else Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                                        .clickable { change(settings.copy(motionPreset = index)) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    BasicText(label, style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 12.sp))
                                }
                            }
                        }
                    }
                }

                GlassPanel(panel) {
                    BasicText(
                        status,
                        style = androidx.compose.ui.text.TextStyle(color = if (applied) Color(0xFF8BE6C0) else secondary, fontSize = 12.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    LiquidButton(
                        onClick = {
                            val ok = LiquidPhoneSettingsStore.persist(activity, settings)
                            if (!ok) {
                                status = "Could not save settings."
                                applied = false
                            } else {
                                status = "Settings saved. Sending force-stop to Phone…"
                                Thread {
                                    val result = runCatching {
                                        val process = ProcessBuilder(
                                            "su",
                                            "-c",
                                            "am force-stop com.samsung.android.dialer; am force-stop com.samsung.android.incallui"
                                        ).redirectErrorStream(true).start()
                                        val output = process.inputStream.bufferedReader().use { it.readText() }
                                        process.waitFor() to output
                                    }
                                    activity.runOnUiThread {
                                        val (code, output) = result.getOrElse { -1 to it.message.orEmpty() }
                                        applied = code == 0
                                        status = if (code == 0) "Applied. Phone was stopped; open it again."
                                        else "Saved, but force-stop failed (root required). " + output
                                    }
                                }.start()
                            }
                        },
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BasicText("Apply & restart Phone", style = androidx.compose.ui.text.TextStyle(color = white, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                    }
                }

                BasicText(
                    "LSPosed scope: com.samsung.android.dialer · com.samsung.android.incallui",
                    style = androidx.compose.ui.text.TextStyle(color = secondary, fontSize = 10.sp)
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun GlassPanel(color: Color, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(color, RoundedCornerShape(26.dp))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(26.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        content()
    }
}

@Composable
private fun SectionTitle(title: String, color: Color) {
    BasicText(
        title,
        style = androidx.compose.ui.text.TextStyle(color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
    )
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    backdrop: com.kyant.backdrop.Backdrop,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            BasicText(title, style = androidx.compose.ui.text.TextStyle(color = Color(0xFFF4F8FF), fontSize = 14.sp, fontWeight = FontWeight.Medium))
            BasicText(subtitle, style = androidx.compose.ui.text.TextStyle(color = Color(0xFF9EADC3), fontSize = 11.sp))
        }
        LiquidToggle(selected = { checked }, onSelect = onCheckedChange, backdrop = backdrop)
    }
}

@Composable
private fun SliderSetting(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    backdrop: com.kyant.backdrop.Backdrop,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, style = androidx.compose.ui.text.TextStyle(color = Color(0xFFF4F8FF), fontSize = 14.sp, fontWeight = FontWeight.Medium))
            Spacer(Modifier.weight(1f))
            BasicText(valueLabel, style = androidx.compose.ui.text.TextStyle(color = Color(0xFFB9C7DA), fontSize = 12.sp))
        }
        LiquidSlider(
            value = { value },
            onValueChange = onValueChange,
            valueRange = range,
            visibilityThreshold = 0.01f,
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth().height(30.dp)
        )
    }
}
