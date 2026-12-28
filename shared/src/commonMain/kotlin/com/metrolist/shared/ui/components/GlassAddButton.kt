package com.metrolist.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.glass.glass

/** Liquid Glass "+" button. [content] anchors a popup menu to the button. */
@Composable
fun GlassAddButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val color = MaterialTheme.colorScheme.onSurface
    Box(modifier) {
        Row(
            Modifier
                .glass(CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = label }
                .height(52.dp)
                .widthIn(min = 52.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("+", color = color, style = MaterialTheme.typography.headlineSmall)
            AnimatedVisibility(visible = expanded) {
                Text(label, color = color, style = MaterialTheme.typography.labelLarge, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
            }
        }
        content()
    }
}
