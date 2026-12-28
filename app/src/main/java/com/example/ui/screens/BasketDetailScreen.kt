package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Basket
import com.example.domain.model.BasketItem
import com.example.domain.model.BasketSummary
import com.example.ui.components.BudgetProgressBar
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SabadchiCard
import com.example.ui.localization.stringsFor
import com.example.ui.theme.RoseError
import com.example.ui.viewmodel.SabadchiUiState
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketDetailScreen(
    basketId: Long,
    uiState: SabadchiUiState,
    onBack: () -> Unit,
    onAddItemClick: (Long) -> Unit,
    onEditItemClick: (BasketItem) -> Unit,
    onEditBasketClick: (Basket) -> Unit,
    onTogglePurchased: (Long, Long, Boolean) -> Unit,
    onDeleteItem: (Long, Long) -> Unit,
    onDeleteBasket: (Long) -> Unit,
    onDuplicateBasket: (Long) -> Unit,
    onShareBasket: (BasketSummary) -> Unit,
    onLogAsExpense: (BasketSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val settings = uiState.settings
    val s = stringsFor(settings.language)
    val summary = uiState.baskets.firstOrNull { it.basket.id == basketId }
    var itemToDelete by remember { mutableStateOf<BasketItem?>(null) }
    var confirmDeleteBasket by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = summary?.basket?.name ?: s.basketsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!summary?.basket?.storeName.isNullOrBlank()) {
                            Text(
                                text = summary!!.basket.storeName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("basket_detail_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.close)
                    }
                },
                actions = {
                    if (summary != null) {
                        IconButton(
                            onClick = { onShareBasket(summary) },
                            modifier = Modifier.testTag("basket_detail_share")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = s.share)
                        }
                        IconButton(
                            onClick = { onDuplicateBasket(summary.basket.id) },
                            modifier = Modifier.testTag("basket_detail_copy")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = s.copy)
                        }
                        IconButton(
                            onClick = { onEditBasketClick(summary.basket) },
                            modifier = Modifier.testTag("basket_detail_edit")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = s.edit)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (summary != null) {
                ExtendedFloatingActionButton(
                    onClick = { onAddItemClick(summary.basket.id) },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = s.addItem) },
                    text = { Text(s.addItem) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("basket_detail_fab_add_item")
                )
            }
        }
    ) { innerPadding ->
        if (summary == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    title = s.emptyBasketsTitle,
                    description = s.emptyBasketsDesc,
                    actionLabel = s.close,
                    onAction = onBack,
                    showIllustration = false,
                    icon = Icons.Rounded.ShoppingBasket
                )
            }
            return@Scaffold
        }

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
                    top = 8.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary Card
                item {
                    SabadchiCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentPadding = 18
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = s.basketTotalLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatMoney(
                                        summary.totalToman,
                                        settings.currencyUnit,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${Formatters.toLocalizedDigits(summary.purchasedCount.toString(), settings.language)}/${
                                    Formatters.toLocalizedDigits(summary.itemCount.toString(), settings.language)
                                } ${s.purchasedCountLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        BudgetProgressBar(ratio = summary.progress, warningPercent = 101)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = s.purchasedTotalLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatMoney(
                                        summary.purchasedTotalToman,
                                        settings.currencyUnit,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = s.remainingTotalLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatMoney(
                                        summary.remainingTotalToman,
                                        settings.currencyUnit,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onLogAsExpense(summary) },
                                enabled = summary.totalToman > 0L,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("basket_log_expense_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.ReceiptLong, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.logAsExpense,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { confirmDeleteBasket = true },
                                modifier = Modifier.testTag("basket_detail_delete")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = s.delete,
                                    tint = RoseError
                                )
                            }
                        }

                        if (summary.basket.note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = summary.basket.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (summary.items.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = s.emptyItemsTitle,
                            description = s.emptyItemsDesc,
                            actionLabel = s.addItem,
                            onAction = { onAddItemClick(summary.basket.id) },
                            testTag = "empty_add_item_button"
                        )
                    }
                } else {
                    items(summary.items, key = { it.id }) { item ->
                        BasketItemRow(
                            item = item,
                            uiState = uiState,
                            onToggle = { checked ->
                                onTogglePurchased(summary.basket.id, item.id, checked)
                            },
                            onEdit = { onEditItemClick(item) },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }
            }
        }
    }

    itemToDelete?.let { target ->
        ConfirmDeleteDialog(
            title = s.deleteItemTitle,
            message = s.deleteItemMsg,
            confirmText = s.delete,
            cancelText = s.cancel,
            onConfirm = {
                onDeleteItem(target.basketId, target.id)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null }
        )
    }

    if (confirmDeleteBasket && summary != null) {
        ConfirmDeleteDialog(
            title = s.deleteBasketTitle,
            message = s.deleteBasketMsg,
            confirmText = s.delete,
            cancelText = s.cancel,
            onConfirm = {
                confirmDeleteBasket = false
                onDeleteBasket(summary.basket.id)
            },
            onDismiss = { confirmDeleteBasket = false }
        )
    }
}

@Composable
private fun BasketItemRow(
    item: BasketItem,
    uiState: SabadchiUiState,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)
    val bgColor by animateColorAsState(
        targetValue = if (item.isPurchased) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "item_bg"
    )

    SabadchiCard(
        containerColor = bgColor,
        contentPadding = 10,
        onClick = { onToggle(!item.isPurchased) },
        modifier = Modifier.testTag("basket_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isPurchased,
                onCheckedChange = onToggle,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("basket_item_checkbox_${item.id}")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (item.isPurchased) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (item.isPurchased) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val qtyText = Formatters.toLocalizedDigits(item.quantity.toString(), settings.language)
                val unitPriceText = if (item.unitPriceToman > 0L) {
                    " × ${Formatters.formatMoney(item.unitPriceToman, settings.currencyUnit, settings.language)}"
                } else ""
                Text(
                    text = "${s.quantityLabel}: $qtyText$unitPriceText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (item.lineTotalToman > 0L) {
                    Text(
                        text = Formatters.formatMoney(
                            item.lineTotalToman,
                            settings.currencyUnit,
                            settings.language
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (item.isPurchased) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_item_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = s.edit,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_item_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = s.delete,
                            tint = RoseError,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
