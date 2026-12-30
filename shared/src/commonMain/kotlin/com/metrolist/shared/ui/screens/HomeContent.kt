@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)

package com.metrolist.shared.ui.screens

import com.metrolist.shared.ui.theme.WinterHairline
import com.metrolist.shared.ui.theme.snowCap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListDefaults
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.CarouselItemDrawInfo
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.metrolist.shared.constants.CarouselItemCornerRadius
import com.metrolist.shared.constants.CarouselItemSize
import com.metrolist.shared.constants.CarouselItemSpacing
import com.metrolist.shared.constants.GridCaptionSafeSpace
import com.metrolist.shared.constants.GridScreenPadding
import com.metrolist.shared.constants.GridTileSpacing
import com.metrolist.shared.constants.currentGridThumbnailHeight
import com.metrolist.shared.constants.gridCaptionHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.artist_play_all
import com.metrolist.shared.generated.resources.home_picked_for_you
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.refreshing
import com.metrolist.shared.generated.resources.sakura_blossom
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.Chip
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.canonicalHomeItemId
import com.metrolist.shared.model.isPodcast
import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.DesktopHorizontalScrollControls
import com.metrolist.shared.ui.components.GenreCard
import com.metrolist.shared.ui.components.SectionTitle
import com.metrolist.shared.ui.components.SpeedDialGrid
import com.metrolist.shared.ui.components.VideoShelf
import com.metrolist.shared.ui.components.YTGridItem
import com.metrolist.shared.ui.components.YTListItem
import com.metrolist.shared.ui.components.carouselArtworkShape
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.rememberItemPlayback
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.prefersHorizontalShelves
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.theme.SakuraStrawberryMilk
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.carouselScroll
import com.metrolist.shared.ui.utils.desktopArrowScroll
import com.metrolist.shared.ui.utils.pressBounce
import com.metrolist.shared.ui.utils.rememberGalleryFlingBehavior
import com.metrolist.shared.utils.formatDuration
import com.metrolist.shared.utils.isDesktop
import com.metrolist.shared.viewmodels.HomePaginationTrigger
import com.metrolist.shared.viewmodels.HomeViewModel.HomeUiState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

enum class HomeShelfStyle {
    CAROUSEL,
    SONG_GRID,
    SPEED_DIAL,
    MOOD_AND_GENRES,
    SONG_LIST,
    ALBUM_CAROUSEL,
    SIMILAR_TO,
    QUICK_RESUME,
    SPOTLIGHT,
    VIDEO_CAROUSEL,
    COMPACT_LIST,
}

enum class HomeShelfHeaderAction {
    NONE,
    BROWSE,
    LOCAL,
    LIBRARY,
    SHUFFLE,
    PLAY_ALL,
}

@Immutable
data class HomeShelf(
    val key: String,
    val title: String,
    val items: List<YTItem>,
    val style: HomeShelfStyle,
    val headerAction: HomeShelfHeaderAction = HomeShelfHeaderAction.NONE,
    val rows: Int? = null,
    val browseId: String? = null,
    val params: String? = null,
    val speedDialPinnedIds: List<String>? = null,
    val speedDialSurprisePinned: Boolean? = null,
    val label: String? = null,
    val headerTitle: String? = null,
    val thumbnail: String? = null,
    val headerArtistId: String? = null,
    val visibilityKey: String = key,
    val legacyVisibilityKey: String? = null,
    val compactRows: Boolean = false,
    val continuation: String? = null,
    val isPersonal: Boolean = false,
    val feedChip: Chip? = null,
    val chipTitle: String? = null,
    val excludedItemIds: Set<String> = emptySet(),
)

@Immutable
data class HomeContentText(
    val moodsAndGenres: String,
    val speedDial: String,
    val newReleases: String,
    val similarTo: String,
    val podcastsForYou: String,
    val charts: String,
    val albumCharts: String,
    val editorialPlaylists: String,
    val recapPlaylists: String,
    val shuffle: String,
    val playAll: String,
    val keepListening: String,
    val quickPicks: String,
    val forgottenFavorites: String,
    val loading: String,
    val tryAgain: String,
    val homeUnavailable: String,
    val jumpBackIn: String,
    val hypeForYou: String,
    val recommendedVideos: String,
)

@Composable
fun HomeContent(
    uiState: HomeUiState,
    text: HomeContentText,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)? = null,
    onLibraryClick: ((LibraryFilterType?) -> Unit)? = null,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)? = onItemLongClick,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)? = null,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    shelves: List<HomeShelf>? = null,
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    header: (LazyListScope.(horizontalShelves: Boolean) -> Unit)? = null,
    shelfCache: HomeShelfCache? = null,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
) {
    val activeSongId =
        remember(currentSongId) {
            derivedStateOf { currentSongId.value.takeUnless { Settings.shared.uiEnhancements } }
        }
    val localShelfCache = remember { HomeShelfCache() }
    val scrollConnection = rememberHomePagination(uiState, listState, onLoadMore)
    val motionScheme = MaterialTheme.motionScheme
    val itemFadeInSpec = remember(motionScheme) { motionScheme.defaultEffectsSpec<Float>() }
    val itemPlacementSpec = remember(motionScheme) { motionScheme.defaultSpatialSpec<IntOffset>() }
    val itemFadeOutSpec = remember(motionScheme) { motionScheme.fastEffectsSpec<Float>() }
    val mobileCacheWindow = remember { LazyLayoutCacheWindow(aheadFraction = 0.5f, behindFraction = 1f) }
    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED
        val contentWidth = if (isWide) minOf(maxWidth, ContentMaxWidth) else maxWidth
        val horizontalShelves = prefersHorizontalShelves(maxWidth, maxHeight)
        val effectiveShelves =
            shelves ?: (shelfCache ?: localShelfCache).build(uiState, text, maxWidth)

        DragScrollableColumn(
            state = listState,
            cacheWindow = if (isDesktop) LazyListDefaults.cacheWindow(listState) else mobileCacheWindow,
            modifier = Modifier.fillMaxSize().nestedScroll(scrollConnection).desktopArrowScroll(listState),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(if (isWide) 16.dp else 8.dp),
        ) {
            header?.invoke(this, horizontalShelves)

            renderHomeShelves(
                shelves = effectiveShelves,
                shuffleLabel = text.shuffle,
                onItemClick = onItemClick,
                onVideoItemClick = onVideoItemClick,
                onSpeedDialItemClick = onSpeedDialItemClick,
                onItemLongClick = onItemLongClick,
                onShuffleSongs = onShuffleSongs,
                onPlaySongs = onPlaySongs,
                onLibraryClick = onLibraryClick,
                onLocalShelfClick = onLocalShelfClick,
                onSpeedDialItemLongClick = onSpeedDialItemLongClick,
                onSpeedDialItemSecondaryClick = onSpeedDialItemSecondaryClick,
                onArtistClick = onArtistClick,
                onAlbumClick = onAlbumClick,
                onPlayAlbum = onPlayAlbum,
                currentSongId = activeSongId,
                isPlaying = isPlaying,
                isItemEnabled = isItemEnabled,
                onShowSurpriseMenu = onShowSurpriseMenu,
                onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
                isLandscape = horizontalShelves,
                speedDialSurpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
                isWide = isWide,
                contentWidth = contentWidth,
                itemFadeInSpec = itemFadeInSpec,
                itemPlacementSpec = itemPlacementSpec,
                itemFadeOutSpec = itemFadeOutSpec,
            )

            if (uiState.isContentLoading || uiState.isLoadingMore) {
                item(key = "home_content_loading") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        ContainedLoadingIndicator(Modifier.semantics { contentDescription = text.loading })
                    }
                }
            }

            if (!uiState.isLoading && uiState.error == null && uiState.loadMoreError && onLoadMore != null) {
                item(key = "home_load_more_retry") {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = onLoadMore, shapes = ButtonDefaults.shapes()) { Text(text.tryAgain) }
                    }
                }
            }
        }

        HomeRevalidationIndicator(
            visible = uiState.isRevalidating,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = contentPadding.calculateTopPadding()),
        )
    }
}

private class HomePaginationScrollConnection(
    private val isNearEnd: () -> Boolean,
    private val onForwardScrollNearEnd: (Long) -> Unit,
) : NestedScrollConnection {
    var forwardScrollCount = 0L
        private set

    fun recordForwardScroll() {
        forwardScrollCount++
        if (isNearEnd()) onForwardScrollNearEnd(forwardScrollCount)
    }

    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
    ): Offset {
        if (available.y < 0f) recordForwardScroll()
        return Offset.Zero
    }
}

@Composable
private fun rememberHomePagination(
    uiState: HomeUiState,
    listState: LazyListState,
    onLoadMore: (() -> Unit)?,
): NestedScrollConnection {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentState by rememberUpdatedState(uiState)
    val loadMore by rememberUpdatedState(onLoadMore)
    val nearEndState =
        remember(listState) {
            derivedStateOf {
                val layout = listState.layoutInfo
                layout.visibleItemsInfo
                    .lastOrNull()
                    ?.index
                    ?.let { it >= layout.totalItemsCount - 3 } == true
            }
        }
    var nearEndScrollRevision by remember(listState) { mutableLongStateOf(0L) }
    val connection =
        remember(listState) {
            HomePaginationScrollConnection(
                isNearEnd = { nearEndState.value },
                onForwardScrollNearEnd = { revision -> nearEndScrollRevision = revision },
            )
        }

    // Desktop mouse dragging and arrow keys scroll the list directly, without nested scroll events.
    LaunchedEffect(listState, connection) {
        if (!isDesktop) return@LaunchedEffect
        var previous = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }.collect { position ->
            if (position.first > previous.first || (position.first == previous.first && position.second > previous.second)) {
                connection.recordForwardScroll()
            }
            previous = position
        }
    }

    LaunchedEffect(lifecycle, listState, uiState.selectedChip, uiState.isRefreshing) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val trigger = HomePaginationTrigger()
            snapshotFlow {
                val nearEnd = nearEndState.value
                val revision = if (nearEnd) maxOf(nearEndScrollRevision, connection.forwardScrollCount) else 0L
                Triple(currentState, nearEnd, revision)
            }.collect { (state, nearEnd, revision) ->
                if (trigger.shouldLoad(state, nearEnd, revision)) loadMore?.invoke()
            }
        }
    }
    return connection
}

@Composable
private fun HomeRevalidationIndicator(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val refreshing = stringResource(Res.string.refreshing)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(effects) + expandVertically(spatial, expandFrom = Alignment.Top),
        exit = fadeOut(effects) + shrinkVertically(spatial, shrinkTowards = Alignment.Top),
    ) {
        ContainedLoadingIndicator(
            modifier =
                Modifier
                    .padding(8.dp)
                    .semantics {
                        contentDescription = refreshing
                        liveRegion = LiveRegionMode.Polite
                    },
        )
    }
}

fun LazyListScope.renderHomeShelves(
    shelves: List<HomeShelf>,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
    contentWidth: Dp? = null,
    itemFadeInSpec: FiniteAnimationSpec<Float>? = null,
    itemPlacementSpec: FiniteAnimationSpec<IntOffset>? = null,
    itemFadeOutSpec: FiniteAnimationSpec<Float>? = null,
) {
    shelves.forEach { shelf ->
        shelf.chipTitle?.let { title ->
            item(key = "${shelf.key}_chip_header", contentType = "home_chip_header") {
                Box(
                    Modifier.fillMaxWidth().animateItem(
                        fadeInSpec = itemFadeInSpec ?: MaterialTheme.motionScheme.defaultEffectsSpec(),
                        placementSpec = itemPlacementSpec ?: MaterialTheme.motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = itemFadeOutSpec ?: MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        Modifier
                            .widthIn(max = ContentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = if (isWide) 24.dp else 16.dp)
                            .padding(top = 16.dp, bottom = 8.dp),
                    ) {
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(
                            title,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        if (shelf.style == HomeShelfStyle.SONG_LIST && !shelf.items.isVideoShelf()) {
            item(key = shelf.key, contentType = "home_list_header") {
                Box(
                    Modifier.fillMaxWidth().animateItem(
                        fadeInSpec = itemFadeInSpec ?: MaterialTheme.motionScheme.defaultEffectsSpec(),
                        placementSpec = itemPlacementSpec ?: MaterialTheme.motionScheme.defaultSpatialSpec(),
                        fadeOutSpec = itemFadeOutSpec ?: MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth()) {
                        HomeShelfHeader(
                            shelf,
                            shuffleLabel,
                            onItemClick,
                            onShuffleSongs,
                            onLibraryClick,
                            onLocalShelfClick,
                            isItemEnabled,
                            isWide,
                            onPlaySongs,
                        )
                    }
                }
            }
            itemsIndexed(
                items = shelf.items,
                key = { _, item -> "${shelf.key}_${canonicalHomeItemId(item)}" },
                contentType = { _, _ -> HomeShelfStyle.SONG_LIST },
            ) { index, item ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .animateItem(
                            fadeInSpec = itemFadeInSpec ?: MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = itemPlacementSpec ?: MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = itemFadeOutSpec ?: MaterialTheme.motionScheme.fastEffectsSpec(),
                        ).padding(bottom = if (index == shelf.items.lastIndex) 16.dp else 0.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 16.dp)) {
                        HomeListItem(
                            item,
                            onItemClick,
                            onItemLongClick,
                            onArtistClick,
                            onAlbumClick,
                            onPlayAlbum,
                            currentSongId,
                            isPlaying,
                            isItemEnabled,
                            isWide,
                        )
                    }
                }
            }
            return@forEach
        }
        item(key = shelf.key, contentType = shelf.style) {
            Box(
                modifier =
                    Modifier
                        .animateItem(
                            fadeInSpec = itemFadeInSpec ?: MaterialTheme.motionScheme.defaultEffectsSpec(),
                            placementSpec = itemPlacementSpec ?: MaterialTheme.motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = itemFadeOutSpec ?: MaterialTheme.motionScheme.fastEffectsSpec(),
                        ).fillMaxWidth()
                        .padding(bottom = if (isWide) 24.dp else 16.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(modifier = if (isWide) Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth() else Modifier.fillMaxWidth()) {
                    DefaultHomeShelf(
                        shelf = shelf,
                        shuffleLabel = shuffleLabel,
                        onItemClick = onItemClick,
                        onVideoItemClick = onVideoItemClick,
                        onSpeedDialItemClick = onSpeedDialItemClick,
                        onItemLongClick = onItemLongClick,
                        onShuffleSongs = onShuffleSongs,
                        onPlaySongs = onPlaySongs,
                        onLibraryClick = onLibraryClick,
                        onLocalShelfClick = onLocalShelfClick,
                        onSpeedDialItemLongClick = onSpeedDialItemLongClick,
                        onSpeedDialItemSecondaryClick = onSpeedDialItemSecondaryClick,
                        onArtistClick = onArtistClick,
                        onAlbumClick = onAlbumClick,
                        onPlayAlbum = onPlayAlbum,
                        currentSongId = currentSongId,
                        isPlaying = isPlaying,
                        isItemEnabled = isItemEnabled,
                        onShowSurpriseMenu = onShowSurpriseMenu,
                        onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
                        isLandscape = isLandscape,
                        speedDialSurpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
                        isWide = isWide,
                        contentWidth = contentWidth,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DefaultHomeShelf(
    shelf: HomeShelf,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemClick: ((YTItem) -> Unit)? = null,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)? = null,
    onSpeedDialItemLongClick: ((YTItem) -> Unit)?,
    onSpeedDialItemSecondaryClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean = { true },
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
    onPlaySongs: ((List<SongItem>) -> Unit)? = null,
    contentWidth: Dp? = null,
) {
    val isVideoShelf =
        shelf.style != HomeShelfStyle.SPEED_DIAL &&
            shelf.style != HomeShelfStyle.QUICK_RESUME &&
            shelf.style != HomeShelfStyle.SPOTLIGHT &&
            shelf.style != HomeShelfStyle.VIDEO_CAROUSEL &&
            !shelf.compactRows &&
            shelf.items.isVideoShelf()
    Column(Modifier.fillMaxWidth()) {
        HomeShelfHeader(
            shelf,
            shuffleLabel,
            if (isVideoShelf) onVideoItemClick else onItemClick,
            onShuffleSongs,
            onLibraryClick,
            onLocalShelfClick,
            isItemEnabled,
            isWide,
            onPlaySongs,
        )

        if (isVideoShelf) {
            val state = rememberCarouselState { shelf.items.size }
            DesktopHorizontalScrollControls(state) {
                VideoShelf(
                    items = shelf.items,
                    showDurationBadge = true,
                    onItemClick = onVideoItemClick,
                    onItemLongClick = onItemLongClick,
                    isWide = isWide,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    isItemEnabled = isItemEnabled,
                    onArtistClick = onArtistClick,
                    onAlbumClick = onAlbumClick,
                    state = state,
                )
            }
            return@Column
        }
        when (shelf.style) {
            HomeShelfStyle.CAROUSEL, HomeShelfStyle.ALBUM_CAROUSEL, HomeShelfStyle.SIMILAR_TO -> {
                HomeCarouselShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.SPEED_DIAL -> {
                HomeSpeedDialShelf(
                    shelf,
                    onSpeedDialItemClick ?: onItemClick,
                    onSpeedDialItemLongClick,
                    onSpeedDialItemSecondaryClick,
                    onShowSurpriseMenu,
                    onShowSurpriseSecondaryMenu,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isLandscape,
                    speedDialSurpriseAtEndOfFirstPage,
                    isWide,
                    contentWidth,
                )
            }

            HomeShelfStyle.SONG_GRID -> {
                HomeGridShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                    contentWidth,
                )
            }

            HomeShelfStyle.MOOD_AND_GENRES -> {
                HomeMoodsShelf(shelf, onItemClick, isItemEnabled, isWide)
            }

            HomeShelfStyle.SONG_LIST -> {
                HomeListShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.QUICK_RESUME -> {
                HomeQuickResumeShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.SPOTLIGHT -> {
                HomeSpotlightShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    isItemEnabled,
                    isWide,
                )
            }

            HomeShelfStyle.VIDEO_CAROUSEL -> {
                HomeVideoCarouselShelf(
                    shelf,
                    onVideoItemClick,
                    onItemLongClick,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    onArtistClick,
                    onAlbumClick,
                    isWide,
                )
            }

            HomeShelfStyle.COMPACT_LIST -> {
                HomeListShelf(
                    shelf,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                    isItemEnabled,
                    isWide,
                    limit = 5,
                )
            }
        }
    }
}

@Composable
private fun HomeShelfHeader(
    shelf: HomeShelf,
    shuffleLabel: String,
    onItemClick: (YTItem) -> Unit,
    onShuffleSongs: ((List<SongItem>) -> Unit)?,
    onLibraryClick: ((LibraryFilterType?) -> Unit)?,
    onLocalShelfClick: ((HomeShelf) -> Unit)?,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
    onPlaySongs: ((List<SongItem>) -> Unit)?,
) {
    val songs =
        remember(shelf.items, shelf.headerAction, isItemEnabled) {
            when (shelf.headerAction) {
                HomeShelfHeaderAction.PLAY_ALL, HomeShelfHeaderAction.SHUFFLE -> {
                    shelf.items.filterIsInstance<SongItem>().filter(
                        isItemEnabled,
                    )
                }

                else -> {
                    emptyList()
                }
            }
        }
    val isLibraryAlbums = shelf.headerAction == HomeShelfHeaderAction.LIBRARY && shelf.browseId?.startsWith("FEmusic_library") == true
    SectionTitle(
        title = shelf.headerTitle ?: shelf.title,
        label = shelf.label,
        thumbnailUrl = shelf.thumbnail,
        isArtistEndpoint = shelf.headerArtistId != null,
        artworkSeed = shelf.headerArtistId.orEmpty(),
        modifier = Modifier.padding(horizontal = if (isWide) 24.dp else 16.dp),
        onClick =
            if (shelf.items.isNotEmpty() || shelf.headerAction == HomeShelfHeaderAction.BROWSE || isLibraryAlbums) {
                when (shelf.headerNavigationAction(onLocalShelfClick != null)) {
                    HomeShelfHeaderAction.BROWSE -> {
                        shelf.browseId?.takeIf(String::isNotBlank)?.let { id ->
                            { onItemClick(BrowseItem(id, shelf.title, params = shelf.params)) }
                        }
                    }

                    HomeShelfHeaderAction.LIBRARY -> {
                        onLibraryClick?.let { click -> { click(LibraryFilterType.ALBUMS.takeIf { isLibraryAlbums }) } }
                    }

                    HomeShelfHeaderAction.LOCAL -> {
                        onLocalShelfClick?.let { click -> { click(shelf) } }
                    }

                    else -> {
                        null
                    }
                }
            } else {
                null
            },
        playAllLabel = stringResource(Res.string.artist_play_all),
        onPlayAllClick =
            onPlaySongs?.takeIf { shelf.headerAction == HomeShelfHeaderAction.PLAY_ALL && songs.isNotEmpty() }?.let { play ->
                { play(songs) }
            },
        shuffleLabel = shuffleLabel,
        onShuffleClick =
            onShuffleSongs?.takeIf { shelf.headerAction == HomeShelfHeaderAction.SHUFFLE && songs.isNotEmpty() }?.let { shuffle ->
                { shuffle(songs) }
            },
        isWide = isWide,
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun HomeCarouselShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    val imageSize = CarouselItemSize
    val state = rememberCarouselState { shelf.items.size }
    DesktopHorizontalScrollControls(state) {
        // Material 3 1.13 defaults to one item per fling; keep capped momentum with snapping.
        val carouselFling = rememberGalleryFlingBehavior(CarouselDefaults.multiBrowseFlingBehavior(state))
        HorizontalMultiBrowseCarousel(
            state = state,
            flingBehavior = carouselFling,
            preferredItemWidth = imageSize,
            itemSpacing = CarouselItemSpacing,
            contentPadding = PaddingValues(0.dp),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isWide) 24.dp else 16.dp)
                    .clip(RoundedCornerShape(CarouselItemCornerRadius))
                    .carouselScroll(state, carouselFling),
        ) { index ->
            val item = shelf.items[index]
            CarouselItem(
                item,
                imageSize,
                imageSize,
                isWide,
                isItemEnabled,
                onItemClick,
                onItemLongClick,
                onArtistClick,
                onAlbumClick,
                onPlayAlbum,
                currentSongId,
                isPlaying,
                carouselItemDrawInfo,
                Modifier.maskClip(carouselArtworkShape(item)),
            )
        }
    }
}

@Composable
private fun CarouselItem(
    item: YTItem,
    itemWidth: Dp,
    imageSize: Dp,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)?,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    carouselItemDrawInfo: CarouselItemDrawInfo? = null,
    artworkModifier: Modifier = Modifier,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    Box((if (carouselItemDrawInfo == null) Modifier.width(itemWidth) else Modifier.fillMaxWidth()).clipToBounds()) {
        val enabled = !item.isUnavailable && isItemEnabled(item)
        YTGridItem(
            item = item,
            subtitleOverride = homeCardSubtitle(item),
            showDurationBadge = item is EpisodeItem,
            onClick = { onItemClick(item) },
            onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
            onShowMenu = onItemLongClick,
            onArtistClick = onArtistClick.takeIf { enabled },
            onAlbumClick = onAlbumClick.takeIf { enabled },
            onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
            isCurrent = playback.isCurrent,
            isPlaying = playback.isPlaying,
            enabled = enabled,
            imageSize = imageSize,
            fillWidth = carouselItemDrawInfo != null,
            squareArtwork = carouselItemDrawInfo != null,
            artworkModifier = artworkModifier,
            carouselItemDrawInfo = carouselItemDrawInfo,
            contentPadding = 0.dp,
            largeText = isWide,
            clickableMetadata = isWide && !LocalIsTv.current,
        )
    }
}

@Composable
private fun HomeGridShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
    contentWidth: Dp? = null,
) {
    val rows = shelf.rows ?: 2
    val useCards = rows == 2 && !shelf.compactRows
    if (useCards && shelf.items.any { it is AlbumItem || it is PlaylistItem || it is ArtistItem }) {
        HomeCarouselShelf(
            shelf,
            onItemClick,
            onItemLongClick,
            onArtistClick,
            onAlbumClick,
            onPlayAlbum,
            currentSongId,
            isPlaying,
            isItemEnabled,
            isWide,
        )
        return
    }
    val imageSize = if (isWide) 180.dp else currentGridThumbnailHeight()
    val rowHeight =
        if (useCards) {
            imageSize + gridCaptionHeight(isWide)
        } else {
            maxOf(48.dp, with(LocalDensity.current) { 36.sp.toDp() })
        }

    @Composable
    fun RenderGallery(availableWidth: Dp) {
        val itemWidth =
            if (useCards) {
                imageSize
            } else if (isWide) {
                420.dp
            } else {
                (availableWidth - 66.dp).coerceIn(240.dp, 346.dp)
            }
        HomeGallery(
            shelf,
            rows,
            itemWidth,
            rowHeight,
            if (useCards) (if (isWide) 10.dp else GridTileSpacing) else 18.dp,
            isWide = isWide,
        ) { _, item ->
            if (useCards) {
                CarouselItem(
                    item,
                    itemWidth,
                    imageSize,
                    isWide,
                    isItemEnabled,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                )
            } else {
                GridShelfItem(
                    item,
                    itemWidth,
                    isWide,
                    isItemEnabled,
                    onItemClick,
                    onItemLongClick,
                    onArtistClick,
                    onAlbumClick,
                    onPlayAlbum,
                    currentSongId,
                    isPlaying,
                )
            }
        }
    }

    if (contentWidth != null) {
        RenderGallery(contentWidth)
    } else {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            RenderGallery(maxWidth)
        }
    }
}

@Composable
private fun GridShelfItem(
    item: YTItem,
    itemWidth: Dp,
    isWide: Boolean,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    Box(Modifier.width(itemWidth).clipToBounds()) {
        val enabled = !item.isUnavailable && isItemEnabled(item)
        YTListItem(
            item = item,
            onClick = { onItemClick(item) },
            onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
            onShowMenu = onItemLongClick?.let { handler -> { handler(item) } },
            contentPadding = PaddingValues(0.dp),
            onArtistClick = onArtistClick.takeIf { enabled },
            onAlbumClick = onAlbumClick.takeIf { enabled },
            onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
            isCurrent = playback.isCurrent,
            isPlaying = playback.isPlaying,
            enabled = enabled,
            clickableMetadata = isWide && !LocalIsTv.current,
        )
    }
}

@Composable
private fun HomeSpeedDialShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onShowSpeedDialMenu: ((YTItem) -> Unit)?,
    onShowSpeedDialSecondaryMenu: ((YTItem) -> Unit)?,
    onShowSurpriseMenu: (() -> Unit)? = null,
    onShowSurpriseSecondaryMenu: (() -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isLandscape: Boolean = false,
    speedDialSurpriseAtEndOfFirstPage: Boolean = false,
    isWide: Boolean = false,
    contentWidth: Dp? = null,
) {
    val horizontalPadding = if (isWide) 24.dp else 16.dp
    val gridState = rememberLazyGridState()
    DesktopHorizontalScrollControls(gridState) {
        SpeedDialGrid(
            items = shelf.items,
            pinnedIds = shelf.speedDialPinnedIds ?: emptyList(),
            surprisePinned = shelf.speedDialSurprisePinned ?: false,
            onItemClick = onItemClick,
            onShowSpeedDialMenu = onShowSpeedDialMenu,
            onShowSpeedDialSecondaryMenu = onShowSpeedDialSecondaryMenu,
            onShowSurpriseMenu = onShowSurpriseMenu,
            onShowSurpriseSecondaryMenu = onShowSurpriseSecondaryMenu,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            isItemEnabled = isItemEnabled,
            isLandscape = isLandscape,
            surpriseAtEndOfFirstPage = speedDialSurpriseAtEndOfFirstPage,
            modifier = if (isLandscape) Modifier else Modifier.padding(horizontal = horizontalPadding),
            contentPadding = if (isLandscape) PaddingValues(horizontal = horizontalPadding) else PaddingValues(0.dp),
            landscapeMaxItemSize = if (isWide) 170.dp else 136.dp,
            gridState = gridState,
            availableWidth = contentWidth?.let { (it - horizontalPadding * 2).coerceAtLeast(0.dp) },
        )
    }
}

@Composable
private fun HomeMoodsShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
) {
    val cardWidth = if (isWide) 240.dp else 185.dp
    HomeGallery(shelf, 4, cardWidth, 52.dp, 5.dp, rowSpacing = 5.dp, isWide = isWide) { index, item ->
        MoodsItem(item, index, shelf.items.size, cardWidth, isItemEnabled, onItemClick)
    }
}

@Composable
private fun HomeGallery(
    shelf: HomeShelf,
    rows: Int,
    itemWidth: Dp,
    rowHeight: Dp,
    pageSpacing: Dp,
    rowSpacing: Dp = 8.dp,
    isWide: Boolean,
    content: @Composable (Int, YTItem) -> Unit,
) {
    val pageCount = (shelf.items.size + rows - 1) / rows
    val effectiveRowHeight =
        if (Settings.shared.multilineSongTitles &&
            shelf.items.any { it is SongItem && !it.isPodcast }
        ) {
            val standardCaptionHeight = gridCaptionHeight(isWide)
            val artworkHeight = (rowHeight - standardCaptionHeight).coerceAtLeast(0.dp)
            val multilineCaptionHeight =
                with(LocalDensity.current) {
                    val titleStyle = if (isWide) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall
                    val subtitleLineHeight = if (isWide) 16.sp else 12.sp
                    titleStyle.lineHeight.toDp() * 3 + subtitleLineHeight.toDp() + 4.dp + GridCaptionSafeSpace
                }
            rowHeight.coerceAtLeast(artworkHeight + multilineCaptionHeight)
        } else {
            rowHeight
        }
    val galleryModifier =
        Modifier.fillMaxWidth().height(effectiveRowHeight * rows + rowSpacing * (rows - 1)).clipToBounds()
    val contentPadding = PaddingValues(horizontal = if (isWide) 24.dp else GridScreenPadding)
    val pageContent: @Composable (Int) -> Unit = { page ->
        Column(Modifier.width(itemWidth), verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
            repeat(rows) { row ->
                val index = page * rows + row
                shelf.items.getOrNull(index)?.let { item ->
                    Box(Modifier.fillMaxWidth().height(effectiveRowHeight).clipToBounds()) {
                        content(index, item)
                    }
                }
            }
        }
    }
    if (isDesktop) {
        val state = rememberLazyListState()
        val flingBehavior = rememberGalleryFlingBehavior()
        DesktopHorizontalScrollControls(state) {
            LazyRow(
                state = state,
                horizontalArrangement = Arrangement.spacedBy(pageSpacing),
                contentPadding = contentPadding,
                modifier = galleryModifier.carouselScroll(state, flingBehavior),
            ) {
                items(pageCount, key = { page -> shelf.items[page * rows].homeKey(shelf.key, page * rows) }) { page ->
                    pageContent(page)
                }
            }
        }
        return
    }
    val state = rememberPagerState { pageCount }
    val flingBehavior =
        rememberGalleryFlingBehavior(PagerDefaults.flingBehavior(state, pagerSnapDistance = PagerSnapDistance.atMost(pageCount)))
    HorizontalPager(
        state = state,
        pageSize = PageSize.Fixed(itemWidth),
        pageSpacing = pageSpacing,
        flingBehavior = flingBehavior,
        key = { page -> shelf.items[page * rows].homeKey(shelf.key, page * rows) },
        verticalAlignment = Alignment.Top,
        contentPadding = contentPadding,
        modifier = galleryModifier.carouselScroll(state, flingBehavior),
    ) { page ->
        pageContent(page)
    }
}

@Composable
private fun MoodsItem(
    item: YTItem,
    index: Int,
    count: Int,
    cardWidth: Dp,
    isItemEnabled: (YTItem) -> Boolean,
    onItemClick: (YTItem) -> Unit,
) {
    GenreCard(
        title = item.title,
        onClick = { if (isItemEnabled(item)) onItemClick(item) },
        shape =
            RoundedCornerShape(
                topStart = if (index == 0) 12.dp else 5.dp,
                topEnd = if (index == (count - 1) / 4 * 4) 12.dp else 5.dp,
                bottomStart = if (index == minOf(3, count - 1)) 12.dp else 5.dp,
                bottomEnd = if (index == count - 1) 12.dp else 5.dp,
            ),
        modifier = Modifier.width(cardWidth),
    )
}

private fun YTItem.homeKey(
    shelfKey: String,
    index: Int,
): String =
    when (this) {
        is SongItem -> "song_${shelfKey}_${id}_$index"
        is BrowseItem -> "browse_${shelfKey}_${id}_${params.orEmpty()}_$index"
        else -> "item_${shelfKey}_${id}_$index"
    }

@Composable
private fun HomeQuickResumeShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
) {
    val items = remember(shelf.items) { shelf.items.take(6) }
    if (items.isEmpty()) return
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowItems.forEach { item ->
                    QuickResumeTile(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                        enabled = !item.isUnavailable && isItemEnabled(item),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickResumeTile(
    item: YTItem,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val sakura = Settings.shared.sakuraThemeEnabled
    Row(
        modifier =
            modifier
                .pressBounce()
                .heightIn(min = 56.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .then(if (sakura) Modifier.border(0.75.dp, SakuraStrawberryMilk, shape) else Modifier)
                .then(if (Settings.shared.isSnowTheme) Modifier.border(0.75.dp, WinterHairline, shape) else Modifier)
                .combinedClickable(
                    enabled = enabled || onLongClick != null,
                    onClick = { if (enabled) onClick() },
                    onLongClick = onLongClick,
                ).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (item.thumbnail != null) {
                AsyncImage(
                    url = item.thumbnail,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    imageVector = MetrolistIcons.Outlined.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HomeSpotlightShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
) {
    val item = shelf.items.firstOrNull() ?: return
    val enabled = !item.isUnavailable && isItemEnabled(item)
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 24.dp else 16.dp)
                .pressBounce()
                .clip(shape)
                .then(if (Settings.shared.isSnowTheme) Modifier.border(0.75.dp, WinterHairline, shape) else Modifier)
                .snowCap(Settings.shared.isSnowTheme, 24.dp),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        enabled = enabled || onItemLongClick != null,
                        onClick = { if (enabled) onItemClick(item) },
                        onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                    ).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(if (isWide) 168.dp else 116.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (item.thumbnail != null) {
                    AsyncImage(
                        url = item.thumbnail,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (Settings.shared.sakuraThemeEnabled) {
                        Image(
                            painter = painterResource(Res.drawable.sakura_blossom),
                            contentDescription = null,
                            modifier = Modifier.size(17.dp).alpha(0.82f),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Text(
                        text = stringResource(Res.string.home_picked_for_you),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = item.title,
                    style = if (isWide) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = remember(item) { homeSpotlightSubtitle(item) }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Surface(
                    onClick = { if (enabled) onItemClick(item) },
                    enabled = enabled,
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MetrolistIcons.Default.PlayArrow,
                            contentDescription = stringResource(Res.string.play),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeVideoCarouselShelf(
    shelf: HomeShelf,
    onVideoItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    isWide: Boolean,
) {
    val state = rememberCarouselState { shelf.items.size }
    DesktopHorizontalScrollControls(state) {
        VideoShelf(
            items = shelf.items,
            showDurationBadge = true,
            onItemClick = onVideoItemClick,
            onItemLongClick = onItemLongClick,
            isWide = isWide,
            currentSongId = currentSongId,
            isPlaying = isPlaying,
            isItemEnabled = isItemEnabled,
            onArtistClick = onArtistClick,
            onAlbumClick = onAlbumClick,
            state = state,
        )
    }
}

@Composable
private fun HomeListShelf(
    shelf: HomeShelf,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onPlayAlbum: ((AlbumItem) -> Unit)? = null,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean = false,
    limit: Int? = null,
) {
    val items = if (limit != null) shelf.items.take(limit) else shelf.items
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = if (isWide) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (isWide) 8.dp else 4.dp),
    ) {
        items.forEach { item ->
            HomeListItem(
                item,
                onItemClick,
                onItemLongClick,
                onArtistClick,
                onAlbumClick,
                onPlayAlbum,
                currentSongId,
                isPlaying,
                isItemEnabled,
                isWide,
            )
        }
    }
}

@Composable
private fun HomeListItem(
    item: YTItem,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    onArtistClick: ((String) -> Unit)?,
    onAlbumClick: ((String) -> Unit)?,
    onPlayAlbum: ((AlbumItem) -> Unit)?,
    currentSongId: State<String?>,
    isPlaying: State<Boolean>,
    isItemEnabled: (YTItem) -> Boolean,
    isWide: Boolean,
) {
    val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
    val enabled = !item.isUnavailable && isItemEnabled(item)
    YTListItem(
        item = item,
        onClick = { onItemClick(item) },
        onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
        onShowMenu = onItemLongClick?.let { handler -> { handler(item) } },
        onArtistClick = onArtistClick.takeIf { enabled },
        onAlbumClick = onAlbumClick.takeIf { enabled },
        onAlbumPlay = onPlayAlbum?.let { play -> { (item as? AlbumItem)?.let(play) } },
        isCurrent = playback.isCurrent,
        isPlaying = playback.isPlaying,
        enabled = enabled,
        clickableMetadata = isWide && !LocalIsTv.current,
    )
}

internal fun homeCardSubtitle(item: YTItem): String? =
    when (item) {
        is PlaylistItem -> {
            item.subtitle
        }

        is PodcastItem -> {
            listOfNotNull(item.author, item.episodeCount).joinToString(" • ")
        }

        is EpisodeItem -> {
            listOfNotNull(
                item.author?.displayName,
                item.subtitle ?: listOfNotNull(item.publishDateText, item.viewCountText).joinToString(" • ").takeIf(String::isNotBlank),
                item.durationText ?: item.duration?.let { formatDuration(it * 1000) },
            ).distinct().joinToString(" • ")
        }

        else -> {
            null
        }
    }?.takeIf(String::isNotBlank)

private fun homeSpotlightSubtitle(item: YTItem): String? =
    when (item) {
        is SongItem -> {
            item.artists.joinToString(" • ") { it.name }.ifBlank { item.album?.name.orEmpty() }
        }

        is AlbumItem -> {
            item.artists.joinToString(" • ") { it.name }.ifBlank { item.year.orEmpty() }
        }

        is PlaylistItem -> {
            item.author ?: item.subtitle
        }

        is PodcastItem -> {
            item.author
        }

        is EpisodeItem -> {
            item.author?.name
        }

        is ArtistItem -> {
            item.subscribers ?: item.monthlyListeners
        }

        is BrowseItem -> {
            item.subtitle
        }
    }?.takeIf { it.isNotBlank() }
