package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeRingTrack
import kotlin.math.roundToInt

/**
 * Flat circular progress ring capped strictly at 100%, while always showing
 * the actual active minutes total even when exceeding the daily goal.
 */
@Composable
fun ActivityProgressRing(
    activeMinutes: Int,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 184.dp,
    strokeWidth: Dp = 18.dp,
) {
    val clampedProgress = if (dailyGoalMinutes <= 0) {
        0f
    } else {
        (activeMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "activity_ring_sweep",
    )
    val percentInt = (clampedProgress * 100f).roundToInt()
    val accessibilityText = stringResource(
        R.string.cd_activity_ring_format,
        activeMinutes,
        dailyGoalMinutes,
        percentInt,
    )

    Box(
        modifier = modifier
            .size(ringSize)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityText
            }
            .testTag("activity_progress_ring"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f),
            )
            val topLeft = Offset(inset, inset)

            // Subtle flat track ring
            drawArc(
                color = LimeRingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Active flat lime arc, capped strictly at 360 degrees (100%)
            if (animatedProgress > 0f) {
                drawArc(
                    color = LimeAccent,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = activeMinutes.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = DeepGreen,
                modifier = Modifier.testTag("today_active_minutes_value"),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.goal_progress_format, activeMinutes, dailyGoalMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = DeepGreenSecondary,
                modifier = Modifier.testTag("today_goal_progress_label"),
            )
        }
    }
}
