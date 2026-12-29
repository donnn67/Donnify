/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.component
import kotlin.math.roundToInt
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.runtime.getValue

import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.glass.iosMaterial

private val FloatingBarElementSize = 48.dp
private val FloatingBarActionSize = 40.dp
private const val ExpandedTitleScale = 1.25f

private fun lerp(
    start: Int,
    stop: Int,
    fraction: Float,
): Int = start + ((stop - start) * fraction).roundToInt()

/** Modifier that makes any compact action (such as the account button) look like a floating circle. */
@Composable
fun Modifier.floatingBarCircle(): Modifier =
    this
        .size(FloatingBarActionSize)
        .iosMaterial(CircleShape)

/**
 * Icon button used by the top bar. Renders as a plain [IconButton] in the classic top bar,
 * and as a separate floating circle in the floating top bar.
 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    floating: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (floating) {
        FilledTonalIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .size(FloatingBarActionSize)
                    .iosMaterial(CircleShape),
            shape = CircleShape,
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            content = content,
        )
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier.size(FloatingBarActionSize),
            shapes = IconButtonDefaults.shapes(),
            colors =
                IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            content = content,
        )
    }
}

/** Floating top bar: a rounded title pill followed by separate circular action buttons. */
@Composable
fun FloatingTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(FloatingBarElementSize).iosMaterial(CircleShape),
            shape = CircleShape,
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                title()
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    // The pill has a fixed height, so the subtitle takes only the space left after the title.
                    Row(modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)) { subtitle() }
                }
            }
        }
        actions()
    }
}

/**
 * Home top bar. Expanded, a large title sits on the left and the actions share one glass capsule.
 * When [collapsed], that capsule travels to the center and grows to take in the title. Nothing is swapped out,
 * so focus, menus and tap targets survive the morph.
 */
@Composable
fun DynamicHomeTopBar(
    collapsed: Boolean,
    title: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
) {
    // Read only while measuring, so the animation does not recompose the bar every frame.
    val progress =
        animateFloatAsState(
            targetValue = if (collapsed) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
            label = "homeTopBarCollapse",
        )
    Layout(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(vertical = 8.dp),
        content = {
            Box(Modifier.iosMaterial(CircleShape))
            Column(verticalArrangement = Arrangement.Center) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                    title()
                }
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    ProvideTextStyle(MaterialTheme.typography.labelMedium) { subtitle() }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    actions()
                }
            }
        },
    ) { measurables, constraints ->
        val (pillBox, titleBox, actionsBox) = measurables
        val width = constraints.maxWidth
        val height = FloatingBarElementSize.roundToPx()
        val startMargin = 20.dp.roundToPx()
        val endMargin = 12.dp.roundToPx()
        val pillStart = 18.dp.roundToPx()
        val pillEnd = 4.dp.roundToPx()
        val capsulePad = 4.dp.roundToPx()
        val gap = 8.dp.roundToPx()
        val loose = Constraints(maxWidth = width, maxHeight = height)
        val actionsPlaceable = actionsBox.measure(loose)
        val titleRoom = width - actionsPlaceable.width - startMargin - endMargin - capsulePad - gap
        val titleMax = (titleRoom / ExpandedTitleScale).toInt().coerceAtLeast(0)
        val titlePlaceable = titleBox.measure(loose.copy(maxWidth = titleMax))

        val p = progress.value
        val compactWidth = pillStart + titlePlaceable.width + gap + actionsPlaceable.width + pillEnd
        val compactX = (width - compactWidth) / 2
        // The one glass shape: hugs the actions when expanded, holds everything when collapsed.
        val capsuleWidth = actionsPlaceable.width + capsulePad * 2
        val capsuleX = width - endMargin - capsuleWidth
        val pill = pillBox.measure(Constraints.fixed(lerp(capsuleWidth, compactWidth, p).coerceAtLeast(0), height))

        layout(width, height) {
            pill.placeRelative(lerp(capsuleX, compactX, p), 0)
            titlePlaceable.placeRelativeWithLayer(
                lerp(startMargin, compactX + pillStart, p),
                (height - titlePlaceable.height) / 2,
            ) {
                val scale = 1f + (ExpandedTitleScale - 1f) * (1f - progress.value)
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(if (layoutDirection == LayoutDirection.Rtl) 1f else 0f, 0.5f)
            }
            actionsPlaceable.placeRelative(
                lerp(capsuleX + capsulePad, compactX + pillStart + titlePlaceable.width + gap, p),
                (height - actionsPlaceable.height) / 2,
            )
        }
    }
}
