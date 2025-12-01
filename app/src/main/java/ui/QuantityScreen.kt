package com.example.busolvepos.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun QuantityScreen(nav: NavHostController, orderVM: OrderViewModel = viewModel()) {
    val selectedProduct = orderVM.selectedProduct.collectAsState().value
    val selectedPrice = orderVM.selectedPrice.collectAsState().value
    val items = orderVM.items.collectAsState().value

    // If product already exists in the order, we’re editing
    val isEditing = items.any { it.product == selectedProduct }

    var qty by remember { mutableStateOf("1") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = if (isEditing) "Edit $selectedProduct" else "Enter Quantity for $selectedProduct",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = qty,
                onValueChange = { qty = it },
                label = { Text("Quantity") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column {
            // Confirm button
            Button(
                onClick = {
                    val q = qty.toIntOrNull() ?: 1
                    if (selectedProduct != null && selectedPrice != null) {
                        if (isEditing) {
                            orderVM.updateItemQty(selectedProduct, q)
                        } else {
                            orderVM.addItem(selectedProduct, q, selectedPrice)
                        }
                    }
                    nav.navigate("summary") {
                        popUpTo("summary") { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Text("Confirm")
            }

            Spacer(Modifier.height(12.dp))

            if (isEditing) {
                // Delete button only when editing
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete Item")
                }
            } else {
                // Cancel button only when adding
                OutlinedButton(
                    onClick = { nav.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Text("Cancel")
                }
            }
        }
    }

    // 🔹 Confirmation dialog for deletion
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Item") },
            text = { Text("Are you sure you want to remove $selectedProduct from the order?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (selectedProduct != null) {
                            orderVM.updateItemQty(selectedProduct, 0)
                        }
                        showDeleteDialog = false
                        nav.popBackStack() // return to summary
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}