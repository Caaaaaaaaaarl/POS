package com.example.busolvepos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

data class MilkshakeItem(
    val name: String,
    val price12oz: Double,
    val price16oz: Double
)

val milkshakeMenu = listOf(
    MilkshakeItem("Mango Graham", 39.0, 49.0),
    MilkshakeItem("Avocado", 39.0, 49.0),
    MilkshakeItem("Cookies and Cream", 39.0, 49.0),
    MilkshakeItem("Chocolate Mousse", 39.0, 49.0)
)

@Composable
fun MilkshakeScreen(nav: NavHostController, orderVM: OrderViewModel) {
    var selectedItem by remember { mutableStateOf<MilkshakeItem?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Milkshakes", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(milkshakeMenu) { item ->
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // ✅ No more null check — always allow selection
                            selectedItem = item
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    // 🔹 Popup dialog when an item is selected
    selectedItem?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedItem = null },
            title = { Text("Choose Size") },
            text = {
                Column {
                    Text("Select a size for ${item.name}:")
                    Spacer(Modifier.height(8.dp))
                    Text("12oz - ₱${item.price12oz.toInt()}")
                    Text("16oz - ₱${item.price16oz.toInt()}")
                }
            },
            confirmButton = {
                Column {
                    Button(onClick = {
                        orderVM.selectProduct("${item.name} (12oz)", item.price12oz)
                        nav.navigate("quantity")
                        selectedItem = null
                    }) {
                        Text("12oz - ₱${item.price12oz.toInt()}")
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        orderVM.selectProduct("${item.name} (16oz)", item.price16oz)
                        nav.navigate("quantity")
                        selectedItem = null
                    }) {
                        Text("16oz - ₱${item.price16oz.toInt()}")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { selectedItem = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}