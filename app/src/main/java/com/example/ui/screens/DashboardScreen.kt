package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PurchaseEntity
import com.example.data.local.SaleEntity
import com.example.domain.AppLanguage
import com.example.ui.BusinessUiState
import com.example.ui.components.EmptyShopBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.WeeklySalesChartCard
import com.example.ui.components.tx
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.DeepTealLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters

@Composable
fun DashboardScreen(
  state: BusinessUiState,
  onNewSale: () -> Unit,
  onNewPurchase: () -> Unit,
  onRecordExpense: () -> Unit,
  onAddProduct: () -> Unit,
  onLoadStarterCatalog: () -> Unit,
  onOpenBackup: () -> Unit,
  onEditShopProfile: () -> Unit,
  onToggleLanguage: () -> Unit,
  onOpenInventory: () -> Unit,
  onOpenSaleDetail: (SaleEntity) -> Unit,
  onOpenPurchaseDetail: (PurchaseEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lang = state.shopProfile.language

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f).clickable(onClick = onEditShopProfile),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(
                Icons.Rounded.Storefront,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = state.shopProfile.shopName,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = tx(lang, "মোবাইল সার্ভিসিং, ট্রেনিং ও এক্সেসরিজ হিসাব", "Mobile Servicing, Training & Accessories"),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = onToggleLanguage,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_lang_btn"),
            ) {
              Icon(
                Icons.Rounded.Translate,
                contentDescription = tx(lang, "ভাষা পরিবর্তন", "Switch language"),
              )
            }
            FilledTonalButton(
              onClick = onOpenBackup,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("open_backup_btn"),
            ) {
              Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(tx(lang, "ব্যাকআপ", "Backup"))
            }
          }
        }
      }

      item {
        HeroSummaryCard(
          lang = lang,
          todaySales = state.todaySalesTotal,
          todayProfit = state.todayProfitTotal,
          inventoryValue = state.totalInventoryValue,
          netCash = state.netCashBalance,
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuickActionChip(
            icon = Icons.Rounded.PointOfSale,
            label = tx(lang, "নতুন বিক্রয়", "New Sale"),
            onClick = onNewSale,
            testTag = "quick_sale",
          )
          QuickActionChip(
            icon = Icons.Rounded.AddShoppingCart,
            label = tx(lang, "পণ্য ক্রয়", "Buy Stock"),
            onClick = onNewPurchase,
            testTag = "quick_purchase",
          )
          QuickActionChip(
            icon = Icons.Rounded.TrendingDown,
            label = tx(lang, "খরচ লিখুন", "Expense"),
            onClick = onRecordExpense,
            testTag = "quick_expense",
          )
          QuickActionChip(
            icon = Icons.Rounded.Inventory2,
            label = tx(lang, "পণ্য যোগ", "Add Item"),
            onClick = onAddProduct,
            testTag = "quick_add_product",
          )
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          MetricTile(
            title = tx(lang, "কাস্টমার বাকি (পাওনা)", "Receivables"),
            value = LedgerFormatters.money(state.totalReceivables),
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
          MetricTile(
            title = tx(lang, "সাপ্লায়ার দেনা", "Payables"),
            value = LedgerFormatters.money(state.totalPayables),
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      if (state.products.isEmpty()) {
        item {
          EmptyShopBanner(
            title = tx(lang, "আপনার শপের হিসাব শুরু করুন", "Start Your Electric & Mobile Shop"),
            subtitle =
              tx(
                lang,
                "চার্জার, কেবল, ইয়ারবাডস, এলইডি লাইট বা সুইচ-সকেট যোগ করুন অথবা ১ ক্লিকে ডেমো তালিকা লোড করুন।",
                "Add chargers, cables, earbuds, LED lights, or load a starter electric & mobile accessories catalog.",
              ),
            primaryActionLabel = tx(lang, "স্টার্টার পণ্য লোড করুন", "Load Starter Catalog"),
            onPrimaryAction = onLoadStarterCatalog,
            secondaryActionLabel = tx(lang, "নতুন পণ্য", "Add Product"),
            onSecondaryAction = onAddProduct,
          )
        }
      } else {
        item {
          WeeklySalesChartCard(bars = state.weeklySalesBars, lang = lang)
        }
      }

      if (state.lowStockProducts.isNotEmpty()) {
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenInventory),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    tx(
                      lang,
                      "${state.lowStockProducts.size} টি পণ্যের স্টক কমে গেছে",
                      "${state.lowStockProducts.size} low-stock item(s)",
                    ),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text =
                    state.lowStockProducts.take(3).joinToString(", ") {
                      "${it.name} (${LedgerFormatters.qty(it.stockQty)})"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              TextButton(onClick = onNewPurchase) {
                Text(tx(lang, "ক্রয় করুন", "Restock"))
              }
            }
          }
        }
      }

      if (state.sales.isNotEmpty()) {
        item {
          Text(
            text = tx(lang, "সাম্প্রতিক বিক্রয় মেমো", "Recent Sales"),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        items(state.sales.take(5), key = { "sale_${it.id}" }) { sale ->
          SaleRowCard(sale = sale, lang = lang, onClick = { onOpenSaleDetail(sale) })
        }
      }

      if (state.purchases.isNotEmpty()) {
        item {
          Text(
            text = tx(lang, "সাম্প্রতিক পণ্য ক্রয়", "Recent Purchases"),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        items(state.purchases.take(4), key = { "pur_${it.id}" }) { purchase ->
          PurchaseRowCard(purchase = purchase, lang = lang, onClick = { onOpenPurchaseDetail(purchase) })
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun HeroSummaryCard(
  lang: AppLanguage,
  todaySales: Double,
  todayProfit: Double,
  inventoryValue: Double,
  netCash: Double,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = Color.Transparent,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .clip(MaterialTheme.shapes.large)
          .background(Brush.linearGradient(colors = listOf(DeepTeal, DeepTealLight)))
          .padding(18.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column {
            Text(
              text = tx(lang, "আজকের মোট বিক্রয়", "Today's Sales"),
              style = MaterialTheme.typography.labelLarge,
              color = Color.White.copy(alpha = 0.78f),
            )
            Text(
              text = LedgerFormatters.money(todaySales),
              style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
              color = Color.White,
            )
          }
          Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
            Text(
              text = "${tx(lang, "লাভ", "Profit")}: ${LedgerFormatters.signedMoney(todayProfit)}",
              style = MaterialTheme.typography.labelMedium,
              color = Color(0xFF6EE7B7),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = tx(lang, "মোট স্টক মূল্য", "Stock Valuation"),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.72f),
            )
            Text(
              text = LedgerFormatters.money(inventoryValue),
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
              color = Color.White,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = tx(lang, "ক্যাশ ও অ্যাকাউন্ট ব্যালেন্স", "Net Cash & Accounts"),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.72f),
            )
            Text(
              text = LedgerFormatters.money(netCash),
              style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
              color = Color(0xFFFCD34D),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickActionChip(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  FilledTonalButton(
    onClick = onClick,
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(6.dp))
    Text(label, maxLines = 1)
  }
}

@Composable
private fun MetricTile(
  title: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accent))
        Text(
          text = title,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun SaleRowCard(sale: SaleEntity, lang: AppLanguage, onClick: () -> Unit) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              if (sale.isReturn) MaterialTheme.colorScheme.tertiaryContainer
              else MaterialTheme.colorScheme.primaryContainer
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.PointOfSale, contentDescription = null)
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "#${sale.invoiceNumber}",
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          )
          StatusPill(
            text = if (sale.isReturn) tx(lang, "রিটার্ন", "RETURN") else sale.paymentChannel.label(lang),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
        Text(
          text = "${sale.customerName} • ${LedgerFormatters.dateTime(sale.timestampMillis)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = LedgerFormatters.money(sale.totalAmount),
          style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          fontWeight = FontWeight.Bold,
        )
        Text(
          text =
            if (sale.dueAmount > 0.0) "${tx(lang, "বাকি", "Due")} ${LedgerFormatters.money(sale.dueAmount)}"
            else "${tx(lang, "লাভ", "Profit")} ${LedgerFormatters.signedMoney(sale.totalProfit)}",
          style = MaterialTheme.typography.labelSmall,
          color =
            if (sale.dueAmount > 0.0) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
fun PurchaseRowCard(purchase: PurchaseEntity, lang: AppLanguage, onClick: () -> Unit) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.ReceiptLong, contentDescription = null)
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "#${purchase.invoiceNumber}",
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          )
          StatusPill(
            text = if (purchase.isReturn) tx(lang, "ক্রয় রিটার্ন", "RETURN") else purchase.paymentChannel.label(lang),
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
        Text(
          text = "${purchase.supplierName} • ${LedgerFormatters.dateTime(purchase.timestampMillis)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = LedgerFormatters.money(purchase.totalAmount),
          style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          fontWeight = FontWeight.Bold,
        )
        if (purchase.dueAmount > 0.0) {
          Text(
            text = "${tx(lang, "দেনা", "Due")} ${LedgerFormatters.money(purchase.dueAmount)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}
