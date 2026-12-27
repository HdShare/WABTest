package io.github.hdshare.wabtest.ui.screen.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.hdshare.wabtest.core.test.ConfigItem
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.hdshare.wabtest.core.test.TestItem
import io.github.hdshare.wabtest.core.test.TestManager
import io.github.hdshare.wabtest.core.util.ConfigValueManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal val ConfigItem.id: String get() = "${type.name}:$key"

internal enum class SettingsPageKind {
    HOME, GROUP, SEARCH, MANUAL, DEBUG, TROUBLESHOOTING, ABOUT,
}

internal data class SettingsPage(
    val kind: SettingsPageKind = SettingsPageKind.HOME,
    val groupIndex: Int = 0,
    val manualOnly: Boolean = false,
    val groupOnly: Boolean = false,
) {
    val isGroupScoped: Boolean get() = kind == SettingsPageKind.GROUP || groupOnly
}

internal fun List<SettingsPage>.visiblePageIndex(state: SettingsState): Int {
    if (state.busy || state.showBeta) return lastIndex
    return indexOfLast { !it.isGroupScoped || it.groupIndex >= state.betaCount }
}

internal enum class SettingsAction(val title: String, val url: String? = null) {
    RESTART("重启宿主"),
    DEBUG("调试功能"),
    SHOW_BETA("显示测试分组"),
    ENABLE_ALL("一键开启"),
    MANUAL("手动配置"),
    TROUBLESHOOTING("故障排查"),
    DELETE_CONFIG("删除配置"),
    ABOUT("关于模块"),
    PROJECT("在 GitHub 查看源码", "https://github.com/HdShare/WABTest"),
    TELEGRAM_CHANNEL("加入 Telegram 频道", "https://t.me/Hd_WAuxiliary_CI"),
    TELEGRAM_GROUP("加入 Telegram 群组", "https://t.me/Hd_WAuxiliary"),
}

internal sealed interface SettingsRow {
    data class Group(val index: Int) : SettingsRow

    data class Config(
        val item: ConfigItem,
        val groupIndex: Int,
        val configIndex: Int,
        val path: String? = null,
    ) : SettingsRow

    data class Action(val action: SettingsAction) : SettingsRow
}

internal fun SettingsPage.rows(
    groups: List<TestItem>,
    betaCount: Int,
    query: String,
    showBeta: Boolean = false,
): List<SettingsRow> = buildList {
    val firstGroup = if (showBeta) 0 else betaCount
    when (kind) {
        SettingsPageKind.HOME -> for (index in firstGroup until groups.size) {
            add(SettingsRow.Group(index))
        }
        SettingsPageKind.GROUP -> {
            if (groupIndex < firstGroup) return@buildList
            groups.getOrNull(groupIndex)?.configs?.forEachIndexed { configIndex, config ->
                add(SettingsRow.Config(config, groupIndex, configIndex))
            }
        }
        SettingsPageKind.DEBUG -> {
            if (betaCount > 0) add(SettingsRow.Action(SettingsAction.SHOW_BETA))
            add(SettingsRow.Action(SettingsAction.ENABLE_ALL))
            add(SettingsRow.Action(SettingsAction.MANUAL))
        }
        SettingsPageKind.TROUBLESHOOTING -> add(SettingsRow.Action(SettingsAction.DELETE_CONFIG))
        SettingsPageKind.ABOUT -> {
            add(SettingsRow.Action(SettingsAction.PROJECT))
            add(SettingsRow.Action(SettingsAction.TELEGRAM_CHANNEL))
            add(SettingsRow.Action(SettingsAction.TELEGRAM_GROUP))
        }
        SettingsPageKind.MANUAL, SettingsPageKind.SEARCH -> {
            val searching = kind == SettingsPageKind.SEARCH
            val keyword = query.trim()
            if (searching && keyword.isEmpty()) return@buildList
            val manual = manualOnly || kind == SettingsPageKind.MANUAL
            for (index in firstGroup until groups.size) {
                if (groupOnly && index != groupIndex) continue
                val group = groups[index]
                val groupMatches = !searching ||
                    group.group.key.contains(keyword, ignoreCase = true) ||
                    group.group.name.contains(keyword, ignoreCase = true)
                val path = when {
                    !showBeta -> group.group.name
                    index < betaCount -> "测试 · ${group.group.name}"
                    else -> "稳定 · ${group.group.name}"
                }
                group.configs.forEachIndexed { configIndex, config ->
                    if (manual && config.ui.type == ConfigUiType.SWITCH) return@forEachIndexed
                    if (
                        groupMatches ||
                        config.key.contains(keyword, ignoreCase = true) ||
                        config.name.contains(keyword, ignoreCase = true) ||
                        config.desc.contains(keyword, ignoreCase = true)
                    ) {
                        add(SettingsRow.Config(config, index, configIndex, path))
                    }
                }
            }
        }
    }
}

internal class SettingsFailure(val title: String, val message: String)

internal class SettingsState(
    val groups: List<TestItem>,
    val betaCount: Int,
) {
    private enum class Operation { LOAD, WRITE }

    private val stableConfigs = groups.drop(betaCount).flatMap { it.configs }
    private val betaConfigs = groups.take(betaCount).flatMap { it.configs }
    private val stableSwitches = stableConfigs.filter { it.ui.type == ConfigUiType.SWITCH }
    private val allSwitches = betaConfigs.filter { it.ui.type == ConfigUiType.SWITCH } + stableSwitches
    private val switches get() = if (showBeta) allSwitches else stableSwitches

    private var operation by mutableStateOf<Operation?>(null)
    val busy: Boolean get() = operation != null
    val writing: Boolean get() = operation == Operation.WRITE
    val values = mutableStateMapOf<String, String?>()
    val unavailableSwitchCount: Int get() = switches.count { it.id !in values }

    var loaded by mutableStateOf(false)
        private set
    var showBeta by mutableStateOf(false)
        private set
    var error by mutableStateOf<SettingsFailure?>(null)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    suspend fun load() = perform(
        operation = Operation.LOAD,
        onFailure = { message ->
            if (loaded) error = SettingsFailure("测试分组加载失败", message) else loadError = message
        },
        block = ::reloadValues,
    )

    suspend fun toggleBeta() = perform(Operation.LOAD, failWith("测试分组加载失败")) {
        if (showBeta) {
            showBeta = false
            if (!loaded) reloadValues()
        } else if (loaded && betaCount > 0) {
            loadBeta()
        }
    }

    suspend fun save(
        config: ConfigItem,
        value: String,
    ) = perform(Operation.WRITE, failWith("保存失败"), requiresValues = true) {
        check(config.id in values) { "此配置尚未成功读取，请重试" }
        withContext(Dispatchers.IO) { ConfigValueManager.putValue(config, value) }
        values[config.id] = value
    }

    suspend fun enableAll() = perform(Operation.WRITE, failWith("一键开启失败"), requiresValues = true) {
        val targets = switches.filter { it.id in values }
        try {
            withContext(Dispatchers.IO) {
                targets.forEach { ConfigValueManager.putValue(it, it.ui.values.on) }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (writeError: Exception) {
            try {
                reloadValues()
            } catch (error: CancellationException) {
                throw error
            } catch (readError: Exception) {
                if (!loaded) loadError = readError.message ?: readError.javaClass.simpleName
                throw IllegalStateException(
                    "一键开启未全部完成，重新读取配置也失败，请重试。\n" +
                        "${writeError.message ?: writeError.javaClass.simpleName}\n" +
                        (readError.message ?: readError.javaClass.simpleName),
                    writeError,
                ).apply { addSuppressed(readError) }
            }
            throw IllegalStateException(
                "一键开启未全部完成，已重新读取可用配置。\n${writeError.message ?: writeError.javaClass.simpleName}",
                writeError,
            )
        }
        targets.forEach { values[it.id] = it.ui.values.on }
    }

    suspend fun deleteConfig(
        delete: () -> Boolean,
        onDeleted: () -> Unit,
    ) = perform(
        operation = Operation.WRITE,
        onFailure = { message ->
            loadError = message
            error = SettingsFailure("删除失败", message)
        },
    ) {
        loaded = false
        showBeta = false
        values.clear()
        check(withContext(Dispatchers.IO) { delete() }) { "部分配置文件无法删除，请重试" }
        onDeleted()
    }

    private suspend fun reloadValues() {
        val includeBeta = showBeta
        loadError = null
        loaded = false
        showBeta = false
        values.clear()
        values.putAll(readValues(stableConfigs, allowPartial = true))
        try {
            if (includeBeta) loadBeta()
        } finally {
            loaded = true
        }
    }

    private suspend fun loadBeta() {
        values.putAll(readValues(betaConfigs))
        showBeta = true
    }

    private suspend fun readValues(
        configs: List<ConfigItem>,
        allowPartial: Boolean = false,
    ): Map<String, String?> = withContext(Dispatchers.IO) {
        val snapshot = mutableMapOf<String, String?>()
        var firstError: Exception? = null
        for (config in configs) {
            try {
                snapshot[config.id] = ConfigValueManager.getValue(config)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (!allowPartial) throw error
                if (firstError == null) firstError = error
            }
        }
        if (snapshot.isEmpty() && firstError != null) throw firstError
        snapshot
    }

    fun clearError() { error = null }

    private fun failWith(title: String): (String) -> Unit = { error = SettingsFailure(title, it) }

    private suspend fun perform(
        operation: Operation,
        onFailure: (String) -> Unit,
        requiresValues: Boolean = false,
        block: suspend () -> Unit,
    ) {
        if (busy || (requiresValues && !loaded)) return
        this.operation = operation
        error = null
        try {
            block()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            onFailure(error.message ?: error.javaClass.simpleName)
        } finally {
            this.operation = null
        }
    }
}

internal fun SettingsRow.isBeta(betaCount: Int): Boolean? =
    (this as? SettingsRow.Group)?.let { it.index < betaCount }

internal val SettingsRow.stableKey: String
    get() = when (this) {
        is SettingsRow.Config -> "config:$groupIndex:$configIndex:${item.id}"
        is SettingsRow.Group -> "group:$index"
        is SettingsRow.Action -> "action:${action.name}"
    }

internal fun SettingsRow.isEnabled(state: SettingsState): Boolean = when (this) {
    is SettingsRow.Config -> state.loaded && !state.busy
    is SettingsRow.Action -> when (action) {
        SettingsAction.ENABLE_ALL, SettingsAction.SHOW_BETA, SettingsAction.DELETE_CONFIG -> !state.busy
        SettingsAction.RESTART -> !state.writing
        else -> true
    }
    is SettingsRow.Group -> true
}

internal class SettingsPageActions(
    val onBack: () -> Unit,
    val onSearch: () -> Unit,
    val onRowClick: (SettingsRow) -> Unit,
    val onValueChanged: (ConfigItem, String) -> Unit,
    val onRestart: () -> Unit,
    val onRetryLoad: () -> Unit,
)

internal class SettingsPageUiState(
    val settings: SettingsState,
    val page: SettingsPage,
    val title: String,
    val rows: List<SettingsRow>,
    val showProgress: Boolean,
) {
    val needsValues: Boolean
        get() = page.kind == SettingsPageKind.GROUP || page.kind == SettingsPageKind.SEARCH ||
            page.kind == SettingsPageKind.MANUAL
}

internal fun SettingsRow.title(groups: List<TestItem>): String = when (this) {
    is SettingsRow.Group -> groups[index].group.name
    is SettingsRow.Config -> item.name
    is SettingsRow.Action -> action.title
}

internal fun SettingsRow.description(): String? = when (this) {
    is SettingsRow.Config -> path ?: item.desc
    else -> null
}

internal fun SettingsRow.value(
    groups: List<TestItem>,
    values: Map<String, String?>,
): String? = when (this) {
    is SettingsRow.Group -> "${groups[index].configs.size} 项"
    is SettingsRow.Config -> when (item.ui.type) {
        ConfigUiType.SWITCH -> null
        ConfigUiType.SINGLE_CHOICE -> TestManager.getOptionAlias(item.ui.options, values[item.id]) ?: "未设置"
        ConfigUiType.INPUT -> values[item.id]
    }
    is SettingsRow.Action -> null
}
