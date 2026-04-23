package com.abhijeet.test_practice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


private fun quadrantAccentColor(quadrant: String): Color = when (quadrant) {
    "NW" -> Color(0xFF1976D2) // blue
    "NE" -> Color(0xFF388E3C) // green
    "SW" -> Color(0xFFF57C00) // amber
    "SE" -> Color(0xFF7B1FA2) // purple
    else -> Color(0xFF546E7A)  // blue-grey fallback
}


@Composable
fun QuadrantHeader(
    quadrant: String,
    cameraCount: Int,
    modifier: Modifier = Modifier,
    topSpacing: Dp = 8.dp,
) {
    val accent = quadrantAccentColor(quadrant)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topSpacing)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 16.dp),
    ) {
        // Colored left accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .background(color = accent, shape = RoundedCornerShape(2.dp))
                .padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Quadrant label
        Text(
            text = quadrant,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Camera count badge
        Text(
            text = "$cameraCount camera${if (cameraCount != 1) "s" else ""}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
