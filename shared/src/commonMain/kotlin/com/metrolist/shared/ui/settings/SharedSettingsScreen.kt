/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import com.metrolist.shared.settings.ThemePreset
import com.metrolist.shared.ui.theme.SnowOverlay
import com.metrolist.shared.ui.theme.WinterBackgroundBrush
import com.metrolist.shared.generated.resources.snow_overlay_clean
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import com.metrolist.shared.ui.glass.iosStyle
import com.metrolist.shared.ui.theme.MetrolistTypography
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import org.jetbrains.compose.resources.painterResource
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.sakura_branch_tl
import com.metrolist.shared.ui.theme.SakuraPetalsOverlay
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.SakuraBackgroundBrush
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.playlistimport.PlaylistImportProgressIndicator
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.CollapsingTopAppBar
import com.metrolist.shared.ui.components.ExpressiveSwitch
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.components.SwipeBackLayout
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.singleLineMarquee
import com.metrolist.shared.ui.equalizer.MetroEqScreen
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.trackPressPosition
import com.metrolist.shared.ui.navigation.AdaptivePanes
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.PredictiveNavigationContent
import com.metrolist.shared.ui.navigation.rememberHingeSplitState
import com.metrolist.shared.ui.navigation.rememberNavigationMotion
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.desktopArrowScroll
import com.metrolist.shared.ui.utils.segmentedGroupShape
import com.metrolist.shared.utils.isPullToRefreshSupported
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SharedSettingsScreen(
    host: SharedSettingsHost,
    modifier: Modifier = Modifier,
) {
    val settingsHost =
        host.copy(
            availablePages = host.availablePages + SettingsPageId.EQUALIZER,
            pageContent = { page, onBack, onNavigate ->
                if (page == SettingsPageId.EQUALIZER) {
                    MetroEqScreen(
                        rememberProfilePicker = host.rememberMetroEqProfilePicker,
                        isAudioProcessingAvailable = host.isAudioProcessingAvailable,
                    )
                } else if (page == SettingsPageId.LYRICS_AI_SETUP) {
                    AiTranslationSetup(host.hostChoices[SettingsHostChoice.LYRICS_TARGET_LANGUAGE].orEmpty(), onBack)
                } else {
                    host.pageContent(page, onBack, onNavigate)
                }
            },
        )
    AdaptiveSettingsTheme {
        SharedSettingsRegistryScreen(settingsHost, modifier) { settingsRevision ->
            rememberMetrolistSettingsRegistry(settingsHost, settingsRevision)
        }
    }
}

/**
 * Settings keep the active app color scheme (Dark, Pure Black, Light, Sakura, Snow) and only swap
 * in the grouped-inset typography and row styling.
 */
@Composable
fun AdaptiveSettingsTheme(content: @Composable () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    // iosStyle keeps a non-default family so nothing above can swap the settings font out.
    val typography = MetrolistTypography().iosStyle()
    CompositionLocalProvider(LocalIosSettingsStyle provides true) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = MaterialTheme.shapes,
            content = content,
        )
    }
}

@Composable
private fun settingsPageColor(): Color =
    if (Settings.shared.themePreset != ThemePreset.NONE) Color.Transparent else MaterialTheme.colorScheme.surface

@Composable
private fun Modifier.settingsPageBackground(): Modifier =
    if (Settings.shared.sakuraThemeEnabled) {
        val branch = painterResource(Res.drawable.sakura_branch_tl)
        background(SakuraBackgroundBrush).drawBehind {
            // Top-left only, behind the cards.
            val width = minOf(size.width * 0.8f, 360.dp.toPx())
            val ratio = branch.intrinsicSize.height / branch.intrinsicSize.width
            with(branch) { draw(Size(width, width * ratio), alpha = 0.35f) }
        }
    } else if (Settings.shared.isSnowTheme) {
        val crystalsImage = painterResource(Res.drawable.snow_overlay_clean)
        background(WinterBackgroundBrush).drawBehind {
            val source = crystalsImage.intrinsicSize
            val scale = maxOf(size.width / source.width, size.height / source.height)
            val scaled = Size(source.width * scale, source.height * scale)
            clipRect {
                translate(left = (size.width - scaled.width) / 2f) {
                    with(crystalsImage) { draw(scaled, alpha = 0.14f) }
                }
            }
        }
    } else {
        background(MaterialTheme.colorScheme.surface)
    }

private fun SettingsGroupRegistration.isCollapsible(): Boolean = id.contains("advanced", ignoreCase = true) && title.isNotBlank()

private fun SharedSettingsHost.pageRefresh(pageId: SettingsPageId): (() -> Unit)? =
    if (pageId in refreshablePages) ({ onPageRefresh(pageId) }) else null

val LocalSettingsPageBottomPadding = compositionLocalOf { 0.dp }

val LocalSettingsPageHasTopBar = compositionLocalOf { false }

/** Set by the app while an update is waiting, so the Updates row can show an unread dot. */
val LocalSettingsUpdatePending = compositionLocalOf { false }

@Composable
private fun showsUpdateDot(pageId: SettingsPageId): Boolean = LocalSettingsUpdatePending.current && pageId.name.startsWith("UPDATE")

@Composable
private fun UpdateDot() {
    Box(Modifier.size(8.dp).background(Color(0xFFFF3B30), CircleShape))
}

@Composable
fun rememberSettingsPageScrollBehavior(compactTopBar: Boolean = false): TopAppBarScrollBehavior? =
    if (LocalSettingsPageHasTopBar.current || compactTopBar) {
        null
    } else {
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    }

@Composable
internal fun SharedSettingsRegistryScreen(
    host: SharedSettingsHost,
    modifier: Modifier = Modifier,
    registryFactory: @Composable (Int) -> SettingsUiRegistry,
) {
    var settingsRevision by remember { mutableIntStateOf(0) }
    var pageStack by rememberSaveable {
        mutableStateOf(host.initialPage?.let { listOf(it.name) }.orEmpty())
    }
    var highlightedItemId by rememberSaveable { mutableStateOf<String?>(null) }
    val registry = registryFactory(settingsRevision)
    LaunchedEffect(host.initialPage, registry) {
        val initialPage = host.initialPage
        if (initialPage != null && pageStack == listOf(initialPage.name)) {
            pageStack = registry.settingsPageStack(initialPage)
        }
    }
    val selectedPageName = pageStack.lastOrNull()
    val selectedPageId = selectedPageName?.let { runCatching { SettingsPageId.valueOf(it) }.getOrNull() }
    SideEffect { host.onPageChanged(selectedPageId) }
    val navigationMotion = rememberNavigationMotion()
    val compactStateHolder = rememberSaveableStateHolder()
    val homeListState = rememberLazyListState()
    val pageListStates = registry.pages.associate { page -> key(page.id) { page.id to rememberLazyListState() } }

    fun openPage(
        pageId: SettingsPageId,
        parentPageId: SettingsPageId? = null,
        highlightedId: String? = null,
    ) {
        if (registry[pageId] == null) return
        val nextStack = registry.settingsPageStackOnNavigate(pageStack, pageId, parentPageId, host.externalPages)
        if (nextStack == null) {
            host.onOpenPage(pageId)
        } else {
            highlightedItemId = highlightedId
            pageStack = nextStack
        }
    }

    fun closePage() {
        highlightedItemId = null
        pageStack = pageStack.dropLast(1)
    }

    var containerWidth by remember { mutableIntStateOf(0) }
    val hingeSplit = rememberHingeSplitState()
    val expanded =
        !host.singlePane &&
            (
                with(LocalDensity.current) { containerWidth.toDp() }.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED ||
                    hingeSplit.splitsPanes
            )
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .onSizeChanged { containerWidth = it.width }
                .then(hingeSplit.modifier),
    ) {
        val previousPageId = pageStack.dropLast(1).lastOrNull()?.let { runCatching { SettingsPageId.valueOf(it) }.getOrNull() }
        if (expanded) {
            val detailPageId = selectedPageId ?: registry.pages.firstOrNull { !it.custom }?.id
            AdaptivePanes(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .settingsPageBackground()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                spacing = 0.dp,
                firstPane = {
                    SettingsNavigationPane(
                        registry = registry,
                        selectedPageId = registry.pages.firstOrNull { it.id.name == pageStack.firstOrNull() }?.id ?: detailPageId,
                        bottomContentPadding = host.bottomContentPadding,
                        onPageSelected = { openPage(it) },
                        onSearchResultSelected = { pageId, itemId ->
                            openPage(pageId, highlightedId = itemId)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                secondPane = {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(end = 12.dp, bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(80.dp).padding(start = 32.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (canNavigateBackFromSettings(pageStack, expanded = true)) {
                                IconButton(onClick = ::closePage, shapes = IconButtonDefaults.shapes()) {
                                    Icon(settingsBackIcon(), stringResource(Res.string.back))
                                }
                            }
                            AnimatedContent(
                                targetState = detailPageId,
                                transitionSpec = { navigationMotion.transition() },
                                contentAlignment = Alignment.CenterStart,
                                label = "desktopSettingsTitle",
                                modifier = Modifier.weight(1f),
                            ) { pageId ->
                                Text(
                                    text = pageId?.let(registry::get)?.title.orEmpty(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    maxLines = 1,
                                    modifier = Modifier.singleLineMarquee(),
                                )
                            }
                            if (host.platform == SettingsPlatform.DESKTOP) {
                                PlaylistImportProgressIndicator()
                            }
                            IconButton(onClick = host.onClose, shapes = IconButtonDefaults.shapes()) {
                                Icon(MetrolistIcons.Default.Close, stringResource(Res.string.close))
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            PredictiveNavigationContent(
                                targetState = detailPageId,
                                previousState = previousPageId ?: registry.pages.firstOrNull { !it.custom }?.id,
                                backEnabled = canNavigateBackFromSettings(pageStack, expanded = true),
                                onBack = ::closePage,
                                modifier = Modifier.fillMaxSize(),
                            ) { pageId ->
                                Box(Modifier.fillMaxSize()) {
                                    pageId?.let(registry::get)?.let { page ->
                                        SettingsDetailPane(
                                            page = page,
                                            listState = pageListStates.getValue(page.id),
                                            host = host,
                                            onBack = ::closePage,
                                            highlightedItemId = highlightedItemId,
                                            onNavigate = { openPage(it, parentPageId = page.id) },
                                            onSettingValueChanged = { settingsRevision++ },
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
            )
        } else {
            val compactContent: @Composable (SettingsPageId?, String?) -> Unit = { pageId, itemId ->
                if (pageId == null) {
                    CompactSettingsHome(
                        registry = registry,
                        listState = homeListState,
                        host = host,
                        onPageSelected = { openPage(it) },
                        onSearchResultSelected = { resultPageId, resultItemId ->
                            openPage(resultPageId, highlightedId = resultItemId)
                        },
                    )
                } else {
                    registry[pageId]?.let { page ->
                        CompactSettingsDetail(
                            page = page,
                            listState = pageListStates.getValue(page.id),
                            bottomContentPadding = host.bottomContentPadding,
                            pageContent = host.pageContent,
                            lyricsPreview = host.lyricsPreview,
                            highlightedItemId = itemId,
                            onBack = ::closePage,
                            onNavigate = { openPage(it, parentPageId = page.id) },
                            onSettingValueChanged = { settingsRevision++ },
                            onRefresh = host.pageRefresh(page.id),
                            platform = host.platform,
                        )
                    }
                }
            }
            val previousContent: @Composable () -> Unit = {
                compactContent(previousPageId, null)
            }
            PredictiveNavigationContent(
                targetState = selectedPageId,
                previousState = previousPageId,
                backEnabled = canNavigateBackFromSettings(pageStack, expanded = false),
                onBack = ::closePage,
                modifier = Modifier.fillMaxSize(),
            ) { pageId ->
                compactStateHolder.SaveableStateProvider(pageId?.name ?: "settingsRoot") {
                    if (pageId == null) {
                        compactContent(null, highlightedItemId)
                    } else {
                        SwipeBackLayout(
                            enabled = host.platform == SettingsPlatform.IOS,
                            onBack = ::closePage,
                            previousContent = previousContent,
                        ) {
                            compactContent(pageId, highlightedItemId)
                        }
                    }
                }
            }
        }

        if (Settings.shared.sakuraThemeEnabled && Settings.shared.sakuraPetalsEnabled) {
            // The shared module has no player state here, so Settings petals always drift.
            SakuraPetalsOverlay(isPlaying = true, modifier = Modifier.matchParentSize())
        }
        // Checks its own preset and toggle.
        SnowOverlay(isPlaying = true, modifier = Modifier.matchParentSize())
    }
}

@Composable
private fun CompactSettingsHome(
    registry: SettingsUiRegistry,
    listState: LazyListState,
    host: SharedSettingsHost,
    onPageSelected: (SettingsPageId) -> Unit,
    onSearchResultSelected: (SettingsPageId, String?) -> Unit,
) {
    val isTv = LocalIsTv.current
    val contentFocusRequester = remember { FocusRequester() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.settingsPageBackground().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = settingsPageColor(),
        topBar = {
            CollapsingTopAppBar(
                title = host.title ?: stringResource(Res.string.settings).takeUnless { host.platform == SettingsPlatform.DESKTOP },
                navigationIcon = {
                    if (host.platform != SettingsPlatform.DESKTOP) {
                        IconButton(
                            onClick = host.onClose,
                            modifier =
                                Modifier.focusProperties {
                                    if (isTv) down = contentFocusRequester
                                },
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(settingsBackIcon(), stringResource(Res.string.back))
                        }
                    }
                },
                actions = {
                    if (host.platform == SettingsPlatform.DESKTOP) {
                        PlaylistImportProgressIndicator()
                        IconButton(onClick = host.onClose, shapes = IconButtonDefaults.shapes()) {
                            Icon(MetrolistIcons.Default.Close, stringResource(Res.string.close))
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = settingsPageColor(),
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Box(if (isTv) Modifier.focusRequester(contentFocusRequester).focusGroup() else Modifier) {
            SettingsHomeList(
                registry = registry,
                listState = listState,
                customPageIcons = host.customPageIcons,
                onPageSelected = onPageSelected,
                onSearchResultSelected = onSearchResultSelected,
                contentPadding =
                    PaddingValues(
                        top = padding.calculateTopPadding() + 12.dp,
                        bottom = 32.dp + host.bottomContentPadding,
                    ),
            )
        }
    }
}

@Composable
internal fun SettingsPageScreen(
    page: SettingsPageRegistration,
    onNavigateBack: () -> Unit,
    bottomContentPadding: Dp = 0.dp,
) {
    AdaptiveSettingsTheme {
        CompactSettingsDetail(
            page = page,
            listState = rememberLazyListState(),
            bottomContentPadding = bottomContentPadding,
            pageContent = { _, _, _ -> },
            highlightedItemId = null,
            onBack = onNavigateBack,
            onNavigate = {},
            onSettingValueChanged = {},
        )
    }
}

@Composable
private fun CompactSettingsDetail(
    page: SettingsPageRegistration,
    listState: LazyListState,
    bottomContentPadding: Dp,
    pageContent: @Composable (SettingsPageId, () -> Unit, (SettingsPageId) -> Unit) -> Unit,
    lyricsPreview: @Composable (Modifier) -> Unit = { LyricsSettingsPreview(it) },
    highlightedItemId: String?,
    onBack: () -> Unit,
    onNavigate: (SettingsPageId) -> Unit,
    onSettingValueChanged: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    platform: SettingsPlatform? = null,
) {
    val isTv = LocalIsTv.current
    val contentFocusRequester = remember { FocusRequester() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.settingsPageBackground().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = settingsPageColor(),
        topBar = {
            CollapsingTopAppBar(
                title = page.title,
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier =
                            Modifier.focusProperties {
                                if (isTv) down = contentFocusRequester
                            },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(settingsBackIcon(), stringResource(Res.string.back))
                    }
                },
                actions = {
                    if (platform == SettingsPlatform.DESKTOP) {
                        PlaylistImportProgressIndicator()
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = settingsPageColor(),
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Box(if (isTv) Modifier.focusRequester(contentFocusRequester).focusGroup() else Modifier) {
            if (page.custom) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(top = padding.calculateTopPadding()),
                ) {
                    CompositionLocalProvider(
                        LocalSettingsPageBottomPadding provides bottomContentPadding,
                        LocalSettingsPageHasTopBar provides true,
                    ) {
                        pageContent(page.id, onBack, onNavigate)
                    }
                }
            } else {
                SettingsPageList(
                    page = page,
                    listState = listState,
                    lyricsPreview = lyricsPreview,
                    highlightedItemId = highlightedItemId,
                    onNavigate = onNavigate,
                    onSettingValueChanged = onSettingValueChanged,
                    contentPadding =
                        PaddingValues(
                            top = padding.calculateTopPadding() + 12.dp,
                            bottom = 32.dp + bottomContentPadding,
                        ),
                    onRefresh = onRefresh,
                )
            }
        }
    }
}

@Composable
private fun SettingsNavigationPane(
    registry: SettingsUiRegistry,
    selectedPageId: SettingsPageId?,
    bottomContentPadding: Dp,
    onPageSelected: (SettingsPageId) -> Unit,
    onSearchResultSelected: (SettingsPageId, String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        var query by rememberSaveable { mutableStateOf("") }
        SettingsSearchField(query = query, onQueryChange = { query = it })
        Spacer(Modifier.height(16.dp))
        if (query.isBlank()) {
            val navigationListState = rememberLazyListState()
            DragScrollableColumn(
                state = navigationListState,
                modifier = Modifier.fillMaxSize().desktopArrowScroll(navigationListState),
                contentPadding = PaddingValues(bottom = bottomContentPadding),
            ) {
                registry.rootGroups.filter { it.pages.isNotEmpty() }.forEach { group ->
                    item(group.title) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
                        )
                    }
                    items(group.pages.size, key = { group.pages[it].name }) { index ->
                        val pageId = group.pages[index]
                        registry[pageId]?.let { page ->
                            NavigationPaneItem(
                                page = page,
                                selected = pageId == selectedPageId,
                                first = index == 0,
                                last = index == group.pages.lastIndex,
                                onClick = { onPageSelected(pageId) },
                            )
                        }
                    }
                }
            }
        } else {
            SettingsSearchResults(
                registry = registry,
                query = query,
                onResultSelected = onSearchResultSelected,
                compact = true,
                contentPadding = PaddingValues(bottom = bottomContentPadding),
            )
        }
    }
}

@Composable
private fun SettingsHomeList(
    registry: SettingsUiRegistry,
    listState: LazyListState,
    customPageIcons: Map<SettingsPageId, @Composable (Color) -> Unit>,
    onPageSelected: (SettingsPageId) -> Unit,
    onSearchResultSelected: (SettingsPageId, String?) -> Unit,
    contentPadding: PaddingValues,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val searchResults = rememberSettingsSearchResults(registry, query)
    DragScrollableColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().desktopArrowScroll(listState),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(if (query.isBlank()) 24.dp else 0.dp),
    ) {
        item("search") {
            SettingsSearchField(
                query = query,
                onQueryChange = { query = it },
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = if (query.isBlank()) 0.dp else 12.dp),
            )
        }
        if (query.isBlank()) {
            registry.rootGroups.filter { it.pages.isNotEmpty() }.forEach { group ->
                item(group.title) {
                    SettingsRootGroup(group, registry, customPageIcons, onPageSelected)
                }
            }
        } else if (searchResults.isNotEmpty()) {
            items(searchResults.size, key = { "${searchResults[it].page.id}:${searchResults[it].item?.id}" }) { index ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    SearchResultRow(searchResults[index], query, index == 0, index == searchResults.lastIndex, onSearchResultSelected)
                }
            }
        } else {
            item("results") {
                SettingsSearchResults(
                    registry = registry,
                    query = query,
                    onResultSelected = onSearchResultSelected,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsDetailPane(
    page: SettingsPageRegistration,
    listState: LazyListState,
    host: SharedSettingsHost,
    onBack: () -> Unit,
    highlightedItemId: String?,
    onNavigate: (SettingsPageId) -> Unit,
    onSettingValueChanged: () -> Unit,
) {
    if (page.custom) {
        Box(Modifier.fillMaxSize()) {
            CompositionLocalProvider(
                LocalSettingsPageBottomPadding provides host.bottomContentPadding,
                LocalSettingsPageHasTopBar provides true,
            ) {
                host.pageContent(page.id, onBack, onNavigate)
            }
        }
    } else {
        SettingsPageList(
            page = page,
            listState = listState,
            lyricsPreview = host.lyricsPreview,
            highlightedItemId = highlightedItemId,
            onNavigate = onNavigate,
            onSettingValueChanged = onSettingValueChanged,
            contentPadding = PaddingValues(top = 28.dp, bottom = 32.dp + host.bottomContentPadding),
            onRefresh = host.pageRefresh(page.id),
        )
    }
}

@Composable
private fun SettingsPageList(
    page: SettingsPageRegistration,
    lyricsPreview: @Composable (Modifier) -> Unit,
    listState: LazyListState,
    highlightedItemId: String?,
    onNavigate: (SettingsPageId) -> Unit,
    onSettingValueChanged: () -> Unit,
    contentPadding: PaddingValues,
    onRefresh: (() -> Unit)? = null,
) {
    var dialogItem by remember { mutableStateOf<SettingsItemRegistration?>(null) }
    val groups = page.groups.filter { it.items.isNotEmpty() }
    val mainSwitch =
        groups
            .firstOrNull()
            ?.items
            ?.singleOrNull()
            ?.takeIf { it.control == SettingsControl.MAIN_SWITCH }
    val highlightedGroupIndex =
        groups.indexOfFirst { group -> group.items.any { it.id == highlightedItemId } }.let { index ->
            when {
                index < 0 -> {
                    -1
                }

                mainSwitch?.checked == false -> {
                    0
                }

                else -> {
                    groups.take(index).sumOf { it.items.size + 1 } + 1 +
                        groups[index].items.indexOfFirst { it.id == highlightedItemId } +
                        if (mainSwitch != null && index > 0) 1 else 0
                }
            }
        }
    // Advanced groups start closed; one holding a highlighted search result starts open.
    var expandedGroupIds by rememberSaveable(page.id.name, highlightedItemId) {
        mutableStateOf(
            groups
                .filter { group -> group.isCollapsible() && group.items.any { it.id == highlightedItemId } }
                .map { it.id },
        )
    }
    LaunchedEffect(page.id, highlightedItemId, highlightedGroupIndex) {
        if (highlightedGroupIndex >= 0) listState.scrollToItem(highlightedGroupIndex)
    }
    val hasGlassPreview = page.id == SettingsPageId.GLASS_CUSTOM
    val hasPreview = page.id == SettingsPageId.LYRICS_DISPLAY || hasGlassPreview
    val preview: @Composable (Modifier) -> Unit =
        if (hasGlassPreview) {
            { GlassSettingsPreview(showWidget = page.groups.any { it.id == "widgetGlassGroup" }, modifier = it) }
        } else {
            lyricsPreview
        }
    val fixedPreview = hasPreview && !LocalIsTv.current
    val effectiveOnRefresh = onRefresh.takeIf { isPullToRefreshSupported && !LocalIsTv.current }
    BoxWithConstraints(Modifier.fillMaxSize().padding(top = if (fixedPreview) contentPadding.calculateTopPadding() else 0.dp)) {
        val previewHeight = minOf(300.dp, maxHeight * 0.4f)
        val listContent: LazyListScope.() -> Unit = {
            groups.forEachIndexed { groupIndex, group ->
                val expanded = !group.isCollapsible() || group.id in expandedGroupIds
                item("heading_${group.id}", contentType = "heading") {
                    AnimatedVisibility(
                        visible = mainSwitch?.checked != false || groupIndex == 0,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Box(
                            Modifier.padding(
                                top =
                                    if (group.title.isBlank()) {
                                        0.dp
                                    } else if (groupIndex == 0) {
                                        8.dp
                                    } else {
                                        24.dp
                                    },
                            ),
                        ) {
                            if (group.isCollapsible()) {
                                CollapsibleGroupHeader(
                                    group = group,
                                    expanded = expanded,
                                    onToggle = {
                                        expandedGroupIds =
                                            if (expanded) expandedGroupIds - group.id else expandedGroupIds + group.id
                                    },
                                )
                            } else {
                                SettingsItemGroup(group.copy(items = emptyList()), highlightedItemId, onSettingValueChanged, {})
                            }
                        }
                    }
                }
                items(
                    group.items.size,
                    key = { "${group.id}:${group.items[it].id}" },
                    contentType = { group.items[it].control },
                ) { index ->
                    val item = group.items[index]
                    AnimatedVisibility(
                        visible = expanded && (mainSwitch?.checked != false || groupIndex == 0),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            SettingsItemRow(
                                item =
                                    if (group.enabled &&
                                        (mainSwitch?.checked != false || groupIndex == 0)
                                    ) {
                                        item
                                    } else {
                                        item.copy(enabled = false)
                                    },
                                first = index == 0,
                                last = index == group.items.lastIndex,
                                highlighted = item.id == highlightedItemId,
                                onSettingValueChanged = onSettingValueChanged,
                                onClick = {
                                    when (item.control) {
                                        SettingsControl.SWITCH, SettingsControl.MAIN_SWITCH -> {
                                            item.onCheckedChange?.invoke(item.checked != true)
                                            onSettingValueChanged()
                                        }

                                        SettingsControl.SLIDER, SettingsControl.TEXT -> {
                                            dialogItem = item
                                        }

                                        SettingsControl.CHOICE -> {
                                        }

                                        SettingsControl.NAVIGATION -> {
                                            item.destination?.let(onNavigate)
                                        }

                                        SettingsControl.ACTION -> {
                                            if (item.confirmationMessage == null) {
                                                item.onClick?.invoke()
                                                onSettingValueChanged()
                                            } else {
                                                dialogItem = item
                                            }
                                        }

                                        SettingsControl.CUSTOM -> {
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
                if (groupIndex == 0 && mainSwitch != null) {
                    item("integration_description") {
                        AnimatedVisibility(
                            visible = mainSwitch.checked == false,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Text(
                                text = mainSwitch.description.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
            }
            if (hasPreview && !fixedPreview) {
                item("lyrics_preview") {
                    preview(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(previewHeight)
                            .padding(horizontal = 16.dp),
                    )
                }
            }
        }
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(if (fixedPreview) 16.dp else 0.dp)) {
            if (fixedPreview) {
                preview(Modifier.fillMaxWidth().height(previewHeight).padding(horizontal = 16.dp))
            }
            if (effectiveOnRefresh != null) {
                SettingsPullToRefreshPageList(
                    effectiveOnRefresh,
                    listState,
                    contentPadding =
                        if (fixedPreview) {
                            PaddingValues(
                                bottom = contentPadding.calculateBottomPadding(),
                            )
                        } else {
                            contentPadding
                        },
                    content = listContent,
                )
            } else {
                DragScrollableColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().desktopArrowScroll(listState),
                    contentPadding =
                        if (fixedPreview) {
                            PaddingValues(
                                bottom = contentPadding.calculateBottomPadding(),
                            )
                        } else {
                            contentPadding
                        },
                    content = listContent,
                )
            }
        }
    }

    val activeDialogItem =
        dialogItem?.let { dialog ->
            groups
                .firstOrNull { group -> group.enabled && group.items.any { it.id == dialog.id && it.enabled } }
                ?.items
                ?.firstOrNull { it.id == dialog.id }
                ?.takeUnless { mainSwitch?.checked == false }
        }
    LaunchedEffect(activeDialogItem) { if (activeDialogItem == null) dialogItem = null }
    activeDialogItem?.let { item ->
        when (item.control) {
            SettingsControl.SLIDER -> {
                SettingsSliderDialog(
                    item,
                    onDismiss = { dialogItem = null },
                    onSettingValueChanged = onSettingValueChanged,
                )
            }

            SettingsControl.TEXT -> {
                SettingsTextDialog(
                    item,
                    onDismiss = { dialogItem = null },
                    onSettingValueChanged = onSettingValueChanged,
                )
            }

            SettingsControl.ACTION -> {
                SettingsConfirmationDialog(
                    item,
                    onDismiss = { dialogItem = null },
                    onSettingValueChanged = onSettingValueChanged,
                )
            }

            else -> {
            }
        }
    }
}

@Composable
private fun CollapsibleGroupHeader(
    group: SettingsGroupRegistration,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (expanded) 8.dp else 0.dp)
                .alpha(if (group.enabled) 1f else 0.6f),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.settingsRowContainerColor())
                    .focusOutline(shape)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Icon(
                imageVector =
                    if (expanded) MetrolistIcons.Outlined.KeyboardArrowUp else MetrolistIcons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        if (expanded) {
            listOfNotNull(group.description, group.footer).forEach {
                Text(
                    it,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsPullToRefreshPageList(
    onRefresh: () -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
    content: LazyListScope.() -> Unit,
) {
    val pullToRefreshState = rememberPullToRefreshState()
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) {
        if (!refreshing) return@LaunchedEffect
        delay(700.milliseconds)
        refreshing = false
    }
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = {
            refreshing = true
            onRefresh()
        },
        state = pullToRefreshState,
        indicator = {
            // Keep the indicator below the top bar, which overlays the box on compact screens.
            RefreshIndicator(
                state = pullToRefreshState,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = contentPadding.calculateTopPadding()),
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        DragScrollableColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().desktopArrowScroll(listState),
            contentPadding = contentPadding,
            content = content,
        )
    }
}

@Composable
private fun SettingsRootGroup(
    group: SettingsRootGroupRegistration,
    registry: SettingsUiRegistry,
    customPageIcons: Map<SettingsPageId, @Composable (Color) -> Unit>,
    onPageSelected: (SettingsPageId) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (group.title.isNotBlank()) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier =
                    Modifier
                        .padding(start = 32.dp, end = 32.dp, top = 2.dp, bottom = 8.dp)
                        .semantics { heading() },
            )
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.settingsRowContainerColor()),
        ) {
            group.pages.forEachIndexed { index, pageId ->
                registry[pageId]?.let { page ->
                    val (tileColor, tileContentColor) = iosIconTileColors(pageId)
                    SettingsNavigationRow(
                        title = page.title,
                        tileColor = tileColor,
                        iconTileContentColor = tileContentColor,
                        icon = page.icon,
                        customIcon = customPageIcons[pageId],
                        first = index == 0,
                        last = index == group.pages.lastIndex,
                        onClick = { onPageSelected(pageId) },
                        showDot = showsUpdateDot(pageId),
                        inGroupedCard = true,
                    )
                }
            }
        }
    }
}

@Composable
internal fun SettingsNavigationRow(
    title: String,
    icon: ImageVector,
    first: Boolean,
    last: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    customIcon: (@Composable (Color) -> Unit)? = null,
    iconSize: Dp = 24.dp,
    iconTint: Color? = null,
    iconTileContentColor: Color? = null,
    titleFontSize: TextUnit = TextUnit.Unspecified,
    tileColor: Color? = null,
    showDot: Boolean = false,
    inGroupedCard: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = {
        Icon(
            MetrolistIcons.Outlined.ChevronRight,
            null,
            modifier = Modifier.size(20.dp),
            tint = iconTint ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        )
    },
    focusModifier: @Composable (Shape) -> Modifier = { Modifier },
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = if (inGroupedCard) RectangleShape else segmentedGroupShape(first, last, pressed)
    val containerColor by animateColorAsState(
        targetValue =
            when {
                inGroupedCard && !pressed -> Color.Transparent
                pressed -> MaterialTheme.colorScheme.surfaceContainerHighest
                else -> MaterialTheme.colorScheme.settingsRowContainerColor()
            },
        label = "settingsRootRow",
    )
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .then(focusModifier(shape))
                .clip(shape)
                .background(containerColor)
                .iosSeparator(!last, if (tileColor != null) 60.dp else 16.dp)
                .focusOutline(shape)
                .clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick)
                .padding(horizontal = 16.dp, vertical = if (tileColor != null) 11.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val resolvedIconTint = iconTint ?: MaterialTheme.colorScheme.onSurfaceVariant
        if (tileColor != null) {
            val resolvedTileContent = iconTileContentColor ?: MaterialTheme.colorScheme.onSecondaryContainer
            IosIconTile(tileColor) {
                if (customIcon != null) {
                    customIcon(resolvedTileContent)
                } else {
                    Icon(icon, null, tint = resolvedTileContent, modifier = Modifier.size(19.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
        } else {
            Box(
                modifier = Modifier.size(iconSize + 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (customIcon != null) {
                    customIcon(resolvedIconTint)
                } else {
                    Icon(icon, null, tint = resolvedIconTint, modifier = Modifier.size(iconSize))
                }
            }
            Spacer(Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = titleFontSize,
                )
                if (showDot) {
                    Spacer(Modifier.width(8.dp))
                    UpdateDot()
                }
            }
            subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailingContent?.let {
            Spacer(Modifier.width(12.dp))
            it()
        }
    }
}

@Composable
internal fun SettingsItemGroup(
    group: SettingsGroupRegistration,
    highlightedItemId: String?,
    onSettingValueChanged: () -> Unit,
    onItemClick: (SettingsItemRegistration) -> Unit,
    horizontalPadding: Dp = 16.dp,
    showHeading: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth().alpha(if (group.enabled) 1f else 0.6f)) {
        if (showHeading && group.title.isNotBlank()) {
            Column(
                modifier = Modifier.padding(start = horizontalPadding * 2, end = horizontalPadding * 2, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                group.description?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (group.items.isNotEmpty()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.settingsRowContainerColor()),
            ) {
                group.items.forEachIndexed { index, item ->
                    SettingsItemRow(
                        item = if (group.enabled) item else item.copy(enabled = false),
                        first = index == 0,
                        last = index == group.items.lastIndex,
                        highlighted = item.id == highlightedItemId,
                        onSettingValueChanged = onSettingValueChanged,
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }
        group.footer?.let { footer ->
            Text(
                footer,
                modifier = Modifier.padding(horizontal = horizontalPadding * 2, vertical = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsItemRow(
    item: SettingsItemRegistration,
    first: Boolean,
    last: Boolean,
    highlighted: Boolean,
    onSettingValueChanged: () -> Unit,
    onClick: () -> Unit,
) {
    val haptics = rememberMetrolistHaptics()
    if (item.control == SettingsControl.MAIN_SWITCH) {
        SettingsMainSwitch(
            title = item.title,
            checked = item.checked == true,
            enabled = item.enabled,
            onCheckedChange = {
                item.onCheckedChange?.invoke(it)
                onSettingValueChanged()
            },
        )
        return
    }
    if (item.control == SettingsControl.CUSTOM) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = iosGroupShape(first, last),
            color = MaterialTheme.colorScheme.settingsRowContainerColor(),
        ) {
            Box(Modifier.iosSeparator(!last).alpha(if (item.enabled) 1f else 0.38f)) {
                item.customContent?.invoke(onSettingValueChanged)
            }
        }
        return
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = segmentedGroupShape(first, last, pressed)
    val background by animateColorAsState(
        targetValue =
            if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.settingsRowContainerColor(pressed),
        label = "settingsItemRow",
    )
    val titleColor by animateColorAsState(
        when {
            highlighted -> MaterialTheme.colorScheme.onPrimaryContainer
            item.control == SettingsControl.ACTION -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurface
        },
        label = "settingsItemTitle",
    )
    val descriptionColor by animateColorAsState(
        if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "settingsItemDescription",
    )
    val valueColor by animateColorAsState(
        if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "settingsItemValue",
    )
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(highlighted) {
        if (highlighted) {
            delay(50.milliseconds)
            bringIntoViewRequester.bringIntoView()
        }
    }
    val interactive = item.enabled && item.control != SettingsControl.CUSTOM
    var choiceMenuExpanded by remember(item.id) { mutableStateOf(false) }
    var choiceMenuOffset by remember(item.id) { mutableStateOf(IntOffset.Zero) }
    Box(modifier = Modifier.fillMaxWidth().trackPressPosition { choiceMenuOffset = it.round() }) {
        Row(
            modifier =
                Modifier
                    .bringIntoViewRequester(bringIntoViewRequester)
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(shape)
                    .background(background)
                    .iosSeparator(!last, 16.dp)
                    .focusOutline(shape)
                    .then(
                        if (item.control == SettingsControl.SWITCH && item.checked != null) {
                            Modifier.toggleable(
                                value = item.checked,
                                enabled = interactive,
                                role = Role.Switch,
                                interactionSource = interactionSource,
                                indication = ripple(),
                                onValueChange = {
                                    haptics.toggle(it)
                                    item.onCheckedChange?.invoke(it)
                                    onSettingValueChanged()
                                },
                            )
                        } else {
                            Modifier.clickable(
                                enabled = interactive,
                                interactionSource = interactionSource,
                                indication = ripple(),
                                onClick =
                                    if (item.control == SettingsControl.CHOICE) {
                                        { choiceMenuExpanded = true }
                                    } else {
                                        onClick
                                    },
                            )
                        },
                    ).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val titleStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    Text(
                        item.title,
                        style =
                            if (item.previewFontFamily != null) {
                                titleStyle.copy(fontFamily = item.previewFontFamily)
                            } else {
                                titleStyle
                            },
                        color =
                            if (item.enabled) {
                                titleColor
                            } else {
                                titleColor.copy(alpha = 0.38f)
                            },
                        modifier = Modifier.weight(1f),
                    )
                }
                (item.annotatedDescription ?: item.description?.let(::AnnotatedString))?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = descriptionColor.copy(alpha = if (item.enabled) 1f else 0.38f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            when (item.control) {
                SettingsControl.SWITCH, SettingsControl.MAIN_SWITCH -> {
                    ExpressiveSwitch(checked = item.checked == true, onCheckedChange = null, enabled = item.enabled)
                }

                SettingsControl.CHOICE, SettingsControl.SLIDER, SettingsControl.TEXT -> {
                    item.valueLabel?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelLarge,
                            color =
                                if (item.enabled) {
                                    valueColor
                                } else {
                                    titleColor.copy(alpha = 0.38f)
                                },
                            textAlign = TextAlign.End,
                            modifier = Modifier.settingsValueWidth(),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(
                        imageVector =
                            if (item.control == SettingsControl.CHOICE) {
                                if (choiceMenuExpanded) {
                                    MetrolistIcons.Outlined.KeyboardArrowUp
                                } else {
                                    MetrolistIcons.Outlined.KeyboardArrowDown
                                }
                            } else {
                                MetrolistIcons.Outlined.ChevronRight
                            },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = descriptionColor.copy(alpha = if (item.enabled) 0.55f else 0.38f),
                    )
                }

                SettingsControl.NAVIGATION -> {
                    item.valueLabel?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelLarge,
                            color = valueColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.settingsValueWidth(),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(
                        MetrolistIcons.Outlined.ChevronRight,
                        null,
                        modifier = Modifier.size(20.dp),
                        tint = descriptionColor.copy(alpha = if (item.enabled) 0.55f else 0.38f),
                    )
                }

                SettingsControl.ACTION -> {
                    item.valueLabel?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelLarge,
                            color = valueColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.settingsValueWidth(),
                        )
                    }
                }

                SettingsControl.CUSTOM -> {}
            }
        }
        if (item.control == SettingsControl.CHOICE) {
            ExpressiveSelectionMenu(
                expanded = choiceMenuExpanded,
                onDismissRequest = { choiceMenuExpanded = false },
                anchorOffset = choiceMenuOffset,
                options = item.choices,
                selectedOption = item.choices.find { it.id == item.selectedChoiceId },
                optionLabel = { it.label },
                optionIcon = { it.preview?.invoke() },
                onOptionSelected = { choice ->
                    item.onChoiceSelected?.invoke(choice.id)
                    onSettingValueChanged()
                },
            )
        }
    }
}

@Composable
private fun NavigationPaneItem(
    page: SettingsPageRegistration,
    selected: Boolean,
    first: Boolean,
    last: Boolean,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.settingsRowContainerColor(),
        label = "settingsNavigationItem",
    )
    val (tileColor, tileContentColor) = iosIconTileColors(page.id)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(iosGroupShape(first, last))
                .background(background)
                .iosSeparator(!last, 60.dp)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosIconTile(tileColor) {
            Icon(page.icon, null, tint = tileContentColor, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    page.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
                if (showsUpdateDot(page.id)) {
                    Spacer(Modifier.width(8.dp))
                    UpdateDot()
                }
            }
            page.subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// Value labels are measured before the weighted title, so cap them to a share of the row to keep titles readable at high density.
private fun Modifier.settingsValueWidth() =
    layout { measurable, constraints ->
        val cap = 128.dp.roundToPx()
        val maxWidth = if (constraints.hasBoundedWidth) minOf(cap, (constraints.maxWidth * 0.4f).toInt()) else cap
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxWidth))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
