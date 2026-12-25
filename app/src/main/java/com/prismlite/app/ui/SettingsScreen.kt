package com.prismlite.app.ui

import android.os.Build
import android.os.StatFs
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismlite.app.model.StreamHistory
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismPink
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import java.io.File

@Composable
fun SettingsScreen(settings: StreamSettings, onBack: () -> Unit, onReset: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var history by remember { mutableStateOf(StreamHistory.list(context)) }
    val totalStreams = remember { StreamHistory.count(context) }
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
    val recordsDir = File(context.getExternalFilesDir(null), "recordings").absolutePath

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text("PrismLite", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(4.dp))
            Text("Version 1.15.0 (build 22)", color = PrismMuted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                "UI study inspired by PRISM Live Studio. Not affiliated with NAVER Corp.",
                color = PrismMuted,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text("Device", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Model: ${Build.MANUFACTURER} ${Build.MODEL}",
                    color = PrismMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Copy",
                    color = PrismPink,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable {
                            clipboard.setText(
                                AnnotatedString(
                                    "Model: ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                                        "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
                                        "ABI: $abi"
                                )
                            )
                        }
                        .padding(start = 8.dp)
                )
            }
            Text("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", color = PrismMuted, fontSize = 12.sp)
            Text("ABI: $abi", color = PrismMuted, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text("Recordings path: $recordsDir", color = PrismMuted, fontSize = 11.sp)
            val freeMb = remember {
                try {
                    val dir = context.getExternalFilesDir(null) ?: context.filesDir
                    StatFs(dir.path).availableBytes / 1024 / 1024
                } catch (e: Exception) {
                    -1L
                }
            }
            Text("Free storage: $freeMb MB", color = PrismMuted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Stream history (total $totalStreams)",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                if (history.isNotEmpty()) {
                    Text(
                        "Copy",
                        color = PrismPink,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable {
                                clipboard.setText(AnnotatedString(history.joinToString("\n")))
                            }
                            .padding(start = 8.dp)
                    )
                    Text(
                        "Clear",
                        color = PrismPink,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable {
                                StreamHistory.clear(context)
                                history = emptyList()
                            }
                            .padding(start = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (history.isEmpty()) {
                Text("No streams yet.", color = PrismMuted, fontSize = 12.sp)
            } else {
                history.forEach { entry ->
                    Text(entry, color = PrismMuted, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Copy settings",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(12.dp))
                .clickable {
                    clipboard.setText(
                        AnnotatedString(
                            "resolution=${settings.resolution} fps=${settings.fps} " +
                                "bitrate=${settings.bitrateKbps}kbps codec=${settings.codec} " +
                                "protocol=${settings.protocol} filter=${settings.filter} " +
                                "zoom=${settings.zoom} rotation=${settings.rotation} " +
                                "audio=${settings.screenAudio} muteAudio=${settings.muteAudio} " +
                                "autoReconnect=${settings.autoReconnect} countdown=${settings.countdown}"
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        Spacer(Modifier.height(10.dp))

        Text(
            text = "Reset all settings",
            color = PrismPink,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, PrismPink, RoundedCornerShape(12.dp))
                .clickable { onReset() }
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        Spacer(Modifier.height(24.dp))
    }
}
