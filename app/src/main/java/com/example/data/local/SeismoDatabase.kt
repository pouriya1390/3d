package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProgressEntity::class,
        ExploredLayerEntity::class,
        CompletedMissionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SeismoDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: SeismoDatabase? = null

        fun getInstance(context: Context): SeismoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SeismoDatabase::class.java,
                    "seismo3d_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
