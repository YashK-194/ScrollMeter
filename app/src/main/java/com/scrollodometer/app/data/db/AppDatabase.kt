package com.scrollodometer.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DailyAppScrollEntity::class,
        HourlyScrollEntity::class,
        MilestoneReachedEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dailyScrollDao(): DailyScrollDao
    abstract fun hourlyScrollDao(): HourlyScrollDao
    abstract fun milestoneReachedDao(): MilestoneReachedDao

    companion object {
        const val DATABASE_NAME = "scroll_odometer_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `daily_app_scroll` ADD COLUMN `swipesCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `hourly_scroll` (" +
                            "`id` TEXT NOT NULL, " +
                            "`dateString` TEXT NOT NULL, " +
                            "`hour` INTEGER NOT NULL, " +
                            "`packageName` TEXT NOT NULL, " +
                            "`distanceMeters` REAL NOT NULL, " +
                            "`swipesCount` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `milestone_reached` (" +
                            "`id` TEXT NOT NULL, " +
                            "`dateString` TEXT NOT NULL, " +
                            "`milestoneId` TEXT NOT NULL, " +
                            "`reachedTimestampMs` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`id`))"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
