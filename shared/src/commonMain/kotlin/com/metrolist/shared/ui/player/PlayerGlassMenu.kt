package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.glass.GlassBackdrop
import com.metrolist.shared.ui.glass.LocalGlassBackdrop
import com.metrolist.shared.ui.glass.glassPanel
import com.metrolist.shared.ui.glass.playerTopContentColor
import com.metrolist.shared.ui.glass.playerTopGlass
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ux_adjust_sound
import com.metrolist.shared.generated.resources.ux_all_options
import com.metrolist.shared.generated.resources.ux_ambient_mode
import com.metrolist.shared.generated.resources.ux_more_options
import org.jetbrains.compose.resources.stringResource
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.playback.LocalPlaybackController

/** Three-dot button for the top-right corner of the player. */
@Suppress("UNUSED_PARAMETER") // colours are kept so existing callers still compile
@Composable
internal fun PlayerTopMenuButton(
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp).playerTopGlass(CircleShape),
    ) {
        Icon(MetrolistIcons.Default.MoreVert, contentDescription = stringResource(Res.string.ux_more_options), tint = playerTopContentColor(), modifier = Modifier.size(20.dp))
    }
}

/** Where the three-dot button sits relative to the menu: its top-right corner. */
private val MenuOrigin = TransformOrigin(0.93f, 0f)

/**
 * Glass menu drawn inside the player's own composition. Because it is not a separate popup window it can
 * blur the player behind it: the player records itself into [backdrop] and [glassPanel] samples that.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
internal fun PlayerGlassMenuHost(
    visible: Boolean,
    backdrop: GlassBackdrop,
    onDismiss: () -> Unit,
    onAllOptions: () -> Unit,
    actions: List<PlayerMenuAction> = emptyList(),
) {
    val playback = LocalPlaybackController.current
    val state by playback.state.collectAsState()
    val song = state.currentSong
    var sound by remember { mutableStateOf(false) }
    var ambient by remember { mutableStateOf(false) }

    // Tap-outside layer exists only while open, so the closing animation never blocks touches.
    if (visible) {
        Box(
            Modifier.fillMaxSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        )
    }
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 52.dp, end = 12.dp),
            // Springy pull out of the three-dot button, then a quick suck back into it.
            enter =
                scaleIn(spring(dampingRatio = 0.62f, stiffness = 420f), initialScale = 0.18f, transformOrigin = MenuOrigin) +
                    fadeIn(tween(140)),
            exit =
                scaleOut(tween(220, easing = FastOutLinearInEasing), targetScale = 0.12f, transformOrigin = MenuOrigin) +
                    fadeOut(tween(180, delayMillis = 40)),
        ) {
            val corner by transition.animateDp(
                transitionSpec = { spring(dampingRatio = 0.8f, stiffness = 380f) },
                label = "menuCorner",
            ) { if (it == EnterExitState.Visible) 22.dp else 48.dp }

            CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                Column(
                    Modifier
                        .width(232.dp)
                        .glassPanel(RoundedCornerShape(corner))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ).padding(vertical = 4.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = song?.thumbnail,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                        )
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(
                                song?.title.orEmpty(),
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                song?.artists?.joinToString { it.name }.orEmpty(),
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    MenuDivider()
                    actions.forEach { action ->
                        GlassMenuRow(action.title, action.icon) {
                            onDismiss()
                            action.onClick()
                        }
                    }
                    if (actions.isNotEmpty()) MenuDivider()
                    GlassMenuRow(stringResource(Res.string.ux_adjust_sound), MetrolistIcons.Outlined.Tune) {
                        onDismiss()
                        sound = true
                    }
                    GlassMenuRow(stringResource(Res.string.ux_ambient_mode), MetrolistIcons.Outlined.Palette) {
                        onDismiss()
                        ambient = true
                    }
                    MenuDivider()
                    GlassMenuRow(stringResource(Res.string.ux_all_options), MetrolistIcons.Default.MoreVert) {
                        onDismiss()
                        onAllOptions()
                    }
                }
            }
        }
    }
    if (sound) SoundShapeScreen { sound = false }
    if (ambient) AmbientScreen { ambient = false }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 14.dp), thickness = 0.5.dp, color = Color.White.copy(alpha = 0.16f))
}

@Composable
private fun GlassMenuRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 44.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}
