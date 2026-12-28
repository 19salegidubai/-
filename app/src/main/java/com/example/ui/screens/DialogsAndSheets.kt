package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.Basket
import com.example.domain.model.BasketItem
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.ui.localization.stringsFor
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.PremiumGoldContainer
import com.example.ui.theme.RoseError
import com.example.util.Formatters

@Composable
private fun currencyUnitLabel(unit: CurrencyUnit, language: AppLanguage): String =
    when (unit) {
        CurrencyUnit.TOMAN -> if (language == AppLanguage.FA) "تومان" else "Toman"
        CurrencyUnit.RIAL -> if (language == AppLanguage.FA) "ریال" else "Rial"
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketFormSheet(
    existingBasket: Basket?,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    onSave: (name: String, storeName: String, note: String, estimatedBudgetToman: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingBasket?.name ?: "") }
    var storeName by remember { mutableStateOf(existingBasket?.storeName ?: "") }
    var note by remember { mutableStateOf(existingBasket?.note ?: "") }
    var budgetText by remember {
        mutableStateOf(
            existingBasket?.estimatedBudgetToman?.takeIf { it > 0L }
                ?.let { Formatters.displayRawAmount(it, currencyUnit) } ?: ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingBasket == null) s.newBasket else s.editBasket,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text(s.basketNameLabel) },
                placeholder = { Text(s.basketNameHint) },
                singleLine = true,
                isError = errorMsg != null,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("basket_name_input")
            )
            if (errorMsg != null) {
                Text(errorMsg!!, color = RoseError, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("${s.storeNameLabel} (${s.optional})") },
                placeholder = { Text(s.storeNameHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = Formatters.normalizeDigitsToAscii(it) },
                label = {
                    Text("${s.estimatedBudgetLabel} (${currencyUnitLabel(currencyUnit, language)})")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("${s.noteLabel} (${s.optional})") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.cancel)
                }
                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            errorMsg = s.validationValidName
                            return@Button
                        }
                        val budgetToman = Formatters.parseTomanInput(budgetText, currencyUnit) ?: 0L
                        onSave(name.trim(), storeName.trim(), note.trim(), budgetToman)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_basket_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketItemFormSheet(
    existingItem: BasketItem?,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    onSave: (name: String, quantity: Int, unitPriceToman: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingItem?.name ?: "") }
    var quantity by remember { mutableIntStateOf(existingItem?.quantity ?: 1) }
    var priceText by remember {
        mutableStateOf(
            existingItem?.unitPriceToman?.takeIf { it > 0L }
                ?.let { Formatters.displayRawAmount(it, currencyUnit) } ?: ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val unitPriceToman = Formatters.parseTomanInput(priceText, currencyUnit) ?: 0L
    val computedTotal = unitPriceToman * quantity.toLong()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingItem == null) s.addItem else s.editItem,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text(s.itemNameLabel) },
                placeholder = { Text(s.itemNameHint) },
                singleLine = true,
                isError = errorMsg != null,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_name_input")
            )
            if (errorMsg != null) {
                Text(errorMsg!!, color = RoseError, style = MaterialTheme.typography.bodySmall)
            }

            // Quantity stepper row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.quantityLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { if (quantity > 1) quantity-- },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("item_qty_minus")
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "-", modifier = Modifier.size(20.dp))
                        }
                    }
                    Text(
                        text = Formatters.toLocalizedDigits(quantity.toString(), language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Surface(
                        onClick = { quantity++ },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("item_qty_plus")
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "+",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = Formatters.normalizeDigitsToAscii(it) },
                label = {
                    Text("${s.unitPriceLabel} (${currencyUnitLabel(currencyUnit, language)})")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_price_input")
            )

            // Live calculated line total pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.lineTotalLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = Formatters.formatMoney(computedTotal, currencyUnit, language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.cancel)
                }
                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            errorMsg = s.validationValidName
                            return@Button
                        }
                        onSave(name.trim(), quantity, unitPriceToman)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_item_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormSheet(
    existingExpense: Expense?,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    onSave: (title: String, amountToman: Long, category: ExpenseCategory, dateMillis: Long, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(existingExpense?.title ?: "") }
    var amountText by remember {
        mutableStateOf(
            existingExpense?.amountToman?.takeIf { it > 0L }
                ?.let { Formatters.displayRawAmount(it, currencyUnit) } ?: ""
        )
    }
    var category by remember { mutableStateOf(existingExpense?.category ?: ExpenseCategory.GROCERIES) }
    var dateMillis by remember { mutableLongStateOf(existingExpense?.dateMillis ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(existingExpense?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingExpense == null) s.addExpense else s.editExpense,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = Formatters.normalizeDigitsToAscii(it)
                    errorMsg = null
                },
                label = {
                    Text("${s.amountLabel} (${currencyUnitLabel(currencyUnit, language)})")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_amount_input")
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text(s.expenseTitleLabel) },
                placeholder = { Text(s.expenseTitleHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_title_input")
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = RoseError, style = MaterialTheme.typography.bodySmall)
            }

            Text(
                text = s.categoryLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    val selected = cat == category
                    FilterChip(
                        selected = selected,
                        onClick = { category = cat },
                        label = { Text(cat.label(language), style = MaterialTheme.typography.labelMedium) },
                        leadingIcon = {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (selected) cat.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.color.copy(alpha = 0.14f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Surface(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = s.pickDate,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(s.dateLabel, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = Formatters.formatDate(dateMillis, language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("${s.noteLabel} (${s.optional})") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.cancel)
                }
                Button(
                    onClick = {
                        val amountToman = Formatters.parseTomanInput(amountText, currencyUnit)
                        if (amountToman == null || amountToman <= 0L) {
                            errorMsg = s.validationValidAmount
                            return@Button
                        }
                        if (title.trim().isEmpty()) {
                            errorMsg = s.validationRequiredTitle
                            return@Button
                        }
                        onSave(title.trim(), amountToman, category, dateMillis, note.trim())
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_expense_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.save)
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text(s.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(s.cancel) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun SetBudgetDialog(
    currentBudgetToman: Long,
    currencyUnit: CurrencyUnit,
    language: AppLanguage,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    var input by remember {
        mutableStateOf(
            if (currentBudgetToman > 0L) Formatters.displayRawAmount(currentBudgetToman, currencyUnit) else ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(s.monthlyBudgetSummary, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = Formatters.normalizeDigitsToAscii(it)
                        errorMsg = null
                    },
                    label = {
                        Text("${s.amountLabel} (${currencyUnitLabel(currencyUnit, language)})")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMsg != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_amount_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = RoseError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = Formatters.parseTomanInput(input, currencyUnit)
                    if (amount == null || amount < 0L) {
                        errorMsg = s.validationValidAmount
                        return@Button
                    }
                    onSave(amount)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_budget_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
fun SetupPinDialog(
    language: AppLanguage,
    onSavePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(s.setupPinTitle, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        val clean = Formatters.normalizeDigitsToAscii(it).take(4)
                        pin = clean
                        errorMsg = null
                    },
                    label = { Text(s.enterNewPin) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_input_new")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        val clean = Formatters.normalizeDigitsToAscii(it).take(4)
                        confirmPin = clean
                        errorMsg = null
                    },
                    label = { Text(s.confirmNewPin) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_input_confirm")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = RoseError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin.length != 4) {
                        errorMsg = s.pinLengthError
                        return@Button
                    }
                    if (pin != confirmPin) {
                        errorMsg = s.pinMismatchError
                        return@Button
                    }
                    onSavePin(pin)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_pin_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionSheet(
    isPremium: Boolean,
    language: AppLanguage,
    onSetPremium: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val s = stringsFor(language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val freeFeatures = if (language == AppLanguage.FA) listOf(
        "سبدهای خرید نامحدود و محاسبه خودکار",
        "ثبت، ویرایش، جست‌وجو و فیلتر هزینه‌ها",
        "گزارش ماهانه و مقایسه ۳ ماه اخیر",
        "پشتیبان‌گیری محلی و قفل رمزی ۴ رقمی"
    ) else listOf(
        "Unlimited shopping baskets with auto-totals",
        "Expense logging, search & category filters",
        "Monthly breakdown & 3-month comparison",
        "Local JSON backup & optional PIN lock"
    )
    val proFeatures = if (language == AppLanguage.FA) listOf(
        "مقایسه پیشرفته ۶ ماهه و تحلیل روند بلندمدت",
        "گزارش‌های تحلیلی گسترده‌تر و نشان ویژه",
        "آماده برای همگام‌سازی خانوادگی در نسخه‌های آتی"
    ) else listOf(
        "Extended 6-month trend comparison chart",
        "Expanded insights & Pro account badge",
        "Prepared for future family sync features"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PremiumGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = PremiumGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = s.subscriptionTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = s.subscriptionDisclaimer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = s.freeFeaturesTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            freeFeatures.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(feat, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = s.premiumFeaturesTitle,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFB45309)
            )
            proFeatures.forEach { feat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.WorkspacePremium,
                        null,
                        tint = PremiumGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(feat, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (!isPremium) {
                Button(
                    onClick = { onSetPremium(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("enable_premium_demo_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PremiumGold,
                        contentColor = Color(0xFF0F172A)
                    )
                ) {
                    Text(s.activatePremiumDemo, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = { onSetPremium(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("disable_premium_demo_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(s.revertToFree)
                }
            }
        }
    }
}
