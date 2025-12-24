package com.example.duan_ltdd.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.duan_ltdd.DAO.BinhLuanDao
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Entity.User
import com.example.duan_ltdd.DAO.UserDAO
import com.example.duan_ltdd.Entity.BinhLuan
import com.example.duan_ltdd.Entity.Book

@Database(
    entities = [User::class, Book::class, BinhLuan::class],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun userDao(): UserDAO
    abstract fun bookDao(): BookDao
    abstract fun binhLuanDao(): BinhLuanDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getInstances(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "thuvien_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}