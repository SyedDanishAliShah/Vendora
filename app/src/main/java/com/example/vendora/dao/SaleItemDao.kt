package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.vendora.entities.SaleItem

@Dao
interface SaleItemDao {

    @Insert
    suspend fun insert(saleItem: SaleItem)

    // ✅ Check if product is used in any sale
    @Query("SELECT COUNT(*) FROM SaleItem WHERE productId = :productId")
    suspend fun isProductUsed(productId: Int): Int
}