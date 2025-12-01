package com.example.busolvepos.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

class Entities {
    @Entity(tableName = "daily_orders")
    data class DailyOrder(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val date: String,
        val orderNumber: Int,
        val customerName: String
    )

    @Entity(
        tableName = "order_items",
        foreignKeys = [ForeignKey(
            entity = DailyOrder::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )],
        indices = [Index("orderId")]
    )
    data class OrderItem(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val orderId: Long,
        val product: String,
        val qty: Int,
        val price: Double
    )
}