package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.data.local.StockMovementEntity
import com.example.domain.AppLanguage
import com.example.domain.PartyType
import com.example.domain.ProductCategory
import com.example.ui.components.EmptyShopBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.tx
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockAndKhataScreen(
  lang: AppLanguage,
  products: List<ProductEntity>,
  customers: List<PartyEntity>,
  suppliers: List<PartyEntity>,
  movements: List<StockMovementEntity>,
  onAddProduct: () -> Unit,
  onLoadStarterCatalog: () -> Unit,
  onEditProduct: (ProductEntity) -> Unit,
  onAdjustStock: (ProductEntity) -> Unit,
  onAddParty: (PartyType) -> Unit,
  onSettleParty: (PartyEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeTab by remember { mutableIntStateOf(0) }
  var query by remember { mutableStateOf("") }
  var categoryFilter by remember { mutableStateOf<ProductCategory?>(null) }
  var lowStockOnly by remember { mutableStateOf(false) }

  val filteredProducts =
    remember(products, query, categoryFilter, lowStockOnly) {
      products.filter { p ->
        val mCat = categoryFilter == null || p.category == categoryFilter
        val mLow = !lowStockOnly || p.stockQty <= p.lowStockThreshold
        val mQ =
          query.isBlank() ||
            p.name.contains(query, true) ||
            p.brand.contains(query, true) ||
            p.sku.contains(query, true)
        mCat && mLow && mQ
      }
    }

  val filteredCustomers =
    remember(customers, query) {
      customers.filter { query.isBlank() || it.name.contains(query, true) || it.phone.contains(query, true) }
    }

  val filteredSuppliers =
    remember(suppliers, query) {
      suppliers.filter { query.isBlank() || it.name.contains(query, true) || it.phone.contains(query, true) }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = tx(lang, "স্টক ও বাকি খাতা", "Inventory & Khata"),
          style = MaterialTheme.typography.headlineMedium,
        )
      }

      item {
        val tabs =
          listOf(
            tx(lang, "পণ্য", "Products"),
            tx(lang, "বাকি খাতা", "Khata"),
            tx(lang, "স্টক লগ", "History"),
          )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          tabs.forEachIndexed { idx, label ->
            SegmentedButton(
              selected = activeTab == idx,
              onClick = { activeTab = idx },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
            ) {
              Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        }
      }

      if (activeTab < 2) {
        item {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = {
              Text(
                if (activeTab == 0) tx(lang, "পণ্য, ব্র্যান্ড বা কোড খুঁজুন...", "Search product, brand, SKU...")
                else tx(lang, "নাম বা মোবাইল নম্বর খুঁজুন...", "Search name or mobile...")
              )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      when (activeTab) {
        0 -> {
          item {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              FilterChip(
                selected = lowStockOnly,
                onClick = { lowStockOnly = !lowStockOnly },
                label = { Text(tx(lang, "লো স্টক", "Low Stock")) },
              )
              ProductCategory.entries.forEach { cat ->
                FilterChip(
                  selected = categoryFilter == cat,
                  onClick = { categoryFilter = if (categoryFilter == cat) null else cat },
                  label = { Text(cat.label(lang), maxLines = 1) },
                )
              }
            }
          }

          if (filteredProducts.isEmpty()) {
            item {
              EmptyShopBanner(
                title = tx(lang, "কোনো পণ্য নেই", "No products found"),
                subtitle =
                  tx(
                    lang,
                    "আপনার দোকানের চার্জার, কেবল, লাইট, ফ্যান বা সুইচ যোগ করুন।",
                    "Add chargers, cables, lights, fans, or load our starter catalog.",
                  ),
                primaryActionLabel = tx(lang, "নতুন পণ্য", "Add Product"),
                onPrimaryAction = onAddProduct,
                secondaryActionLabel =
                  if (products.isEmpty()) tx(lang, "স্টার্টার তালিকা", "Starter Catalog") else null,
                onSecondaryAction = if (products.isEmpty()) onLoadStarterCatalog else null,
              )
            }
          } else {
            items(filteredProducts, key = { it.id }) { product ->
              ProductItemCard(
                product = product,
                lang = lang,
                onEdit = { onEditProduct(product) },
                onAdjust = { onAdjustStock(product) },
              )
            }
          }
        }

        1 -> {
          item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = { onAddParty(PartyType.CUSTOMER) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(tx(lang, "কাস্টমার", "Customer"))
              }
              OutlinedButton(
                onClick = { onAddParty(PartyType.SUPPLIER) },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(tx(lang, "সাপ্লায়ার", "Supplier"))
              }
            }
          }

          item {
            Text(
              text = tx(lang, "কাস্টমার বাকি (পাওনা)", "Customers (Receivable)"),
              style = MaterialTheme.typography.titleMedium,
            )
          }
          if (filteredCustomers.isEmpty()) {
            item {
              Text(
                text = tx(lang, "কোনো কাস্টমার যোগ করা হয়নি", "No customers added yet"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            items(filteredCustomers, key = { "cust_${it.id}" }) { party ->
              PartyCard(party = party, lang = lang, onSettle = { onSettleParty(party) })
            }
          }

          item {
            Text(
              text = tx(lang, "সাপ্লায়ার দেনা", "Suppliers (Payable)"),
              style = MaterialTheme.typography.titleMedium,
            )
          }
          if (filteredSuppliers.isEmpty()) {
            item {
              Text(
                text = tx(lang, "কোনো সাপ্লায়ার যোগ করা হয়নি", "No suppliers added yet"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            items(filteredSuppliers, key = { "sup_${it.id}" }) { party ->
              PartyCard(party = party, lang = lang, onSettle = { onSettleParty(party) })
            }
          }
        }

        else -> {
          if (movements.isEmpty()) {
            item {
              Text(
                text = tx(lang, "এখনো কোনো স্টক মুভমেন্ট নেই", "No stock movements recorded yet"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            items(movements, key = { it.id }) { movement ->
              MovementItemRow(movement = movement)
            }
          }
        }
      }
    }

    if (activeTab == 0) {
      FloatingActionButton(
        onClick = onAddProduct,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = tx(lang, "নতুন পণ্য", "Add product"))
      }
    }
  }
}

@Composable
private fun ProductItemCard(
  product: ProductEntity,
  lang: AppLanguage,
  onEdit: () -> Unit,
  onAdjust: () -> Unit,
) {
  val isLow = product.stockQty <= product.lowStockThreshold
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(
            text = "${product.category.label(lang)} • ${product.brand.ifBlank { product.sku }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StatusPill(
          text =
            "${LedgerFormatters.qty(product.stockQty)} ${product.unit}" +
              if (isLow) " • LOW" else "",
          containerColor =
            if (isLow) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
          contentColor =
            if (isLow) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }

      if (product.warrantyMonths > 0) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(
            Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "${product.warrantyMonths} ${tx(lang, "মাস ওয়ারেন্টি", "months warranty")}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CostStat(tx(lang, "গড় ক্রয়", "Avg Cost"), LedgerFormatters.money(product.avgPurchaseCost), Modifier.weight(1f))
        CostStat(tx(lang, "শেষ ক্রয়", "Last Buy"), LedgerFormatters.money(product.purchasePrice), Modifier.weight(1f))
        CostStat(tx(lang, "বিক্রয় দর", "Sell Price"), LedgerFormatters.money(product.sellingPrice), Modifier.weight(1f))
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        OutlinedButton(onClick = onAdjust, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(tx(lang, "সমন্বয়", "Adjust"))
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Edit, contentDescription = "Edit")
        }
      }
    }
  }
}

@Composable
private fun CostStat(label: String, value: String, modifier: Modifier = Modifier) {
  Column(modifier = modifier) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun PartyCard(party: PartyEntity, lang: AppLanguage, onSettle: () -> Unit) {
  val isCustomer = party.partyType == PartyType.CUSTOMER
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(party.name, style = MaterialTheme.typography.titleMedium)
        if (party.phone.isNotBlank()) {
          Text(party.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
          text =
            if (isCustomer) "${tx(lang, "পাওনা", "Due")}: ${LedgerFormatters.money(party.currentBalance)}"
            else "${tx(lang, "দেনা", "Payable")}: ${LedgerFormatters.money(party.currentBalance)}",
          style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          color =
            if (party.currentBalance <= 0.0) MaterialTheme.colorScheme.secondary
            else if (isCustomer) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error,
        )
      }
      if (party.currentBalance > 0.0) {
        Button(onClick = onSettle, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isCustomer) tx(lang, "আদায়", "Collect") else tx(lang, "পরিশোধ", "Pay"))
        }
      }
    }
  }
}

@Composable
private fun MovementItemRow(movement: StockMovementEntity) {
  val isIn = movement.quantityDelta >= 0.0
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector =
          when {
            movement.movementType.contains("ADJUSTMENT") -> Icons.Rounded.SwapHoriz
            isIn -> Icons.Rounded.ArrowDownward
            else -> Icons.Rounded.ArrowUpward
          },
        contentDescription = null,
        tint = if (isIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(movement.productName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          text = "${movement.reason} • ${LedgerFormatters.dateTime(movement.timestampMillis)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      val prefix = if (movement.quantityDelta > 0) "+" else ""
      Text(
        text = "$prefix${LedgerFormatters.qty(movement.quantityDelta)}",
        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
        color = if (isIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
      )
    }
  }
}
