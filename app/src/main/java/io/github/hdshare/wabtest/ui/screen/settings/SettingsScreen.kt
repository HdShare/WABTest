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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import io.github.hdshare.wabtest.BuildConfig
import io.github.hdshare.wabtest.core.test.ConfigItem
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.hdshare.wabtest.core.test.TestItem
import io.github.hdshare.wabtest.util.JsonUtil
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
internal fun SettingsRoute(
    groups: List<TestItem>,
    onDismiss: () -> Unit,
    onRestart: () -> Unit,
    onDeleteConfig: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    val state = remember(groups) { SettingsState(groups) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(state) { state.load() }
    fun retryLoad() {
        if (!state.busy) scope.launch(start = CoroutineStart.UNDISPATCHED) { state.load() }
    }
    SettingsContent(
        groups = groups,
        values = state.values,
        onValueChanged = { config, value ->
            if (state.loaded && !state.busy) {
                scope.launch(start = CoroutineStart.UNDISPATCHED) { state.save(config, value) }
            }
        },
        onEnableAll = {
            if (state.loaded && !state.busy) {
                scope.launch(start = CoroutineStart.UNDISPATCHED) { state.enableAll() }
            }
        },
        onDeleteConfig = onDeleteConfig,
        onRestart = onRestart,
        onOpenLink = onOpenLink,
        onDismiss = onDismiss,
        busy = state.busy,
        valuesLoaded = state.loaded,
        onRetryLoad = ::retryLoad,
    )
    val failure = state.error
    SettingsFeedbackDialog(
        visible = failure != null,
        sessionKey = failure,
        title = if (!state.loaded) "配置加载失败" else "发生异常",
        message = failure?.message.orEmpty(),
        confirmText = if (!state.loaded) "重试" else "确定",
        cancelText = if (!state.loaded) "取消" else null,
        onConfirm = {
            state.clearError()
            if (!state.loaded) retryLoad()
        },
        onDismiss = state::clearError,
    )
}

private val BackStackSaver = Saver<List<SettingsPage>, String>(
    save = { JsonUtil.toJson(it) },
    restore = { JsonUtil.fromJson<List<SettingsPage>>(it) },
)

@Composable
internal fun SettingsContent(
    groups: List<TestItem>,
    values: Map<String, String?>,
    onValueChanged: (ConfigItem, String) -> Unit,
    onEnableAll: () -> Unit,
    onDeleteConfig: () -> Unit,
    onRestart: () -> Unit,
    onOpenLink: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
    valuesLoaded: Boolean = true,
    onRetryLoad: () -> Unit = {},
) {
    var backStack by rememberSaveable(stateSaver = BackStackSaver) { mutableStateOf(listOf(SettingsPage())) }
    val savedPages = rememberSaveableStateHolder()
    var choiceId by rememberSaveable { mutableStateOf<String?>(null) }
    var editorId by rememberSaveable { mutableStateOf<String?>(null) }
    var choiceVisible by rememberSaveable { mutableStateOf(false) }
    var confirmEnableAll by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    var wlBlurEnabled by rememberSaveable { mutableStateOf(true) }
    var showProgress by remember(busy) { mutableStateOf(false) }
    LaunchedEffect(busy) {
        if (busy) {
            delay(200)
            showProgress = true
        }
    }
    val page = backStack.last()
    val configs = remember(groups) { groups.flatMap { it.configs } }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    fun navigate(next: SettingsPage) {
        focus.clearFocus()
        keyboard?.hide()
        backStack = backStack + next
    }
    fun back() {
        focus.clearFocus()
        keyboard?.hide()
        if (backStack.size > 1) {
            savedPages.removeState(backStack.lastIndex)
            backStack = backStack.dropLast(1)
        } else {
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
            SettingsAction.ENABLE_ALL -> if (valuesLoaded && !busy) confirmEnableAll = true
            SettingsAction.DELETE_CONFIG -> if (!busy) confirmDelete = true
            SettingsAction.RESTART -> if (!busy) onRestart()
            SettingsAction.PROJECT -> onOpenLink("https://github.com/HdShare/WABTest")
            SettingsAction.TELEGRAM_CHANNEL -> onOpenLink("https://t.me/Hd_WAuxiliary_CI")
            SettingsAction.TELEGRAM_GROUP -> onOpenLink("https://t.me/Hd_WAuxiliary")
        }
    }

    savedPages.SaveableStateProvider(backStack.lastIndex) {
        val searchState = rememberTextFieldState()
        val listState = rememberLazyListState()
        val query = searchState.text.toString().trim()
        if (page.kind == SettingsPageKind.SEARCH) {
            LaunchedEffect(searchState, listState) {
                snapshotFlow { searchState.text.toString() }.drop(1).collect { listState.scrollToItem(0) }
            }
        }
        val rows = remember(groups, page, query) { page.rows(groups, query) }
        val title = when (page.kind) {
            SettingsPageKind.HOME -> BuildConfig.APP_NAME
            SettingsPageKind.GROUP -> groups.getOrNull(page.groupIndex)?.group.orEmpty()
            SettingsPageKind.MANUAL -> "手动配置"
            SettingsPageKind.DEBUG -> "调试功能"
            SettingsPageKind.TROUBLESHOOTING -> "故障排查"
            SettingsPageKind.ABOUT, SettingsPageKind.SEARCH -> ""
        }
        val ui = SettingsPageUiState(page, title, groups, rows, values, busy, valuesLoaded, showProgress)
        val actions = SettingsPageActions(
            onBack = ::back,
            onSearch = { navigate(SettingsPage(
                SettingsPageKind.SEARCH,
                manualOnly = page.kind == SettingsPageKind.MANUAL,
            )) },
            onRowClick = { row ->
                if (row.isEnabled(busy, valuesLoaded)) when (row) {
                    is SettingsRow.Group -> navigate(SettingsPage(
                        SettingsPageKind.GROUP,
                        groupIndex = row.index,
                    ))
                    is SettingsRow.Config -> when (row.item.ui.type) {
                        ConfigUiType.SINGLE_CHOICE -> {
                            choiceId = row.item.id
                            choiceVisible = true
                        }
                        ConfigUiType.INPUT -> {
                            focus.clearFocus()
                            keyboard?.hide()
                            editorId = row.item.id
                        }
                        ConfigUiType.SWITCH -> Unit
                    }
                    is SettingsRow.Action -> action(row.action)
                }
            },
            onValueChanged = onValueChanged,
            onRestart = { action(SettingsAction.RESTART) },
            onRetryLoad = onRetryLoad,
        )
        WLTheme(blurEnabled = wlBlurEnabled) {
            WLSettingsPage(
                ui = ui,
                actions = actions,
                onBlurEnabledChange = { wlBlurEnabled = it },
                searchState = searchState,
                listState = listState,
                modifier = modifier,
            )
        }
    }
    val editor = editorId?.let { id -> configs.firstOrNull { it.id == id } }
    if (valuesLoaded && editor != null) key(editor.id) {
        WLSettingsInputSheet(
            title = editor.title.ifBlank { editor.key },
            initialValue = values[editor.id].orEmpty(),
            enabled = !busy,
            onSubmit = { value ->
                editorId = null
                if (!busy && values[editor.id] != value) onValueChanged(editor, value)
            },
            onDismissRequest = { editorId = null },
        )
    }
    val choice = choiceId?.let { id -> configs.firstOrNull { it.id == id } }
    val options = remember(choiceId, choice) { choice?.ui?.options?.map { it.copy() }.orEmpty() }
    SettingsSelectionSheet(
        visible = choiceVisible && valuesLoaded && choice != null,
        title = choice?.title?.ifBlank { "选择" } ?: "选择",
        options = options.map { it.alias },
        selectedIndex = options.indexOfFirst { it.value == choice?.let { values[it.id] } }.takeIf { it >= 0 },
        enabled = !busy,
        onSelected = { index ->
            choiceVisible = false
            val option = options.getOrNull(index)
            if (!busy && choice != null && option != null && values[choice.id] != option.value) {
                onValueChanged(choice, option.value)
            }
        },
        onDismiss = { choiceVisible = false },
    )
    SettingsFeedbackDialog(
        visible = confirmEnableAll,
        title = "一键开启",
        message = "将开启所有分组中的开关配置，是否继续？",
        confirmText = "开启",
        cancelText = "取消",
        confirmEnabled = valuesLoaded && !busy,
        onConfirm = {
            confirmEnableAll = false
            if (valuesLoaded && !busy) onEnableAll()
        },
        onDismiss = { confirmEnableAll = false },
    )
    SettingsFeedbackDialog(
        visible = confirmDelete,
        title = "删除配置",
        message = "将清除当前账号的实验配置文件，成功后重启微信。",
        confirmText = "删除",
        cancelText = "取消",
        confirmEnabled = !busy,
        onConfirm = {
            confirmDelete = false
            if (!busy) onDeleteConfig()
        },
        onDismiss = { confirmDelete = false },
    )
}
