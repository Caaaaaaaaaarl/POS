package com.example.busolvepos.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.busolvepos.data.CashierAccount
import com.example.busolvepos.data.PosRepository
import kotlinx.coroutines.launch

@Composable
fun RecordsScreen(
    cashier: CashierAccount?,
    vm: RecordsViewModel = viewModel()
) {
    val context = LocalContext.current
    val repo = remember { PosRepository(context) }
    val scope = rememberCoroutineScope()

    // ✅ Load ALL orders, not just today
    LaunchedEffect(Unit) {
        vm.loadAllOrders()
    }

    val orders by vm.orders.collectAsState()
    var pendingDate by remember { mutableStateOf<String?>(null) }

    var showDialog by remember { mutableStateOf(false) }
    var initialBalance by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        val date = pendingDate
        if (uri != null && date != null) {
            scope.launch {
                repo.exportDayToCsv(
                    date = date,
                    uri = uri,
                    cashierName = cashier?.username ?: "Unknown",
                    initialBalance = initialBalance.toDoubleOrNull() ?: 0.0,
                    expenses = expenses.toDoubleOrNull() ?: 0.0
                )
                pendingDate = null
            }
        } else {
            pendingDate = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Records", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        // ✅ Show distinct dates from all orders
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(orders.distinctBy { it.date }) { order ->
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Date: ${order.date}")
                        Text("Cashier: ${cashier?.username ?: "Unknown"}")
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = {
                            pendingDate = order.date
                            showDialog = true
                        }) {
                            Text("Export Day CSV")
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Export Options") },
            text = {
                Column {
                    OutlinedTextField(
                        value = initialBalance,
                        onValueChange = { initialBalance = it },
                        label = { Text("Initial Balance") }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = expenses,
                        onValueChange = { expenses = it },
                        label = { Text("Expenses") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val date = pendingDate
                    if (date != null) {
                        exportLauncher.launch("orders_${date}.csv")
                    }
                    showDialog = false
                }) { Text("Export") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}