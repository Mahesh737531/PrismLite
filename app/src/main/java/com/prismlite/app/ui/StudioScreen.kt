package com.prismlite.app.ui

import android.content.Intent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import java.io.File

@Composable
fun StudioScreen(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("My Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Text overlay", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("Show a text label on the live screen", color = PrismMuted, fontSize = 12.sp)
                }
                Switch(
                    checked = settings.showOverlay,
                    onCheckedChange = { onSettingsChange(settings.copy(showOverlay = it)) }
                )
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = settings.overlayText,
                onValueChange = { onSettingsChange(settings.copy(overlayText = it)) },
                label = { Text("Overlay text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Overlay assets", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("Image, logo and sticker overlays are coming in the next build.", color = PrismMuted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(16.dp))

        val context = LocalContext.current
        fun listRecordings(): List<File> =
            (File(context.getExternalFilesDir(null), "recordings")
                .listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList())
                .filter { it.isFile && it.name.endsWith(".mp4") }
        var recordings by remember { mutableStateOf(listRecordings()) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Recordings (${recordings.size}) · ${recordings.sumOf { it.length() } / 1024 / 1024} MB",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                if (recordings.isNotEmpty()) {
                    Text(
                        "Delete all",
                        color = Color(0xFFFF2E63),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable {
                                recordings.forEach { runCatching { it.delete() } }
                                recordings = listRecordings()
                            }
                            .padding(start = 8.dp)
                    )
                }
            }
            if (recordings.isEmpty()) {
                Text("No recordings yet — use the record button on the LIVE screen.", color = PrismMuted, fontSize = 12.sp)
            } else {
                recordings.take(5).forEach { file ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${file.name} · ${file.length() / 1024 / 1024} MB",
                            color = PrismMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Share",
                            color = Color(0xFF00D1FF),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable {
                                    runCatching {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            context.packageName + ".fileprovider",
                                            file
                                        )
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/mp4"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share recording"))
                                    }
                                }
                                .padding(start = 8.dp)
                        )
                        Text(
                            text = "Delete",
                            color = Color(0xFFFF2E63),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable {
                                    runCatching { file.delete() }
                                    recordings = listRecordings()
                                }
                                .padding(start = 8.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        val photosDir = File(context.getExternalFilesDir(null), "photos")
        fun listPhotos(): List<File> = (photosDir.listFiles()?.sortedByDescending { it.lastModified() }
            ?: emptyList()).filter { it.isFile && it.name.endsWith(".png") }
        var photos by remember { mutableStateOf(listPhotos()) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PrismSurface)
                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Photos (${photos.size})",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                if (photos.isNotEmpty()) {
                    Text(
                        "Delete all",
                        color = Color(0xFFFF2E63),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable {
                                photos.forEach { runCatching { it.delete() } }
                                photos = listPhotos()
                            }
                            .padding(start = 8.dp)
                    )
                }
            }
            if (photos.isEmpty()) {
                Text(
                    "No screenshots yet - use the camera button on the LIVE screen.",
                    color = PrismMuted,
                    fontSize = 12.sp
                )
            } else {
                photos.take(5).forEach { file ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${file.name} · ${file.length() / 1024} KB",
                            color = PrismMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Share",
                            color = Color(0xFF00D1FF),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable {
                                    runCatching {
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            context.packageName + ".fileprovider",
                                            file
                                        )
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/png"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share photo"))
                                    }
                                }
                                .padding(start = 8.dp)
                        )
                        Text(
                            text = "Delete",
                            color = Color(0xFFFF2E63),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable {
                                    runCatching { file.delete() }
                                    photos = listPhotos()
                                }
                                .padding(start = 8.dp)
                        )
                    }
                }
            }
        }

    }
}
