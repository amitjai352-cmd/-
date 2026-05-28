package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val address: String,
    val bloodGroup: String,
    val membershipId: String,
    val joinDate: Long = System.currentTimeMillis()
)
