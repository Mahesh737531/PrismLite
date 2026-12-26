package com.prismlite.app.ui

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismlite.app.model.ProfileStore
import com.prismlite.app.model.StreamHistory
import com.prismlite.app.model.StreamProfile
import com.prismlite.app.ui.theme.PrismCyan
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismPink
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import com.prismlite.app.ui.theme.PrismViolet

@Composable
fun HomeScreen(onOpen: (Screen) -> Unit, onProfile: (StreamProfile) -> Unit = {}) {
    val context = LocalContext.current
    val lastStream = remember { StreamHistory.list(context).firstOrNull() }
    val profiles = remember { ProfileStore.list(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "PRISM LITE",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { onOpen(Screen.SETTINGS) }) {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        Spacer(Modifier.weight(0.5f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModeButton(
                label = "LIVE",
                sub = "Go live now",
                size = 168.dp,
                gradient = listOf(PrismPink, PrismViolet),
                icon = Icons.Outlined.Videocam,
                onClick = { onOpen(Screen.LIVE) }
            )

            Spacer(Modifier.height(28.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ModeButton(
                    label = "VIDEO",
                    sub = "Record",
                    size = 112.dp,
                    gradient = listOf(PrismSurfaceVariant, PrismSurfaceVariant),
                    icon = Icons.Outlined.Videocam,
                    onClick = { onOpen(Screen.VIDEO) }
                )
                ModeButton(
                    label = "PHOTO",
                    sub = "Capture",
                    size = 112.dp,
                    gradient = listOf(PrismSurfaceVariant, PrismSurfaceVariant),
                    icon = Icons.Outlined.PhotoCamera,
                    onClick = { onOpen(Screen.PHOTO) }
                )
            }
        }

        Spacer(Modifier.weight(0.5f))

        if (lastStream != null) {
            Text(
                text = "Last stream: $lastStream",
                color = PrismMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        if (profiles.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                profiles.take(3).forEach { profile ->
                    Text(
                        text = profile.name,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PrismSurfaceVariant)
                            .clickable { onProfile(profile) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BottomChip(
                icon = Icons.Outlined.Usb,
                label = "CONNECT",
                modifier = Modifier.weight(1f),
                onClick = { onOpen(Screen.CONNECT) }
            )
            BottomChip(
                icon = Icons.Outlined.PhotoLibrary,
                label = "My Studio",
                modifier = Modifier.weight(1f),
                onClick = { onOpen(Screen.STUDIO) }
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ModeButton(
    label: String,
    sub: String,
    size: Dp,
    gradient: List<Color>,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(gradient))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.26f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = label,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (size > 140.dp) 18.sp else 14.sp,
                    letterSpacing = 1.sp
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(text = sub, color = PrismMuted, fontSize = 12.sp)
    }
}

@Composable
private fun BottomChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PrismSurface)
            .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = PrismCyan, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text = label, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}
