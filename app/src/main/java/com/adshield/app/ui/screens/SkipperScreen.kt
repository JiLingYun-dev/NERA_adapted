package com.adshield.app.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.adshield.app.skipper.SkipperAccess
import com.adshield.app.ui.components.AdShieldTopBar
import com.adshield.app.ui.components.GlassIconTile
import com.adshield.app.ui.components.GlassSurface
import com.adshield.app.ui.components.SectionCard
import com.adshield.app.ui.components.StatusPill
import com.adshield.app.ui.theme.LocalGlassPalette

private enum class Helper(val title: String, val disclosure: String) {
    YOUTUBE(
        title = "允许 YouTube 广告跳过？",
        disclosure = "NERA 使用 Android 的无障碍服务，只查看 YouTube 和 " +
            "YouTube Music 应用的屏幕，以便在广告播放时点击“跳过”并关闭声音。\n\n" +
            "屏幕内容不会被保存或发送到任何地方。你可以随时关闭此功能。"
    ),
    MUSIC(
        title = "允许 Spotify 广告静音？",
        disclosure = "Android 只会向拥有通知访问权限的应用提供正在播放的内容。NERA " +
            "只查看 Spotify 播放器，在广告播放时静音。\n\n它不会读取你的通知，也" +
            "不会发送任何内容到其他地方。你可以随时关闭此功能。"
    )
}

@Composable
fun SkipperScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalGlassPalette.current

    var youtubeOn by remember { mutableStateOf(SkipperAccess.isYouTubeSkipperOn(context)) }
    var musicOn by remember { mutableStateOf(SkipperAccess.isMusicMuterOn(context)) }
    var asking by remember { mutableStateOf<Helper?>(null) }

    // The switches live in Android settings, so look again each time the user comes back.
    LifecycleResumeEffect(Unit) {
        youtubeOn = SkipperAccess.isYouTubeSkipperOn(context)
        musicOn = SkipperAccess.isMusicMuterOn(context)
        onPauseOrDispose { }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AdShieldTopBar(title = "广告跳过", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HelperCard(
                icon = Icons.Rounded.SkipNext,
                tint = palette.accentGlow,
                title = "YouTube",
                body = "自动点击跳过并静音广告。",
                on = youtubeOn,
                onAction = {
                    if (youtubeOn) SkipperAccess.openAccessibilitySettings(context) else asking = Helper.YOUTUBE
                }
            )
            HelperCard(
                icon = Icons.Rounded.MusicOff,
                tint = palette.activeGreen,
                title = "Spotify",
                body = "广告播放时自动静音。",
                on = musicOn,
                onAction = {
                    if (musicOn) SkipperAccess.openNotificationAccess(context) else asking = Helper.MUSIC
                }
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !(youtubeOn && musicOn)) {
                SectionCard {
                    CardHeading(Icons.Rounded.LockOpen, palette.blobB, "开关显示为灰色？")
                    Spacer(modifier = Modifier.height(10.dp))
                    BodyText(
                        "Android 会限制从文件安装的应用使用这些权限。打开应用信息，点击右上角的 ⋮，选择“允许受限设置”，然后重试。"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PillButton("打开应用信息", palette.blobB) { SkipperAccess.openAppInfo(context) }
                }
            }

            SectionCard {
                BodyText("这是尽力而为的辅助功能，广告可能在跳过或静音前短暂出现。")
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    asking?.let { helper ->
        AlertDialog(
            onDismissRequest = { asking = null },
            title = { Text(helper.title) },
            text = { Text(helper.disclosure) },
            confirmButton = {
                TextButton(
                    onClick = {
                        asking = null
                        when (helper) {
                            Helper.YOUTUBE -> SkipperAccess.openAccessibilitySettings(context)
                            Helper.MUSIC -> SkipperAccess.openNotificationAccess(context)
                        }
                    }
                ) { Text("同意") }
            },
            dismissButton = { TextButton(onClick = { asking = null }) { Text("暂不") } }
        )
    }
}

@Composable
private fun HelperCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String,
    on: Boolean,
    onAction: () -> Unit
) {
    val palette = LocalGlassPalette.current
    SectionCard {
        CardHeading(icon, tint, title)
        Spacer(modifier = Modifier.height(10.dp))
        BodyText(body)
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(
                text = if (on) "已开启" else "已关闭",
                color = if (on) palette.activeGreen else palette.subtleText,
                pulse = on
            )
            Spacer(modifier = Modifier.weight(1f))
            PillButton(if (on) "管理" else "开启", tint, onAction)
        }
    }
}

@Composable
private fun CardHeading(icon: ImageVector, tint: Color, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GlassIconTile(icon = icon, tint = tint)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PillButton(label: String, tint: Color, onClick: () -> Unit) {
    GlassSurface(shape = RoundedCornerShape(999.dp), tint = tint, onClick = onClick) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )
    }
}
