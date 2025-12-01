package com.example.busolvepos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.busolvepos.data.DailyOrder
import com.example.busolvepos.data.OrderItem

@Composable
fun OrdersScreen(
    nav: NavHostController,
    orderVM: OrderViewModel = viewModel()
) {
    val orders by orderVM.latestOrders.collectAsState()
    val selectedItems by orderVM.selectedOrderItems.collectAsState()
    var selectedOrderId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        orderVM.loadLatestOrders()
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Latest Orders", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(orders) { order ->
                OrderRow(
                    order = order,
                    isExpanded = selectedOrderId == order.id,
                    items = if (selectedOrderId == order.id) selectedItems else emptyList(),
                    onToggle = { served -> orderVM.toggleOrderServed(order, served) },
                    onClick = {
                        selectedOrderId = order.id
                        orderVM.loadItemsForOrder(order.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun OrderRow(
    order: DailyOrder,
    isExpanded: Boolean,
    items: List<OrderItem>,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Order #${order.orderNumber} - ${order.customerName}",
                        style = MaterialTheme.typography.bodyLarge)
                    Text("Date: ${order.date}",
                        style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    Text(
                        if (order.served) "Served" else "Pending",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.width(12.dp))
                    Checkbox(
                        checked = order.served,
                        onCheckedChange = { checked -> onToggle(checked) }
                    )
                }
            }

            if (isExpanded && items.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Customer: ${order.customerName}", style = MaterialTheme.typography.bodyMedium)
                Text("Payment: ${order.paymentMethod}", style = MaterialTheme.typography.bodyMedium)
                Text("Dining: ${order.diningOption}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))

                items.forEach { item ->
                    Text("• ${item.product} x${item.qty} = ₱${item.qty * item.price}")
                }

                val total = items.sumOf { it.qty * it.price }
                Spacer(Modifier.height(4.dp))
                Text("Total: ₱$total", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}