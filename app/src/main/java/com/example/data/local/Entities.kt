package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.domain.AppLanguage
import com.example.domain.PartyType
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory

class BusinessTypeConverters {
  @TypeConverter fun fromChannel(value: PaymentChannel): String = value.name

  @TypeConverter
  fun toChannel(value: String): PaymentChannel =
    runCatching { PaymentChannel.valueOf(value) }.getOrDefault(PaymentChannel.CASH)

  @TypeConverter fun fromCategory(value: ProductCategory): String = value.name

  @TypeConverter
  fun toCategory(value: String): ProductCategory =
    runCatching { ProductCategory.valueOf(value) }.getOrDefault(ProductCategory.OTHER)

  @TypeConverter fun fromPartyType(value: PartyType): String = value.name

  @TypeConverter
  fun toPartyType(value: String): PartyType =
    runCatching { PartyType.valueOf(value) }.getOrDefault(PartyType.CUSTOMER)

  @TypeConverter fun fromLanguage(value: AppLanguage): String = value.name

  @TypeConverter
  fun toLanguage(value: String): AppLanguage =
    runCatching { AppLanguage.valueOf(value) }.getOrDefault(AppLanguage.BN)
}

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val brand: String = "",
  val sku: String,
  val category: ProductCategory = ProductCategory.OTHER,
  val unit: String = "পিস",
  val purchasePrice: Double = 0.0,
  val avgPurchaseCost: Double = 0.0,
  val sellingPrice: Double = 0.0,
  val stockQty: Double = 0.0,
  val lowStockThreshold: Double = 5.0,
  val warrantyMonths: Int = 0,
)

@Entity(tableName = "parties")
data class PartyEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val phone: String = "",
  val address: String = "",
  val notes: String = "",
  val partyType: PartyType = PartyType.CUSTOMER,
  val currentBalance: Double = 0.0,
)

@Entity(tableName = "sales")
data class SaleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val invoiceNumber: String,
  val customerId: Long,
  val customerName: String,
  val customerPhone: String = "",
  val subtotal: Double,
  val discount: Double,
  val totalAmount: Double,
  val paidAmount: Double,
  val dueAmount: Double,
  val totalProfit: Double,
  val paymentChannel: PaymentChannel,
  val isReturn: Boolean = false,
  val timestampMillis: Long,
)

@Entity(
  tableName = "sale_items",
  foreignKeys = [
    ForeignKey(
      entity = SaleEntity::class,
      parentColumns = ["id"],
      childColumns = ["saleId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["saleId"])],
)
data class SaleItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val saleId: Long,
  val productId: Long,
  val productName: String,
  val quantity: Double,
  val unitPrice: Double,
  val costPriceSnapshot: Double,
  val warrantyMonths: Int = 0,
)

@Entity(tableName = "purchases")
data class PurchaseEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val invoiceNumber: String,
  val supplierId: Long,
  val supplierName: String,
  val subtotal: Double,
  val discount: Double,
  val totalAmount: Double,
  val paidAmount: Double,
  val dueAmount: Double,
  val paymentChannel: PaymentChannel,
  val isReturn: Boolean = false,
  val timestampMillis: Long,
)

@Entity(
  tableName = "purchase_items",
  foreignKeys = [
    ForeignKey(
      entity = PurchaseEntity::class,
      parentColumns = ["id"],
      childColumns = ["purchaseId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["purchaseId"])],
)
data class PurchaseItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val purchaseId: Long,
  val productId: Long,
  val productName: String,
  val quantity: Double,
  val unitPrice: Double,
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val productId: Long,
  val productName: String,
  val movementType: String,
  val quantityDelta: Double,
  val reason: String,
  val timestampMillis: Long,
)

@Entity(tableName = "account_transactions")
data class AccountTransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val channel: PaymentChannel,
  val entryType: String,
  val amount: Double,
  val note: String,
  val referenceId: String,
  val isExpense: Boolean = false,
  val timestampMillis: Long,
)

@Entity(tableName = "shop_profile")
data class ShopProfileEntity(
  @PrimaryKey val id: Int = 1,
  val shopName: String = "ট্রাস্ট মোবাইল সার্ভিসিং এন্ড ট্রেনিং সেন্টার",
  val ownerName: String = "",
  val mobile: String = "",
  val address: String = "",
  val language: AppLanguage = AppLanguage.BN,
)
