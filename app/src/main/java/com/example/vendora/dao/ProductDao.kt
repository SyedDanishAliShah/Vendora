package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.vendora.database.ProductWithLocation
import com.example.vendora.entities.Product

@Dao
interface ProductDao {

    // Insert new product
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product)

    // Update product (price, quantity etc)
    @Update
    suspend fun update(product: Product)

    // Delete product
    @Delete
    suspend fun delete(product: Product)

    // Get all products of specific location
    @Query("SELECT * FROM Product WHERE locationId = :locationId")
    suspend fun getAllByLocation(locationId: Int): List<Product>

    // Get single product by id
    @Query("SELECT * FROM Product WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): Product?

    // Update stock only (for sales deduction)
    @Query("UPDATE Product SET quantity = :newQuantity WHERE id = :productId")
    suspend fun updateStock(productId: Int, newQuantity: Double)

    @Query("SELECT * FROM Product WHERE locationId = :locationId")
    suspend fun getByLocation(locationId: Long): List<Product>

    @Query("SELECT * FROM Product")
    suspend fun getAll(): List<Product>

    @Query("""
    SELECT product.*, location.name AS locationName
    FROM product
    INNER JOIN location ON product.locationId = location.id
""")
    suspend fun getAllWithLocation(): List<ProductWithLocation>

    @Query("""
    SELECT product.*, location.name AS locationName
    FROM product
    INNER JOIN location ON product.locationId = location.id
    WHERE product.locationId = :locationId
""")
    suspend fun getAllByLocationWithName(locationId: Int): List<ProductWithLocation>

}