package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "baskets")
data class BasketEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val storeName: String = "",
    val note: String = "",
    val estimatedBudgetToman: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "basket_items",
    foreignKeys = [
        ForeignKey(
            entity = BasketEntity::class,
            parentColumns = ["id"],
            childColumns = ["basketId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["basketId"])]
)
data class BasketItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val basketId: Long,
    val name: String,
    val quantity: Int = 1,
    val unitPriceToman: Long = 0L,
    val isPurchased: Boolean = false
)

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["yearMonth"]), Index(value = ["categoryId"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amountToman: Long,
    val categoryId: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val yearMonth: String,
    val note: String = "",
    val sourceBasketId: Long? = null
)

data class BasketWithItemsRelation(
    @Embedded val basket: BasketEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "basketId"
    )
    val items: List<BasketItemEntity>
)
