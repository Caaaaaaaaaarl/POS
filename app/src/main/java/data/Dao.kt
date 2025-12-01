package com.example.busolvepos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface OrderDao {

    @Insert
    suspend fun insertOrder(order: DailyOrder): Long

    @Insert
    suspend fun insertItem(item: OrderItem)

    // Get all orders for a specific date
    @Query("SELECT * FROM daily_orders WHERE date = :date ORDER BY orderNumber ASC")
    suspend fun getOrdersForDate(date: String): List<DailyOrder>

    // Get all orders across all dates
    @Query("SELECT * FROM daily_orders ORDER BY date DESC, orderNumber ASC")
    suspend fun getAllOrders(): List<DailyOrder>

    // Latest 20 orders (most recent first)
    @Query("SELECT * FROM daily_orders ORDER BY id DESC LIMIT 20")
    suspend fun getLatestOrders(): List<DailyOrder>

    // ✅ Update served status
    @Query("UPDATE daily_orders SET served = :served WHERE id = :orderId")
    suspend fun updateOrderServed(orderId: Long, served: Boolean)

    // Get items for a specific order
    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getItemsForOrder(orderId: Long): List<OrderItem>

    // Update customer name
    @Query("UPDATE daily_orders SET customerName = :name WHERE id = :orderId")
    suspend fun updateCustomerName(orderId: Long, name: String)

    // ✅ Update payment method
    @Query("UPDATE daily_orders SET paymentMethod = :method WHERE id = :orderId")
    suspend fun updatePaymentMethod(orderId: Long, method: String)

    // ✅ Update dining option
    @Query("UPDATE daily_orders SET diningOption = :option WHERE id = :orderId")
    suspend fun updateDiningOption(orderId: Long, option: String)

    // Get next order number for a specific date
    @Query("SELECT COALESCE(MAX(orderNumber), 0) + 1 FROM daily_orders WHERE date = :date")
    suspend fun getNextOrderNumberForDate(date: String): Int

    // Delete item by product + orderId
    @Query("DELETE FROM order_items WHERE orderId = :orderId AND product = :product")
    suspend fun deleteItem(orderId: Long, product: String)

    // Update item quantity
    @Query("UPDATE order_items SET qty = :newQty WHERE orderId = :orderId AND product = :product")
    suspend fun updateItemQty(orderId: Long, product: String, newQty: Int)

    // Safety net: delete all zero-quantity items
    @Query("DELETE FROM order_items WHERE qty <= 0")
    suspend fun deleteZeroQuantityItems()

    // ✅ New helper query: list all distinct dates
    @Query("SELECT DISTINCT date FROM daily_orders ORDER BY date DESC")
    suspend fun getAllDates(): List<String>
}