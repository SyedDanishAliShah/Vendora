package com.example.vendora.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SaleItem(
    @PrimaryKey(autoGenerate = true) val id:Int=0,
    val saleId:Int,
    val productId:Int,
    val quantity: Double,
    val price:Double
)
