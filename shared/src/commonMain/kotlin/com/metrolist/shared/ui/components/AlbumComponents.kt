@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.currentGridThumbnailHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.n_song
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.albumTotalDuration
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.menu.artistLinksText
import com.metrolist.shared.ui.navigation.AlbumArtworkRole
import com.metrolist.shared.ui.navigation.AlbumArtworkSource
import com.metrolist.shared.ui.navigation.albumArtworkTransition
import com.metrolist.shared.ui.navigation.navigationPageSource
import org.jetbrains.compose.resources.pluralStringResource

@Composable
fun AlbumHeader(
    album: AlbumItem,
    songs: List<SongItem>,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onArtistClick: (String) -> Unit,
    description: String?,
    showMoreLabel: String,
    showLessLabel: String,
    isMedium: Boolean = false,
    mediumArtworkSize: Dp = 176.dp,
    actions: @Composable (() -> Unit)? = null,
    titleModifier: Modifier = Modifier,
) {
    EditorialCollectionHeader(
        isWide = isWide,
        isMedium = isMedium,
        modifier = modifier,
        mediumArtworkSize = mediumArtworkSize,
        artwork = { artworkModifier, cornerRadius -> AlbumHeaderArtwork(album, artworkModifier, cornerRadius) },
    ) {
        Text(
            text = album.title,
            modifier = titleModifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        artistLinksText(album.artists, onArtistClick)?.let { artists ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = artists,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val metadata = albumMetadataText(album, songs)
        if (metadata.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = metadata,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (actions != null) {
            Spacer(Modifier.height(18.dp))
            actions()
        }
        AnimatedVisibility(
            visible = !description.isNullOrBlank(),
            enter =
                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
            exit =
                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) +
                    fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
        ) {
            Column {
                Spacer(Modifier.height(14.dp))
                ExpandableText(
                    text = description.orEmpty(),
                    collapsedMaxLines = 2,
                    showMoreText = showMoreLabel,
                    showLessText = showLessLabel,
                )
            }
        }
    }
}

/** Centered hero shared by albums and playlists: large artwork, then [content]. */
@Composable
internal fun EditorialCollectionHeader(
    isWide: Boolean,
    isMedium: Boolean,
    mediumArtworkSize: Dp,
    modifier: Modifier = Modifier,
    artwork: @Composable (Modifier, Dp) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cornerRadius = 16.dp
    val shape = RoundedCornerShape(cornerRadius)
    val artworkSize = if (isMedium) mediumArtworkSize.coerceIn(220.dp, 248.dp) else 236.dp
    val shadowColor = Color.Black.copy(alpha = 0.35f)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = if (isWide) 0.dp else CollectionHeaderHorizontalPadding)
                .padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .widthIn(max = artworkSize)
                .fillMaxWidth()
                .aspectRatio(1f)
                .shadow(
                    elevation = 14.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                ).border(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), shape),
        ) {
            artwork(Modifier.fillMaxSize().clip(shape), cornerRadius)
        }
        Spacer(Modifier.height(20.dp))
        content()
    }
}

@Composable
private fun AlbumHeaderArtwork(
    album: AlbumItem,
    modifier: Modifier,
    cornerRadius: Dp,
) {
    AsyncImage(
        url = album.thumbnail ?: "",
        previewUrl = CollectionPreviews.album(album.id)?.thumbnail ?: album.thumbnail,
        modifier = Modifier.albumArtworkTransition(album.id, AlbumArtworkRole.Header, cornerRadius).then(modifier),
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun albumMetadataText(
    album: AlbumItem,
    songs: List<SongItem>,
): String {
    val songCount = album.songCount ?: songs.size.takeIf { it > 0 }
    val songsCountText = songCount?.let { pluralStringResource(Res.plurals.n_song, it, it) }
    val durationText = albumTotalDuration(album, songs)?.let { totalDurationText(it) }
    return listOfNotNull(
        album.year,
        songsCountText,
        durationText,
    ).joinToString(" · ")
}

@Composable
fun OtherVersionItem(
    album: AlbumItem,
    sourceAlbumId: String,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbnailSize = currentGridThumbnailHeight()
    val token = "album:$sourceAlbumId:${album.id}"
    val artworkSource = AlbumArtworkSource(album, token) { onClick(token) }
    Column(
        modifier =
            modifier
                .width(thumbnailSize)
                .navigationPageSource()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    artworkSource.select()
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            url = album.thumbnail ?: "",
            modifier = artworkSource.modifier(8.dp).size(thumbnailSize),
            contentScale = ContentScale.Crop,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Text(
            text = album.year ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
