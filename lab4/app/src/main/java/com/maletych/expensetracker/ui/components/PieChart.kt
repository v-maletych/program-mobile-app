package com.maletych.expensetracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maletych.expensetracker.model.CategoryTotal

/**
 * Кільцева діаграма (Donut PieChart) розподілу бюджету за категоріями
 * (згенеровано AI). Малюється через Canvas, сектори анімуються при появі.
 */
@Composable
fun ExpensePieChart(
    totals: List<CategoryTotal>,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 28.dp
) {
    val sum = totals.sumOf { it.total }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(totals) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900))
    }
    val description = totals.joinToString { "${it.category.title} ${formatMoney(it.total)}" }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .size(size)
                    .semantics { contentDescription = "Діаграма витрат: $description" }
            ) {
                val stroke = strokeWidth.toPx()
                val arcSize = androidx.compose.ui.geometry.Size(
                    this.size.width - stroke, this.size.height - stroke
                )
                val topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
                if (sum <= 0.0) {
                    drawArc(
                        color = CategoryTrack,
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                    )
                    return@Canvas
                }
                var start = -90f
                val gap = if (totals.size > 1) 2f else 0f
                totals.forEach { item ->
                    val sweep = (item.total / sum * 360.0).toFloat() * progress.value
                    drawArc(
                        color = item.category.color,
                        startAngle = start,
                        sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Butt)
                    )
                    start += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Усього", style = MaterialTheme.typography.bodySmall)
                Text(formatMoney(sum), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(12.dp))
        // Легенда
        totals.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(item.category.color, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "${item.category.title} — ${(item.total / sum * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private val CategoryTrack = androidx.compose.ui.graphics.Color(0x33FFFFFF)
