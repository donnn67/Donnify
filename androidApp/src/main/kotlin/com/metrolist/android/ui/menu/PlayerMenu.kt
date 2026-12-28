/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.menu

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.metrolist.android.LocalListenTogetherManager
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.listentogether.AndroidListenTogetherManager
import com.metrolist.android.playback.AudioCacheManager
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.playback.SongDownloadManager
import com.metrolist.android.playback.launchSystemEqualizer
import com.metrolist.android.ui.component.rememberMetroEqProfilePicker
import com.metrolist.android.ui.download.rememberDownloadPermissionGate
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.blocked_artists_count
import com.metrolist.shared.generated.resources.could_not_queue_download
import com.metrolist.shared.generated.resources.disliked_song
import com.metrolist.shared.generated.resources.download_not_found
import com.metrolist.shared.generated.resources.equalizer
import com.metrolist.shared.generated.resources.listen_together
import com.metrolist.shared.generated.resources.music_video_quality_auto
import com.metrolist.shared.generated.resources.music_video_quality_resolution
import com.metrolist.shared.generated.resources.music_video_resolution
import com.metrolist.shared.generated.resources.music_video_resolution_current
import com.metrolist.shared.generated.resources.music_video_resolution_desc
import com.metrolist.shared.generated.resources.percent_symbol
import com.metrolist.shared.generated.resources.playback_speed
import com.metrolist.shared.generated.resources.queued_song
import com.metrolist.shared.generated.resources.remove_download
import com.metrolist.shared.generated.resources.removed_dislike
import com.metrolist.shared.generated.resources.removed_download
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.song_details
import com.metrolist.shared.generated.resources.suggested_to_host
import com.metrolist.shared.generated.resources.system_equalizer_unavailable
import com.metrolist.shared.generated.resources.tempo_and_pitch
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.generated.resources.unknown_artist
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.listentogether.ListenTogetherRoomRole
import com.metrolist.shared.model.previewAspectRatio
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.settings.targetHeight
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.LocalPlayerAppColorScheme
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.components.isDislikedAsState
import com.metrolist.shared.ui.components.rememberModalSheetState
import com.metrolist.shared.ui.equalizer.EqualizerDialog
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.albumNavigationMenuAction
import com.metrolist.shared.ui.menu.artistNavigationMenuAction
import com.metrolist.shared.ui.menu.blockArtistMenuAction
import com.metrolist.shared.ui.menu.dislikeMenuAction
import com.metrolist.shared.ui.menu.equalizerMenuAction
import com.metrolist.shared.ui.menu.rememberDeleteUploadAction
import com.metrolist.shared.ui.menu.suggestToHostMenuAction
import com.metrolist.shared.ui.menu.tempoPitchMenuAction
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.acceptsInput
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.ui.navigation.rememberNavigationMotion
import com.metrolist.shared.ui.theme.ComponentShapes
import com.metrolist.shared.utils.formatPlaybackSpeed
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerMenu(
    playerViewModel: PlayerViewModel,
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    playbackSpeed: Float,
    onPlaybackSpeedChange: (Float) -> Unit,
    playbackPitch: Float,
    onPlaybackPitchChange: (Float) -> Unit,
    onDismiss: () -> Unit,
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    onShowSongDetails: () -> Unit = onDismiss,
    extraActions: List<PlayerMenuAction> = emptyList(),
) {
    val appColorScheme = LocalPlayerAppColorScheme.current ?: MaterialTheme.colorScheme
    val suggestedToHostText = stringResource(Res.string.suggested_to_host)

    val uiState by playerViewModel.uiState.collectAsState()
    val currentSong = uiState.currentSong
    val songTitle = currentSong?.title ?: stringResource(Res.string.unknown)
    val artistName = currentSong?.artists?.joinToString(", ") { it.displayName } ?: stringResource(Res.string.unknown_artist)
    val thumbnail = currentSong?.displayThumbnail
    val firstArtistId = currentSong?.artists?.firstOrNull()?.id
    val blockedArtistText = pluralStringResource(Res.plurals.blocked_artists_count, 1, 1)
    val dislikedText = stringResource(Res.string.disliked_song)
    val removedDislikeText = stringResource(Res.string.removed_dislike)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val database: MusicDatabase = koinInject()
    val deleteUploadAction = currentSong?.toSongItem()?.let { rememberDeleteUploadAction(it, database, onDismiss) }
    val downloadManager: SongDownloadManager = koinInject()
    val audioCacheManager: AudioCacheManager = koinInject()
    val requireDownloadNotifications = rememberDownloadPermissionGate()
    val listenTogetherManager = LocalListenTogetherManager.current
    val listenTogetherRole by listenTogetherManager?.role?.collectAsState()
        ?: remember { mutableStateOf(ListenTogetherRoomRole.NONE) }
    val isInListenTogetherRoom by listenTogetherManager?.isInRoom?.collectAsState()
        ?: remember { mutableStateOf(false) }

    val isGuest = isInListenTogetherRoom && listenTogetherRole == ListenTogetherRoomRole.GUEST

    val systemEqualizerUnavailable = stringResource(Res.string.system_equalizer_unavailable)
    val systemEqualizerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    val playerConnection = LocalPlayerConnection.current
    val currentPlaybackResource by playerConnection?.currentPlaybackResource?.collectAsState() ?: remember { mutableStateOf(null) }

    val addToPlaylist = LocalPlaylistAdder.current
    val isTv = LocalIsTv.current
    val menuSheetState = rememberModalSheetState()
    var showPlaybackSpeed by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    val playerSession = LocalPlayerSession.current
    var showSleepTimer by remember { mutableStateOf(false) }
    if (playerSession != null) {
        PopupVisibility(visible = showSleepTimer) {
            val timerState by playerSession.sleepTimerState.collectAsState()
            SleepTimerDialog(
                state = timerState,
                onDismiss = {
                    showSleepTimer = false
                    onDismiss()
                },
                onStart = playerSession::startSleepTimer,
                onStopAfterCurrentSong = playerSession::stopAfterCurrentSong,
                onStopAtEndOfPlaylist = playerSession::stopAtEndOfPlaylist,
                onCancelTimer = playerSession::cancelSleepTimer,
            )
        }
    }
    if (showEqualizer) {
        EqualizerDialog(
            onDismiss = { if (isTv) showEqualizer = false else onDismiss() },
            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
            onOpenSystemEqualizer = {
                if (!launchSystemEqualizer(context, playerConnection?.audioSessionId ?: 0) {
                        systemEqualizerLauncher.launch(it)
                    }
                ) {
                    Toast.makeText(context, systemEqualizerUnavailable, Toast.LENGTH_SHORT).show()
                }
            },
            metroEqContent =
                if (isTv) {
                    null
                } else {
                    { close, searchAutoEq ->
                        MetroEqSheet(
                            onDismiss = close,
                            varispeed = Settings.shared.varispeed,
                            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
                            initialAutoEqSearch = searchAutoEq,
                        ) { onBack ->
                            TempoPitchControls(
                                speed = playbackSpeed,
                                pitch = playbackPitch,
                                onSpeedChange = onPlaybackSpeedChange,
                                onPitchChange = onPlaybackPitchChange,
                                speedEnabled = !isInListenTogetherRoom,
                                varispeed = Settings.shared.varispeed,
                                onDone = onBack,
                            )
                        }
                    }
                },
        )
        if (!isTv) return
    }
    var showVideoResolution by remember { mutableStateOf(false) }
    var downloadRefreshKey by remember { mutableIntStateOf(0) }
    var isDownloaded by remember(currentSong?.id) { mutableStateOf(false) }
    val isDisliked = currentSong?.id?.let { SongLikeState.isDislikedAsState(it) } ?: false

    LaunchedEffect(currentSong?.id, downloadRefreshKey) {
        val songId = currentSong?.id
        isDownloaded =
            if (songId == null) {
                false
            } else {
                audioCacheManager.isDownloaded(songId, readSpanProbe = true)
            }
    }

    val artistAction = artistNavigationMenuAction(currentSong?.artists.orEmpty(), onNavigateToArtist, onDismiss)
    IosSheetTheme {
    MediaMenuBottomSheet(
        onDismissRequest = onDismiss,
        scrollContent = false,
        sheetState = menuSheetState,
    ) {
        if (showVideoResolution) {
            VideoResolutionPage(
                currentHeight = currentPlaybackResource?.videoHeight,
                availableHeights = currentPlaybackResource?.availableVideoHeights.orEmpty(),
                selectedQuality = Settings.shared.musicVideoQuality,
                onSelect = { quality ->
                    playerViewModel.changeMusicVideoResolution(quality)
                    showVideoResolution = false
                    onDismiss()
                },
                onBack = { showVideoResolution = false },
            )
        } else {
            val motion = rememberNavigationMotion()
            NavigationBackHandler(enabled = showPlaybackSpeed && !isTv) { showPlaybackSpeed = false }
            AnimatedContent(
                targetState = showPlaybackSpeed,
                transitionSpec = { motion.transition(isPop = !targetState) },
                label = "playerMenuTempoPitch",
            ) { playbackSpeedPage ->
                Box(Modifier.blockInput(!transition.acceptsInput(EnterExitState.Visible))) {
                    if (playbackSpeedPage) {
                        PlaybackSpeedPage(
                            speed = playbackSpeed,
                            onSpeedChange = onPlaybackSpeedChange,
                            pitch = playbackPitch,
                            onPitchChange = onPlaybackPitchChange,
                            speedEnabled = !isInListenTogetherRoom,
                            varispeed = Settings.shared.varispeed,
                            onBack = { showPlaybackSpeed = false },
                        )
                    } else {
                        LazyColumn(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding =
                                PaddingValues(
                                    bottom = 8.dp + WindowInsets.systemBars.asPaddingValues().calculateBottomPadding(),
                                ),
                        ) {
                            item {
                                SheetHeader(songTitle, artistName, thumbnail)
                            }

                            if (extraActions.isNotEmpty()) {
                                item { IosActionGroup(actions = extraActions) }
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors =
                                        CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.volume),
                                            style = MaterialTheme.typography.labelLarge,
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            val percentSymbol = stringResource(Res.string.percent_symbol)
                                            val volumeLabelStyle =
                                                MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum",
                                                )
                                            val textMeasurer = rememberTextMeasurer()
                                            val volumeLabelWidth =
                                                with(LocalDensity.current) {
                                                    textMeasurer
                                                        .measure(100.toString() + percentSymbol, volumeLabelStyle)
                                                        .size.width
                                                        .toDp()
                                                }
                                            val sliderState = rememberSliderState(value = volume)
                                            sliderState.value = volume
                                            Slider(
                                                state = sliderState,
                                                onValueChange = onVolumeChange,
                                                modifier = Modifier.weight(1f),
                                                colors =
                                                    SliderDefaults.colors(
                                                        thumbColor = MaterialTheme.colorScheme.primary,
                                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                                        inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                                    ),
                                            )

                                            Text(
                                                text = (volume.coerceIn(0f, 1f) * 100).roundToInt().toString() + percentSymbol,
                                                modifier = Modifier.width(volumeLabelWidth),
                                                style = volumeLabelStyle,
                                                textAlign = TextAlign.End,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                IosTiles(
                                    listOfNotNull(
                                        currentSong?.takeUnless { isGuest }?.let { song ->
                                            PlayerMenuAction(
                                                icon = MetrolistIcons.Outlined.PlayArrow,
                                                title = "Start radio",
                                                onClick = {
                                                    playerViewModel.startRadio(song.toSongItem())
                                                    onDismiss()
                                                },
                                            )
                                        },
                                        PlayerMenuAction(
                                            icon = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                                            title = "Add to playlist",
                                            onClick = {
                                                currentSong?.toSongItem()?.let { song ->
                                                    addToPlaylist(listOf(song))
                                                    onDismiss()
                                                }
                                            },
                                        ),
                                        PlayerMenuAction(
                                            icon = MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                                            title = "Share",
                                            onClick = {
                                                playerViewModel.shareSong()
                                                onDismiss()
                                            },
                                        ),
                                    ),
                                )
                            }

                            if (isGuest) {
                                item {
                                    IosActionGroup(
                                        actions =
                                            listOf(
                                                suggestToHostMenuAction(onDismiss) {
                                                    currentSong?.toSongItem()?.let { AndroidListenTogetherManager.suggestTrack(it) }
                                                    Toast.makeText(context, suggestedToHostText, Toast.LENGTH_SHORT).show()
                                                },
                                            ),
                                    )
                                }
                            }

                            deleteUploadAction?.let { action ->
                                item { IosActionGroup(actions = listOf(action)) }
                            }

                            item {
                                IosActionGroup(
                                    actions =
                                        buildList {
                                            artistAction?.let(::add)
                                            albumNavigationMenuAction(
                                                onDismiss,
                                                currentSong?.albumId?.let { albumId -> { onNavigateToAlbum(albumId) } },
                                                currentSong?.album?.takeIf { it.isNotBlank() },
                                            )?.let(::add)
                                            add(
                                                PlayerMenuAction(
                                                    icon = MetrolistIcons.Outlined.Info,
                                                    title = stringResource(Res.string.song_details),
                                                    onClick = onShowSongDetails,
                                                ),
                                            )
                                        },
                                )
                            }

                            if (uiState.isVideoModeActive && !isInListenTogetherRoom) {
                                item {
                                    IosActionGroup(
                                        actions =
                                            listOf(
                                                PlayerMenuAction(
                                                    icon = MetrolistIcons.Outlined.Tune,
                                                    title = stringResource(Res.string.music_video_resolution),
                                                    description = stringResource(Res.string.music_video_resolution_desc),
                                                    onClick = { showVideoResolution = true },
                                                ),
                                            ),
                                    )
                                }
                            }

                            item {
                                IosActionGroup(
                                    actions =
                                        buildList {
                                            add(
                                                PlayerMenuAction(
                                                    icon =
                                                        if (isDownloaded) {
                                                            MetrolistIcons.Outlined.OfflinePin
                                                        } else {
                                                            MetrolistIcons.Outlined.Download
                                                        },
                                                    title =
                                                        stringResource(
                                                            if (isDownloaded) Res.string.remove_download else Res.string.action_download,
                                                        ),
                                                    onClick = {
                                                        val song = currentSong?.toSongItem()
                                                        if (song != null) {
                                                            if (isDownloaded) {
                                                                coroutineScope.launch {
                                                                    val removed = downloadManager.removeDownload(song)
                                                                    Toast
                                                                        .makeText(
                                                                            context,
                                                                            getString(
                                                                                if (removed) {
                                                                                    Res.string.removed_download
                                                                                } else {
                                                                                    Res.string.download_not_found
                                                                                },
                                                                            ),
                                                                            Toast.LENGTH_SHORT,
                                                                        ).show()
                                                                    downloadRefreshKey++
                                                                    onDismiss()
                                                                }
                                                            } else {
                                                                requireDownloadNotifications {
                                                                    coroutineScope.launch {
                                                                        val ok = downloadManager.download(song)
                                                                        Toast
                                                                            .makeText(
                                                                                context,
                                                                                if (ok) {
                                                                                    getString(
                                                                                        Res.string.queued_song,
                                                                                        song.title,
                                                                                    )
                                                                                } else {
                                                                                    getString(Res.string.could_not_queue_download)
                                                                                },
                                                                                Toast.LENGTH_SHORT,
                                                                            ).show()
                                                                        if (ok) downloadRefreshKey++
                                                                    }
                                                                }
                                                                onDismiss()
                                                            }
                                                        }
                                                    },
                                                ),
                                            )
                                            dislikeMenuAction(
                                                isDisliked,
                                                onDismiss,
                                                onDislike = {
                                                    playerViewModel.toggleDislikeCurrentSong()
                                                    Toast
                                                        .makeText(
                                                            context,
                                                            if (isDisliked) removedDislikeText else dislikedText,
                                                            Toast.LENGTH_SHORT,
                                                        ).show()
                                                },
                                            )?.let(::add)
                                            blockArtistMenuAction(
                                                onDismiss,
                                                onBlockArtist =
                                                    firstArtistId?.let {
                                                        {
                                                            playerViewModel.blockCurrentArtist()
                                                            Toast.makeText(context, blockedArtistText, Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                description = artistName,
                                            )?.let(::add)
                                        },
                                )
                            }

                            if (Settings.shared.listenTogetherEnabled) {
                                item {
                                    IosActionGroup(
                                        actions =
                                            listOf(
                                                PlayerMenuAction(
                                                    icon = MetrolistIcons.Default.Groups,
                                                    title = stringResource(Res.string.listen_together),
                                                    onClick = {
                                                        onDismiss()
                                                        onNavigateToListenTogether()
                                                    },
                                                ),
                                            ),
                                    )
                                }
                            }

                            item {
                                IosActionGroup(
                                    actions =
                                        listOfNotNull(
                                            equalizerMenuAction(onOpen = {
                                                if (isTv) {
                                                    showEqualizer = true
                                                } else {
                                                    coroutineScope.launch {
                                                        if (menuSheetState.hide()) showEqualizer = true
                                                    }
                                                }
                                            }),
                                            tempoPitchMenuAction(Settings.shared.varispeed) { showPlaybackSpeed = true },
                                            playerSession?.takeUnless { isGuest }?.let {
                                                PlayerMenuAction(
                                                    icon = MetrolistIcons.Outlined.Bedtime,
                                                    title = stringResource(Res.string.sleep_timer),
                                                    onClick = { showSleepTimer = true },
                                                )
                                            },
                                        ),
                                )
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
private fun PlaybackSpeedPage(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    pitch: Float,
    onPitchChange: (Float) -> Unit,
    speedEnabled: Boolean,
    varispeed: Boolean,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(if (varispeed) Res.string.playback_speed else Res.string.tempo_and_pitch),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        TempoPitchControls(speed, pitch, onSpeedChange, onPitchChange, speedEnabled, varispeed, onDone = onBack)
    }
}

@Composable
private fun VideoResolutionPage(
    currentHeight: Int?,
    availableHeights: List<Int>,
    selectedQuality: MusicVideoQuality,
    onSelect: (MusicVideoQuality) -> Unit,
    onBack: () -> Unit,
) {
    val selectableQualities =
        MusicVideoQuality.entries.filter { quality ->
            quality.targetHeight == null ||
                quality.targetHeight in availableHeights ||
                quality.targetHeight == currentHeight
        }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.back)) }
                Text(
                    text = stringResource(Res.string.music_video_resolution),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        item {
            IosActionGroup(
                actions =
                    selectableQualities.map { quality ->
                        PlayerMenuAction(
                            icon = MetrolistIcons.Outlined.Tune,
                            title = quality.displayName(),
                            description =
                                if (
                                    quality == selectedQuality ||
                                    (quality.targetHeight != null && quality.targetHeight == currentHeight)
                                ) {
                                    stringResource(Res.string.music_video_resolution_current)
                                } else {
                                    null
                                },
                            onClick = { onSelect(quality) },
                        )
                    },
            )
        }
    }
}

@Composable
private fun MusicVideoQuality.displayName(): String =
    when (this) {
        MusicVideoQuality.AUTO -> stringResource(Res.string.music_video_quality_auto)
        MusicVideoQuality.P2160 -> "4K (2160p)"
        else -> stringResource(Res.string.music_video_quality_resolution, name.drop(1))
    }

/** Neutral iOS grouped colours for the sheet: white cards on grey (Light/Sakura), dark grey in Dark. */
@Composable
private fun IosSheetTheme(content: @Composable () -> Unit) {
    val app = LocalPlayerAppColorScheme.current ?: MaterialTheme.colorScheme
    val sakura = Settings.shared.sakuraThemeEnabled
    val light = sakura || app.surface.luminance() > 0.5f
    val background = if (sakura) Color(0xFFF7F2F4) else if (light) Color(0xFFF2F2F7) else Color(0xFF111113)
    val card = if (light) Color.White else Color(0xFF1C1C1E)
    val text = if (light) Color(0xFF1C1C1E) else Color.White
    val secondary = if (light) Color(0xFF6C6C70) else Color(0xFFAEAEB2)
    val accent = if (sakura) Color(0xFFC2416C) else if (light) Color(0xFF007AFF) else Color.White
    MaterialTheme(
        colorScheme =
            app.copy(
                primary = accent,
                onPrimary = if (light) Color.White else Color.Black,
                surface = background,
                onSurface = text,
                onSurfaceVariant = secondary,
                surfaceContainerLowest = background,
                surfaceContainerLow = background,
                surfaceContainer = background,
                surfaceContainerHigh = card,
                surfaceContainerHighest = card,
                outlineVariant = text.copy(alpha = 0.10f),
            ),
        typography = MaterialTheme.typography,
        content = content,
    )
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    thumbnail: String?,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = thumbnail,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
        )
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** The three most used actions, side by side. */
@Composable
private fun IosTiles(actions: List<PlayerMenuAction>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.forEach { action ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = action.onClick)
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(action.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Text(action.title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** iOS inset grouped list: one rounded card, hairline dividers inset past the icon. */
@Composable
private fun IosActionGroup(actions: List<PlayerMenuAction>) {
    if (actions.isEmpty()) return
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
        actions.forEachIndexed { index, action ->
            if (index > 0) {
                HorizontalDivider(Modifier.padding(start = 48.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
            Row(
                Modifier.fillMaxWidth().clickable(onClick = action.onClick).heightIn(min = 46.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(action.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(action.title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    action.description?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** Quick actions for the player's three-dot menu. */
@Composable
fun rememberQuickPlayerActions(
    playerViewModel: PlayerViewModel,
    menuVisible: Boolean,
    isGuest: Boolean,
): List<PlayerMenuAction> {
    val uiState by playerViewModel.uiState.collectAsState()
    val song = uiState.currentSong?.toSongItem()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadManager: SongDownloadManager = koinInject()
    val audioCacheManager: AudioCacheManager = koinInject()
    val requireDownloadNotifications = rememberDownloadPermissionGate()
    val addToPlaylist = LocalPlaylistAdder.current
    var isDownloaded by remember(song?.id) { mutableStateOf(false) }
    LaunchedEffect(song?.id, menuVisible) {
        if (menuVisible) isDownloaded = song != null && audioCacheManager.isDownloaded(song.id, readSpanProbe = true)
    }
    if (song == null) return emptyList()

    return listOfNotNull(
        PlayerMenuAction(
            icon = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
            title = "Add to playlist",
            onClick = { addToPlaylist(listOf(song)) },
        ),
        PlayerMenuAction(
            icon = MetrolistIcons.Outlined.PlayArrow,
            title = "Start radio",
            onClick = { playerViewModel.startRadio(song) },
        ).takeUnless { isGuest },
        PlayerMenuAction(
            icon = if (isDownloaded) MetrolistIcons.Outlined.OfflinePin else MetrolistIcons.Outlined.Download,
            title = stringResource(if (isDownloaded) Res.string.remove_download else Res.string.action_download),
            onClick = {
                if (isDownloaded) {
                    scope.launch {
                        val removed = downloadManager.removeDownload(song)
                        val message = if (removed) Res.string.removed_download else Res.string.download_not_found
                        Toast.makeText(context, getString(message), Toast.LENGTH_SHORT).show()
                        if (removed) isDownloaded = false
                    }
                } else {
                    requireDownloadNotifications {
                        scope.launch {
                            val ok = downloadManager.download(song)
                            val message =
                                if (ok) getString(Res.string.queued_song, song.title) else getString(Res.string.could_not_queue_download)
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
        ),
    )
}
