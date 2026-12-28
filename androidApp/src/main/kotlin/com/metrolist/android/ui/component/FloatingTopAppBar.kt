/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.component
import kotlin.math.roundToInt
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.graphicsLayer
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

private fun lerp(
    start: Int,
    stop: Int,
    fraction: Float,
): Int = start + ((stop - start) * fraction).roundToInt()

/** Modifier that makes any 48dp action (such as the account button) look like a floating circle. */
@Composable
fun Modifier.floatingBarCircle(): Modifier =
    this
        .size(FloatingBarElementSize)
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
                    .size(FloatingBarElementSize)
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
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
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
 * Home top bar. Expanded it is plain (title left, actions right, no background). When [collapsed],
 * the same title and actions slide together into one centered island. Nothing is swapped out,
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
            Box(
                Modifier
                    .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                    .iosMaterial(CircleShape),
            )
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
        val startMargin = 16.dp.roundToPx()
        val endMargin = 4.dp.roundToPx()
        val pillStart = 18.dp.roundToPx()
        val pillEnd = 4.dp.roundToPx()
        val gap = 8.dp.roundToPx()
        val loose = Constraints(maxWidth = width, maxHeight = height)
        val actionsPlaceable = actionsBox.measure(loose)
        val titleMax = (width - actionsPlaceable.width - pillStart - gap - pillEnd).coerceAtLeast(0)
        val titlePlaceable = titleBox.measure(loose.copy(maxWidth = titleMax))

        val p = progress.value
        val compactWidth = pillStart + titlePlaceable.width + gap + actionsPlaceable.width + pillEnd
        val compactX = (width - compactWidth) / 2
        val pill =
            pillBox.measure(
                Constraints.fixed(lerp(width, compactWidth, p).coerceAtLeast(0), height),
            )

        layout(width, height) {
            if (p > 0.01f) pill.placeRelative(lerp(0, compactX, p), 0)
            titlePlaceable.placeRelative(
                lerp(startMargin, compactX + pillStart, p),
                (height - titlePlaceable.height) / 2,
            )
            actionsPlaceable.placeRelative(
                lerp(width - endMargin - actionsPlaceable.width, compactX + pillStart + titlePlaceable.width + gap, p),
                (height - actionsPlaceable.height) / 2,
            )
        }
    }
}
