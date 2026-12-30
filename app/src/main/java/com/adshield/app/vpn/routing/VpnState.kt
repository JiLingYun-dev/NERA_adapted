package com.adshield.app.vpn.routing

import com.adshield.app.network.connectivity.NetworkType

enum class ProtectionState {
    INACTIVE,
    CONNECTING,
    ACTIVE,
    PAUSED,
    ERROR
}

enum class VpnEngineMode(val label: String, val description: String) {
    FULL_TUNNEL(
        label = "标准模式",
        description = "在 Chrome、游戏以及忽略常规手机设置的应用中实现最佳广告拦截效果。"
    ),
    DNS_ONLY(
        label = "省电模式",
        description = "仅检查网站域名，视频和下载流量直接联网，耗电更低。"
    )
}

enum class AppRoutingMode(val label: String) {
    ALL_APPS("所有应用"),
    EXCLUDE_SELECTED("跳过选中应用"),
    INCLUDE_SELECTED("仅选中应用")
}

data class VpnRuntimeState(
    val protectionState: ProtectionState = ProtectionState.INACTIVE,
    val activeMode: VpnEngineMode = VpnEngineMode.FULL_TUNNEL,
    val sessionStartedAtMs: Long = 0L,
    val networkType: NetworkType = NetworkType.NONE,
    val errorMessage: String? = null,
    val nativeEngineAvailable: Boolean = true,
    val txBytes: Long = 0L,
    val rxBytes: Long = 0L
)
