package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CheckInEntry
import com.example.data.DailyLogEntry
import com.example.data.DateUtils
import com.example.data.GummyPackSize
import com.example.data.HairFallLevel
import com.example.data.JourneyCalculations
import com.example.data.JourneyData
import com.example.data.JourneyProfile
import com.example.data.LocalJourneyRepository
import com.example.data.ProductCatalog
import com.example.data.ProductSelection
import com.example.data.ProgressStatus
import com.example.data.ReactionEntry
import com.example.data.ReactionType
import com.example.data.RefillComparisonRow
import com.example.data.SerumSize
import com.example.data.SupplySummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class JourneyUiState(
    val data: JourneyData = JourneyData(),
    val isEditingSetup: Boolean = false,
    val todayIso: String = DateUtils.todayIso(),
    val todayDayNumber: Int = 1,
    val currentPhase: ProductCatalog.PhaseInfo = ProductCatalog.phases.first(),
    val streakDays: Int = 0,
    val completedDaysCount: Int = 0,
    val supplySummary: SupplySummary? = null,
    val progressStatus: ProgressStatus = ProgressStatus.TOO_EARLY,
    val gummyRefillOptions: List<RefillComparisonRow> = JourneyCalculations.buildGummyRefillOptions(),
    val serumBottlesFor90Days: Pair<Int, Int> = 4 to 3,
    val nextCheckInDueInDays: Int = 14,
    val firstPhotoBitmap: Bitmap? = null,
    val latestPhotoBitmap: Bitmap? = null,
    val firstPhotoCheckIn: CheckInEntry? = null,
    val latestPhotoCheckIn: CheckInEntry? = null,
    val storageFallbackActive: Boolean = false,
    val statusBannerMessage: String? = null,
)

class JourneyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalJourneyRepository(application)

    private val _uiState = MutableStateFlow(JourneyUiState())
    val uiState: StateFlow<JourneyUiState> = _uiState.asStateFlow()

    init {
        val loaded = repository.loadJourneyData()
        publishState(loaded, isEditing = false)
    }

    fun completeOnboarding(profile: JourneyProfile) {
        val updated = _uiState.value.data.copy(
            profile = profile,
            isDemo = false,
        )
        repository.saveJourneyData(updated)
        publishState(updated, isEditing = false, banner = "Your 90-day timeline is ready.")
    }

    fun openSetupEditor() {
        _uiState.update { it.copy(isEditingSetup = true) }
    }

    fun cancelSetupEditor() {
        if (_uiState.value.data.profile != null) {
            _uiState.update { it.copy(isEditingSetup = false) }
        }
    }

    fun toggleSerumMorning() {
        updateTodayLog { it.copy(serumMorning = !it.serumMorning) }
    }

    fun toggleSerumNight() {
        updateTodayLog { it.copy(serumNight = !it.serumNight) }
    }

    fun toggleGummyAfterMeal() {
        updateTodayLog { it.copy(gummyAfterMeal = !it.gummyAfterMeal) }
    }

    fun adjustSerumEstimatedDays(newDays: Int) {
        val profile = _uiState.value.data.profile ?: return
        val clamped = newDays.coerceIn(10, 120)
        val updated = _uiState.value.data.copy(
            profile = profile.copy(serumEstimatedDays = clamped),
        )
        repository.saveJourneyData(updated)
        publishState(updated)
    }

    fun addCheckIn(hairFall: HairFallLevel, note: String, photoUri: Uri?) {
        viewModelScope.launch {
            val photoKey = if (photoUri != null) {
                repository.saveShrunkPhoto(photoUri)
            } else {
                null
            }
            val entry = CheckInEntry(
                id = UUID.randomUUID().toString(),
                dateIso = DateUtils.todayIso(),
                hairFall = hairFall,
                note = note.trim(),
                photoKey = photoKey,
            )
            val current = _uiState.value.data
            val updated = current.copy(
                checkIns = (current.checkIns + entry).sortedBy { it.dateIso },
            )
            repository.saveJourneyData(updated)
            val msg = if (photoUri != null && photoKey == null) {
                "Check-in saved, though that photo couldn't be read."
            } else {
                "Check-in saved on your device."
            }
            publishState(updated, banner = msg)
        }
    }

    fun addReaction(type: ReactionType, note: String) {
        val entry = ReactionEntry(
            id = UUID.randomUUID().toString(),
            dateIso = DateUtils.todayIso(),
            type = type,
            note = note.trim(),
        )
        val current = _uiState.value.data
        val updated = current.copy(
            reactions = listOf(entry) + current.reactions,
        )
        repository.saveJourneyData(updated)
        publishState(updated, banner = "Observation logged. Review the guidance below.")
    }

    /**
     * Populates a realistic anonymous demo journey showing:
     * - Serum Roll-On (25 mL, 28-day estimate) running out before day 90
     * - Day 39 of 90 (in "Early signs window")
     * - Consistent streak with realistic earlier logs
     * - Two check-ins showing improvement from High to Medium
     * - One logged mild itching reaction
     */
    fun loadDemoData() {
        val startIso = DateUtils.offsetFromTodayIso(-38) // Today = Day 39
        val profile = JourneyProfile(
            product = ProductSelection.SERUM,
            serumConcern = ProductCatalog.serumConcerns[1], // Hair fall + hair thinning
            gummyConcern = ProductCatalog.gummyConcerns[0],
            serumSize = SerumSize.ML_25,
            serumEstimatedDays = 28,
            gummyPack = GummyPackSize.PACK_30,
            startDateIso = startIso,
        )

        val logs = mutableMapOf<String, DailyLogEntry>()
        for (offset in 0..37) {
            val dayIso = DateUtils.addDaysIso(startIso, offset)
            // Keep an active 9-day streak leading up to yesterday, with a few realistic misses earlier
            val missedEarlier = offset in setOf(4, 11, 19, 28)
            logs[dayIso] = if (missedEarlier) {
                DailyLogEntry(dateIso = dayIso, serumMorning = true, serumNight = false)
            } else {
                DailyLogEntry(dateIso = dayIso, serumMorning = true, serumNight = true)
            }
        }
        // Today has morning done, night pending so reviewer can tap it!
        val todayIso = DateUtils.todayIso()
        logs[todayIso] = DailyLogEntry(dateIso = todayIso, serumMorning = true, serumNight = false)

        val checkIns = listOf(
            CheckInEntry(
                id = "demo_ci_1",
                dateIso = DateUtils.addDaysIso(startIso, 13), // Day 14
                hairFall = HairFallLevel.HIGH,
                note = "Noticed plenty of strands while combing after wash.",
                photoKey = null,
            ),
            CheckInEntry(
                id = "demo_ci_2",
                dateIso = DateUtils.addDaysIso(startIso, 27), // Day 28
                hairFall = HairFallLevel.MEDIUM,
                note = "Bottle is almost empty. Shedding feels slightly calmer than week 2.",
                photoKey = null,
            ),
        )

        val reactions = listOf(
            ReactionEntry(
                id = "demo_rx_1",
                dateIso = DateUtils.addDaysIso(startIso, 9), // Day 10
                type = ReactionType.ITCHING,
                note = "Mild tingling/itching near crown on days 8–10, settled after a few days.",
            ),
        )

        val demoData = JourneyData(
            profile = profile,
            dailyLogs = logs,
            checkIns = checkIns,
            reactions = reactions,
            isDemo = true,
        )
        repository.saveJourneyData(demoData)
        publishState(demoData, isEditing = false, banner = "Demo journey loaded (no personal info).")
    }

    fun resetAllData() {
        repository.clearAllData()
        publishState(JourneyData(), isEditing = false, banner = "All local data cleared.")
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun updateTodayLog(transform: (DailyLogEntry) -> DailyLogEntry) {
        val todayIso = DateUtils.todayIso()
        val current = _uiState.value.data
        val existing = current.dailyLogs[todayIso] ?: DailyLogEntry(dateIso = todayIso)
        val updatedEntry = transform(existing)
        val updatedLogs = current.dailyLogs.toMutableMap().apply {
            this[todayIso] = updatedEntry
        }
        val updatedData = current.copy(dailyLogs = updatedLogs)
        repository.saveJourneyData(updatedData)
        publishState(updatedData)
    }

    private fun publishState(
        data: JourneyData,
        isEditing: Boolean = _uiState.value.isEditingSetup,
        banner: String? = null,
    ) {
        val todayIso = DateUtils.todayIso()
        val profile = data.profile

        if (profile == null) {
            _uiState.value = JourneyUiState(
                data = data,
                isEditingSetup = false,
                todayIso = todayIso,
                storageFallbackActive = !repository.storageAvailable,
                statusBannerMessage = banner,
            )
            return
        }

        val todayDay = DateUtils.journeyDayNumber(profile.startDateIso, todayIso)
        val currentPhase = ProductCatalog.phaseForDay(todayDay.coerceAtLeast(1))
        val streak = JourneyCalculations.calculateStreak(profile, data.dailyLogs)
        val completedDays = JourneyCalculations.calculateCompletedDaysCount(profile, data.dailyLogs)
        val supply = JourneyCalculations.calculateSupply(profile, todayDay)
        val sortedCheckIns = data.checkIns.sortedBy { it.dateIso }
        val progress = JourneyCalculations.calculateProgressStatus(sortedCheckIns)
        val serumBottles = JourneyCalculations.calculateSerumBottlesFor90Days(profile.serumEstimatedDays)

        val nextDue = if (todayDay < 1) {
            14 + (1 - todayDay)
        } else if (sortedCheckIns.isEmpty()) {
            (14 - todayDay).coerceAtLeast(0)
        } else {
            val daysSinceLast = DateUtils.daysBetween(sortedCheckIns.last().dateIso, todayIso)
            (14 - daysSinceLast).coerceAtLeast(0)
        }

        val photoCheckIns = sortedCheckIns.filter { it.photoKey != null }
        val firstPhotoCi = photoCheckIns.firstOrNull()
        val latestPhotoCi = if (photoCheckIns.size >= 2) photoCheckIns.lastOrNull() else null

        _uiState.value = JourneyUiState(
            data = data.copy(checkIns = sortedCheckIns),
            isEditingSetup = isEditing,
            todayIso = todayIso,
            todayDayNumber = todayDay,
            currentPhase = currentPhase,
            streakDays = streak,
            completedDaysCount = completedDays,
            supplySummary = supply,
            progressStatus = progress,
            serumBottlesFor90Days = serumBottles,
            nextCheckInDueInDays = nextDue,
            firstPhotoCheckIn = firstPhotoCi,
            latestPhotoCheckIn = latestPhotoCi,
            storageFallbackActive = !repository.storageAvailable,
            statusBannerMessage = banner,
        )

        // Load shrunk local bitmaps asynchronously if present
        if (firstPhotoCi?.photoKey != null || latestPhotoCi?.photoKey != null) {
            viewModelScope.launch {
                val firstBmp = firstPhotoCi?.photoKey?.let { repository.loadPhotoBitmap(it) }
                val latestBmp = latestPhotoCi?.photoKey?.let { repository.loadPhotoBitmap(it) }
                _uiState.update { state ->
                    state.copy(
                        firstPhotoBitmap = firstBmp,
                        latestPhotoBitmap = latestBmp,
                    )
                }
            }
        }
    }
}
