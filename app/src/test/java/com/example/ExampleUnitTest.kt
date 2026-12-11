package com.example

import com.example.domain.AccountingEngine
import com.example.domain.PaymentChannel
import com.example.ui.DraftCartLine
import com.example.ui.OrderDraftState
import com.example.ui.util.LedgerFormatters
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `weighted average cost and line profit calculate accurately`() {
    val avgCost =
      AccountingEngine.computeWeightedAverageCost(
        currentStock = 10.0,
        currentAvgCost = 400.0,
        addedQty = 10.0,
        addedUnitPrice = 500.0,
      )
    assertEquals(450.0, avgCost, 0.001)

    val profit =
      AccountingEngine.computeLineProfit(
        quantity = 3.0,
        sellingUnitPrice = 650.0,
        avgPurchaseCost = 450.0,
      )
    assertEquals(600.0, profit, 0.001)
  }

  @Test
  fun `order draft computes subtotal net total due and estimated profit`() {
    val draft =
      OrderDraftState(
        invoiceNumber = "SL-1001",
        lines =
          listOf(
            DraftCartLine(
              productId = 1L,
              productName = "33W Charger",
              unit = "পিস",
              currentStock = 10.0,
              currentAvgCost = 400.0,
              warrantyMonths = 6,
              quantityText = "2",
              unitPriceText = "650",
            )
          ),
        discountText = "50",
        paidAmountText = "1000",
        channel = PaymentChannel.BKASH,
      )

    assertEquals(1300.0, draft.subtotal, 0.001)
    assertEquals(1250.0, draft.totalAmount, 0.001)
    assertEquals(1000.0, draft.paidAmount, 0.001)
    assertEquals(250.0, draft.dueAmount, 0.001)
    assertEquals(450.0, draft.estimatedProfit, 0.001)
  }

  @Test
  fun `Bangladeshi Taka formatting renders without dollar sign`() {
    assertEquals("৳1,450.00", LedgerFormatters.money(1450.0))
    assertEquals("+৳250.00", LedgerFormatters.signedMoney(250.0))
    assertEquals("-৳120.00", LedgerFormatters.signedMoney(-120.0))
  }
}
