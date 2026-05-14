package com.madhumarga.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.madhumarga.app.data.dao.HiveDao
import com.madhumarga.app.data.entity.HiveEntity
import com.madhumarga.app.data.entity.InspectionLogEntity

@Database(
    entities = [
        HiveEntity::class,
        InspectionLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HiveDatabase : RoomDatabase() {

    abstract fun hiveDao(): HiveDao

    companion object {
        @Volatile
        private var INSTANCE: HiveDatabase? = null

        fun getDatabase(context: Context): HiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HiveDatabase::class.java,
                    "hive_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}