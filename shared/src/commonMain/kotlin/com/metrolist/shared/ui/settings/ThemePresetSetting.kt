package com.metrolist.shared.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.sakura_petals
import com.metrolist.shared.generated.resources.theme_preset
import com.metrolist.shared.generated.resources.theme_preset_falling_snow
import com.metrolist.shared.generated.resources.theme_preset_none
import com.metrolist.shared.generated.resources.theme_preset_sakura
import com.metrolist.shared.generated.resources.theme_preset_snow
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.ThemePreset
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

@Composable
private fun themePresetLabel(preset: ThemePreset): String =
    when (preset) {
        ThemePreset.NONE -> stringResource(Res.string.theme_preset_none)
        ThemePreset.SAKURA -> stringResource(Res.string.theme_preset_sakura)
        ThemePreset.SNOW -> stringResource(Res.string.theme_preset_snow)
    }

/** "Theme preset" row with an anchored menu, followed by the effect toggle of the active preset. */
@Composable
fun ThemePresetSetting(onChanged: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val preset = Settings.shared.themePreset
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(role = Role.DropdownList) { expanded = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.theme_preset), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            // The Box is the menu anchor, so the menu opens right below the current value.
            Box {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(themePresetLabel(preset), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        MetrolistIcons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(200.dp),
                ) {
                    ThemePreset.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(themePresetLabel(option)) },
                            trailingIcon = {
                                if (option == preset) {
                                    Icon(
                                        MetrolistIcons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                            modifier = Modifier.semantics { selected = option == preset },
                            onClick = {
                                Settings.shared.themePreset = option
                                expanded = false
                                onChanged()
                            },
                        )
                    }
                }
            }
        }
        if (preset != ThemePreset.NONE) {
            val snow = preset == ThemePreset.SNOW
            val checked = if (snow) Settings.shared.snowEffectEnabled else Settings.shared.sakuraPetalsEnabled
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .toggleable(value = checked, role = Role.Switch) {
                            if (snow) Settings.shared.snowEffectEnabled = it else Settings.shared.sakuraPetalsEnabled = it
                            onChanged()
                        }.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (snow) stringResource(Res.string.theme_preset_falling_snow) else stringResource(Res.string.sakura_petals),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = checked, onCheckedChange = null)
            }
        }
    }
}
