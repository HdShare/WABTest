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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.hdshare.wabtest.BuildConfig
import io.github.hdshare.wabtest.R
import io.github.hdshare.wabtest.core.test.ConfigUiType
import io.github.wlui.components.about.WLAboutHeader
import io.github.wlui.components.about.WLAboutBackground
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
import io.github.wlui.components.topappbar.WLTopNavigationBar
import io.github.wlui.components.topappbar.WLTopBarAppearance
import io.github.wlui.components.topappbar.WLSearchTopBar
import io.github.wlui.components.topappbar.WLNavigationButton
import io.github.wlui.icon.WLIcons
import io.github.wlui.icon.basic.MoreCircle
import io.github.wlui.icon.basic.Refresh
import io.github.wlui.layout.WLScaffold
import io.github.wlui.layout.rememberWLScrollBehavior
import io.github.wlui.layout.wlVerticalOverscroll
import io.github.wlui.theme.WLTheme

@Composable
internal fun WLSettingsPage(
    ui: SettingsPageUiState,
    actions: SettingsPageActions,
    searchState: TextFieldState,
    listState: LazyListState,
    onBlurEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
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
        modifier = modifier.fillMaxSize().imePadding(),
        overlay = { WLToastHost(progressToast) },
        topBar = {
            if (ui.page.kind == SettingsPageKind.SEARCH) {
                WLSearchTopBar(state = searchState, onBack = actions.onBack)
            } else {
                WLTopNavigationBar(title = ui.title, onBack = actions.onBack, appearance = if (ui.page.kind == SettingsPageKind.ABOUT) WLTopBarAppearance.Transparent else WLTopBarAppearance.Default) {
                    if (ui.page.kind == SettingsPageKind.HOME) {
                        Box {
                            WLNavigationButton(
                                imageVector = WLIcons.Basic.MoreCircle,
                                contentDescription = "更多",
                                onClick = { menuExpanded = !menuExpanded },
                                enabled = !ui.busy,
                            )
                            WLMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                WLMenuItem(
                                    text = "重启宿主",
                                    imageVector = WLIcons.Basic.Refresh,
                                    enabled = !ui.busy,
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
            Column(Modifier.fillMaxSize().consumeWindowInsets(padding)) {
                if (ui.needsValues && !ui.valuesLoaded) {
                    Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        WLText(text = if (ui.busy) "正在加载配置…" else "配置加载失败")
                        WLButton(text = if (ui.busy) "加载中" else "重试", onClick = actions.onRetryLoad, modifier = Modifier.padding(top = 16.dp), loading = ui.busy)
                    }
                } else {
                    val scrollBehavior = rememberWLScrollBehavior()
                    if (ui.page.kind == SettingsPageKind.ABOUT) {
                        WLAboutLayout(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())) {
                            Column {
                                WLAboutHeader(
                                    name = "WABTest",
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
                                        WLAppRow(row, ui, actions)
                                        if (index != ui.rows.lastIndex) WLSettingsDivider()
                                    }
                                }
                            }
                        }
                    } else {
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
                            if (ui.page.kind in listOf(SettingsPageKind.HOME, SettingsPageKind.GROUP, SettingsPageKind.MANUAL)) {
                                item(key = "search-entry") {
                                    WLText(
                                        text = "搜索",
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                                            .background(WLTheme.colors.surface, RoundedCornerShape(16.dp))
                                            .clickable(indication = null, interactionSource = null, onClick = actions.onSearch).padding(16.dp),
                                        color = WLTheme.colors.hint,
                                    )
                                }
                            }
                            itemsIndexed(ui.rows, key = { _, row -> row.stableKey }, contentType = { _, row -> if ((row as? SettingsRow.Config)?.item?.ui?.type == ConfigUiType.SWITCH) "wl-switch" else "wl-entry" }) { index, row ->
                                WLSettingsItem(first = index == 0, last = index == ui.rows.lastIndex) {
                                    WLAppRow(row, ui, actions)
                                }
                            }
                            if (ui.page.kind == SettingsPageKind.HOME) {
                                item(key = "home-extra") {
                                    Spacer(Modifier.height(16.dp))
                                    WLAppActions(listOf(SettingsAction.DEBUG, SettingsAction.TROUBLESHOOTING), ui, actions)
                                    Spacer(Modifier.height(16.dp))
                                    WLSettingsCard {
                                        WLSwitchRow(
                                            title = "背景模糊",
                                            checked = WLTheme.blurEnabled,
                                            onCheckedChange = onBlurEnabledChange,
                                            description = "对比顶部与底部玻璃效果，仅本次设置生效",
                                        )
                                        WLSettingsDivider()
                                        WLAppRow(SettingsRow.Action(SettingsAction.ABOUT), ui, actions)
                                    }
                                }
                            }
                            if (ui.page.kind == SettingsPageKind.TROUBLESHOOTING) {
                                item(key = "delete-description") {
                                    WLText(text = "清除当前账号的实验配置文件，成功后重启微信", modifier = Modifier.padding(16.dp), color = WLTheme.colors.secondary, style = WLTheme.typography.caption)
                                }
                            }
                            if (ui.rows.isEmpty() && ui.page.kind in listOf(SettingsPageKind.SEARCH, SettingsPageKind.MANUAL)) {
                                item(key = "empty") {
                                    WLText(text = if (ui.page.kind == SettingsPageKind.SEARCH && searchState.text.isBlank()) "输入关键词搜索配置" else "暂无结果", modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp), color = WLTheme.colors.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WLAppRow(row: SettingsRow, ui: SettingsPageUiState, actions: SettingsPageActions) {
    val config = (row as? SettingsRow.Config)?.item
    val enabled = row.isEnabled(ui.busy, ui.valuesLoaded)
    if (config?.ui?.type == ConfigUiType.SWITCH) {
        WLSwitchRow(
            title = config.title,
            checked = ui.values[config.id] == config.ui.values.on,
            onCheckedChange = { actions.onValueChanged(config, if (it) config.ui.values.on else config.ui.values.off) },
            description = row.description(),
            enabled = enabled,
        )
    } else {
        WLSettingsRow(
            title = row.title(ui.groups),
            value = row.value(ui.groups, ui.values),
            description = row.description(),
            onClick = { actions.onRowClick(row) },
            enabled = enabled,
        )
    }
}

@Composable
private fun WLAppActions(entries: List<SettingsAction>, ui: SettingsPageUiState, actions: SettingsPageActions) {
    WLSettingsCard {
        entries.forEachIndexed { index, action ->
            WLAppRow(SettingsRow.Action(action), ui, actions)
            if (index != entries.lastIndex) WLSettingsDivider()
        }
    }
}
