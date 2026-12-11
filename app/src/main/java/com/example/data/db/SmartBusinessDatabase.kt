package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.AccountTransactionEntity
import com.example.data.local.BusinessDao
import com.example.data.local.BusinessTypeConverters
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.PurchaseItemEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.ShopProfileEntity
import com.example.data.local.StockMovementEntity

@Database(
  entities = [
    ProductEntity::class,
    PartyEntity::class,
    SaleEntity::class,
    SaleItemEntity::class,
    PurchaseEntity::class,
    PurchaseItemEntity::class,
    StockMovementEntity::class,
    AccountTransactionEntity::class,
    ShopProfileEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(BusinessTypeConverters::class)
abstract class SmartBusinessDatabase : RoomDatabase() {
  abstract fun businessDao(): BusinessDao

  companion object {
    @Volatile private var INSTANCE: SmartBusinessDatabase? = null

    fun getInstance(context: Context): SmartBusinessDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                SmartBusinessDatabase::class.java,
                "smart_business_bd.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
