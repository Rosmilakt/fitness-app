package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.WATER_INCREMENT_ML
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.ActivityProgressRing
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.WaterAccent
import com.example.ui.theme.WaterSoft

@Composable
fun TodayScreen(
    uiState: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onOpenGoalDialog: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteActivity: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overGoal = uiState.todayActiveMinutes - uiState.dailyGoalMinutes

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("today_scroll_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Date and editable goal pill
            item(key = "date_and_goal") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.today_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepGreenSecondary,
                        )
                        Text(
                            text = uiState.todayHeaderLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepGreen,
                            modifier = Modifier.testTag("today_date_header"),
                        )
                    }

                    val editGoalCd = stringResource(R.string.cd_edit_goal)
                    Surface(
                        onClick = onOpenGoalDialog,
                        shape = RoundedCornerShape(14.dp),
                        color = CampusSurface,
                        border = BorderStroke(1.dp, CampusBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .semantics { contentDescription = editGoalCd }
                            .testTag("edit_goal_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = DeepGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.edit_goal_label, uiState.dailyGoalMinutes),
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepGreen,
                            )
                        }
                    }
                }
            }

            // Progress ring card
            item(key = "progress_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CampusSurface,
                    border = BorderStroke(1.dp, CampusBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.active_minutes_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepGreenSecondary,
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        ActivityProgressRing(
                            activeMinutes = uiState.todayActiveMinutes,
                            dailyGoalMinutes = uiState.dailyGoalMinutes,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Goal status pill
                        val reached = overGoal >= 0
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (reached) LimeSoft else CampusSurfaceMuted,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (reached) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = DeepGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = when {
                                        overGoal > 0 -> stringResource(R.string.goal_reached_over_format, overGoal)
                                        overGoal == 0 -> stringResource(R.string.goal_reached)
                                        else -> stringResource(R.string.goal_remaining_format, -overGoal)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepGreen,
                                    modifier = Modifier.testTag("goal_status_label"),
                                )
                            }
                        }
                    }
                }
            }

            // Prominent Log activity CTA
            item(key = "log_activity_cta") {
                Button(
                    onClick = onOpenLogSheet,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepGreen,
                        contentColor = CampusSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("log_activity_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = LimeAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.log_activity_button),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            // Water card
            item(key = "water_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CampusSurface,
                    border = BorderStroke(1.dp, CampusBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = WaterSoft,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WaterDrop,
                                        contentDescription = null,
                                        tint = WaterAccent,
                                        modifier = Modifier
                                            .padding(9.dp)
                                            .size(22.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.water_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepGreen,
                                    )
                                    val waterHint = if (uiState.todayWaterCount > 0) {
                                        stringResource(R.string.water_cups_format, uiState.todayWaterCount)
                                    } else {
                                        stringResource(R.string.water_empty_hint)
                                    }
                                    Text(
                                        text = waterHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DeepGreenMuted,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val waterCd = stringResource(R.string.cd_water_total_format, uiState.todayWaterMl)
                        Text(
                            text = stringResource(R.string.water_value_format, uiState.todayWaterMl),
                            style = MaterialTheme.typography.displayMedium,
                            color = DeepGreen,
                            modifier = Modifier
                                .semantics { contentDescription = waterCd }
                                .testTag("today_water_total"),
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val addWaterCd = stringResource(R.string.cd_add_water)
                            Button(
                                onClick = onAddWater,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LimeAccent,
                                    contentColor = DeepGreen,
                                ),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .semantics { contentDescription = addWaterCd }
                                    .testTag("add_water_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.water_add_250),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            val undoWaterCd = stringResource(R.string.cd_undo_water)
                            OutlinedButton(
                                onClick = onUndoWater,
                                enabled = uiState.canUndoWaterToday,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.canUndoWaterToday) DeepGreen else CampusBorder,
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = DeepGreen,
                                    disabledContentColor = DeepGreenMuted.copy(alpha = 0.5f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .semantics { contentDescription = undoWaterCd }
                                    .testTag("undo_water_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.water_undo),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            // Today's entries header
            item(key = "entries_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.todays_entries_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepGreen,
                    )
                    if (uiState.todayEntries.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.entry_minutes_format, uiState.todayActiveMinutes),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepGreenSecondary,
                        )
                    }
                }
            }

            if (uiState.todayEntries.isEmpty()) {
                item(key = "empty_today") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_empty_state"),
                        shape = RoundedCornerShape(20.dp),
                        color = CampusSurfaceMuted,
                        border = BorderStroke(1.dp, CampusBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = DeepGreenSecondary,
                                modifier = Modifier.size(32.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.empty_today_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepGreen,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_today_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepGreenSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.todayEntries,
                    key = { it.id },
                ) { entry ->
                    ActivityEntryRow(
                        entry = entry,
                        onDelete = { onDeleteActivity(entry) },
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
