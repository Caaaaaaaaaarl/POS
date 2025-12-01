package com.example.busolvepos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmOrderScreen(
    nav: NavHostController? = null,
    orderVM: OrderViewModel = viewModel()
) {
    val items by orderVM.items.collectAsState()
    val amountGiven by orderVM.amountGiven.collectAsState()
    val change by orderVM.change.collectAsState()
    val finalizeComplete by orderVM.finalizeComplete.collectAsState()

    var inputAmount by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf<String?>(null) }
    var selectedDining by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val total = items.sumOf { it.qty * it.price }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Order Summary", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        items.forEach {
            Text("${it.product} x${it.qty} = ₱${it.qty * it.price}")
        }

        Spacer(Modifier.height(8.dp))
        Text("Total: ₱$total", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = inputAmount,
            onValueChange = {
                inputAmount = it
                it.toDoubleOrNull()?.let(orderVM::setAmountGiven)
            },
            label = { Text("Amount Given") },
            modifier = Modifier.fillMaxWidth()
        )

        if (change != null) {
            Spacer(Modifier.height(8.dp))
            if (change!! >= 0) {
                Text("Change: ₱$change", style = MaterialTheme.typography.bodyLarge)
            } else {
                Text(
                    "Insufficient payment (₱${-change!!} missing)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (change != null && change!! >= 0) {
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Text("Payment Method", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = selectedPayment == "Cash",
                    onClick = {
                        selectedPayment = "Cash"
                        orderVM.setPaymentMethod("Cash")
                    },
                    label = { Text("Cash") }
                )
                FilterChip(
                    selected = selectedPayment == "Gcash",
                    onClick = {
                        selectedPayment = "Gcash"
                        orderVM.setPaymentMethod("Gcash")
                    },
                    label = { Text("GCash") }
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Dining Option", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = selectedDining == "Dine In",
                    onClick = {
                        selectedDining = "Dine In"
                        orderVM.applyDiningOption("Dine In")
                    },
                    label = { Text("Dine In") }
                )
                FilterChip(
                    selected = selectedDining == "Take Out",
                    onClick = {
                        selectedDining = "Take Out"
                        orderVM.applyDiningOption("Take Out")
                    },
                    label = { Text("Take Out") }
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (selectedPayment == null || selectedDining == null) return@Button
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Finish Order")
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Order") },
            text = {
                val pm = selectedPayment ?: "—"
                val doLabel = selectedDining ?: "—"
                Text("Finalize order?\nPayment: $pm\nDining: $doLabel\nTotal: ₱$total")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        orderVM.finalizeOrder(customerName)
                        showDialog = false
                    }
                ) { Text("Yes") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (finalizeComplete) {
        LaunchedEffect(Unit) {
            orderVM.startNewOrder("Walk-in")
            nav?.navigate("main") {
                popUpTo("main") { inclusive = true }
            }
            orderVM.resetFinalizeFlag()
        }
    }
}