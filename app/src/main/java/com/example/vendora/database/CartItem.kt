package com.example.vendora.database

import com.example.vendora.entities.Product

data class CartItem(
    val product: Product,
    var quantity: Double
)
