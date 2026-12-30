package com.biketrackd.app.ui.screens.settings


import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import com.biketrackd.app.data.OfflineMapInfo
import com.biketrackd.app.data.OfflineMapManager
import com.biketrackd.app.data.GraphHopperPreferences
import com.biketrackd.app.data.MapOfflineManager
import com.biketrackd.app.ui.components.CityResult
import com.biketrackd.app.ui.components.CitySearchDialog
import com.biketrackd.app.ui.components.DownloadDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.biketrackd.app.data.BackupManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect

@Composable
fun SettingsMapsDataPage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadProgress by MapOfflineManager.progress.collectAsState()
    var refreshTrigger by remember { mutableStateOf(0) }
    var showCitySearch by remember { mutableStateOf(false) }
    var offlineMaps by remember { mutableStateOf<List<OfflineMapInfo>>(emptyList()) }

    LaunchedEffect(refreshTrigger) {
        offlineMaps = withContext(Dispatchers.Main) {
            OfflineMapManager.listMaps(context)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // === GraphHopper section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_gh),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        item {
            var apiKey by remember { mutableStateOf(GraphHopperPreferences.getApiKey(context)) }
            var saved by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.label_gh_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it; saved = false },
                        label = { Text(stringResource(R.string.label_gh_api_key)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            GraphHopperPreferences.setApiKey(context, apiKey)
                            saved = true
                        },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        if (saved) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp).padding(end = 4.dp),
                            )
                        }
                        Text(
                            if (saved) stringResource(R.string.label_gh_saved)
                            else stringResource(R.string.btn_save)
                        )
                    }
                }
            }
        }

        // === Offline maps section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_offline_maps),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }

        if (offlineMaps.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.label_no_maps),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        } else {
            items(offlineMaps, key = { it.id }) { map ->
                OfflineMapCard(
                    map = map,
                    onDelete = {
                        scope.launch {
                            OfflineMapManager.deleteMap(context, map.id)
                            refreshTrigger++
                        }
                    },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Button(
                onClick = { showCitySearch = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(stringResource(R.string.btn_download_city))
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // === Backup & Restore section ===
        item { Spacer(modifier = Modifier.height(24.dp)) }

        item {
            Text(
                text = stringResource(R.string.section_backup_restore),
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
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val backupLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json"),
                    ) { uri ->
                        if (uri == null) return@rememberLauncherForActivityResult
                        scope.launch {
                            try {
                                val json = BackupManager.export(context)
                                context.contentResolver.openOutputStream(uri)?.use { os ->
                                    os.write(json.toByteArray(Charsets.UTF_8))
                                }
                                Toast.makeText(context, context.getString(R.string.toast_backup_done), Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "${context.getString(R.string.toast_export_error)}: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                    val restoreLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument(),
                    ) { uri ->
                        if (uri == null) return@rememberLauncherForActivityResult
                        scope.launch {
                            try {
                                val json = context.contentResolver.openInputStream(uri)?.use { is_
                                    -> is_.bufferedReader(Charsets.UTF_8).readText()
                                } ?: throw IllegalStateException("Cannot read file")
                                BackupManager.import(context, json).getOrThrow()
                                Toast.makeText(context, context.getString(R.string.toast_restore_done), Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, context.getString(R.string.toast_restore_error, e.message), Toast.LENGTH_LONG).show()
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.label_backup_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            backupLauncher.launch("biketrackd_backup.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(stringResource(R.string.btn_backup))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.label_restore_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            restoreLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Text(stringResource(R.string.btn_restore))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showCitySearch) {
        CitySearchDialog(
            onCitySelected = { city ->
                showCitySearch = false
                downloadMapForCity(context, scope, city)
            },
            onDismiss = { showCitySearch = false },
        )
    }

    DownloadDialog(
        progress = downloadProgress,
        onDismiss = {
            MapOfflineManager.resetProgress()
            refreshTrigger++
        },
    )
}

@Composable
private fun OfflineMapCard(
    map: OfflineMapInfo,
    onDelete: () -> Unit,
) {
    val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(map.createdAt))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${map.fileSizeDisplay} — ${map.tileCountDisplay} tiles — $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Zoom ${map.minZoom}-${map.maxZoom} · Raio ${map.radiusKm}km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.desc_delete),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private fun downloadMapForCity(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    city: CityResult,
) {
    scope.launch {
        MapOfflineManager.download(
            context = context,
            name = city.displayName.split(",").first().trim(),
            centerLat = city.lat,
            centerLon = city.lon,
            radiusKm = 40,
        )
    }
}
