package com.adshield.app.filters.updater

import android.content.Context
import com.adshield.app.database.dao.CustomRuleDao
import com.adshield.app.database.dao.FilterListDao
import com.adshield.app.database.entities.CustomRuleEntity
import com.adshield.app.database.entities.FilterListEntity
import com.adshield.app.filtering.matcher.FilterMatcher
import com.adshield.app.filtering.parser.FilterRuleParser
import com.adshield.app.filtering.rules.RuleAction
import com.adshield.app.filtering.rules.RuleCategory
import com.adshield.app.filters.sources.DefaultFilterSources
import com.adshield.app.filters.validator.FilterListValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

data class UpdateSummary(
    val updatedCount: Int,
    val failedCount: Int,
    val errors: List<String> = emptyList()
)

class FilterRepository(
    private val context: Context,
    private val filterListDao: FilterListDao,
    private val customRuleDao: CustomRuleDao,
    private val matcher: FilterMatcher
) {
    private val filtersDir: File = File(context.filesDir, "filters").apply { mkdirs() }
    private val reloadMutex = Mutex()
    private val downloadMutex = Mutex()
    private var loadedOnce = false

    private val _activeRuleCount = MutableStateFlow(0)
    val activeRuleCount: StateFlow<Int> = _activeRuleCount.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun observeFilterLists(): Flow<List<FilterListEntity>> = filterListDao.observeAll()
    fun observeCustomRules(): Flow<List<CustomRuleEntity>> = customRuleDao.observeAll()

    suspend fun ensureLoaded() {
        if (!loadedOnce) {
            seedDefaultsIfNeeded()
            reloadMatcher()
        }
    }

    suspend fun seedDefaultsIfNeeded() = withContext(Dispatchers.IO) {
        filterListDao.insertAllIgnore(DefaultFilterSources.DEFAULT_LISTS)
    }

    /** Switches the managed lists to match [level], reloads rules and fetches anything missing. */
    suspend fun applyProtectionLevel(level: ProtectionLevel) {
        withContext(Dispatchers.IO) {
            seedDefaultsIfNeeded()
            for (id in ProtectionLevel.MANAGED_IDS) {
                filterListDao.setEnabled(id, id in level.listIds)
            }
        }
        reloadMatcher()
        downloadMissingEnabledLists()
    }

    suspend fun setFilterEnabled(id: String, enabled: Boolean) {
        filterListDao.setEnabled(id, enabled)
        reloadMatcher()
        if (enabled) {
            val entity = filterListDao.getById(id)
            if (entity != null && entity.lastUpdatedMs == 0L) {
                downloadMissingEnabledLists()
            }
        }
    }

    /**
     * Automatically downloads any enabled filter list that has never been downloaded yet.
     * Ensures fresh installs immediately get full Chrome & app ad-blocking coverage.
     */
    suspend fun downloadMissingEnabledLists() = downloadMutex.withLock {
        withContext(Dispatchers.IO) {
            seedDefaultsIfNeeded()
            val missing = filterListDao.getAll().filter { it.enabled && it.lastUpdatedMs == 0L }
            if (missing.isEmpty()) return@withContext
            _isUpdating.value = true
            try {
                for (entity in missing) {
                    downloadAndSwap(entity)
                }
                reloadMatcher()
            } finally {
                _isUpdating.value = false
            }
        }
    }

    suspend fun addCustomFilter(name: String, url: String, category: RuleCategory): Result<FilterListEntity> {
        val cleanName = name.trim().take(80)
        val cleanUrl = url.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("请输入名单名称。"))
        }
        if (!FilterListValidator.isValidFilterUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("名单链接必须是有效的 HTTPS 地址（仅接受 HTTPS，且主机名不得为 localhost）。"))
        }
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val entity = FilterListEntity(
            id = id,
            name = cleanName,
            description = "用户自定义的 HTTPS 过滤名单。",
            sourceUrl = cleanUrl,
            category = category.name,
            license = "Custom",
            enabled = true,
            isDefault = false,
            fileName = "$id.txt"
        )
        filterListDao.upsert(entity)
        val updateErr = downloadAndSwap(entity)
        reloadMatcher()
        return if (updateErr == null) {
            Result.success(filterListDao.getById(id) ?: entity)
        } else {
            Result.success(filterListDao.getById(id) ?: entity.copy(lastError = updateErr))
        }
    }

    suspend fun removeCustomFilter(entity: FilterListEntity) = withContext(Dispatchers.IO) {
        if (entity.isDefault) return@withContext
        filterListDao.deleteCustom(entity.id)
        File(filtersDir, entity.fileName).delete()
        reloadMatcher()
    }

    suspend fun restoreDefaultLists() = withContext(Dispatchers.IO) {
        filterListDao.deleteDefaults()
        filterListDao.insertAllIgnore(DefaultFilterSources.DEFAULT_LISTS)
        reloadMatcher()
    }

    suspend fun updateSingleList(id: String): String? = downloadMutex.withLock {
        withContext(Dispatchers.IO) {
            val entity = filterListDao.getById(id) ?: return@withContext "未找到该名单。"
            _isUpdating.value = true
            try {
                val err = downloadAndSwap(entity)
                reloadMatcher()
                err
            } finally {
                _isUpdating.value = false
            }
        }
    }

    suspend fun updateAllEnabledLists(): UpdateSummary = downloadMutex.withLock {
        withContext(Dispatchers.IO) {
            _isUpdating.value = true
            try {
                seedDefaultsIfNeeded()
                val enabled = filterListDao.getAll().filter { it.enabled }
                var ok = 0
                var fail = 0
                val errors = ArrayList<String>()
                for (entity in enabled) {
                    val err = downloadAndSwap(entity)
                    if (err == null) ok++ else {
                        fail++
                        errors.add("${entity.name}: $err")
                    }
                }
                reloadMatcher()
                UpdateSummary(updatedCount = ok, failedCount = fail, errors = errors)
            } finally {
                _isUpdating.value = false
            }
        }
    }

    /**
     * 为国内网络环境增加名单镜像回退：GitHub Raw 与 GitHub Pages 源优先直连，
     * 失败后依次尝试 jsDelivr / gcore 镜像；Anti-AD 官网源失败后回退到 GitHub 镜像。
     */
    private fun mirrorUrls(url: String): List<String> {
        val urls = mutableListOf(url)
        val rawPrefix = "https://raw.githubusercontent.com/"
        if (url.startsWith(rawPrefix)) {
            val parts = url.removePrefix(rawPrefix).split('/', limit = 4)
            if (parts.size == 4) {
                val (owner, repo, branch, path) = parts
                urls += "https://cdn.jsdelivr.net/gh/$owner/$repo@$branch/$path"
                urls += "https://gcore.jsdelivr.net/gh/$owner/$repo@$branch/$path"
            }
        }
        if (url == "https://adguardteam.github.io/AdGuardSDNSFilter/Filters/filter.txt") {
            urls += "https://cdn.jsdelivr.net/gh/AdguardTeam/AdGuardSDNSFilter@gh-pages/Filters/filter.txt"
        }
        if (url == "https://anti-ad.net/easylist.txt") {
            urls += "https://cdn.jsdelivr.net/gh/privacy-protection-tools/anti-AD@master/anti-ad-easylist.txt"
        }
        return urls.distinct()
    }

    /**
     * 通过 HTTPS 下载名单到临时文件，校验语法和大小后原子替换本地文件。
     * 单个源失败时自动尝试可用镜像；不会发送设备标识或浏览信息。
     */
    private suspend fun downloadAndSwap(entity: FilterListEntity): String? {
        val candidates = mirrorUrls(entity.sourceUrl).filter { FilterListValidator.isValidFilterUrl(it) }
        if (candidates.isEmpty()) {
            val err = "链接无效或不安全（需要 HTTPS）。"
            filterListDao.update(entity.copy(lastError = err))
            return err
        }

        val tmpFile = File(filtersDir, "${entity.fileName}.tmp")
        val targetFile = File(filtersDir, entity.fileName)
        var lastError: String? = null

        for (url in candidates) {
            try {
                runCatching { tmpFile.delete() }
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "text/plain")
                    .header("User-Agent", "NERA")
                    .get()
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body ?: throw IllegalStateException("响应内容为空。")
                    var totalRead = 0L
                    body.byteStream().use { inp ->
                        FileOutputStream(tmpFile).use { out ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val n = inp.read(buf)
                                if (n <= 0) break
                                totalRead += n
                                if (totalRead > FilterListValidator.MAX_FILTER_FILE_BYTES) {
                                    throw IllegalStateException("文件超过最大允许大小（35 MB）。")
                                }
                                out.write(buf, 0, n)
                            }
                        }
                    }
                }

                val category = parseCategory(entity.category)
                val validation = FilterListValidator.validateFile(tmpFile, category)
                val stats = validation.getOrElse { throw it }

                // Atomic swap preserving previous working file on any failure
                if (targetFile.exists()) {
                    val backupFile = File(filtersDir, "${entity.fileName}.bak")
                    if (backupFile.exists()) backupFile.delete()
                    if (!targetFile.renameTo(backupFile)) {
                        tmpFile.copyTo(targetFile, overwrite = true)
                        tmpFile.delete()
                    } else {
                        if (tmpFile.renameTo(targetFile)) {
                            backupFile.delete()
                        } else {
                            backupFile.renameTo(targetFile)
                            throw IllegalStateException("替换更新后的名单文件失败。")
                        }
                    }
                } else {
                    if (!tmpFile.renameTo(targetFile)) {
                        tmpFile.copyTo(targetFile, overwrite = true)
                        tmpFile.delete()
                    }
                }

                filterListDao.update(
                    entity.copy(
                        ruleCount = stats.importedCount,
                        unsupportedCount = stats.unsupportedLines + stats.invalidLines,
                        lastUpdatedMs = System.currentTimeMillis(),
                        lastError = null
                    )
                )
                return null
            } catch (e: Exception) {
                lastError = (e.message ?: "下载失败").take(120)
                runCatching { tmpFile.delete() }
            }
        }

        val msg = lastError ?: "下载失败"
        filterListDao.update(entity.copy(lastError = msg))
        return msg
    }

    suspend fun addCustomRule(rawPattern: String, isAllow: Boolean, note: String = ""): Result<Unit> {
        val trimmed = rawPattern.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("请输入规则内容。"))
        }
        val formatted = when {
            trimmed.startsWith("@@") || trimmed.startsWith("||") -> trimmed
            isAllow -> "@@||$trimmed^"
            else -> "||$trimmed^"
        }
        val outcome = FilterRuleParser.parseLine(formatted, RuleCategory.CUSTOM)
        if (outcome !is FilterRuleParser.LineOutcome.Rule) {
            return Result.failure(IllegalArgumentException("规则语法无效，或使用了当前解析器不识别的格式。示例：example.com 或 ||ads.example.com^"))
        }
        val finalIsAllow = outcome.rule.action == RuleAction.ALLOW
        customRuleDao.insert(
            CustomRuleEntity(
                pattern = formatted,
                isAllow = finalIsAllow,
                enabled = true,
                note = note.trim().take(120)
            )
        )
        reloadMatcher()
        return Result.success(Unit)
    }

    suspend fun setCustomRuleEnabled(id: Long, enabled: Boolean) {
        customRuleDao.setEnabled(id, enabled)
        reloadMatcher()
    }

    suspend fun deleteCustomRule(rule: CustomRuleEntity) {
        customRuleDao.delete(rule)
        reloadMatcher()
    }

    suspend fun reloadMatcher() = reloadMutex.withLock {
        withContext(Dispatchers.IO) {
            val builder = FilterMatcher.Builder()

            // 1. Always load compact bundled starter rules so baseline blocking works offline.
            runCatching {
                context.assets.open("starter_rules.txt").bufferedReader(Charsets.UTF_8).use { reader ->
                    FilterRuleParser.parseStream(reader, RuleCategory.AD) { rule ->
                        builder.addRule(rule, isCustom = false)
                    }
                }
            }

            // 2. Load enabled downloaded filter lists.
            val lists = filterListDao.getAll().filter { it.enabled }
            for (list in lists) {
                val file = File(filtersDir, list.fileName)
                if (!file.exists() || !file.isFile) continue
                val cat = parseCategory(list.category)
                runCatching {
                    file.bufferedReader(Charsets.UTF_8).use { reader ->
                        FilterRuleParser.parseStream(reader, cat) { rule ->
                            builder.addRule(rule, isCustom = false)
                        }
                    }
                }
            }

            // 3. Load enabled custom user rules (highest precedence).
            val customRules = customRuleDao.getEnabled()
            for (entity in customRules) {
                when (val outcome = FilterRuleParser.parseLine(entity.pattern, RuleCategory.CUSTOM)) {
                    is FilterRuleParser.LineOutcome.Rule -> {
                        val rule = outcome.rule.copy(
                            action = if (entity.isAllow) RuleAction.ALLOW else RuleAction.BLOCK,
                            category = RuleCategory.CUSTOM
                        )
                        builder.addRule(rule, isCustom = true)
                    }
                    else -> Unit
                }
            }

            val snapshot = builder.build()
            matcher.replaceSnapshot(snapshot)
            _activeRuleCount.value = snapshot.totalRules
            loadedOnce = true
        }
    }

    private fun parseCategory(raw: String): RuleCategory =
        runCatching { RuleCategory.valueOf(raw) }.getOrDefault(RuleCategory.AD)
}
