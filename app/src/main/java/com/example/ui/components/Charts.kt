package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.MonthlyBar
import com.example.util.Formatters

@Composable
fun CategoryDonutChart(
    breakdowns: List<CategoryBreakdown>,
    totalToman: Long,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    centerLabel: String,
    modifier: Modifier = Modifier
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(breakdowns) { started = true }
    val sweepFactor by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "donut_sweep"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(188.dp)) {
            val strokeWidth = 26.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Base ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )

            var currentAngle = -90f
            val gap = if (breakdowns.size > 1) 2.2f else 0f
            for (item in breakdowns) {
                val sliceSweep = (item.sharePercent / 100f) * 360f * sweepFactor
                if (sliceSweep > gap) {
                    drawArc(
                        color = item.category.color,
                        startAngle = currentAngle + gap / 2f,
                        sweepAngle = (sliceSweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }
                currentAngle += sliceSweep
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = Formatters.formatMoney(
                    totalToman,
                    currencyUnit,
                    language,
                    showUnit = false
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when (currencyUnit) {
                    CurrencyUnit.TOMAN -> if (language == AppLanguage.FA) "تومان" else "Toman"
                    CurrencyUnit.RIAL -> if (language == AppLanguage.FA) "ریال" else "Rial"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MonthlyBarChart(
    bars: List<MonthlyBar>,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxVal = bars.maxOfOrNull { it.totalToman }?.coerceAtLeast(1L) ?: 1L
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val zeroTrackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            for (bar in bars) {
                val targetRatio = if (bar.totalToman <= 0L) 0.04f
                else (bar.totalToman.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = tween(durationMillis = 500),
                    label = "bar_${bar.yearMonth}"
                )
                val fillColor: Color = when {
                    bar.totalToman <= 0L -> zeroTrackColor
                    bar.isCurrent -> activeColor
                    else -> inactiveColor
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMonth(bar.yearMonth) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (bar.totalToman <= 0L) {
                            Formatters.toLocalizedDigits("0", language)
                        } else {
                            compactMoney(bar.totalToman, currencyUnit, language)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (bar.isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(110.dp)
                    ) {
                        val barHeight = size.height * animatedRatio
                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset(0f, size.height - barHeight),
                            size = Size(size.width, barHeight),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (bar.isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = if (bar.isCurrent) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryLegendRow(
    breakdown: CategoryBreakdown,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(breakdown.category.color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = breakdown.category.label(language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = Formatters.formatMoney(breakdown.totalToman, currencyUnit, language),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((breakdown.sharePercent / 100f).coerceIn(0.03f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(breakdown.category.color)
                )
            }
            Text(
                text = Formatters.formatPercent(breakdown.sharePercent.toInt(), language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

private fun compactMoney(
    amountToman: Long,
    currencyUnit: CurrencyUnit,
    language: AppLanguage
): String {
    val value = amountToman * currencyUnit.multiplierFromToman
    val text = when {
        value >= 1_000_000_000L -> "${value / 1_000_000_000L}B"
        value >= 1_000_000L -> {
            val whole = value / 1_000_000L
            val decimal = (value % 1_000_000L) / 100_000L
            val unit = if (language == AppLanguage.FA) "م" else "M"
            if (decimal > 0L) "$whole.$decimal$unit" else "$whole$unit"
        }
        value >= 1_000L -> {
            val k = value / 1_000L
            val unit = if (language == AppLanguage.FA) "ه" else "K"
            "$k$unit"
        }
        else -> value.toString()
    }
    return Formatters.toLocalizedDigits(text, language)
}
