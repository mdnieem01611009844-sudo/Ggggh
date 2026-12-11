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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.domain.AccountingEngine
import com.example.domain.AppLanguage
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory
import com.example.ui.DraftCartLine
import com.example.ui.OrderDraftState
import com.example.ui.components.PaymentChannelSelector
import com.example.ui.components.StatusPill
import com.example.ui.components.tx
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosOrderScreen(
  isSaleMode: Boolean,
  lang: AppLanguage,
  draft: OrderDraftState,
  products: List<ProductEntity>,
  parties: List<PartyEntity>,
  onInvoiceChange: (String) -> Unit,
  onReturnModeChange: (Boolean) -> Unit,
  onSelectParty: (Long?) -> Unit,
  onAddPartyClick: () -> Unit,
  onAddProductClick: () -> Unit,
  onAddProductToCart: (ProductEntity) -> Unit,
  onUpdateLine: (productId: Long, qtyText: String, priceText: String) -> Unit,
  onRemoveLine: (productId: Long) -> Unit,
  onDiscountChange: (String) -> Unit,
  onPaidChange: (String) -> Unit,
  onFillFullPaid: () -> Unit,
  onChannelSelect: (PaymentChannel) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showProductPicker by remember { mutableStateOf(false) }

  val title =
    when {
      isSaleMode && !draft.isReturn -> tx(lang, "পণ্য বিক্রয় (POS মেমো)", "New Sale (Cash Memo)")
      isSaleMode && draft.isReturn -> tx(lang, "বিক্রয় রিটার্ন", "Sales Return")
      !isSaleMode && !draft.isReturn -> tx(lang, "পণ্য ক্রয় এন্ট্রি", "New Stock Purchase")
      else -> tx(lang, "ক্রয় রিটার্ন", "Purchase Return")
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
      }

      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = !draft.isReturn,
            onClick = { onReturnModeChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {
              Icon(
                if (isSaleMode) Icons.Rounded.PointOfSale else Icons.Rounded.ShoppingBag,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
          ) {
            Text(
              if (isSaleMode) tx(lang, "বিক্রয়", "Sale")
              else tx(lang, "ক্রয়", "Purchase")
            )
          }
          SegmentedButton(
            selected = draft.isReturn,
            onClick = { onReturnModeChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {
              Icon(Icons.Rounded.AssignmentReturn, contentDescription = null, modifier = Modifier.size(18.dp))
            },
          ) {
            Text(
              if (isSaleMode) tx(lang, "বিক্রয় ফেরত", "Sale Return")
              else tx(lang, "ক্রয় ফেরত", "Buy Return")
            )
          }
        }
      }

      item {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = draft.invoiceNumber,
              onValueChange = onInvoiceChange,
              label = { Text(tx(lang, "মেমো / ইনভয়েস #", "Memo / Invoice #")) },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
              modifier = Modifier.fillMaxWidth(),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  if (isSaleMode) tx(lang, "কাস্টমার নির্বাচন", "Customer")
                  else tx(lang, "সাপ্লায়ার নির্বাচন", "Supplier"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              TextButton(onClick = onAddPartyClick, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  if (isSaleMode) tx(lang, "নতুন কাস্টমার", "New Customer")
                  else tx(lang, "নতুন সাপ্লায়ার", "New Supplier")
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = draft.selectedPartyId == null,
                onClick = { onSelectParty(null) },
                label = {
                  Text(
                    if (isSaleMode) tx(lang, "নগদ কাস্টমার", "Walk-in")
                    else tx(lang, "নগদ সাপ্লায়ার", "Walk-in")
                  )
                },
              )
              parties.forEach { party ->
                FilterChip(
                  selected = draft.selectedPartyId == party.id,
                  onClick = { onSelectParty(party.id) },
                  label = {
                    val bal =
                      if (party.currentBalance > 0.0) " (${LedgerFormatters.money(party.currentBalance)})"
                      else ""
                    Text("${party.name}$bal", maxLines = 1)
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${tx(lang, "পণ্যের তালিকা", "Items")} (${draft.lines.size})",
            style = MaterialTheme.typography.titleMedium,
          )
          OutlinedButton(
            onClick = { showProductPicker = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("pick_item_btn"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(tx(lang, "পণ্য যোগ করুন", "Add Item"))
          }
        }
      }

      if (draft.lines.isEmpty()) {
        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text =
                  if (products.isEmpty())
                    tx(lang, "প্রথমে স্টকে পণ্য যোগ করুন", "Add products to catalog first")
                  else tx(lang, "উপরের 'পণ্য যোগ করুন' বাটনে চাপ দিন", "Tap 'Add Item' to build the bill"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (products.isEmpty()) {
                Button(onClick = onAddProductClick) {
                  Text(tx(lang, "নতুন পণ্য তৈরি করুন", "Create Product"))
                }
              }
            }
          }
        }
      } else {
        items(draft.lines, key = { it.productId }) { line ->
          OrderLineCard(
            line = line,
            isSaleMode = isSaleMode,
            isReturn = draft.isReturn,
            lang = lang,
            onUpdate = { qty, price -> onUpdateLine(line.productId, qty, price) },
            onRemove = { onRemoveLine(line.productId) },
          )
        }
      }

      item {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = draft.discountText,
                onValueChange = onDiscountChange,
                label = { Text(tx(lang, "ছাড় (৳)", "Discount (৳)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = draft.paidAmountText,
                onValueChange = onPaidChange,
                label = { Text(tx(lang, "জমা / পরিশোধ (৳)", "Paid (৳)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingIcon = {
                  TextButton(onClick = onFillFullPaid) {
                    Text(tx(lang, "সব", "Full"), style = MaterialTheme.typography.labelSmall)
                  }
                },
                singleLine = true,
                modifier = Modifier.weight(1.3f),
              )
            }

            Text(
              text = tx(lang, "পেমেন্ট মাধ্যম", "Payment Channel"),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PaymentChannelSelector(selected = draft.channel, lang = lang, onSelect = onChannelSelect)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            BillLine(tx(lang, "মোট মূল্য", "Subtotal"), LedgerFormatters.money(draft.subtotal))
            BillLine(tx(lang, "সর্বমোট বিল", "Net Total"), LedgerFormatters.money(draft.totalAmount), bold = true)
            BillLine(
              tx(lang, "বাকি থাকবে", "Balance Due"),
              LedgerFormatters.money(draft.dueAmount),
              isError = draft.dueAmount > 0.0,
            )
            if (isSaleMode && draft.lines.isNotEmpty()) {
              BillLine(
                tx(lang, "আনুমানিক লাভ", "Estimated Profit"),
                LedgerFormatters.signedMoney(draft.estimatedProfit),
                isPositive = draft.estimatedProfit >= 0.0,
              )
            }

            Button(
              onClick = onSubmit,
              enabled = !draft.isSubmitting,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (draft.isReturn) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.primary
                ),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_order_btn"),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  when {
                    isSaleMode && !draft.isReturn -> tx(lang, "বিক্রয় সম্পন্ন ও মেমো তৈরি", "Complete Sale")
                    isSaleMode && draft.isReturn -> tx(lang, "বিক্রয় রিটার্ন সেভ", "Save Sale Return")
                    !isSaleMode && !draft.isReturn -> tx(lang, "ক্রয় সম্পন্ন ও স্টক আপডেট", "Complete Purchase")
                    else -> tx(lang, "ক্রয় রিটার্ন সেভ", "Save Purchase Return")
                  },
                style = MaterialTheme.typography.titleSmall,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  if (showProductPicker) {
    CategoryProductPickerDialog(
      products = products,
      isSaleMode = isSaleMode,
      lang = lang,
      onDismiss = { showProductPicker = false },
      onPick = {
        onAddProductToCart(it)
        showProductPicker = false
      },
      onCreateNew = {
        showProductPicker = false
        onAddProductClick()
      },
    )
  }
}

@Composable
private fun OrderLineCard(
  line: DraftCartLine,
  isSaleMode: Boolean,
  isReturn: Boolean,
  lang: AppLanguage,
  onUpdate: (qty: String, price: String) -> Unit,
  onRemove: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = line.productName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
          val wLabel =
            if (line.warrantyMonths > 0) " • ${line.warrantyMonths} ${tx(lang, "মাস ওয়ারেন্টি", "mo warranty")}"
            else ""
          Text(
            text =
              "${tx(lang, "স্টক", "Stock")}: ${LedgerFormatters.qty(line.currentStock)} ${line.unit}$wLabel",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onRemove, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
          value = line.quantityText,
          onValueChange = { onUpdate(it, line.unitPriceText) },
          label = { Text(tx(lang, "পরিমাণ", "Qty")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(0.9f),
        )
        OutlinedTextField(
          value = line.unitPriceText,
          onValueChange = { onUpdate(line.quantityText, it) },
          label = { Text(tx(lang, "দর (৳)", "Rate (৳)")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(1.1f),
        )
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
          Text(
            text = LedgerFormatters.money(line.lineTotal),
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.Bold,
          )
          if (!isSaleMode && !isReturn && line.quantity > 0.0) {
            val nextAvg =
              AccountingEngine.computeWeightedAverageCost(
                line.currentStock,
                line.currentAvgCost,
                line.quantity,
                line.unitPrice,
              )
            StatusPill(
              text = "${tx(lang, "গড়", "Avg")} ${LedgerFormatters.money(nextAvg)}",
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          } else if (isSaleMode) {
            val lineProfit =
              AccountingEngine.computeLineProfit(line.quantity, line.unitPrice, line.currentAvgCost)
            Text(
              text = "${tx(lang, "লাভ", "P")}: ${LedgerFormatters.signedMoney(lineProfit)}",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (lineProfit >= 0.0) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BillLine(
  label: String,
  value: String,
  bold: Boolean = false,
  isError: Boolean = false,
  isPositive: Boolean = false,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
      color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style =
        (if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge)
          .copy(fontFamily = JetBrainsMonoFamily),
      color =
        when {
          isError -> MaterialTheme.colorScheme.error
          isPositive -> MaterialTheme.colorScheme.secondary
          else -> MaterialTheme.colorScheme.onSurface
        },
    )
  }
}

@Composable
private fun CategoryProductPickerDialog(
  products: List<ProductEntity>,
  isSaleMode: Boolean,
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onPick: (ProductEntity) -> Unit,
  onCreateNew: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }

  val filtered =
    remember(products, query, selectedCategory) {
      products.filter { p ->
        val mCat = selectedCategory == null || p.category == selectedCategory
        val mQ =
          query.isBlank() ||
            p.name.contains(query, true) ||
            p.brand.contains(query, true) ||
            p.sku.contains(query, true)
        mCat && mQ
      }
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(tx(lang, "পণ্য নির্বাচন করুন", "Select Product")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          placeholder = { Text(tx(lang, "নাম, ব্র্যান্ড বা কোড লিখুন...", "Search name, brand, SKU...")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text(tx(lang, "সব", "All")) },
          )
          ProductCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
              label = { Text(cat.label(lang), maxLines = 1) },
            )
          }
        }

        if (filtered.isEmpty()) {
          Text(tx(lang, "কোনো পণ্য পাওয়া যায়নি", "No matching products"))
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().height(250.dp),
          ) {
            items(filtered, key = { it.id }) { prod ->
              Surface(
                onClick = { onPick(prod) },
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(prod.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                      "${tx(lang, "স্টক", "Stock")}: ${LedgerFormatters.qty(prod.stockQty)} ${prod.unit} • ${prod.brand.ifBlank { prod.sku }}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Text(
                    text =
                      LedgerFormatters.money(
                        if (isSaleMode) prod.sellingPrice else prod.purchasePrice
                      ),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onCreateNew) { Text(tx(lang, "+ নতুন পণ্য", "+ New Product")) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বন্ধ", "Close")) }
    },
  )
}
