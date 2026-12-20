package com.biketrackd.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.biketrackd.app.R

const val OSM_COPYRIGHT_URL = "https://www.openstreetmap.org/copyright"

/**
 * Visible OpenStreetMap attribution required by the ODbL.
 * Tapping it opens the licence information.
 */
@Composable
fun MapAttribution(
    modifier: Modifier = Modifier,
    withBackground: Boolean = true,
) {
    val context = LocalContext.current
    Text(
        text = stringResource(R.string.map_attribution),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .then(
                if (withBackground) {
                    Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                } else {
                    Modifier
                }
            )
            .clickable {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(OSM_COPYRIGHT_URL))
                context.startActivity(intent)
            }
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
