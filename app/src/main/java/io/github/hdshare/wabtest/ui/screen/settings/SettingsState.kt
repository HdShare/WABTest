package io.github.hdshare.wabtest.ui.screen.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.hdshare.wabtest.core.test.ConfigItem
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.hdshare.wabtest.core.test.TestItem
import io.github.hdshare.wabtest.core.util.ConfigValueManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

internal val ConfigItem.id: String get() = "${type.name}:$key"

@Serializable
internal enum class SettingsPageKind {
    HOME, GROUP, SEARCH, MANUAL, DEBUG, TROUBLESHOOTING, ABOUT,
}

@Serializable
internal data class SettingsPage(
    val kind: SettingsPageKind = SettingsPageKind.HOME,
    val groupIndex: Int = 0,
    val manualOnly: Boolean = false,
)

internal enum class SettingsAction(val title: String) {
    MANUAL("手动配置"), DEBUG("调试功能"), ENABLE_ALL("一键开启"),
    TROUBLESHOOTING("故障排查"), ABOUT("关于模块"), RESTART("重启宿主"),
    DELETE_CONFIG("删除配置"), PROJECT("在 GitHub 查看源码"),
    TELEGRAM_CHANNEL("加入 Telegram 频道"), TELEGRAM_GROUP("加入 Telegram 群组"),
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
    query: String,
): List<SettingsRow> = buildList {
    when (kind) {
        SettingsPageKind.HOME -> groups.indices.forEach { add(SettingsRow.Group(it)) }
        SettingsPageKind.GROUP -> {
            groups.getOrNull(groupIndex)?.configs?.forEachIndexed { configIndex, config ->
                add(SettingsRow.Config(
                    config,
                    groupIndex = groupIndex,
                    configIndex = configIndex,
                ))
            }
        }
        SettingsPageKind.DEBUG -> {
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
            groups.forEachIndexed { groupIndex, group ->
                val groupMatches = !searching || group.group.key.contains(
                    keyword,
                    ignoreCase = true,
                ) || group.group.name.contains(
                    keyword,
                    ignoreCase = true,
                )
                group.configs.forEachIndexed { configIndex, config ->
                    val matchesType = !(manualOnly || kind == SettingsPageKind.MANUAL) || config.ui.type != ConfigUiType.SWITCH
                    val matchesQuery = groupMatches || config.key.contains(
                        keyword,
                        ignoreCase = true,
                    ) ||
                        config.name.contains(
                            keyword,
                            ignoreCase = true,
                        ) || config.desc.contains(
                            keyword,
                            ignoreCase = true,
                        )
                    if (matchesType && matchesQuery) {
                        add(SettingsRow.Config(
                            config,
                            groupIndex = groupIndex,
                            configIndex = configIndex,
                            path = group.group.name,
                        ))
                    }
                }
            }
        }
    }
}

internal class SettingsFailure(val message: String)

internal class SettingsState(
    val groups: List<TestItem>,
) {
    val configs = groups.flatMap { it.configs }

    val values = mutableStateMapOf<String, String?>()

    var loaded by mutableStateOf(false)
        private set
    var busy by mutableStateOf(true)
        private set
    var error by mutableStateOf<SettingsFailure?>(null)
        private set

    suspend fun load() = perform {
        readValues()
    }

    suspend fun save(
        config: ConfigItem,
        value: String,
    ) = perform {
        withContext(Dispatchers.IO) { ConfigValueManager.putValue(config, value) }
        values[config.id] = value
    }

    suspend fun enableAll() = perform {
        val switches = configs.filter { it.ui.type == ConfigUiType.SWITCH }
        try {
            withContext(Dispatchers.IO) {
                switches.forEach { ConfigValueManager.putValue(it, it.ui.values.on) }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (writeError: Exception) {
            try {
                readValues()
            } catch (error: CancellationException) {
                throw error
            } catch (readError: Exception) {
                throw IllegalStateException(
                    "一键开启未全部完成，重新读取配置也失败，请重试。\n" +
                        "${writeError.message ?: writeError.javaClass.simpleName}\n" +
                        (readError.message ?: readError.javaClass.simpleName),
                    writeError,
                ).apply { addSuppressed(readError) }
            }
            throw IllegalStateException(
                "一键开启未全部完成，已重新读取实际配置。\n${writeError.message ?: writeError.javaClass.simpleName}",
                writeError,
            )
        }
        switches.forEach { values[it.id] = it.ui.values.on }
    }

    private suspend fun readValues() {

        loaded = false
        val snapshot = withContext(Dispatchers.IO) { configs.associate { it.id to ConfigValueManager.getValue(it) } }
        values.putAll(snapshot)
        loaded = true
    }

    fun clearError() { error = null }

    private suspend fun perform(block: suspend () -> Unit) {
        busy = true
        error = null
        try {
            block()
        } catch (error: CancellationException) {

            throw error
        } catch (error: Exception) {
            this.error = SettingsFailure(error.message ?: error.javaClass.simpleName)
        } finally {
            busy = false
        }
    }
}

internal val SettingsRow.stableKey: String
    get() = when (this) {
        is SettingsRow.Config -> "config:$groupIndex:$configIndex:${item.id}"
        is SettingsRow.Group -> "group:$index"
        is SettingsRow.Action -> "action:${action.name}"
    }

internal fun SettingsRow.isEnabled(
    busy: Boolean,
    valuesLoaded: Boolean,
): Boolean = when (this) {
    is SettingsRow.Config -> valuesLoaded && !busy
    is SettingsRow.Action -> when (action) {
        SettingsAction.ENABLE_ALL -> valuesLoaded && !busy
        SettingsAction.DELETE_CONFIG, SettingsAction.RESTART -> !busy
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
    val page: SettingsPage,
    val title: String,
    val groups: List<TestItem>,
    val rows: List<SettingsRow>,
    val values: Map<String, String?>,
    val busy: Boolean,
    val valuesLoaded: Boolean,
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
        ConfigUiType.SINGLE_CHOICE -> io.github.hdshare.wabtest.core.test.TestManager.getOptionAlias(item.ui.options, values[item.id]) ?: "None"
        ConfigUiType.INPUT -> values[item.id]
    }
    is SettingsRow.Action -> null
}
