package com.example.vendora.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id:Int=0,
    val name:String,
    val phone:String,
    val address:String
)
