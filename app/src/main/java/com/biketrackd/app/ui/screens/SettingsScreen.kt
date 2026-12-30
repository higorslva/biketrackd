package com.biketrackd.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import com.biketrackd.app.ui.components.ScreenHeader
import com.biketrackd.app.ui.screens.settings.SettingsAppearancePage
import com.biketrackd.app.ui.screens.settings.SettingsDeviceControlsPage
import com.biketrackd.app.ui.screens.settings.SettingsDevicePage
import com.biketrackd.app.ui.screens.settings.SettingsMapsDataPage
import com.biketrackd.app.ui.screens.settings.SettingsRidePage

private enum class SettingsPage { RIDE, APPEARANCE, DEVICE, CONTROLS, MAPS }

private data class SettingsMenuEntry(
    val page: SettingsPage,
    val icon: ImageVector,
    val titleRes: Int,
    val descriptionRes: Int,
)

private val SETTINGS_MENU = listOf(
    SettingsMenuEntry(
        SettingsPage.RIDE,
        Icons.AutoMirrored.Filled.DirectionsBike,
        R.string.settings_menu_ride,
        R.string.settings_menu_ride_desc,
    ),
    SettingsMenuEntry(
        SettingsPage.APPEARANCE,
        Icons.Default.Palette,
        R.string.settings_menu_appearance,
        R.string.settings_menu_appearance_desc,
    ),
    SettingsMenuEntry(
        SettingsPage.DEVICE,
        Icons.Default.Smartphone,
        R.string.settings_menu_device,
        R.string.settings_menu_device_desc,
    ),
    SettingsMenuEntry(
        SettingsPage.CONTROLS,
        Icons.Default.Tune,
        R.string.settings_menu_controls,
        R.string.settings_menu_controls_desc,
    ),
    SettingsMenuEntry(
        SettingsPage.MAPS,
        Icons.Default.Map,
        R.string.settings_menu_maps,
        R.string.settings_menu_maps_desc,
    ),
)

@Composable
fun SettingsScreen(
    onMenuClick: (() -> Unit)? = null,
    onSidebarModeChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableStateOf<SettingsPage?>(null) }
    BackHandler(enabled = page != null) { page = null }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(
                when (page) {
                    null -> R.string.screen_settings
                    SettingsPage.RIDE -> R.string.settings_menu_ride
                    SettingsPage.APPEARANCE -> R.string.settings_menu_appearance
                    SettingsPage.DEVICE -> R.string.settings_menu_device
                    SettingsPage.CONTROLS -> R.string.settings_menu_controls
                    SettingsPage.MAPS -> R.string.settings_menu_maps
                },
            ),
            onMenuClick = onMenuClick,
            onBackClick = if (page != null) ({ page = null }) else null,
        )
        when (page) {
            null -> SettingsMenu(onOpen = { page = it })
            SettingsPage.RIDE -> SettingsRidePage()
            SettingsPage.APPEARANCE -> SettingsAppearancePage()
            SettingsPage.DEVICE -> SettingsDevicePage(onSidebarModeChanged = onSidebarModeChanged)
            SettingsPage.CONTROLS -> SettingsDeviceControlsPage()
            SettingsPage.MAPS -> SettingsMapsDataPage()
        }
    }
}

@Composable
private fun SettingsMenu(onOpen: (SettingsPage) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(SETTINGS_MENU) { entry ->
            SettingsMenuCard(entry = entry, onClick = { onOpen(entry.page) })
        }
    }
}

@Composable
private fun SettingsMenuCard(
    entry: SettingsMenuEntry,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(entry.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(entry.descriptionRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
