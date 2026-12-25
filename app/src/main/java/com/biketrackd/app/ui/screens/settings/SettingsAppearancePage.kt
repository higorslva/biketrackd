package com.biketrackd.app.ui.screens.settings

import android.app.Activity

import android.content.pm.ActivityInfo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import com.biketrackd.app.R
import com.biketrackd.app.data.OrientationPreferences
import com.biketrackd.app.data.OrientationPreferences.Orientation
import com.biketrackd.app.data.BurnInPreferences
import com.biketrackd.app.data.FontSizePreferences
import com.biketrackd.app.data.DashboardPreferences
import com.biketrackd.app.data.ThemePreferences
import com.biketrackd.app.data.UnitPreferences
import com.biketrackd.app.data.UnitPreferences.UnitSystem
import com.biketrackd.app.ui.components.StepperRow
import kotlin.math.roundToInt

@Composable
fun SettingsAppearancePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var unitSystem by remember { mutableStateOf(UnitPreferences.get(context)) }
    var orientationPref by remember { mutableStateOf(OrientationPreferences.get(context)) }
    var dashboardLayout by remember { mutableStateOf(DashboardPreferences.get(context)) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // === Appearance section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_theme),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            var themeMode by remember { mutableStateOf(ThemePreferences.get(context)) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.SYSTEM)
                                (context as? Activity)?.recreate()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = themeMode == ThemePreferences.ThemeMode.SYSTEM,
                            onClick = {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.SYSTEM)
                                (context as? Activity)?.recreate()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.theme_system),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.LIGHT)
                                (context as? Activity)?.recreate()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = themeMode == ThemePreferences.ThemeMode.LIGHT,
                            onClick = {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.LIGHT)
                                (context as? Activity)?.recreate()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.theme_light),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.DARK)
                                (context as? Activity)?.recreate()
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = themeMode == ThemePreferences.ThemeMode.DARK,
                            onClick = {
                                ThemePreferences.set(context, ThemePreferences.ThemeMode.DARK)
                                (context as? Activity)?.recreate()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.theme_dark),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // === Unit system section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_unit_system),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                unitSystem = UnitSystem.METRIC
                                UnitPreferences.set(context, UnitSystem.METRIC)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = unitSystem == UnitSystem.METRIC,
                            onClick = {
                                unitSystem = UnitSystem.METRIC
                                UnitPreferences.set(context, UnitSystem.METRIC)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.label_metric),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                unitSystem = UnitSystem.IMPERIAL
                                UnitPreferences.set(context, UnitSystem.IMPERIAL)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = unitSystem == UnitSystem.IMPERIAL,
                            onClick = {
                                unitSystem = UnitSystem.IMPERIAL
                                UnitPreferences.set(context, UnitSystem.IMPERIAL)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.label_imperial),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // === Orientation section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_orientation),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                orientationPref = Orientation.AUTOMATIC
                                OrientationPreferences.set(context, Orientation.AUTOMATIC)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_USER
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = orientationPref == Orientation.AUTOMATIC,
                            onClick = {
                                orientationPref = Orientation.AUTOMATIC
                                OrientationPreferences.set(context, Orientation.AUTOMATIC)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_USER
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.orientation_automatic),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                orientationPref = Orientation.LANDSCAPE
                                OrientationPreferences.set(context, Orientation.LANDSCAPE)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = orientationPref == Orientation.LANDSCAPE,
                            onClick = {
                                orientationPref = Orientation.LANDSCAPE
                                OrientationPreferences.set(context, Orientation.LANDSCAPE)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.label_landscape),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                orientationPref = Orientation.PORTRAIT
                                OrientationPreferences.set(context, Orientation.PORTRAIT)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = orientationPref == Orientation.PORTRAIT,
                            onClick = {
                                orientationPref = Orientation.PORTRAIT
                                OrientationPreferences.set(context, Orientation.PORTRAIT)
                                (context as? Activity)?.requestedOrientation =
                                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.label_portrait),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // === Dashboard section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_dashboard),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.dashboard_layout_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                dashboardLayout = DashboardPreferences.Layout.STANDARD
                                DashboardPreferences.set(context, DashboardPreferences.Layout.STANDARD)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = dashboardLayout == DashboardPreferences.Layout.STANDARD,
                            onClick = {
                                dashboardLayout = DashboardPreferences.Layout.STANDARD
                                DashboardPreferences.set(context, DashboardPreferences.Layout.STANDARD)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.dashboard_layout_standard),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                dashboardLayout = DashboardPreferences.Layout.CLUSTER
                                DashboardPreferences.set(context, DashboardPreferences.Layout.CLUSTER)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = dashboardLayout == DashboardPreferences.Layout.CLUSTER,
                            onClick = {
                                dashboardLayout = DashboardPreferences.Layout.CLUSTER
                                DashboardPreferences.set(context, DashboardPreferences.Layout.CLUSTER)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.dashboard_layout_cluster),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // === Font Size section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_font_size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            var fontScale by remember { mutableStateOf(FontSizePreferences.getFontScale(context)) }
            val setFontScale = com.biketrackd.app.ui.LocalSetFontScale.current
            val changeScale: (Float) -> Unit = { raw ->
                val clamped = ((raw * 20).roundToInt() / 20f).coerceIn(0.7f, 1.5f)
                fontScale = clamped
                FontSizePreferences.setFontScale(context, clamped)
                setFontScale(clamped)
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepperRow(
                        title = stringResource(R.string.label_font_size),
                        valueText = "${String.format("%.2f", fontScale)}x",
                        onDecrease = { changeScale(fontScale - 0.05f) },
                        onIncrease = { changeScale(fontScale + 0.05f) },
                        decreaseEnabled = fontScale > 0.7f + 0.001f,
                        increaseEnabled = fontScale < 1.5f - 0.001f,
                    )
                }
            }
        }

        // === Burn-in Protection section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_burnin),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            val burnInEnabled = remember { mutableStateOf(BurnInPreferences.isEnabled(context)) }
            val dimmingEnabled = remember { mutableStateOf(BurnInPreferences.isDimmingEnabled(context)) }
            val dimTextEnabled = remember { mutableStateOf(BurnInPreferences.isDimTextEnabled(context)) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_burnin_enable),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.label_burnin_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = burnInEnabled.value,
                            onCheckedChange = { checked ->
                                burnInEnabled.value = checked
                                BurnInPreferences.setEnabled(context, checked)
                                (context as? Activity)?.recreate()
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_burnin_dim),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.label_burnin_dim_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = dimmingEnabled.value,
                            onCheckedChange = { checked ->
                                dimmingEnabled.value = checked
                                BurnInPreferences.setDimmingEnabled(context, checked)
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_burnin_dim_text),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.label_burnin_dim_text_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = dimTextEnabled.value,
                            onCheckedChange = { checked ->
                                dimTextEnabled.value = checked
                                BurnInPreferences.setDimTextEnabled(context, checked)
                                (context as? Activity)?.recreate()
                            },
                        )
                    }
                }
            }
        }
    }
}
