package com.example.busolvepos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun OrderSummaryScreen(nav: NavHostController, orderVM: OrderViewModel) {
    val items = orderVM.items.collectAsState().value
    val filteredItems = items.filter { it.qty > 0 }
    val total = filteredItems.sumOf { it.qty * it.price }
    val canProceed = filteredItems.isNotEmpty()

    Column(Modifier.fillMaxSize()) {
        // Scrollable list of items
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredItems) { item ->
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${item.product} x${item.qty}", style = MaterialTheme.typography.bodyLarge)
                            Text("₱${item.price * item.qty}", style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = {
                            orderVM.selectProduct(item.product, item.price)
                            nav.navigate("quantity")
                        }) {
                            Text("Edit")
                        }
                    }
                }
            }
        }

        // Total and navigation buttons
        Column(Modifier.padding(16.dp)) {
            Text("Total: ₱$total", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { nav.navigate("options") },
                    modifier = Modifier.weight(1f).height(60.dp)
                ) {
                    Text("Products")
                }
                Button(
                    onClick = { nav.navigate("confirm") },
                    modifier = Modifier.weight(1f).height(60.dp),
                    enabled = canProceed
                ) {
                    Text("Proceed")
                }
            }
        }
    }
}