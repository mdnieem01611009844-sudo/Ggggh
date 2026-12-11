package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.backup.BackupManager
import com.example.backup.LocalBackupInfo
import com.example.data.local.PurchaseEntity
import com.example.data.local.PurchaseItemEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.ShopProfileEntity
import com.example.domain.AppLanguage
import com.example.domain.PaymentChannel
import com.example.ui.DailyChartBar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters
import kotlinx.coroutines.launch

fun tx(lang: AppLanguage, bn: String, en: String): String =
  if (lang == AppLanguage.BN) bn else en

fun PaymentChannel.icon(): ImageVector =
  when (this) {
    PaymentChannel.CASH -> Icons.Rounded.Payments
    PaymentChannel.BKASH -> Icons.Rounded.PhoneAndroid
    PaymentChannel.NAGAD -> Icons.Rounded.AccountBalanceWallet
    PaymentChannel.ROCKET -> Icons.Rounded.RocketLaunch
    PaymentChannel.BANK -> Icons.Rounded.AccountBalance
  }

@Composable
fun PaymentChannelSelector(
  selected: PaymentChannel,
  lang: AppLanguage,
  onSelect: (PaymentChannel) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    PaymentChannel.entries.forEach { channel ->
      val isSelected = channel == selected
      FilterChip(
        selected = isSelected,
        onClick = { onSelect(channel) },
        label = {
          Text(
            text = channel.label(lang),
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = channel.icon(),
            contentDescription = channel.label(lang),
            modifier = Modifier.size(16.dp),
          )
        },
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("channel_${channel.name}"),
      )
    }
  }
}

@Composable
fun StatusPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    contentColor = contentColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun EmptyShopBanner(
  title: String,
  subtitle: String,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_electro_banner_1797018598582),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
      )
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          if (primaryActionLabel != null && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(primaryActionLabel)
            }
          }
          if (secondaryActionLabel != null && onSecondaryAction != null) {
            OutlinedButton(
              onClick = onSecondaryAction,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(secondaryActionLabel)
            }
          }
        }
      }
    }
  }
}

@Composable
fun WeeklySalesChartCard(
  bars: List<DailyChartBar>,
  lang: AppLanguage,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val profitColor = MaterialTheme.colorScheme.secondary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = tx(lang, "গত ৭ দিনের বিক্রয় ও লাভ", "7-Day Sales & Profit"),
          style = MaterialTheme.typography.titleMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          LegendDot(color = primaryColor, label = tx(lang, "বিক্রয়", "Sales"))
          LegendDot(color = profitColor, label = tx(lang, "লাভ", "Profit"))
        }
      }

      val maxVal = (bars.maxOfOrNull { it.salesTotal } ?: 0.0).coerceAtLeast(100.0)
      Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
        val count = bars.size.coerceAtLeast(1)
        val slotWidth = size.width / count
        val barWidth = (slotWidth * 0.28f).coerceIn(8f, 26f)

        bars.forEachIndexed { idx, bar ->
          val centerX = idx * slotWidth + slotWidth / 2f
          val trackHeight = size.height
          drawRoundRect(
            color = trackColor,
            topLeft = Offset(centerX - barWidth - 2f, 0f),
            size = Size(barWidth * 2f + 4f, trackHeight),
            cornerRadius = CornerRadius(10f, 10f),
          )
          val salesH = ((bar.salesTotal / maxVal).toFloat() * trackHeight).coerceAtLeast(4f)
          drawRoundRect(
            color = primaryColor,
            topLeft = Offset(centerX - barWidth - 2f, trackHeight - salesH),
            size = Size(barWidth, salesH),
            cornerRadius = CornerRadius(8f, 8f),
          )
          val profitH =
            ((bar.profitTotal.coerceAtLeast(0.0) / maxVal).toFloat() * trackHeight).coerceAtLeast(2f)
          drawRoundRect(
            color = profitColor,
            topLeft = Offset(centerX + 2f, trackHeight - profitH),
            size = Size(barWidth, profitH),
            cornerRadius = CornerRadius(8f, 8f),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        bars.forEach { bar ->
          Text(
            text = bar.dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleReceiptSheet(
  sale: SaleEntity,
  items: List<SaleItemEntity>,
  shopProfile: ShopProfileEntity,
  lang: AppLanguage,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = shopProfile.shopName, style = MaterialTheme.typography.titleLarge)
          if (shopProfile.mobile.isNotBlank()) {
            Text(
              text = shopProfile.mobile,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text =
              "#${sale.invoiceNumber} • ${sale.customerName} • ${LedgerFormatters.dateTime(sale.timestampMillis)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Close, contentDescription = "Close")
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusPill(
          text =
            if (sale.isReturn) tx(lang, "বিক্রয় রিটার্ন", "SALES RETURN")
            else "${tx(lang, "ক্যাশ মেমো", "CASH MEMO")} • ${sale.paymentChannel.label(lang)}",
          containerColor =
            if (sale.isReturn) MaterialTheme.colorScheme.tertiaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
          contentColor =
            if (sale.isReturn) MaterialTheme.colorScheme.onTertiaryContainer
            else MaterialTheme.colorScheme.onPrimaryContainer,
        )
        StatusPill(
          text = "${tx(lang, "লাভ", "Profit")}: ${LedgerFormatters.signedMoney(sale.totalProfit)}",
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      items.forEach { item ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = item.productName, style = MaterialTheme.typography.titleSmall)
            val warrantyTag =
              if (item.warrantyMonths > 0)
                " • ${item.warrantyMonths} ${tx(lang, "মাস ওয়ারেন্টি", "mo warranty")}"
              else ""
            Text(
              text = "${LedgerFormatters.qty(item.quantity)} × ${LedgerFormatters.money(item.unitPrice)}$warrantyTag",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = LedgerFormatters.money(item.quantity * item.unitPrice),
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      SummaryRow(tx(lang, "মোট মূল্য", "Subtotal"), LedgerFormatters.money(sale.subtotal))
      if (sale.discount > 0.0) {
        SummaryRow(tx(lang, "ছাড় (ডিসকাউন্ট)", "Discount"), "-${LedgerFormatters.money(sale.discount)}")
      }
      SummaryRow(tx(lang, "সর্বমোট বিল", "Net Total"), LedgerFormatters.money(sale.totalAmount), bold = true)
      SummaryRow(
        "${tx(lang, "পরিশোধ", "Paid")} (${sale.paymentChannel.label(lang)})",
        LedgerFormatters.money(sale.paidAmount),
      )
      if (sale.dueAmount > 0.0) {
        SummaryRow(
          tx(lang, "বাকি", "Due"),
          LedgerFormatters.money(sale.dueAmount),
          valueColor = MaterialTheme.colorScheme.error,
          bold = true,
        )
      }

      Button(
        onClick = {
          val shareBody = buildString {
            appendLine(shopProfile.shopName)
            if (shopProfile.mobile.isNotBlank()) appendLine("Mobile: ${shopProfile.mobile}")
            appendLine("Memo #${sale.invoiceNumber} | ${LedgerFormatters.dateTime(sale.timestampMillis)}")
            appendLine("Customer: ${sale.customerName}")
            appendLine("--------------------")
            items.forEach {
              val w = if (it.warrantyMonths > 0) " (${it.warrantyMonths}m W)" else ""
              appendLine(
                "${it.productName}$w: ${LedgerFormatters.qty(it.quantity)} x ${LedgerFormatters.money(it.unitPrice)} = ${LedgerFormatters.money(it.quantity * it.unitPrice)}"
              )
            }
            appendLine("--------------------")
            appendLine("Total: ${LedgerFormatters.money(sale.totalAmount)}")
            appendLine("Paid (${sale.paymentChannel.label(lang)}): ${LedgerFormatters.money(sale.paidAmount)}")
            if (sale.dueAmount > 0.0) appendLine("Due: ${LedgerFormatters.money(sale.dueAmount)}")
          }
          val intent =
            Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_TEXT, shareBody)
            }
          context.startActivity(Intent.createChooser(intent, tx(lang, "মেমো শেয়ার করুন", "Share Memo")))
        },
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(tx(lang, "ক্যাশ মেমো শেয়ার করুন", "Share Cash Memo"))
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseDetailSheet(
  purchase: PurchaseEntity,
  items: List<PurchaseItemEntity>,
  lang: AppLanguage,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(
                  if (purchase.isReturn) MaterialTheme.colorScheme.tertiaryContainer
                  else MaterialTheme.colorScheme.primaryContainer
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.ReceiptLong, contentDescription = null)
          }
          Column {
            Text(
              text = "#${purchase.invoiceNumber}",
              style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
            )
            Text(
              text = "${purchase.supplierName} • ${LedgerFormatters.dateTime(purchase.timestampMillis)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Close, contentDescription = "Close")
        }
      }

      StatusPill(
        text =
          if (purchase.isReturn) tx(lang, "ক্রয় রিটার্ন", "PURCHASE RETURN")
          else "${tx(lang, "ক্রয় রশিদ", "PURCHASE")} • ${purchase.paymentChannel.label(lang)}",
        containerColor =
          if (purchase.isReturn) MaterialTheme.colorScheme.tertiaryContainer
          else MaterialTheme.colorScheme.primaryContainer,
        contentColor =
          if (purchase.isReturn) MaterialTheme.colorScheme.onTertiaryContainer
          else MaterialTheme.colorScheme.onPrimaryContainer,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      items.forEach { item ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = item.productName, style = MaterialTheme.typography.titleSmall)
            Text(
              text = "${LedgerFormatters.qty(item.quantity)} × ${LedgerFormatters.money(item.unitPrice)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = LedgerFormatters.money(item.quantity * item.unitPrice),
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      SummaryRow(tx(lang, "মোট", "Subtotal"), LedgerFormatters.money(purchase.subtotal))
      if (purchase.discount > 0.0) {
        SummaryRow(tx(lang, "ছাড়", "Discount"), "-${LedgerFormatters.money(purchase.discount)}")
      }
      SummaryRow(tx(lang, "সর্বমোট", "Net Total"), LedgerFormatters.money(purchase.totalAmount), bold = true)
      SummaryRow(tx(lang, "পরিশোধিত", "Paid"), LedgerFormatters.money(purchase.paidAmount))
      if (purchase.dueAmount > 0.0) {
        SummaryRow(
          tx(lang, "সাপ্লায়ার বাকি", "Due"),
          LedgerFormatters.money(purchase.dueAmount),
          valueColor = MaterialTheme.colorScheme.error,
          bold = true,
        )
      }
    }
  }
}

@Composable
private fun SummaryRow(
  label: String,
  value: String,
  bold: Boolean = false,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
      color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style =
        (if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
          .copy(fontFamily = JetBrainsMonoFamily),
      color = valueColor,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreSheet(
  backupManager: BackupManager,
  lang: AppLanguage,
  onDismiss: () -> Unit,
  onNotice: (bn: String, en: String, isError: Boolean) -> Unit,
) {
  val scope = rememberCoroutineScope()
  var snapshots by remember { mutableStateOf<List<LocalBackupInfo>>(emptyList()) }
  var pendingSnapshotRestore by remember { mutableStateOf<LocalBackupInfo?>(null) }
  var pendingUriRestore by remember { mutableStateOf<Uri?>(null) }
  var busy by remember { mutableStateOf(false) }

  suspend fun reload() {
    snapshots = backupManager.listLocalSnapshots()
  }

  LaunchedEffect(Unit) { reload() }

  val exportLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
      if (uri != null) {
        scope.launch {
          busy = true
          backupManager
            .exportToUri(uri)
            .onSuccess {
              onNotice(
                "ফোন স্টোরেজে ব্যাকআপ ফাইল সেভ হয়েছে (${it.products} পণ্য, ${it.sales} বিক্রয়)",
                "Backup saved to selected storage (${it.products} products, ${it.sales} sales)",
                false,
              )
            }
            .onFailure {
              onNotice("ব্যাকআপ সেভ করতে সমস্যা হয়েছে", "Could not save backup file", true)
            }
          busy = false
        }
      }
    }

  val importLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        pendingUriRestore = uri
      }
    }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = tx(lang, "মোবাইল স্টোরেজ ব্যাকআপ ও রিস্টোর", "Phone Storage Backup & Restore"),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text =
              tx(
                lang,
                "আপনার পছন্দমতো ফোল্ডারে .json ব্যাকআপ সেভ করুন অথবা যেকোনো ফাইল সিলেক্ট করে রিস্টোর করুন।",
                "Save .json backup to any folder you choose or select a file from phone storage to restore.",
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Rounded.Close, contentDescription = "Close")
        }
      }

      Button(
        onClick = { exportLauncher.launch(backupManager.suggestedBackupFileName()) },
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("btn_export_storage"),
      ) {
        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(tx(lang, "ফোন স্টোরেজে ফাইল সেভ করুন (.json)", "Save Backup File to Phone Storage"))
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
          enabled = !busy,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("btn_pick_restore"),
        ) {
          Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(tx(lang, "ফাইল সিলেক্ট করে রিস্টোর", "Pick File to Restore"), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = {
            scope.launch {
              busy = true
              backupManager
                .createLocalSnapshot()
                .onSuccess {
                  reload()
                  onNotice("কুইক স্ন্যাপশট সেভ হয়েছে", "Quick local snapshot saved", false)
                }
                .onFailure { onNotice("ব্যাকআপ ব্যর্থ হয়েছে", "Snapshot failed", true) }
              busy = false
            }
          },
          enabled = !busy,
          modifier = Modifier.weight(0.9f).minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(tx(lang, "কুইক স্ন্যাপশট", "Quick Snap"), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
          text = tx(lang, "সংরক্ষিত স্ন্যাপশট (${snapshots.size})", "Saved Snapshots (${snapshots.size})"),
          style = MaterialTheme.typography.titleSmall,
        )
      }

      if (snapshots.isEmpty()) {
        Text(
          text = tx(lang, "এখনো কোনো লোকাল স্ন্যাপশট নেই।", "No local snapshots yet."),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
        ) {
          items(snapshots, key = { it.fileName }) { snap ->
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = LedgerFormatters.dateTime(snap.createdAtMillis),
                    style = MaterialTheme.typography.titleSmall,
                  )
                  Text(
                    text = "${snap.totalRecords} ${tx(lang, "রেকর্ড", "records")} • ${(snap.sizeBytes / 1024).coerceAtLeast(1)} KB",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                TextButton(
                  onClick = { pendingSnapshotRestore = snap },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(tx(lang, "রিস্টোর", "Restore"))
                }
                IconButton(
                  onClick = {
                    scope.launch {
                      backupManager.deleteLocalSnapshot(snap.fileName)
                      reload()
                    }
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (pendingSnapshotRestore != null) {
    val snap = pendingSnapshotRestore!!
    AlertDialog(
      onDismissRequest = { pendingSnapshotRestore = null },
      title = { Text(tx(lang, "ব্যাকআপ রিস্টোর করবেন?", "Restore Snapshot?")) },
      text = {
        Text(
          tx(
            lang,
            "এই স্ন্যাপশট রিস্টোর করলে বর্তমান ডাটাবেস প্রতিস্থাপিত হবে।",
            "Restoring this snapshot will replace current business records.",
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            pendingSnapshotRestore = null
            scope.launch {
              busy = true
              backupManager
                .restoreLocalSnapshot(snap.fileName)
                .onSuccess {
                  onNotice("স্ন্যাপশট থেকে সব হিসাব রিস্টোর হয়েছে", "Restored from snapshot", false)
                  onDismiss()
                }
                .onFailure { onNotice("রিস্টোর করা যায়নি", "Restore failed", true) }
              busy = false
            }
          }
        ) {
          Text(tx(lang, "রিস্টোর করুন", "Restore"))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingSnapshotRestore = null }) {
          Text(tx(lang, "বাতিল", "Cancel"))
        }
      },
    )
  }

  if (pendingUriRestore != null) {
    val uri = pendingUriRestore!!
    AlertDialog(
      onDismissRequest = { pendingUriRestore = null },
      title = { Text(tx(lang, "সিলেক্ট করা ফাইল রিস্টোর?", "Restore Selected File?")) },
      text = {
        Text(
          tx(
            lang,
            "সিলেক্ট করা ব্যাকআপ ফাইল থেকে সব পণ্য, কাস্টমার, ক্রয় ও বিক্রয়ের হিসাব লোড হবে।",
            "All products, parties, sales, purchases, and cashbook entries will be restored from the selected file.",
          )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            pendingUriRestore = null
            scope.launch {
              busy = true
              backupManager
                .restoreFromUri(uri)
                .onSuccess {
                  onNotice(
                    "ফাইল থেকে সফলভাবে রিস্টোর সম্পন্ন হয়েছে",
                    "Backup restored successfully",
                    false,
                  )
                  onDismiss()
                }
                .onFailure {
                  onNotice(
                    "সঠিক ব্যাকআপ .json ফাইল নির্বাচন করুন",
                    "Invalid backup JSON file",
                    true,
                  )
                }
              busy = false
            }
          }
        ) {
          Text(tx(lang, "হ্যাঁ, রিস্টোর করুন", "Restore Now"))
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingUriRestore = null }) {
          Text(tx(lang, "বাতিল", "Cancel"))
        }
      },
    )
  }
}

@Composable
fun ShopProfileDialog(
  profile: ShopProfileEntity,
  onDismiss: () -> Unit,
  onSave: (shopName: String, ownerName: String, mobile: String, address: String, lang: AppLanguage) -> Unit,
) {
  var shopName by remember(profile) { mutableStateOf(profile.shopName) }
  var ownerName by remember(profile) { mutableStateOf(profile.ownerName) }
  var mobile by remember(profile) { mutableStateOf(profile.mobile) }
  var address by remember(profile) { mutableStateOf(profile.address) }
  var lang by remember(profile) { mutableStateOf(profile.language) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(tx(lang, "দোকানের তথ্য ও ভাষা", "Shop Profile & Language")) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = shopName,
          onValueChange = { shopName = it },
          label = { Text(tx(lang, "দোকানের নাম", "Shop Name")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = ownerName,
          onValueChange = { ownerName = it },
          label = { Text(tx(lang, "মালিকের নাম", "Owner Name")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = mobile,
          onValueChange = { mobile = it },
          label = { Text(tx(lang, "মোবাইল নম্বর", "Mobile")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text(tx(lang, "দোকানের ঠিকানা", "Address")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = lang == AppLanguage.BN,
            onClick = { lang = AppLanguage.BN },
            label = { Text("বাংলা") },
          )
          FilterChip(
            selected = lang == AppLanguage.EN,
            onClick = { lang = AppLanguage.EN },
            label = { Text("English") },
          )
        }
      }
    },
    confirmButton = {
      Button(onClick = { onSave(shopName, ownerName, mobile, address, lang) }) {
        Text(tx(lang, "সেভ করুন", "Save"))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(tx(lang, "বাতিল", "Cancel")) }
    },
  )
}
