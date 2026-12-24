package com.biketrackd.app.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R
import com.biketrackd.app.data.AppDatabase
import com.biketrackd.app.data.Bike
import com.biketrackd.app.data.PedalSessionDao
import com.biketrackd.app.data.MaintenancePartDao
import com.biketrackd.app.data.UnitFormatter
import com.biketrackd.app.data.UnitPreferences
import com.biketrackd.app.ui.components.ScreenHeader
import com.biketrackd.app.ui.components.StatRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun BikesScreen(onMenuClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getInstance(context).bikeDao() }
    val scope = rememberCoroutineScope()

    val bikes by dao.getAllFlow().collectAsState(initial = emptyList())
    val sessionDao = remember { AppDatabase.getInstance(context).pedalSessionDao() }
    val maintenanceDao = remember { AppDatabase.getInstance(context).maintenancePartDao() }

    var showDialog by remember { mutableStateOf(false) }
    var editingBike by remember { mutableStateOf<Bike?>(null) }
    var bikeToDelete by remember { mutableStateOf<Bike?>(null) }
    var selectedBikeId by remember { mutableStateOf<Long?>(null) }
    var draftPhotoPath by remember { mutableStateOf<String?>(null) }
    var copiedDraftPhotoPath by remember { mutableStateOf<String?>(null) }
    val detailBike = bikes.firstOrNull { it.id == selectedBikeId }

    BackHandler(enabled = detailBike != null) { selectedBikeId = null }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { selectedUri ->
            scope.launch {
                val oldDraftPath = copiedDraftPhotoPath
                val photoPath = try {
                    withContext(Dispatchers.IO) { saveBikePhoto(context, selectedUri) }
                } catch (error: Exception) {
                    Log.e("BikePhoto", "Failed to import selected bicycle photo", error)
                    null
                }
                if (photoPath == null) {
                    Toast.makeText(context, R.string.toast_bike_photo_error, Toast.LENGTH_SHORT).show()
                } else if (detailBike != null && !showDialog && editingBike == null) {
                    val oldPath = detailBike.photoPath
                    dao.update(detailBike.copy(photoPath = photoPath))
                    withContext(Dispatchers.IO) { deleteBikePhoto(oldPath) }
                } else if (!showDialog && editingBike == null) {
                    withContext(Dispatchers.IO) { deleteBikePhoto(photoPath) }
                } else {
                    if (oldDraftPath != null && oldDraftPath != editingBike?.photoPath) {
                        withContext(Dispatchers.IO) { File(oldDraftPath).delete() }
                    }
                    draftPhotoPath = photoPath
                    copiedDraftPhotoPath = photoPath
                }
            }
        }
    }

    val openAddDialog = {
        editingBike = null
        draftPhotoPath = null
        copiedDraftPhotoPath = null
        showDialog = true
    }
    val openEditDialog: (Bike) -> Unit = { bike ->
        showDialog = false
        editingBike = bike
        draftPhotoPath = bike.photoPath
        copiedDraftPhotoPath = null
    }
    val dismissBikeEditor = {
        val originalPhotoPath = editingBike?.photoPath
        val copiedPath = copiedDraftPhotoPath
        showDialog = false
        editingBike = null
        draftPhotoPath = null
        copiedDraftPhotoPath = null
        if (copiedPath != null && copiedPath != originalPhotoPath) {
            scope.launch(Dispatchers.IO) { File(copiedPath).delete() }
        }
    }

    // Delete confirmation
    if (bikeToDelete != null) {
        AlertDialog(
            onDismissRequest = { bikeToDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_bike_title)) },
            text = { Text(stringResource(R.string.dialog_delete_bike_message, bikeToDelete!!.name)) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val deletedBike = bikeToDelete!!
                        dao.deleteById(deletedBike.id)
                        withContext(Dispatchers.IO) { deleteBikePhoto(deletedBike.photoPath) }
                        if (selectedBikeId == deletedBike.id) selectedBikeId = null
                        bikeToDelete = null
                    }
                }) {
                    Text(stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { bikeToDelete = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    // Add / Edit dialog
    if (showDialog || editingBike != null) {
        val existing = editingBike
        var name by remember { mutableStateOf(existing?.name ?: "") }
        var model by remember { mutableStateOf(existing?.model ?: "") }
        var type by remember { mutableStateOf(existing?.type ?: "") }
        var acquisitionDate by remember {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            mutableStateOf(if (existing != null && existing.acquisitionDate > 0) sdf.format(Date(existing.acquisitionDate)) else "")
        }
        var notes by remember { mutableStateOf(existing?.notes ?: "") }
        var isDefault by remember { mutableStateOf(existing?.isDefault ?: false) }

        val datePickerClickListener = {
            val cal = Calendar.getInstance()
            if (acquisitionDate.isNotBlank()) {
                try {
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    sdf.parse(acquisitionDate)?.let { cal.time = it }
                } catch (_: Exception) {}
            }
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    acquisitionDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
            ).show()
        }

        AlertDialog(
            onDismissRequest = { dismissBikeEditor() },
            title = { Text(stringResource(if (existing != null) R.string.title_edit_bike else R.string.title_add_bike)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.label_bike_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text(stringResource(R.string.label_bike_model)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = type,
                        onValueChange = { type = it },
                        label = { Text(stringResource(R.string.label_bike_type)) },
                        placeholder = { Text(stringResource(R.string.hint_bike_type)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = acquisitionDate,
                        onValueChange = {},
                        label = { Text(stringResource(R.string.label_bike_date)) },
                        placeholder = { Text(stringResource(R.string.hint_bike_date)) },
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerClickListener() },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(stringResource(R.string.label_bike_notes)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.label_bike_photo),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (draftPhotoPath != null) {
                        BikePhoto(
                            photoPath = draftPhotoPath,
                            modifier = Modifier.height(160.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Row {
                        TextButton(onClick = { imagePicker.launch("image/*") }) {
                            Text(stringResource(if (draftPhotoPath == null) R.string.btn_add_bike_photo else R.string.btn_change_bike_photo))
                        }
                        if (draftPhotoPath != null) {
                            TextButton(onClick = { draftPhotoPath = null }) {
                                Text(stringResource(R.string.btn_remove_bike_photo))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) return@TextButton
                    scope.launch {
                        val dateMillis = try {
                            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            sdf.parse(acquisitionDate)?.time ?: 0L
                        } catch (_: Exception) { 0L }

                        if (isDefault) dao.clearDefault()

                        val bike = Bike(
                            id = existing?.id ?: 0,
                            name = name.trim(),
                            model = model.trim(),
                            type = type.trim(),
                            acquisitionDate = dateMillis,
                            notes = notes.trim(),
                            isDefault = isDefault,
                            photoPath = draftPhotoPath,
                        )
                        if (existing != null) dao.update(bike)
                        else dao.insert(bike)
                        if (existing?.photoPath != draftPhotoPath) {
                            withContext(Dispatchers.IO) { deleteBikePhoto(existing?.photoPath) }
                        }
                        if (copiedDraftPhotoPath != null && copiedDraftPhotoPath != draftPhotoPath) {
                            withContext(Dispatchers.IO) { deleteBikePhoto(copiedDraftPhotoPath) }
                        }
                        showDialog = false
                        editingBike = null
                        copiedDraftPhotoPath = null
                    }
                }) {
                    Text(stringResource(R.string.btn_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { dismissBikeEditor() }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            if (detailBike == null) {
                ScreenHeader(
                    title = stringResource(R.string.screen_bikes),
                    onMenuClick = onMenuClick,
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { selectedBikeId = null }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.desc_back),
                        )
                    }
                    Text(
                        text = detailBike.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                    )
                    IconButton(onClick = { openEditDialog(detailBike) }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = stringResource(R.string.btn_edit),
                        )
                    }
                    IconButton(onClick = { bikeToDelete = detailBike }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.desc_delete),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (detailBike == null) {
                FloatingActionButton(
                    onClick = { openAddDialog() },
                    containerColor = MaterialTheme.colorScheme.primary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.desc_add_bike))
                }
            }
        },
    ) { padding ->
        if (detailBike != null) {
            BikeDetailsContent(
                bike = detailBike,
                sessionDao = sessionDao,
                maintenanceDao = maintenanceDao,
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                onEdit = { openEditDialog(detailBike) },
                onChoosePhoto = { imagePicker.launch("image/*") },
                onRemovePhoto = {
                    val oldPath = detailBike.photoPath
                    if (oldPath != null) {
                        scope.launch {
                            dao.update(detailBike.copy(photoPath = null))
                            withContext(Dispatchers.IO) { deleteBikePhoto(oldPath) }
                        }
                    }
                },
            )
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.section_bikes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                item { HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant) }

                if (bikes.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.label_no_bikes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp),
                        )
                    }
                }

                items(bikes, key = { it.id }) { bike ->
                    BikeCard(
                        bike = bike,
                        onClick = { selectedBikeId = bike.id },
                        onEdit = { openEditDialog(bike) },
                        onDelete = { bikeToDelete = bike },
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BikeCard(
    bike: Bike,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val dateStr = if (bike.acquisitionDate > 0) sdf.format(Date(bike.acquisitionDate)) else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (bike.isDefault)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = bike.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (bike.isDefault) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(R.string.btn_edit),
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
            if (bike.model.isNotBlank() || bike.type.isNotBlank()) {
                Text(
                    text = listOfNotNull(
                        bike.model.ifBlank { null },
                        bike.type.ifBlank { null },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (dateStr.isNotBlank()) {
                Text(
                    text = stringResource(R.string.label_bike_since, dateStr),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }
    }
}

@Composable
private fun BikeDetailsContent(
    bike: Bike,
    sessionDao: PedalSessionDao,
    maintenanceDao: MaintenancePartDao,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    val context = LocalContext.current
    val unitSystem = UnitPreferences.get(context)
    val distance by sessionDao.getBikeDistanceFlow(bike.id).collectAsState(initial = 0f)
    val sessionCount by sessionDao.getBikeSessionCountFlow(bike.id).collectAsState(initial = 0)
    val duration by sessionDao.getBikeDurationFlow(bike.id).collectAsState(initial = 0L)
    val averageSpeed by sessionDao.getBikeAverageSpeedFlow(bike.id).collectAsState(initial = 0f)
    val maxSpeed by sessionDao.getBikeMaxSpeedFlow(bike.id).collectAsState(initial = 0f)
    val parts by maintenanceDao.getPartsByBikeFlow(bike.id).collectAsState(initial = emptyList())
    val partsNearService = parts.filter { part ->
        part.lifespanKm > 0f && part.usedKm >= part.lifespanKm * 0.8f
    }
    val acquisitionDate = remember(bike.acquisitionDate) {
        if (bike.acquisitionDate > 0L) {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(bike.acquisitionDate))
        } else {
            null
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BikePhoto(
            photoPath = bike.photoPath,
            modifier = Modifier.height(220.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onChoosePhoto) {
                Text(stringResource(if (bike.photoPath == null) R.string.btn_add_bike_photo else R.string.btn_change_bike_photo))
            }
            if (bike.photoPath != null) {
                TextButton(onClick = onRemovePhoto) {
                    Text(stringResource(R.string.btn_remove_bike_photo))
                }
            }
            TextButton(onClick = onEdit) {
                Text(stringResource(R.string.btn_edit))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatRow(stringResource(R.string.bike_stat_total_distance), UnitFormatter.formatLongDistance(distance, unitSystem))
                StatRow(stringResource(R.string.bike_stat_rides), sessionCount.toString())
                StatRow(stringResource(R.string.bike_stat_total_time), formatBikeDuration(duration))
                StatRow(stringResource(R.string.bike_stat_average_speed), UnitFormatter.formatSpeed(averageSpeed, unitSystem))
                StatRow(stringResource(R.string.bike_stat_max_speed), UnitFormatter.formatSpeed(maxSpeed, unitSystem))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.bike_stat_maintenance),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (parts.isEmpty()) {
                    Text(
                        text = stringResource(R.string.bike_stat_no_parts),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = stringResource(
                            R.string.bike_stat_maintenance_summary,
                            parts.size,
                            partsNearService.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    partsNearService.forEach { part ->
                        val percent = (part.usedKm / part.lifespanKm * 100f).toInt()
                        Text(
                            text = stringResource(R.string.bike_stat_part_near_service, part.name, percent),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (percent >= 90) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }

        if (bike.model.isNotBlank() || bike.type.isNotBlank() || acquisitionDate != null || bike.notes.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bike.model.ifBlank { bike.type }, style = MaterialTheme.typography.titleSmall)
                    if (bike.model.isNotBlank() && bike.type.isNotBlank()) {
                        Text(bike.type, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    acquisitionDate?.let {
                        Text(stringResource(R.string.label_bike_since, it), style = MaterialTheme.typography.bodySmall)
                    }
                    if (bike.notes.isNotBlank()) {
                        Text(bike.notes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun BikePhoto(
    photoPath: String?,
    modifier: Modifier = Modifier,
) {
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, photoPath) {
        value = if (photoPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(photoPath)?.asImageBitmap()
            }
        }
    }
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = stringResource(R.string.desc_bike_photo),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsBike,
                contentDescription = stringResource(R.string.desc_bike_photo),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

private fun formatBikeDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}min" else "${minutes}min"
}

private fun saveBikePhoto(context: Context, uri: Uri): String {
    val importDirectory = File(context.cacheDir, "bike_photo_imports")
    check(importDirectory.exists() || importDirectory.mkdirs()) {
        "Unable to create temporary photo directory"
    }
    val sourceCopy = File.createTempFile("selected_bike_photo_", ".tmp", importDirectory)
    try {
        val input = context.contentResolver.openInputStream(uri)
            ?: error("The selected image provider returned no data")
        input.use { source ->
            sourceCopy.outputStream().use { output -> source.copyTo(output) }
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceCopy.absolutePath, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0) {
            "The selected file is not a supported image"
        }

        val maxDimension = 1600
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val bitmap = BitmapFactory.decodeFile(
            sourceCopy.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        ) ?: error("Unable to decode the selected image")

        try {
            val directory = File(context.filesDir, "bike_photos")
            check(directory.exists() || directory.mkdirs()) { "Unable to create photo directory" }
            val outputFile = File(directory, "${UUID.randomUUID()}.jpg")
            try {
                FileOutputStream(outputFile).use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) {
                        "Unable to save selected image"
                    }
                }
            } catch (error: Exception) {
                outputFile.delete()
                throw error
            }
            return outputFile.absolutePath
        } finally {
            bitmap.recycle()
        }
    } finally {
        sourceCopy.delete()
    }
}

private fun deleteBikePhoto(path: String?) {
    path?.let { File(it).delete() }
}
