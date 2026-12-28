package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.AlertSeverity
import com.example.domain.model.BasketSummary
import com.example.domain.model.HomeAlert
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.PlanBadge
import com.example.ui.components.SabadchiCard
import com.example.ui.components.SectionHeader
import com.example.ui.localization.stringsFor
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseError
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.viewmodel.SabadchiUiState
import com.example.util.Formatters

@Composable
fun HomeScreen(
    uiState: SabadchiUiState,
    onCreateBasketClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onEditBudgetClick: () -> Unit,
    onOpenBasket: (Long) -> Unit,
    onNavigateToBaskets: () -> Unit,
    onNavigateToReports: () -> Unit,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    val recentBaskets = uiState.baskets.take(3)
    val monthLabel = Formatters.formatYearMonthLabel(uiState.currentMonthKey, settings.language)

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
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PlanBadge(
                        label = if (settings.isPremium) s.planPremium else s.freeBadge,
                        isPremium = settings.isPremium
                    )
                }
            }

            // Monthly Budget Hero Summary Card
            item {
                val hasBudget = settings.monthlyBudgetToman > 0L
                val isOver = hasBudget && uiState.remainingBudgetToman < 0L
                val gradient = Brush.linearGradient(
                    colors = listOf(EmeraldPrimary, EmeraldPrimaryDark)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(gradient)
                        .clickable { onEditBudgetClick() }
                        .padding(20.dp)
                        .testTag("home_budget_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.monthlyBudgetSummary,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                onClick = onEditBudgetClick,
                                modifier = Modifier.testTag("home_edit_budget_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasBudget) Icons.Rounded.Edit else Icons.Rounded.Add,
                                        contentDescription = if (hasBudget) s.editBudget else s.setBudget,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (hasBudget) s.editBudget else s.setBudget,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (hasBudget) {
                            Text(
                                text = if (isOver) s.overBudget else s.remainingBudget,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatMoney(
                                    kotlin.math.abs(uiState.remainingBudgetToman),
                                    settings.currencyUnit,
                                    settings.language
                                ),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isOver) Color(0xFFFECACA) else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = s.budgetNotSet,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Soft white progress track inside hero
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            val ratio = if (hasBudget) uiState.budgetUsedRatio.coerceIn(0f, 1f) else 0f
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOver) Color(0xFFFCA5A5) else Color.White)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = s.totalExpenses,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = Formatters.formatMoney(
                                        uiState.currentMonthTotalToman,
                                        settings.currencyUnit,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            if (hasBudget) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = s.spentPercentOfBudget,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = Formatters.formatPercent(
                                            uiState.budgetUsedPercent,
                                            settings.language
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Actions — Large Create Basket + Quick Record Expense
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onCreateBasketClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("home_create_basket_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.createBasketBig,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onAddExpenseClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_add_expense_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.recordExpenseQuick,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // New User Onboarding Guide (dismissible)
            item {
                AnimatedVisibility(
                    visible = !settings.onboardingDismissed,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SabadchiCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentPadding = 16
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = s.quickGuideTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = onDismissOnboarding,
                                modifier = Modifier.testTag("dismiss_guide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = s.close,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_sabadchi_hero_1798452259417)
                        } else null
                        AsyncImage(
                            model = R.drawable.img_sabadchi_hero_1798452259417,
                            contentDescription = s.appTagline,
                            placeholder = previewPainter,
                            error = previewPainter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.quickGuideStep1,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.quickGuideStep2,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.quickGuideStep3,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(onClick = onDismissOnboarding) {
                                Text(s.gotIt)
                            }
                        }
                    }
                }
            }

            // Practical Alerts
            if (uiState.homeAlerts.isNotEmpty()) {
                item {
                    SectionHeader(title = s.alertsSectionTitle)
                }
                items(uiState.homeAlerts, key = { it.id }) { alert ->
                    AlertCard(
                        alert = alert,
                        onClick = {
                            when (alert.actionTarget) {
                                "set_budget" -> onEditBudgetClick()
                                "baskets" -> onNavigateToBaskets()
                                "reports" -> onNavigateToReports()
                            }
                        }
                    )
                }
            }

            // Recent Shopping Baskets
            item {
                SectionHeader(
                    title = s.recentBasketsTitle,
                    actionText = if (uiState.baskets.isNotEmpty()) s.viewAll else null,
                    onActionClick = onNavigateToBaskets
                )
            }

            if (recentBaskets.isEmpty()) {
                item {
                    SabadchiCard(
                        onClick = onCreateBasketClick,
                        contentPadding = 18
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBasket,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.noBasketsYetHome,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = s.noBasketsYetHomeHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(recentBaskets, key = { it.basket.id }) { summary ->
                    RecentBasketRow(
                        summary = summary,
                        currencyUnit = settings.currencyUnit,
                        language = settings.language,
                        itemsLabel = s.itemsCountLabel,
                        completedLabel = s.basketCompletedLabel,
                        onClick = { onOpenBasket(summary.basket.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AlertCard(
    alert: HomeAlert,
    onClick: () -> Unit
) {
    val (bg, accent, icon) = when (alert.severity) {
        AlertSeverity.DANGER -> Triple(RoseContainer, RoseError, Icons.Rounded.ErrorOutline)
        AlertSeverity.WARNING -> Triple(AmberContainer, AmberWarning, Icons.Rounded.WarningAmber)
        AlertSeverity.INFO -> Triple(SkyContainer, SkyInfo, Icons.Rounded.Info)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = alert.title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155)
                )
            }
        }
    }
}

@Composable
private fun RecentBasketRow(
    summary: BasketSummary,
    currencyUnit: com.example.domain.model.CurrencyUnit,
    language: com.example.domain.model.AppLanguage,
    itemsLabel: String,
    completedLabel: String,
    onClick: () -> Unit
) {
    SabadchiCard(
        onClick = onClick,
        contentPadding = 14,
        modifier = Modifier.testTag("home_basket_card_${summary.basket.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (summary.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.ShoppingBasket,
                    contentDescription = summary.basket.name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.basket.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val countText = if (summary.isCompleted) {
                    completedLabel
                } else {
                    "${Formatters.toLocalizedDigits(summary.purchasedCount.toString(), language)}/${
                        Formatters.toLocalizedDigits(summary.itemCount.toString(), language)
                    } $itemsLabel"
                }
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = Formatters.formatMoney(summary.totalToman, currencyUnit, language),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (summary.itemCount > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            BudgetProgressBar(ratio = summary.progress, warningPercent = 101)
        }
    }
}
