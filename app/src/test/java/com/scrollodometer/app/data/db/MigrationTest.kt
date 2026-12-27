package com.scrollodometer.app.data.db

import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy

class MigrationTest {

    @Test
    fun testMigration1To2_executesCorrectSqlStatements() {
        val executedSqlList = mutableListOf<String>()

        val fakeDb = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSqlList.add(args[0] as String)
            }
            null
        } as SupportSQLiteDatabase

        AppDatabase.MIGRATION_1_2.migrate(fakeDb)

        assertEquals(3, executedSqlList.size)
        assertTrue(
            "SQL should alter daily_app_scroll to add swipesCount",
            executedSqlList[0].contains("ALTER TABLE `daily_app_scroll` ADD COLUMN `swipesCount` INTEGER NOT NULL DEFAULT 0")
        )
        assertTrue(
            "SQL should create hourly_scroll table",
            executedSqlList[1].contains("CREATE TABLE IF NOT EXISTS `hourly_scroll`")
        )
        assertTrue(
            "hourly_scroll should contain hour and swipesCount",
            executedSqlList[1].contains("`hour` INTEGER NOT NULL") && executedSqlList[1].contains("`swipesCount` INTEGER NOT NULL")
        )
        assertTrue(
            "SQL should create milestone_reached table",
            executedSqlList[2].contains("CREATE TABLE IF NOT EXISTS `milestone_reached`")
        )
        assertTrue(
            "milestone_reached should contain milestoneId and reachedTimestampMs",
            executedSqlList[2].contains("`milestoneId` TEXT NOT NULL") && executedSqlList[2].contains("`reachedTimestampMs` INTEGER NOT NULL")
        )
    }
}
