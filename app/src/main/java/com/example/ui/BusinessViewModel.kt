package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountTransactionEntity
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.PurchaseItemEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.ShopProfileEntity
import com.example.data.local.StockMovementEntity
import com.example.data.repository.BusinessRepository
import com.example.domain.AccountingEngine
import com.example.domain.AppLanguage
import com.example.domain.CartItemInput
import com.example.domain.PartyType
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DraftCartLine(
  val productId: Long,
  val productName: String,
  val unit: String,
  val currentStock: Double,
  val currentAvgCost: Double,
  val warrantyMonths: Int,
  val quantityText: String,
  val unitPriceText: String,
) {
  val quantity: Double
    get() = quantityText.toDoubleOrNull() ?: 0.0

  val unitPrice: Double
    get() = unitPriceText.toDoubleOrNull() ?: 0.0

  val lineTotal: Double
    get() = quantity * unitPrice
}

data class OrderDraftState(
  val invoiceNumber: String,
  val selectedPartyId: Long? = null,
  val isReturn: Boolean = false,
  val lines: List<DraftCartLine> = emptyList(),
  val discountText: String = "",
  val paidAmountText: String = "",
  val channel: PaymentChannel = PaymentChannel.CASH,
  val isSubmitting: Boolean = false,
) {
  val subtotal: Double
    get() = lines.sumOf { it.lineTotal }

  val discount: Double
    get() = (discountText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

  val totalAmount: Double
    get() = (subtotal - discount).coerceAtLeast(0.0)

  val paidAmount: Double
    get() = (paidAmountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, totalAmount)

  val dueAmount: Double
    get() = (totalAmount - paidAmount).coerceAtLeast(0.0)

  val estimatedProfit: Double
    get() {
      val gross =
        lines.sumOf {
          AccountingEngine.computeLineProfit(it.quantity, it.unitPrice, it.currentAvgCost)
        }
      return if (isReturn) -gross + discount else gross - discount
    }

  companion object {
    fun generateInvoiceCode(prefix: String): String {
      val suffix = (System.currentTimeMillis() % 100000).toString().padStart(5, '0')
      return "$prefix-$suffix"
    }
  }
}

data class DailyChartBar(
  val dayLabel: String,
  val salesTotal: Double,
  val profitTotal: Double,
)

data class BusinessUiState(
  val shopProfile: ShopProfileEntity = ShopProfileEntity(),
  val products: List<ProductEntity> = emptyList(),
  val customers: List<PartyEntity> = emptyList(),
  val suppliers: List<PartyEntity> = emptyList(),
  val sales: List<SaleEntity> = emptyList(),
  val purchases: List<PurchaseEntity> = emptyList(),
  val stockMovements: List<StockMovementEntity> = emptyList(),
  val accountTransactions: List<AccountTransactionEntity> = emptyList(),
  val lowStockProducts: List<ProductEntity> = emptyList(),
  val todaySalesTotal: Double = 0.0,
  val todayProfitTotal: Double = 0.0,
  val totalInventoryValue: Double = 0.0,
  val totalReceivables: Double = 0.0,
  val totalPayables: Double = 0.0,
  val totalExpenses: Double = 0.0,
  val netCashBalance: Double = 0.0,
  val channelBalances: Map<PaymentChannel, Double> = emptyMap(),
  val weeklySalesBars: List<DailyChartBar> = emptyList(),
)

sealed interface UiToast {
  data class Show(val bnText: String, val enText: String, val isError: Boolean = false) : UiToast
}

class BusinessViewModel(private val repository: BusinessRepository) : ViewModel() {

  private val baseStreams =
    combine(
      repository.shopProfile,
      repository.products,
      repository.parties,
      repository.sales,
      repository.purchases,
    ) { profile, products, parties, sales, purchases ->
      BaseSnapshot(profile, products, parties, sales, purchases)
    }

  val uiState: StateFlow<BusinessUiState> =
    combine(
        baseStreams,
        repository.stockMovements,
        repository.accountTransactions,
      ) { base, movements, txs ->
        val nowCal = Calendar.getInstance()
        val startOfToday =
          Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
          }.timeInMillis

        val todaySales = base.sales.filter { it.timestampMillis >= startOfToday && !it.isReturn }
        val todaySalesSum = todaySales.sumOf { it.totalAmount }
        val todayProfitSum =
          base.sales.filter { it.timestampMillis >= startOfToday }.sumOf { it.totalProfit }

        val customers = base.parties.filter { it.partyType == PartyType.CUSTOMER }
        val suppliers = base.parties.filter { it.partyType == PartyType.SUPPLIER }
        val lowStock = base.products.filter { it.stockQty <= it.lowStockThreshold }
        val invValue = base.products.sumOf { it.stockQty.coerceAtLeast(0.0) * it.avgPurchaseCost }
        val receivables = customers.sumOf { it.currentBalance.coerceAtLeast(0.0) }
        val payables = suppliers.sumOf { it.currentBalance.coerceAtLeast(0.0) }
        val expenses = txs.filter { it.isExpense }.sumOf { kotlin.math.abs(it.amount) }
        val channelMap =
          PaymentChannel.entries.associateWith { channel ->
            txs.filter { it.channel == channel }.sumOf { it.amount }
          }

        val dayFmt = java.text.SimpleDateFormat("EEE", Locale.getDefault())
        val weeklyBars =
          (6 downTo 0).map { offset ->
            val cal =
              (nowCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
              }
            val start = cal.timeInMillis
            val end = start + 86_400_000L
            val daySales = base.sales.filter { it.timestampMillis in start until end && !it.isReturn }
            DailyChartBar(
              dayLabel = dayFmt.format(cal.time),
              salesTotal = daySales.sumOf { it.totalAmount },
              profitTotal = daySales.sumOf { it.totalProfit },
            )
          }

        BusinessUiState(
          shopProfile = base.profile,
          products = base.products,
          customers = customers,
          suppliers = suppliers,
          sales = base.sales,
          purchases = base.purchases,
          stockMovements = movements,
          accountTransactions = txs,
          lowStockProducts = lowStock,
          todaySalesTotal = todaySalesSum,
          todayProfitTotal = todayProfitSum,
          totalInventoryValue = invValue,
          totalReceivables = receivables,
          totalPayables = payables,
          totalExpenses = expenses,
          netCashBalance = channelMap.values.sum(),
          channelBalances = channelMap,
          weeklySalesBars = weeklyBars,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BusinessUiState(),
      )

  private val _saleDraft =
    MutableStateFlow(OrderDraftState(invoiceNumber = OrderDraftState.generateInvoiceCode("SL")))
  val saleDraft: StateFlow<OrderDraftState> = _saleDraft.asStateFlow()

  private val _purchaseDraft =
    MutableStateFlow(OrderDraftState(invoiceNumber = OrderDraftState.generateInvoiceCode("PR")))
  val purchaseDraft: StateFlow<OrderDraftState> = _purchaseDraft.asStateFlow()

  private val _toasts = MutableSharedFlow<UiToast>()
  val toasts = _toasts.asSharedFlow()

  fun observeSaleItems(saleId: Long): Flow<List<SaleItemEntity>> =
    repository.observeSaleItems(saleId)

  fun observePurchaseItems(purchaseId: Long): Flow<List<PurchaseItemEntity>> =
    repository.observePurchaseItems(purchaseId)

  fun toggleLanguage() {
    viewModelScope.launch { repository.toggleLanguage(uiState.value.shopProfile.language) }
  }

  fun saveShopProfile(
    shopName: String,
    ownerName: String,
    mobile: String,
    address: String,
    language: AppLanguage,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.saveShopProfile(shopName, ownerName, mobile, address, language)
      _toasts.emit(UiToast.Show("দোকানের তথ্য সংরক্ষণ করা হয়েছে", "Shop profile saved"))
      onDone()
    }
  }

  // Sale Draft Actions
  fun setSaleInvoice(value: String) = _saleDraft.update { it.copy(invoiceNumber = value) }

  fun setSaleReturn(isReturn: Boolean) =
    _saleDraft.update {
      it.copy(
        isReturn = isReturn,
        invoiceNumber = OrderDraftState.generateInvoiceCode(if (isReturn) "SR" else "SL"),
      )
    }

  fun selectSaleCustomer(customerId: Long?) =
    _saleDraft.update { it.copy(selectedPartyId = customerId) }

  fun setSaleDiscount(text: String) = _saleDraft.update { it.copy(discountText = text) }

  fun setSalePaid(text: String) = _saleDraft.update { it.copy(paidAmountText = text) }

  fun fillSaleFullPaid() =
    _saleDraft.update { st ->
      val t = st.totalAmount
      st.copy(paidAmountText = if (t > 0.0) String.format(Locale.US, "%.2f", t) else "")
    }

  fun setSaleChannel(channel: PaymentChannel) = _saleDraft.update { it.copy(channel = channel) }

  fun addProductToSaleCart(product: ProductEntity) {
    _saleDraft.update { draft ->
      val idx = draft.lines.indexOfFirst { it.productId == product.id }
      if (idx >= 0) {
        val nextLines =
          draft.lines.mapIndexed { i, line ->
            if (i == idx) {
              val nextQty = line.quantity + 1.0
              line.copy(
                quantityText =
                  if (nextQty % 1.0 == 0.0) nextQty.toLong().toString() else nextQty.toString()
              )
            } else line
          }
        draft.copy(lines = nextLines)
      } else {
        val price = if (product.sellingPrice > 0.0) product.sellingPrice else product.purchasePrice
        draft.copy(
          lines =
            draft.lines +
              DraftCartLine(
                productId = product.id,
                productName = product.name,
                unit = product.unit,
                currentStock = product.stockQty,
                currentAvgCost = product.avgPurchaseCost,
                warrantyMonths = product.warrantyMonths,
                quantityText = "1",
                unitPriceText = if (price > 0.0) price.toString() else "0",
              )
        )
      }
    }
  }

  fun updateSaleLine(productId: Long, qtyText: String, priceText: String) {
    _saleDraft.update { draft ->
      draft.copy(
        lines =
          draft.lines.map {
            if (it.productId == productId) it.copy(quantityText = qtyText, unitPriceText = priceText)
            else it
          }
      )
    }
  }

  fun removeSaleLine(productId: Long) =
    _saleDraft.update { draft -> draft.copy(lines = draft.lines.filterNot { it.productId == productId }) }

  fun submitSale(onCompletedSale: (Long) -> Unit = {}) {
    val draft = _saleDraft.value
    if (draft.isSubmitting) return
    viewModelScope.launch {
      _saleDraft.update { it.copy(isSubmitting = true) }
      val customer = uiState.value.customers.firstOrNull { it.id == draft.selectedPartyId }
      val items = draft.lines.map { CartItemInput(it.productId, it.quantity, it.unitPrice) }
      repository
        .completeSaleTransaction(
          invoiceNumber = draft.invoiceNumber,
          customerId = customer?.id ?: 0L,
          customerName = customer?.name ?: "ক্যাশ কাস্টমার",
          customerPhone = customer?.phone ?: "",
          items = items,
          discount = draft.discount,
          paidAmount = draft.paidAmount,
          channel = draft.channel,
          isReturn = draft.isReturn,
        )
        .onSuccess { saleId ->
          _saleDraft.value =
            OrderDraftState(
              invoiceNumber = OrderDraftState.generateInvoiceCode(if (draft.isReturn) "SR" else "SL"),
              isReturn = draft.isReturn,
              channel = draft.channel,
            )
          _toasts.emit(
            if (draft.isReturn) UiToast.Show("বিক্রয় রিটার্ন সংরক্ষিত হয়েছে", "Sales return saved")
            else UiToast.Show("বিক্রয় মেমো সফলভাবে সম্পন্ন হয়েছে", "Sale completed successfully")
          )
          onCompletedSale(saleId)
        }
        .onFailure { err ->
          _saleDraft.update { it.copy(isSubmitting = false) }
          emitError(err)
        }
    }
  }

  // Purchase Draft Actions
  fun setPurchaseInvoice(value: String) = _purchaseDraft.update { it.copy(invoiceNumber = value) }

  fun setPurchaseReturn(isReturn: Boolean) =
    _purchaseDraft.update {
      it.copy(
        isReturn = isReturn,
        invoiceNumber = OrderDraftState.generateInvoiceCode(if (isReturn) "RT" else "PR"),
      )
    }

  fun selectPurchaseSupplier(supplierId: Long?) =
    _purchaseDraft.update { it.copy(selectedPartyId = supplierId) }

  fun setPurchaseDiscount(text: String) = _purchaseDraft.update { it.copy(discountText = text) }

  fun setPurchasePaid(text: String) = _purchaseDraft.update { it.copy(paidAmountText = text) }

  fun fillPurchaseFullPaid() =
    _purchaseDraft.update { st ->
      val t = st.totalAmount
      st.copy(paidAmountText = if (t > 0.0) String.format(Locale.US, "%.2f", t) else "")
    }

  fun setPurchaseChannel(channel: PaymentChannel) =
    _purchaseDraft.update { it.copy(channel = channel) }

  fun addProductToPurchaseCart(product: ProductEntity) {
    _purchaseDraft.update { draft ->
      val idx = draft.lines.indexOfFirst { it.productId == product.id }
      if (idx >= 0) {
        val nextLines =
          draft.lines.mapIndexed { i, line ->
            if (i == idx) {
              val nextQty = line.quantity + 1.0
              line.copy(
                quantityText =
                  if (nextQty % 1.0 == 0.0) nextQty.toLong().toString() else nextQty.toString()
              )
            } else line
          }
        draft.copy(lines = nextLines)
      } else {
        draft.copy(
          lines =
            draft.lines +
              DraftCartLine(
                productId = product.id,
                productName = product.name,
                unit = product.unit,
                currentStock = product.stockQty,
                currentAvgCost = product.avgPurchaseCost,
                warrantyMonths = product.warrantyMonths,
                quantityText = "1",
                unitPriceText = if (product.purchasePrice > 0.0) product.purchasePrice.toString() else "0",
              )
        )
      }
    }
  }

  fun updatePurchaseLine(productId: Long, qtyText: String, priceText: String) {
    _purchaseDraft.update { draft ->
      draft.copy(
        lines =
          draft.lines.map {
            if (it.productId == productId) it.copy(quantityText = qtyText, unitPriceText = priceText)
            else it
          }
      )
    }
  }

  fun removePurchaseLine(productId: Long) =
    _purchaseDraft.update { draft -> draft.copy(lines = draft.lines.filterNot { it.productId == productId }) }

  fun submitPurchase(onDone: () -> Unit = {}) {
    val draft = _purchaseDraft.value
    if (draft.isSubmitting) return
    viewModelScope.launch {
      _purchaseDraft.update { it.copy(isSubmitting = true) }
      val supplier = uiState.value.suppliers.firstOrNull { it.id == draft.selectedPartyId }
      val items = draft.lines.map { CartItemInput(it.productId, it.quantity, it.unitPrice) }
      repository
        .completePurchaseTransaction(
          invoiceNumber = draft.invoiceNumber,
          supplierId = supplier?.id ?: 0L,
          supplierName = supplier?.name ?: "সাপ্লায়ার",
          items = items,
          discount = draft.discount,
          paidAmount = draft.paidAmount,
          channel = draft.channel,
          isReturn = draft.isReturn,
        )
        .onSuccess {
          _purchaseDraft.value =
            OrderDraftState(
              invoiceNumber = OrderDraftState.generateInvoiceCode(if (draft.isReturn) "RT" else "PR"),
              isReturn = draft.isReturn,
              channel = draft.channel,
            )
          _toasts.emit(
            if (draft.isReturn) UiToast.Show("ক্রয় রিটার্ন সম্পন্ন হয়েছে", "Purchase return saved")
            else UiToast.Show("ক্রয় হিসাব সফলভাবে সংরক্ষিত হয়েছে", "Purchase saved successfully")
          )
          onDone()
        }
        .onFailure { err ->
          _purchaseDraft.update { it.copy(isSubmitting = false) }
          emitError(err)
        }
    }
  }

  fun saveProduct(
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
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository
        .saveProduct(
          name,
          brand,
          sku,
          category,
          unit,
          purchasePrice,
          sellingPrice,
          stockQty,
          lowStockThreshold,
          warrantyMonths,
          existingId,
        )
        .onSuccess {
          _toasts.emit(UiToast.Show("পণ্য সংরক্ষিত হয়েছে", "Product saved"))
          onDone()
        }
        .onFailure { emitError(it) }
    }
  }

  fun adjustStock(productId: Long, delta: Double, reason: String, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository
        .adjustProductStock(productId, delta, reason)
        .onSuccess {
          _toasts.emit(UiToast.Show("স্টক আপডেট করা হয়েছে", "Stock updated"))
          onDone()
        }
        .onFailure { emitError(it) }
    }
  }

  fun seedStarterCatalog() {
    viewModelScope.launch {
      repository.seedElectricMobileStarterCatalog()
      _toasts.emit(
        UiToast.Show("ইলেকট্রিক ও মোবাইল পণ্য তালিকা যোগ করা হয়েছে", "Starter catalog loaded")
      )
    }
  }

  fun saveParty(
    name: String,
    phone: String,
    address: String,
    notes: String,
    partyType: PartyType,
    openingBalance: Double = 0.0,
    onCreated: (Long) -> Unit = {},
  ) {
    viewModelScope.launch {
      repository
        .saveParty(name, phone, address, notes, partyType, openingBalance)
        .onSuccess { id ->
          _toasts.emit(UiToast.Show("তালিকায় যোগ করা হয়েছে", "Party added"))
          onCreated(id)
        }
        .onFailure { emitError(it) }
    }
  }

  fun settlePartyBalance(
    partyId: Long,
    amount: Double,
    channel: PaymentChannel,
    refCode: String,
    note: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository
        .settlePartyBalance(partyId, amount, channel, refCode, note)
        .onSuccess {
          _toasts.emit(UiToast.Show("লেনদেন সম্পন্ন হয়েছে", "Balance updated"))
          onDone()
        }
        .onFailure { emitError(it) }
    }
  }

  fun recordExpense(
    refCode: String,
    amount: Double,
    note: String,
    channel: PaymentChannel,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository
        .recordExpense(refCode, amount, note, channel)
        .onSuccess {
          _toasts.emit(UiToast.Show("খরচ ক্যাশবুকে যোগ হয়েছে", "Expense recorded"))
          onDone()
        }
        .onFailure { emitError(it) }
    }
  }

  fun recordDeposit(
    amount: Double,
    channel: PaymentChannel,
    note: String,
    refCode: String,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository
        .recordChannelTopUp(amount, channel, note, refCode)
        .onSuccess {
          _toasts.emit(UiToast.Show("টাকা জমা করা হয়েছে", "Funds added"))
          onDone()
        }
        .onFailure { emitError(it) }
    }
  }

  fun emitBackupMessage(bn: String, en: String, isError: Boolean = false) {
    viewModelScope.launch { _toasts.emit(UiToast.Show(bn, en, isError)) }
  }

  private suspend fun emitError(error: Throwable) {
    val (bn, en) =
      when (error.message) {
        "INVALID_INVOICE" -> "সঠিক ইনভয়েস নম্বর দিন" to "Enter a valid invoice number"
        "EMPTY_ITEMS" -> "কমপক্ষে একটি পণ্য যোগ করুন" to "Add at least one item"
        "INVALID_QTY" -> "পণ্যের পরিমাণ ০-এর বেশি হতে হবে" to "Quantity must be greater than zero"
        "INSUFFICIENT_STOCK" -> "পর্যাপ্ত স্টক নেই!" to "Insufficient stock available"
        "PRODUCT_NOT_FOUND" -> "পণ্য খুঁজে পাওয়া যায়নি" to "Product not found"
        "INVALID_AMOUNT" -> "সঠিক টাকার পরিমাণ লিখুন" to "Enter a valid amount"
        "EMPTY_NOTE" -> "খরচের বিবরণ লিখুন" to "Enter an expense note"
        "DUPLICATE_PAYMENT" -> "এই রেফারেন্স কোড দিয়ে আগেই এন্ট্রি আছে" to "Duplicate reference code"
        else -> "তথ্য যাচাই করে আবার চেষ্টা করুন" to "Please check inputs and try again"
      }
    _toasts.emit(UiToast.Show(bn, en, isError = true))
  }

  private data class BaseSnapshot(
    val profile: ShopProfileEntity,
    val products: List<ProductEntity>,
    val parties: List<PartyEntity>,
    val sales: List<SaleEntity>,
    val purchases: List<PurchaseEntity>,
  )

  class Factory(private val repository: BusinessRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return BusinessViewModel(repository) as T
    }
  }
}
