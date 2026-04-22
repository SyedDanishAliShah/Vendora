package com.example.vendora.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.vendora.entities.Location

@Dao
interface LocationDao {

    @Insert
    suspend fun insert(location: Location): Long

    @Query("SELECT * FROM Location")
    suspend fun getAll(): List<Location>

    @Query("SELECT * FROM Location WHERE id = :id")
    suspend fun getById(id: Long): List<Location>
}