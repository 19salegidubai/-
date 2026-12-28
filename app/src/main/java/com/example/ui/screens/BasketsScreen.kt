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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Basket
import com.example.domain.model.BasketSummary
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SabadchiCard
import com.example.ui.localization.stringsFor
import com.example.ui.theme.RoseError
import com.example.ui.viewmodel.SabadchiUiState
import com.example.util.Formatters

@Composable
fun BasketsScreen(
    uiState: SabadchiUiState,
    onCreateBasketClick: () -> Unit,
    onEditBasketClick: (Basket) -> Unit,
    onOpenBasket: (Long) -> Unit,
    onDuplicateBasket: (Long) -> Unit,
    onShareBasket: (BasketSummary) -> Unit,
    onDeleteBasket: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    var basketToDelete by remember { mutableStateOf<BasketSummary?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateBasketClick,
                icon = { Icon(Icons.Rounded.Add, contentDescription = s.newBasket) },
                text = { Text(s.newBasket) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("baskets_fab_create")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = s.basketsTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (uiState.baskets.isNotEmpty()) {
                            val totalCount = Formatters.toLocalizedDigits(
                                uiState.baskets.size.toString(),
                                settings.language
                            )
                            Text(
                                text = "$totalCount ${s.basketsTitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (uiState.baskets.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = s.emptyBasketsTitle,
                            description = s.emptyBasketsDesc,
                            actionLabel = s.newBasket,
                            onAction = onCreateBasketClick,
                            testTag = "empty_create_basket_button"
                        )
                    }
                } else {
                    items(uiState.baskets, key = { it.basket.id }) { summary ->
                        BasketListCard(
                            summary = summary,
                            uiState = uiState,
                            onClick = { onOpenBasket(summary.basket.id) },
                            onEdit = { onEditBasketClick(summary.basket) },
                            onDuplicate = { onDuplicateBasket(summary.basket.id) },
                            onShare = { onShareBasket(summary) },
                            onDelete = { basketToDelete = summary }
                        )
                    }
                }
            }
        }
    }

    basketToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = s.deleteBasketTitle,
            message = s.deleteBasketMsg,
            confirmText = s.delete,
            cancelText = s.cancel,
            onConfirm = {
                onDeleteBasket(target.basket.id)
                basketToDelete = null
            },
            onDismiss = { basketToDelete = null }
        )
    }
}

@Composable
private fun BasketListCard(
    summary: BasketSummary,
    uiState: SabadchiUiState,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    var menuExpanded by remember { mutableStateOf(false) }

    SabadchiCard(
        onClick = onClick,
        contentPadding = 16,
        modifier = Modifier.testTag("basket_card_${summary.basket.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (summary.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.ShoppingBasket,
                    contentDescription = summary.basket.name,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.basket.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    if (summary.basket.storeName.isNotBlank()) {
                        append(summary.basket.storeName)
                        append(" • ")
                    }
                    append(Formatters.formatShortDate(summary.basket.updatedAt, settings.language))
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("basket_menu_${summary.basket.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = s.edit,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(s.edit) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(s.copy) },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                        onClick = {
                            menuExpanded = false
                            onDuplicate()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(s.share) },
                        leadingIcon = { Icon(Icons.Rounded.Share, null) },
                        onClick = {
                            menuExpanded = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(s.delete, color = RoseError) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = RoseError) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusStr = if (summary.isCompleted) {
                s.basketCompletedLabel
            } else {
                "${Formatters.toLocalizedDigits(summary.purchasedCount.toString(), settings.language)}/${
                    Formatters.toLocalizedDigits(summary.itemCount.toString(), settings.language)
                } ${s.purchasedCountLabel}"
            }
            Text(
                text = statusStr,
                style = MaterialTheme.typography.labelMedium,
                color = if (summary.isCompleted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = Formatters.formatMoney(summary.totalToman, settings.currencyUnit, settings.language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        BudgetProgressBar(ratio = summary.progress, warningPercent = 101)

        if (summary.basket.estimatedBudgetToman > 0L) {
            Spacer(modifier = Modifier.height(6.dp))
            val overEstimate = summary.totalToman > summary.basket.estimatedBudgetToman
            Text(
                text = "${s.estimatedBudgetLabel}: ${
                    Formatters.formatMoney(
                        summary.basket.estimatedBudgetToman,
                        settings.currencyUnit,
                        settings.language
                    )
                }",
                style = MaterialTheme.typography.labelSmall,
                color = if (overEstimate) RoseError else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
