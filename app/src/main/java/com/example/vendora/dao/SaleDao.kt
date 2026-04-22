package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.vendora.entities.Sale

@Dao
interface SaleDao {

    @Insert
    suspend fun insert(sale: Sale): Long

    // ✅ Today total sales amount
    @Query("""
        SELECT SUM(totalAmount) 
        FROM Sale 
        WHERE date BETWEEN :start AND :end 
        AND locationId = :locationId
    """)
    suspend fun getTotalSalesBetween(
        start: Long,
        end: Long,
        locationId: Int
    ): Double?

    // ✅ Total sales count
    @Query("""
        SELECT COUNT(*) 
        FROM Sale 
        WHERE date BETWEEN :start AND :end
        AND locationId = :locationId
    """)
    suspend fun getSalesCountBetween(
        start: Long,
        end: Long,
        locationId: Int
    ): Int

    @Query("SELECT * FROM Sale WHERE locationId = :locationId")
    suspend fun getByLocation(locationId: Long): List<Sale>

    @Query("SELECT * FROM Sale")
    suspend fun getAll(): List<Sale>

    // All locations total
    @Query("SELECT SUM(totalAmount) FROM Sale WHERE date BETWEEN :start AND :end")
    suspend fun getTotalSalesBetweenAll(start: Long, end: Long): Double?

    @Query("SELECT COUNT(*) FROM Sale WHERE date BETWEEN :start AND :end")
    suspend fun getSalesCountBetweenAll(start: Long, end: Long): Int
    @Query("SELECT SUM(totalProfit) FROM Sale WHERE date BETWEEN :start AND :end")
    suspend fun getTotalProfitBetweenAll(start: Long, end: Long): Double?

    @Query("SELECT SUM(totalProfit) FROM Sale WHERE date BETWEEN :start AND :end AND locationId = :locationId")
    suspend fun getTotalProfitBetween(start: Long, end: Long, locationId: Int): Double?
}