@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_order_original
import com.metrolist.shared.generated.resources.search_no_results
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.PlaylistSongSort
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.filterForPlaylistSearch
import com.metrolist.shared.model.sortedForPlaylist
import com.metrolist.shared.state.SongMetadataState
import com.metrolist.shared.ui.components.AlbumHeader
import com.metrolist.shared.ui.components.CollectionHeaderHorizontalPadding
import com.metrolist.shared.ui.components.CollectionHeaderNavigation
import com.metrolist.shared.ui.components.InlineSearchRow
import com.metrolist.shared.ui.components.LazyListScrollbar
import com.metrolist.shared.ui.components.OtherVersionItem
import com.metrolist.shared.ui.components.PlaylistOrderControls
import com.metrolist.shared.ui.components.SongListItem
import com.metrolist.shared.ui.components.mediumCollectionArtworkSize
import com.metrolist.shared.ui.components.rememberItemPlayback
import com.metrolist.shared.ui.menu.onSecondaryClick
import com.metrolist.shared.ui.navigation.AdaptivePanes
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.rememberHingeSplitState
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.utils.DragScrollableColumn
import com.metrolist.shared.ui.utils.carouselScroll
import com.metrolist.shared.ui.utils.forLazyRow
import com.metrolist.shared.ui.utils.pressBounce
import com.metrolist.shared.ui.utils.rememberGalleryFlingBehavior
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import com.metrolist.shared.utils.isDesktop
import org.jetbrains.compose.resources.stringResource

private val AlbumSortOptions =
    setOf(
        PlaylistSongSort.ORIGINAL,
        PlaylistSongSort.TITLE,
        PlaylistSongSort.ARTIST,
        PlaylistSongSort.DURATION,
        PlaylistSongSort.LISTENING_TIME,
    )

data class AlbumContentText(
    val play: String,
    val shuffle: String,
    val songs: String,
    val otherVersions: String,
    val showMore: String,
    val showLess: String,
)

@Composable
fun AlbumContent(
    album: AlbumItem,
    songs: List<SongItem>,
    text: AlbumContentText,
    paginationContent: (@Composable () -> Unit)? = null,
    onPlayAll: (List<SongItem>) -> Unit,
    onShuffle: (List<SongItem>) -> Unit,
    onMoreOptions: (() -> Unit)? = null,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    onArtistClick: (String) -> Unit,
    onTrackClick: (SongItem, List<SongItem>, Int) -> Unit,
    onTrackMenuClick: (SongItem) -> Unit,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    selectionBottomPadding: Dp = contentPadding.calculateBottomPadding(),
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    downloadedSongIds: Set<String> = emptySet(),
    description: String? = null,
    otherVersions: List<AlbumItem> = emptyList(),
    onAlbumClick: (String) -> Unit = {},
    onAlbumArtworkClick: ((String, String) -> Unit)? = null,
    header: @Composable (() -> Unit)? = null,
    trackContainer: @Composable (SongItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchAvailable: Boolean = true,
    sortAvailable: Boolean = true,
    onTrackLongClick: ((SongItem, List<SongItem>) -> Unit)? = null,
    selectionActive: Boolean = false,
    selectionControls: @Composable (() -> Unit)? = null,
    trackTrailingContent: @Composable ((SongItem, Int) -> Unit)? = null,
    isTrackSelected: (SongItem) -> Boolean = { false },
) {
    val currentSongIdState = rememberUpdatedState(currentSongId)
    val isPlayingState = rememberUpdatedState(isPlaying)
    var sort by remember(album.id) { mutableStateOf(PlaylistSongSort.ORIGINAL) }
    var sortDirection by remember(album.id) { mutableStateOf(SortDirection.ASCENDING) }
    var isSearchOpen by remember(album.id, searchAvailable) {
        mutableStateOf(searchAvailable && searchQuery.isNotBlank())
    }
    var internalSearchQuery by remember(album.id) { mutableStateOf("") }
    val effectiveQuery =
        if (searchAvailable) {
            onSearchQueryChange?.let { searchQuery } ?: internalSearchQuery
        } else {
            ""
        }
    val searchListState = rememberLazyListState()
    val activeListState = if (effectiveQuery.isBlank()) listState else searchListState
    val updateQuery: (String) -> Unit = { newQuery ->
        if (onSearchQueryChange != null) {
            onSearchQueryChange(newQuery)
        } else {
            internalSearchQuery = newQuery
        }
    }
    val toggleSearch: () -> Unit = {
        isSearchOpen = !isSearchOpen
        if (!isSearchOpen) {
            updateQuery("")
        }
    }
    NavigationBackHandler(enabled = isSearchOpen, onBack = toggleSearch)
    val playbackValues = SongMetadataState.playbackValues(sort.takeIf { sortAvailable })
    val resolvedSongs =
        remember(songs, sortAvailable, sort, sortDirection, playbackValues) {
            when {
                playbackValues == null -> null
                sortAvailable -> songs.sortedForPlaylist(sort, sortDirection, playbackValues = playbackValues)
                else -> songs
            }
        }
    val order =
        rememberSongOrder(album.id, songs, resolvedSongs, sort.takeIf { sortAvailable }, sortDirection, effectiveQuery, selectionActive)
    val sortedSongs = order.songs ?: songs
    val songMetadataRevision by SongMetadataState.revision.collectAsState()
    val originalIndices =
        remember(songs) {
            buildMap(songs.size) {
                songs.forEachIndexed { index, song ->
                    if (song.id !in this) put(song.id, index)
                }
            }
        }

    fun trackIndex(
        song: SongItem,
        fallback: Int,
    ): Int = song.trackNumber?.takeIf { it > 0 }?.minus(1) ?: originalIndices[song.id] ?: fallback

    val displayedSongs =
        remember(sortedSongs, effectiveQuery, songMetadataRevision) {
            sortedSongs.filterForPlaylistSearch(effectiveQuery)
        }

    fun clickTrack(index: Int) = order.clickTrack(displayedSongs, index, selectionActive, onTrackClick)

    fun playDisplayed(play: (List<SongItem>) -> Unit) {
        order.whenReady { queue ->
            val matches = if (queue === sortedSongs) displayedSongs else queue.filterForPlaylistSearch(effectiveQuery)
            if (matches.isNotEmpty()) play(matches)
        }
    }

    val orderText =
        playlistOrderControlsText().let { base ->
            base.copy(
                sortLabels =
                    base.sortLabels.filterKeys { it in AlbumSortOptions } +
                        (PlaylistSongSort.ORIGINAL to stringResource(Res.string.album_order_original)),
            )
        }

    val showPlayback = displayedSongs.isNotEmpty()
    var titleBottom by remember(album.id) { mutableFloatStateOf(Float.POSITIVE_INFINITY) }
    var listTop by remember { mutableFloatStateOf(0f) }
    val headerIndex = if (header != null) 1 else 0
    val showCollapsedTitle by remember(album.id, activeListState, headerIndex) {
        derivedStateOf { activeListState.firstVisibleItemIndex > headerIndex || titleBottom <= listTop }
    }

    Box(modifier.fillMaxSize()) {
        // The header row shows its own title, so the top bar hides the collapsed one beside it.
        // Null until the content is measured, so the first frame of a two-pane layout cannot show the collapsed title.
        var twoPane by remember { mutableStateOf<Boolean?>(null) }
        val hingeSplit = rememberHingeSplitState()
        CollectionHeaderNavigation(
            if (isSearchOpen) toggleSearch else onBackClick,
            onMoreOptions,
            title = {
                Box(Modifier.fillMaxWidth()) {
                    AnimatedVisibility(
                        visible =
                            twoPane == false && showCollapsedTitle && !isSearchOpen &&
                                !selectionActive,
                        enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                    ) {
                        Text(
                            text = album.title,
                            modifier = Modifier.padding(start = 64.dp, end = if (onMoreOptions != null) 64.dp else 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            selectionControls = selectionControls.takeIf { selectionActive },
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().then(hingeSplit.modifier), contentAlignment = Alignment.TopCenter) {
                val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.EXPANDED || hingeSplit.splitsPanes
                SideEffect { twoPane = isWide }
                val isMedium = maxWidth.widthBreakpoint == AdaptiveWidthBreakpoint.MEDIUM
                LaunchedEffect(effectiveQuery.isNotBlank(), isWide) {
                    if (effectiveQuery.isNotBlank() && !isWide) {
                        searchListState.animateScrollToItem(listOfNotNull(header).size + 1)
                    }
                }
                LaunchedEffect(isSearchOpen, activeListState, isWide, displayedSongs.size) {
                    if (isSearchOpen && !isWide) {
                        activeListState.animateScrollToItem(listOfNotNull(header).size + 1)
                    }
                }
                val mediumArtworkSize =
                    if (isDesktop && isMedium) {
                        mediumCollectionArtworkSize(
                            maxWidth,
                            maxHeight - contentPadding.calculateTopPadding() - contentPadding.calculateBottomPadding(),
                        )
                    } else {
                        176.dp
                    }
                val playbackActions: @Composable (() -> Unit)? =
                    if (showPlayback || onFavorite != null || onMoreOptions != null) {
                        {
                            EditorialActionBar(
                                onPlayAll = { playDisplayed(onPlayAll) },
                                onShuffle = { playDisplayed(onShuffle) },
                                playLabel = text.play,
                                shuffleLabel = text.shuffle,
                                showPlayback = showPlayback,
                                isFavorite = isFavorite,
                                onFavorite = onFavorite,
                                onMoreOptions = onMoreOptions,
                            )
                        }
                    } else {
                        null
                    }

                if (isWide) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(top = contentPadding.calculateTopPadding()),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        AdaptivePanes(
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .widthIn(max = ContentMaxWidth)
                                    .fillMaxWidth()
                                    .padding(end = 24.dp),
                            firstPaneWidth = 384.dp,
                            spacing = 0.dp,
                            firstPane = {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 24.dp)
                                            .verticalScrollWithDrag(rememberScrollState()),
                                    horizontalAlignment = Alignment.Start,
                                ) {
                                    if (header != null) {
                                        header()
                                    }

                                    AlbumHeader(
                                        modifier = Modifier.onSecondaryClick(onMoreOptions),
                                        album = album,
                                        songs = songs,
                                        isWide = true,
                                        onArtistClick = onArtistClick,
                                        description = description,
                                        showMoreLabel = text.showMore,
                                        showLessLabel = text.showLess,
                                        actions = playbackActions,
                                    )
                                    Spacer(Modifier.height(contentPadding.calculateBottomPadding()))
                                }
                            },
                            secondPane = {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    if (sortAvailable || searchAvailable) {
                                        InlineSearchRow(
                                            isSearchOpen = isSearchOpen,
                                            query = effectiveQuery,
                                            onQueryChange = updateQuery,
                                            onClose = toggleSearch,
                                            onSearchToggle = toggleSearch.takeIf { searchAvailable },
                                        ) {
                                            if (sortAvailable) {
                                                PlaylistOrderControls(
                                                    text = orderText,
                                                    sort = sort,
                                                    sortDirection = sortDirection,
                                                    reorderMode = false,
                                                    canReorder = false,
                                                    onSortChange = { sort = it },
                                                    onSortDirectionChange = { sortDirection = it },
                                                    onReorderModeChange = {},
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                    ) {
                                        DragScrollableColumn(
                                            state = activeListState,
                                            modifier = Modifier.fillMaxSize().padding(end = 16.dp),
                                            contentPadding =
                                                PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
                                        ) {
                                            if (displayedSongs.isEmpty() && effectiveQuery.isNotBlank()) {
                                                item(key = "search_no_results") {
                                                    Box(
                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = stringResource(Res.string.search_no_results),
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                }
                                            } else {
                                                itemsIndexed(displayedSongs, key = {
                                                    index,
                                                    song,
                                                    ->
                                                    "${song.id}_$index"
                                                }, contentType = { _, _ -> "song" }) { index, song ->
                                                    val playback by rememberItemPlayback(song.id, currentSongIdState, isPlayingState)
                                                    trackContainer(song) {
                                                        EditorialTrackRow(
                                                            isSelected = isTrackSelected(song),
                                                            isCurrent = playback.isCurrent,
                                                        ) {
                                                            SongListItem(
                                                                song = song,
                                                                index = trackIndex(song, index),
                                                                isCurrent = playback.isCurrent,
                                                                isPlaying = playback.isPlaying,
                                                                isDownloaded = song.id in downloadedSongIds,
                                                                onClick = { clickTrack(index) },
                                                                onShowMenu = { onTrackMenuClick(song) },
                                                                onArtistClick = onArtistClick,
                                                                onLongClick = onTrackLongClick?.let { { it(song, displayedSongs) } },
                                                                trailingContent = trackTrailingContent?.let { { it(song, index) } },
                                                                showThumbnail = false,
                                                                showAlbum = false,
                                                                clickableMetadata = isDesktop,
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            if (paginationContent != null) {
                                                item(key = "pagination") { paginationContent() }
                                            }
                                            if (otherVersions.isNotEmpty() && effectiveQuery.isBlank()) {
                                                item(key = "other_versions_title") {
                                                    Text(
                                                        text = text.otherVersions,
                                                        style = MaterialTheme.typography.titleLargeEmphasized,
                                                        modifier = Modifier.padding(16.dp),
                                                    )
                                                }

                                                item(key = "other_versions_list") {
                                                    val otherRowState = rememberLazyListState()
                                                    val otherRowFling = rememberGalleryFlingBehavior()
                                                    LazyRow(
                                                        state = otherRowState,
                                                        flingBehavior = otherRowFling.forLazyRow(),
                                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                                        modifier = Modifier.fillMaxWidth().carouselScroll(otherRowState, otherRowFling),
                                                    ) {
                                                        items(otherVersions, key = { it.id }, contentType = { "album" }) { other ->
                                                            OtherVersionItem(
                                                                album = other,
                                                                sourceAlbumId = album.id,
                                                                onClick = { token ->
                                                                    onAlbumArtworkClick?.invoke(other.id, token) ?: onAlbumClick(other.id)
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        LazyListScrollbar(
                                            state = activeListState,
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                        )
                                    }
                                }
                            },
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        DragScrollableColumn(
                            state = activeListState,
                            modifier = Modifier.fillMaxSize().onGloballyPositioned { listTop = it.positionInWindow().y },
                            contentPadding = contentPadding,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val headerPadding = CollectionHeaderHorizontalPadding
                            val controlsModifier =
                                Modifier.padding(
                                    start = headerPadding,
                                    end = headerPadding,
                                )
                            val itemModifier =
                                Modifier
                                    .widthIn(max = ContentMaxWidth)
                                    .fillMaxWidth()

                            if (header != null) {
                                item(key = "custom_header") {
                                    Box(itemModifier) {
                                        header()
                                    }
                                }
                            }

                            item(key = "header") {
                                Box(
                                    itemModifier
                                        .editorialScrim(
                                            color = MaterialTheme.colorScheme.primary,
                                            topBleed = if (header == null) contentPadding.calculateTopPadding() else 0.dp,
                                        ).padding(bottom = 12.dp),
                                ) {
                                    AlbumHeader(
                                        modifier = Modifier.onSecondaryClick(onMoreOptions),
                                        titleModifier =
                                            Modifier.onGloballyPositioned {
                                                titleBottom = it.positionInWindow().y + it.size.height
                                            },
                                        album = album,
                                        songs = songs,
                                        isWide = false,
                                        onArtistClick = onArtistClick,
                                        description = description,
                                        showMoreLabel = text.showMore,
                                        showLessLabel = text.showLess,
                                        isMedium = isMedium,
                                        mediumArtworkSize = mediumArtworkSize,
                                        actions = playbackActions,
                                    )
                                }
                            }

                            if (sortAvailable || searchAvailable) {
                                item(key = "order_controls") {
                                    Box(itemModifier.then(controlsModifier)) {
                                        InlineSearchRow(
                                            isSearchOpen = isSearchOpen,
                                            query = effectiveQuery,
                                            onQueryChange = updateQuery,
                                            onClose = toggleSearch,
                                            onSearchToggle = toggleSearch.takeIf { searchAvailable },
                                        ) {
                                            if (sortAvailable) {
                                                PlaylistOrderControls(
                                                    text = orderText,
                                                    sort = sort,
                                                    sortDirection = sortDirection,
                                                    reorderMode = false,
                                                    canReorder = false,
                                                    onSortChange = { sort = it },
                                                    onSortDirectionChange = { sortDirection = it },
                                                    onReorderModeChange = {},
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (displayedSongs.isEmpty() && effectiveQuery.isNotBlank()) {
                                item(key = "search_no_results") {
                                    Box(
                                        modifier = itemModifier.padding(vertical = 32.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.search_no_results),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                itemsIndexed(displayedSongs, key = {
                                    index,
                                    song,
                                    ->
                                    "${song.id}_$index"
                                }, contentType = { _, _ -> "song" }) { index, song ->
                                    val playback by rememberItemPlayback(song.id, currentSongIdState, isPlayingState)
                                    trackContainer(song) {
                                        EditorialTrackRow(
                                            modifier = itemModifier.padding(horizontal = CollectionHeaderHorizontalPadding),
                                            isCurrent = playback.isCurrent,
                                        ) {
                                            SongListItem(
                                                song = song,
                                                index = trackIndex(song, index),
                                                isCurrent = playback.isCurrent,
                                                isPlaying = playback.isPlaying,
                                                isDownloaded = song.id in downloadedSongIds,
                                                onClick = { clickTrack(index) },
                                                onShowMenu = { onTrackMenuClick(song) },
                                                onArtistClick = onArtistClick,
                                                onLongClick = onTrackLongClick?.let { { it(song, displayedSongs) } },
                                                trailingContent = trackTrailingContent?.let { { it(song, index) } },
                                                showThumbnail = false,
                                                showAlbum = false,
                                                clickableMetadata = isDesktop,
                                            )
                                        }
                                    }
                                }
                            }

                            if (paginationContent != null) {
                                item(key = "pagination") { paginationContent() }
                            }
                            if (otherVersions.isNotEmpty() && effectiveQuery.isBlank()) {
                                item(key = "other_versions_title") {
                                    Box(itemModifier) {
                                        Text(
                                            text = text.otherVersions,
                                            style = MaterialTheme.typography.titleLargeEmphasized,
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    }
                                }

                                item(key = "other_versions_list") {
                                    Box(itemModifier) {
                                        val otherRowState = rememberLazyListState()
                                        val otherRowFling = rememberGalleryFlingBehavior()
                                        LazyRow(
                                            state = otherRowState,
                                            flingBehavior = otherRowFling.forLazyRow(),
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            modifier = Modifier.fillMaxWidth().carouselScroll(otherRowState, otherRowFling),
                                        ) {
                                            items(otherVersions, key = { it.id }, contentType = { "album" }) { other ->
                                                OtherVersionItem(
                                                    album = other,
                                                    sourceAlbumId = album.id,
                                                    onClick = { token ->
                                                        onAlbumArtworkClick?.invoke(other.id, token) ?: onAlbumClick(other.id)
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                // Keep the search row at the top even when results do not fill the viewport.
                                Spacer(if (isSearchOpen) Modifier.fillParentMaxHeight() else Modifier.height(EditorialBottomSpace))
                            }
                        }
                        LazyListScrollbar(
                            state = activeListState,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(contentPadding),
                        )
                    }
                }
            }
        }
    }
}

internal val EditorialBottomSpace = 96.dp

/** Soft tonal wash behind the hero. [topBleed] lets it run up under the transparent top bar. */
internal fun Modifier.editorialScrim(
    color: Color,
    topBleed: Dp,
): Modifier =
    drawBehind {
        val bleed = topBleed.toPx()
        drawRect(
            brush =
                Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.06f), Color.Transparent),
                    startY = -bleed,
                    endY = size.height,
                ),
            topLeft = Offset(0f, -bleed),
            size = Size(size.width, size.height + bleed),
        )
    }

@Composable
internal fun EditorialActionBar(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    onMoreOptions: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showPlayback) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EditorialPlayButton(
                    label = playLabel,
                    icon = EditorialPlayIcon,
                    container = colors.primary,
                    content = colors.onPrimary,
                    onClick = onPlayAll,
                    modifier = Modifier.weight(1f),
                )
                EditorialPlayButton(
                    label = shuffleLabel,
                    icon = EditorialShuffleIcon,
                    container = colors.onSurface.copy(alpha = 0.08f),
                    content = colors.primary,
                    onClick = onShuffle,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (onFavorite != null || onMoreOptions != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                if (onFavorite != null) {
                    EditorialCircleButton(
                        icon = if (isFavorite) EditorialHeartFilledIcon else EditorialHeartIcon,
                        description = if (isFavorite) "Remove from library" else "Save to library",
                        tint = if (isFavorite) colors.primary else colors.onSurface,
                        onClick = onFavorite,
                    )
                }
                if (onMoreOptions != null) {
                    EditorialCircleButton(
                        icon = EditorialMoreIcon,
                        description = "More options",
                        tint = colors.onSurface,
                        onClick = onMoreOptions,
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorialPlayButton(
    label: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.pressBounce().height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EditorialCircleButton(
    icon: ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier =
            Modifier
                .pressBounce()
                .size(44.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape),
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(22.dp), tint = tint)
    }
}

@Composable
internal fun EditorialTrackRow(
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    isSelected: Boolean = false,
    elevated: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // A dragged row needs an opaque base so the rows under it do not show through.
    val base = if (elevated) colors.surfaceContainer else Color.Transparent
    val fill =
        when {
            isSelected -> colors.secondaryContainer
            isCurrent -> colors.primary.copy(alpha = 0.12f).compositeOver(base)
            else -> base
        }
    Box(
        modifier
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(fill),
    ) {
        content()
    }
}

private fun editorialIcon(
    name: String,
    path: String,
): ImageVector =
    ImageVector
        .Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = PathParser().parsePathString(path).toNodes(),
            fill = SolidColor(Color.Black),
        ).build()

private val EditorialPlayIcon: ImageVector by lazy {
    editorialIcon("EditorialPlayIcon", "M8,5v14l11,-7z")
}

private val EditorialShuffleIcon: ImageVector by lazy {
    editorialIcon("EditorialShuffleIcon", "M10.59,9.17L5.41,4 4,5.41l5.17,5.17 1.42,-1.41zM14.5,4l2.04,2.04L4,18.59 5.41,20 17.96,7.46 20,9.5V4h-5.5zM14.83,13.41l-1.41,1.41 3.13,3.13L14.5,20H20v-5.5l-2.04,2.04 -3.13,-3.13z")
}

private val EditorialHeartFilledIcon: ImageVector by lazy {
    editorialIcon("EditorialHeartFilledIcon", "M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z")
}

private val EditorialHeartIcon: ImageVector by lazy {
    editorialIcon("EditorialHeartIcon", "M16.5,3c-1.74,0 -3.41,0.81 -4.5,2.09C10.91,3.81 9.24,3 7.5,3 4.42,3 2,5.42 2,8.5c0,3.78 3.4,6.86 8.55,11.54L12,21.35l1.45,-1.32C18.6,15.36 22,12.28 22,8.5 22,5.42 19.58,3 16.5,3zM12.1,18.55l-0.1,0.1 -0.1,-0.1C7.14,14.24 4,11.39 4,8.5 4,6.5 5.5,5 7.5,5c1.54,0 3.04,0.99 3.57,2.36h1.87C13.46,5.99 14.96,5 16.5,5c2,0 3.5,1.5 3.5,3.5 0,2.89 -3.14,5.74 -7.9,10.05z")
}

private val EditorialMoreIcon: ImageVector by lazy {
    editorialIcon("EditorialMoreIcon", "M6,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM18,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z")
}
