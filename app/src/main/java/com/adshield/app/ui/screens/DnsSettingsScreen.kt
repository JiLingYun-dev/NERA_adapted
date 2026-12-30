package com.adshield.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.adshield.app.filtering.dns.BlockResponseMode
import com.adshield.app.network.doh.ResolverHealth
import com.adshield.app.network.doh.ResolverStatus
import com.adshield.app.network.upstream.DnsProtocol
import com.adshield.app.network.upstream.DnsProviders
import com.adshield.app.settings.UserSettings
import com.adshield.app.ui.components.AdShieldTopBar
import com.adshield.app.ui.components.GlassSwitch
import com.adshield.app.ui.components.SectionCard
import com.adshield.app.ui.components.SectionHeader
import com.adshield.app.ui.components.StatusPill
import com.adshield.app.ui.theme.LocalGlassPalette

@Composable
fun DnsSettingsScreen(
    settings: UserSettings,
    resolverStatus: ResolverStatus,
    probeResult: String?,
    isProbing: Boolean,
    onBack: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onSelectProtocol: (DnsProtocol) -> Unit,
    onSaveCustomDoh: (String) -> Boolean,
    onSelectBlockMode: (BlockResponseMode) -> Unit,
    onToggleBlockDot853: (Boolean) -> Unit,
    onTestResolver: () -> Unit
) {
    val palette = LocalGlassPalette.current
    var showCustomDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AdShieldTopBar(title = "隐私解析服务器", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val healthColor = when (resolverStatus.health) {
                ResolverHealth.HEALTHY -> palette.activeGreen
                ResolverHealth.DEGRADED -> palette.warning
                ResolverHealth.ERROR -> palette.destructive
                ResolverHealth.IDLE -> palette.subtleText
            }
            val healthLabel = when (resolverStatus.health) {
                ResolverHealth.HEALTHY -> "运行良好"
                ResolverHealth.DEGRADED -> "较慢或正在重试"
                ResolverHealth.ERROR -> "无响应"
                ResolverHealth.IDLE -> "等待测试"
            }

            SectionCard(contentPadding = 16) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(text = healthLabel, color = healthColor)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (resolverStatus.lastLatencyMs > 0)
                                "响应速度：${resolverStatus.lastLatencyMs} 毫秒"
                            else
                                "点击“检测”测试所选服务器",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!probeResult.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = probeResult,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.activeGreen
                            )
                        }
                    }
                    TextButton(onClick = onTestResolver, enabled = !isProbing) {
                        if (isProbing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("检测")
                        }
                    }
                }
            }

            SectionHeader("连接隐私")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val labels = mapOf(
                    DnsProtocol.DOH to "DoH 加密",
                    DnsProtocol.DOT to "DoT 加密",
                    DnsProtocol.UDP to "普通 UDP"
                )
                DnsProtocol.entries.forEachIndexed { idx, proto ->
                    SegmentedButton(
                        selected = settings.dnsProtocol == proto,
                        onClick = { onSelectProtocol(proto) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = DnsProtocol.entries.size)
                    ) {
                        Text(labels[proto] ?: proto.name, maxLines = 1)
                    }
                }
            }
            Text(
                text = when (settings.dnsProtocol) {
                    DnsProtocol.DOH -> "推荐：让 Wi-Fi 或移动网络提供商看不到你的域名查询。"
                    DnsProtocol.DOT -> "适用于多数网络的加密解析方式。"
                    DnsProtocol.UDP -> "未加密的基础模式。除非当前网络阻止加密解析，否则建议选择 DoH 加密。"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (settings.dnsProtocol == DnsProtocol.UDP) palette.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            SectionHeader("选择服务器")
            SectionCard(contentPadding = 0) {
                DnsProviders.ALL.forEach { provider ->
                    val selected = settings.dnsProviderId == provider.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectProvider(provider.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = { onSelectProvider(provider.id) })
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                provider.name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                provider.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(start = 56.dp), color = palette.divider)
                }

                val customSelected = settings.dnsProviderId == DnsProviders.CUSTOM_PROVIDER_ID
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCustomDialog = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = customSelected, onClick = { showCustomDialog = true })
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "自定义服务器地址",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = settings.customDohUrl.ifBlank { "点击添加私有 HTTPS 解析地址" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            SectionHeader("拦截后的响应方式")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = settings.blockResponseMode == BlockResponseMode.ZERO_IP,
                    onClick = { onSelectBlockMode(BlockResponseMode.ZERO_IP) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("静默拦截", maxLines = 1) }
                SegmentedButton(
                    selected = settings.blockResponseMode == BlockResponseMode.NXDOMAIN,
                    onClick = { onSelectBlockMode(BlockResponseMode.NXDOMAIN) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("返回不存在", maxLines = 1) }
            }
            SectionCard(contentPadding = 16) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "阻止应用绕过 NERA",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "如果手机的私人 DNS 设置导致网站加载异常，请关闭此项。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlassSwitch(checked = settings.blockDotPort853, onCheckedChange = onToggleBlockDot853)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCustomDialog) {
        var urlInput by remember { mutableStateOf(settings.customDohUrl.ifBlank { "https://" }) }
        var urlError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("添加私有服务器地址") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it; urlError = null },
                        label = { Text("https://example.com/dns-query") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "该地址会加密保存在本机。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (urlError != null) {
                        Text(urlError!!, style = MaterialTheme.typography.bodySmall, color = palette.destructive)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (onSaveCustomDoh(urlInput)) showCustomDialog = false
                        else urlError = "请输入有效的公共 https:// 地址。"
                    }
                ) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("取消") }
            }
        )
    }
}
