package com.example.vendora.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.vendora.dao.LocationDao
import com.example.vendora.dao.ProductDao
import com.example.vendora.dao.SaleDao
import com.example.vendora.dao.SaleItemDao
import com.example.vendora.dao.SupplierDao
import com.example.vendora.dao.UserDao
import com.example.vendora.entities.Location
import com.example.vendora.entities.Product
import com.example.vendora.entities.Sale
import com.example.vendora.entities.SaleItem
import com.example.vendora.entities.Supplier
import com.example.vendora.entities.User

@Database(
    entities = [
        User::class,
        Location::class,
        Product::class,
        Supplier::class,
        Sale::class,
        SaleItem::class
    ],
    version = 5
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun locationDao(): LocationDao
    abstract fun productDao(): ProductDao
    abstract fun supplierDao(): SupplierDao
    abstract fun saleDao(): SaleDao
    abstract fun saleItemDao(): SaleItemDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pos_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}