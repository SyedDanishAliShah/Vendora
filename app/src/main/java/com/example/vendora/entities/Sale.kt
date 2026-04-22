package com.example.vendora.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Sale(
    @PrimaryKey(autoGenerate = true) val id:Int=0,
    val date:Long,
    val totalAmount:Double,
    val totalProfit: Double,
    val userId:Int,
    val locationId: Long
)
