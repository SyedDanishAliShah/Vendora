package com.example.vendora.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Product(
    @PrimaryKey(autoGenerate = true) val id:Int = 0,
    val name:String,
    val buyingPrice: Double,
    val sellingPrice: Double,
    val quantity: Double,
    val supplierId:Int,
    val locationId: Int
)