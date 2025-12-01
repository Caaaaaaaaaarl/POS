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

data class SnackItem(val name: String, val price: Double)

val snackMenu = listOf(
    SnackItem("Solo Fries", 25.0),
    SnackItem("Fries + Drink", 45.0),
    SnackItem("Siomai + Drink", 50.0),
    SnackItem("Hotdog + Fries + Drink", 55.0),
    SnackItem("Pansit", 15.0),
    SnackItem("Pansit with Egg", 25.0),
    SnackItem("Spam Musubi", 45.0),
    SnackItem("Katsu Musubi", 45.0),
    SnackItem("Ala King Musubi", 50.0)
)

@Composable
fun SnacksScreen(nav: NavHostController, orderVM: OrderViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Snacks", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(snackMenu) { item ->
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