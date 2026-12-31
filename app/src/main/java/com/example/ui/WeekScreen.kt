package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DaySummary
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeRingTrack
import com.example.ui.theme.LimeSoft
import com.example.ui.theme.WaterAccent
import com.example.ui.theme.WaterSoft

@Composable
fun WeekScreen(
    uiState: CampusFitUiState,
    onSelectDay: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedDay = uiState.selectedWeekDay
    val maxMinutesInWeek = (uiState.weekDays.maxOfOrNull { it.totalMinutes } ?: 0)
        .coerceAtLeast(uiState.dailyGoalMinutes)
        .coerceAtLeast(1)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("week_scroll_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Weekly total header card
            item(key = "weekly_total_card") {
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
                        Text(
                            text = stringResource(R.string.week_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepGreenSecondary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.week_total_value_format, uiState.weekTotalMinutes),
                                style = MaterialTheme.typography.displayMedium,
                                color = DeepGreen,
                                modifier = Modifier.testTag("week_total_value"),
                            )
                            Text(
                                text = stringResource(R.string.week_total_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepGreenMuted,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        if (uiState.weekTotalMinutes == 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.week_empty_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepGreenSecondary,
                                modifier = Modifier.testTag("week_empty_hint"),
                            )
                        }
                    }
                }
            }

            // 7-day interactive bar chart
            item(key = "week_chart_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CampusSurface,
                    border = BorderStroke(1.dp, CampusBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            uiState.weekDays.forEach { day ->
                                WeekBarColumn(
                                    day = day,
                                    isSelected = day.dateKey == selectedDay?.dateKey,
                                    maxMinutes = maxMinutesInWeek,
                                    onClick = { onSelectDay(day.dateKey) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.week_chart_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepGreenMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                        )
                    }
                }
            }

            // Selected day details
            if (selectedDay != null) {
                item(key = "selected_day_summary") {
                    SelectedDayHeaderCard(day = selectedDay)
                }

                if (selectedDay.entries.isEmpty()) {
                    item(key = "selected_day_empty") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("week_selected_day_empty"),
                            shape = RoundedCornerShape(20.dp),
                            color = CampusSurfaceMuted,
                            border = BorderStroke(1.dp, CampusBorder),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = DeepGreenSecondary,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.week_day_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepGreen,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.week_day_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DeepGreenSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = selectedDay.entries,
                        key = { "week_${it.id}" },
                    ) { entry ->
                        ActivityEntryRow(entry = entry)
                    }
                }
            }

            item(key = "week_bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun WeekBarColumn(
    day: DaySummary,
    isSelected: Boolean,
    maxMinutes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val barAreaHeight = 132.dp
    val ratio = (day.totalMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
    val barHeight = if (day.totalMinutes == 0) {
        6.dp
    } else {
        (barAreaHeight * ratio).coerceAtLeast(16.dp)
    }

    val barColor = when {
        day.totalMinutes == 0 -> LimeRingTrack
        day.isToday -> LimeAccent
        else -> DeepGreen
    }

    val selectedSuffix = if (isSelected) stringResource(R.string.cd_week_bar_selected) else ""
    val cd = stringResource(R.string.cd_week_bar_format, day.fullDateLabel, day.totalMinutes, selectedSuffix)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) LimeSoft else CampusSurface)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                selected = isSelected
                contentDescription = cd
            }
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag("week_bar_${day.dateKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.totalMinutes.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (day.totalMinutes > 0) DeepGreen else DeepGreenMuted,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .height(barAreaHeight)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .height(barHeight)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(barColor),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = day.weekdayShort.take(3),
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected || day.isToday) DeepGreen else DeepGreenSecondary,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
        Text(
            text = day.dayNumber,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = DeepGreenMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun SelectedDayHeaderCard(day: DaySummary) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("week_selected_day_card"),
        shape = RoundedCornerShape(20.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = day.fullDateLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepGreen,
                    modifier = Modifier.weight(1f),
                )
                if (day.isToday) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = LimeAccent,
                    ) {
                        Text(
                            text = stringResource(R.string.week_today_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LimeSoft,
                ) {
                    Text(
                        text = stringResource(R.string.week_day_minutes_format, day.totalMinutes),
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepGreen,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("week_selected_day_minutes"),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WaterSoft,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = WaterAccent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.week_day_water_format, day.totalWaterMl),
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepGreen,
                            modifier = Modifier.testTag("week_selected_day_water"),
                        )
                    }
                }
            }
        }
    }
}
