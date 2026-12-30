/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import com.metrolist.shared.ui.theme.SnowOverlay
import com.metrolist.shared.ui.theme.WinterBackgroundBrush
import com.metrolist.shared.ui.theme.WinterTop
import com.metrolist.shared.generated.resources.snow_banner
import org.jetbrains.compose.resources.painterResource as sharedPainterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.metrolist.android.R
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.SakuraBackgroundBrush
import com.metrolist.shared.ui.theme.SakuraPetalsOverlay
import androidx.compose.foundation.layout.Row
import com.metrolist.shared.ui.glass.iosMaterial
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.LocalStartupPresentation
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.component.tabContentTopPadding
import com.metrolist.android.ui.components.ErrorBox
import com.metrolist.android.ui.components.handleItemClick
import com.metrolist.android.ui.utils.playSong
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.home_load_failed
import com.metrolist.shared.generated.resources.home_offline_empty
import com.metrolist.shared.generated.resources.no_playable_items
import com.metrolist.shared.generated.resources.pin_to_speed_dial
import com.metrolist.shared.generated.resources.player_not_ready
import com.metrolist.shared.generated.resources.recognize_music
import com.metrolist.shared.generated.resources.refresh
import com.metrolist.shared.generated.resources.refreshing
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.try_again
import com.metrolist.shared.generated.resources.unpin_from_speed_dial
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.isAvailableOffline
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.ChipShelf
import com.metrolist.shared.ui.components.HomeLoadingPlaceholder
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.localizedYouTubeRequestError
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.screens.HomeContent
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.homeContentText
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.wrapped.WrappedHomeCard
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private val AlwaysEnabledHomeItem: (YTItem) -> Boolean = { true }

/** How long the list must rest before the top bar opens up again. */
private const val HomeTopBarIdleExpandMillis = 3_000L

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun HomeScreen(
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToPlaylist: (String, String?) -> Unit = { _, _ -> },
    onNavigateToPodcast: (String) -> Unit = {},
    onNavigateToRecognition: () -> Unit = {},
    onNavigateToWrapped: () -> Unit = {},
    onNavigateToBrowse: (String, String?, String) -> Unit = { _, _, _ -> },
    onNavigateToVideoBrowse: (String, String?, String) -> Unit = onNavigateToBrowse,
    onNavigateToHomeSection: (HomeShelf) -> Unit = {},
    onNavigateToLibrary: (LibraryFilterType?) -> Unit = {},
    floatingActionsBottomInset: State<Dp>,
    scrollToTopEvents: Flow<Long> = emptyFlow(),
    onTopBarCollapsedChange: (Boolean) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel<HomeViewModel>(),
) {
    val playerNotReadyText = stringResource(Res.string.player_not_ready)
    val noPlayableItemsText = stringResource(Res.string.no_playable_items)
    val shuffleText = stringResource(Res.string.shuffle)

    val rootActive = LocalRootContentActive.current
    val context = LocalContext.current
    val uiState by viewModel.shared.uiState.collectAsStateWithLifecycle()
    val startupPresentation = LocalStartupPresentation.current
    SideEffect { startupPresentation?.homeCacheReady = !uiState.isRestoringCache }
    val playerConnection = LocalPlayerConnection.current
    val sakura = Settings.shared.sakuraThemeEnabled
    val snow = Settings.shared.isSnowTheme
    val currentSong = playerConnection?.currentSong?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val database: MusicDatabase = koinInject()
    val scope = rememberCoroutineScope()
    val networkState by PlaybackNetworkStateStore.state.collectAsStateWithLifecycle()
    val isOffline = !networkState.connected
    val cachedSongIds by remember(database, isOffline) {
        if (isOffline) {
            database
                .dao()
                .cachedAudioIds()
                .map { it.toSet() }
                .distinctUntilChanged()
        } else {
            emptyFlow()
        }
    }.collectAsStateWithLifecycle(initialValue = emptySet())
    val isHomeItemEnabled: (YTItem) -> Boolean =
        remember(isOffline, cachedSongIds) {
            if (!isOffline) {
                AlwaysEnabledHomeItem
            } else {
                { item -> item.isAvailableOffline(cachedSongIds) }
            }
        }

    val listState = rememberLazyListState()

    var lastScrollToTopEvent by rememberSaveable { mutableLongStateOf(-1L) }
    LaunchedEffect(scrollToTopEvents) {
        scrollToTopEvents.collect { event ->
            if (event != lastScrollToTopEvent) {
                lastScrollToTopEvent = event
                listState.scrollToItem(0)
            }
        }
    }

    var selectedMenuItem by remember { mutableStateOf<YTItem?>(null) }
    var showSpeedDialSurpriseMenu by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val showTopRefreshIndicator = isRefreshing || uiState.isRefreshing
    val isTv = LocalIsTv.current
    val showFloatingActions = remember { mutableStateOf(true) }
    var topBarCollapsed by remember { mutableStateOf(false) }
    val currentOnTopBarCollapsedChange by rememberUpdatedState(onTopBarCollapsedChange)
    LaunchedEffect(topBarCollapsed) {
        currentOnTopBarCollapsedChange(topBarCollapsed)
    }
    // Driven by the list position, not nested scroll: a parent scroll behavior cannot swallow it, and flings count too.
    val collapseThreshold = with(LocalDensity.current) { 8.dp.roundToPx() }
    LaunchedEffect(listState, collapseThreshold) {
        var lastIndex = listState.firstVisibleItemIndex
        var lastOffset = listState.firstVisibleItemScrollOffset
        var travel = 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val delta =
                    when {
                        index > lastIndex -> collapseThreshold
                        index < lastIndex -> -collapseThreshold
                        else -> offset - lastOffset
                    }
                lastIndex = index
                lastOffset = offset
                // Accumulate per direction so slow drags count and jitter does not.
                travel = if ((delta > 0) == (travel > 0)) travel + delta else delta
                when {
                    index == 0 && offset == 0 -> topBarCollapsed = false
                    !listState.isScrollInProgress -> Unit
                    travel >= collapseThreshold -> topBarCollapsed = true
                    travel <= -collapseThreshold -> topBarCollapsed = false
                }
            }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collectLatest { scrolling ->
            if (!scrolling) {
                delay(HomeTopBarIdleExpandMillis)
                topBarCollapsed = false
            }
        }
    }
    val fabNestedScrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        when {
                            available.y < -1f -> showFloatingActions.value = false
                            available.y > 1f -> showFloatingActions.value = true
                        }
                    }
                    return Offset.Zero
                }
            }
        }

    val selectedChip = uiState.selectedChip

    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    val enablePullToRefresh = !isTv
    val topPadding = tabContentTopPadding()

    val initialTvFocusRequester = remember { FocusRequester() }
    RequestTvFocus(initialTvFocusRequester, enabled = rootActive && !showTopRefreshIndicator)

    fun shuffleHomeContent() {
        if (playerConnection == null) {
            Toast.makeText(context, playerNotReadyText, Toast.LENGTH_SHORT).show()
            return
        }
        val songs = uiState.loadedHomeSongs().filter(isHomeItemEnabled)
        if (songs.isEmpty()) {
            Toast.makeText(context, noPlayableItemsText, Toast.LENGTH_SHORT).show()
            return
        }
        playerConnection.shuffleQueue(
            songs,
            queueTitle = shuffleText,
        )
    }

    val currentPlayerConnection by rememberUpdatedState(playerConnection)
    val currentOnNavigateToAlbum by rememberUpdatedState(onNavigateToAlbum)
    val currentOnNavigateToArtist by rememberUpdatedState(onNavigateToArtist)
    val currentOnNavigateToPlaylist by rememberUpdatedState(onNavigateToPlaylist)
    val currentOnNavigateToPodcast by rememberUpdatedState(onNavigateToPodcast)
    val currentOnNavigateToBrowse by rememberUpdatedState(onNavigateToBrowse)
    val currentOnNavigateToVideoBrowse by rememberUpdatedState(onNavigateToVideoBrowse)
    val sharedText = homeContentText()
    val currentSharedText by rememberUpdatedState(sharedText)
    val onHomeItemClick: (YTItem) -> Unit =
        remember(scope) {
            { item ->
                handleItemClick(
                    item,
                    currentOnNavigateToAlbum,
                    currentOnNavigateToArtist,
                    currentOnNavigateToPlaylist,
                    currentOnNavigateToPodcast,
                    currentPlayerConnection,
                    scope,
                    currentOnNavigateToBrowse,
                    startVideo = false,
                )
            }
        }
    val onVideoItemClick: (YTItem) -> Unit =
        remember(scope) {
            { item ->
                when (item) {
                    is SongItem -> playSong(item, currentPlayerConnection, scope)
                    is BrowseItem -> currentOnNavigateToVideoBrowse(item.id, item.params, item.title)
                    else -> Unit
                }
            }
        }
    val onSpeedDialItemClick: (YTItem) -> Unit =
        remember(onHomeItemClick) {
            { item ->
                if (item is SongItem) {
                    currentPlayerConnection?.startRadio(item)
                } else {
                    onHomeItemClick(item)
                }
            }
        }
    val onItemLongClick: (YTItem) -> Unit = remember { { selectedMenuItem = it } }
    val onShuffleSongs: (List<SongItem>) -> Unit =
        remember {
            { songs -> currentPlayerConnection?.shuffleQueue(songs, queueTitle = currentSharedText.shuffle) }
        }
    val onPlaySongs: (List<SongItem>) -> Unit =
        remember {
            { songs -> currentPlayerConnection?.playQueue(songs, queueTitle = currentSharedText.quickPicks) }
        }
    val onPlayAlbum: (AlbumItem) -> Unit =
        remember {
            { album -> currentPlayerConnection?.playAlbum(album.id, album.title) }
        }
    val onShowSurpriseMenu: () -> Unit = remember { { showSpeedDialSurpriseMenu = true } }
    val currentSongId = remember(currentSong) { derivedStateOf { currentSong.value?.id } }

    val homeContent: @Composable () -> Unit = {
        val layoutTrackModifier =
            if (startupPresentation != null && !startupPresentation.homeLaidOut) {
                Modifier.onPlaced { startupPresentation.homeLaidOut = true }
            } else {
                Modifier
            }
        HomeContent(
            uiState = uiState,
            shelfCache = viewModel.shared.shelfCache,
            onLoadMore = viewModel.shared::loadMoreSections,
            text = sharedText,
            onVideoItemClick = onVideoItemClick,
            onItemClick = onHomeItemClick,
            onSpeedDialItemClick = onSpeedDialItemClick,
            onItemLongClick = onItemLongClick,
            onShuffleSongs = onShuffleSongs,
            onPlaySongs = onPlaySongs,
            onLibraryClick = onNavigateToLibrary,
            onLocalShelfClick = onNavigateToHomeSection,
            onArtistClick = onNavigateToArtist,
            onPlayAlbum = onPlayAlbum,
            isItemEnabled = isHomeItemEnabled,
            onShowSurpriseMenu = onShowSurpriseMenu,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            speedDialSurpriseAtEndOfFirstPage = true,
            listState = listState,
            contentPadding =
                PaddingValues(
                    top = if (sakura) topPadding + 2.dp else topPadding,
                    bottom = miniPlayerInset + 16.dp,
                ),
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(layoutTrackModifier)
                    .focusGroup()
                    .focusRestorer(),
            header = { horizontalShelves ->
                if (isTv) {
                    item(key = "tv_refresh") {
                        Button(
                            onClick = {
                                isRefreshing = true
                                viewModel.shared.refresh { isRefreshing = false }
                            },
                            enabled = rootActive && !showTopRefreshIndicator,
                            modifier =
                                Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .focusRequester(initialTvFocusRequester)
                                    .tvFocusHighlight(),
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(stringResource(if (showTopRefreshIndicator) Res.string.refreshing else Res.string.refresh))
                        }
                    }
                }
                when {
                    uiState.showLoadingPlaceholder -> {
                        item(key = "home_loading") {
                            HomeLoadingPlaceholder(horizontalShelves = horizontalShelves)
                        }
                    }

                    isOffline && uiState.hasNoHomeContent() -> {
                        item(key = "home_offline") {
                            Text(stringResource(Res.string.home_offline_empty), modifier = Modifier.padding(24.dp))
                        }
                    }

                    !isOffline && uiState.error != null -> {
                        item {
                            Column(
                                modifier = Modifier.padding(16.dp),
                            ) {
                                Text(stringResource(Res.string.error_occurred))
                                ErrorBox(
                                    uiState.error?.localizedYouTubeRequestError(Res.string.home_load_failed)
                                        ?: stringResource(Res.string.home_load_failed),
                                )
                                TextButton(onClick = { viewModel.shared.refresh {} }, shapes = ButtonDefaults.shapes()) {
                                    Text(stringResource(Res.string.try_again))
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            ChipShelf(
                                options = uiState.chips,
                                selectedOption = selectedChip,
                                onSelectionChange = viewModel.shared::toggleChip,
                                label = { it.title },
                                modifier = Modifier.padding(top = 1.dp),
                            )
                        }
                        item(key = "wrapped_card") {
                            WrappedHomeCard(
                                onClick = onNavigateToWrapped,
                                onDismissed = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
                            )
                        }
                    }
                }
            },
        )
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .then(if (sakura) Modifier.background(SakuraBackgroundBrush) else Modifier)
                .then(if (snow) Modifier.background(WinterBackgroundBrush) else Modifier)
                .nestedScroll(fabNestedScrollConnection),
    ) {
        if (sakura) {
            // Static background layer: stays fixed behind the scrolling list and fades out as it scrolls.
            Box(Modifier.fillMaxSize()) {
                SakuraBanner(
                    topInset = topPadding,
                    listState = listState,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
        if (snow) {
            // Fixed behind the list; fades out as the list scrolls, matching the Sakura banner.
            SnowBanner(topInset = topPadding, listState = listState, modifier = Modifier.align(Alignment.TopCenter))
        }
        if (enablePullToRefresh) {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    viewModel.shared.refresh { isRefreshing = false }
                },
                state = pullToRefreshState,
                indicator = {
                    RefreshIndicator(
                        state = pullToRefreshState,
                        isRefreshing = isRefreshing,
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = topPadding),
                    )
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                homeContent()
            }
        } else {
            homeContent()
        }

        // Near solid while the bar is spread out so list text never collides with it; only the status bar when it is an island.
        val barScrim by animateFloatAsState(if (topBarCollapsed) 0f else 1f, label = "homeTopScrim")
        // Soft fade, no visible bar, so content passing under the top bar stays readable.
        val scrolled by remember(listState) {
            derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
        }
        AnimatedVisibility(
            visible = scrolled,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            val surface = MaterialTheme.colorScheme.surface
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(topPadding)
                    .background(
                        Brush.verticalGradient(
                            0f to surface.copy(alpha = 0.96f),
                            0.4f to surface.copy(alpha = 0.55f + 0.41f * barScrim),
                            0.85f to surface.copy(alpha = 0.92f * barScrim),
                            1f to surface.copy(alpha = 0f),
                        ),
                    ),
            )
        }

        if (sakura && Settings.shared.sakuraPetalsEnabled && rootActive) {
            SakuraPetalsOverlay(isPlaying = isPlaying.value, modifier = Modifier.matchParentSize())
        }

        if (snow && rootActive) {
            SnowOverlay(
                isPlaying = isPlaying.value,
                visible = currentSong.value == null,
                modifier = Modifier.matchParentSize(),
            )
        }

        if (!isTv) {
            HomeFloatingActions(
                visibleState = showFloatingActions,
                bottomInsetState = floatingActionsBottomInset,
                onRecognizeMusic = onNavigateToRecognition,
                onShuffle = ::shuffleHomeContent,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
        }
    }

    HomeItemMenu(
        selectedItem = selectedMenuItem,
        onDismiss = { selectedMenuItem = null },
        onNavigateToAlbum = onNavigateToAlbum,
        onNavigateToArtist = onNavigateToArtist,
        onNavigateToPodcast = onNavigateToPodcast,
        onSongMetadataUpdated = viewModel.shared::updateSongMetadata,
        active = rootActive,
    )

    PopupVisibility(visible = rootActive && showSpeedDialSurpriseMenu) {
        HomeSpeedDialSurpriseMenu(
            isPinned = uiState.speedDialSurprisePinned,
            onDismiss = { showSpeedDialSurpriseMenu = false },
            onSetPinned = viewModel.shared::setSpeedDialSurprisePinned,
        )
    }
}

@Composable
private fun SakuraBanner(
    topInset: Dp,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val fadeDistancePx = with(LocalDensity.current) { 140.dp.toPx() }
    Image(
        painter = painterResource(R.drawable.sakura_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier =
            modifier
                .fillMaxWidth()
                .height(topInset + 78.dp)
                .graphicsLayer {
                    val scrolledPast =
                        if (listState.firstVisibleItemIndex > 0) {
                            fadeDistancePx
                        } else {
                            listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                        }
                    alpha = (1f - scrolledPast / fadeDistancePx).coerceIn(0f, 1f)
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                0f to Color.Black,
                                0.38f to Color.Black,
                                0.68f to Color.Black.copy(alpha = 0.72f),
                                0.88f to Color.Black.copy(alpha = 0.22f),
                                1f to Color.Transparent,
                            ),
                        blendMode = BlendMode.DstIn,
                    )
                },
    )
}

@Composable
private fun SnowBanner(
    topInset: Dp,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val fadeDistancePx = with(LocalDensity.current) { 140.dp.toPx() }
    Image(
        painter = sharedPainterResource(Res.drawable.snow_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
        modifier =
            modifier
                .fillMaxWidth()
                .height(topInset + 200.dp)
                .graphicsLayer {
                    val scrolledPast =
                        if (listState.firstVisibleItemIndex > 0) {
                            fadeDistancePx
                        } else {
                            listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                        }
                    alpha = (1f - scrolledPast / fadeDistancePx).coerceIn(0f, 1f)
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    // Darken the bright snow at the bottom, then fade into the navy background.
                    drawRect(Brush.verticalGradient(0f to WinterTop.copy(alpha = 0.25f), 1f to WinterTop.copy(alpha = 0.7f)))
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                0f to Color.Black,
                                0.35f to Color.Black,
                                0.65f to Color.Black.copy(alpha = 0.6f),
                                0.85f to Color.Black.copy(alpha = 0.18f),
                                1f to Color.Transparent,
                            ),
                        blendMode = BlendMode.DstIn,
                    )
                },
    )
}

@Composable
private fun HomeFloatingActions(
    visibleState: State<Boolean>,
    bottomInsetState: State<Dp>,
    onRecognizeMusic: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visibleState.value,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier.padding(bottom = bottomInsetState.value),
    ) {
        Row(
            // Clear the 50dp shelf header row (and its trailing action) that can sit directly above the MiniPlayer.
            modifier = Modifier.padding(end = 16.dp, bottom = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallFloatingActionButton(
                onClick = onRecognizeMusic,
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.iosMaterial(androidx.compose.foundation.shape.CircleShape),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.AudioCapture,
                    contentDescription = stringResource(Res.string.recognize_music),
                )
            }
            FloatingActionButton(
                onClick = onShuffle,
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.iosMaterial(androidx.compose.foundation.shape.CircleShape),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurface,
                elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.Shuffle,
                    contentDescription = stringResource(Res.string.shuffle),
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeSpeedDialSurpriseMenu(
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onSetPinned: (Boolean) -> Unit,
) {
    AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = stringResource(Res.string.shuffle),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            ListItem(
                leadingContent = {
                    Icon(
                        if (isPinned) MetrolistIcons.Outlined.KeepOff else MetrolistIcons.Filled.PushPin,
                        contentDescription = null,
                    )
                },
                modifier =
                    Modifier.clickable {
                        onSetPinned(!isPinned)
                        onDismiss()
                    },
            ) {
                Text(stringResource(if (isPinned) Res.string.unpin_from_speed_dial else Res.string.pin_to_speed_dial))
            }
        }
    }
}
