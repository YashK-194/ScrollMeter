# DESIGN SPEC: Telemetry Engine, Room DB Migration 1->2 & Landmark Tracking

## 1. System Architecture & Context
The **Scroll Meter** telemetry engine processes low-level Android `AccessibilityEvent` signals (`TYPE_VIEW_SCROLLED`, `TYPE_WINDOW_STATE_CHANGED`) into structured on-device analytics. 

```
+------------------------------------+
|    Accessibility Event Stream      |
|  (TYPE_VIEW_SCROLLED / WINDOW)     |
+-----------------+------------------+
                  |
                  v
+-----------------+------------------+
|          CountingEngine            |
|  - Inter-event gap (<400ms burst)  |
|  - Snap feed (1 page = 1 swipe)   |
|  - Local hour extraction (0..23)   |
|  - Landmark threshold detector     |
+-----------------+------------------+
                  |
     +------------+------------+
     |            |            |
     v            v            v
+----+----+  +----+----+  +----+----+
| Daily   |  | Hourly  |  |Milestone|
| Scroll  |  | Scroll  |  | Reached |
| Entity  |  | Entity  |  | Entity  |
+---------+  +---------+  +---------+
```

---

## 2. Room Database Schema Version 2

### 2.1 Schema Definition & Data Models

#### `DailyAppScrollEntity` (`daily_app_scroll`)
- `id`: `String` (PRIMARY KEY, e.g. `"2026-03-30_com.android.chrome"`)
- `dateString`: `String` (Indexed query target, `"yyyy-MM-dd"`)
- `packageName`: `String`
- `appName`: `String`
- `scrollDistanceMeters`: `Double`
- `scrollPixels`: `Long`
- `reelsSwiped`: `Int`
- `eventCount`: `Long`
- `lastUpdatedMs`: `Long`
- `swipesCount`: `Int` (*NEW in v2, default 0*)

#### `HourlyScrollEntity` (`hourly_scroll`)
- `id`: `String` (PRIMARY KEY, e.g. `"2026-03-30_14_com.android.chrome"`)
- `dateString`: `String` (`"yyyy-MM-dd"`)
- `hour`: `Int` (0..23 local hour)
- `packageName`: `String`
- `distanceMeters`: `Double`
- `swipesCount`: `Int`

#### `MilestoneReachedEntity` (`milestone_reached`)
- `id`: `String` (PRIMARY KEY, e.g. `"2026-03-30_taj_mahal"`)
- `dateString`: `String` (`"yyyy-MM-dd"`)
- `milestoneId`: `String` (e.g. `"city_bus"`, `"taj_mahal"`, `"burj_khalifa"`)
- `reachedTimestampMs`: `Long`

---

## 3. Database Migration Strategy (Migration 1 -> 2)

### 3.1 SQL Migration Statements
```sql
-- 1. Add swipesCount column to existing daily_app_scroll table
ALTER TABLE `daily_app_scroll` ADD COLUMN `swipesCount` INTEGER NOT NULL DEFAULT 0;

-- 2. Create hourly_scroll table for 24-hour local bucketing
CREATE TABLE IF NOT EXISTS `hourly_scroll` (
    `id` TEXT NOT NULL,
    `dateString` TEXT NOT NULL,
    `hour` INTEGER NOT NULL,
    `packageName` TEXT NOT NULL,
    `distanceMeters` REAL NOT NULL,
    `swipesCount` INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

-- 3. Create milestone_reached table for landmark reach timestamps
CREATE TABLE IF NOT EXISTS `milestone_reached` (
    `id` TEXT NOT NULL,
    `dateString` TEXT NOT NULL,
    `milestoneId` TEXT NOT NULL,
    `reachedTimestampMs` INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);
```

---

## 4. Telemetry & Calculation Algorithms

### 4.1 Swipe Gesture Detection

#### A. Continuous Scroll Apps (Browsers, Standard Feeds)
- **Mechanism**: Inter-event arrival gap threshold of **400 ms**.
- **Algorithm**:
  ```kotlin
  val timeGap = timestampMs - lastEventTimestampMap[packageName]
  if (timeGap >= 400L || lastEventTimestampMap[packageName] == null) {
      swipesCount += 1 // Start of new physical swipe gesture
  }
  lastEventTimestampMap[packageName] = timestampMs
  ```

#### B. Snap Feeds (Instagram Reels)
- **Mechanism**: Page-boundary threshold crossings.
- **Algorithm**:
  ```kotlin
  val newReelsSwiped = (reelsPixels / learnedPageHeight).toInt()
  val deltaPages = newReelsSwiped - oldReelsSwiped
  if (deltaPages > 0) {
      swipesCount += deltaPages
      reelsSwiped = newReelsSwiped
  }
  ```

### 4.2 Local Hourly Bucketing (0..23)
- Hour extracted using local device timezone:
  ```kotlin
  val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMs }
  val hour = calendar.get(Calendar.HOUR_OF_DAY) // 0..23
  ```
- Hourly entities upserted with composite key `${dateString}_${hour}_${packageName}`.

### 4.3 Landmark Threshold Engine
12 milestones monitored for threshold crossing on total daily distance:
1. `city_bus` (12 m)
2. `blue_whale` (30 m)
3. `taj_mahal` (73 m)
4. `statue_of_liberty` (93 m)
5. `great_pyramid` (139 m)
6. `eiffel_tower` (330 m)
7. `empire_state_building` (443 m)
8. `burj_khalifa` (828 m)
9. `golden_gate_bridge` (2,700 m / 2.7 km)
10. `mount_everest` (8,800 m / 8.8 km)
11. `marathon` (42,000 m / 42 km)
12. `iss_orbit` (400,000 m / 400 km)

Upon total distance crossing a landmark threshold for `currentDateString`, a `MilestoneReachedEntity` entry is generated with `reachedTimestampMs = timestampMs`.

---

## 5. DAOs & Interfaces

### 5.1 `HourlyScrollDao`
```kotlin
@Dao
interface HourlyScrollDao {
    @Upsert suspend fun upsertHourlyScroll(entity: HourlyScrollEntity)
    @Upsert suspend fun upsertHourlyScrolls(entities: List<HourlyScrollEntity>)
    @Query("SELECT * FROM hourly_scroll WHERE dateString = :dateString")
    fun getHourlyScrollsForDate(dateString: String): Flow<List<HourlyScrollEntity>>
    @Query("SELECT * FROM hourly_scroll WHERE dateString = :dateString")
    suspend fun getHourlyScrollsListForDate(dateString: String): List<HourlyScrollEntity>
    @Query("DELETE FROM hourly_scroll WHERE dateString = :dateString")
    suspend fun deleteHourlyScrollsForDate(dateString: String)
    @Query("DELETE FROM hourly_scroll")
    suspend fun deleteAllHourlyScrolls()
}
```

### 5.2 `MilestoneReachedDao`
```kotlin
@Dao
interface MilestoneReachedDao {
    @Upsert suspend fun upsertMilestoneReached(entity: MilestoneReachedEntity)
    @Upsert suspend fun upsertMilestoneReachedList(entities: List<MilestoneReachedEntity>)
    @Query("SELECT * FROM milestone_reached WHERE dateString = :dateString")
    fun getMilestonesReachedForDate(dateString: String): Flow<List<MilestoneReachedEntity>>
    @Query("SELECT * FROM milestone_reached WHERE dateString = :dateString")
    suspend fun getMilestonesReachedListForDate(dateString: String): List<MilestoneReachedEntity>
    @Query("DELETE FROM milestone_reached WHERE dateString = :dateString")
    suspend fun deleteMilestonesForDate(dateString: String)
    @Query("DELETE FROM milestone_reached")
    suspend fun deleteAllMilestones()
}
```

---

## 6. Verification & Test Plan
- **`MigrationTest.kt`**: Verify schema migration from version 1 to version 2 using in-memory Room database, verifying `swipesCount` column addition and creation of `hourly_scroll` and `milestone_reached` tables.
- **`CountingEngineSwipeAndHourlyTest.kt`**:
  - Test swipe burst grouping: events separated by <400ms counted as 1 swipe; gap >= 400ms increments swipe count.
  - Test Reels page swipe: 1 page change = 1 swipe.
  - Test hourly local bucketing: verify events land in correct 0..23 hour bucket.
  - Test milestone threshold crossing: verify `reachedTimestampMs` recorded accurately upon crossing each landmark threshold.
