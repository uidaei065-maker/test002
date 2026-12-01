package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DailyRecordRepository
import com.example.data.DateProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MedicationSlot {
    MORNING,
    LUNCH,
    DINNER,
}

sealed interface DailyCareUiState {
    data object Loading : DailyCareUiState

    data class Ready(
        val dateKey: String,
        val formattedDate: String,
        val morningTaken: Boolean,
        val lunchTaken: Boolean,
        val dinnerTaken: Boolean,
        val waterCups: Int,
    ) : DailyCareUiState {
        val medicationsDoneCount: Int
            get() = listOf(morningTaken, lunchTaken, dinnerTaken).count { it }

        val totalMedications: Int
            get() = 3

        val isAllMedicationsDone: Boolean
            get() = morningTaken && lunchTaken && dinnerTaken
    }
}

class DailyCareViewModel(
    private val repository: DailyRecordRepository,
    private val dateProvider: DateProvider,
) : ViewModel() {

    private val activeDateKey = MutableStateFlow(dateProvider.todayKey())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DailyCareUiState> = activeDateKey
        .flatMapLatest { dateKey ->
            repository.observeRecord(dateKey).map { record ->
                DailyCareUiState.Ready(
                    dateKey = record.dateKey,
                    formattedDate = dateProvider.formatDisplayDate(),
                    morningTaken = record.morningTaken,
                    lunchTaken = record.lunchTaken,
                    dinnerTaken = record.dinnerTaken,
                    waterCups = record.waterCups,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DailyCareUiState.Loading,
        )

    fun refreshDateIfNeeded() {
        val latestDateKey = dateProvider.todayKey()
        if (activeDateKey.value != latestDateKey) {
            activeDateKey.value = latestDateKey
        }
    }

    fun onToggleMedication(slot: MedicationSlot) {
        val dateKey = activeDateKey.value
        viewModelScope.launch {
            when (slot) {
                MedicationSlot.MORNING -> repository.toggleMorning(dateKey)
                MedicationSlot.LUNCH -> repository.toggleLunch(dateKey)
                MedicationSlot.DINNER -> repository.toggleDinner(dateKey)
            }
        }
    }

    fun onAddWaterCup() {
        val dateKey = activeDateKey.value
        viewModelScope.launch {
            repository.incrementWater(dateKey)
        }
    }

    fun onRemoveWaterCup() {
        val dateKey = activeDateKey.value
        viewModelScope.launch {
            repository.decrementWater(dateKey)
        }
    }

    companion object {
        fun factory(
            repository: DailyRecordRepository,
            dateProvider: DateProvider,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DailyCareViewModel(repository, dateProvider) as T
            }
        }
    }
}
