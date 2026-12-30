package com.adshield.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adshield.app.ui.components.AdShieldTopBar
import com.adshield.app.ui.components.SectionCard
import com.adshield.app.ui.components.SectionHeader
import com.adshield.app.ui.theme.LocalGlassPalette

@Composable
fun GuideScreen(
    onBack: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    val palette = LocalGlassPalette.current

    Column(modifier = Modifier.fillMaxSize()) {
        AdShieldTopBar(title = "模式与设置指南", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader("应该选择哪种模式？")
            SectionCard(contentPadding = 18) {
                GuideRow(
                    icon = Icons.Rounded.Shield,
                    tint = palette.accent,
                    title = "标准模式（推荐）",
                    body = "为 Chrome、游戏、购物应用和新闻提供最佳防护。即使应用忽略手机默认设置，也能拦截广告。"
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = palette.divider)
                GuideRow(
                    icon = Icons.Rounded.BatterySaver,
                    tint = palette.activeGreen,
                    title = "省电模式",
                    body = "只检查域名，视频、音乐和下载流量直接联网，因此耗电更低。适合长时间使用和流媒体播放。"
                )
            }

            SectionHeader("国内网络与广告生态")
            SectionCard(contentPadding = 18) {
                GuideRow(
                    icon = Icons.Rounded.Dns,
                    tint = palette.accentSoft,
                    title = "默认解析器已适配国内网络",
                    body = "本适配版默认使用阿里公共 DNS，并提供腾讯 DNSPod、360 安全 DNS 等国内选项。国内网络下如需切换，可在“DNS 服务器”中选择；广告拦截仍由 NERA 本地名单完成。"
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = palette.divider)
                GuideRow(
                    icon = Icons.Rounded.Public,
                    tint = palette.activeGreen,
                    title = "国内广告与追踪增强名单",
                    body = "已默认启用 Anti-AD 国内广告与追踪名单，华为和荣耀设备会自动启用系统广告名单。若个别应用联网异常，可在“过滤名单”中关闭对应名单，或使用自定义允许规则放行域名。"
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = palette.divider)
                GuideRow(
                    icon = Icons.Rounded.Public,
                    tint = palette.accent,
                    title = "内置无广告浏览器国内入口",
                    body = "内置无广告浏览器默认打开必应中国，并提供百度快捷入口；浏览器内继续使用 NERA 的请求过滤和页面广告清理规则。"
                )
            }

            SectionHeader("隐藏通知（后台模式）")
            SectionCard(contentPadding = 18) {
                GuideRow(
                    icon = Icons.Rounded.NotificationsOff,
                    tint = palette.accentSoft,
                    title = "静默运行，不打扰你",
                    body = "1. 在首页开启“静默模式”。\n2. 点击下方按钮，并在 Android 设置中关闭“静默后台状态”。\n\nNERA 会在后台继续安静地保护你的手机。只要 VPN 开启，Android 状态栏就会一直显示一个小小的钥匙图标。"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = onOpenNotificationSettings,
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.accent)
                ) {
                    Text("打开通知开关")
                }
            }

            SectionHeader("Chrome 最佳效果设置")
            SectionCard(contentPadding = 18) {
                GuideRow(
                    icon = Icons.Rounded.Public,
                    tint = palette.accent,
                    title = "阻止 Chrome 绕过 NERA",
                    body = "1. 打开 Chrome → 设置 → 隐私和安全 → 使用安全 DNS。\n2. 选择“使用当前服务提供商”，或关闭该功能，让 Chrome 使用 NERA。\n3. 在 Android 设置 → 网络和互联网 → 私人 DNS 中，保持“自动”或“关闭”。\n4. 在 NERA → 过滤名单中，开启“额外应用与浏览器广告”以获得更强的横幅和弹窗拦截。"
                )
            }

            SectionHeader("关于 YouTube 和 Spotify 的说明")
            SectionCard(contentPadding = 18) {
                Text(
                    text = "NERA 可以拦截 Chrome、游戏、新闻、购物应用、YouTube 和 Spotify 中使用的第三方广告网络、弹窗、横幅和追踪器，同时尽量不影响播放和登录。\n\n但是，直接嵌入视频或音频流的广告（例如 YouTube 视频广告、Spotify 音频广告以及 Instagram/Facebook 赞助内容）位于加密流量中，DNS 过滤不会处理它们。\n\n对于这些广告，可以在首页开启“广告跳过”（跳过或静音 YouTube 广告，静音 Spotify 广告），或使用“无广告浏览器”观看。两者都属于尽力而为的辅助功能。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun GuideRow(
    icon: ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    title: String,
    body: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
