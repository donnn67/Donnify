package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.utils.renderEffectBlurSupported
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.math.abs

internal enum class GlyphDirection { Insert, Delete }

@Stable
internal class AnimatedGlyph(
    val id: Long,
    val char: Char,
    val direction: GlyphDirection,
) {
    val progress = Animatable(0f)
}

internal data class TypingTransition(
    val prefix: String,
    val glyphs: List<AnimatedGlyph>,
    val suffix: String,
)

@Stable
class TypingAnimationState internal constructor() {
    internal var transition by mutableStateOf<TypingTransition?>(null)
    internal var nextGlyphId: Long = 0L
    var hideOriginal by mutableStateOf(false)
        internal set
}

/**
 * Tracks a single-line text value and builds a short, monochrome Liquid Glass style typing or
 * dissolving-delete animation for the changed characters.
 */
@Composable
fun rememberTypingAnimation(
    text: String,
    enabled: Boolean = true,
    selection: TextRange? = null,
): TypingAnimationState {
    val state = remember { TypingAnimationState() }
    var previousText by remember { mutableStateOf(text) }
    val latestEnabled by rememberUpdatedState(enabled)
    val latestSelection by rememberUpdatedState(selection)

    LaunchedEffect(text, selection?.collapsed) {
        val oldText = previousText
        previousText = text
        state.transition = null
        state.hideOriginal = false
        if (!latestEnabled || oldText == text) return@LaunchedEffect

        val currentSelection = latestSelection
        if (currentSelection != null && !currentSelection.collapsed) return@LaunchedEffect

        val isClear = oldText.isNotEmpty() && text.isEmpty()
        if (!isClear && abs(text.length - oldText.length) > 3) return@LaunchedEffect
        // Long single-line values scroll horizontally in the native field; keep those sharp.
        if (!isClear && text.length > 48) return@LaunchedEffect

        val minLength = minOf(oldText.length, text.length)
        var prefixLength = 0
        while (prefixLength < minLength && oldText[prefixLength] == text[prefixLength]) {
            prefixLength++
        }
        var suffixLength = 0
        while (
            suffixLength < minLength - prefixLength &&
            oldText[oldText.length - 1 - suffixLength] == text[text.length - 1 - suffixLength]
        ) {
            suffixLength++
        }

        val removed = oldText.substring(prefixLength, oldText.length - suffixLength)
        val added = text.substring(prefixLength, text.length - suffixLength)
        // Replacements/autocorrect changes are better shown as native text.
        if (removed.isNotEmpty() && added.isNotEmpty()) return@LaunchedEffect

        val inserted = added.isNotEmpty()
        val changed = if (inserted) added else removed
        if (changed.isEmpty()) return@LaunchedEffect

        val glyphs =
            changed.map { char ->
                AnimatedGlyph(
                    id = state.nextGlyphId++,
                    char = char,
                    direction = if (inserted) GlyphDirection.Insert else GlyphDirection.Delete,
                )
            }
        val transition =
            TypingTransition(
                prefix = text.substring(0, prefixLength),
                glyphs = glyphs,
                suffix = if (inserted) text.substring(prefixLength + added.length) else text.substring(prefixLength),
            )
        state.transition = transition
        state.hideOriginal = true

        try {
            coroutineScope {
                val stagger = if (glyphs.size > 1) 8L else 0L
                glyphs.mapIndexed { index, glyph ->
                    launch {
                        val delayMillis = (index * stagger).coerceAtMost(80L)
                        if (delayMillis > 0L) delay(delayMillis)
                        glyph.progress.animateTo(
                            targetValue = 1f,
                            animationSpec =
                                tween(
                                    durationMillis = if (glyph.direction == GlyphDirection.Insert) 140 else 160,
                                    easing = FastOutSlowInEasing,
                                ),
                        )
                    }
                }.joinAll()
            }
        } finally {
            if (state.transition === transition) {
                state.transition = null
                state.hideOriginal = false
            }
        }
    }

    return state
}

/** Returns a transparent text style while [state] is drawing the animated overlay. */
fun typingAnimatedTextStyle(
    textStyle: TextStyle,
    state: TypingAnimationState,
): TextStyle = if (state.hideOriginal) textStyle.copy(color = Color.Transparent) else textStyle

/** Draws the temporary per-character overlay above a BasicTextField while its native text is hidden. */
@Composable
fun AnimatedTypingText(
    textStyle: TextStyle,
    state: TypingAnimationState,
    modifier: Modifier = Modifier,
) {
    val transition = state.transition ?: return
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (transition.prefix.isNotEmpty()) {
            BasicText(
                text = transition.prefix,
                style = textStyle,
                maxLines = 1,
                softWrap = false,
            )
        }
        transition.glyphs.forEach { glyph ->
            key(glyph.id) {
                AnimatedGlyphText(glyph = glyph, textStyle = textStyle)
            }
        }
        if (transition.suffix.isNotEmpty()) {
            BasicText(
                text = transition.suffix,
                style = textStyle,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun AnimatedGlyphText(
    glyph: AnimatedGlyph,
    textStyle: TextStyle,
) {
    BasicText(
        text = glyph.char.toString(),
        style = textStyle,
        maxLines = 1,
        softWrap = false,
        modifier =
            Modifier.graphicsLayer {
                val progress = glyph.progress.value
                when (glyph.direction) {
                    GlyphDirection.Insert -> {
                        translationY = (1f - progress) * 3.dp.toPx()
                        val glyphScale = 0.85f + 0.15f * progress
                        scaleX = glyphScale
                        scaleY = glyphScale
                        alpha = progress.coerceIn(0f, 1f)
                        renderEffect = null
                    }

                    GlyphDirection.Delete -> {
                        translationY = -6.dp.toPx() * progress
                        val glyphScale = 1f - 0.3f * progress
                        scaleX = glyphScale
                        scaleY = glyphScale
                        alpha = (1f - progress).coerceIn(0f, 1f)
                        renderEffect =
                            if (renderEffectBlurSupported && progress > 0.01f) {
                                val radius = 5.dp.toPx() * progress
                                BlurEffect(radius, radius, TileMode.Clamp)
                            } else {
                                null
                            }
                    }
                }
            },
    )
}
