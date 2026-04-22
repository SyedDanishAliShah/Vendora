package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.vendora.entities.User

@Dao
interface UserDao {

    @Insert
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM User WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email:String, password:String): User?

    @Query("SELECT * FROM User")
    suspend fun getAll(): List<User>

    @Delete
    suspend fun delete(user: User)

    @Query("SELECT * FROM User WHERE locationId = :locationId")
    suspend fun getByLocation(locationId: Long): List<User>

    @Query("SELECT COUNT(*) FROM User WHERE role = 'Admin'")
    suspend fun getAdminCount(): Int
}