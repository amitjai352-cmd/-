package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donations")
data class DonationRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val transactionId: String,
    val donorName: String,
    val donorPhone: String,
    val category: String,
    val amount: Int,
    val dateText: String,
    val statusText: String = "सफल (PAID)",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
