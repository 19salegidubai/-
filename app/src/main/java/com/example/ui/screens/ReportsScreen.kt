package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.CategoryLegendRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthlyBarChart
import com.example.ui.components.PlanBadge
import com.example.ui.components.SabadchiCard
import com.example.ui.localization.stringsFor
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldContainer
import com.example.ui.viewmodel.SabadchiUiState
import com.example.util.Formatters

@Composable
fun ReportsScreen(
    uiState: SabadchiUiState,
    onSelectMonth: (String) -> Unit,
    onAddExpenseClick: () -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    val recentMonths = Formatters.recentYearMonths(if (settings.isPremium) 6 else 3)
    val totalToman = uiState.reportMonthTotalToman
    val prevTotal = uiState.previousMonthTotalToman
    val breakdowns = uiState.categoryBreakdowns

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.reportsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    PlanBadge(
                        label = if (settings.isPremium) s.planPremium else s.freeBadge,
                        isPremium = settings.isPremium
                    )
                }
            }

            // Month selector chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentMonths.takeLast(3).forEach { ym ->
                        FilterChip(
                            selected = uiState.selectedReportMonth == ym,
                            onClick = { onSelectMonth(ym) },
                            label = {
                                Text(
                                    text = Formatters.formatYearMonthLabel(ym, settings.language, short = true),
                                    maxLines = 1
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (uiState.expenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = s.noReportDataTitle,
                        description = s.noReportDataDesc,
                        actionLabel = s.addExpense,
                        onAction = onAddExpenseClick,
                        showIllustration = false,
                        icon = Icons.Rounded.BarChart,
                        testTag = "reports_empty_add_expense"
                    )
                }
            } else {
                // KPI Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SabadchiCard(
                            modifier = Modifier.weight(1f),
                            contentPadding = 14
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarToday,
                                    null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = s.avgDailyExpense,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = Formatters.formatMoney(
                                    uiState.reportAverageDailyToman,
                                    settings.currencyUnit,
                                    settings.language
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        SabadchiCard(
                            modifier = Modifier.weight(1f),
                            contentPadding = 14
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ReceiptLong,
                                    null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = s.expenseCountLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = Formatters.toLocalizedDigits(
                                    uiState.reportMonthExpenses.size.toString(),
                                    settings.language
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Plain readable summary card
                item {
                    val summaryText = when {
                        totalToman <= 0L -> s.summaryNoExpenses
                        prevTotal <= 0L -> {
                            val topCat = breakdowns.firstOrNull()?.category?.label(settings.language) ?: "-"
                            String.format(s.summaryFirstMonth, topCat)
                        }
                        totalToman > prevTotal -> {
                            val diffPct = (((totalToman - prevTotal) * 100L) / prevTotal).toInt()
                            String.format(s.summaryIncreased, Formatters.formatPercent(diffPct, settings.language))
                        }
                        totalToman < prevTotal -> {
                            val diffPct = (((prevTotal - totalToman) * 100L) / prevTotal).toInt()
                            String.format(s.summaryDecreased, Formatters.formatPercent(diffPct, settings.language))
                        }
                        else -> s.summarySame
                    }

                    SabadchiCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        contentPadding = 16
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.simpleSummaryTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = summaryText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Donut Chart Card
                if (breakdowns.isNotEmpty()) {
                    item {
                        SabadchiCard(contentPadding = 18) {
                            Text(
                                text = s.categoryBreakdownTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            CategoryDonutChart(
                                breakdowns = breakdowns,
                                totalToman = totalToman,
                                currencyUnit = settings.currencyUnit,
                                language = settings.language,
                                centerLabel = s.totalExpenses
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = s.topCategoriesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                breakdowns.forEach { bd ->
                                    CategoryLegendRow(
                                        breakdown = bd,
                                        currencyUnit = settings.currencyUnit,
                                        language = settings.language
                                    )
                                }
                            }
                        }
                    }
                }

                // Monthly Comparison Bar Chart Card
                item {
                    SabadchiCard(contentPadding = 18) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.monthlyComparisonTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (settings.isPremium) {
                                PlanBadge(label = s.premiumBadge, isPremium = true)
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        MonthlyBarChart(
                            bars = uiState.monthlyBars,
                            currencyUnit = settings.currencyUnit,
                            language = settings.language,
                            onSelectMonth = onSelectMonth
                        )
                    }
                }
            }

            // Free vs Premium separation card
            if (!settings.isPremium) {
                item {
                    SabadchiCard(
                        containerColor = PremiumGoldContainer.copy(alpha = 0.5f),
                        contentPadding = 16
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PremiumGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = s.advancedReportsTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Icon(
                                        Icons.Rounded.WorkspacePremium,
                                        null,
                                        tint = PremiumGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = s.advancedReportsDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOpenSubscription,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reports_open_subscription"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PremiumGold,
                                contentColor = Color(0xFF0F172A)
                            )
                        ) {
                            Text(s.unlockPremiumBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
