package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [YemeniCard::class, YemeniIdAuditLog::class, SecondaryDocument::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun yemeniCardDao(): YemeniCardDao
    abstract fun yemeniIdAuditLogDao(): YemeniIdAuditLogDao
    abstract fun secondaryDocumentDao(): SecondaryDocumentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yemeni_id_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
