package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.vendora.entities.Supplier

@Dao
interface SupplierDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supplier: Supplier)

    @Update
    suspend fun update(supplier: Supplier)

    @Delete
    suspend fun delete(supplier: Supplier)

    @Query("SELECT * FROM Supplier ORDER BY name ASC")
    suspend fun getAll(): List<Supplier>

    @Query("SELECT * FROM Supplier WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Supplier?
}