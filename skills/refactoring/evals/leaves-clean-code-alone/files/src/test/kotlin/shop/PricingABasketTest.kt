package shop

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PricingABasketTest {
    private class FakeDiscounts(private val bySku: Map<String, Int> = emptyMap()) : DiscountRepository {
        override fun discountFor(sku: String) = bySku[sku]
    }

    private fun anItem(sku: String = "tea", pricePence: Int = 250, quantity: Int = 1) = Item(sku, pricePence, quantity)

    @Test
    fun `charges full price when there is no discount`() =
        assertEquals(500, Checkout(FakeDiscounts()).totalPence(listOf(anItem(quantity = 2))))

    @Test
    fun `never charges less than nothing for an item`() =
        assertEquals(0, Checkout(FakeDiscounts(mapOf("tea" to 300))).totalPence(listOf(anItem())))
}
