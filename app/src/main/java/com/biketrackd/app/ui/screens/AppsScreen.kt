package com.biketrackd.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.biketrackd.app.R
import com.biketrackd.app.data.AppsGridPreferences
import com.biketrackd.app.headunit.HeadunitManager
import com.biketrackd.app.ui.LocalFontScale
import com.biketrackd.app.ui.components.ScreenHeader
import java.text.Collator
import java.util.Locale

private data class AppEntry(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
)

@Composable
fun AppsScreen(
    onMenuClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val apps = remember { loadLaunchableApps(context) }
    val gridSize = remember { AppsGridPreferences.get(context) }

    Column(modifier = modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.screen_apps),
            onMenuClick = onMenuClick,
        )

        if (apps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.label_no_apps),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = gridSize.minCellDp.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppTile(
                        app = app,
                        iconSize = gridSize.iconDp.dp,
                        labelSp = gridSize.labelSp,
                        onClick = {
                            val activity = context as? Activity ?: return@AppTile
                            HeadunitManager.launchApp(activity, app.packageName)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppTile(
    app: AppEntry,
    iconSize: androidx.compose.ui.unit.Dp,
    labelSp: Int,
    onClick: () -> Unit,
) {
    val fontScale = LocalFontScale.current
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(iconSize),
            )
        } else {
            Spacer(modifier = Modifier.size(iconSize))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = (labelSp * fontScale).sp,
            ),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun loadLaunchableApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = try {
        pm.queryIntentActivities(intent, 0)
    } catch (_: Exception) {
        emptyList()
    }
    val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
    return resolved
        .filter { it.activityInfo.packageName != context.packageName }
        .map { ri ->
            val icon = try {
                ri.loadIcon(pm)?.toBitmap(192, 192)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
            AppEntry(
                packageName = ri.activityInfo.packageName,
                label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { ri.activityInfo.packageName },
                icon = icon,
            )
        }
        .distinctBy { it.packageName }
        .sortedWith(compareBy(collator) { it.label })
}
