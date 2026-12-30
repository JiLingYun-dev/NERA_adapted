package com.adshield.app.filters.sources

import android.os.Build
import com.adshield.app.database.entities.FilterListEntity

object DefaultFilterSources {
    private const val HAGEZI = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock"

    val DEFAULT_LISTS: List<FilterListEntity> = listOf(
        FilterListEntity(
            id = "adguard_dns",
            name = "核心防护",
            description = "拦截常见广告、弹窗和追踪器。",
            sourceUrl = "https://adguardteam.github.io/AdGuardSDNSFilter/Filters/filter.txt",
            category = "AD",
            license = "GPL-3.0",
            enabled = true,
            isDefault = true,
            fileName = "adguard_dns.txt"
        ),
        FilterListEntity(
            id = "hagezi_light",
            name = "轻量防护",
            description = "温和拦截横幅广告和追踪器。",
            sourceUrl = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock/light.txt",
            category = "TRACKER",
            license = "GPL-3.0",
            enabled = false,
            isDefault = true,
            fileName = "hagezi_light.txt"
        ),
        FilterListEntity(
            id = "hagezi_pro",
            name = "强力防护",
            description = "更严格地拦截浏览器、游戏和应用内广告。",
            sourceUrl = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock/pro.txt",
            category = "AD",
            license = "GPL-3.0",
            enabled = true,
            isDefault = true,
            fileName = "hagezi_pro.txt"
        ),
        FilterListEntity(
            id = "hagezi_tif",
            name = "诈骗防护",
            description = "拦截钓鱼、恶意软件和虚假店铺。",
            sourceUrl = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock/tif.txt",
            category = "MALWARE",
            license = "GPL-3.0",
            enabled = false,
            isDefault = true,
            fileName = "hagezi_tif.txt"
        ),
        FilterListEntity(
            id = "stevenblack_hosts",
            name = "StevenBlack 经典名单",
            description = "社区维护的热门广告软件与不良网站名单。",
            sourceUrl = "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts",
            category = "AD",
            license = "MIT",
            enabled = false,
            isDefault = true,
            fileName = "stevenblack_hosts.txt"
        ),
        FilterListEntity(
            id = "hagezi_native_amazon",
            name = "亚马逊追踪器拦截",
            description = "阻止亚马逊购物和媒体服务的后台追踪。",
            sourceUrl = "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/adblock/native.amazon.txt",
            category = "TRACKER",
            license = "GPL-3.0",
            enabled = false,
            isDefault = true,
            fileName = "hagezi_native_amazon.txt"
        ),
        FilterListEntity(
            id = "hagezi_popup",
            name = "弹窗防护",
            description = "拦截浏览器弹窗、背弹窗和强制跳转。",
            sourceUrl = "$HAGEZI/popupads.txt",
            category = "AD",
            license = "GPL-3.0",
            enabled = true,
            isDefault = true,
            fileName = "hagezi_popup.txt"
        ),
        FilterListEntity(
            id = "hagezi_pro_plus",
            name = "极限防护",
            description = "最全面的广告与追踪名单，可能影响少数网站。",
            sourceUrl = "$HAGEZI/pro.plus.txt",
            category = "AD",
            license = "GPL-3.0",
            enabled = false,
            isDefault = true,
            fileName = "hagezi_pro_plus.txt"
        ),
        FilterListEntity(
            id = "hagezi_doh",
            name = "阻止 DNS 绕过",
            description = "阻止应用和浏览器使用自带 DNS。如果你使用私人 DNS，请关闭此项。",
            sourceUrl = "$HAGEZI/doh.txt",
            category = "TRACKER",
            license = "GPL-3.0",
            enabled = false,
            isDefault = true,
            fileName = "hagezi_doh.txt"
        ),
        FilterListEntity(
            id = "anti_ad_cn",
            name = "国内广告与追踪增强（Anti-AD）",
            description = "针对国内应用、网站和智能电视广告的社区名单，覆盖常见国内广告与追踪域名。",
            sourceUrl = "https://anti-ad.net/easylist.txt",
            category = "AD",
            license = "MIT",
            enabled = true,
            isDefault = true,
            fileName = "anti_ad_cn.txt"
        ),
        phoneMakerList("xiaomi", "小米系统广告", "native.xiaomi", listOf("xiaomi", "redmi", "poco")),
        phoneMakerList("samsung", "三星系统广告", "native.samsung", listOf("samsung")),
        phoneMakerList("oppo", "OPPO、realme 和一加广告", "native.oppo-realme", listOf("oppo", "realme", "oneplus")),
        phoneMakerList("vivo", "vivo 和 iQOO 广告", "native.vivo", listOf("vivo", "iqoo")),
        phoneMakerList("huawei", "华为 / 荣耀系统广告", "native.huawei", listOf("huawei", "honor")),
        phoneMakerList("tiktok", "TikTok 追踪", "native.tiktok", emptyList())
    )

    /** Enabled automatically only on phones made by one of [makers]. */
    private fun phoneMakerList(key: String, name: String, file: String, makers: List<String>): FilterListEntity {
        val maker = Build.MANUFACTURER?.lowercase().orEmpty()
        return FilterListEntity(
            id = "hagezi_native_$key",
            name = name,
            description = "拦截该厂商内置广告和遥测。",
            sourceUrl = "$HAGEZI/$file.txt",
            category = "TRACKER",
            license = "GPL-3.0",
            enabled = maker in makers,
            isDefault = true,
            fileName = "hagezi_native_$key.txt"
        )
    }
}
