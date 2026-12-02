package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

enum class ProductSelection(val label: String, val shortLabel: String) {
    SERUM("Hair Growth Serum Roll-On", "Serum Roll-On"),
    GUMMIES("Biotin Hair Gummies", "Biotin Gummies"),
    BOTH("Serum Roll-On + Biotin Gummies", "Both products");

    val usesSerum: Boolean get() = this == SERUM || this == BOTH
    val usesGummies: Boolean get() = this == GUMMIES || this == BOTH
}

enum class SerumSize(val ml: Int, val defaultEstimatedDays: Int, val label: String) {
    ML_25(25, 28, "25 mL (≈ 28 days est.)"),
    ML_50(50, 56, "50 mL (≈ 56 days est.)"),
}

enum class GummyPackSize(val count: Int) {
    PACK_30(30),
    PACK_60(60),
    PACK_90(90),
    PACK_120(120);

    val label: String get() = "$count gummies ($count days)"
}

enum class HairFallLevel(val label: String, val score: Int) {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3),
}

enum class ReactionType(val label: String) {
    ITCHING("Itching"),
    DRY_SCALP("Dry scalp"),
    ACNE("Acne"),
    MORE_HAIR_FALL("More hair fall"),
}

enum class ProgressStatus(val label: String, val detail: String) {
    TOO_EARLY(
        "Too early to tell",
        "Log at least two check-ins across your routine to see a personal trend from your own notes.",
    ),
    IMPROVING(
        "Improving",
        "Your recent check-in notes lower hair loss when combing or washing compared to your earlier log.",
    ),
    STEADY(
        "Steady",
        "Your logged hair loss has stayed roughly the same across recent check-ins.",
    ),
    HIGHER_LATELY(
        "Higher lately",
        "Your latest check-in logged more shedding than earlier. Keep tracking — season, stress, and illness can shift hair fall.",
    ),
}

data class DailyLogEntry(
    val dateIso: String,
    val serumMorning: Boolean = false,
    val serumNight: Boolean = false,
    val gummyAfterMeal: Boolean = false,
) {
    fun isCompleteFor(product: ProductSelection): Boolean = when (product) {
        ProductSelection.SERUM -> serumMorning && serumNight
        ProductSelection.GUMMIES -> gummyAfterMeal
        ProductSelection.BOTH -> serumMorning && serumNight && gummyAfterMeal
    }
}

data class CheckInEntry(
    val id: String,
    val dateIso: String,
    val hairFall: HairFallLevel,
    val note: String = "",
    val photoKey: String? = null,
)

data class ReactionEntry(
    val id: String,
    val dateIso: String,
    val type: ReactionType,
    val note: String = "",
)

data class JourneyProfile(
    val product: ProductSelection = ProductSelection.SERUM,
    val serumConcern: String = ProductCatalog.serumConcerns.first(),
    val gummyConcern: String = ProductCatalog.gummyConcerns.first(),
    val serumSize: SerumSize = SerumSize.ML_25,
    val serumEstimatedDays: Int = SerumSize.ML_25.defaultEstimatedDays,
    val gummyPack: GummyPackSize = GummyPackSize.PACK_30,
    val startDateIso: String = DateUtils.todayIso(),
)

data class JourneyData(
    val profile: JourneyProfile? = null,
    val dailyLogs: Map<String, DailyLogEntry> = emptyMap(),
    val checkIns: List<CheckInEntry> = emptyList(),
    val reactions: List<ReactionEntry> = emptyList(),
    val isDemo: Boolean = false,
)

data class SupplySummary(
    val primaryEndDay: Int,
    val serumEndDay: Int?,
    val gummyEndDay: Int?,
    val daysLeftFromToday: Int,
    val endsBeforeNinety: Boolean,
    val warningMessage: String?,
    val statusLine: String,
)

data class RefillComparisonRow(
    val title: String,
    val detail: String,
    val highlight: String?,
    val isBestValue: Boolean = false,
)

/**
 * API-24 safe calendar date utilities using yyyy-MM-dd ISO strings.
 */
object DateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }

    private val displayFormat: SimpleDateFormat
        get() = SimpleDateFormat("d MMM yyyy", Locale.getDefault())

    private val shortDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("d MMM", Locale.getDefault())

    fun todayIso(): String = calendarToIso(todayCalendar())

    fun todayCalendar(): Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun offsetFromTodayIso(daysDelta: Int): String {
        val cal = todayCalendar()
        cal.add(Calendar.DAY_OF_YEAR, daysDelta)
        return calendarToIso(cal)
    }

    fun parseIsoToCalendar(iso: String): Calendar {
        val cal = todayCalendar()
        return try {
            val parsed = isoFormat.parse(iso)
            if (parsed != null) {
                cal.time = parsed
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
            }
            cal
        } catch (_: Exception) {
            cal
        }
    }

    fun calendarToIso(cal: Calendar): String = isoFormat.format(cal.time)

    fun epochMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return calendarToIso(cal)
    }

    fun isoToEpochMillis(iso: String): Long = parseIsoToCalendar(iso).timeInMillis

    fun daysBetween(startIso: String, endIso: String): Int {
        val start = parseIsoToCalendar(startIso).timeInMillis
        val end = parseIsoToCalendar(endIso).timeInMillis
        return TimeUnit.MILLISECONDS.toDays(end - start).toInt()
    }

    /**
     * Day 1 is the start date itself.
     * Returns <= 0 when startDate is in the future (e.g. 0 means starts tomorrow, -2 means starts in 3 days).
     */
    fun journeyDayNumber(startIso: String, targetIso: String = todayIso()): Int {
        return daysBetween(startIso, targetIso) + 1
    }

    fun formatDisplay(iso: String): String {
        return try {
            displayFormat.format(parseIsoToCalendar(iso).time)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatShort(iso: String): String {
        return try {
            shortDisplayFormat.format(parseIsoToCalendar(iso).time)
        } catch (_: Exception) {
            iso
        }
    }

    fun addDaysIso(startIso: String, days: Int): String {
        val cal = parseIsoToCalendar(startIso)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return calendarToIso(cal)
    }
}

object JourneyCalculations {
    fun calculateStreak(profile: JourneyProfile, logs: Map<String, DailyLogEntry>): Int {
        val todayIso = DateUtils.todayIso()
        val todayDay = DateUtils.journeyDayNumber(profile.startDateIso, todayIso)
        if (todayDay < 1) return 0

        var streak = 0
        var checkIso = todayIso
        // If today isn't complete yet, allow counting consecutive days ending yesterday.
        val todayEntry = logs[todayIso]
        if (todayEntry == null || !todayEntry.isCompleteFor(profile.product)) {
            checkIso = DateUtils.offsetFromTodayIso(-1)
        }

        while (DateUtils.journeyDayNumber(profile.startDateIso, checkIso) >= 1) {
            val entry = logs[checkIso]
            if (entry != null && entry.isCompleteFor(profile.product)) {
                streak++
                val cal = DateUtils.parseIsoToCalendar(checkIso)
                cal.add(Calendar.DAY_OF_YEAR, -1)
                checkIso = DateUtils.calendarToIso(cal)
            } else {
                break
            }
        }
        return streak
    }

    fun calculateCompletedDaysCount(profile: JourneyProfile, logs: Map<String, DailyLogEntry>): Int {
        return logs.values.count { entry ->
            DateUtils.journeyDayNumber(profile.startDateIso, entry.dateIso) >= 1 &&
                entry.isCompleteFor(profile.product)
        }
    }

    fun calculateSupply(profile: JourneyProfile, todayDay: Int): SupplySummary {
        val serumDays = if (profile.product.usesSerum) profile.serumEstimatedDays.coerceIn(7, 120) else null
        val gummyDays = if (profile.product.usesGummies) profile.gummyPack.count else null

        val primaryEnd = when (profile.product) {
            ProductSelection.SERUM -> serumDays!!
            ProductSelection.GUMMIES -> gummyDays!!
            ProductSelection.BOTH -> minOf(serumDays!!, gummyDays!!)
        }

        val effectiveDay = todayDay.coerceAtLeast(1)
        val daysLeft = if (todayDay < 1) {
            primaryEnd
        } else {
            (primaryEnd - effectiveDay + 1).coerceAtLeast(0)
        }

        val endsBeforeNinety = primaryEnd < 90
        val warningMessage = when {
            !endsBeforeNinety -> null
            profile.product == ProductSelection.SERUM ->
                "Your serum estimate ends on day $primaryEnd, but the product page recommends a 3 month routine."
            profile.product == ProductSelection.GUMMIES ->
                "Your ${profile.gummyPack.count}-gummy pack ends on day $primaryEnd, but the product page recommends a 3 month routine."
            else -> {
                val earliest = if ((serumDays ?: 999) <= (gummyDays ?: 999)) {
                    "serum estimate (day $serumDays)"
                } else {
                    "gummy pack (day $gummyDays)"
                }
                "Your $earliest ends before day 90, while the product page recommends a 3 month routine."
            }
        }

        val statusLine = when {
            todayDay < 1 -> "$primaryEnd days of supply ready for your start date"
            daysLeft == 0 -> "Pack estimated to have finished on day $primaryEnd"
            else -> "$daysLeft of $primaryEnd supply days left (ends day $primaryEnd)"
        }

        return SupplySummary(
            primaryEndDay = primaryEnd,
            serumEndDay = serumDays,
            gummyEndDay = gummyDays,
            daysLeftFromToday = daysLeft,
            endsBeforeNinety = endsBeforeNinety,
            warningMessage = warningMessage,
            statusLine = statusLine,
        )
    }

    fun calculateProgressStatus(checkIns: List<CheckInEntry>): ProgressStatus {
        if (checkIns.size < 2) return ProgressStatus.TOO_EARLY
        val sorted = checkIns.sortedBy { it.dateIso }
        val first = sorted.first()
        val latest = sorted.last()
        val spanDays = DateUtils.daysBetween(first.dateIso, latest.dateIso)
        if (spanDays < 7 && sorted.size < 2) return ProgressStatus.TOO_EARLY

        return when {
            latest.hairFall.score < first.hairFall.score -> ProgressStatus.IMPROVING
            latest.hairFall.score > first.hairFall.score -> ProgressStatus.HIGHER_LATELY
            else -> ProgressStatus.STEADY
        }
    }

    fun buildGummyRefillOptions(): List<RefillComparisonRow> {
        // Compare covering 90 days across listed per-piece prices (30@17, 60@14, 90@13, 120@12)
        val threeBy30PerPieceCost = 90 * 17 // 1,530
        val threeBy30PackCost = 3 * 499 // 1,497 (using listed ₹499 for 30-pack)
        val sixtyPlusThirtyCost = (60 * 14) + 499 // 840 + 499 = 1,339 (or 840+510=1,350)
        val ninetyPackCost = 90 * 13 // 1,170
        val oneTwentyPackTotal = 120 * 12 // 1,440 for 120 days (₹1,080 for 90 days)

        val savingsVs30PerPiece = threeBy30PerPieceCost - ninetyPackCost // 360
        val savingsVs30Pack = threeBy30PackCost - ninetyPackCost // 327

        return listOf(
            RefillComparisonRow(
                title = "3 × 30-gummy packs (90 days)",
                detail = "₹17/gummy (₹499 listed per 30-pack) · ≈ ₹$threeBy30PackCost–₹$threeBy30PerPieceCost",
                highlight = null,
            ),
            RefillComparisonRow(
                title = "1 × 60 + 1 × 30-gummy pack (90 days)",
                detail = "60 at ₹14/gummy + 30 at ₹499 · ≈ ₹$sixtyPlusThirtyCost",
                highlight = "Saves ~₹${threeBy30PackCost - sixtyPlusThirtyCost} vs three 30-packs",
            ),
            RefillComparisonRow(
                title = "1 × 90-gummy pack (90 days)",
                detail = "₹13/gummy · ≈ ₹$ninetyPackCost for 90 days",
                highlight = "Saves ~₹$savingsVs30Pack–₹$savingsVs30PerPiece vs three 30-packs",
                isBestValue = true,
            ),
            RefillComparisonRow(
                title = "1 × 120-gummy pack (120 days)",
                detail = "₹12/gummy · ≈ ₹$oneTwentyPackTotal (covers 90 days + 30 extra days)",
                highlight = "Lowest per-gummy rate (₹12/piece)",
            ),
        )
    }

    fun calculateSerumBottlesFor90Days(estimatedDaysPerBottle: Int): Pair<Int, Int> {
        val safeDays = estimatedDaysPerBottle.coerceIn(7, 120)
        val totalBottles = ceil(90.0 / safeDays).toInt().coerceAtLeast(1)
        val additionalBottles = (totalBottles - 1).coerceAtLeast(0)
        return totalBottles to additionalBottles
    }
}
