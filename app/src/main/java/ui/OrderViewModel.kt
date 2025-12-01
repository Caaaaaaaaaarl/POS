package com.example.busolvepos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.busolvepos.data.PosRepository
import com.example.busolvepos.data.DailyOrder
import com.example.busolvepos.data.ItemTemp
import com.example.busolvepos.data.OrderItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class OrderViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PosRepository(application)

    private val _currentOrder = MutableStateFlow<DailyOrder?>(null)
    val currentOrder: StateFlow<DailyOrder?> = _currentOrder

    private val _items = MutableStateFlow<List<ItemTemp>>(emptyList())
    val items: StateFlow<List<ItemTemp>> = _items

    val selectedProduct = MutableStateFlow<String?>(null)
    val selectedPrice = MutableStateFlow<Double?>(null)

    private val _amountGiven = MutableStateFlow<Double?>(null)
    val amountGiven: StateFlow<Double?> = _amountGiven

    private val _change = MutableStateFlow<Double?>(null)
    val change: StateFlow<Double?> = _change

    private val _latestOrders = MutableStateFlow<List<DailyOrder>>(emptyList())
    val latestOrders: StateFlow<List<DailyOrder>> = _latestOrders

    private val _paymentMethod = MutableStateFlow("Cash")
    val paymentMethod: StateFlow<String> = _paymentMethod

    private val _diningOption = MutableStateFlow("Dine In")
    val diningOption: StateFlow<String> = _diningOption

    private var originalItems: List<ItemTemp> = emptyList()

    private val _finalizeComplete = MutableStateFlow(false)
    val finalizeComplete: StateFlow<Boolean> = _finalizeComplete

    private val _selectedOrderItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val selectedOrderItems: StateFlow<List<OrderItem>> = _selectedOrderItems

    fun resetFinalizeFlag() {
        _finalizeComplete.value = false
    }

    fun startNewOrder(customerName: String) {
        _currentOrder.value = null
        _items.value = emptyList()
        originalItems = emptyList()
        _amountGiven.value = null
        _change.value = null
        _paymentMethod.value = "Cash"
        _diningOption.value = "Dine In"
    }

    fun selectProduct(name: String, price: Double) {
        selectedProduct.value = name
        selectedPrice.value = price
    }

    fun addItem(product: String, qty: Int, price: Double) {
        if (qty <= 0) return

        val updated = _items.value.toMutableList()
        val index = updated.indexOfFirst { it.product == product }
        if (index != -1) {
            val existing = updated[index]
            updated[index] = existing.copy(qty = existing.qty + qty)
        } else {
            updated.add(ItemTemp(product, qty, price))
        }
        _items.value = updated
        originalItems = updated.map { it.copy() }
    }

    fun updateItemQty(product: String, newQty: Int) {
        val updated = _items.value.toMutableList()
        val index = updated.indexOfFirst { it.product == product }
        if (index == -1) return

        if (newQty <= 0) {
            updated.removeAt(index)
        } else {
            updated[index] = updated[index].copy(qty = newQty)
        }
        _items.value = updated
        originalItems = updated.map { it.copy() }
    }

    fun setAmountGiven(amount: Double) {
        _amountGiven.value = amount
        val total = _items.value.sumOf { it.qty * it.price }
        _change.value = amount - total
    }

    fun finalizeOrder(customerName: String) {
        viewModelScope.launch {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val orderNumber = repo.getNextOrderNumberForDate(date)
            val orderId = repo.insertOrder(
                DailyOrder(
                    date = date,
                    orderNumber = orderNumber,
                    customerName = customerName,
                    served = false,
                    paymentMethod = _paymentMethod.value,
                    diningOption = _diningOption.value
                )
            )

            _items.value.forEach { item ->
                val finalPrice = if (_diningOption.value == "Take Out" &&
                    (item.product.contains("Silog", true) || item.product.contains("Chaofan", true))
                ) {
                    item.price + 5.0
                } else item.price

                repo.addItem(orderId, item.product, item.qty, finalPrice)
            }

            loadLatestOrders()
            _finalizeComplete.value = true
        }
    }

    fun applyDiningOption(option: String) {
        _diningOption.value = option

        if (option == "Take Out") {
            _items.value = originalItems.map {
                if (it.product.contains("Silog", true) || it.product.contains("Chaofan", true)) {
                    it.copy(price = it.price + 5.0)
                } else it
            }
        } else {
            _items.value = originalItems.map { it.copy() }
        }

        _amountGiven.value?.let { amt ->
            val total = _items.value.sumOf { it.qty * it.price }
            _change.value = amt - total
        }
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun loadLatestOrders() {
        viewModelScope.launch {
            _latestOrders.value = repo.getLatestOrders()
        }
    }

    fun toggleOrderServed(order: DailyOrder, served: Boolean) {
        viewModelScope.launch {
            repo.updateOrderServed(order.id, served)
            loadLatestOrders()
        }
    }

    fun loadItemsForOrder(orderId: Long) {
        viewModelScope.launch {
            _selectedOrderItems.value = repo.getItemsForOrder(orderId)
        }
    }
}