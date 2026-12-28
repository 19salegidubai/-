package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SabadchiRepository
import com.example.domain.model.AlertSeverity
import com.example.domain.model.AppLanguage
import com.example.domain.model.Basket
import com.example.domain.model.BasketItem
import com.example.domain.model.BasketSummary
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.HomeAlert
import com.example.domain.model.MonthlyBar
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.ui.localization.stringsFor
import com.example.util.Formatters
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SabadchiUiState(
    val settings: UserSettings = UserSettings(),
    val baskets: List<BasketSummary> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val selectedReportMonth: String = Formatters.currentYearMonth(),
    val isUnlocked: Boolean = false,
    val isLoading: Boolean = true
) {
    val currentMonthKey: String get() = Formatters.currentYearMonth()

    val currentMonthExpenses: List<Expense>
        get() = expenses.filter { it.yearMonth == currentMonthKey }

    val currentMonthTotalToman: Long
        get() = currentMonthExpenses.sumOf { it.amountToman }

    val remainingBudgetToman: Long
        get() = settings.monthlyBudgetToman - currentMonthTotalToman

    val budgetUsedRatio: Float
        get() = if (settings.monthlyBudgetToman <= 0L) 0f
        else (currentMonthTotalToman.toFloat() / settings.monthlyBudgetToman.toFloat()).coerceAtLeast(0f)

    val budgetUsedPercent: Int
        get() = if (settings.monthlyBudgetToman <= 0L) 0
        else ((currentMonthTotalToman * 100L) / settings.monthlyBudgetToman).toInt()

    val homeAlerts: List<HomeAlert>
        get() {
            val s = stringsFor(settings.language)
            val alerts = mutableListOf<HomeAlert>()
            if (settings.budgetAlertEnabled) {
                if (settings.monthlyBudgetToman <= 0L) {
                    alerts.add(
                        HomeAlert(
                            id = "no_budget",
                            title = s.alertSetBudgetTitle,
                            message = s.alertSetBudgetMsg,
                            severity = AlertSeverity.INFO,
                            actionTarget = "set_budget"
                        )
                    )
                } else if (currentMonthTotalToman > settings.monthlyBudgetToman) {
                    alerts.add(
                        HomeAlert(
                            id = "over_budget",
                            title = s.alertOverBudgetTitle,
                            message = s.alertOverBudgetMsg,
                            severity = AlertSeverity.DANGER,
                            actionTarget = "reports"
                        )
                    )
                } else if (budgetUsedPercent >= settings.budgetWarningPercent) {
                    alerts.add(
                        HomeAlert(
                            id = "near_budget",
                            title = s.alertNearBudgetTitle,
                            message = s.alertNearBudgetMsg,
                            severity = AlertSeverity.WARNING,
                            actionTarget = "reports"
                        )
                    )
                }
            }
            if (settings.shoppingReminderEnabled) {
                val pendingCount = baskets.sumOf { it.remainingCount }
                if (pendingCount > 0) {
                    val countStr = Formatters.toLocalizedDigits(pendingCount.toString(), settings.language)
                    alerts.add(
                        HomeAlert(
                            id = "pending_items",
                            title = "${s.alertPendingItemsTitle} ($countStr)",
                            message = s.alertPendingItemsMsg,
                            severity = AlertSeverity.INFO,
                            actionTarget = "baskets"
                        )
                    )
                }
            }
            return alerts
        }

    // Report computations for selectedReportMonth
    val reportMonthExpenses: List<Expense>
        get() = expenses.filter { it.yearMonth == selectedReportMonth }

    val reportMonthTotalToman: Long
        get() = reportMonthExpenses.sumOf { it.amountToman }

    val reportAverageDailyToman: Long
        get() {
            val days = Formatters.daysElapsedForYearMonth(selectedReportMonth)
            return reportMonthTotalToman / days.toLong()
        }

    val categoryBreakdowns: List<CategoryBreakdown>
        get() {
            val total = reportMonthTotalToman
            if (total <= 0L) return emptyList()
            return reportMonthExpenses
                .groupBy { it.category }
                .map { (cat, items) ->
                    val sum = items.sumOf { it.amountToman }
                    CategoryBreakdown(
                        category = cat,
                        totalToman = sum,
                        count = items.size,
                        sharePercent = (sum.toFloat() / total.toFloat()) * 100f
                    )
                }
                .sortedByDescending { it.totalToman }
        }

    val monthlyBars: List<MonthlyBar>
        get() {
            val count = if (settings.isPremium) 6 else 3
            val months = Formatters.recentYearMonths(count)
            return months.map { ym ->
                val sum = expenses.filter { it.yearMonth == ym }.sumOf { it.amountToman }
                MonthlyBar(
                    yearMonth = ym,
                    label = Formatters.formatYearMonthLabel(ym, settings.language, short = true),
                    totalToman = sum,
                    isCurrent = ym == selectedReportMonth
                )
            }
        }

    val previousMonthTotalToman: Long
        get() {
            val prevYm = Formatters.previousYearMonth(selectedReportMonth)
            return expenses.filter { it.yearMonth == prevYm }.sumOf { it.amountToman }
        }
}

class SabadchiViewModel(
    private val repository: SabadchiRepository
) : ViewModel() {

    private val _selectedReportMonth = MutableStateFlow(Formatters.currentYearMonth())
    private val _isUnlocked = MutableStateFlow(false)
    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _pinError = MutableStateFlow(false)
    val pinError: StateFlow<Boolean> = _pinError.asStateFlow()

    val uiState: StateFlow<SabadchiUiState> = combine(
        repository.settingsFlow,
        repository.basketsFlow,
        repository.expensesFlow,
        _selectedReportMonth,
        _isUnlocked
    ) { settings, baskets, expenses, reportMonth, unlocked ->
        SabadchiUiState(
            settings = settings,
            baskets = baskets,
            expenses = expenses,
            selectedReportMonth = reportMonth,
            isUnlocked = if (!settings.pinLockEnabled) true else unlocked,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SabadchiUiState()
    )

    private fun currentStrings() = stringsFor(uiState.value.settings.language)

    private fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    // Report month switching
    fun selectReportMonth(yearMonth: String) {
        _selectedReportMonth.value = yearMonth
    }

    // PIN Lock
    fun verifyPin(enteredPin: String) {
        val settings = uiState.value.settings
        val ok = SecurityUtils.verifyPin(enteredPin, settings.pinSalt, settings.pinHash)
        if (ok) {
            _pinError.value = false
            _isUnlocked.value = true
        } else {
            _pinError.value = true
        }
    }

    fun clearPinError() {
        _pinError.value = false
    }

    fun setPin(newPin: String) {
        viewModelScope.launch {
            repository.setPin(newPin)
            _isUnlocked.value = true
            emitToast(currentStrings().pinSavedMsg)
        }
    }

    fun disablePin() {
        viewModelScope.launch {
            repository.disablePin()
            _isUnlocked.value = true
            emitToast(currentStrings().pinDisabledMsg)
        }
    }

    // Basket Actions
    fun createBasket(
        name: String,
        storeName: String,
        note: String,
        estimatedBudgetToman: Long,
        onCreated: ((Long) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val id = repository.createBasket(name, storeName, note, estimatedBudgetToman)
            emitToast(currentStrings().basketSavedMsg)
            onCreated?.invoke(id)
        }
    }

    fun updateBasket(basket: Basket) {
        viewModelScope.launch {
            repository.updateBasket(basket)
            emitToast(currentStrings().basketSavedMsg)
        }
    }

    fun deleteBasket(basketId: Long, onDeleted: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteBasket(basketId)
            emitToast(currentStrings().basketDeletedMsg)
            onDeleted?.invoke()
        }
    }

    fun duplicateBasket(basketId: Long) {
        viewModelScope.launch {
            val suffix = currentStrings().copySuffix
            val newId = repository.duplicateBasket(basketId, suffix)
            if (newId != null) {
                emitToast(currentStrings().basketDuplicatedMsg)
            }
        }
    }

    fun addBasketItem(
        basketId: Long,
        name: String,
        quantity: Int,
        unitPriceToman: Long
    ) {
        viewModelScope.launch {
            repository.addBasketItem(basketId, name, quantity, unitPriceToman)
            emitToast(currentStrings().itemSavedMsg)
        }
    }

    fun updateBasketItem(item: BasketItem) {
        viewModelScope.launch {
            repository.updateBasketItem(item)
            emitToast(currentStrings().itemSavedMsg)
        }
    }

    fun toggleBasketItemPurchased(basketId: Long, itemId: Long, purchased: Boolean) {
        viewModelScope.launch {
            repository.toggleBasketItemPurchased(basketId, itemId, purchased)
        }
    }

    fun deleteBasketItem(basketId: Long, itemId: Long) {
        viewModelScope.launch {
            repository.deleteBasketItem(basketId, itemId)
            emitToast(currentStrings().itemDeletedMsg)
        }
    }

    fun logBasketAsExpense(summary: BasketSummary) {
        val amount = if (summary.purchasedTotalToman > 0L) {
            summary.purchasedTotalToman
        } else {
            summary.totalToman
        }
        if (amount <= 0L) return
        viewModelScope.launch {
            repository.addExpense(
                title = summary.basket.name,
                amountToman = amount,
                category = ExpenseCategory.GROCERIES,
                dateMillis = System.currentTimeMillis(),
                note = summary.basket.storeName,
                sourceBasketId = summary.basket.id
            )
            emitToast(currentStrings().logBasketExpenseSuccess)
        }
    }

    // Expense Actions
    fun addExpense(
        title: String,
        amountToman: Long,
        category: ExpenseCategory,
        dateMillis: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.addExpense(title, amountToman, category, dateMillis, note)
            emitToast(currentStrings().expenseSavedMsg)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
            emitToast(currentStrings().expenseSavedMsg)
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
            emitToast(currentStrings().expenseDeletedMsg)
        }
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setCurrencyUnit(unit: CurrencyUnit) {
        viewModelScope.launch { repository.setCurrencyUnit(unit) }
    }

    fun setMonthlyBudgetToman(amountToman: Long) {
        viewModelScope.launch {
            repository.setMonthlyBudgetToman(amountToman)
            val msg = if (uiState.value.settings.language == AppLanguage.FA) {
                "بودجه ماهانه ذخیره شد"
            } else {
                "Monthly budget saved"
            }
            emitToast(msg)
        }
    }

    fun dismissOnboarding() {
        viewModelScope.launch { repository.dismissOnboarding() }
    }

    fun setBudgetAlertEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setBudgetAlertEnabled(enabled) }
    }

    fun setShoppingReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setShoppingReminderEnabled(enabled) }
    }

    fun setPremium(enabled: Boolean) {
        viewModelScope.launch { repository.setPremium(enabled) }
    }

    // Backup & Restore
    suspend fun buildBackupJson(): String = repository.exportBackupJson()

    fun notifyBackupExportResult(success: Boolean) {
        val s = currentStrings()
        emitToast(if (success) s.backupExportSuccess else s.backupExportError)
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(json)
            val s = currentStrings()
            emitToast(if (ok) s.backupImportSuccess else s.backupImportError)
        }
    }

    fun buildShareBasketText(summary: BasketSummary): String {
        val settings = uiState.value.settings
        val s = stringsFor(settings.language)
        val sb = StringBuilder()
        sb.append("🛒 ${summary.basket.name}")
        if (summary.basket.storeName.isNotBlank()) {
            sb.append(" — ${summary.basket.storeName}")
        }
        sb.append("\n")
        sb.append("──────────────\n")
        for (item in summary.items) {
            val mark = if (item.isPurchased) "✅" else "⬜"
            val qtyStr = Formatters.toLocalizedDigits(item.quantity.toString(), settings.language)
            val pricePart = if (item.unitPriceToman > 0L) {
                " • ${Formatters.formatMoney(item.lineTotalToman, settings.currencyUnit, settings.language)}"
            } else ""
            sb.append("$mark ${item.name} ($qtyStr×)$pricePart\n")
        }
        sb.append("──────────────\n")
        sb.append(
            "${s.basketTotalLabel}: ${
                Formatters.formatMoney(summary.totalToman, settings.currencyUnit, settings.language)
            }"
        )
        return sb.toString()
    }

    class Factory(private val repository: SabadchiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SabadchiViewModel(repository) as T
        }
    }
}
