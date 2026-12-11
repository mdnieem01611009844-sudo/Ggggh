package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AccountTransactionEntity
import com.example.domain.AppLanguage
import com.example.domain.PaymentChannel
import com.example.ui.components.StatusPill
import com.example.ui.components.icon
import com.example.ui.components.tx
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.LedgerFormatters

@Composable
fun CashbookScreen(
  lang: AppLanguage,
  transactions: List<AccountTransactionEntity>,
  channelBalances: Map<PaymentChannel, Double>,
  onRecordExpense: () -> Unit,
  onRecordDeposit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedChannel by remember { mutableStateOf<PaymentChannel?>(null) }
  var expensesOnly by remember { mutableStateOf(false) }

  val filtered =
    remember(transactions, selectedChannel, expensesOnly) {
      transactions.filter { tx ->
        (selectedChannel == null || tx.channel == selectedChannel) &&
          (!expensesOnly || tx.isExpense)
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = tx(lang, "ক্যাশবুক ও খরচ", "Cashbook & Expenses"),
            style = MaterialTheme.typography.headlineMedium,
          )
          OutlinedButton(
            onClick = onRecordDeposit,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Rounded.Savings, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(tx(lang, "ক্যাশ জমা", "Deposit"))
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PaymentChannel.entries.forEach { channel ->
            val bal = channelBalances[channel] ?: 0.0
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.width(134.dp),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    channel.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    channel.label(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = LedgerFormatters.money(bal),
                  style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                  fontWeight = FontWeight.Bold,
                  color =
                    if (bal < 0.0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedChannel == null,
            onClick = { selectedChannel = null },
            label = { Text(tx(lang, "সব", "All")) },
          )
          PaymentChannel.entries.forEach { channel ->
            FilterChip(
              selected = selectedChannel == channel,
              onClick = { selectedChannel = if (selectedChannel == channel) null else channel },
              label = { Text(channel.label(lang)) },
            )
          }
          FilterChip(
            selected = expensesOnly,
            onClick = { expensesOnly = !expensesOnly },
            label = { Text(tx(lang, "শুধু খরচ", "Expenses")) },
          )
        }
      }

      if (filtered.isEmpty()) {
        item {
          Text(
            text = tx(lang, "এখনো কোনো লেনদেন নেই", "No cashbook transactions yet"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        items(filtered, key = { it.id }) { txItem ->
          CashbookTxRow(txItem = txItem, lang = lang)
        }
      }
    }

    ExtendedFloatingActionButton(
      onClick = onRecordExpense,
      icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
      text = { Text(tx(lang, "খরচ লিখুন", "Record Expense")) },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
    )
  }
}

@Composable
private fun CashbookTxRow(txItem: AccountTransactionEntity, lang: AppLanguage) {
  val isCredit = txItem.amount >= 0.0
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
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              if (isCredit) MaterialTheme.colorScheme.primaryContainer
              else if (txItem.isExpense) MaterialTheme.colorScheme.errorContainer
              else MaterialTheme.colorScheme.tertiaryContainer
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
          contentDescription = null,
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(txItem.note, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StatusPill(
            text = txItem.channel.label(lang),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
          Text(
            text = LedgerFormatters.dateTime(txItem.timestampMillis),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Text(
        text = LedgerFormatters.signedMoney(txItem.amount),
        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
        fontWeight = FontWeight.Bold,
        color = if (isCredit) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
      )
    }
  }
}
