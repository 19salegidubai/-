package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.BasketDao
import com.example.data.local.dao.ExpenseDao
import com.example.data.local.entity.BasketEntity
import com.example.data.local.entity.BasketItemEntity
import com.example.data.local.entity.ExpenseEntity

@Database(
    entities = [
        BasketEntity::class,
        BasketItemEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SabadchiDatabase : RoomDatabase() {
    abstract fun basketDao(): BasketDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var instance: SabadchiDatabase? = null

        fun getInstance(context: Context): SabadchiDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SabadchiDatabase::class.java,
                    "sabadchi_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
