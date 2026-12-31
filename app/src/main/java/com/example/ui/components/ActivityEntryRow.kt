package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DateUtils
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.LimeSoft

@Composable
fun ActivityEntryRow(
    entry: ActivityEntry,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
) {
    val typeLabel = stringResource(entry.type.labelRes)
    val timeLabel = DateUtils.formatTime(entry.createdAtMillis)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("activity_entry_row_${entry.type.storageKey}_${entry.minutes}"),
        shape = RoundedCornerShape(16.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = if (onDelete != null) 4.dp else 16.dp,
                    top = 12.dp,
                    bottom = 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = LimeSoft,
            ) {
                Icon(
                    imageVector = entry.type.icon(),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = DeepGreenMuted,
                    maxLines = 1,
                )
            }

            Text(
                text = stringResource(R.string.entry_minutes_format, entry.minutes),
                style = MaterialTheme.typography.titleLarge,
                color = DeepGreen,
                maxLines = 1,
            )

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_entry_${entry.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(
                            R.string.cd_delete_entry_format,
                            typeLabel,
                            entry.minutes,
                        ),
                        tint = DeepGreenMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
