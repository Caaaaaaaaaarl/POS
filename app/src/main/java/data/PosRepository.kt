package com.example.busolvepos.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter

class PosRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.orderDao()

    suspend fun insertOrder(order: DailyOrder): Long = dao.insertOrder(order)
    suspend fun getNextOrderNumberForDate(date: String): Int = dao.getNextOrderNumberForDate(date)
    suspend fun addItem(orderId: Long, product: String, qty: Int, price: Double) {
        val item = OrderItem(orderId = orderId, product = product, qty = qty, price = price)
        dao.insertItem(item)
    }

    suspend fun updateCustomerName(orderId: Long, name: String) = dao.updateCustomerName(orderId, name)
    suspend fun updateOrderPaymentMethod(orderId: Long, method: String) = dao.updatePaymentMethod(orderId, method)
    suspend fun updateOrderDiningOption(orderId: Long, option: String) = dao.updateDiningOption(orderId, option)
    suspend fun deleteItem(orderId: Long, product: String) = dao.deleteItem(orderId, product)
    suspend fun updateItemQty(orderId: Long, product: String, newQty: Int) = dao.updateItemQty(orderId, product, newQty)
    suspend fun getItemsForOrder(orderId: Long): List<OrderItem> = dao.getItemsForOrder(orderId)
    suspend fun getOrdersForDate(date: String): List<DailyOrder> = dao.getOrdersForDate(date)
    suspend fun getAllOrders(): List<DailyOrder> = dao.getAllOrders()
    suspend fun getLatestOrders(): List<DailyOrder> = dao.getLatestOrders()
    suspend fun updateOrderServed(orderId: Long, served: Boolean) = dao.updateOrderServed(orderId, served)

    // ✅ Export with Cash/GCash split, Expenses, Initial Balance, Cash on Hand
    suspend fun exportDayToCsv(
        date: String,
        uri: Uri,
        cashierName: String = "Unknown",
        initialBalance: Double = 0.0,
        expenses: Double = 0.0
    ) = withContext(Dispatchers.IO) {
        val orders = dao.getOrdersForDate(date)

        var grandTotal = 0.0
        var cashTotal = 0.0
        var gcashTotal = 0.0

        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out).use { writer ->
                writer.appendLine("Cashier: $cashierName, Date: $date")
                writer.appendLine()
                writer.appendLine("OrderNumber,CustomerName,Product,Quantity,Price,Total,PaymentMethod,DiningOption")

                for (order in orders) {
                    val items = dao.getItemsForOrder(order.id).filter { it.qty > 0 }
                    if (items.isEmpty()) continue

                    items.forEachIndexed { index, item ->
                        val orderNumber = if (index == 0) order.orderNumber else ""
                        val customer = if (index == 0) order.customerName else ""
                        val payment = if (index == 0) order.paymentMethod else ""
                        val dining = if (index == 0) order.diningOption else ""
                        val total = item.qty * item.price
                        grandTotal += total

                        if (order.paymentMethod.equals("Cash", true)) {
                            cashTotal += total
                        } else if (order.paymentMethod.equals("Gcash", true)) {
                            gcashTotal += total
                        }

                        writer.appendLine(
                            "$orderNumber," +
                                    "$customer," +
                                    "${item.product}," +
                                    "${item.qty}," +
                                    "${item.price}," +
                                    "$total," +
                                    "$payment," +
                                    "$dining"
                        )
                    }

                    val orderTotal = items.sumOf { it.qty * it.price }
                    writer.appendLine(",,,,,Order Total: ₱$orderTotal,,")
                    writer.appendLine()
                }

                val cashOnHand = grandTotal - expenses - gcashTotal + initialBalance

                writer.appendLine(",,,,,Daily Total: ₱$grandTotal,,")
                writer.appendLine(",,,,,Cash Total: ₱$cashTotal,,")
                writer.appendLine(",,,,,GCash Total: ₱$gcashTotal,,")
                writer.appendLine(",,,,,Expenses: ₱$expenses,,")
                writer.appendLine(",,,,,Initial Balance: ₱$initialBalance,,")
                writer.appendLine(",,,,,Cash on Hand: ₱$cashOnHand,,")
                writer.flush()
            }
        }
    }
}