package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PartyEntity
import com.example.data.local.ProductEntity
import com.example.domain.AppLanguage
import com.example.domain.PartyType
import com.example.domain.PaymentChannel
import com.example.domain.ProductCategory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters

@Composable
fun ProductEditorDialog(
  lang: AppLanguage,
  existing: ProductEntity? = null,
  onDismiss: () -> Unit,
  onSave:
    (
      name: String,
      brand: String,
      sku: String,
      category: ProductCategory,
      unit: String,
      buyPrice: Double,
      sellPrice: Double,
      stockQty: Double,
      lowThreshold: Double,
      warrantyMonths: Int,
    ) -> Unit,
) {
  var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
  var brand by remember(existing) { mutableStateOf(existing?.brand ?: "") }
  var sku by remember(existing) { mutableStateOf(existing?.sku ?: "") }
  var category by remember(existing) { mutableStateOf(existing?.category ?: ProductCategory.CHARGER_CABLE) }
  var unit by remember(existing) { mutableStateOf(existing?.unit ?: "পিস") }
  var buyPrice by remember(existing) { mutableStateOf(existing?.purchasePrice?.toString() ?: "") }
  var sellPrice by remember(existing) { mutableStateOf(existing?.sellingPrice?.toString() ?: "") }
  var qty by remember(existing) { mutableStateOf(existing?.stockQty?.let { LedgerFormatters.qty(it) } ?: "0") }
  var threshold by remember(existing) {
    mutableStateOf(existing?.lowStockThreshold?.let { LedgerFormatters.qty(it) } ?: "5")
  }
  var warranty by remember(existing) { mutableStateOf(existing?.warrantyMonths?.toString() ?: "0") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        if (existing == null) tx(lang, "নতুন পণ্য যোগ করুন", "Add New Product")
        else tx(lang, "পণ্য আপডেট করুন", "Edit Product")
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(tx(lang, "পণ্যের নাম*", "Product Name*")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("product_name_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = brand,
            onValueChange = { brand = it },
            label = { Text(tx(lang, "ব্র্যান্ড/মডেল", "Brand/Model")) },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = sku,
            onValueChange = { sku = it },
            label = { Text(tx(lang, "কোড/SKU", "SKU")) },
            singleLine = true,
            modifier = Modifier.weight(0.8f),
          )
        }
        Text(
          text = tx(lang, "ক্যাটাগরি", "Category"),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ProductCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.label(lang), maxLines = 1) },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = buyPrice,
            onValueChange = { buyPrice = it },
            label = { Text(tx(lang, "ক্রয় মূল্য (৳)", "Buy Price (৳)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = sellPrice,
            onValueChange = { sellPrice = it },
            label = { Text(tx(lang, "বিক্রয় মূল্য (৳)", "Sell Price (৳)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = qty,
            onValueChange = { qty = it },
            label = { Text(tx(lang, "স্টক পরিমাণ", "Stock Qty")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = unit,
            onValueChange = { unit = it },
            label = { Text(tx(lang, "একক", "Unit")) },
            singleLine = true,
            modifier = Modifier.weight(0.8f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = warranty,
            onValueChange = { warranty = it },
            label = { Text(tx(lang, "ওয়ারেন্টি (মাস)", "Warranty (Mo)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = threshold,
            onValueChange = { threshold = it },
            label = { Text(tx(lang, "লো-স্টক এলার্ট", "Low Alert")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            name,
            brand,
            sku,
            category,
            unit,
            buyPrice.toDoubleOrNull() ?: 0.0,
            sellPrice.toDoubleOrNull() ?: 0.0,
            qty.toDoubleOrNull() ?: 0.0,
            threshold.toDoubleOrNull() ?: 5.0,
            warranty.toIntOrNull() ?: 0,
          )
        },
        enabled = name.isNotBlank(),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("save_product_btn"),
      ) {
        Text(tx(lang, "সেভ করুন", "Save"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}

@Composable
fun AddPartyDialog(
  partyType: PartyType,
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onSave: (name: String, phone: String, address: String, notes: String, openingDue: Double) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var address by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var openingDue by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        if (partyType == PartyType.CUSTOMER) tx(lang, "নতুন কাস্টমার যোগ", "Add Customer")
        else tx(lang, "নতুন সাপ্লায়ার যোগ", "Add Supplier")
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(tx(lang, "নাম*", "Name*")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("party_name_input"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text(tx(lang, "মোবাইল (017XX-XXXXXX)", "Mobile (017XX-XXXXXX)")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text(tx(lang, "ঠিকানা / মার্কেট", "Address / Market")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = openingDue,
          onValueChange = { openingDue = it },
          label = {
            Text(
              if (partyType == PartyType.CUSTOMER)
                tx(lang, "পূর্বের বাকি পাওনা (৳)", "Opening Receivable (৳)")
              else tx(lang, "পূর্বের দেনা (৳)", "Opening Payable (৳)")
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text(tx(lang, "নোট", "Notes")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, phone, address, notes, openingDue.toDoubleOrNull() ?: 0.0) },
        enabled = name.isNotBlank(),
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(tx(lang, "সেভ করুন", "Save"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}

@Composable
fun SettlePartyDialog(
  party: PartyEntity,
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onConfirm: (amount: Double, channel: PaymentChannel, refCode: String, note: String) -> Unit,
) {
  var amountText by remember(party) {
    mutableStateOf(if (party.currentBalance > 0.0) party.currentBalance.toString() else "")
  }
  var refCode by remember { mutableStateOf("PAY-${System.currentTimeMillis() % 10000}") }
  var note by remember { mutableStateOf("") }
  var channel by remember { mutableStateOf(PaymentChannel.CASH) }

  val isCustomer = party.partyType == PartyType.CUSTOMER

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        if (isCustomer) tx(lang, "বাকি আদায় • ${party.name}", "Collect Due • ${party.name}")
        else tx(lang, "দেনা পরিশোধ • ${party.name}", "Pay Supplier • ${party.name}")
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "${tx(lang, "বর্তমান হিসাব:", "Current Balance:")} ${LedgerFormatters.money(party.currentBalance)}",
          style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
          color = if (isCustomer) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
        )
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text(tx(lang, "টাকার পরিমাণ (৳)*", "Amount (৳)*")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        PaymentChannelSelector(selected = channel, lang = lang, onSelect = { channel = it })
        OutlinedTextField(
          value = refCode,
          onValueChange = { refCode = it },
          label = { Text(tx(lang, "রেফারেন্স কোড", "Reference #")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(tx(lang, "মন্তব্য", "Note")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      val parsed = amountText.toDoubleOrNull() ?: 0.0
      Button(
        onClick = { onConfirm(parsed, channel, refCode, note) },
        enabled = parsed > 0.0,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(tx(lang, "জমা/পরিশোধ করুন", "Confirm"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}

@Composable
fun StockAdjustDialog(
  product: ProductEntity,
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onConfirm: (delta: Double, reason: String) -> Unit,
) {
  var deltaText by remember { mutableStateOf("") }
  var reason by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(tx(lang, "স্টক সমন্বয় • ${product.name}", "Adjust Stock • ${product.name}")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "${tx(lang, "বর্তমান স্টক:", "On hand:")} ${LedgerFormatters.qty(product.stockQty)} ${product.unit}",
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = deltaText,
          onValueChange = { deltaText = it },
          label = { Text(tx(lang, "কম/বেশি পরিমাণ (যেমন 5 বা -2)", "Qty Change (e.g. 5 or -2)")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text(tx(lang, "কারণ (যেমন নষ্ট / গণনা)", "Reason")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      val parsed = deltaText.toDoubleOrNull() ?: 0.0
      Button(onClick = { onConfirm(parsed, reason) }, enabled = parsed != 0.0) {
        Text(tx(lang, "আপডেট", "Update"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}

@Composable
fun RecordExpenseDialog(
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onConfirm: (refCode: String, amount: Double, note: String, channel: PaymentChannel) -> Unit,
) {
  var refCode by remember { mutableStateOf("EXP-${System.currentTimeMillis() % 10000}") }
  var amountText by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var channel by remember { mutableStateOf(PaymentChannel.CASH) }

  val quickNotes =
    if (lang == AppLanguage.BN) listOf("দোকান ভাড়া", "বিদ্যুৎ বিল", "কুরিয়ার/যাতায়াত", "স্টাফ খরচ", "চা-নাস্তা")
    else listOf("Shop Rent", "Electricity Bill", "Courier/Transport", "Staff Expense", "Tea/Snacks")

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(tx(lang, "নতুন খরচ লিখুন", "Record Expense")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text(tx(lang, "খরচের টাকা (৳)*", "Amount (৳)*")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("expense_amount_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          quickNotes.forEach { preset ->
            FilterChip(
              selected = note == preset,
              onClick = { note = preset },
              label = { Text(preset) },
            )
          }
        }
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(tx(lang, "খরচের বিবরণ*", "Expense Note*")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("expense_note_input"),
        )
        OutlinedTextField(
          value = refCode,
          onValueChange = { refCode = it },
          label = { Text(tx(lang, "রেফারেন্স কোড", "Reference Code")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        PaymentChannelSelector(selected = channel, lang = lang, onSelect = { channel = it })
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(refCode, amountText.toDoubleOrNull() ?: 0.0, note, channel) },
        modifier = Modifier.minimumInteractiveComponentSize().testTag("confirm_expense_btn"),
      ) {
        Text(tx(lang, "খরচ সেভ করুন", "Save Expense"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}

@Composable
fun ChannelDepositDialog(
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onConfirm: (amount: Double, channel: PaymentChannel, note: String, refCode: String) -> Unit,
) {
  var amountText by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var refCode by remember { mutableStateOf("DEP-${System.currentTimeMillis() % 10000}") }
  var channel by remember { mutableStateOf(PaymentChannel.CASH) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(tx(lang, "ক্যাশ / মূলধন জমা", "Cash / Capital Deposit")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text(tx(lang, "টাকার পরিমাণ (৳)*", "Amount (৳)*")) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        PaymentChannelSelector(selected = channel, lang = lang, onSelect = { channel = it })
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(tx(lang, "বিবরণ", "Note")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = refCode,
          onValueChange = { refCode = it },
          label = { Text(tx(lang, "রেফারেন্স #", "Reference #")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      val parsed = amountText.toDoubleOrNull() ?: 0.0
      Button(onClick = { onConfirm(parsed, channel, note, refCode) }, enabled = parsed > 0.0) {
        Text(tx(lang, "জমা করুন", "Deposit"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}
