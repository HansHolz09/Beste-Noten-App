package com.hansholz.bestenotenapp.screens.grades

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Interval
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.secondaryStage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import com.hansholz.bestenotenapp.main.ViewModel as AppViewModel

class GradesViewModel(
    viewModel: AppViewModel,
) : ViewModel() {
    var isLoading by mutableStateOf(false)
    val searchQuery = TextFieldState()
    val selectedYears = mutableStateListOf<Year>()
    val selectedHalfYears = mutableStateListOf<Interval>()
    var selectedSecondaryStage by mutableStateOf<SecondaryStage?>(null)

    var topPadding by mutableStateOf(0.dp)
    var toolbarPadding by mutableStateOf(0.dp)

    var userScrollEnabled by mutableStateOf(true)
    var contentBlurred by mutableStateOf(false)
    var toolbarExpansionLocked by mutableStateOf(false)

    var toolbarState by mutableStateOf(0)
    var analyzeYears by mutableStateOf(false)
    var filterSubjects by mutableStateOf(false)
    var filterShown by mutableStateOf(true)
    val deselectedSubjects = mutableStateListOf<String>()
    var titleHeight by mutableStateOf(0.dp)
    var closeBarHeight by mutableStateOf(0.dp)

    fun refreshGrades(viewModel: AppViewModel) {
        viewModelScope.launch {
            isLoading = true
            try {
                if (viewModel.isDemoAccount.value) {
                    delay(1.seconds)
                    return@launch
                }
                if (viewModel.years.isEmpty()) {
                    viewModel.getYears()?.let { viewModel.years.addAll(it) }
                }
                if (viewModel.years.isEmpty()) return@launch
                val currentYearId =
                    viewModel.user.value
                        ?.config
                        ?.yearId ?: viewModel.years.last().id
                val loadedYears = viewModel.years.filter { year -> year.id == currentYearId || viewModel.gradeCollections.any { it.interval?.yearId == year.id } }
                val collections =
                    if (viewModel.allGradeCollectionsLoaded.value) {
                        viewModel.getCollections(viewModel.years)
                    } else {
                        viewModel.getCollections(loadedYears.takeIf { it.size > 1 })
                    }
                collections?.let {
                    viewModel.gradeCollections.clear()
                    viewModel.gradeCollections.addAll(it)
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun isSelected(
        collection: GradeCollection,
        halfYearsByYear: Map<Int, List<Interval>>,
    ): Boolean =
        if (selectedSecondaryStage == SecondaryStage.TWO && selectedHalfYears.isNotEmpty()) {
            halfYearOf(collection, halfYearsByYear)?.id.let { id -> selectedHalfYears.any { it.id == id } }
        } else {
            selectedYears.isEmpty() || selectedYears.any { it.id == collection.interval?.yearId }
        }

    fun toggleHalfYear(
        viewModel: AppViewModel,
        halfYear: Interval,
    ) {
        if (!selectedHalfYears.removeAll { it.id == halfYear.id }) selectedHalfYears.add(halfYear)
        selectedYears.clear()
        selectedYears.addAll(viewModel.years.filter { year -> selectedHalfYears.any { it.yearId == year.id } })
    }

    fun selectDefault(
        viewModel: AppViewModel,
        year: Year?,
    ) {
        selectedYears.clear()
        selectedHalfYears.clear()
        if (year == null) return
        selectedYears.add(year)
        selectedSecondaryStage = viewModel.levelsByYear[year.id]?.secondaryStage()
        if (selectedSecondaryStage == SecondaryStage.TWO) {
            val halfYearsByYear = halfYearsByYear(viewModel)
            val halfYears = halfYearsByYear[year.id].orEmpty()
            val today =
                Clock.System
                    .now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .date
                    .toString()
            (
                halfYears.find { today in it.from.take(10)..it.to.take(10) }
                    ?: halfYears.lastOrNull { halfYear -> viewModel.gradeCollections.any { halfYearOf(it, halfYearsByYear)?.id == halfYear.id } }
                    ?: halfYears.firstOrNull()
            )?.let { selectedHalfYears.add(it) }
        }
    }

    fun closeToolbar() {
        viewModelScope.launch {
            toolbarState = 0
            contentBlurred = false
            toolbarExpansionLocked = true
            delay(250.milliseconds)
            if (toolbarState == 0) userScrollEnabled = true
            delay(750.milliseconds)
            toolbarExpansionLocked = false
        }
    }

    init {
        viewModelScope.launch {
            if (viewModel.gradeCollections.isEmpty()) {
                isLoading = true
                viewModel.getCollections()?.let { viewModel.gradeCollections.addAll(it) }
                isLoading = false
            }
            if (viewModel.years.isEmpty()) {
                viewModel.getYears()?.let { viewModel.years.addAll(it) }
            }
            if (viewModel.intervals.isEmpty() && viewModel.studentId.value != null) {
                viewModel.getIntervals()?.let { viewModel.intervals.addAll(it) }
            }
            selectDefault(
                viewModel,
                viewModel.years.find {
                    it.id ==
                        viewModel.user.value
                            ?.config
                            ?.yearId
                } ?: viewModel.years.lastOrNull(),
            )
        }
    }
}

fun halfYearsByYear(viewModel: AppViewModel): Map<Int, List<Interval>> {
    val intervals = (viewModel.gradeCollections.mapNotNull { it.interval } + viewModel.intervals).distinctBy { it.id }
    return viewModel.years
        .filter { viewModel.levelsByYear[it.id]?.secondaryStage() == SecondaryStage.TWO }
        .associate { year ->
            year.id to
                intervals
                    .filter { interval ->
                        interval.yearId == year.id &&
                            parseDateOrNull(interval.from)?.let { from -> parseDateOrNull(interval.to)?.let { from.daysUntil(it) } } in 1..250
                    }.sortedBy { it.from }
                    .ifEmpty {
                        val from = parseDateOrNull(year.from) ?: return@ifEmpty emptyList()
                        val middle = from.plus(from.daysUntil(parseDateOrNull(year.to) ?: from) / 2, DateTimeUnit.DAY)
                        listOf(
                            Interval(-(year.id * 10 + 1), "1. Halbjahr ${year.name}", "", year.from, middle.toString(), "", null, emptyList(), year.id),
                            Interval(-(year.id * 10 + 2), "2. Halbjahr ${year.name}", "", middle.plus(1, DateTimeUnit.DAY).toString(), year.to, "", null, emptyList(), year.id),
                        )
                    }
        }
}

fun halfYearOf(
    collection: GradeCollection,
    halfYearsByYear: Map<Int, List<Interval>>,
): Interval? {
    val halfYears = halfYearsByYear[collection.interval?.yearId] ?: return null
    return halfYears.find { it.id == collection.intervalId }
        ?: halfYears.lastOrNull { it.from.take(10) <= collection.givenAt.take(10) }
        ?: halfYears.firstOrNull()
}
