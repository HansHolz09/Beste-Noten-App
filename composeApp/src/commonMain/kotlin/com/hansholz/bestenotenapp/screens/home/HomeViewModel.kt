package com.hansholz.bestenotenapp.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hansholz.bestenotenapp.api.models.SiteStatusResponse
import com.hansholz.bestenotenapp.components.StableMasonryState
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.security.kSafeProvider
import kotlinx.coroutines.joinAll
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

    var siteStatus by mutableStateOf<SiteStatusResponse?>(null)
    var isSiteStatusShown by mutableStateOf(false)

    var isStatsDialogShown by mutableStateOf(false)
    var isStatsDialogLoading by mutableStateOf(true)
    var isTimesDialogShown by mutableStateOf(false)
    var isTimesDialogLoading by mutableStateOf(true)
    var isAccountSchoolDialogShown by mutableStateOf(false)
    var isYearSelectionDialogShown by mutableStateOf(false)
    var isYearSelectionDialogLoading by mutableStateOf(true)

    val masonryState = StableMasonryState()

    private val SiteStatusResponse.dismissKey get() = "$messageText\n$messageUrl"

    fun dismissSiteStatus(viewModel: AppViewModel) {
        isSiteStatusShown = false
        siteStatus?.let { kSafeProvider(viewModel.kSafe) { put("dismissedSiteStatus", it.dismissKey) } }
    }

    fun timetableYearIds(viewModel: AppViewModel) =
        buildSet {
            viewModel.currentJournalDay.value
                ?.lessons
                .orEmpty()
                .mapNotNullTo(this) { it.group?.yearId }
            (
                viewModel.user.value
                    ?.config
                    ?.yearId ?: viewModel.user.value
                    ?.year
                    ?.id
            )?.let(::add)
        }

    private suspend fun loadRelevantGroups(viewModel: AppViewModel) {
        if (kSafeProvider(viewModel.kSafe) { get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true)) }) {
            viewModel.loadStudentGroups(timetableYearIds(viewModel))
        }
    }

    fun refreshGrades(viewModel: AppViewModel) {
        viewModelScope.launch {
            isGradesLoading = true
            viewModel.reloadGradeCollections {
                it.interval?.yearId ==
                    viewModel.user.value
                        ?.year
                        ?.id
            }
            isGradesLoading = false
            if (kSafeProvider(viewModel.kSafe) { get("abiturEnabled", true) && get("showAbiturCard", false) }) loadAbiData(viewModel)
        }
    }

    fun refreshTimetable(viewModel: AppViewModel) {
        viewModelScope.launch {
            isTimetableLoading = true
            viewModel.getJournalWeek(useCached = false)
            loadRelevantGroups(viewModel)
            isTimetableLoading = false
        }
    }

    fun refreshStats(viewModel: AppViewModel) {
        viewModelScope.launch {
            isStatsLoading = true
            viewModel.loadIntervals(refresh = true)
            isStatsLoading = false
        }
    }

    init {
        kSafeProvider(viewModel.kSafe) {
            val gradesJob =
                viewModelScope.launch {
                    if (get("showNewestGrades", true)) {
                        isGradesLoading = true
                        viewModel.loadGradeCollections()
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
                        loadRelevantGroups(viewModel)
                        isTimetableLoading = false
                    }
                }
            val statsJob =
                viewModelScope.launch {
                    if (get("showYearProgress", true)) {
                        isStatsLoading = true
                        viewModel.loadIntervals()
                        isStatsLoading = false
                    }
                }
            val abiturJob =
                viewModelScope.launch {
                    if (get("abiturEnabled", true) && get("showAbiturCard", false)) {
                        isAbiturLoading = true
                        gradesJob.join()
                        timetableJob.join()
                        loadAbiData(viewModel)
                        isAbiturLoading = false
                    }
                }
            viewModelScope.launch {
                joinAll(gradesJob, timetableJob, statsJob, abiturJob)
                siteStatus =
                    viewModel.getSiteStatus()?.takeIf {
                        !it.messageText.isNullOrBlank() && it.dismissKey != get("dismissedSiteStatus", "")
                    }
                isSiteStatusShown = siteStatus != null
            }
        }
    }
}
