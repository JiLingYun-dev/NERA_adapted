package com.adshield.app.filters.validator

import com.adshield.app.filtering.parser.FilterRuleParser
import com.adshield.app.filtering.rules.FilterParseStats
import com.adshield.app.filtering.rules.RuleCategory
import java.io.File
import java.net.URI

object FilterListValidator {
    const val MAX_FILTER_FILE_BYTES: Long = 35L * 1024L * 1024L // 35 MB hard safety cap

    /**
     * Strictly validates custom filter list URLs:
     * - HTTPS only (no insecure HTTP)
     * - Non-empty public host (rejects localhost / loopback)
     * - No embedded credentials
     */
    fun isValidFilterUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || trimmed.length > 1024) return false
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

    /**
     * Validates a downloaded candidate file before atomically replacing the live database.
     * Rejects empty files, HTML error pages, oversized files, or files with zero valid rules.
     */
    fun validateFile(file: File, category: RuleCategory): Result<FilterParseStats> {
        if (!file.exists() || !file.isFile) {
            return Result.failure(IllegalArgumentException("下载的名单文件不存在。"))
        }
        val size = file.length()
        if (size <= 0L) {
            return Result.failure(IllegalArgumentException("下载的名单为空。"))
        }
        if (size > MAX_FILTER_FILE_BYTES) {
            return Result.failure(IllegalArgumentException("名单超过安全大小上限（35 MB）。"))
        }

        // Reject accidental HTML responses (e.g., captive portal or 404 page returned with 200).
        val head = file.inputStream().buffered().use { inp ->
            val buf = ByteArray(512)
            val n = inp.read(buf)
            if (n > 0) String(buf, 0, n, Charsets.UTF_8).lowercase() else ""
        }
        if (head.contains("<!doctype html") || head.contains("<html")) {
            return Result.failure(IllegalArgumentException("该链接返回了 HTML 页面，而不是名单文件。"))
        }

        val stats = file.bufferedReader(Charsets.UTF_8).use { reader ->
            FilterRuleParser.parseStream(reader, defaultCategory = category) { /* validate only */ }
        }
        if (stats.importedCount == 0) {
            return Result.failure(IllegalArgumentException("文件中没有找到有效的过滤规则。"))
        }
        return Result.success(stats)
    }
}
