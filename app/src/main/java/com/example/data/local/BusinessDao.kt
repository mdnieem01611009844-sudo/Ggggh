package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessDao {
  // Products
  @Query("SELECT * FROM products ORDER BY name ASC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: Long): ProductEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity): Long

  @Update
  suspend fun updateProduct(product: ProductEntity)

  @Query("DELETE FROM products WHERE id = :id")
  suspend fun deleteProductById(id: Long)

  // Parties (Customers & Suppliers)
  @Query("SELECT * FROM parties ORDER BY name ASC")
  fun observeParties(): Flow<List<PartyEntity>>

  @Query("SELECT * FROM parties WHERE id = :id LIMIT 1")
  suspend fun getPartyById(id: Long): PartyEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParty(party: PartyEntity): Long

  @Update
  suspend fun updateParty(party: PartyEntity)

  // Sales & Items
  @Query("SELECT * FROM sales ORDER BY timestampMillis DESC")
  fun observeSales(): Flow<List<SaleEntity>>

  @Query("SELECT * FROM sale_items WHERE saleId = :saleId ORDER BY id ASC")
  fun observeSaleItems(saleId: Long): Flow<List<SaleItemEntity>>

  @Insert
  suspend fun insertSale(sale: SaleEntity): Long

  @Insert
  suspend fun insertSaleItems(items: List<SaleItemEntity>)

  // Purchases & Items
  @Query("SELECT * FROM purchases ORDER BY timestampMillis DESC")
  fun observePurchases(): Flow<List<PurchaseEntity>>

  @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId ORDER BY id ASC")
  fun observePurchaseItems(purchaseId: Long): Flow<List<PurchaseItemEntity>>

  @Insert
  suspend fun insertPurchase(purchase: PurchaseEntity): Long

  @Insert
  suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)

  // Stock Movements
  @Query("SELECT * FROM stock_movements ORDER BY timestampMillis DESC LIMIT 200")
  fun observeStockMovements(): Flow<List<StockMovementEntity>>

  @Insert
  suspend fun insertStockMovement(movement: StockMovementEntity): Long

  // Cashbook / Account Transactions
  @Query("SELECT * FROM account_transactions ORDER BY timestampMillis DESC")
  fun observeAccountTransactions(): Flow<List<AccountTransactionEntity>>

  @Insert
  suspend fun insertAccountTransaction(tx: AccountTransactionEntity): Long

  @Query(
    "SELECT * FROM account_transactions WHERE referenceId = :referenceId AND entryType = :entryType LIMIT 1"
  )
  suspend fun findDuplicateTx(referenceId: String, entryType: String): AccountTransactionEntity?

  // Shop Profile
  @Query("SELECT * FROM shop_profile WHERE id = 1 LIMIT 1")
  fun observeShopProfile(): Flow<ShopProfileEntity?>

  @Query("SELECT * FROM shop_profile WHERE id = 1 LIMIT 1")
  suspend fun getShopProfileSnapshot(): ShopProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertShopProfile(profile: ShopProfileEntity)

  // Backup Snapshots
  @Query("SELECT * FROM products ORDER BY id ASC")
  suspend fun getAllProductsSnapshot(): List<ProductEntity>

  @Query("SELECT * FROM parties ORDER BY id ASC")
  suspend fun getAllPartiesSnapshot(): List<PartyEntity>

  @Query("SELECT * FROM sales ORDER BY id ASC")
  suspend fun getAllSalesSnapshot(): List<SaleEntity>

  @Query("SELECT * FROM sale_items ORDER BY id ASC")
  suspend fun getAllSaleItemsSnapshot(): List<SaleItemEntity>

  @Query("SELECT * FROM purchases ORDER BY id ASC")
  suspend fun getAllPurchasesSnapshot(): List<PurchaseEntity>

  @Query("SELECT * FROM purchase_items ORDER BY id ASC")
  suspend fun getAllPurchaseItemsSnapshot(): List<PurchaseItemEntity>

  @Query("SELECT * FROM stock_movements ORDER BY id ASC")
  suspend fun getAllStockMovementsSnapshot(): List<StockMovementEntity>

  @Query("SELECT * FROM account_transactions ORDER BY id ASC")
  suspend fun getAllAccountTransactionsSnapshot(): List<AccountTransactionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(items: List<ProductEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertParties(items: List<PartyEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSales(items: List<SaleEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSaleItemsBulk(items: List<SaleItemEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPurchases(items: List<PurchaseEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStockMovements(items: List<StockMovementEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAccountTransactions(items: List<AccountTransactionEntity>)

  @Query("DELETE FROM sale_items")
  suspend fun clearSaleItems()

  @Query("DELETE FROM sales")
  suspend fun clearSales()

  @Query("DELETE FROM purchase_items")
  suspend fun clearPurchaseItems()

  @Query("DELETE FROM purchases")
  suspend fun clearPurchases()

  @Query("DELETE FROM stock_movements")
  suspend fun clearStockMovements()

  @Query("DELETE FROM account_transactions")
  suspend fun clearAccountTransactions()

  @Query("DELETE FROM products")
  suspend fun clearProducts()

  @Query("DELETE FROM parties")
  suspend fun clearParties()
}
