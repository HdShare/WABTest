package io.github.hdshare.wabtest.ui.screen.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.hdshare.wabtest.BuildConfig
import io.github.hdshare.wabtest.R
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.wlui.components.about.WLAboutBackground
import io.github.wlui.components.about.WLAboutHeader
import io.github.wlui.components.about.WLAboutLayout
import io.github.wlui.components.button.WLButton
import io.github.wlui.components.menu.WLMenu
import io.github.wlui.components.menu.WLMenuItem
import io.github.wlui.components.preference.WLSettingsCard
import io.github.wlui.components.preference.WLSettingsDivider
import io.github.wlui.components.preference.WLSettingsItem
import io.github.wlui.components.preference.WLSettingsRow
import io.github.wlui.components.preference.WLSwitchRow
import io.github.wlui.components.text.WLText
import io.github.wlui.components.toast.WLToastHost
import io.github.wlui.components.toast.WLToastLayout
import io.github.wlui.components.toast.WLToastType
import io.github.wlui.components.toast.rememberWLToastState
import io.github.wlui.components.topappbar.WLNavigationButton
import io.github.wlui.components.topappbar.WLSearchTopBar
import io.github.wlui.components.topappbar.WLTopBarAppearance
import io.github.wlui.components.topappbar.WLTopNavigationBar
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.MoreCircle
import io.github.wlui.icon.basic.Refresh
import io.github.wlui.layout.WLScaffold
import io.github.wlui.layout.rememberWLScrollBehavior
import io.github.wlui.layout.wlVerticalOverscroll
import io.github.wlui.theme.WLTheme

private val SectionedPageKinds = setOf(SettingsPageKind.HOME, SettingsPageKind.GROUP, SettingsPageKind.MANUAL)
private val EmptyHintPageKinds = setOf(SettingsPageKind.SEARCH, SettingsPageKind.MANUAL)

@Composable
internal fun SettingsPageView(
    ui: SettingsPageUiState,
    actions: SettingsPageActions,
    searchState: TextFieldState,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val state = ui.settings
    var menuExpanded by remember(ui.page) { mutableStateOf(false) }
    val progressToast = rememberWLToastState()
    LaunchedEffect(ui.showProgress) {
        if (ui.showProgress) {
            progressToast.show("正在处理…", WLToastType.Loading, WLToastLayout.Compact, durationMillis = null)
        } else {
            progressToast.dismiss()
        }
    }
    WLScaffold(
        modifier = modifier.fillMaxSize(),
        overlay = { WLToastHost(progressToast) },
        topBar = {
            if (ui.page.kind == SettingsPageKind.SEARCH) {
                WLSearchTopBar(
                    state = searchState,
                    onBack = actions.onBack,
                    placeholder = searchHint(ui),
                )
            } else {
                WLTopNavigationBar(
                    title = ui.title,
                    onBack = actions.onBack,
                    appearance = if (ui.page.kind == SettingsPageKind.ABOUT) {
                        WLTopBarAppearance.Transparent
                    } else {
                        WLTopBarAppearance.Default
                    },
                ) {
                    if (ui.page.kind == SettingsPageKind.HOME) {
                        Box {
                            WLNavigationButton(
                                imageVector = WLIcons.Basic.MoreCircle,
                                contentDescription = "更多",
                                onClick = { menuExpanded = !menuExpanded },
                            )
                            WLMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                WLMenuItem(
                                    text = SettingsAction.RESTART.title,
                                    imageVector = WLIcons.Basic.Refresh,
                                    enabled = !state.writing,
                                    onClick = {
                                        menuExpanded = false
                                        actions.onRestart()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            if (ui.page.kind == SettingsPageKind.ABOUT) WLAboutBackground()
            Column(Modifier.fillMaxSize().consumeWindowInsets(padding).imePadding()) {
                if (ui.needsValues && !state.loaded) {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        WLText(text = if (state.busy) "正在加载配置…" else "配置加载失败")
                        val loadError = state.loadError
                        if (!state.busy && loadError != null) {
                            WLText(
                                text = loadError,
                                modifier = Modifier.padding(start = 32.dp, top = 8.dp, end = 32.dp),
                                color = WLTheme.colors.secondary,
                            )
                        }
                        WLButton(
                            text = if (state.busy) "加载中" else "重试",
                            onClick = actions.onRetryLoad,
                            modifier = Modifier.padding(top = 16.dp),
                            loading = state.busy,
                        )
                    }
                } else if (ui.page.kind == SettingsPageKind.ABOUT) {
                    WLAboutLayout(
                        contentPadding = PaddingValues(
                            top = padding.calculateTopPadding(),
                            bottom = padding.calculateBottomPadding(),
                        ),
                    ) {
                        Column {
                            WLAboutHeader(
                                name = BuildConfig.APP_NAME,
                                version = "Version ${BuildConfig.VERSION_NAME}",
                                modifier = Modifier.padding(bottom = 50.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.icon_wabtest_about),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            WLSettingsCard {
                                ui.rows.forEachIndexed { index, row ->
                                    SettingsRowItem(row, state, actions)
                                    if (index != ui.rows.lastIndex) WLSettingsDivider()
                                }
                            }
                        }
                    }
                } else {
                    val scrollBehavior = rememberWLScrollBehavior()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().wlVerticalOverscroll(scrollBehavior),
                        overscrollEffect = null,
                        flingBehavior = scrollBehavior,
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = padding.calculateTopPadding() + 16.dp,
                            end = 16.dp,
                            bottom = padding.calculateBottomPadding() + 24.dp,
                        ),
                    ) {
                        if (ui.page.kind in SectionedPageKinds) {
                            item(key = "search-entry") {
                                WLText(
                                    text = searchHint(ui),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(WLTheme.colors.surface)
                                        .clickable(role = Role.Button, onClick = actions.onSearch)
                                        .padding(16.dp),
                                    color = WLTheme.colors.hint,
                                )
                            }
                        }
                        itemsIndexed(
                            ui.rows,
                            key = { _, row -> row.stableKey },
                            contentType = { _, row ->
                                val isSwitch = when (row) {
                                    is SettingsRow.Config -> row.item.ui.type == ConfigUiType.SWITCH
                                    is SettingsRow.Action -> row.action == SettingsAction.SHOW_BETA
                                    is SettingsRow.Group -> false
                                }
                                if (isSwitch) "wl-switch" else "wl-entry"
                            },
                        ) { index, row ->
                            val section = row.isBeta(state.betaCount)
                            val first = index == 0 || ui.rows[index - 1].isBeta(state.betaCount) != section
                            val last = index == ui.rows.lastIndex || ui.rows[index + 1].isBeta(state.betaCount) != section
                            if (first && index != 0) Spacer(Modifier.height(16.dp))
                            WLSettingsItem(first = first, last = last) {
                                SettingsRowItem(row, state, actions)
                            }
                        }
                        if (ui.page.kind == SettingsPageKind.HOME) {
                            item(key = "home-extra") {
                                Spacer(Modifier.height(16.dp))
                                SettingsActionCard(
                                    entries = listOf(SettingsAction.DEBUG, SettingsAction.TROUBLESHOOTING),
                                    state = state,
                                    actions = actions,
                                )
                                Spacer(Modifier.height(16.dp))
                                WLSettingsCard {
                                    SettingsRowItem(SettingsRow.Action(SettingsAction.ABOUT), state, actions)
                                }
                            }
                        }
                        if (ui.rows.isEmpty() && ui.page.kind in EmptyHintPageKinds) {
                            item(key = "empty") {
                                val emptyQuery = ui.page.kind == SettingsPageKind.SEARCH && searchState.text.isBlank()
                                WLText(
                                    text = if (emptyQuery) "输入关键词搜索配置" else "暂无结果",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                                    color = WLTheme.colors.secondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    row: SettingsRow,
    state: SettingsState,
    actions: SettingsPageActions,
) {
    val config = (row as? SettingsRow.Config)?.item
    val enabled = row.isEnabled(state)
    if (config != null && config.id !in state.values) {
        WLSettingsRow(
            title = config.name,
            description = listOfNotNull(row.path, "读取失败，点击重试").joinToString(" · "),
            onClick = actions.onRetryLoad,
            enabled = enabled,
        )
    } else if (row is SettingsRow.Action && row.action == SettingsAction.SHOW_BETA) {
        WLSwitchRow(
            title = row.action.title,
            checked = state.showBeta,
            onCheckedChange = { actions.onRowClick(row) },
            description = row.statusHint(state) ?: "开启后，一键开启、手动配置和搜索也包含测试项。仅本次设置窗口有效",
            enabled = enabled,
        )
    } else if (config?.ui?.type == ConfigUiType.SWITCH) {
        WLSwitchRow(
            title = config.name,
            checked = state.values[config.id] == config.ui.values.on,
            onCheckedChange = { checked ->
                val value = if (checked) config.ui.values.on else config.ui.values.off
                actions.onValueChanged(config, value)
            },
            description = row.description(),
            enabled = enabled,
        )
    } else {
        WLSettingsRow(
            title = row.title(state.groups),
            value = row.value(state.groups, state.values),
            description = row.description() ?: row.statusHint(state),
            onClick = { actions.onRowClick(row) },
            enabled = enabled,
        )
    }
}

@Composable
private fun SettingsActionCard(
    entries: List<SettingsAction>,
    state: SettingsState,
    actions: SettingsPageActions,
) {
    WLSettingsCard {
        entries.forEachIndexed { index, action ->
            SettingsRowItem(SettingsRow.Action(action), state, actions)
            if (index != entries.lastIndex) WLSettingsDivider()
        }
    }
}

private fun searchHint(ui: SettingsPageUiState): String {
    if (!ui.page.isGroupScoped) return "搜索"
    val group = ui.settings.groups.getOrNull(ui.page.groupIndex) ?: return "搜索"
    return "在「${group.group.name}」中搜索"
}

private fun SettingsRow.statusHint(state: SettingsState): String? {
    if (this !is SettingsRow.Action || state.loaded) return null
    if (action != SettingsAction.ENABLE_ALL && action != SettingsAction.SHOW_BETA) return null
    return if (state.busy) "正在加载配置…" else "配置加载失败，点击重试"
}
