package com.example.anugrahghani_3tic.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Database utama aplikasi OceanCare (file: oceancare.db). */
@Database(entities = [FavoritEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoritDao(): FavoritDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        // Satu objek database dipakai bersama di seluruh aplikasi (singleton)
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oceancare.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}