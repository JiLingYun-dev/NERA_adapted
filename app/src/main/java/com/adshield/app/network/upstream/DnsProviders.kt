package com.adshield.app.network.upstream

import java.net.URI

enum class DnsProtocol(val label: String) {
    DOH("DNS-over-HTTPS（DoH）"),
    DOT("DNS-over-TLS（DoT）"),
    UDP("标准 UDP（未加密）")
}

data class DnsProviderConfig(
    val id: String,
    val name: String,
    val description: String,
    val dohUrl: String,
    val dotHostname: String,
    val ipv4Addresses: List<String>,
    val ipv6Addresses: List<String>,
    val privacyNote: String,
    val filtersOnServer: Boolean = false
)

object DnsProviders {
    const val CUSTOM_PROVIDER_ID = "custom_doh"

    val ALIDNS = DnsProviderConfig(
        id = "alidns",
        name = "阿里公共 DNS",
        description = "国内节点覆盖广，解析稳定（广告由 NERA 在本地拦截）",
        dohUrl = "https://dns.alidns.com/dns-query",
        dotHostname = "dns.alidns.com",
        ipv4Addresses = listOf("223.5.5.5", "223.6.6.6"),
        ipv6Addresses = listOf("2400:3200::1", "2400:3200:baba::1"),
        privacyNote = "阿里云公共 DNS；具体日志与隐私策略以阿里云公布的信息为准。",
        filtersOnServer = false
    )

    val DNSPOD = DnsProviderConfig(
        id = "dnspod",
        name = "腾讯 DNSPod",
        description = "腾讯公共 DNS，适合国内网络作为备用解析",
        dohUrl = "https://doh.pub/dns-query",
        dotHostname = "dot.pub",
        ipv4Addresses = listOf("1.12.12.12", "120.53.53.53"),
        ipv6Addresses = listOf("2402:4e00::"),
        privacyNote = "腾讯 DNSPod 公共 DNS；具体日志与隐私策略以腾讯云公布的信息为准。",
        filtersOnServer = false
    )

    val THREESIXTY = DnsProviderConfig(
        id = "dns360",
        name = "360 安全 DNS",
        description = "国内老牌公共 DNS，支持 DoH/DoT 加密解析（广告由 NERA 本地拦截）",
        dohUrl = "https://doh.360.cn",
        dotHostname = "dot.360.cn",
        ipv4Addresses = listOf("101.226.4.6", "218.30.118.6"),
        ipv6Addresses = emptyList(),
        privacyNote = "360 安全 DNS 公共解析服务；具体日志与隐私策略以官方说明为准。",
        filtersOnServer = false
    )

    val QUAD9 = DnsProviderConfig(
        id = "quad9",
        name = "Quad9",
        description = "侧重安全性，会拦截危险网站和欺诈链接",
        dohUrl = "https://dns.quad9.net/dns-query",
        dotHostname = "dns.quad9.net",
        ipv4Addresses = listOf("9.9.9.9", "149.112.112.112"),
        ipv6Addresses = listOf("2620:fe::fe", "2620:fe::9"),
        privacyNote = "瑞士非营利组织；常规解析不记录 IP 地址。",
        filtersOnServer = true
    )

    val CLOUDFLARE = DnsProviderConfig(
        id = "cloudflare",
        name = "Cloudflare",
        description = "日常解析速度很快（广告拦截由 NERA 完成）",
        dohUrl = "https://cloudflare-dns.com/dns-query",
        dotHostname = "one.one.one.one",
        ipv4Addresses = listOf("1.1.1.1", "1.0.0.1"),
        ipv6Addresses = listOf("2606:4700:4700::1111", "2606:4700:4700::1001"),
        privacyNote = "快速任播 DNS；承诺在 24 小时内删除临时日志。",
        filtersOnServer = false
    )

    val CLOUDFLARE_SECURITY = DnsProviderConfig(
        id = "cloudflare_security",
        name = "Cloudflare 安全解析",
        description = "在 NERA 之上额外拦截危险和欺诈网站",
        dohUrl = "https://security.cloudflare-dns.com/dns-query",
        dotHostname = "security.cloudflare-dns.com",
        ipv4Addresses = listOf("1.1.1.2", "1.0.0.2"),
        ipv6Addresses = listOf("2606:4700:4700::1112", "2606:4700:4700::1002"),
        privacyNote = "与 Cloudflare 1.1.1.1 相同的隐私策略，并带恶意软件过滤。",
        filtersOnServer = true
    )

    val ADGUARD_UNFILTERED = DnsProviderConfig(
        id = "adguard_unfiltered",
        name = "AdGuard 无过滤",
        description = "快速且私密，不进行额外的服务器端拦截",
        dohUrl = "https://unfiltered.adguard-dns.com/dns-query",
        dotHostname = "unfiltered.adguard-dns.com",
        ipv4Addresses = listOf("94.140.14.140", "94.140.14.141"),
        ipv6Addresses = listOf("2a10:50c0::1:ff", "2a10:50c0::2:ff"),
        privacyNote = "无服务器端过滤，适合希望完全由本地规则控制的用户。",
        filtersOnServer = false
    )

    val ADGUARD_DEFAULT = DnsProviderConfig(
        id = "adguard_default",
        name = "AdGuard DNS",
        description = "额外拦截广告、追踪器和危险网站",
        dohUrl = "https://dns.adguard-dns.com/dns-query",
        dotHostname = "dns.adguard-dns.com",
        ipv4Addresses = listOf("94.140.14.14", "94.140.15.15"),
        ipv6Addresses = listOf("2a10:50c0::ad1:ff", "2a10:50c0::ad2:ff"),
        privacyNote = "默认不记录活动日志；同时在上游拦截广告和追踪器。",
        filtersOnServer = true
    )

    val ADGUARD_FAMILY = DnsProviderConfig(
        id = "adguard_family",
        name = "AdGuard 家庭防护",
        description = "拦截广告、追踪器和成人内容，并启用安全搜索",
        dohUrl = "https://family.adguard-dns.com/dns-query",
        dotHostname = "family.adguard-dns.com",
        ipv4Addresses = listOf("94.140.14.15", "94.140.15.16"),
        ipv6Addresses = listOf("2a10:50c0::bad1:ff", "2a10:50c0::bad2:ff"),
        privacyNote = "在解析器端拦截成人内容并强制启用安全搜索。",
        filtersOnServer = true
    )

    val ALL: List<DnsProviderConfig> = listOf(
        ALIDNS,
        DNSPOD,
        THREESIXTY,
        QUAD9,
        CLOUDFLARE,
        CLOUDFLARE_SECURITY,
        ADGUARD_UNFILTERED,
        ADGUARD_DEFAULT,
        ADGUARD_FAMILY
    )

    fun byId(id: String, customDohUrl: String = ""): DnsProviderConfig {
        if (id == CUSTOM_PROVIDER_ID && isValidCustomDohUrl(customDohUrl)) {
            val host = runCatching { URI(customDohUrl).host }.getOrNull().orEmpty()
            return DnsProviderConfig(
                id = CUSTOM_PROVIDER_ID,
                name = "自定义 DoH",
                description = host.ifBlank { "用户配置的 HTTPS 解析器" },
                dohUrl = customDohUrl.trim(),
                dotHostname = host,
                ipv4Addresses = emptyList(),
                ipv6Addresses = emptyList(),
                privacyNote = "你配置的自定义解析器，查询会直接发送到此地址。",
                filtersOnServer = false
            )
        }
        return ALL.firstOrNull { it.id == id } ?: ALIDNS
    }

    /**
     * Validates a custom DNS-over-HTTPS URL strictly:
     * - HTTPS scheme only (never HTTP)
     * - Non-empty host
     * - No embedded userinfo (user:pass@host)
     * - Not pointing to localhost or loopback
     */
    fun isValidCustomDohUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || trimmed.length > 512) return false
        return try {
            val uri = URI(trimmed)
            if (uri.scheme?.lowercase() != "https") return false
            val host = uri.host?.lowercase() ?: return false
            if (host.isBlank() || host == "localhost" || host.startsWith("127.") || host == "::1") {
                return false
            }
            if (!uri.userInfo.isNullOrEmpty()) return false
            true
        } catch (_: Exception) {
            false
        }
    }
}
