package com.example.busolvepos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.busolvepos.data.DailyOrder
import com.example.busolvepos.data.OrderItem
import com.example.busolvepos.data.PosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecordsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = PosRepository(application)

    private val _orders = MutableStateFlow<List<DailyOrder>>(emptyList())
    val orders: StateFlow<List<DailyOrder>> = _orders

    private val _selectedOrderItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val selectedOrderItems: StateFlow<List<OrderItem>> = _selectedOrderItems

    // ✅ Load all orders across all days
    fun loadAllOrders() {
        viewModelScope.launch {
            _orders.value = repo.getAllOrders()
        }
    }

    // ✅ Load orders for a specific day
    fun loadOrdersForDate(date: String) {
        viewModelScope.launch {
            _orders.value = repo.getOrdersForDate(date)
        }
    }

    // ✅ Load items for a specific order
    fun loadItemsForOrder(orderId: Long) {
        viewModelScope.launch {
            _selectedOrderItems.value = repo.getItemsForOrder(orderId)
        }
    }

    // ✅ Clear selected items (when closing detail view)
    fun clearSelectedItems() {
        _selectedOrderItems.value = emptyList()
    }
}