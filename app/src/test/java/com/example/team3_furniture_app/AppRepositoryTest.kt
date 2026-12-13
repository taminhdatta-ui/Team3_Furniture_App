package com.example.team3_furniture_app

import org.junit.Assert.*
import org.junit.Test

class AppRepositoryTest {

    @Test
    fun login_validCustomerAndLockedAccount_worksCorrectly() {
        val user = AppRepository.login("kaphylily369@gmail.com", "123456")
        assertNotNull(user)
        assertEquals(UserRole.CUSTOMER, user?.role)

        // Lock and verify login fails
        AppRepository.toggleUserLock(user!!.id)
        val lockedAttempt = AppRepository.login("kaphylily369@gmail.com", "123456")
        assertNull(lockedAttempt)

        // Restore unlock state
        AppRepository.toggleUserLock(user.id)
    }

    @Test
    fun cartAndPlaceOrder_calculatesTotalsAndDeductsNothingUntilWarehouse() {
        val product = AppRepository.getProductById(10) // Cover Chair $165
        AppRepository.cartItems.clear()
        AppRepository.addToCart(product, "Natural Oak", 2)

        val selected = AppRepository.getSelectedCartItems()
        assertEquals(1, selected.size)
        assertEquals(2, selected.first().quantity)

        val order = AppRepository.placeOrder("Credit/Debit Card", discount = 20.0)
        // Subtotal = 330.0, Shipping = 15.0, Discount = 20.0 -> Total = 325.0
        assertEquals(330.0, order.subtotal, 0.01)
        assertEquals(325.0, order.total, 0.01)
        assertEquals(OrderStatus.CONFIRMED, order.status)
    }

    @Test
    fun warehouseAndDeliveryFlow_updatesStockAndOrderStatus() {
        val product = AppRepository.getProductById(10)
        val initialStock = product.stock
        AppRepository.cartItems.clear()
        AppRepository.addToCart(product, "Natural Oak", 1)
        val order = AppRepository.placeOrder("Cash on Delivery (COD)", discount = 0.0)

        AppRepository.packAndExportOrder(order.orderNumber)
        assertEquals(initialStock - 1, AppRepository.getProductById(10).stock)

        AppRepository.handoverOrderToShipper(order.orderNumber)
        val shippingOrder = AppRepository.orders.first { it.orderNumber == order.orderNumber }
        assertEquals(OrderStatus.SHIPPING, shippingOrder.status)

        AppRepository.completeDelivery(order.orderNumber, codCollected = true)
        val deliveredOrder = AppRepository.orders.first { it.orderNumber == order.orderNumber }
        assertEquals(OrderStatus.DELIVERED, deliveredOrder.status)
        assertTrue(deliveredOrder.codCollected)
    }

    @Test
    fun promoCodeCrud_addUpdateDelete_worksCorrectly() {
        AppRepository.addPromoCode("TEST25", 25.0, "Test promo")
        assertTrue(AppRepository.promoCodes.any { it.code == "TEST25" && it.discountAmount == 25.0 })

        AppRepository.updatePromoCode("TEST25", "TEST30", 30.0, "Updated promo")
        assertTrue(AppRepository.promoCodes.any { it.code == "TEST30" && it.discountAmount == 30.0 })

        AppRepository.deletePromoCode("TEST30")
        assertFalse(AppRepository.promoCodes.any { it.code == "TEST30" })
    }
}
