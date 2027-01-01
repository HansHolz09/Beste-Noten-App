package com.hansholz.bestenotenapp.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeApp.BuildConfig
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_abi_blocks
import bestenotenapp.composeapp.generated.resources.greeting_abi_courses
import bestenotenapp.composeapp.generated.resources.greeting_abi_forecast
import bestenotenapp.composeapp.generated.resources.greeting_abi_goals
import bestenotenapp.composeapp.generated.resources.greeting_abi_history
import bestenotenapp.composeapp.generated.resources.greeting_abi_tenth
import bestenotenapp.composeapp.generated.resources.greeting_absence
import bestenotenapp.composeapp.generated.resources.greeting_attendance
import bestenotenapp.composeapp.generated.resources.greeting_attendance_slots
import bestenotenapp.composeapp.generated.resources.greeting_days_left
import bestenotenapp.composeapp.generated.resources.greeting_earlier_years
import bestenotenapp.composeapp.generated.resources.greeting_hello_day
import bestenotenapp.composeapp.generated.resources.greeting_lesson_totals
import bestenotenapp.composeapp.generated.resources.greeting_look_back
import bestenotenapp.composeapp.generated.resources.greeting_school_career
import bestenotenapp.composeapp.generated.resources.greeting_update
import bestenotenapp.composeapp.generated.resources.greeting_welcome
import com.hansholz.bestenotenapp.api.models.SiteStatusResponse
import com.hansholz.bestenotenapp.components.StableMasonryState
import com.hansholz.bestenotenapp.main.OptionalRequest
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiEvaluation
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.screens.home.greetings.GreetingContext
import com.hansholz.bestenotenapp.screens.home.greetings.GreetingHistory
import com.hansholz.bestenotenapp.screens.home.greetings.GreetingLine
import com.hansholz.bestenotenapp.screens.home.greetings.URGENT_GREETING_WEIGHT
import com.hansholz.bestenotenapp.screens.home.greetings.greetings
import com.hansholz.bestenotenapp.screens.home.greetings.helloGreetings
import com.hansholz.bestenotenapp.screens.home.greetings.isMeaningful
import com.hansholz.bestenotenapp.screens.home.greetings.line
import com.hansholz.bestenotenapp.screens.home.greetings.loadGreetingStrings
import com.hansholz.bestenotenapp.screens.home.greetings.randomLine
import com.hansholz.bestenotenapp.screens.home.greetings.text
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.utils.currentTimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.getStringArray
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import com.hansholz.bestenotenapp.main.ViewModel as AppViewModel

class HomeViewModel(
    viewModel: AppViewModel,
) : ViewModel() {
    var isGradesLoading by mutableStateOf(false)
    var isTimetableLoading by mutableStateOf(false)
    var isStatsLoading by mutableStateOf(false)
    var isAbiturLoading by mutableStateOf(false)

    var isAbiturLoaded by mutableStateOf(false)
    var abi by mutableStateOf<AbiEvaluation?>(null)

    var greeting by mutableStateOf(emptyList<GreetingLine>())
    var isGreetingDataLoading by mutableStateOf(true)
    private var greetingHistory = GreetingHistory()
    private var knownGradeIds: Set<Int>? = null
    private var knownGradesDate: LocalDate? = null
    private var noSchoolDates: List<LocalDate>? = null
    private var preferredGreetings = emptyList<StringArrayResource>()
    private val greetingMutex = Mutex()
    private var introGreeting =
        if (viewModel.isFirstLogin) {
            Res.array.greeting_welcome
        } else {
            Res.array.greeting_update.takeIf { !viewModel.isDemoAccount.value && kSafeProvider(viewModel.kSafe) { get("greetedVersion", "") } != BuildConfig.VERSION_NAME }
        }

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
        if (
            kSafeProvider(viewModel.kSafe) {
                get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true)) || get("showGreetings", viewModel.user.value?.role != "guardian")
            }
        ) {
            viewModel.loadStudentGroups(timetableYearIds(viewModel))
        }
    }

    fun refreshGrades(viewModel: AppViewModel) {
        viewModelScope.launch {
            val isAbiturNeeded = isAbiturLoaded || kSafeProvider(viewModel.kSafe) { get("abiturEnabled", true) && get("showAbiturCard", false) }
            isGradesLoading = true
            isAbiturLoading = isAbiturNeeded
            if (viewModel.user.value == null) viewModel.init()
            viewModel.reloadGradeCollections {
                it.interval?.yearId ==
                    viewModel.user.value
                        ?.year
                        ?.id
            }
            isGradesLoading = false
            if (isAbiturNeeded) loadAbiData(viewModel)
            isAbiturLoading = false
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

    suspend fun updateGreeting(
        viewModel: AppViewModel,
        gradeWeightings: GradeAverageCalculator.GradeWeightingStore,
        roundHalfYears: Boolean,
        showOnlyRelevantData: Boolean,
        homeworkEnabled: Boolean,
        isNew: Boolean = false,
    ) = greetingMutex.withLock {
        try {
            val studentId = viewModel.studentId.value
            val student =
                (viewModel.user.value ?: viewModel.cachedUser.value)
                    ?.students
                    ?.find { it.id.toString() == studentId } ?: return@withLock
            if (isNew) introGreeting = null
            introGreeting?.let { texts ->
                val name = student.forename?.takeIf { it.isNotBlank() }
                val intros = getStringArray(texts)
                val index =
                    greeting
                        .find { it.key.startsWith(texts.key) }
                        ?.key
                        ?.substringAfter(":")
                        ?.toInt()
                        ?: intros.indices.filter { (name != null) == ("{name}" in intros[it]) }.random()
                val text = intros[index].replace("{name}", name.orEmpty()).replace("{version}", BuildConfig.VERSION_NAME)
                if (greeting.isEmpty() && !viewModel.isDemoAccount.value) kSafeProvider(viewModel.kSafe) { put("greetedVersion", BuildConfig.VERSION_NAME) }
                greeting = listOf(GreetingLine("${texts.key}:$index", "", text))
                return@withLock
            }
            val now = Clock.System.now().toLocalDateTime(currentTimeZone)
            if (greetingHistory.studentId != studentId) {
                noSchoolDates = viewModel.getCachedNoSchoolDates()
                greetingHistory =
                    kSafeProvider(viewModel.kSafe) {
                        get("greetingHistory_$studentId", get("greetingHistory", GreetingHistory()))
                    }.takeIf { it.studentId == studentId && !viewModel.isDemoAccount.value }
                        ?: GreetingHistory(studentId)
                knownGradesDate = null
            }
            if (knownGradesDate != now.date) {
                knownGradeIds = greetingHistory.gradeIds
                knownGradesDate = now.date
            }
            val homework = if (homeworkEnabled) (-6..7).flatMap { viewModel.getHomeworkForDate(now.date.plus(it, DateTimeUnit.DAY)) } else emptyList()
            val strings = loadGreetingStrings()
            val isOffline = viewModel.isUsingOfflineCache.value
            val isLoading = !isOffline && (isGradesLoading || isTimetableLoading || isStatsLoading || isAbiturLoading || isGreetingDataLoading)
            val shown = greeting

            val [lines, history] =
                withContext(Dispatchers.Default) {
                    val snapshot = Snapshot.takeSnapshot()
                    val [context, greetings] =
                        try {
                            snapshot.enter {
                                val context =
                                    GreetingContext(
                                        viewModel = viewModel,
                                        now = now,
                                        history = greetingHistory,
                                        knownGradeIds = knownGradeIds,
                                        homework = homework,
                                        noSchoolDates = viewModel.noSchoolDates.value ?: noSchoolDates,
                                        abi = abi.takeIf { kSafeProvider(viewModel.kSafe) { get("abiturEnabled", true) } },
                                        gradeWeightings = gradeWeightings,
                                        roundHalfYears = roundHalfYears,
                                        showOnlyRelevantData = showOnlyRelevantData,
                                        name = student.forename,
                                        strings = strings,
                                    )
                                context to context.greetings().map { if (it.texts in preferredGreetings) it.copy(weight = it.weight * 50) else it }
                            }
                        } finally {
                            snapshot.dispose()
                        }

                    suspend fun updated(line: GreetingLine?) =
                        (greetings + context.helloGreetings(isHolidays = false, isFreeDay = false, hasStarted = false, isBreak = false))
                            .find { it.texts.key == line?.key?.substringBefore(":") && it.id == line.id && it.weight > 0 }
                            ?.let {
                                context.line(it, getStringArray(it.texts), line!!.key.substringAfter(":").toInt())
                            }

                    val [helloGreetings, otherGreetings] = greetings.partition { it.texts.key.startsWith("greeting_hello") }
                    val [recentHellos, recentLines] = greetingHistory.recent.partition { it.startsWith("greeting_hello") }
                    val urgentGreetings = otherGreetings.filter { it.weight == URGENT_GREETING_WEIGHT && !isLoading }
                    val shownLine = shown.find { !it.isHello }
                    val hello = updated(shown.find { it.isHello }).takeIf { !isNew && !isOffline } ?: context.randomLine(helloGreetings, recentHellos.takeLast(5))
                    val line =
                        context.randomLine(urgentGreetings, recentLines)
                            ?: context.randomLine(urgentGreetings, emptyList())
                            ?: updated(shownLine).takeIf { isLoading || !isNew }
                            ?: if (isLoading) {
                                null
                            } else {
                                context.randomLine(otherGreetings.filter { it.texts.key != shownLine?.key?.substringBefore(":") }, recentLines)
                                    ?: context.randomLine(otherGreetings, recentLines.takeLast(3))
                            }

                    var history = greetingHistory
                    val newLines = listOfNotNull(hello, line).filter { line -> shown.none { it.key == line.key && it.id == line.id } }
                    if (newLines.isNotEmpty()) history = history.copy(recent = (history.recent + newLines.map { it.key }).takeLast(200))
                    if (
                        !isLoading && !isOffline && context.yearGrades.isNotEmpty() && (history.gradeIds == null || urgentGreetings.isNotEmpty()) &&
                        viewModel.user.value
                            ?.config
                            ?.yearId == null
                    ) {
                        history = history.copy(gradeIds = context.yearGrades.mapTo(mutableSetOf()) { it.id })
                    }
                    context.tomorrow?.start?.takeIf { now.hour >= 12 && line?.text?.contains(it.text()) == true }?.let {
                        history = history.copy(announcedStart = "${now.date.plus(1, DateTimeUnit.DAY)}|$it")
                    }
                    context.abi
                        ?.takeIf { it.isMeaningful }
                        ?.result
                        ?.total
                        ?.takeIf { total -> !isLoading && !isOffline && total != history.abiTotals.maxByOrNull { [date, _] -> date }?.value }
                        ?.let {
                            history = history.copy(abiTotals = (history.abiTotals + (now.date.toString() to it)).toList().takeLast(60).toMap())
                        }
                    listOfNotNull(hello, line) to history
                }

            greeting = lines
            if (lines.any { line -> preferredGreetings.any { it.key == line.key.substringBefore(":") } }) preferredGreetings = emptyList()
            if (history != greetingHistory) {
                if (history.gradeIds != greetingHistory.gradeIds) knownGradeIds = greetingHistory.gradeIds ?: history.gradeIds
                greetingHistory = history
                if (!viewModel.isDemoAccount.value) kSafeProvider(viewModel.kSafe) { put("greetingHistory_$studentId", history) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            e.printStackTrace()
            if (isNew || greeting.isEmpty()) {
                try {
                    val texts = getStringArray(Res.array.greeting_hello_day)
                    val index = texts.indices.filter { '{' !in texts[it] && greeting.none { line -> line.text == texts[it] } }.randomOrNull() ?: return@withLock
                    greeting = listOf(GreetingLine("${Res.array.greeting_hello_day.key}:$index", "", texts[index]))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }
        }
    }

    private suspend fun loadGreetingData(viewModel: AppViewModel) {
        val year = withTimeoutOrNull(10.seconds) { snapshotFlow { viewModel.user.value?.year }.filterNotNull().first() } ?: return
        if (!kSafeProvider(viewModel.kSafe) { get("showGreetings", viewModel.user.value?.role != "guardian") }) return
        noSchoolDates = viewModel.getCachedNoSchoolDates()
        if (viewModel.isUsingOfflineCache.value) return
        if (Random.nextInt(20) == 0 || (viewModel.offlineCacheAvailable && noSchoolDates.orEmpty().none { it.toString() in year.from..year.to })) {
            viewModel.getNoSchoolDates()?.let { noSchoolDates = it }
        }
        // Now and then something is loaded that would otherwise only be available after opening the respective page
        if (Random.nextInt(20) != 0) return
        when (Random.nextInt(4)) {
            0 -> {
                coroutineScope {
                    launch { viewModel.getDayStudentCount(year)?.takeIf { viewModel.user.value?.year == year }?.let { viewModel.currentDayStudentCount.value = it } }
                    launch { viewModel.getLessonStudentCount(year)?.takeIf { viewModel.user.value?.year == year }?.let { viewModel.currentLessonStudentCount.value = it } }
                }
                preferredGreetings = listOf(Res.array.greeting_lesson_totals, Res.array.greeting_attendance, Res.array.greeting_absence, Res.array.greeting_days_left)
            }

            1 -> {
                coroutineScope {
                    viewModel.loadYears()
                    launch { viewModel.getDayStudentCount()?.let { viewModel.dayStudentCount.value = it } }
                    launch { viewModel.getLessonStudentCount()?.let { viewModel.lessonStudentCount.value = it } }
                    launch { viewModel.getDayStudentCount(year)?.takeIf { viewModel.user.value?.year == year }?.let { viewModel.currentDayStudentCount.value = it } }
                    launch { viewModel.getLessonStudentCount(year)?.takeIf { viewModel.user.value?.year == year }?.let { viewModel.currentLessonStudentCount.value = it } }
                    launch {
                        viewModel.getLessonStudentBySlot(year)?.takeIf { viewModel.user.value?.year == year }?.let {
                            viewModel.currentLessonStudentBySlot.clear()
                            viewModel.currentLessonStudentBySlot.addAll(it)
                        }
                    }
                }
                preferredGreetings = listOf(Res.array.greeting_school_career, Res.array.greeting_attendance_slots, Res.array.greeting_attendance)
            }

            2 -> {
                viewModel.loadYears()
                if (viewModel.years.isNotEmpty()) viewModel.loadAllGradeCollections()
                preferredGreetings = listOf(Res.array.greeting_earlier_years, Res.array.greeting_look_back)
            }

            3 -> {
                if (!kSafeProvider(viewModel.kSafe) { get("abiturEnabled", true) } || !hasSecondaryTwo(viewModel)) return
                loadAbiData(viewModel)
                isAbiturLoaded = true
                withTimeoutOrNull(5.seconds) { snapshotFlow { abi }.first { it != null } }
                preferredGreetings =
                    listOf(
                        Res.array.greeting_abi_forecast,
                        Res.array.greeting_abi_tenth,
                        Res.array.greeting_abi_history,
                        Res.array.greeting_abi_courses,
                        Res.array.greeting_abi_goals,
                        Res.array.greeting_abi_blocks,
                    )
            }
        }
    }

    init {
        viewModel.isFirstLogin = false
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
                    if (get("showYearProgress", true) || get("showGreetings", viewModel.user.value?.role != "guardian")) {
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
                        isAbiturLoaded = true
                        isAbiturLoading = false
                    }
                }
            viewModelScope.launch {
                joinAll(gradesJob, timetableJob, statsJob, abiturJob)
                try {
                    withContext(OptionalRequest) { loadGreetingData(viewModel) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
                isGreetingDataLoading = false
            }
            viewModelScope.launch {
                snapshotFlow { viewModel.isUsingOfflineCache.value }
                    .dropWhile { !it }
                    .filter { !it && !viewModel.isBesteSchuleNotReachable.value && viewModel.studentId.value != null }
                    .take(3)
                    .collect {
                        viewModel.journalWeeks.removeAll { [_, week] -> week.id !in viewModel.journalWeekLoadedAt }
                        refreshGrades(viewModel)
                        refreshTimetable(viewModel)
                        refreshStats(viewModel)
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
