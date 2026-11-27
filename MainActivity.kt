package com.celo.cxsettings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07111F)
private val Panel = Color(0xFF101F33)
private val Blue = Color(0xFF39A9FF)
private val TextColor = Color(0xFFEAF4FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary=Blue, background=Navy, surface=Panel)) {
                var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(this)) }
                var crosshair by remember { mutableStateOf(false) }
                var monitor by remember { mutableStateOf(false) }
                var preset by remember { mutableStateOf("Balanced") }
                Surface(Modifier.fillMaxSize(), color=Navy) {
                    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        Text("CX SETTINGS TOOLS", color=Blue, fontSize=24.sp)
                        Text("DEVICE CONTROL PANEL • v1.0", color=TextColor.copy(alpha=.65f))
                        Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Text("DEVICE OVERVIEW", color=Blue)
                                Text("Android ${Build.VERSION.RELEASE} • ${Build.MODEL}", color=TextColor)
                                Text("RAM available: ${availableRamMb()} MB", color=TextColor)
                                Text("Screen: ${resources.displayMetrics.widthPixels} × ${resources.displayMetrics.heightPixels}", color=TextColor)
                            }
                        }
                        Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                Text("OPTIMIZE SETTINGS", color=Blue)
                                Text("Preset: $preset", color=TextColor)
                                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    listOf("Eco","Balanced","Gaming UI").forEach { name ->
                                        Button(onClick={ preset=name }, colors=ButtonDefaults.buttonColors(containerColor=Blue)) { Text(name) }
                                    }
                                }
                                Text("Presets are informational UI profiles; they do not alter hidden system/game settings.", color=TextColor.copy(alpha=.65f), fontSize=12.sp)
                            }
                        }
                        Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                                Text("FLOATING TOOLS", color=Blue)
                                Row(verticalAlignment= androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("Crosshair overlay", Modifier.weight(1f), color=TextColor)
                                    Switch(crosshair, { crosshair=it; toggleOverlay(it || monitor) })
                                }
                                Row(verticalAlignment= androidx.compose.ui.Alignment.CenterVertically) {
                                    Text("Device monitor overlay", Modifier.weight(1f), color=TextColor)
                                    Switch(monitor, { monitor=it; toggleOverlay(it || crosshair) })
                                }
                                if (!overlayGranted) Button(onClick={
                                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                                }) { Text("Grant overlay permission") }
                                Text("Overlay shows a movable crosshair and basic device stats. It cannot read or control another app's gameplay.", color=TextColor.copy(alpha=.65f), fontSize=12.sp)
                            }
                        }
                        Card(colors=CardDefaults.cardColors(containerColor=Panel), shape=RoundedCornerShape(20.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                Text("SMOOTH UI NOTES", color=Blue)
                                Text("• Keep background apps closed when appropriate", color=TextColor)
                                Text("• Use device-native refresh-rate settings", color=TextColor)
                                Text("• Avoid overheating; thermal throttling lowers performance", color=TextColor)
                                Text("• This app does not promise game FPS boosts or aim assistance", color=TextColor)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun toggleOverlay(enabled: Boolean) {
        if (!Settings.canDrawOverlays(this)) return
        overlayGranted = Settings.canDrawOverlays(this)
        val intent = Intent(this, OverlayService::class.java)
        if (enabled) startService(intent) else stopService(intent)
    }

    private fun availableRamMb(): Long {
        val mi = android.app.ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as android.app.ActivityManager).getMemoryInfo(mi)
        return mi.availMem / (1024*1024)
    }
}
