package com.example.busolvepos.data

data class CashierAccount(
    val username: String,
    val password: String,
    val displayName: String
)

// Hardcoded accounts
val cashierAccounts = listOf(
    CashierAccount("Admin", "admin", "Admin")
)