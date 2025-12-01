package com.example.busolvepos

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.busolvepos.data.CashierAccount
import com.example.busolvepos.data.cashierAccounts
import com.example.busolvepos.ui.*
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Create notification channel (required for Android 8+)
        createNotificationChannel()

        // ✅ Schedule the 7 PM reminder
        scheduleExportReminder(this)

        setContent {
            MaterialTheme {
                val nav = rememberNavController()
                val orderVM: OrderViewModel = viewModel()
                var currentCashier by remember { mutableStateOf<CashierAccount?>(null) }

                // ✅ Check if launched from notification
                val startDestination = if (intent?.getStringExtra("navigateTo") == "records") {
                    "records"
                } else {
                    "login"
                }

                NavHost(navController = nav, startDestination = startDestination) {
                    composable("login") {
                        LoginScreen(nav) { cashier ->
                            currentCashier = cashier
                            nav.navigate("main") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }
                    composable("main") {
                        MainMenuScreen(nav, currentCashier, orderVM)
                    }
                    composable("options") {
                        OptionTabsScreen(nav, orderVM)
                    }
                    composable("records") {
                        RecordsScreen(cashier = currentCashier)
                    }
                    composable("orders") {
                        OrdersScreen(nav = nav, orderVM = orderVM)
                    }

                    // Product category screens
                    composable("chaofan") { ChaofanScreen(nav = nav, orderVM = orderVM) }
                    composable("silog") { SilogScreen(nav = nav, orderVM = orderVM) }
                    composable("coffee") { CoffeeScreen(nav = nav, orderVM = orderVM) }
                    composable("noncoffee") { NonCoffeeScreen(nav = nav, orderVM = orderVM) }
                    composable("fruit") { FruitSodaScreen(nav = nav, orderVM = orderVM) }
                    composable("milkshake") { MilkshakeScreen(nav = nav, orderVM = orderVM) }
                    composable("snacks") { SnacksScreen(nav = nav, orderVM = orderVM) }
                    composable("bottled") { BottledProductsScreen(nav = nav, orderVM = orderVM) }

                    // POS flow screens
                    composable("quantity") { QuantityScreen(nav = nav, orderVM = orderVM) }
                    composable("summary") { OrderSummaryScreen(nav = nav, orderVM = orderVM) }
                    composable("confirm") { ConfirmOrderScreen(nav = nav, orderVM = orderVM) }
                }
            }
        }
    }

    // ✅ Create notification channel
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "export_channel",
                "Export Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminder to export sales CSV"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // ✅ Schedule repeating alarm at 7 PM
    private fun scheduleExportReminder(context: Context) {
        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ExportReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 19) // 7 PM
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1) // if already past 7 PM today, schedule tomorrow
            }
        }

        alarmMgr.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}

@Composable
fun LoginScreen(nav: NavHostController, onLoginSuccess: (CashierAccount) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_ui),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(180.dp)
                .padding(bottom = 16.dp)
        )

        Text("BUSolve POS", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val account = cashierAccounts.find {
                    it.username == username && it.password == password
                }
                if (account != null && account.username.isNotEmpty()) {
                    onLoginSuccess(account)
                } else {
                    error = "Invalid credentials"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Text("Login", style = MaterialTheme.typography.titleMedium)
        }

        error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun MainMenuScreen(
    nav: NavHostController,
    cashier: CashierAccount?,
    orderVM: OrderViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_ui),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(120.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            "BUSolve POS",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Button(
            onClick = {
                orderVM.startNewOrder("Walk-in")
                nav.navigate("options")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Text("New Record", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { nav.navigate("orders") },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Text("Orders", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = { nav.navigate("records") },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            Text("Records", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun OptionTabsScreen(nav: NavHostController, orderVM: OrderViewModel) {
    val categories = listOf(
        "Chaofan Meals",
        "Silog Meals",
        "Coffee",
        "Non-Coffee",
        "Fruit Soda",
        "Milkshakes",
        "Snacks",
        "Bottled Products"
    )

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Select Category", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            when (cat) {
                                "Chaofan Meals" -> nav.navigate("chaofan")
                                "Silog Meals" -> nav.navigate("silog")
                                "Coffee" -> nav.navigate("coffee")
                                "Non-Coffee" -> nav.navigate("noncoffee")
                                "Fruit Soda" -> nav.navigate("fruit")
                                "Milkshakes" -> nav.navigate("milkshake")
                                "Snacks" -> nav.navigate("snacks")
                                "Bottled Products" -> nav.navigate("bottled")
                            }
                        }
                ) {
                    Row(Modifier.padding(16.dp)) {
                        Text(cat, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}