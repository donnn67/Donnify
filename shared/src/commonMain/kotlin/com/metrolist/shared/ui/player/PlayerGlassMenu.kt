package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.math.PI
import kotlin.math.sin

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

// Centre of the three-dot button, measured from the card's top-right corner. Tune if the button moves.
private val AnchorFromRight = 18.dp
private val AnchorAbove = 26.dp
private val MenuCorner = 22.dp

private val GenieOpenEasing = CubicBezierEasing(0.3f, 0.65f, 0.3f, 1.14f) // ends with a small overshoot

/** Smoothstep of [x] between [from] and [to], clamped to 0..1. */
private fun ramp(x: Float, from: Float, to: Float): Float {
    val f = ((x - from) / (to - from)).coerceIn(0f, 1f)
    return f * f * (3f - 2f * f)
}

private fun mix(a: Float, b: Float, f: Float) = a + (b - a) * f

/**
 * Funnel-shaped mask. [t] = 0 is the whole card, 1 is fully sucked in. The edge nearest the button
 * narrows first and the far edge follows, which bends both sides into S-curves.
 */
private data class GenieShape(private val t: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val anchorX = w - with(density) { AnchorFromRight.toPx() }
        val neckHalf = with(density) { 8.dp.toPx() }
        val neck = ramp(t, 0f, 0.55f)
        val tail = ramp(t, 0.25f, 1f)

        val topLeft = mix(0f, anchorX - neckHalf, neck)
        val topRight = mix(w, anchorX + neckHalf, neck)
        val bottomLeft = mix(0f, anchorX - neckHalf, tail)
        val bottomRight = mix(w, anchorX + neckHalf, tail)
        // The bottom-left corner lifts towards the button halfway through.
        val bottomLeftY = h * (1f - 0.3f * sin(PI.toFloat() * t))

        val radius = with(density) { MenuCorner.toPx() }
        val top = minOf(radius, (topRight - topLeft) / 2f, h / 4f)
        val bottom = minOf(radius, (bottomRight - bottomLeft) / 2f, h / 4f)

        val path =
            Path().apply {
                moveTo(topLeft + top, 0f)
                lineTo(topRight - top, 0f)
                quadraticTo(topRight, 0f, topRight, top)
                cubicTo(topRight, h * 0.5f, bottomRight, h * 0.5f, bottomRight, h - bottom)
                quadraticTo(bottomRight, h, bottomRight - bottom, h)
                quadraticTo(
                    (bottomLeft + bottomRight) / 2f, mix(h, bottomLeftY, 0.25f),
                    bottomLeft + bottom, bottomLeftY,
                )
                quadraticTo(bottomLeft, bottomLeftY, bottomLeft, bottomLeftY - bottom)
                cubicTo(bottomLeft, h * 0.45f, topLeft, h * 0.45f, topLeft, top)
                quadraticTo(topLeft, 0f, topLeft + top, 0f)
                close()
            }
        return Outline.Generic(path)
    }
}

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
            // The genie motion lives in [progress]; the fades only hide the last speck at the button.
            enter = fadeIn(tween(80)),
            exit = fadeOut(tween(80, delayMillis = 240)),
        ) {
            val progress by transition.animateFloat(
                transitionSpec = {
                    if (targetState == EnterExitState.Visible) {
                        tween(360, easing = GenieOpenEasing)
                    } else {
                        tween(320, easing = FastOutSlowInEasing)
                    }
                },
                label = "menuGenie",
            ) { if (it == EnterExitState.Visible) 1f else 0f }

            CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                Column(
                    Modifier
                        .width(232.dp)
                        // Read inside the layer block, so frames redraw without recomposing the menu.
                        .graphicsLayer {
                            val p = progress
                            val t = (1f - p).coerceIn(0f, 1f)
                            val overshoot = (p - 1f).coerceAtLeast(0f)
                            transformOrigin =
                                TransformOrigin(
                                    (size.width - AnchorFromRight.toPx()) / size.width,
                                    -AnchorAbove.toPx() / size.height.coerceAtLeast(1f),
                                )
                            // Width collapses before height, so the card stretches as it is pulled in.
                            scaleX = mix(0.05f, 1f, ramp(p, 0f, 1f)) + overshoot * 0.6f
                            scaleY = mix(0.03f, 1f, ramp(p, 0f, 0.8f)) + overshoot
                            rotationZ = -5f * sin(PI.toFloat() * t)
                            // No clip at rest, so the glass keeps its normal edges.
                            clip = t > 0.001f
                            shape = GenieShape(t)
                        }
                        .glassPanel(RoundedCornerShape(MenuCorner))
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
