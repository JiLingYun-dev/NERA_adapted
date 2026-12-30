package com.adshield.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adshield.app.BuildConfig
import com.adshield.app.R
import com.adshield.app.ui.components.AdShieldTopBar
import com.adshield.app.ui.components.SectionCard
import com.adshield.app.ui.components.SectionHeader

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdShieldTopBar(title = "关于 NERA China", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.nera_logo),
                        contentDescription = "NERA China 图标",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            "NERA China",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "版本 ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "免费、安静、隐私优先的 Android 广告与追踪拦截工具，全部功能都在手机上本地运行，无需账号，不进行追踪，也不会读取你的私密网页流量。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionHeader("开源组件")
            SectionCard {
                LicenseRow("hev-socks5-tunnel v2.21.0", "MIT 许可证 · 本地设备隧道引擎")
                LicenseRow("lwIP / libyaml / hev-task-system", "BSD-3-Clause 与 MIT 许可证")
                LicenseRow("Jetpack Compose, Room, DataStore, WorkManager", "Apache 2.0 许可证")
                LicenseRow("OkHttp & Kotlin Coroutines", "Apache 2.0 许可证")
                LicenseRow("AdGuard DNS Filter & HaGeZi Lists", "GPL-3.0")
                LicenseRow("Anti-AD", "MIT 许可证 · 国内广告与追踪名单")
                LicenseRow("StevenBlack Hosts", "MIT 许可证")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LicenseRow(name: String, detail: String) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(name, style = MaterialTheme.typography.titleSmall)
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
