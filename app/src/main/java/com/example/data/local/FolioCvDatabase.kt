package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CvProfileEntity::class, CustomTemplateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FolioCvDatabase : RoomDatabase() {
    abstract fun cvDao(): CvDao
    abstract fun customTemplateDao(): CustomTemplateDao

    companion object {
        @Volatile
        private var INSTANCE: FolioCvDatabase? = null

        fun getInstance(context: Context): FolioCvDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FolioCvDatabase::class.java,
                    "foliocv.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
