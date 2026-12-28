package com.example.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CatBills
import com.example.ui.theme.CatClothing
import com.example.ui.theme.CatEducation
import com.example.ui.theme.CatGroceries
import com.example.ui.theme.CatHealth
import com.example.ui.theme.CatLeisure
import com.example.ui.theme.CatOther
import com.example.ui.theme.CatTransport

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AppLanguage(val isRtl: Boolean) {
    FA(true),
    EN(false)
}

enum class CurrencyUnit(val multiplierFromToman: Long) {
    TOMAN(1L),
    RIAL(10L)
}

enum class ExpenseCategory(
    val id: String,
    val labelFa: String,
    val labelEn: String,
    val icon: ImageVector,
    val color: Color
) {
    GROCERIES("groceries", "خوراک و خرید روزانه", "Groceries & Food", Icons.Rounded.ShoppingBasket, CatGroceries),
    TRANSPORT("transport", "حمل‌ونقل", "Transport", Icons.Rounded.DirectionsBus, CatTransport),
    BILLS("bills", "قبوض و منزل", "Bills & Home", Icons.Rounded.Home, CatBills),
    HEALTH("health", "سلامت و دارو", "Health & Medical", Icons.Rounded.LocalHospital, CatHealth),
    CLOTHING("clothing", "پوشاک", "Clothing", Icons.Rounded.Checkroom, CatClothing),
    LEISURE("leisure", "تفریح و رستوران", "Dining & Leisure", Icons.Rounded.Restaurant, CatLeisure),
    EDUCATION("education", "آموزش", "Education", Icons.Rounded.School, CatEducation),
    OTHER("other", "سایر", "Other", Icons.Rounded.MoreHoriz, CatOther);

    fun label(language: AppLanguage): String =
        if (language == AppLanguage.FA) labelFa else labelEn

    companion object {
        fun fromId(id: String): ExpenseCategory =
            entries.firstOrNull { it.id == id } ?: OTHER
    }
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.FA,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val monthlyBudgetToman: Long = 0L,
    val onboardingDismissed: Boolean = false,
    val budgetAlertEnabled: Boolean = true,
    val shoppingReminderEnabled: Boolean = true,
    val budgetWarningPercent: Int = 80,
    val pinLockEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val isPremium: Boolean = false,
    val lastBackupMillis: Long = 0L
)

data class Basket(
    val id: Long = 0L,
    val name: String,
    val storeName: String = "",
    val note: String = "",
    val estimatedBudgetToman: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BasketItem(
    val id: Long = 0L,
    val basketId: Long,
    val name: String,
    val quantity: Int = 1,
    val unitPriceToman: Long = 0L,
    val isPurchased: Boolean = false
) {
    val lineTotalToman: Long
        get() = unitPriceToman * quantity.toLong()
}

data class BasketSummary(
    val basket: Basket,
    val items: List<BasketItem>
) {
    val itemCount: Int get() = items.size
    val purchasedCount: Int get() = items.count { it.isPurchased }
    val remainingCount: Int get() = itemCount - purchasedCount
    val totalToman: Long get() = items.sumOf { it.lineTotalToman }
    val purchasedTotalToman: Long get() = items.filter { it.isPurchased }.sumOf { it.lineTotalToman }
    val remainingTotalToman: Long get() = totalToman - purchasedTotalToman
    val progress: Float get() = if (itemCount == 0) 0f else purchasedCount.toFloat() / itemCount.toFloat()
    val isCompleted: Boolean get() = itemCount > 0 && purchasedCount == itemCount
}

data class Expense(
    val id: Long = 0L,
    val title: String,
    val amountToman: Long,
    val category: ExpenseCategory,
    val dateMillis: Long = System.currentTimeMillis(),
    val yearMonth: String,
    val note: String = "",
    val sourceBasketId: Long? = null
)

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val totalToman: Long,
    val count: Int,
    val sharePercent: Float
)

data class MonthlyBar(
    val yearMonth: String,
    val label: String,
    val totalToman: Long,
    val isCurrent: Boolean
)

enum class AlertSeverity { INFO, WARNING, DANGER }

data class HomeAlert(
    val id: String,
    val title: String,
    val message: String,
    val severity: AlertSeverity,
    val actionTarget: String? = null
)
