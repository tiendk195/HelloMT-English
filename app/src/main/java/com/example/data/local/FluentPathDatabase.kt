package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UnitEntity::class,
        LessonEntity::class,
        VocabCardEntity::class,
        MistakeEntity::class,
        DailyQuestEntity::class,
        UserStatsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FluentPathDatabase : RoomDatabase() {
    abstract fun fluentPathDao(): FluentPathDao

    companion object {
        @Volatile
        private var INSTANCE: FluentPathDatabase? = null

        fun getInstance(context: Context): FluentPathDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FluentPathDatabase::class.java,
                    "fluentpath.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
