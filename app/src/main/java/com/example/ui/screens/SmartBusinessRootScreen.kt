package com.example.ui.screens

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.backup.BackupManager
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.SaleEntity
import com.example.data.repository.BusinessRepository
import com.example.domain.PartyType
import com.example.ui.BusinessViewModel
import com.example.ui.UiToast
import com.example.ui.components.AddPartyDialog
import com.example.ui.components.BackupRestoreSheet
import com.example.ui.components.ChannelDepositDialog
import com.example.ui.components.ProductEditorDialog
import com.example.ui.components.PurchaseDetailSheet
import com.example.ui.components.RecordExpenseDialog
import com.example.ui.components.SaleReceiptSheet
import com.example.ui.components.SettlePartyDialog
import com.example.ui.components.ShopProfileDialog
import com.example.ui.components.StockAdjustDialog
import com.example.ui.components.tx

private enum class AppDestination(
  val route: String,
  val bnLabel: String,
  val enLabel: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  DASHBOARD("dashboard", "হোম", "Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
  SALE("sale", "বিক্রয়", "Sale", Icons.Rounded.PointOfSale, Icons.Outlined.PointOfSale),
  PURCHASE("purchase", "ক্রয়", "Buy", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
  STOCK("stock", "স্টক", "Stock", Icons.Rounded.Inventory2, Icons.Outlined.Inventory2),
  CASHBOOK(
    "cashbook",
    "ক্যাশ",
    "Cash",
    Icons.Rounded.AccountBalanceWallet,
    Icons.Outlined.AccountBalanceWallet,
  ),
}

@Composable
fun SmartBusinessRootScreen(
  repo: BusinessRepository,
  backupManager: BackupManager,
  modifier: Modifier = Modifier,
) {
  val viewModel: BusinessViewModel = viewModel(factory = BusinessViewModel.Factory(repo))
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val saleDraft by viewModel.saleDraft.collectAsStateWithLifecycle()
  val purchaseDraft by viewModel.purchaseDraft.collectAsStateWithLifecycle()
  val lang = state.shopProfile.language

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }

  var showAddProduct by remember { mutableStateOf(false) }
  var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var adjustingProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var addingPartyType by remember { mutableStateOf<PartyType?>(null) }
  var settlingParty by remember { mutableStateOf<PartyEntity?>(null) }
  var showExpenseDialog by remember { mutableStateOf(false) }
  var showDepositDialog by remember { mutableStateOf(false) }
  var showBackupSheet by remember { mutableStateOf(false) }
  var showProfileDialog by remember { mutableStateOf(false) }
  var inspectedSaleId by remember { mutableStateOf<Long?>(null) }
  var inspectedPurchase by remember { mutableStateOf<PurchaseEntity?>(null) }

  LaunchedEffect(lang) {
    viewModel.toasts.collect { toast ->
      when (toast) {
        is UiToast.Show -> snackbarHostState.showSnackbar(tx(lang, toast.bnText, toast.enText))
      }
    }
  }

  val navigateToTab: (AppDestination) -> Unit = { dest ->
    navController.navigate(dest.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            AppDestination.entries.forEach { dest ->
              val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val label = tx(lang, dest.bnLabel, dest.enLabel)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(dest) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_${dest.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            AppDestination.entries.forEach { dest ->
              val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
              val label = tx(lang, dest.bnLabel, dest.enLabel)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(dest) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1) },
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = AppDestination.DASHBOARD.route,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          composable(AppDestination.DASHBOARD.route) {
            DashboardScreen(
              state = state,
              onNewSale = { navigateToTab(AppDestination.SALE) },
              onNewPurchase = { navigateToTab(AppDestination.PURCHASE) },
              onRecordExpense = { showExpenseDialog = true },
              onAddProduct = { showAddProduct = true },
              onLoadStarterCatalog = viewModel::seedStarterCatalog,
              onOpenBackup = { showBackupSheet = true },
              onEditShopProfile = { showProfileDialog = true },
              onToggleLanguage = viewModel::toggleLanguage,
              onOpenInventory = { navigateToTab(AppDestination.STOCK) },
              onOpenSaleDetail = { inspectedSaleId = it.id },
              onOpenPurchaseDetail = { inspectedPurchase = it },
            )
          }

          composable(AppDestination.SALE.route) {
            PosOrderScreen(
              isSaleMode = true,
              lang = lang,
              draft = saleDraft,
              products = state.products,
              parties = state.customers,
              onInvoiceChange = viewModel::setSaleInvoice,
              onReturnModeChange = viewModel::setSaleReturn,
              onSelectParty = viewModel::selectSaleCustomer,
              onAddPartyClick = { addingPartyType = PartyType.CUSTOMER },
              onAddProductClick = { showAddProduct = true },
              onAddProductToCart = viewModel::addProductToSaleCart,
              onUpdateLine = viewModel::updateSaleLine,
              onRemoveLine = viewModel::removeSaleLine,
              onDiscountChange = viewModel::setSaleDiscount,
              onPaidChange = viewModel::setSalePaid,
              onFillFullPaid = viewModel::fillSaleFullPaid,
              onChannelSelect = viewModel::setSaleChannel,
              onSubmit = { viewModel.submitSale(onCompletedSale = { saleId -> inspectedSaleId = saleId }) },
            )
          }

          composable(AppDestination.PURCHASE.route) {
            PosOrderScreen(
              isSaleMode = false,
              lang = lang,
              draft = purchaseDraft,
              products = state.products,
              parties = state.suppliers,
              onInvoiceChange = viewModel::setPurchaseInvoice,
              onReturnModeChange = viewModel::setPurchaseReturn,
              onSelectParty = viewModel::selectPurchaseSupplier,
              onAddPartyClick = { addingPartyType = PartyType.SUPPLIER },
              onAddProductClick = { showAddProduct = true },
              onAddProductToCart = viewModel::addProductToPurchaseCart,
              onUpdateLine = viewModel::updatePurchaseLine,
              onRemoveLine = viewModel::removePurchaseLine,
              onDiscountChange = viewModel::setPurchaseDiscount,
              onPaidChange = viewModel::setPurchasePaid,
              onFillFullPaid = viewModel::fillPurchaseFullPaid,
              onChannelSelect = viewModel::setPurchaseChannel,
              onSubmit = {
                viewModel.submitPurchase(onDone = { navigateToTab(AppDestination.DASHBOARD) })
              },
            )
          }

          composable(AppDestination.STOCK.route) {
            StockAndKhataScreen(
              lang = lang,
              products = state.products,
              customers = state.customers,
              suppliers = state.suppliers,
              movements = state.stockMovements,
              onAddProduct = { showAddProduct = true },
              onLoadStarterCatalog = viewModel::seedStarterCatalog,
              onEditProduct = { editingProduct = it },
              onAdjustStock = { adjustingProduct = it },
              onAddParty = { addingPartyType = it },
              onSettleParty = { settlingParty = it },
            )
          }

          composable(AppDestination.CASHBOOK.route) {
            CashbookScreen(
              lang = lang,
              transactions = state.accountTransactions,
              channelBalances = state.channelBalances,
              onRecordExpense = { showExpenseDialog = true },
              onRecordDeposit = { showDepositDialog = true },
            )
          }
        }
      }
    }
  }

  if (showAddProduct || editingProduct != null) {
    val target = editingProduct
    ProductEditorDialog(
      lang = lang,
      existing = target,
      onDismiss = {
        showAddProduct = false
        editingProduct = null
      },
      onSave = { name, brand, sku, cat, unit, buy, sell, qty, low, warranty ->
        viewModel.saveProduct(
          name,
          brand,
          sku,
          cat,
          unit,
          buy,
          sell,
          qty,
          low,
          warranty,
          existingId = target?.id,
          onDone = {
            showAddProduct = false
            editingProduct = null
          },
        )
      },
    )
  }

  if (adjustingProduct != null) {
    val target = adjustingProduct!!
    StockAdjustDialog(
      product = target,
      lang = lang,
      onDismiss = { adjustingProduct = null },
      onConfirm = { delta, reason ->
        viewModel.adjustStock(target.id, delta, reason) { adjustingProduct = null }
      },
    )
  }

  if (addingPartyType != null) {
    val pType = addingPartyType!!
    AddPartyDialog(
      partyType = pType,
      lang = lang,
      onDismiss = { addingPartyType = null },
      onSave = { name, phone, address, notes, due ->
        viewModel.saveParty(name, phone, address, notes, pType, due) { newId ->
          if (pType == PartyType.CUSTOMER) viewModel.selectSaleCustomer(newId)
          else viewModel.selectPurchaseSupplier(newId)
          addingPartyType = null
        }
      },
    )
  }

  if (settlingParty != null) {
    val target = settlingParty!!
    SettlePartyDialog(
      party = target,
      lang = lang,
      onDismiss = { settlingParty = null },
      onConfirm = { amount, channel, ref, note ->
        viewModel.settlePartyBalance(target.id, amount, channel, ref, note) {
          settlingParty = null
        }
      },
    )
  }

  if (showExpenseDialog) {
    RecordExpenseDialog(
      lang = lang,
      onDismiss = { showExpenseDialog = false },
      onConfirm = { ref, amount, note, channel ->
        viewModel.recordExpense(ref, amount, note, channel) { showExpenseDialog = false }
      },
    )
  }

  if (showDepositDialog) {
    ChannelDepositDialog(
      lang = lang,
      onDismiss = { showDepositDialog = false },
      onConfirm = { amount, channel, note, ref ->
        viewModel.recordDeposit(amount, channel, note, ref) { showDepositDialog = false }
      },
    )
  }

  if (showProfileDialog) {
    ShopProfileDialog(
      profile = state.shopProfile,
      onDismiss = { showProfileDialog = false },
      onSave = { name, owner, mobile, address, nextLang ->
        viewModel.saveShopProfile(name, owner, mobile, address, nextLang) {
          showProfileDialog = false
        }
      },
    )
  }

  if (showBackupSheet) {
    BackupRestoreSheet(
      backupManager = backupManager,
      lang = lang,
      onDismiss = { showBackupSheet = false },
      onNotice = { bn, en, err -> viewModel.emitBackupMessage(bn, en, err) },
    )
  }

  if (inspectedSaleId != null) {
    val sale = state.sales.firstOrNull { it.id == inspectedSaleId }
    if (sale != null) {
      val items by
        viewModel.observeSaleItems(sale.id).collectAsStateWithLifecycle(initialValue = emptyList())
      SaleReceiptSheet(
        sale = sale,
        items = items,
        shopProfile = state.shopProfile,
        lang = lang,
        onDismiss = { inspectedSaleId = null },
      )
    }
  }

  if (inspectedPurchase != null) {
    val purchase = inspectedPurchase!!
    val items by
      viewModel.observePurchaseItems(purchase.id).collectAsStateWithLifecycle(initialValue = emptyList())
    PurchaseDetailSheet(
      purchase = purchase,
      items = items,
      lang = lang,
      onDismiss = { inspectedPurchase = null },
    )
  }
}
