package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.db.SmartBusinessDatabase
import com.example.data.local.AccountTransactionEntity
import com.example.data.local.BusinessDao
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.PurchaseItemEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.ShopProfileEntity
import com.example.data.local.StockMovementEntity
import com.example.domain.AccountingEngine
import com.example.domain.AppLanguage
import com.example.domain.CartItemInput
import com.example.domain.PartyType
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BusinessRepository(
  private val db: SmartBusinessDatabase,
  private val dao: BusinessDao = db.businessDao(),
) {
  val products: Flow<List<ProductEntity>> = dao.observeProducts()
  val parties: Flow<List<PartyEntity>> = dao.observeParties()
  val sales: Flow<List<SaleEntity>> = dao.observeSales()
  val purchases: Flow<List<PurchaseEntity>> = dao.observePurchases()
  val stockMovements: Flow<List<StockMovementEntity>> = dao.observeStockMovements()
  val accountTransactions: Flow<List<AccountTransactionEntity>> = dao.observeAccountTransactions()
  val shopProfile: Flow<ShopProfileEntity> =
    dao.observeShopProfile().map { profile ->
      when {
        profile == null -> ShopProfileEntity()
        profile.shopName == "মা ইলেকট্রিক এন্ড মোবাইল এক্সেসরিজ" ->
          profile.copy(shopName = "ট্রাস্ট মোবাইল সার্ভিসিং এন্ড ট্রেনিং সেন্টার")
        else -> profile
      }
    }

  fun observeSaleItems(saleId: Long): Flow<List<SaleItemEntity>> = dao.observeSaleItems(saleId)

  fun observePurchaseItems(purchaseId: Long): Flow<List<PurchaseItemEntity>> =
    dao.observePurchaseItems(purchaseId)

  suspend fun saveShopProfile(
    shopName: String,
    ownerName: String,
    mobile: String,
    address: String,
    language: AppLanguage,
  ) {
    dao.upsertShopProfile(
      ShopProfileEntity(
        id = 1,
        shopName = shopName.trim().ifBlank { "ট্রাস্ট মোবাইল সার্ভিসিং এন্ড ট্রেনিং সেন্টার" },
        ownerName = ownerName.trim(),
        mobile = mobile.trim(),
        address = address.trim(),
        language = language,
      )
    )
  }

  suspend fun toggleLanguage(current: AppLanguage) {
    val existing = dao.getShopProfileSnapshot() ?: ShopProfileEntity()
    val next = if (current == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
    dao.upsertShopProfile(existing.copy(language = next))
  }

  suspend fun saveProduct(
    name: String,
    brand: String,
    sku: String,
    category: ProductCategory,
    unit: String,
    purchasePrice: Double,
    sellingPrice: Double,
    stockQty: Double,
    lowStockThreshold: Double,
    warrantyMonths: Int,
    existingId: Long? = null,
  ): Result<Long> = runCatching {
    require(name.isNotBlank()) { "EMPTY_PRODUCT_NAME" }
    require(purchasePrice >= 0.0 && sellingPrice >= 0.0 && stockQty >= 0.0) { "INVALID_VALUES" }
    db.withTransaction {
      val now = System.currentTimeMillis()
      if (existingId != null && existingId > 0L) {
        val current =
          dao.getProductById(existingId) ?: throw IllegalStateException("PRODUCT_NOT_FOUND")
        val delta = stockQty - current.stockQty
        val updated =
          current.copy(
            name = name.trim(),
            brand = brand.trim(),
            sku = sku.trim().ifBlank { current.sku },
            category = category,
            unit = unit.trim().ifBlank { "পিস" },
            purchasePrice = purchasePrice,
            avgPurchaseCost =
              if (current.avgPurchaseCost == 0.0) purchasePrice else current.avgPurchaseCost,
            sellingPrice = sellingPrice,
            stockQty = stockQty,
            lowStockThreshold = lowStockThreshold.coerceAtLeast(0.0),
            warrantyMonths = warrantyMonths.coerceAtLeast(0),
          )
        dao.updateProduct(updated)
        if (delta != 0.0) {
          dao.insertStockMovement(
            StockMovementEntity(
              productId = current.id,
              productName = updated.name,
              movementType = "STOCK_ADJUSTMENT",
              quantityDelta = delta,
              reason = "Stock update",
              timestampMillis = now,
            )
          )
        }
        current.id
      } else {
        val productId =
          dao.insertProduct(
            ProductEntity(
              name = name.trim(),
              brand = brand.trim(),
              sku = sku.trim().ifBlank { "EM-${now % 100000}" },
              category = category,
              unit = unit.trim().ifBlank { "পিস" },
              purchasePrice = purchasePrice,
              avgPurchaseCost = purchasePrice,
              sellingPrice = sellingPrice,
              stockQty = stockQty,
              lowStockThreshold = lowStockThreshold.coerceAtLeast(0.0),
              warrantyMonths = warrantyMonths.coerceAtLeast(0),
            )
          )
        if (stockQty > 0.0) {
          dao.insertStockMovement(
            StockMovementEntity(
              productId = productId,
              productName = name.trim(),
              movementType = "OPENING_STOCK",
              quantityDelta = stockQty,
              reason = "Opening stock",
              timestampMillis = now,
            )
          )
        }
        productId
      }
    }
  }

  suspend fun adjustProductStock(
    productId: Long,
    quantityDelta: Double,
    reason: String,
  ): Result<Unit> = runCatching {
    require(quantityDelta != 0.0) { "INVALID_QTY" }
    db.withTransaction {
      val product = dao.getProductById(productId) ?: throw IllegalStateException("PRODUCT_NOT_FOUND")
      val nextStock = (product.stockQty + quantityDelta).coerceAtLeast(0.0)
      dao.updateProduct(product.copy(stockQty = nextStock))
      dao.insertStockMovement(
        StockMovementEntity(
          productId = product.id,
          productName = product.name,
          movementType = if (quantityDelta > 0) "ADJUSTMENT_IN" else "ADJUSTMENT_OUT",
          quantityDelta = nextStock - product.stockQty,
          reason = reason.trim().ifBlank { "Physical stock check" },
          timestampMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun deleteProduct(productId: Long) {
    dao.deleteProductById(productId)
  }

  suspend fun saveParty(
    name: String,
    phone: String,
    address: String,
    notes: String,
    partyType: PartyType,
    openingBalance: Double = 0.0,
  ): Result<Long> = runCatching {
    require(name.isNotBlank()) { "EMPTY_PARTY_NAME" }
    dao.insertParty(
      PartyEntity(
        name = name.trim(),
        phone = phone.trim(),
        address = address.trim(),
        notes = notes.trim(),
        partyType = partyType,
        currentBalance = openingBalance.coerceAtLeast(0.0),
      )
    )
  }

  suspend fun settlePartyBalance(
    partyId: Long,
    amount: Double,
    channel: PaymentChannel,
    refCode: String,
    note: String,
  ): Result<Unit> = runCatching {
    require(amount > 0.0) { "INVALID_AMOUNT" }
    db.withTransaction {
      val party = dao.getPartyById(partyId) ?: throw IllegalStateException("PARTY_NOT_FOUND")
      val entryType =
        if (party.partyType == PartyType.CUSTOMER) "DUE_COLLECTION_IN" else "SUPPLIER_PAYMENT_OUT"
      if (refCode.isNotBlank()) {
        val dup = dao.findDuplicateTx(refCode.trim(), entryType)
        if (dup != null) throw IllegalStateException("DUPLICATE_PAYMENT")
      }
      val applied = amount.coerceAtMost(party.currentBalance.coerceAtLeast(0.0))
      val nextBalance = (party.currentBalance - applied).coerceAtLeast(0.0)
      dao.updateParty(party.copy(currentBalance = nextBalance))

      val txAmount = if (party.partyType == PartyType.CUSTOMER) amount else -amount
      dao.insertAccountTransaction(
        AccountTransactionEntity(
          channel = channel,
          entryType = entryType,
          amount = txAmount,
          note =
            note.trim().ifBlank {
              if (party.partyType == PartyType.CUSTOMER) "বাকি আদায় (${party.name})"
              else "সাপ্লায়ার পেমেন্ট (${party.name})"
            },
          referenceId = refCode.trim(),
          isExpense = false,
          timestampMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun completeSaleTransaction(
    invoiceNumber: String,
    customerId: Long,
    customerName: String,
    customerPhone: String,
    items: List<CartItemInput>,
    discount: Double,
    paidAmount: Double,
    channel: PaymentChannel,
    isReturn: Boolean = false,
  ): Result<Long> = runCatching {
    require(invoiceNumber.isNotBlank()) { "INVALID_INVOICE" }
    require(items.isNotEmpty()) { "EMPTY_ITEMS" }

    db.withTransaction {
      var subtotal = 0.0
      var grossItemProfit = 0.0
      val saleItemsToInsert = mutableListOf<SaleItemEntity>()
      val now = System.currentTimeMillis()

      for (item in items) {
        val product =
          dao.getProductById(item.productId) ?: throw IllegalStateException("PRODUCT_NOT_FOUND")
        require(item.quantity > 0.0) { "INVALID_QTY" }

        if (!isReturn && product.stockQty < item.quantity) {
          throw IllegalStateException("INSUFFICIENT_STOCK")
        }

        subtotal += item.quantity * item.unitPrice
        val itemProfit =
          AccountingEngine.computeLineProfit(
            quantity = item.quantity,
            sellingUnitPrice = item.unitPrice,
            avgPurchaseCost = product.avgPurchaseCost,
          )
        grossItemProfit += if (isReturn) -itemProfit else itemProfit

        if (!isReturn) {
          dao.updateProduct(product.copy(stockQty = (product.stockQty - item.quantity).coerceAtLeast(0.0)))
          dao.insertStockMovement(
            StockMovementEntity(
              productId = product.id,
              productName = product.name,
              movementType = "SALE_OUT",
              quantityDelta = -item.quantity,
              reason = "Sale #$invoiceNumber",
              timestampMillis = now,
            )
          )
        } else {
          dao.updateProduct(product.copy(stockQty = product.stockQty + item.quantity))
          dao.insertStockMovement(
            StockMovementEntity(
              productId = product.id,
              productName = product.name,
              movementType = "SALE_RETURN",
              quantityDelta = item.quantity,
              reason = "Sale Return #$invoiceNumber",
              timestampMillis = now,
            )
          )
        }

        saleItemsToInsert.add(
          SaleItemEntity(
            saleId = 0,
            productId = product.id,
            productName = product.name,
            quantity = item.quantity,
            unitPrice = item.unitPrice,
            costPriceSnapshot = product.avgPurchaseCost,
            warrantyMonths = product.warrantyMonths,
          )
        )
      }

      val totalAmount = (subtotal - discount).coerceAtLeast(0.0)
      val safePaid = paidAmount.coerceIn(0.0, totalAmount)
      val dueAmount = (totalAmount - safePaid).coerceAtLeast(0.0)
      val netProfit = if (isReturn) grossItemProfit + discount else grossItemProfit - discount

      val saleId =
        dao.insertSale(
          SaleEntity(
            invoiceNumber = invoiceNumber.trim(),
            customerId = customerId,
            customerName = customerName.ifBlank { "ক্যাশ কাস্টমার" },
            customerPhone = customerPhone.trim(),
            subtotal = subtotal,
            discount = discount,
            totalAmount = totalAmount,
            paidAmount = safePaid,
            dueAmount = dueAmount,
            totalProfit = netProfit,
            paymentChannel = channel,
            isReturn = isReturn,
            timestampMillis = now,
          )
        )

      dao.insertSaleItems(saleItemsToInsert.map { it.copy(saleId = saleId) })

      val party = dao.getPartyById(customerId)
      if (party != null && party.partyType == PartyType.CUSTOMER && dueAmount > 0.0 && !isReturn) {
        dao.updateParty(party.copy(currentBalance = party.currentBalance + dueAmount))
      }

      if (safePaid > 0.0) {
        val delta = if (isReturn) -safePaid else safePaid
        dao.insertAccountTransaction(
          AccountTransactionEntity(
            channel = channel,
            entryType = if (isReturn) "SALE_RETURN_OUT" else "SALE_IN",
            amount = delta,
            note =
              if (isReturn) "বিক্রয় রিটার্ন #$invoiceNumber"
              else "বিক্রয় #$invoiceNumber (${customerName.ifBlank { "ক্যাশ" }})",
            referenceId = invoiceNumber.trim(),
            isExpense = false,
            timestampMillis = now,
          )
        )
      }

      saleId
    }
  }

  suspend fun completePurchaseTransaction(
    invoiceNumber: String,
    supplierId: Long,
    supplierName: String,
    items: List<CartItemInput>,
    discount: Double,
    paidAmount: Double,
    channel: PaymentChannel,
    isReturn: Boolean = false,
  ): Result<Long> = runCatching {
    require(invoiceNumber.isNotBlank()) { "INVALID_INVOICE" }
    require(items.isNotEmpty()) { "EMPTY_ITEMS" }

    db.withTransaction {
      var subtotal = 0.0
      val purchaseItemsToInsert = mutableListOf<PurchaseItemEntity>()
      val now = System.currentTimeMillis()

      for (item in items) {
        val product =
          dao.getProductById(item.productId) ?: throw IllegalStateException("PRODUCT_NOT_FOUND")
        require(item.quantity > 0.0) { "INVALID_QTY" }

        subtotal += item.quantity * item.unitPrice

        if (!isReturn) {
          val updatedAvgCost =
            AccountingEngine.computeWeightedAverageCost(
              currentStock = product.stockQty,
              currentAvgCost = product.avgPurchaseCost,
              addedQty = item.quantity,
              addedUnitPrice = item.unitPrice,
            )
          val newStock = product.stockQty + item.quantity
          dao.updateProduct(
            product.copy(
              purchasePrice = item.unitPrice,
              avgPurchaseCost = updatedAvgCost,
              stockQty = newStock,
            )
          )
          dao.insertStockMovement(
            StockMovementEntity(
              productId = product.id,
              productName = product.name,
              movementType = "PURCHASE_IN",
              quantityDelta = item.quantity,
              reason = "Purchase #$invoiceNumber",
              timestampMillis = now,
            )
          )
        } else {
          val newStock = (product.stockQty - item.quantity).coerceAtLeast(0.0)
          dao.updateProduct(product.copy(stockQty = newStock))
          dao.insertStockMovement(
            StockMovementEntity(
              productId = product.id,
              productName = product.name,
              movementType = "PURCHASE_RETURN",
              quantityDelta = -item.quantity,
              reason = "Purchase Return #$invoiceNumber",
              timestampMillis = now,
            )
          )
        }

        purchaseItemsToInsert.add(
          PurchaseItemEntity(
            purchaseId = 0,
            productId = product.id,
            productName = product.name,
            quantity = item.quantity,
            unitPrice = item.unitPrice,
          )
        )
      }

      val totalAmount = (subtotal - discount).coerceAtLeast(0.0)
      val safePaid = paidAmount.coerceIn(0.0, totalAmount)
      val dueAmount = (totalAmount - safePaid).coerceAtLeast(0.0)

      val purchaseId =
        dao.insertPurchase(
          PurchaseEntity(
            invoiceNumber = invoiceNumber.trim(),
            supplierId = supplierId,
            supplierName = supplierName.ifBlank { "সাপ্লায়ার" },
            subtotal = subtotal,
            discount = discount,
            totalAmount = totalAmount,
            paidAmount = safePaid,
            dueAmount = dueAmount,
            paymentChannel = channel,
            isReturn = isReturn,
            timestampMillis = now,
          )
        )

      dao.insertPurchaseItems(purchaseItemsToInsert.map { it.copy(purchaseId = purchaseId) })

      val party = dao.getPartyById(supplierId)
      if (party != null && party.partyType == PartyType.SUPPLIER && dueAmount > 0.0 && !isReturn) {
        dao.updateParty(party.copy(currentBalance = party.currentBalance + dueAmount))
      }

      if (safePaid > 0.0) {
        val delta = if (isReturn) safePaid else -safePaid
        dao.insertAccountTransaction(
          AccountTransactionEntity(
            channel = channel,
            entryType = if (isReturn) "PURCHASE_RETURN_IN" else "PURCHASE_OUT",
            amount = delta,
            note =
              if (isReturn) "ক্রয় রিটার্ন #$invoiceNumber"
              else "ক্রয় #$invoiceNumber ($supplierName)",
            referenceId = invoiceNumber.trim(),
            isExpense = false,
            timestampMillis = now,
          )
        )
      }

      purchaseId
    }
  }

  suspend fun recordExpense(
    refCode: String,
    amount: Double,
    note: String,
    channel: PaymentChannel,
  ): Result<Unit> = runCatching {
    require(amount > 0.0) { "INVALID_AMOUNT" }
    require(note.isNotBlank()) { "EMPTY_NOTE" }
    db.withTransaction {
      if (refCode.isNotBlank()) {
        val dup = dao.findDuplicateTx(refCode.trim(), "EXPENSE_OUT")
        if (dup != null) throw IllegalStateException("DUPLICATE_PAYMENT")
      }
      dao.insertAccountTransaction(
        AccountTransactionEntity(
          channel = channel,
          entryType = "EXPENSE_OUT",
          amount = -amount,
          note = note.trim(),
          referenceId = refCode.trim(),
          isExpense = true,
          timestampMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun recordChannelTopUp(
    amount: Double,
    channel: PaymentChannel,
    note: String,
    refCode: String,
  ): Result<Unit> = runCatching {
    require(amount > 0.0) { "INVALID_AMOUNT" }
    dao.insertAccountTransaction(
      AccountTransactionEntity(
        channel = channel,
        entryType = "CAPITAL_IN",
        amount = amount,
        note = note.trim().ifBlank { "ক্যাশ জমা / মূলধন" },
        referenceId = refCode.trim(),
        isExpense = false,
        timestampMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun seedElectricMobileStarterCatalog() {
    val existing = dao.getAllProductsSnapshot()
    if (existing.isNotEmpty()) return
    val now = System.currentTimeMillis()
    val starter =
      listOf(
        ProductEntity(
          name = "33W Type-C ফাস্ট চার্জার",
          brand = "Anker / Oraimo",
          sku = "CHG-33W",
          category = ProductCategory.CHARGER_CABLE,
          unit = "পিস",
          purchasePrice = 420.0,
          avgPurchaseCost = 420.0,
          sellingPrice = 650.0,
          stockQty = 15.0,
          lowStockThreshold = 4.0,
          warrantyMonths = 6,
        ),
        ProductEntity(
          name = "ব্রেইডেড Type-C ডাটা কেবল",
          brand = "Baseus",
          sku = "CBL-TC01",
          category = ProductCategory.CHARGER_CABLE,
          unit = "পিস",
          purchasePrice = 140.0,
          avgPurchaseCost = 140.0,
          sellingPrice = 250.0,
          stockQty = 25.0,
          lowStockThreshold = 5.0,
          warrantyMonths = 3,
        ),
        ProductEntity(
          name = "10000mAh পাওয়ার ব্যাংক",
          brand = "Xiaomi",
          sku = "PWB-10K",
          category = ProductCategory.AUDIO_POWER,
          unit = "পিস",
          purchasePrice = 1050.0,
          avgPurchaseCost = 1050.0,
          sellingPrice = 1450.0,
          stockQty = 8.0,
          lowStockThreshold = 2.0,
          warrantyMonths = 6,
        ),
        ProductEntity(
          name = "TWS ওয়্যারলেস ইয়ারবাডস",
          brand = "QCY",
          sku = "AUD-TWS",
          category = ProductCategory.AUDIO_POWER,
          unit = "পিস",
          purchasePrice = 780.0,
          avgPurchaseCost = 780.0,
          sellingPrice = 1150.0,
          stockQty = 10.0,
          lowStockThreshold = 3.0,
          warrantyMonths = 3,
        ),
        ProductEntity(
          name = "12W এলইডি বাল্ব (হোয়াইট)",
          brand = "Walton / Superstar",
          sku = "LED-12W",
          category = ProductCategory.LIGHTS_FAN,
          unit = "পিস",
          purchasePrice = 135.0,
          avgPurchaseCost = 135.0,
          sellingPrice = 210.0,
          stockQty = 30.0,
          lowStockThreshold = 8.0,
          warrantyMonths = 24,
        ),
        ProductEntity(
          name = "৪-পিন হেভি মাল্টি প্লাগ (৩ মিটার)",
          brand = "RFL Click",
          sku = "SW-MP4",
          category = ProductCategory.SWITCH_WIRE,
          unit = "পিস",
          purchasePrice = 340.0,
          avgPurchaseCost = 340.0,
          sellingPrice = 490.0,
          stockQty = 12.0,
          lowStockThreshold = 3.0,
          warrantyMonths = 12,
        ),
      )

    db.withTransaction {
      starter.forEach { prod ->
        val id = dao.insertProduct(prod)
        dao.insertStockMovement(
          StockMovementEntity(
            productId = id,
            productName = prod.name,
            movementType = "OPENING_STOCK",
            quantityDelta = prod.stockQty,
            reason = "Starter catalog",
            timestampMillis = now,
          )
        )
      }
    }
  }
}
