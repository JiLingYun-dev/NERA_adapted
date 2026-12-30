package com.adshield.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adshield.app.ui.components.AdShieldTopBar
import com.adshield.app.ui.components.SectionCard
import com.adshield.app.ui.components.SectionHeader

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdShieldTopBar(title = "隐私与限制", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionHeader("哪些数据留在本机")
            SectionCard {
                BulletItem("所有广告拦截判断都在你的手机上完成。")
                BulletItem("无需账号、注册、订阅或隐藏费用。")
                BulletItem("NERA 内部没有追踪、统计分析或广告。")
                BulletItem("NERA 不会保存你访问的网站或应用记录。")
                BulletItem("只保存简单的每日汇总数据（例如拦截了多少广告）。")
                BulletItem("已关闭云备份，让你的设置保持私密。")
            }

            SectionHeader("哪些功能会联网")
            SectionCard {
                BulletItem("域名查询会发送到你选择的隐私解析服务器，以便加载网页。使用加密模式时，Wi-Fi 或移动网络提供商读不到这些查询。")
                BulletItem("拦截名单更新会通过安全连接直接从公共广告过滤源下载，不会发送你的个人信息。")
                BulletItem("你的视频、聊天和购物流量会直接连接你使用的应用，不会经过任何 NERA 服务器。")
            }

            SectionHeader("NERA 不会做的事")
            SectionCard {
                BulletItem("不会读取你的密码、消息或加密网页。")
                BulletItem("不会安装安全证书，也不需要 root 权限。")
                BulletItem("不会把你的浏览活动发送给任何人。")
            }

            SectionHeader("功能边界")
            SectionCard {
                Text(
                    "没有既安全又尊重隐私的广告拦截器能去除所有场景中的每一条广告。以下是实际效果：",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                BulletItem("对 Chrome、游戏、新闻和购物应用中的横幅、弹窗、重定向和追踪效果很好。")
                BulletItem("直接嵌入视频或音频流的广告（例如 YouTube 视频广告、Spotify 音频广告和 Instagram/Facebook 信息流广告）位于加密流量中，DNS 过滤不会处理它们。")
                BulletItem("广告跳过功能默认关闭，开启后只读取 YouTube 应用的屏幕或 Spotify 播放器的信息，看到的内容不会保存或发送。")
                BulletItem("如果 Chrome 开启了“使用安全 DNS”，它可能绕过 NERA。请查看“模式与设置指南”中的快速设置方法。")
                BulletItem("部分手机会为省电而强制停止后台应用。允许 NERA 不受限制运行，可以让它保持更长时间的防护。")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BulletItem(text: String) {
    Text(
        text = "•  $text",
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 3.5.dp)
    )
}
