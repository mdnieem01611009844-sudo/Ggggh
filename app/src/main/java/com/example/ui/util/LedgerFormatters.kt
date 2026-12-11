package com.example.ui.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object LedgerFormatters {
  private val bdtSymbols = DecimalFormatSymbols(Locale.US)
  private val bdtNumberFormat: DecimalFormat by lazy {
    DecimalFormat("#,##0.00", bdtSymbols)
  }

  private val dateTimeFormat: SimpleDateFormat by lazy {
    SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
  }

  private val shortDayFormat: SimpleDateFormat by lazy {
    SimpleDateFormat("dd MMM", Locale.getDefault())
  }

  fun money(amount: Double): String {
    val prefix = if (amount < 0.0) "-৳" else "৳"
    return "$prefix${bdtNumberFormat.format(abs(amount))}"
  }

  fun signedMoney(amount: Double): String {
    val prefix =
      when {
        amount > 0.0 -> "+৳"
        amount < 0.0 -> "-৳"
        else -> "৳"
      }
    return "$prefix${bdtNumberFormat.format(abs(amount))}"
  }

  fun qty(value: Double): String {
    return if (value % 1.0 == 0.0) {
      value.toLong().toString()
    } else {
      String.format(Locale.US, "%.2f", value)
    }
  }

  fun dateTime(timestampMillis: Long): String = dateTimeFormat.format(Date(timestampMillis))

  fun shortDay(timestampMillis: Long): String = shortDayFormat.format(Date(timestampMillis))
}
