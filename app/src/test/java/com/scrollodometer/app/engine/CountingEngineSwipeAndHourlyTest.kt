package com.scrollodometer.app.engine

import com.scrollodometer.app.data.db.DailyAppScrollEntity
import com.scrollodometer.app.data.db.DailyScrollDao
import com.scrollodometer.app.data.db.DailyTotalAggregate
import com.scrollodometer.app.data.db.HourlyScrollDao
import com.scrollodometer.app.data.db.HourlyScrollEntity
import com.scrollodometer.app.data.db.MilestoneReachedDao
import com.scrollodometer.app.data.db.MilestoneReachedEntity
import com.scrollodometer.app.registry.SupportedAppRegistry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class CountingEngineSwipeAndHourlyTest {

    private lateinit var fakeDailyDao: FakeDailyDao
    private lateinit var fakeHourlyDao: FakeHourlyDao
    private lateinit var fakeMilestoneDao: FakeMilestoneDao

    class FakeDailyDao : DailyScrollDao {
        val entities = mutableListOf<DailyAppScrollEntity>()
        override fun getTodayAppTotals(dateString: String): Flow<List<DailyAppScrollEntity>> =
            flowOf(entities.filter { it.dateString == dateString })

        override suspend fun getTodayAppTotalsList(dateString: String): List<DailyAppScrollEntity> =
            entities.filter { it.dateString == dateString }

        override fun getTodayTotalDistance(dateString: String): Flow<Double?> =
            flowOf(if (entities.isEmpty()) null else entities.filter { it.dateString == dateString }.sumOf { it.scrollDistanceMeters })

        override suspend fun getTodayTotalDistanceValue(dateString: String): Double? {
            val list = entities.filter { it.dateString == dateString }
            return if (list.isEmpty()) null else list.sumOf { it.scrollDistanceMeters }
        }

        override fun getPastDaysTotals(limit: Int): Flow<List<DailyTotalAggregate>> =
            flowOf(emptyList())

        override suspend fun upsertAppScroll(entity: DailyAppScrollEntity) {
            entities.removeAll { it.id == entity.id }
            entities.add(entity)
        }

        override suspend fun upsertAppScrolls(entities: List<DailyAppScrollEntity>) {
            entities.forEach { upsertAppScroll(it) }
        }

        override suspend fun deleteTodayData(dateString: String) {
            entities.removeAll { it.dateString == dateString }
        }

        override suspend fun deleteAllData() {
            entities.clear()
        }
    }

    class FakeHourlyDao : HourlyScrollDao {
        val entities = mutableListOf<HourlyScrollEntity>()
        override fun getHourlyScrollsForDate(dateString: String): Flow<List<HourlyScrollEntity>> =
            flowOf(entities.filter { it.dateString == dateString })

        override suspend fun getHourlyScrollsListForDate(dateString: String): List<HourlyScrollEntity> =
            entities.filter { it.dateString == dateString }

        override suspend fun upsertHourlyScroll(entity: HourlyScrollEntity) {
            entities.removeAll { it.id == entity.id }
            entities.add(entity)
        }

        override suspend fun upsertHourlyScrolls(entities: List<HourlyScrollEntity>) {
            entities.forEach { upsertHourlyScroll(it) }
        }

        override suspend fun deleteHourlyScrollsForDate(dateString: String) {
            entities.removeAll { it.dateString == dateString }
        }

        override suspend fun deleteAllHourlyScrolls() {
            entities.clear()
        }
    }

    class FakeMilestoneDao : MilestoneReachedDao {
        val entities = mutableListOf<MilestoneReachedEntity>()
        override fun getMilestonesReachedForDate(dateString: String): Flow<List<MilestoneReachedEntity>> =
            flowOf(entities.filter { it.dateString == dateString })

        override suspend fun getMilestonesReachedListForDate(dateString: String): List<MilestoneReachedEntity> =
            entities.filter { it.dateString == dateString }

        override suspend fun upsertMilestoneReached(entity: MilestoneReachedEntity) {
            entities.removeAll { it.id == entity.id }
            entities.add(entity)
        }

        override suspend fun upsertMilestoneReachedList(entities: List<MilestoneReachedEntity>) {
            entities.forEach { upsertMilestoneReached(it) }
        }

        override suspend fun deleteMilestonesForDate(dateString: String) {
            entities.removeAll { it.dateString == dateString }
        }

        override suspend fun deleteAllMilestones() {
            entities.clear()
        }
    }

    @Before
    fun setUp() {
        CountingEngine.resetForTesting()
        fakeDailyDao = FakeDailyDao()
        fakeHourlyDao = FakeHourlyDao()
        fakeMilestoneDao = FakeMilestoneDao()

        CountingEngine.setDao(fakeDailyDao)
        CountingEngine.setHourlyDao(fakeHourlyDao)
        CountingEngine.setMilestoneDao(fakeMilestoneDao)
    }

    @Test
    fun testContinuousScrollSwipeBurstGrouping_groupsUnder400msGap() {
        val pkg = "com.android.chrome"
        val t0 = 10000L

        // Event 1 at t = t0 (10000ms): start burst -> swipe 1
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 200, timestampMs = t0)

        // Event 2 at t = t0 + 100ms: gap 100ms (< 400ms) -> same burst -> swipe 1
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 300, timestampMs = t0 + 100)

        // Event 3 at t = t0 + 250ms: gap 150ms (< 400ms) -> same burst -> swipe 1
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 150, timestampMs = t0 + 250)

        // Event 4 at t = t0 + 750ms: gap 500ms (>= 400ms) -> new burst -> swipe 2
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 400, timestampMs = t0 + 750)

        // Event 5 at t = t0 + 850ms: gap 100ms (< 400ms) -> same burst -> swipe 2
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 200, timestampMs = t0 + 850)

        val metrics = CountingEngine.getBufferedMetrics()[pkg]
        assertNotNull(metrics)
        assertEquals(2, metrics?.swipesCount)
        assertEquals(5L, metrics?.eventCount)
    }

    @Test
    fun testSnapFeedReelsSwipeDetection_countsOneSwipePerPageChange() {
        val instagramPkg = SupportedAppRegistry.INSTAGRAM_PACKAGE
        val pageHeight = 1000
        val t0 = 100000L

        CountingEngine.onWindowStateChanged(instagramPkg, "ReelsActivity", t0)

        // Event 1: full page swipe (1000px) -> reelsSwiped = 1, swipesCount = 1
        CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 1000,
            timestampMs = t0,
            learnedPageHeight = pageHeight
        )

        // Event 2: another full page swipe (1000px) -> reelsSwiped = 2, swipesCount = 2
        CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 1000,
            timestampMs = t0 + 200,
            learnedPageHeight = pageHeight
        )

        // Event 3: partial swipe (500px) -> total 2500px, reelsSwiped = 2, swipesCount = 2
        CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 500,
            timestampMs = t0 + 400,
            learnedPageHeight = pageHeight
        )

        // Event 4: completes second page boundary (500px) -> total 3000px, reelsSwiped = 3, swipesCount = 3
        CountingEngine.processScrollEvent(
            packageName = instagramPkg,
            dX = 0,
            dY = 500,
            timestampMs = t0 + 600,
            learnedPageHeight = pageHeight
        )

        val metrics = CountingEngine.getBufferedMetrics()[instagramPkg]
        assertNotNull(metrics)
        assertEquals(3, metrics?.reelsSwiped)
        assertEquals(3, metrics?.swipesCount)
    }

    @Test
    fun testHourlyLocalBucketing_groupsByLocalHour() {
        val utcZone = TimeZone.getTimeZone("UTC")
        CountingEngine.setTimeZoneForTesting(utcZone)

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply { timeZone = utcZone }
        val dateStr = "2026-03-30"
        CountingEngine.setDateStringForTesting(dateStr)
        val pkg = "com.android.chrome"

        // Event 1 at 02:15:00 UTC -> Hour 2
        val tHour2_a = sdf.parse("$dateStr 02:15:00")!!.time
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 1000, timestampMs = tHour2_a)

        // Event 2 at 02:20:00 UTC -> Hour 2 (gap 5 minutes >= 400ms -> new swipe)
        val tHour2_b = sdf.parse("$dateStr 02:20:00")!!.time
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 500, timestampMs = tHour2_b)

        // Event 3 at 14:45:00 UTC -> Hour 14
        val tHour14 = sdf.parse("$dateStr 14:45:00")!!.time
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 2000, timestampMs = tHour14)

        val hourlyMetrics = CountingEngine.getBufferedHourlyMetrics()
        val keyHour2 = "${dateStr}_2_$pkg"
        val keyHour14 = "${dateStr}_14_$pkg"

        assertTrue(hourlyMetrics.containsKey(keyHour2))
        assertTrue(hourlyMetrics.containsKey(keyHour14))

        val hour2Entry = hourlyMetrics[keyHour2]
        val hour14Entry = hourlyMetrics[keyHour14]

        assertEquals(2, hour2Entry?.hour)
        assertEquals(2, hour2Entry?.swipesCount)

        assertEquals(14, hour14Entry?.hour)
        assertEquals(1, hour14Entry?.swipesCount)
    }

    @Test
    fun testMilestoneThresholdDetection_recordsReachTimestampOnCrossing() = runTest {
        CountingEngine.setCoroutineScope(this)
        val utcZone = TimeZone.getTimeZone("UTC")
        CountingEngine.setTimeZoneForTesting(utcZone)

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply { timeZone = utcZone }
        val dateStr = "2026-03-30"
        CountingEngine.setDateStringForTesting(dateStr)

        val t1 = sdf.parse("$dateStr 10:00:00")!!.time
        val t2 = sdf.parse("$dateStr 10:05:00")!!.time
        val t3 = sdf.parse("$dateStr 10:10:00")!!.time

        val pkg = "com.android.chrome"
        val ydpi = 160.0f

        // 1. Scroll 10000 pixels = 1.5875 meters (does not cross 12m City bus threshold)
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 10000, ydpi = ydpi, timestampMs = t1)

        var milestones = CountingEngine.getBufferedMilestones()
        assertEquals(0, milestones.size)

        // 2. Scroll enough pixels to reach ~15 meters (crossing 12m City Bus) at t2 = 10:05:00
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 70000, ydpi = ydpi, timestampMs = t2)

        milestones = CountingEngine.getBufferedMilestones()
        val busKey = "${dateStr}_city_bus"
        assertTrue(milestones.containsKey(busKey))
        assertEquals(t2, milestones[busKey]?.reachedTimestampMs)

        // 3. Scroll to reach > 100 meters (crossing Blue Whale 30m, Taj Mahal 73m, Statue of Liberty 93m) at t3 = 10:10:00
        CountingEngine.processScrollEvent(pkg, dX = 0, dY = 600000, ydpi = ydpi, timestampMs = t3)

        milestones = CountingEngine.getBufferedMilestones()
        assertTrue(milestones.containsKey("${dateStr}_blue_whale"))
        assertTrue(milestones.containsKey("${dateStr}_taj_mahal"))
        assertTrue(milestones.containsKey("${dateStr}_statue_of_liberty"))

        assertEquals(t3, milestones["${dateStr}_blue_whale"]?.reachedTimestampMs)
        assertEquals(t3, milestones["${dateStr}_taj_mahal"]?.reachedTimestampMs)
        assertEquals(t3, milestones["${dateStr}_statue_of_liberty"]?.reachedTimestampMs)

        // City bus timestamp should remain t2 (10:05:00) and not be overwritten
        assertEquals(t2, milestones[busKey]?.reachedTimestampMs)

        // Test flush sync persists to DAOs
        CountingEngine.flushSync(t3)
        assertEquals(4, fakeMilestoneDao.entities.size)
    }
}
