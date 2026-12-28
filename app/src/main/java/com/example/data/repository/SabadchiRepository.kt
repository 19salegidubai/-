package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.SabadchiDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.entity.BasketEntity
import com.example.data.local.entity.BasketItemEntity
import com.example.data.local.entity.BasketWithItemsRelation
import com.example.data.local.entity.ExpenseEntity
import com.example.domain.model.AppLanguage
import com.example.domain.model.Basket
import com.example.domain.model.BasketItem
import com.example.domain.model.BasketSummary
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class SabadchiRepository(
    private val database: SabadchiDatabase,
    private val preferences: UserPreferencesDataStore
) {
    private val basketDao = database.basketDao()
    private val expenseDao = database.expenseDao()

    val settingsFlow: Flow<UserSettings> = preferences.settingsFlow

    val basketsFlow: Flow<List<BasketSummary>> = basketDao.observeAllBasketsWithItems()
        .map { list -> list.map { it.toDomain() } }

    fun observeBasket(basketId: Long): Flow<BasketSummary?> =
        basketDao.observeBasketWithItems(basketId).map { it?.toDomain() }

    val expensesFlow: Flow<List<Expense>> = expenseDao.observeAllExpenses()
        .map { list -> list.map { it.toDomain() } }

    suspend fun createBasket(
        name: String,
        storeName: String,
        note: String,
        estimatedBudgetToman: Long
    ): Long {
        val now = System.currentTimeMillis()
        return basketDao.insertBasket(
            BasketEntity(
                name = name.trim(),
                storeName = storeName.trim(),
                note = note.trim(),
                estimatedBudgetToman = estimatedBudgetToman.coerceAtLeast(0L),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateBasket(basket: Basket) {
        basketDao.updateBasket(
            BasketEntity(
                id = basket.id,
                name = basket.name.trim(),
                storeName = basket.storeName.trim(),
                note = basket.note.trim(),
                estimatedBudgetToman = basket.estimatedBudgetToman.coerceAtLeast(0L),
                createdAt = basket.createdAt,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBasket(basketId: Long) {
        basketDao.deleteBasketById(basketId)
    }

    suspend fun duplicateBasket(basketId: Long, copySuffix: String): Long? {
        return database.withTransaction {
            val original = basketDao.getBasketWithItemsOnce(basketId) ?: return@withTransaction null
            val now = System.currentTimeMillis()
            val newId = basketDao.insertBasket(
                original.basket.copy(
                    id = 0L,
                    name = "${original.basket.name} ($copySuffix)",
                    createdAt = now,
                    updatedAt = now
                )
            )
            if (original.items.isNotEmpty()) {
                val copiedItems = original.items.map { item ->
                    item.copy(
                        id = 0L,
                        basketId = newId,
                        isPurchased = false
                    )
                }
                basketDao.insertItems(copiedItems)
            }
            newId
        }
    }

    suspend fun addBasketItem(
        basketId: Long,
        name: String,
        quantity: Int,
        unitPriceToman: Long
    ) {
        database.withTransaction {
            basketDao.insertItem(
                BasketItemEntity(
                    basketId = basketId,
                    name = name.trim(),
                    quantity = quantity.coerceAtLeast(1),
                    unitPriceToman = unitPriceToman.coerceAtLeast(0L),
                    isPurchased = false
                )
            )
            basketDao.touchBasket(basketId)
        }
    }

    suspend fun updateBasketItem(item: BasketItem) {
        database.withTransaction {
            basketDao.updateItem(
                BasketItemEntity(
                    id = item.id,
                    basketId = item.basketId,
                    name = item.name.trim(),
                    quantity = item.quantity.coerceAtLeast(1),
                    unitPriceToman = item.unitPriceToman.coerceAtLeast(0L),
                    isPurchased = item.isPurchased
                )
            )
            basketDao.touchBasket(item.basketId)
        }
    }

    suspend fun toggleBasketItemPurchased(basketId: Long, itemId: Long, purchased: Boolean) {
        database.withTransaction {
            basketDao.setItemPurchased(itemId, purchased)
            basketDao.touchBasket(basketId)
        }
    }

    suspend fun deleteBasketItem(basketId: Long, itemId: Long) {
        database.withTransaction {
            basketDao.deleteItemById(itemId)
            basketDao.touchBasket(basketId)
        }
    }

    suspend fun addExpense(
        title: String,
        amountToman: Long,
        category: ExpenseCategory,
        dateMillis: Long,
        note: String,
        sourceBasketId: Long? = null
    ): Long {
        val ym = Formatters.yearMonthFromMillis(dateMillis)
        return expenseDao.insertExpense(
            ExpenseEntity(
                title = title.trim(),
                amountToman = amountToman.coerceAtLeast(0L),
                categoryId = category.id,
                dateMillis = dateMillis,
                yearMonth = ym,
                note = note.trim(),
                sourceBasketId = sourceBasketId
            )
        )
    }

    suspend fun updateExpense(expense: Expense) {
        val ym = Formatters.yearMonthFromMillis(expense.dateMillis)
        expenseDao.updateExpense(
            ExpenseEntity(
                id = expense.id,
                title = expense.title.trim(),
                amountToman = expense.amountToman.coerceAtLeast(0L),
                categoryId = expense.category.id,
                dateMillis = expense.dateMillis,
                yearMonth = ym,
                note = expense.note.trim(),
                sourceBasketId = expense.sourceBasketId
            )
        )
    }

    suspend fun deleteExpense(expenseId: Long) {
        expenseDao.deleteExpenseById(expenseId)
    }

    // Settings
    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)
    suspend fun setCurrencyUnit(unit: CurrencyUnit) = preferences.setCurrencyUnit(unit)
    suspend fun setMonthlyBudgetToman(amount: Long) = preferences.setMonthlyBudgetToman(amount)
    suspend fun dismissOnboarding() = preferences.setOnboardingDismissed(true)
    suspend fun setBudgetAlertEnabled(enabled: Boolean) = preferences.setBudgetAlertEnabled(enabled)
    suspend fun setShoppingReminderEnabled(enabled: Boolean) = preferences.setShoppingReminderEnabled(enabled)
    suspend fun setPin(pin: String) = preferences.setPin(pin)
    suspend fun disablePin() = preferences.disablePin()
    suspend fun setPremium(isPremium: Boolean) = preferences.setPremium(isPremium)

    // Backup & Restore JSON
    suspend fun exportBackupJson(): String {
        val settings = preferences.settingsFlow.first()
        val baskets = basketDao.getAllBasketsWithItemsOnce()
        val expenses = expenseDao.getAllExpensesOnce()

        val root = JSONObject()
        root.put("app", "Sabadchi")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val settingsObj = JSONObject().apply {
            put("monthlyBudgetToman", settings.monthlyBudgetToman)
            put("currencyUnit", settings.currencyUnit.name)
            put("language", settings.language.name)
            put("themeMode", settings.themeMode.name)
            put("budgetAlertEnabled", settings.budgetAlertEnabled)
            put("shoppingReminderEnabled", settings.shoppingReminderEnabled)
            put("budgetWarningPercent", settings.budgetWarningPercent)
        }
        root.put("settings", settingsObj)

        val basketsArr = JSONArray()
        for (bw in baskets) {
            val bObj = JSONObject().apply {
                put("name", bw.basket.name)
                put("storeName", bw.basket.storeName)
                put("note", bw.basket.note)
                put("estimatedBudgetToman", bw.basket.estimatedBudgetToman)
                put("createdAt", bw.basket.createdAt)
                put("updatedAt", bw.basket.updatedAt)
                val itemsArr = JSONArray()
                for (item in bw.items) {
                    itemsArr.put(JSONObject().apply {
                        put("name", item.name)
                        put("quantity", item.quantity)
                        put("unitPriceToman", item.unitPriceToman)
                        put("isPurchased", item.isPurchased)
                    })
                }
                put("items", itemsArr)
            }
            basketsArr.put(bObj)
        }
        root.put("baskets", basketsArr)

        val expensesArr = JSONArray()
        for (exp in expenses) {
            expensesArr.put(JSONObject().apply {
                put("title", exp.title)
                put("amountToman", exp.amountToman)
                put("categoryId", exp.categoryId)
                put("dateMillis", exp.dateMillis)
                put("yearMonth", exp.yearMonth)
                put("note", exp.note)
            })
        }
        root.put("expenses", expensesArr)

        preferences.setLastBackupMillis(System.currentTimeMillis())
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Boolean {
        return runCatching {
            val root = JSONObject(jsonText)
            if (root.optString("app") != "Sabadchi") return@runCatching false

            val settingsObj = root.optJSONObject("settings")
            if (settingsObj != null) {
                preferences.setMonthlyBudgetToman(settingsObj.optLong("monthlyBudgetToman", 0L))
                runCatching { CurrencyUnit.valueOf(settingsObj.optString("currencyUnit")) }
                    .getOrNull()?.let { preferences.setCurrencyUnit(it) }
                runCatching { AppLanguage.valueOf(settingsObj.optString("language")) }
                    .getOrNull()?.let { preferences.setLanguage(it) }
                runCatching { ThemeMode.valueOf(settingsObj.optString("themeMode")) }
                    .getOrNull()?.let { preferences.setThemeMode(it) }
                preferences.setBudgetAlertEnabled(settingsObj.optBoolean("budgetAlertEnabled", true))
                preferences.setShoppingReminderEnabled(settingsObj.optBoolean("shoppingReminderEnabled", true))
                preferences.setBudgetWarningPercent(settingsObj.optInt("budgetWarningPercent", 80))
            }

            database.withTransaction {
                basketDao.deleteAllBaskets()
                expenseDao.deleteAllExpenses()

                val basketsArr = root.optJSONArray("baskets") ?: JSONArray()
                for (i in 0 until basketsArr.length()) {
                    val bObj = basketsArr.getJSONObject(i)
                    val newBasketId = basketDao.insertBasket(
                        BasketEntity(
                            name = bObj.optString("name", "سبد خرید"),
                            storeName = bObj.optString("storeName", ""),
                            note = bObj.optString("note", ""),
                            estimatedBudgetToman = bObj.optLong("estimatedBudgetToman", 0L),
                            createdAt = bObj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = bObj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                    val itemsArr = bObj.optJSONArray("items") ?: JSONArray()
                    val items = mutableListOf<BasketItemEntity>()
                    for (j in 0 until itemsArr.length()) {
                        val itObj = itemsArr.getJSONObject(j)
                        items.add(
                            BasketItemEntity(
                                basketId = newBasketId,
                                name = itObj.optString("name", ""),
                                quantity = itObj.optInt("quantity", 1).coerceAtLeast(1),
                                unitPriceToman = itObj.optLong("unitPriceToman", 0L).coerceAtLeast(0L),
                                isPurchased = itObj.optBoolean("isPurchased", false)
                            )
                        )
                    }
                    if (items.isNotEmpty()) basketDao.insertItems(items)
                }

                val expensesArr = root.optJSONArray("expenses") ?: JSONArray()
                val expenses = mutableListOf<ExpenseEntity>()
                for (i in 0 until expensesArr.length()) {
                    val eObj = expensesArr.getJSONObject(i)
                    val dateMs = eObj.optLong("dateMillis", System.currentTimeMillis())
                    expenses.add(
                        ExpenseEntity(
                            title = eObj.optString("title", ""),
                            amountToman = eObj.optLong("amountToman", 0L).coerceAtLeast(0L),
                            categoryId = eObj.optString("categoryId", ExpenseCategory.OTHER.id),
                            dateMillis = dateMs,
                            yearMonth = eObj.optString("yearMonth", Formatters.yearMonthFromMillis(dateMs)),
                            note = eObj.optString("note", "")
                        )
                    )
                }
                if (expenses.isNotEmpty()) expenseDao.insertExpenses(expenses)
            }
            true
        }.getOrDefault(false)
    }

    private fun BasketWithItemsRelation.toDomain(): BasketSummary = BasketSummary(
        basket = Basket(
            id = basket.id,
            name = basket.name,
            storeName = basket.storeName,
            note = basket.note,
            estimatedBudgetToman = basket.estimatedBudgetToman,
            createdAt = basket.createdAt,
            updatedAt = basket.updatedAt
        ),
        items = items.sortedBy { it.isPurchased }.map {
            BasketItem(
                id = it.id,
                basketId = it.basketId,
                name = it.name,
                quantity = it.quantity,
                unitPriceToman = it.unitPriceToman,
                isPurchased = it.isPurchased
            )
        }
    )

    private fun ExpenseEntity.toDomain(): Expense = Expense(
        id = id,
        title = title,
        amountToman = amountToman,
        category = ExpenseCategory.fromId(categoryId),
        dateMillis = dateMillis,
        yearMonth = yearMonth,
        note = note,
        sourceBasketId = sourceBasketId
    )
}
