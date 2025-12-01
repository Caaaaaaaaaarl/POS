package com.example.busolvepos.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

data class BottledProductItem(val name: String, val price: Double)

val bottledProductsMenu = listOf(
    BottledProductItem("Mineral Water", 15.0),
    BottledProductItem("Coca-Cola", 25.0),
    BottledProductItem("Mountain Dew", 25.0)
)

@Composable
fun BottledProductsScreen(nav: NavHostController, orderVM: OrderViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Bottled Products", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(bottledProductsMenu) { item ->
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // ✅ No more null check — always allow selection
                            orderVM.selectProduct(item.name, item.price)
                            nav.navigate("quantity")
                        }
                ) {
                    Row(
                        Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                        Text("₱${item.price.toInt()}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}