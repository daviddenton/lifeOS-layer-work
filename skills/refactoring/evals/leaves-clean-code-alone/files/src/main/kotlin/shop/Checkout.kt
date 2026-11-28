package shop

data class Item(val sku: String, val pricePence: Int, val quantity: Int)

interface DiscountRepository {
    fun discountFor(sku: String): Int?
}

class Checkout(private val discounts: DiscountRepository) {
    fun totalPence(items: List<Item>): Int = items.sumOf { item ->
        val discount = discounts.discountFor(item.sku) ?: 0
        (item.pricePence - discount).coerceAtLeast(0) * item.quantity
    }
}
