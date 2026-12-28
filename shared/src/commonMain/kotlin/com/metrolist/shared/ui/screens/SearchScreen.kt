/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.screens

import androidx.compose.ui.layout.onGloballyPositioned
import com.metrolist.shared.ui.theme.SakuraTextBurstState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.SakuraBurstOverlay
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onInterceptKeyBeforeSoftKeyboard
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.clearing_search_history
import com.metrolist.shared.generated.resources.clearing_search_history_progress
import com.metrolist.shared.generated.resources.remove_recent_search_action
import com.metrolist.shared.generated.resources.search_category_charts
import com.metrolist.shared.generated.resources.search_category_chill
import com.metrolist.shared.generated.resources.search_category_focus
import com.metrolist.shared.generated.resources.search_category_music
import com.metrolist.shared.generated.resources.search_category_music_videos
import com.metrolist.shared.generated.resources.search_category_podcasts
import com.metrolist.shared.generated.resources.search_category_trending
import com.metrolist.shared.generated.resources.search_category_workout
import com.metrolist.shared.generated.resources.search_explore_categories
import com.metrolist.shared.generated.resources.search_explore_title
import com.metrolist.shared.generated.resources.search_quick_picks
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.DropdownMenu
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.ContentMaxWidth
import com.metrolist.shared.ui.navigation.widthBreakpoint
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.viewmodels.SearchViewModel
import org.jetbrains.compose.resources.stringResource

data class SearchScreenText(
    val contentText: SearchContentText,
    val searchPlaceholder: String,
    val back: String,
    val clear: String,
    val microphoneContentDescription: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SearchViewModel.SearchUiState,
    text: SearchScreenText,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onBack: () -> Unit,
    onItemClick: (YTItem) -> Unit,
    onVideoItemClick: (YTItem) -> Unit = onItemClick,
    onItemLongClick: (YTItem) -> Unit,
    onSongSave: (SongItem) -> Unit,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemInsert: (String) -> Unit,
    onClearHistory: () -> Unit,
    onFilterSelected: (SearchFilter?) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onRemoveHistoryItem: (String) -> Unit = {},
    onRemoveRecentItem: (YTItem) -> Unit = {},
    onClearRecentItems: () -> Unit = {},
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onShuffleClick: (YTItem) -> Unit = {},
    onMixClick: (YTItem) -> Unit = {},
    itemContainer: @Composable (YTItem, @Composable () -> Unit) -> Unit = { _, content -> content() },
    onMicrophoneClick: (() -> Unit)? = null,
    focusRequester: FocusRequester = remember { FocusRequester() },
    showSearchBar: Boolean = true,
    searchBarEndPadding: Dp = 0.dp,
    onAlbumPlay: ((AlbumItem) -> Unit)? = null,
) {
    val query = uiState.query
    val isQuerySubmitted = uiState.isQuerySubmitted
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    fun dismissKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWide = maxWidth.widthBreakpoint >= AdaptiveWidthBreakpoint.MEDIUM

            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (showSearchBar) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(end = searchBarEndPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(modifier = if (isWide) Modifier.widthIn(max = ContentMaxWidth).fillMaxWidth() else Modifier.fillMaxWidth()) {
                            SearchBar(
                                query = query,
                                onQueryChange = onQueryChange,
                                onSearch = onSearch,
                                onClear = { onQueryChange("") },
                                onBack = onBack,
                                onMicrophoneClick = onMicrophoneClick,
                                microphoneContentDescription = text.microphoneContentDescription,
                                isQuerySubmitted = isQuerySubmitted,
                                focusRequester = focusRequester,
                                placeholder = text.searchPlaceholder,
                                backLabel = text.back,
                                clearLabel = text.clear,
                            )
                        }
                    }
                }

                SearchContent(
                    uiState = uiState,
                    text = text.contentText,
                    onItemClick = {
                        dismissKeyboard()
                        onItemClick(it)
                    },
                    onVideoItemClick = {
                        dismissKeyboard()
                        onVideoItemClick(it)
                    },
                    onItemLongClick = onItemLongClick,
                    onSongSave = onSongSave,
                    onHistoryItemClick = {
                        dismissKeyboard()
                        onHistoryItemClick(it)
                    },
                    onHistoryItemInsert = onHistoryItemInsert,
                    onClearHistory = onClearHistory,
                    onFilterSelected = onFilterSelected,
                    onExploreCategoryClick = { categoryQuery, categoryFilter ->
                        dismissKeyboard()
                        onQueryChange(categoryQuery)
                        onSearch(categoryQuery)
                        if (categoryFilter != null) onFilterSelected(categoryFilter)
                    },
                    onLoadMore = onLoadMore,
                    onRetryLoadMore = onRetryLoadMore,
                    onRemoveHistoryItem = onRemoveHistoryItem,
                    onRemoveRecentItem = onRemoveRecentItem,
                    onClearRecentItems = onClearRecentItems,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    onArtistClick = onArtistClick,
                    onAlbumClick = onAlbumClick,
                    onShuffleClick = onShuffleClick,
                    onMixClick = onMixClick,
                    itemContainer = itemContainer,
                    contentPadding = contentPadding,
                    modifier = Modifier.weight(1f),
                    onAlbumPlay = onAlbumPlay,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    onMicrophoneClick: (() -> Unit)?,
    microphoneContentDescription: String,
    isQuerySubmitted: Boolean,
    focusRequester: FocusRequester,
    placeholder: String,
    backLabel: String,
    clearLabel: String,
    modifier: Modifier = Modifier,
    history: List<String> = emptyList(),
    onHistoryItemClick: (String) -> Unit = {},
    onRemoveHistoryItem: (String) -> Unit = {},
) {
    val isTv = LocalIsTv.current
    val textFieldState = rememberTextFieldState(initialText = query)
    val searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded)
    val currentQuery by rememberUpdatedState(query)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }
    var tvKeyboardRequested by remember { mutableStateOf(false) }
    val submitSearch: (String) -> Unit = {
        onSearch(it)
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    val textBurst = remember { SakuraTextBurstState() }
    LaunchedEffect(textFieldState) {
        var previousLength = textFieldState.text.length
        snapshotFlow { textFieldState.text.toString() }.collect { text ->
            // Programmatic syncs equal the query, so only real deletions burst.
            if (text != currentQuery && text.length < previousLength) textBurst.burstAt(textFieldState.selection.start)
            previousLength = text.length
            if (text != currentQuery) onQueryChange(text)
        }
    }

    BoxWithConstraints(
        modifier =
            modifier
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .onGloballyPositioned { textBurst.host = it },
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth > 480.dp

        if (false) { // HP juga memakai BasicTextField di cabang else agar animasi ketik jalan
            val searchBarColors =
                SearchBarDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            Surface(
                shape = SearchBarDefaults.inputFieldShape,
                content = {
                    SearchBarDefaults.InputField(
                        textFieldState = textFieldState,
                        searchBarState = searchBarState,
                        onSearch = submitSearch,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        placeholder = { Text(text = placeholder, maxLines = 1, overflow = TextOverflow.Clip) },
                        leadingIcon = {
                            if (isQuerySubmitted) {
                                IconButton(onClick = onBack, modifier = Modifier.size(48.dp), shapes = IconButtonDefaults.shapes()) {
                                    Icon(
                                        imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = backLabel,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = MetrolistIcons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = onClear, modifier = Modifier.size(48.dp), shapes = IconButtonDefaults.shapes()) {
                                    Icon(imageVector = MetrolistIcons.Default.Clear, contentDescription = clearLabel)
                                }
                            } else if (onMicrophoneClick != null) {
                                IconButton(
                                    onClick = onMicrophoneClick,
                                    modifier = Modifier.size(48.dp),
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        imageVector = MetrolistIcons.Rounded.Mic,
                                        contentDescription = microphoneContentDescription,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        },
                        colors = searchBarColors.inputFieldColors,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                color = searchBarColors.containerColor,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            )
        } else {
            val barHeight = if (isTv) 48.dp else 40.dp
            val iconSize = 18.dp
            val fontSize = 14.sp
            val typingState =
                com.metrolist.shared.ui.components.rememberTypingAnimation(
                    text = query,
                    selection = textFieldState.selection,
                )
            val baseTextStyle =
                MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = fontSize,
                )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isQuerySubmitted) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(barHeight).tvFocusHighlight(CircleShape, scale = 1f),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = backLabel,
                                modifier = Modifier.size(iconSize),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = MetrolistIcons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(iconSize),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    BasicTextField(
                        state = textFieldState,
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(barHeight)
                                .focusRequester(focusRequester)
                                .tvFocusHighlight(scale = 1f)
                                .onFocusChanged {
                                    isFocused = it.isFocused
                                    if (!it.isFocused) tvKeyboardRequested = false
                                }.onInterceptKeyBeforeSoftKeyboard { event ->
                                    if (isTv && tvKeyboardRequested && event.key == Key.Back) {
                                        if (event.type == KeyEventType.KeyUp) {
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            tvKeyboardRequested = false
                                        }
                                        true
                                    } else {
                                        false
                                    }
                                }.onPreviewKeyEvent { event ->
                                    if (isTv && (event.key == Key.DirectionCenter || event.key == Key.Enter)) {
                                        if (event.type == KeyEventType.KeyUp) {
                                            tvKeyboardRequested = true
                                            keyboardController?.show()
                                        }
                                        true
                                    } else if (isTv) {
                                        val direction =
                                            when (event.key) {
                                                Key.DirectionLeft -> FocusDirection.Left
                                                Key.DirectionRight -> FocusDirection.Right
                                                Key.DirectionUp -> FocusDirection.Up
                                                Key.DirectionDown -> FocusDirection.Down
                                                else -> null
                                            }
                                        if (direction != null) {
                                            if (event.type == KeyEventType.KeyDown) focusManager.moveFocus(direction)
                                            true
                                        } else {
                                            false
                                        }
                                    } else {
                                        false
                                    }
                                },
                        keyboardOptions = KeyboardOptions(showKeyboardOnFocus = !isTv || tvKeyboardRequested),
                        textStyle =
                            if (false) {
                                baseTextStyle
                            } else {
                                com.metrolist.shared.ui.components.typingAnimatedTextStyle(
                                baseTextStyle,
                                typingState,
                            )
                            },
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        scrollState = textBurst.scrollState,
                        onTextLayout = { textBurst.textLayout = it },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        onKeyboardAction = { submitSearch(textFieldState.text.toString()) },
                        decorator = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = fontSize),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    )
                                }
                                if (true) {
                                    com.metrolist.shared.ui.components.AnimatedTypingText(
                                        textStyle = baseTextStyle,
                                        state = typingState,
                                    )
                                }
                                Box(Modifier.onGloballyPositioned { textBurst.text = it }, propagateMinConstraints = true) {
                                    innerTextField()
                                }
                            }
                        },
                    )

                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                textBurst.burstAt(textFieldState.text.length)
                                onClear()
                            },
                            modifier = Modifier.size(barHeight).tvFocusHighlight(CircleShape, scale = 1f),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Default.Clear,
                                contentDescription = clearLabel,
                                modifier = Modifier.size(iconSize),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else if (onMicrophoneClick != null) {
                        IconButton(
                            onClick = onMicrophoneClick,
                            modifier = Modifier.size(barHeight).tvFocusHighlight(CircleShape, scale = 1f),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Rounded.Mic,
                                contentDescription = microphoneContentDescription,
                                modifier = Modifier.size(iconSize),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        DropdownMenu(
            expanded = !isTv && isFocused && history.isNotEmpty() && query.isEmpty(),
            onDismissRequest = { isFocused = false },
            offset = DpOffset(0.dp, 4.dp),
            modifier =
                Modifier
                    .width(maxWidth)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                history.forEach { historyItem ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onHistoryItemClick(historyItem)
                                    isFocused = false
                                }.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.History,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = historyItem,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = { onRemoveHistoryItem(historyItem) },
                            modifier = Modifier.size(48.dp),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                MetrolistIcons.Default.Close,
                                contentDescription = stringResource(Res.string.remove_recent_search_action),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        }

        SakuraBurstOverlay(textBurst.bursts, Modifier.matchParentSize())
    }
}

private data class ExploreCategory(
    val title: String,
    val query: String,
    val filter: SearchFilter?,
    val icon: ImageVector,
    val accent: Color,
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun SearchExploreSection(
    text: SearchContentText,
    searchHistory: List<String>,
    searchHistoryRemovalCount: Int?,
    onHistoryItemClick: (String) -> Unit,
    onHistoryItemRemove: (String) -> Unit,
    onClearHistoryRequest: () -> Unit,
    onCategoryClick: (String, SearchFilter?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val categories =
        listOf(
            ExploreCategory(
                title = stringResource(Res.string.search_category_music),
                query = "music",
                filter = SearchFilter.SONG,
                icon = MetrolistIcons.Default.MusicNote,
                accent = scheme.primary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_music_videos),
                query = "music videos",
                filter = SearchFilter.VIDEO,
                icon = MetrolistIcons.Default.Movie,
                accent = scheme.tertiary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_podcasts),
                query = "podcasts",
                filter = SearchFilter.PODCAST,
                icon = MetrolistIcons.Default.Podcasts,
                accent = scheme.secondary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_charts),
                query = "charts",
                filter = SearchFilter.SONG,
                icon = MetrolistIcons.Default.BarChart,
                accent = scheme.primary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_chill),
                query = "chill music",
                filter = null,
                icon = MetrolistIcons.Default.Bedtime,
                accent = scheme.tertiary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_workout),
                query = "workout music",
                filter = null,
                icon = MetrolistIcons.Default.Favorite,
                accent = scheme.secondary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_focus),
                query = "focus music",
                filter = null,
                icon = MetrolistIcons.Default.Headphones,
                accent = scheme.primary,
            ),
            ExploreCategory(
                title = stringResource(Res.string.search_category_trending),
                query = "trending music",
                filter = null,
                icon = MetrolistIcons.AutoMirrored.Outlined.TrendingUp,
                accent = scheme.tertiary,
            ),
        )
    val historyProgress =
        searchHistoryRemovalCount?.let { count ->
            if (count == 0) {
                stringResource(Res.string.clearing_search_history)
            } else {
                stringResource(Res.string.clearing_search_history_progress, count)
            }
        }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.search_explore_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = text.startTypingToSearch,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
        )

        if (searchHistory.isNotEmpty() || searchHistoryRemovalCount != null) {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.search_quick_picks),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onClearHistoryRequest,
                    modifier = Modifier.tvFocusHighlight(CircleShape, scale = 1f),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Default.Close,
                        contentDescription = text.clearHistory,
                        tint = scheme.onSurfaceVariant,
                    )
                }
            }
            if (historyProgress != null) {
                Text(
                    text = historyProgress,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                searchHistory.forEach { historyItem ->
                    Row(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(scheme.surfaceContainerLow)
                                .border(1.dp, scheme.outlineVariant.copy(alpha = 0.6f), CircleShape)
                                .tvFocusHighlight(scale = 1f)
                                .combinedClickable(
                                    onClick = { onHistoryItemClick(historyItem) },
                                    onLongClickLabel = text.removeRecentSearchAction,
                                    onLongClick = { onHistoryItemRemove(historyItem) },
                                ).padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.History,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = historyItem,
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 220.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = stringResource(Res.string.search_explore_categories),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            categories.chunked(2).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowCategories.forEach { category ->
                        ExploreCategoryCard(
                            category = category,
                            onClick = { onCategoryClick(category.query, category.filter) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowCategories.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreCategoryCard(
    category: ExploreCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 112.dp).tvFocusHighlight(scale = 1f),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(category.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = category.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .width(28.dp)
                            .height(3.dp)
                            .background(category.accent.copy(alpha = 0.55f), CircleShape),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
