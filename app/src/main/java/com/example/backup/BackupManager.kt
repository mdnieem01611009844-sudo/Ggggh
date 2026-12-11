package com.example.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.db.SmartBusinessDatabase
import com.example.data.local.AccountTransactionEntity
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.PurchaseItemEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.ShopProfileEntity
import com.example.data.local.StockMovementEntity
import com.example.domain.AppLanguage
import com.example.domain.PartyType
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
  val version: Int = CURRENT_VERSION,
  val exportedAtMillis: Long,
  val shopProfile: ShopProfileEntity,
  val products: List<ProductEntity>,
  val parties: List<PartyEntity>,
  val sales: List<SaleEntity>,
  val saleItems: List<SaleItemEntity>,
  val purchases: List<PurchaseEntity>,
  val purchaseItems: List<PurchaseItemEntity>,
  val stockMovements: List<StockMovementEntity>,
  val accountTransactions: List<AccountTransactionEntity>,
) {
  val totalRecords: Int
    get() =
      products.size +
        parties.size +
        sales.size +
        saleItems.size +
        purchases.size +
        purchaseItems.size +
        stockMovements.size +
        accountTransactions.size

  companion object {
    const val CURRENT_VERSION = 2
  }
}

data class RestoreSummary(
  val products: Int,
  val parties: Int,
  val sales: Int,
  val purchases: Int,
  val transactions: Int,
)

data class LocalBackupInfo(
  val fileName: String,
  val createdAtMillis: Long,
  val sizeBytes: Long,
  val totalRecords: Int,
)

object BackupJsonCodec {
  fun encode(payload: BackupPayload): String {
    val root = JSONObject()
    root.put("version", payload.version)
    root.put("exportedAtMillis", payload.exportedAtMillis)
    root.put("recordCount", payload.totalRecords)

    root.put(
      "shopProfile",
      JSONObject().apply {
        put("shopName", payload.shopProfile.shopName)
        put("ownerName", payload.shopProfile.ownerName)
        put("mobile", payload.shopProfile.mobile)
        put("address", payload.shopProfile.address)
        put("language", payload.shopProfile.language.name)
      },
    )

    root.put(
      "products",
      JSONArray().apply {
        payload.products.forEach { p ->
          put(
            JSONObject().apply {
              put("id", p.id)
              put("name", p.name)
              put("brand", p.brand)
              put("sku", p.sku)
              put("category", p.category.name)
              put("unit", p.unit)
              put("purchasePrice", p.purchasePrice)
              put("avgPurchaseCost", p.avgPurchaseCost)
              put("sellingPrice", p.sellingPrice)
              put("stockQty", p.stockQty)
              put("lowStockThreshold", p.lowStockThreshold)
              put("warrantyMonths", p.warrantyMonths)
            }
          )
        }
      },
    )

    root.put(
      "parties",
      JSONArray().apply {
        payload.parties.forEach { party ->
          put(
            JSONObject().apply {
              put("id", party.id)
              put("name", party.name)
              put("phone", party.phone)
              put("address", party.address)
              put("notes", party.notes)
              put("partyType", party.partyType.name)
              put("currentBalance", party.currentBalance)
            }
          )
        }
      },
    )

    root.put(
      "sales",
      JSONArray().apply {
        payload.sales.forEach { s ->
          put(
            JSONObject().apply {
              put("id", s.id)
              put("invoiceNumber", s.invoiceNumber)
              put("customerId", s.customerId)
              put("customerName", s.customerName)
              put("customerPhone", s.customerPhone)
              put("subtotal", s.subtotal)
              put("discount", s.discount)
              put("totalAmount", s.totalAmount)
              put("paidAmount", s.paidAmount)
              put("dueAmount", s.dueAmount)
              put("totalProfit", s.totalProfit)
              put("paymentChannel", s.paymentChannel.name)
              put("isReturn", s.isReturn)
              put("timestampMillis", s.timestampMillis)
            }
          )
        }
      },
    )

    root.put(
      "saleItems",
      JSONArray().apply {
        payload.saleItems.forEach { item ->
          put(
            JSONObject().apply {
              put("id", item.id)
              put("saleId", item.saleId)
              put("productId", item.productId)
              put("productName", item.productName)
              put("quantity", item.quantity)
              put("unitPrice", item.unitPrice)
              put("costPriceSnapshot", item.costPriceSnapshot)
              put("warrantyMonths", item.warrantyMonths)
            }
          )
        }
      },
    )

    root.put(
      "purchases",
      JSONArray().apply {
        payload.purchases.forEach { pur ->
          put(
            JSONObject().apply {
              put("id", pur.id)
              put("invoiceNumber", pur.invoiceNumber)
              put("supplierId", pur.supplierId)
              put("supplierName", pur.supplierName)
              put("subtotal", pur.subtotal)
              put("discount", pur.discount)
              put("totalAmount", pur.totalAmount)
              put("paidAmount", pur.paidAmount)
              put("dueAmount", pur.dueAmount)
              put("paymentChannel", pur.paymentChannel.name)
              put("isReturn", pur.isReturn)
              put("timestampMillis", pur.timestampMillis)
            }
          )
        }
      },
    )

    root.put(
      "purchaseItems",
      JSONArray().apply {
        payload.purchaseItems.forEach { item ->
          put(
            JSONObject().apply {
              put("id", item.id)
              put("purchaseId", item.purchaseId)
              put("productId", item.productId)
              put("productName", item.productName)
              put("quantity", item.quantity)
              put("unitPrice", item.unitPrice)
            }
          )
        }
      },
    )

    root.put(
      "stockMovements",
      JSONArray().apply {
        payload.stockMovements.forEach { mov ->
          put(
            JSONObject().apply {
              put("id", mov.id)
              put("productId", mov.productId)
              put("productName", mov.productName)
              put("movementType", mov.movementType)
              put("quantityDelta", mov.quantityDelta)
              put("reason", mov.reason)
              put("timestampMillis", mov.timestampMillis)
            }
          )
        }
      },
    )

    root.put(
      "accountTransactions",
      JSONArray().apply {
        payload.accountTransactions.forEach { tx ->
          put(
            JSONObject().apply {
              put("id", tx.id)
              put("channel", tx.channel.name)
              put("entryType", tx.entryType)
              put("amount", tx.amount)
              put("note", tx.note)
              put("referenceId", tx.referenceId)
              put("isExpense", tx.isExpense)
              put("timestampMillis", tx.timestampMillis)
            }
          )
        }
      },
    )

    return root.toString(2)
  }

  fun decode(rawJson: String): BackupPayload {
    val root = JSONObject(rawJson)
    val version = root.optInt("version", 0)
    require(version >= 1) { "INVALID_BACKUP_FORMAT" }

    val exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis())

    val profileObj = root.optJSONObject("shopProfile")
    val shopProfile =
      if (profileObj != null) {
        ShopProfileEntity(
          id = 1,
          shopName = profileObj.optString("shopName", "ট্রাস্ট মোবাইল সার্ভিসিং এন্ড ট্রেনিং সেন্টার"),
          ownerName = profileObj.optString("ownerName", ""),
          mobile = profileObj.optString("mobile", ""),
          address = profileObj.optString("address", ""),
          language =
            runCatching { AppLanguage.valueOf(profileObj.optString("language", "BN")) }
              .getOrDefault(AppLanguage.BN),
        )
      } else {
        ShopProfileEntity()
      }

    val productsArr = root.optJSONArray("products") ?: JSONArray()
    val products =
      List(productsArr.length()) { idx ->
        val obj = productsArr.getJSONObject(idx)
        ProductEntity(
          id = obj.getLong("id"),
          name = obj.getString("name"),
          brand = obj.optString("brand", ""),
          sku = obj.optString("sku", ""),
          category =
            runCatching { ProductCategory.valueOf(obj.optString("category", "OTHER")) }
              .getOrDefault(ProductCategory.OTHER),
          unit = obj.optString("unit", "পিস"),
          purchasePrice = obj.optDouble("purchasePrice", 0.0),
          avgPurchaseCost = obj.optDouble("avgPurchaseCost", 0.0),
          sellingPrice = obj.optDouble("sellingPrice", 0.0),
          stockQty = obj.optDouble("stockQty", 0.0),
          lowStockThreshold = obj.optDouble("lowStockThreshold", 5.0),
          warrantyMonths = obj.optInt("warrantyMonths", 0),
        )
      }

    val partiesArr = root.optJSONArray("parties") ?: JSONArray()
    val parties =
      List(partiesArr.length()) { idx ->
        val obj = partiesArr.getJSONObject(idx)
        PartyEntity(
          id = obj.getLong("id"),
          name = obj.getString("name"),
          phone = obj.optString("phone", ""),
          address = obj.optString("address", ""),
          notes = obj.optString("notes", ""),
          partyType =
            runCatching { PartyType.valueOf(obj.optString("partyType", "CUSTOMER")) }
              .getOrDefault(PartyType.CUSTOMER),
          currentBalance = obj.optDouble("currentBalance", 0.0),
        )
      }

    val salesArr = root.optJSONArray("sales") ?: JSONArray()
    val sales =
      List(salesArr.length()) { idx ->
        val obj = salesArr.getJSONObject(idx)
        SaleEntity(
          id = obj.getLong("id"),
          invoiceNumber = obj.getString("invoiceNumber"),
          customerId = obj.optLong("customerId", 0L),
          customerName = obj.optString("customerName", "ক্যাশ কাস্টমার"),
          customerPhone = obj.optString("customerPhone", ""),
          subtotal = obj.optDouble("subtotal", 0.0),
          discount = obj.optDouble("discount", 0.0),
          totalAmount = obj.optDouble("totalAmount", 0.0),
          paidAmount = obj.optDouble("paidAmount", 0.0),
          dueAmount = obj.optDouble("dueAmount", 0.0),
          totalProfit = obj.optDouble("totalProfit", 0.0),
          paymentChannel =
            runCatching { PaymentChannel.valueOf(obj.optString("paymentChannel", "CASH")) }
              .getOrDefault(PaymentChannel.CASH),
          isReturn = obj.optBoolean("isReturn", false),
          timestampMillis = obj.optLong("timestampMillis", 0L),
        )
      }

    val saleItemsArr = root.optJSONArray("saleItems") ?: JSONArray()
    val saleItems =
      List(saleItemsArr.length()) { idx ->
        val obj = saleItemsArr.getJSONObject(idx)
        SaleItemEntity(
          id = obj.getLong("id"),
          saleId = obj.getLong("saleId"),
          productId = obj.getLong("productId"),
          productName = obj.getString("productName"),
          quantity = obj.optDouble("quantity", 0.0),
          unitPrice = obj.optDouble("unitPrice", 0.0),
          costPriceSnapshot = obj.optDouble("costPriceSnapshot", 0.0),
          warrantyMonths = obj.optInt("warrantyMonths", 0),
        )
      }

    val purchasesArr = root.optJSONArray("purchases") ?: JSONArray()
    val purchases =
      List(purchasesArr.length()) { idx ->
        val obj = purchasesArr.getJSONObject(idx)
        PurchaseEntity(
          id = obj.getLong("id"),
          invoiceNumber = obj.getString("invoiceNumber"),
          supplierId = obj.optLong("supplierId", 0L),
          supplierName = obj.optString("supplierName", "সাপ্লায়ার"),
          subtotal = obj.optDouble("subtotal", 0.0),
          discount = obj.optDouble("discount", 0.0),
          totalAmount = obj.optDouble("totalAmount", 0.0),
          paidAmount = obj.optDouble("paidAmount", 0.0),
          dueAmount = obj.optDouble("dueAmount", 0.0),
          paymentChannel =
            runCatching { PaymentChannel.valueOf(obj.optString("paymentChannel", "CASH")) }
              .getOrDefault(PaymentChannel.CASH),
          isReturn = obj.optBoolean("isReturn", false),
          timestampMillis = obj.optLong("timestampMillis", 0L),
        )
      }

    val itemsArr = root.optJSONArray("purchaseItems") ?: JSONArray()
    val purchaseItems =
      List(itemsArr.length()) { idx ->
        val obj = itemsArr.getJSONObject(idx)
        PurchaseItemEntity(
          id = obj.getLong("id"),
          purchaseId = obj.getLong("purchaseId"),
          productId = obj.getLong("productId"),
          productName = obj.getString("productName"),
          quantity = obj.optDouble("quantity", 0.0),
          unitPrice = obj.optDouble("unitPrice", 0.0),
        )
      }

    val movementsArr = root.optJSONArray("stockMovements") ?: JSONArray()
    val stockMovements =
      List(movementsArr.length()) { idx ->
        val obj = movementsArr.getJSONObject(idx)
        StockMovementEntity(
          id = obj.getLong("id"),
          productId = obj.getLong("productId"),
          productName = obj.getString("productName"),
          movementType = obj.getString("movementType"),
          quantityDelta = obj.optDouble("quantityDelta", 0.0),
          reason = obj.optString("reason", ""),
          timestampMillis = obj.optLong("timestampMillis", 0L),
        )
      }

    val txArr = root.optJSONArray("accountTransactions") ?: JSONArray()
    val transactions =
      List(txArr.length()) { idx ->
        val obj = txArr.getJSONObject(idx)
        AccountTransactionEntity(
          id = obj.getLong("id"),
          channel =
            runCatching { PaymentChannel.valueOf(obj.optString("channel", "CASH")) }
              .getOrDefault(PaymentChannel.CASH),
          entryType = obj.getString("entryType"),
          amount = obj.optDouble("amount", 0.0),
          note = obj.optString("note", ""),
          referenceId = obj.optString("referenceId", ""),
          isExpense = obj.optBoolean("isExpense", false),
          timestampMillis = obj.optLong("timestampMillis", 0L),
        )
      }

    return BackupPayload(
      version = version,
      exportedAtMillis = exportedAtMillis,
      shopProfile = shopProfile,
      products = products,
      parties = parties,
      sales = sales,
      saleItems = saleItems,
      purchases = purchases,
      purchaseItems = purchaseItems,
      stockMovements = stockMovements,
      accountTransactions = transactions,
    )
  }
}

class BackupManager(
  private val context: Context,
  private val db: SmartBusinessDatabase,
) {
  private val dao = db.businessDao()
  private val backupsDir: File
    get() = File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }

  fun suggestedBackupFileName(): String {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    return "electric_mobile_backup_$stamp.json"
  }

  suspend fun buildPayload(): BackupPayload =
    withContext(Dispatchers.IO) {
      BackupPayload(
        exportedAtMillis = System.currentTimeMillis(),
        shopProfile = dao.getShopProfileSnapshot() ?: ShopProfileEntity(),
        products = dao.getAllProductsSnapshot(),
        parties = dao.getAllPartiesSnapshot(),
        sales = dao.getAllSalesSnapshot(),
        saleItems = dao.getAllSaleItemsSnapshot(),
        purchases = dao.getAllPurchasesSnapshot(),
        purchaseItems = dao.getAllPurchaseItemsSnapshot(),
        stockMovements = dao.getAllStockMovementsSnapshot(),
        accountTransactions = dao.getAllAccountTransactionsSnapshot(),
      )
    }

  suspend fun createLocalSnapshot(): Result<LocalBackupInfo> =
    runCatching {
      withContext(Dispatchers.IO) {
        val payload = buildPayload()
        val json = BackupJsonCodec.encode(payload)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(payload.exportedAtMillis))
        val file = File(backupsDir, "snapshot_$stamp.json")
        file.writeText(json)
        LocalBackupInfo(
          fileName = file.name,
          createdAtMillis = payload.exportedAtMillis,
          sizeBytes = file.length(),
          totalRecords = payload.totalRecords,
        )
      }
    }

  suspend fun listLocalSnapshots(): List<LocalBackupInfo> =
    withContext(Dispatchers.IO) {
      backupsDir
        .listFiles { file -> file.isFile && file.name.endsWith(".json") }
        ?.mapNotNull { file ->
          runCatching {
            val obj = JSONObject(file.readText())
            LocalBackupInfo(
              fileName = file.name,
              createdAtMillis = obj.optLong("exportedAtMillis", file.lastModified()),
              sizeBytes = file.length(),
              totalRecords = obj.optInt("recordCount", 0),
            )
          }.getOrNull()
        }
        ?.sortedByDescending { it.createdAtMillis }
        ?: emptyList()
    }

  suspend fun deleteLocalSnapshot(fileName: String): Boolean =
    withContext(Dispatchers.IO) {
      val safeName = File(fileName).name
      File(backupsDir, safeName).delete()
    }

  suspend fun exportToUri(uri: Uri): Result<RestoreSummary> =
    runCatching {
      withContext(Dispatchers.IO) {
        val payload = buildPayload()
        val json = BackupJsonCodec.encode(payload)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(json.toByteArray(Charsets.UTF_8))
          stream.flush()
        } ?: throw IllegalStateException("CANNOT_OPEN_OUTPUT")
        RestoreSummary(
          products = payload.products.size,
          parties = payload.parties.size,
          sales = payload.sales.size,
          purchases = payload.purchases.size,
          transactions = payload.accountTransactions.size,
        )
      }
    }

  suspend fun restoreFromUri(uri: Uri): Result<RestoreSummary> =
    runCatching {
      val raw =
        withContext(Dispatchers.IO) {
          context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
            it.readText()
          } ?: throw IllegalStateException("CANNOT_OPEN_INPUT")
        }
      restoreFromJson(raw).getOrThrow()
    }

  suspend fun restoreLocalSnapshot(fileName: String): Result<RestoreSummary> =
    runCatching {
      val raw =
        withContext(Dispatchers.IO) {
          val safeName = File(fileName).name
          val file = File(backupsDir, safeName)
          require(file.exists()) { "SNAPSHOT_NOT_FOUND" }
          file.readText(Charsets.UTF_8)
        }
      restoreFromJson(raw).getOrThrow()
    }

  suspend fun restoreFromJson(rawJson: String): Result<RestoreSummary> =
    runCatching {
      val payload = withContext(Dispatchers.Default) { BackupJsonCodec.decode(rawJson) }
      db.withTransaction {
        dao.clearSaleItems()
        dao.clearSales()
        dao.clearPurchaseItems()
        dao.clearPurchases()
        dao.clearStockMovements()
        dao.clearAccountTransactions()
        dao.clearProducts()
        dao.clearParties()

        dao.upsertShopProfile(payload.shopProfile)
        if (payload.products.isNotEmpty()) dao.insertProducts(payload.products)
        if (payload.parties.isNotEmpty()) dao.insertParties(payload.parties)
        if (payload.sales.isNotEmpty()) dao.insertSales(payload.sales)
        if (payload.saleItems.isNotEmpty()) dao.insertSaleItemsBulk(payload.saleItems)
        if (payload.purchases.isNotEmpty()) dao.insertPurchases(payload.purchases)
        if (payload.purchaseItems.isNotEmpty()) dao.insertPurchaseItems(payload.purchaseItems)
        if (payload.stockMovements.isNotEmpty()) dao.insertStockMovements(payload.stockMovements)
        if (payload.accountTransactions.isNotEmpty()) {
          dao.insertAccountTransactions(payload.accountTransactions)
        }
      }
      RestoreSummary(
        products = payload.products.size,
        parties = payload.parties.size,
        sales = payload.sales.size,
        purchases = payload.purchases.size,
        transactions = payload.accountTransactions.size,
      )
    }
}
