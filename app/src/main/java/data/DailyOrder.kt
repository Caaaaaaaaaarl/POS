package com.example.busolvepos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_orders")
data class DailyOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val orderNumber: Int,
    val customerName: String,
    val served: Boolean = false,
    val paymentMethod: String = "Cash",   // NEW
    val diningOption: String = "Dine In"  // NEW
)