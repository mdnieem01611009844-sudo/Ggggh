package com.example.domain

enum class AppLanguage {
  BN,
  EN,
}

enum class PaymentChannel(val bnLabel: String, val enLabel: String) {
  CASH("নগদ", "Cash"),
  BKASH("বিকাশ", "bKash"),
  NAGAD("নগদ অ্যাপ", "Nagad"),
  ROCKET("রকেট", "Rocket"),
  BANK("ব্যাংক", "Bank");

  fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) bnLabel else enLabel
}

enum class ProductCategory(val bnLabel: String, val enLabel: String) {
  CHARGER_CABLE("চার্জার ও কেবল", "Chargers & Cables"),
  AUDIO_POWER("অডিও ও পাওয়ার", "Audio & Power Bank"),
  COVER_GLASS("কভার ও গ্লাস", "Cases & Glass"),
  LIGHTS_FAN("লাইট ও ফ্যান", "Lights & Fans"),
  SWITCH_WIRE("সুইচ ও তার", "Switches & Wires"),
  OTHER("অন্যান্য", "Other");

  fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) bnLabel else enLabel
}

enum class PartyType {
  CUSTOMER,
  SUPPLIER,
}

data class CartItemInput(
  val productId: Long,
  val quantity: Double,
  val unitPrice: Double,
)

object AccountingEngine {
  fun computeWeightedAverageCost(
    currentStock: Double,
    currentAvgCost: Double,
    addedQty: Double,
    addedUnitPrice: Double,
  ): Double {
    val effectiveStock = currentStock.coerceAtLeast(0.0)
    val totalQty = effectiveStock + addedQty
    if (totalQty <= 0.0) return addedUnitPrice.coerceAtLeast(0.0)
    val totalValue =
      (effectiveStock * currentAvgCost.coerceAtLeast(0.0)) + (addedQty * addedUnitPrice)
    return (totalValue / totalQty).coerceAtLeast(0.0)
  }

  fun computeLineProfit(
    quantity: Double,
    sellingUnitPrice: Double,
    avgPurchaseCost: Double,
  ): Double {
    return (sellingUnitPrice - avgPurchaseCost) * quantity
  }
}
