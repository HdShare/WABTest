package io.github.hdshare.wabtest.ui.screen.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import io.github.hdshare.wabtest.BuildConfig
import io.github.hdshare.wabtest.core.test.ConfigItem
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.wlui.components.dialog.WLDialog
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
internal fun SettingsRoute(
    state: SettingsState,
    onDismiss: () -> Unit,
    onRestart: () -> Unit,
    onDeleteConfig: () -> Boolean,
    onOpenLink: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(state) { state.load() }

    fun runAction(action: suspend () -> Unit) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { action() }
    }

    WLTheme {
        SettingsContent(
            state = state,
            onValueChanged = { config, value -> runAction { state.save(config, value) } },
            onToggleBeta = { runAction { state.toggleBeta() } },
            onEnableAll = { runAction { state.enableAll() } },
            onDeleteConfig = { runAction { state.deleteConfig(onDeleteConfig, onRestart) } },
            onRestart = onRestart,
            onOpenLink = onOpenLink,
            onDismiss = onDismiss,
            onRetryLoad = { runAction { state.load() } },
        )
        state.error?.let { failure ->
            key(failure) {
                WLDialog(
                    title = failure.title,
                    message = failure.message,
                    onConfirm = state::clearError,
                    onDismissRequest = state::clearError,
                )
            }
        }
    }
}

@Composable
private fun SettingsContent(
    state: SettingsState,
    onValueChanged: (ConfigItem, String) -> Unit,
    onToggleBeta: () -> Unit,
    onEnableAll: () -> Unit,
    onDeleteConfig: () -> Unit,
    onRestart: () -> Unit,
    onOpenLink: (String) -> Unit,
    onDismiss: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = state.groups
    val betaCount = state.betaCount
    val showBeta = state.showBeta
    val busy = state.busy
    val valuesLoaded = state.loaded
    var backStack by remember { mutableStateOf(listOf(SettingsPage())) }
    val savedPages = rememberSaveableStateHolder()
    var selectedConfig by remember { mutableStateOf<ConfigItem?>(null) }
    var confirmEnableAll by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    var showProgress by remember(busy) { mutableStateOf(false) }
    LaunchedEffect(busy) {
        if (busy) {
            delay(200)
            showProgress = true
        }
    }

    val pageIndex = backStack.visiblePageIndex(state)
    val page = backStack[pageIndex]
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    fun clearInputFocus() {
        focus.clearFocus()
        keyboard?.hide()
    }

    fun navigate(next: SettingsPage) {
        clearInputFocus()
        backStack = backStack + next
    }

    fun popTo(index: Int) {
        clearInputFocus()
        for (removed in backStack.lastIndex downTo (index + 1)) {
            savedPages.removeState(removed)
        }
        backStack = backStack.take(index + 1)
    }

    if (pageIndex < backStack.lastIndex) {
        LaunchedEffect(backStack, pageIndex) { popTo(pageIndex) }
    }

    fun back() {
        if (pageIndex > 0) {
            popTo(pageIndex - 1)
        } else if (!state.writing) {
            clearInputFocus()
            onDismiss()
        }
    }

    BackHandler(onBack = ::back)

    fun action(action: SettingsAction) {
        when (action) {
            SettingsAction.MANUAL -> navigate(SettingsPage(SettingsPageKind.MANUAL))
            SettingsAction.DEBUG -> navigate(SettingsPage(SettingsPageKind.DEBUG))
            SettingsAction.TROUBLESHOOTING -> navigate(SettingsPage(SettingsPageKind.TROUBLESHOOTING))
            SettingsAction.ABOUT -> navigate(SettingsPage(SettingsPageKind.ABOUT))
            SettingsAction.ENABLE_ALL -> if (valuesLoaded) confirmEnableAll = true else onRetryLoad()
            SettingsAction.SHOW_BETA -> if (showBeta || valuesLoaded) onToggleBeta() else onRetryLoad()
            SettingsAction.DELETE_CONFIG -> if (!busy) confirmDelete = true
            SettingsAction.RESTART -> if (!state.writing) onRestart()
            SettingsAction.PROJECT, SettingsAction.TELEGRAM_CHANNEL, SettingsAction.TELEGRAM_GROUP ->
                action.url?.let(onOpenLink)
        }
    }

    savedPages.SaveableStateProvider(pageIndex) {
        val searchState = rememberTextFieldState()
        val listState = rememberLazyListState()
        val query = searchState.text.toString().trim()
        if (page.kind == SettingsPageKind.SEARCH) {
            LaunchedEffect(searchState, listState) {
                snapshotFlow { searchState.text.toString() }
                    .drop(1)
                    .collect { listState.scrollToItem(0) }
            }
        }
        val rows = remember(groups, betaCount, page, query, showBeta) {
            page.rows(groups, betaCount, query, showBeta)
        }
        val title = when (page.kind) {
            SettingsPageKind.HOME -> BuildConfig.APP_NAME
            SettingsPageKind.GROUP -> groups.getOrNull(page.groupIndex)?.group?.name.orEmpty()
            SettingsPageKind.MANUAL -> SettingsAction.MANUAL.title
            SettingsPageKind.DEBUG -> SettingsAction.DEBUG.title
            SettingsPageKind.TROUBLESHOOTING -> SettingsAction.TROUBLESHOOTING.title
            SettingsPageKind.ABOUT, SettingsPageKind.SEARCH -> ""
        }
        val ui = SettingsPageUiState(
            settings = state,
            page = page,
            title = title,
            rows = rows,
            showProgress = showProgress,
        )
        val actions = SettingsPageActions(
            onBack = ::back,
            onSearch = {
                navigate(
                    SettingsPage(
                        SettingsPageKind.SEARCH,
                        groupIndex = page.groupIndex,
                        manualOnly = page.kind == SettingsPageKind.MANUAL,
                        groupOnly = page.kind == SettingsPageKind.GROUP,
                    ),
                )
            },
            onRowClick = click@{ row ->
                if (!row.isEnabled(state)) return@click
                when (row) {
                    is SettingsRow.Group -> navigate(SettingsPage(SettingsPageKind.GROUP, groupIndex = row.index))
                    is SettingsRow.Config -> if (row.item.ui.type != ConfigUiType.SWITCH) {
                        clearInputFocus()
                        selectedConfig = row.item
                    }
                    is SettingsRow.Action -> action(row.action)
                }
            },
            onValueChanged = onValueChanged,
            onRestart = { action(SettingsAction.RESTART) },
            onRetryLoad = onRetryLoad,
        )
        SettingsPageView(
            ui = ui,
            actions = actions,
            searchState = searchState,
            listState = listState,
            modifier = modifier,
        )
    }

    val config = selectedConfig
    if (valuesLoaded && config != null) {
        SettingsConfigSheet(
            config = config,
            value = state.values[config.id],
            enabled = !busy,
            onSubmit = { value ->
                selectedConfig = null
                onValueChanged(config, value)
            },
            onDismiss = { selectedConfig = null },
        )
    }

    if (confirmEnableAll) {
        val skipped = state.unavailableSwitchCount
        WLDialog(
            title = SettingsAction.ENABLE_ALL.title,
            message = buildString {
                append(if (showBeta) "将开启测试和稳定分组中的开关配置" else "将开启稳定分组中的开关配置")
                if (skipped > 0) append("，跳过 $skipped 个读取失败的开关")
                append("，是否继续？")
            },
            confirmText = "开启",
            cancelText = "取消",
            confirmEnabled = valuesLoaded && !busy,
            onConfirm = {
                confirmEnableAll = false
                onEnableAll()
            },
            onDismissRequest = { confirmEnableAll = false },
        )
    }

    if (confirmDelete) {
        WLDialog(
            title = SettingsAction.DELETE_CONFIG.title,
            message = "将清除当前账号的实验配置文件，成功后重启微信。",
            confirmText = "删除",
            cancelText = "取消",
            confirmEnabled = !busy,
            onConfirm = {
                confirmDelete = false
                if (!busy) onDeleteConfig()
            },
            onDismissRequest = { confirmDelete = false },
        )
    }
}
