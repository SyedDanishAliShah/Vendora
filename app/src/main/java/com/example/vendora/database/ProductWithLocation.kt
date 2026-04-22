package com.example.vendora.database

data class ProductWithLocation(
    val id: Int,
    val name: String,
    val buyingPrice: Double,
    val sellingPrice: Double,
    val quantity: Double,
    val supplierId: Int,
    val locationId: Int,
    val locationName: String
)