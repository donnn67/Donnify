@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import com.metrolist.android.update.GitHubRelease
import com.metrolist.android.utils.startActivitySafely
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.updates_available_title
import com.metrolist.shared.generated.resources.updates_changelog_preview
import com.metrolist.shared.generated.resources.updates_dialog_dont_show_again
import com.metrolist.shared.generated.resources.updates_dialog_remind_later
import com.metrolist.shared.generated.resources.updates_dialog_update_now
import com.metrolist.shared.ui.components.BasicAlertDialog
import com.metrolist.shared.ui.glass.glassPanel
import com.metrolist.shared.ui.update.GitHubMarkdown
import org.jetbrains.compose.resources.stringResource

private val UpdateDialogColors =
    darkColorScheme(
        primary = Color.White,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF2C2C2E),
        onPrimaryContainer = Color.White,
        inversePrimary = Color.Black,
        secondary = Color(0xFFC7C7CC),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color.White,
        tertiary = Color(0xFFAEAEB2),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0xFF2C2C2E),
        onTertiaryContainer = Color.White,
        background = Color(0xFF111113),
        onBackground = Color.White,
        surface = Color(0xFF111113),
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1C1C1E),
        onSurfaceVariant = Color(0xFFC7C7CC),
        surfaceTint = Color.White,
        inverseSurface = Color.White,
        inverseOnSurface = Color.Black,
        error = Color(0xFFC7C7CC),
        onError = Color.Black,
        errorContainer = Color(0xFF2C2C2E),
        onErrorContainer = Color.White,
        outline = Color(0xFF8E8E93),
        outlineVariant = Color(0xFF3A3A3C),
        scrim = Color.Black,
        surfaceBright = Color(0xFF2C2C2E),
        surfaceDim = Color(0xFF0A0A0B),
        surfaceContainer = Color(0xFF1A1A1C),
        surfaceContainerHigh = Color(0xFF202022),
        surfaceContainerHighest = Color(0xFF2C2C2E),
        surfaceContainerLow = Color(0xFF141416),
        surfaceContainerLowest = Color(0xFF0A0A0B),
    )

@Composable
fun UpdateAvailableDialog(
    release: GitHubRelease,
    onUpdateNow: () -> Unit,
    onRemindLater: () -> Unit,
    onDontShowAgain: () -> Unit,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(28.dp)
    val typography = MaterialTheme.typography

    BasicAlertDialog(
        onDismissRequest = onRemindLater,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        MaterialTheme(colorScheme = UpdateDialogColors, typography = typography) {
            Column(
                modifier =
                    Modifier
                        .padding(horizontal = 20.dp)
                        .widthIn(max = 440.dp)
                        .fillMaxWidth()
                        .background(Color(0xE6111113), shape)
                        .glassPanel(shape)
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.updates_available_title, release.version),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(Res.string.updates_changelog_preview),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFC7C7CC),
                    )
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(max = 300.dp)
                                .verticalScroll(rememberScrollState()),
                    ) {
                        GitHubMarkdown(
                            content = release.body.orEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val url = release.apk?.downloadUrl ?: release.htmlUrl
                            context.startActivitySafely(
                                Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                            onUpdateNow()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shapes = ButtonDefaults.shapes(),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black,
                            ),
                    ) {
                        Text(stringResource(Res.string.updates_dialog_update_now), fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onRemindLater,
                        modifier = Modifier.fillMaxWidth(),
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    ) {
                        Text(stringResource(Res.string.updates_dialog_remind_later))
                    }
                    TextButton(
                        onClick = onDontShowAgain,
                        modifier = Modifier.fillMaxWidth(),
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC7C7CC)),
                    ) {
                        Text(stringResource(Res.string.updates_dialog_dont_show_again))
                    }
                }
            }
        }
    }
}
