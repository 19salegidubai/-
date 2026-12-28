package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.BasketEntity
import com.example.data.local.entity.BasketItemEntity
import com.example.data.local.entity.BasketWithItemsRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface BasketDao {
    @Transaction
    @Query("SELECT * FROM baskets ORDER BY updatedAt DESC")
    fun observeAllBasketsWithItems(): Flow<List<BasketWithItemsRelation>>

    @Transaction
    @Query("SELECT * FROM baskets WHERE id = :basketId")
    fun observeBasketWithItems(basketId: Long): Flow<BasketWithItemsRelation?>

    @Transaction
    @Query("SELECT * FROM baskets ORDER BY updatedAt DESC")
    suspend fun getAllBasketsWithItemsOnce(): List<BasketWithItemsRelation>

    @Transaction
    @Query("SELECT * FROM baskets WHERE id = :basketId")
    suspend fun getBasketWithItemsOnce(basketId: Long): BasketWithItemsRelation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBasket(basket: BasketEntity): Long

    @Update
    suspend fun updateBasket(basket: BasketEntity)

    @Query("UPDATE baskets SET updatedAt = :timestamp WHERE id = :basketId")
    suspend fun touchBasket(basketId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM baskets WHERE id = :basketId")
    suspend fun deleteBasketById(basketId: Long)

    @Query("DELETE FROM baskets")
    suspend fun deleteAllBaskets()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: BasketItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<BasketItemEntity>)

    @Update
    suspend fun updateItem(item: BasketItemEntity)

    @Query("UPDATE basket_items SET isPurchased = :purchased WHERE id = :itemId")
    suspend fun setItemPurchased(itemId: Long, purchased: Boolean)

    @Query("DELETE FROM basket_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)
}
