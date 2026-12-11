package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.floor

enum class SkyPhase(val label: String) {
    BRAHMA_MUHURTA("Brahma Muhurta Dawn"),
    DAYTIME("Radiant Day"),
    TWILIGHT("Golden Twilight"),
    STARRY_NIGHT("Cosmic Starry Night")
}

data class LunarHint(
    val lunarDay: Int,
    val title: String,
    val subtitle: String,
    val isFastingWindowToday: Boolean
)

object SadhanaClock {
    // Synodic month length in days & known astronomical New Moon reference (2000-01-06 18:14 UTC)
    private const val SYNODIC_MONTH_DAYS = 29.530588853
    private const val KNOWN_NEW_MOON_EPOCH_MILLIS = 947182440000L // 2000-01-06T18:14:00Z
    private const val MILLIS_PER_DAY = 86_400_000L

    private fun sadhanaCalendar(nowMillis: Long = System.currentTimeMillis()): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            // Shift back 4 hours so day rollover occurs at 4:00 AM local time (Brahma Muhurta)
            add(Calendar.HOUR_OF_DAY, -4)
        }
    }

    /**
     * Logical Sadhana day key in YYYY-MM-DD format, rolling over at 4:00 AM local time.
     */
    fun currentSadhanaDayKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = sadhanaCalendar(nowMillis)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = cal.timeZone
        return fmt.format(cal.time)
    }

    /**
     * ISO Monday-Sunday week key (e.g., "2026-W50") so Weekly Dharmacakra never breaks daily streaks mid-week.
     */
    fun currentIsoWeekKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = sadhanaCalendar(nowMillis).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val month = cal.get(Calendar.MONTH)
        var weekYear = cal.get(Calendar.YEAR)
        if (month == Calendar.JANUARY && week >= 52) {
            weekYear -= 1
        } else if (month == Calendar.DECEMBER && week == 1) {
            weekYear += 1
        }
        return "%04d-W%02d".format(Locale.US, weekYear, week)
    }

    fun daysBetweenDayKeys(previousDayKey: String, currentDayKey: String): Long {
        if (previousDayKey == currentDayKey) return 0L
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
            val prev = fmt.parse(previousDayKey)?.time ?: return 0L
            val curr = fmt.parse(currentDayKey)?.time ?: return 0L
            ((curr - prev) / MILLIS_PER_DAY).coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun currentSkyPhase(nowMillis: Long = System.currentTimeMillis()): SkyPhase {
        val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..6 -> SkyPhase.BRAHMA_MUHURTA
            in 7..16 -> SkyPhase.DAYTIME
            in 17..19 -> SkyPhase.TWILIGHT
            else -> SkyPhase.STARRY_NIGHT
        }
    }

    /**
     * Approximate lunar day (1..30) and Ekadashi (days 11 & 26) / optional Purnima (15) & Amavasya (30) hint.
     */
    fun computeLunarHint(
        nowMillis: Long = System.currentTimeMillis(),
        includePurnimaAmavasya: Boolean = false
    ): LunarHint {
        val cal = sadhanaCalendar(nowMillis)
        val utcNoon = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val daysSinceRef = (utcNoon.timeInMillis - KNOWN_NEW_MOON_EPOCH_MILLIS).toDouble() / MILLIS_PER_DAY
        val phaseDays = ((daysSinceRef % SYNODIC_MONTH_DAYS) + SYNODIC_MONTH_DAYS) % SYNODIC_MONTH_DAYS
        val lunarDay = (floor(phaseDays).toInt() + 1).coerceIn(1, 30)

        val targetDays = buildList {
            add(11 to "Shukla Ekadashi")
            add(26 to "Krishna Ekadashi")
            if (includePurnimaAmavasya) {
                add(15 to "Purnima (Full Moon)")
                add(30 to "Amavasya (New Moon)")
            }
        }

        val todayMatch = targetDays.firstOrNull { it.first == lunarDay }
        if (todayMatch != null) {
            return LunarHint(
                lunarDay = lunarDay,
                title = "Approx. ${todayMatch.second} Today",
                subtitle = "Lunar day $lunarDay/30 — great day to enable Upavasa Mode. Local sunrise tithi may vary ±1 day.",
                isFastingWindowToday = true
            )
        }

        val nextTarget = targetDays.minByOrNull { (day, _) ->
            val diff = day - lunarDay
            if (diff > 0) diff else diff + 30
        } ?: (11 to "Ekadashi")

        val daysUntil = run {
            val raw = nextTarget.first - phaseDays
            val adjusted = if (raw > 0.0) raw else raw + SYNODIC_MONTH_DAYS
            ceil(adjusted).toInt().coerceAtLeast(1)
        }

        return LunarHint(
            lunarDay = lunarDay,
            title = "Next approx. ${nextTarget.second} in $daysUntil ${if (daysUntil == 1) "day" else "days"}",
            subtitle = "Approx. lunar day $lunarDay/30 (exact local sunrise tithi may vary ±1 day).",
            isFastingWindowToday = false
        )
    }
}
