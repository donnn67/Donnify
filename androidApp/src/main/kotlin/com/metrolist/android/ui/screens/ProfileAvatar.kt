package com.metrolist.android.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.frame_butterfly
import com.metrolist.shared.generated.resources.frame_cloud
import com.metrolist.shared.generated.resources.frame_eclipse
import com.metrolist.shared.generated.resources.frame_frost
import com.metrolist.shared.generated.resources.frame_gothic
import com.metrolist.shared.generated.resources.frame_liquid
import com.metrolist.shared.generated.resources.frame_sakura
import com.metrolist.shared.generated.resources.profile_avatar_frame_butterfly
import com.metrolist.shared.generated.resources.profile_avatar_frame_cloud
import com.metrolist.shared.generated.resources.profile_avatar_frame_eclipse
import com.metrolist.shared.generated.resources.profile_avatar_frame_frost
import com.metrolist.shared.generated.resources.profile_avatar_frame_gothic
import com.metrolist.shared.generated.resources.profile_avatar_frame_liquid
import com.metrolist.shared.generated.resources.profile_avatar_frame_none
import com.metrolist.shared.generated.resources.profile_avatar_frame_sakura
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource

internal const val AVATAR_FRAME_NONE = "none"
internal const val AVATAR_FRAME_SCALE = 1.36f

internal data class AvatarFrameOption(
    val id: String,
    val labelRes: StringResource,
    val drawable: DrawableResource?,
)

internal val avatarFrameOptions =
    listOf(
        AvatarFrameOption(AVATAR_FRAME_NONE, Res.string.profile_avatar_frame_none, null),
        AvatarFrameOption("butterfly", Res.string.profile_avatar_frame_butterfly, Res.drawable.frame_butterfly),
        AvatarFrameOption("gothic", Res.string.profile_avatar_frame_gothic, Res.drawable.frame_gothic),
        AvatarFrameOption("cloud", Res.string.profile_avatar_frame_cloud, Res.drawable.frame_cloud),
        AvatarFrameOption("frost", Res.string.profile_avatar_frame_frost, Res.drawable.frame_frost),
        AvatarFrameOption("sakura", Res.string.profile_avatar_frame_sakura, Res.drawable.frame_sakura),
        AvatarFrameOption("liquid", Res.string.profile_avatar_frame_liquid, Res.drawable.frame_liquid),
        AvatarFrameOption("eclipse", Res.string.profile_avatar_frame_eclipse, Res.drawable.frame_eclipse),
    )

internal fun avatarFrameLabelRes(id: String): StringResource =
    avatarFrameOptions.firstOrNull { it.id == id }?.labelRes ?: Res.string.profile_avatar_frame_none

@Composable
internal fun ProfileAvatar(
    model: Any?,
    frameId: String,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (model != null) {
                AsyncImage(
                    model = model,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    MetrolistIcons.Filled.Person,
                    contentDescription = contentDescription,
                    modifier = Modifier.size(size * 0.5f),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        ProfileAvatarFrame(
            frameId = frameId,
            modifier = Modifier.requiredSize(size * AVATAR_FRAME_SCALE).align(Alignment.Center),
        )
    }
}

@Composable
internal fun ProfileAvatarFrame(
    frameId: String,
    modifier: Modifier = Modifier,
) {
    val option = avatarFrameOptions.firstOrNull { it.id == frameId } ?: return
    val drawable = option.drawable ?: return
    val colors = MaterialTheme.colorScheme
    val darkTheme = colors.surface.luminance() < 0.5f
    val needsLightTint = darkTheme && (frameId == "butterfly" || frameId == "eclipse")
    val needsLightThemeGlow = !darkTheme && (frameId == "liquid" || frameId == "frost")
    Box(modifier = modifier) {
        if (needsLightTint || needsLightThemeGlow) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension * 0.5f
                val glowColor =
                    if (needsLightTint) {
                        Color.White.copy(alpha = 0.22f)
                    } else {
                        colors.onSurface.copy(alpha = 0.10f)
                    }
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colorStops =
                                arrayOf(
                                    0f to Color.Transparent,
                                    0.66f to Color.Transparent,
                                    0.84f to glowColor,
                                    1f to Color.Transparent,
                                ),
                            center = center,
                            radius = radius,
                        ),
                    radius = radius,
                    center = center,
                )
            }
        }
        Image(
            painter = painterResource(drawable),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter =
                if (needsLightTint) {
                    ColorFilter.tint(Color.White.copy(alpha = 0.42f), BlendMode.SrcAtop)
                } else {
                    null
                },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
