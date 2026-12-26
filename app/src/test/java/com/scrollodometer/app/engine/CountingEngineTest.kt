package com.scrollodometer.app.engine

import com.scrollodometer.app.data.db.DailyAppScrollEntity
import com.scrollodometer.app.data.db.DailyScrollDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class CountingEngineTest {

    private lateinit var fakeDao: FakeDailyScrollDao

    class FakeDailyScrollDao : DailyScrollDao {
        val upsertedEntities = mutableListOf<DailyAppScrollEntity>()

        override fun getTodayAppTotals(dateString: String): Flow<List<DailyAppScrollEntity>> {
            return flowOf(upsertedEntities.filter { it.dateString == dateString })
        }

        override suspend fun getTodayAppTotalsList(dateString: String): List<DailyAppScrollEntity> {
            return upsertedEntities.filter { it.dateString == dateString }
        }

        override fun getTodayTotalDistance(dateString: String): Flow<Double?> {
            val total = upsertedEntities.filter { it.dateString == dateString }.sumOf { it.scrollDistanceMeters }
            return flowOf(if (upsertedEntities.isEmpty()) null else total)
        }

        override suspend fun getTodayTotalDistanceValue(dateString: String): Double? {
            val total = upsertedEntities.filter { it.dateString == dateString }.sumOf { it.scrollDistanceMeters }
            return if (upsertedEntities.isEmpty()) null else total
        }

        override fun getPastDaysTotals(limit: Int): Flow<List<com.scrollodometer.app.data.db.DailyTotalAggregate>> {
            val aggregates = upsertedEntities
                .groupBy { it.dateString }
                .map { (dateStr, list) ->
                    com.scrollodometer.app.data.db.DailyTotalAggregate(
                        dateString = dateStr,
                        totalDistanceMeters = list.sumOf { it.scrollDistanceMeters },
                        totalReelsSwiped = list.sumOf { it.reelsSwiped },
                        totalScrollPixels = list.sumOf { it.scrollPixels }
                    )
                }
                .sortedByDescending { it.dateString }
                .take(limit)
            return flowOf(aggregates)
        }

        override suspend fun upsertAppScroll(entity: DailyAppScrollEntity) {
            upsertedEntities.removeAll { it.id == entity.id }
            upsertedEntities.add(entity)
        }

        override suspend fun upsertAppScrolls(entities: List<DailyAppScrollEntity>) {
            entities.forEach { entity ->
                upsertedEntities.removeAll { it.id == entity.id }
                upsertedEntities.add(entity)
            }
        }

        override suspend fun deleteTodayData(dateString: String) {
            upsertedEntities.removeAll { it.dateString == dateString }
        }

        override suspend fun deleteAllData() {
            upsertedEntities.clear()
        }
    }

    @Before
    fun setUp() {
        CountingEngine.resetForTesting()
        fakeDao = FakeDailyScrollDao()
        CountingEngine.setDao(fakeDao)
    }

    @Test
    fun testPixelMath_convertsPixelsToMetersCorrectly() {
        val packageName = "com.android.chrome"
        val dY = 1000
        val dX = 0
        val ydpi = 160.0f

        val processed = CountingEngine.processScrollEvent(
            packageName = packageName,
            dX = dX,
            dY = dY,
            ydpi = ydpi
        )

        assertTrue(processed)
        val metrics = CountingEngine.getBufferedMetrics()[packageName]
        // 1000 / 160 * 0.0254 = 0.15875 meters
        val expectedMeters = 1000.0 / 160.0 * 0.0254
        assertEquals(expectedMeters, metrics?.scrollDistanceMeters ?: 0.0, 0.0001)
        assertEquals(1000L, metrics?.scrollPixels ?: 0L)
    }

    @Test
    fun testAbsoluteDySum_sumsPositiveAndNegativeDyPositively() {
        val packageName = "com.android.chrome"
        val ydpi = 160.0f

        // Scroll down (+500)
        CountingEngine.processScrollEvent(packageName, dX = 0, dY = 500, ydpi = ydpi)
        // Scroll up (-500)
        CountingEngine.processScrollEvent(packageName, dX = 0, dY = -500, ydpi = ydpi)

        val metrics = CountingEngine.getBufferedMetrics()[packageName]
        assertEquals(1000L, metrics?.scrollPixels)
        val expectedMeters = 1000.0 / 160.0 * 0.0254
        assertEquals(expectedMeters, metrics?.scrollDistanceMeters ?: 0.0, 0.0001)
        assertEquals(2L, metrics?.eventCount)
    }

    @Test
    fun testHorizontalFiltering_dropsHorizontalDominantEvents() {
        val packageName = "com.android.chrome"

        // Horizontal dominant (abs(dX) = 300 > abs(dY) = 100)
        val horizontalEvent = CountingEngine.processScrollEvent(
            packageName = packageName,
            dX = 300,
            dY = 100
        )
        assertFalse(horizontalEvent)
        assertEquals(0, CountingEngine.getBufferedMetrics().size)

        // Vertical dominant (abs(dY) = 300 > abs(dX) = 100)
        val verticalEvent = CountingEngine.processScrollEvent(
            packageName = packageName,
            dX = 100,
            dY = 300
        )
        assertTrue(verticalEvent)
        assertEquals(1, CountingEngine.getBufferedMetrics().size)
    }

    @Test
    fun testReelsEntryFilter_dropsPartialMovementAndKeepsFullPageWithin1000ms() {
        val instagramPkg = "com.instagram.android"
        val pageHeight = 2000
        val startTime = 10000L

        // Open Reels at t = 10000
        CountingEngine.onWindowStateChanged(instagramPkg, className = "ReelsActivity", timestampMs = startTime)

        // 1. Partial movement (< 0.5 * pageHeight = 1000) at t = 10500 (within 1000ms window) -> DROP
        val partialWithinWindow = CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 800,
            timestampMs = 10500L,
            learnedPageHeight = pageHeight
        )
        assertFalse(partialWithinWindow)

        // 2. Full-page movement (>= 0.5 * pageHeight = 1000) at t = 10600 (within 1000ms window) -> KEEP
        val fullPageWithinWindow = CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 1200,
            timestampMs = 10600L,
            learnedPageHeight = pageHeight
        )
        assertTrue(fullPageWithinWindow)

        // 3. Partial movement (< 0.5 * pageHeight) at t = 12000 (after 1000ms window) -> KEEP
        val partialAfterWindow = CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 800,
            timestampMs = 12000L,
            learnedPageHeight = pageHeight
        )
        assertTrue(partialAfterWindow)
    }

    @Test
    fun testMidnightRollover_switchesDateAndResetsBuffer() = runTest {
        CountingEngine.setCoroutineScope(this)
        val utcZone = TimeZone.getTimeZone("UTC")
        CountingEngine.setTimeZoneForTesting(utcZone)

        val pkg = "com.android.chrome"
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = utcZone }

        // Day 1 timestamp: 2026-03-30 23:59:00 UTC
        val day1Time = sdf.parse("2026-03-30")!!.time + (23 * 3600 + 59 * 60) * 1000L
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 500, timestampMs = day1Time)

        assertEquals("2026-03-30", CountingEngine.getCurrentDateString())
        assertEquals(1, CountingEngine.getBufferedMetrics().size)

        // Day 2 timestamp: 2026-03-31 00:01:00 UTC
        val day2Time = sdf.parse("2026-03-31")!!.time + (1 * 60) * 1000L
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 300, timestampMs = day2Time)

        advanceUntilIdle()

        assertEquals("2026-03-31", CountingEngine.getCurrentDateString())

        // Check fake DAO for day 1 entity persistence
        val day1Entities = fakeDao.upsertedEntities.filter { it.dateString == "2026-03-30" }
        assertEquals(1, day1Entities.size)
        assertEquals(500L, day1Entities[0].scrollPixels)

        // Check current metrics for day 2
        val metricsDay2 = CountingEngine.getBufferedMetrics()[pkg]
        assertEquals(300L, metricsDay2?.scrollPixels)
        assertEquals(1L, metricsDay2?.eventCount)
    }

    @Test
    fun testBatchedPersistence_flushesAfter20EventsOrExplicitFlush() = runTest {
        CountingEngine.setCoroutineScope(this)
        val pkg = "com.android.chrome"
        val startTime = 100000L

        // Send 19 events
        for (i in 1..19) {
            CountingEngine.processScrollEvent(pkg, dX = 0, dY = 100, timestampMs = startTime + i * 10)
        }
        assertEquals(19, CountingEngine.getUnflushedEventCount())
        assertEquals(0, fakeDao.upsertedEntities.size)

        // Send 20th event -> triggers batched flush
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 100, timestampMs = startTime + 250)

        advanceUntilIdle()

        assertEquals(1, fakeDao.upsertedEntities.size)
        val entity = fakeDao.upsertedEntities[0]
        assertEquals(pkg, entity.packageName)
        assertEquals(2000L, entity.scrollPixels)
        assertEquals(20L, entity.eventCount)
    }

    @Test
    fun testFilters_excludesOwnAppAndSystemUIAndLauncher() {
        // Own app
        assertFalse(CountingEngine.processScrollEvent(CountingEngine.OWN_PACKAGE_NAME, 0, 100))

        // System UI
        assertFalse(CountingEngine.processScrollEvent(CountingEngine.SYSTEM_UI_PACKAGE, 0, 100))

        // Default launcher
        CountingEngine.setLauncherPackageForTesting("com.google.android.apps.nexuslauncher")
        assertFalse(CountingEngine.processScrollEvent("com.google.android.apps.nexuslauncher", 0, 100))
    }

    @Test
    fun testKnownLengthListDistanceCalculation_withinTwoPercentAccuracy() {
        CountingEngine.setVerificationMode(true)
        val itemCount = 50
        val itemHeightDp = 200
        val totalDp = itemCount * itemHeightDp // 10,000 dp
        val ydpi = 320.0f

        // Target height in meters for 10,000 dp
        val targetMeters = (totalDp / 160.0) * 0.0254 // 1.5875 meters

        // Calculate total pixels corresponding to 10,000 dp
        val itemHeightPx = (itemHeightDp * (ydpi / 160.0f)).toInt()
        val totalPx = itemCount * itemHeightPx

        // Simulate scrolling through the entire list of 50 items (10,000 dp)
        val scrollStepPx = 400
        var remainingPx = totalPx
        while (remainingPx > 0) {
            val dy = if (remainingPx >= scrollStepPx) scrollStepPx else remainingPx
            val processed = CountingEngine.processScrollEvent(
                packageName = CountingEngine.OWN_PACKAGE_NAME,
                dX = 0,
                dY = dy,
                ydpi = ydpi
            )
            assertTrue(processed)
            remainingPx -= dy
        }

        val trackedMeters = CountingEngine.getVerificationDistanceMeters()
        val errorPercent = kotlin.math.abs(trackedMeters - targetMeters) / targetMeters * 100.0

        assertTrue("Error percentage $errorPercent% should be <= 2.0%", errorPercent <= 2.0)
        assertEquals(targetMeters, trackedMeters, 0.0001)
    }

    @Test
    fun testResetTodayData_clearsBufferAndDao() = runTest {
        CountingEngine.setCoroutineScope(this)
        val pkg = "com.android.chrome"
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 500)
        CountingEngine.flushSync()

        assertEquals(1, fakeDao.upsertedEntities.size)

        CountingEngine.resetTodayData()
        advanceUntilIdle()

        assertEquals(0, CountingEngine.getBufferedMetrics().size)
        assertEquals(0, fakeDao.upsertedEntities.size)
    }
}
