package com.hansholz.bestenotenapp.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.security.kSafeProvider
import kotlinx.coroutines.launch
import com.hansholz.bestenotenapp.main.ViewModel as AppViewModel

class HomeViewModel(
    viewModel: AppViewModel,
) : ViewModel() {
    var isGradesLoading by mutableStateOf(false)
    var isTimetableLoading by mutableStateOf(false)
    var isStatsLoading by mutableStateOf(false)
    var isAbiturLoading by mutableStateOf(false)

    var abiturTotal by mutableStateOf<Int?>(null)

    var isStatsDialogShown by mutableStateOf(false)
    var isStatsDialogLoading by mutableStateOf(true)
    var isTimesDialogShown by mutableStateOf(false)
    var isTimesDialogLoading by mutableStateOf(true)
    var isAccountSchoolDialogShown by mutableStateOf(false)
    var isYearSelectionDialogShown by mutableStateOf(false)
    var isYearSelectionDialogLoading by mutableStateOf(true)

    fun refreshGrades(viewModel: AppViewModel) {
        viewModelScope.launch {
            isGradesLoading = true
            viewModel.getCollections()?.let { collections ->
                viewModel.gradeCollections.removeAll {
                    it.interval?.yearId ==
                        viewModel.user.value
                            ?.year
                            ?.id
                }
                viewModel.gradeCollections.addAll(collections)
            }
            isGradesLoading = false
            if (kSafeProvider(viewModel.kSafe) { get("abiturEnabled", true) && get("showAbiturCard", false) }) loadAbiData(viewModel)
        }
    }

    fun refreshTimetable(viewModel: AppViewModel) {
        viewModelScope.launch {
            isTimetableLoading = true
            viewModel.getJournalWeek(useCached = false)
            isTimetableLoading = false
        }
    }

    fun refreshStats(viewModel: AppViewModel) {
        viewModelScope.launch {
            isStatsLoading = true
            viewModel.getIntervals()?.let {
                viewModel.intervals.clear()
                viewModel.intervals.addAll(it)
            }
            isStatsLoading = false
        }
    }

    init {
        kSafeProvider(viewModel.kSafe) {
            val gradesJob =
                viewModelScope.launch {
                    if (get("showNewestGrades", true)) {
                        isGradesLoading = true
                        if (viewModel.gradeCollections.isEmpty()) {
                            viewModel.getCollections()?.let { viewModel.gradeCollections.addAll(it) }
                        }
                        isGradesLoading = false
                    }
                }
            val timetableJob =
                viewModelScope.launch {
                    if (get("showCurrentLesson", true)) {
                        isTimetableLoading = true
                        if (viewModel.currentJournalDay.value == null) {
                            viewModel.getJournalWeek()
                        }
                        isTimetableLoading = false
                    }
                }
            viewModelScope.launch {
                if (get("showYearProgress", true)) {
                    isStatsLoading = true
                    if (viewModel.intervals.isEmpty()) {
                        viewModel.getIntervals()?.let { viewModel.intervals.addAll(it) }
                    }
                    isStatsLoading = false
                }
            }
            viewModelScope.launch {
                if (get("abiturEnabled", true) && get("showAbiturCard", false)) {
                    isAbiturLoading = true
                    gradesJob.join()
                    timetableJob.join()
                    loadAbiData(viewModel)
                    isAbiturLoading = false
                }
            }
        }
    }
}
