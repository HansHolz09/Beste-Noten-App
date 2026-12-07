package com.hansholz.bestenotenapp.data

import com.hansholz.bestenotenapp.api.models.Absence
import com.hansholz.bestenotenapp.api.models.AbsenceType
import com.hansholz.bestenotenapp.api.models.AbsenceVerification
import com.hansholz.bestenotenapp.api.models.Conductor
import com.hansholz.bestenotenapp.api.models.Grade
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Group
import com.hansholz.bestenotenapp.api.models.Guardian
import com.hansholz.bestenotenapp.api.models.History
import com.hansholz.bestenotenapp.api.models.Interval
import com.hansholz.bestenotenapp.api.models.JournalDay
import com.hansholz.bestenotenapp.api.models.JournalDayStudentCount
import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentBySlot
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentCount
import com.hansholz.bestenotenapp.api.models.JournalNote
import com.hansholz.bestenotenapp.api.models.JournalNoteType
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.api.models.Room
import com.hansholz.bestenotenapp.api.models.School
import com.hansholz.bestenotenapp.api.models.Student
import com.hansholz.bestenotenapp.api.models.Subject
import com.hansholz.bestenotenapp.api.models.Teacher
import com.hansholz.bestenotenapp.api.models.TimeTable
import com.hansholz.bestenotenapp.api.models.TimeTableLesson
import com.hansholz.bestenotenapp.api.models.TimeTableTime
import com.hansholz.bestenotenapp.api.models.TimeTableTimeLesson
import com.hansholz.bestenotenapp.api.models.User
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.utils.weekOfYear
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.time.Clock

data class DemoOptions(
    val grade: Int,
    val secondHalf: Boolean,
    val previousYears: Int,
    val averagePoints: Int,
    val variation: Int,
    val gradeAmount: Int,
    val state: String,
    val vocational: Boolean,
) {
    companion object {
        val states =
            listOf(
                "Baden-Württemberg",
                "Bayern",
                "Berlin",
                "Brandenburg",
                "Bremen",
                "Hamburg",
                "Hessen",
                "Mecklenburg-Vorpommern",
                "Niedersachsen",
                "Nordrhein-Westfalen",
                "Rheinland-Pfalz",
                "Saarland",
                "Sachsen",
                "Sachsen-Anhalt",
                "Schleswig-Holstein",
                "Thüringen",
            )

        fun maxPreviousYears(grade: Int) = minOf(5, grade - 4)

        fun random(customizable: Boolean): DemoOptions {
            val now =
                Clock.System
                    .now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .date
            val grade =
                if (customizable) {
                    Random.nextInt(5, 14)
                } else if (Random.nextBoolean()) {
                    Random.nextInt(11, 13)
                } else {
                    Random.nextInt(7, 11)
                }
            val maxPrevious = maxPreviousYears(grade)
            return DemoOptions(
                grade = grade,
                secondHalf = if (customizable) Random.nextBoolean() else now.month.number in 2..7,
                previousYears = if (customizable) Random.nextInt(0, maxPrevious + 1) else Random.nextInt(minOf(2, maxPrevious), maxPrevious + 1),
                averagePoints = Random.nextInt(4, 13),
                variation = if (customizable) Random.nextInt(1, 6) else 3,
                gradeAmount = if (customizable) Random.nextInt(0, 3) else 1,
                state = if (customizable) states.random() else "Sachsen",
                vocational = customizable && Random.nextInt(5) == 0,
            )
        }
    }
}

object DemoDataGenerator {
    data class DemoInitData(
        val years: List<Year>,
        val subjects: List<Subject>,
        val gradeCollections: List<GradeCollection>,
        val timeTable: TimeTable,
        val level: Level,
        val levelsByYear: Map<Int, Level>,
        val school: School,
        val user: User,
        val weekPlan: List<List<Subject>>,
        val student: Student,
        val intervalsByYear: Map<Int, List<Interval>>,
        val groupsByYear: Map<Int, List<Group>>,
        val absencesByYear: Map<Int, List<Absence>>,
        val dayStudentCountsByYear: Map<Int, JournalDayStudentCount>,
        val lessonStudentCountsByYear: Map<Int, JournalLessonStudentCount>,
        val lessonStudentBySlotByYear: Map<Int, List<JournalLessonStudentBySlot>>,
        val totalDayStudentCount: JournalDayStudentCount,
        val totalLessonStudentCount: JournalLessonStudentCount,
        val totalLessonStudentBySlot: List<JournalLessonStudentBySlot>,
    )

    private data class DemoAttendanceData(
        val schoolDays: Int,
        val lessonCount: Int,
        val notPresentDaysWithAbsence: Int,
        val notPresentDaysWithoutAbsence: Int,
        val notPresentLessonsWithAbsence: Int,
        val notPresentLessonsWithoutAbsence: Int,
        val tooLateSum: Int,
        val tooEarlySum: Int,
        val missingHomeworkSum: Int,
        val missingEquipmentSum: Int,
    )

    private val timeSlots =
        listOf(
            "07:35" to "08:20",
            "08:25" to "09:10",
            "09:30" to "10:15",
            "10:20" to "11:05",
            "11:15" to "12:00",
            "12:40" to "13:25",
            "13:30" to "14:15",
            "14:20" to "15:05",
        )

    private val firstNames = listOf("Anna", "Ben", "Clara", "David", "Eva", "Finn", "Julia", "Lukas", "Mia", "Noah")
    private val lastNames = listOf("Müller", "Schmidt", "Schneider", "Fischer", "Weber", "Meyer")

    private val subjectsByGrade: Map<Int, List<Pair<String, String>>> =
        mapOf(
            4 to listOf("Deutsch" to "DE", "Mathematik" to "MA", "Sachkunde" to "SU", "Englisch" to "EN", "Kunst" to "KU", "Musik" to "MU", "Sport" to "SPO"),
            5 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Geographie" to "GEO",
                    "Geschichte" to "GE",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Technik/Computer" to "TC",
                ),
            6 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Geographie" to "GEO",
                    "Geschichte" to "GE",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Technik/Computer" to "TC",
                ),
            7 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Chemie" to "CH",
                    "Physik" to "PH",
                    "Geschichte" to "GE",
                    "Geographie" to "GEO",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Informatik" to "INF",
                ),
            8 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Chemie" to "CH",
                    "Physik" to "PH",
                    "Geschichte" to "GE",
                    "Geographie" to "GEO",
                    "Gemeinschaftskunde/Rechtserziehung/Wirtschaft" to "GRW",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Informatik" to "INF",
                ),
            9 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Chemie" to "CH",
                    "Physik" to "PH",
                    "Geschichte" to "GE",
                    "Geographie" to "GEO",
                    "Gemeinschaftskunde/Rechtserziehung/Wirtschaft" to "GRW",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Informatik" to "INF",
                ),
            10 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Chemie" to "CH",
                    "Physik" to "PH",
                    "Geschichte" to "GE",
                    "Geographie" to "GEO",
                    "Gemeinschaftskunde/Rechtserziehung/Wirtschaft" to "GRW",
                    "Kunst" to "KU",
                    "Musik" to "MU",
                    "Sport" to "SPO",
                    "Informatik" to "INF",
                ),
            11 to
                listOf(
                    "Deutsch" to "DE",
                    "Mathematik" to "MA",
                    "Englisch" to "EN",
                    "Biologie" to "BIO",
                    "Chemie" to "CH",
                    "Physik" to "PH",
                    "Geschichte" to "GE",
                    "Geographie" to "GEO",
                    "Gemeinschaftskunde/Rechtserziehung/Wirtschaft" to "GRW",
                    "Kunst" to "KU",
                    "Ethik" to "ETH",
                    "Sport" to "SPO",
                ),
        )

    fun generateInitialData(options: DemoOptions): DemoInitData {
        val now =
            Clock.System
                .now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        val naturalYearStart = LocalDate(if (now.month.number < 8) now.year - 1 else now.year, 8, 1)
        val naturalSecondHalf = now >= naturalYearStart.plus(6, DateTimeUnit.MONTH)
        val currentYearStart =
            when {
                options.secondHalf == naturalSecondHalf -> naturalYearStart
                options.secondHalf -> naturalYearStart.minus(6, DateTimeUnit.MONTH)
                else -> naturalYearStart.plus(6, DateTimeUnit.MONTH)
            }
        val isSecondaryTwoUser = options.grade >= 11
        val numYears = options.previousYears + 1
        val startGrade = options.grade - options.previousYears
        val years = mutableListOf<Year>()
        val subjects = mutableListOf<Subject>()
        val gradeCollections = mutableListOf<GradeCollection>()
        val subjectMap = mutableMapOf<String, Subject>()
        var collectionId = 1
        var gradeId = 1
        var subjectId = 1
        val weekPlan = mutableListOf<List<Subject>>()
        val groupsByYear = mutableMapOf<Int, List<Group>>()
        val leistungskurse = listOf(listOf("DE", "MA").random(), listOf("EN", "PH", "GE").random())
        val student =
            Student(
                id = 4321,
                forename = firstNames.random(),
                name = lastNames.random(),
                isAdult = 0,
            )

        for (i in 0 until numYears) {
            val grade = startGrade + i
            val isSecondaryTwoYear = grade >= 11
            val from = currentYearStart.minus(numYears - 1 - i, DateTimeUnit.YEAR)
            val to = from.plus(1, DateTimeUnit.YEAR).minus(1, DateTimeUnit.DAY)
            val year =
                Year(
                    id = i + 1,
                    ids = listOf((i + 1).toString()),
                    name = "${from.year}/${from.year + 1}",
                    from = from.toString(),
                    to = to.toString(),
                    intervals = null,
                )
            years.add(year)
            val gradeSubjects = subjectsByGrade[minOf(grade, 11)] ?: subjectsByGrade[10]!!
            gradeSubjects.forEach { (name, local) ->
                if (subjectMap[name] == null) {
                    val firstName = firstNames.random()
                    val lastName = lastNames.random()
                    val teacher =
                        Teacher(
                            id = 0,
                            localId = "${firstName.take(1)}${lastName.take(1)}",
                            forename = firstName,
                            name = lastName,
                        )
                    val subject =
                        Subject(
                            id = subjectId,
                            localId = local,
                            name = name,
                            teachers = listOf(teacher),
                        )
                    subjectMap[name] = subject
                    subjects.add(subject)
                    subjectId++
                }
            }
            val halfYears = generateIntervalsForYear(year)
            val subjectLevels = gradeSubjects.associate { it.first to (options.averagePoints + Random.nextInt(-2, 3)).coerceIn(0, 15) }
            val entries =
                if (isSecondaryTwoYear) {
                    groupsByYear[year.id] =
                        listOf(Group(id = year.id * 100, name = "${grade}e - Tutorenkurs", meta = 1, yearId = year.id)) +
                        gradeSubjects.mapIndexed { index, (name, local) ->
                            Group(
                                id = year.id * 100 + index + 1,
                                name = "$grade${if (local in leistungskurse) local else local.lowercase()}1",
                                meta = 0,
                                yearId = year.id,
                                subjects = listOf(subjectMap.getValue(name)),
                            )
                        }
                    gradeSubjects.flatMap { (name, _) ->
                        halfYears
                            .map { LocalDate.parse(it.from) to minOf(LocalDate.parse(it.to), now) }
                            .filter { (start, end) -> start <= end }
                            .flatMap { (start, end) ->
                                (
                                    listOf(
                                        "Klausur",
                                    ) + List(listOf(0..1, 2..3, 4..6)[options.gradeAmount].random()) { listOf("Leistungskontrolle", "Mündlich", "Sonstige").random() }
                                ).map { type ->
                                    Triple(subjectMap.getValue(name), start.plus(Random.nextInt(start.daysUntil(end) + 1), DateTimeUnit.DAY), type)
                                }
                            }
                    }
                } else {
                    List(listOf(15..30, 30..100, 100..150)[options.gradeAmount].random()) {
                        Triple(
                            gradeSubjects.random().let { subjectMap.getValue(it.first) },
                            from.plus(Random.nextInt(from.daysUntil(to)), DateTimeUnit.DAY),
                            listOf("Klassenarbeit", "Test", "Mündlich", "Sonstige").random(),
                        )
                    }
                }
            entries.forEach { (subject, gradeDate, gradeType) ->
                val teacher = subject.teachers?.first()
                val interval = halfYears.first { gradeDate <= LocalDate.parse(it.to) }
                val points = (subjectLevels.getValue(subject.name!!) + Random.nextInt(-options.variation, options.variation + 1)).coerceIn(0, 15)
                val gradeValue = if (isSecondaryTwoYear) points.toString() else ((17 - points) / 3f).roundToInt().coerceIn(1, 6).toString()
                val conductor = Conductor(teacher!!.id!!, teacher.localId, teacher.forename, teacher.name)
                val gradHistory = mutableListOf(History(0, "grade", 0, "Created", conductorType = "teacher", conductor = conductor))
                if (Random.nextInt(15) == 0) {
                    val previousValue =
                        if (isSecondaryTwoYear) {
                            (gradeValue.toInt() - 1).coerceIn(0, 15).toString()
                        } else {
                            (gradeValue.toInt() + 1).coerceIn(1, 6).toString()
                        }
                    val historyBody = "Updated Value ('$previousValue' -> '$gradeValue')"
                    gradHistory += History(0, "grade", 0, historyBody, conductorType = "teacher", conductor = conductor)
                }

                gradeCollections.add(
                    GradeCollection(
                        id = collectionId++,
                        type = gradeType,
                        weighting = 0,
                        name = "Name der Leistung",
                        givenAt = gradeDate.toString(),
                        intervalId = interval.id,
                        subjectId = subject.id!!,
                        teacherId = teacher.id,
                        subject = subject,
                        teacher = teacher,
                        interval = interval,
                        grades =
                            if (Random.nextInt(5) != 0) {
                                listOf(
                                    Grade(
                                        id = gradeId++,
                                        value = gradeValue,
                                        givenAt = gradeDate.toString(),
                                        histories = gradHistory,
                                    ),
                                )
                            } else {
                                emptyList()
                            },
                    ),
                )
            }
            if (i == numYears - 1) {
                repeat(5) {
                    val lessonsCount = Random.nextInt(5, 9)
                    val subjectsForDay = mutableListOf<Subject>()
                    while (subjectsForDay.size < lessonsCount) {
                        val subj = gradeSubjects.random().let { subjectMap[it.first]!! }
                        subjectsForDay.add(subj)
                        if (isSecondaryTwoUser && subjectsForDay.size < lessonsCount && Random.nextInt(100) < 80) {
                            subjectsForDay.add(subj)
                        }
                    }
                    weekPlan.add(subjectsForDay)
                }
            }
        }
        val timeTable =
            TimeTable(
                id = "0",
                name = "name",
                validFrom = "?",
                validTo = "?",
                weeks = null,
                noSchoolDates = years.flatMap(::generateNoSchoolDatesForYear),
                lessons =
                    generateJournalWeek(
                        Clock.System
                            .now()
                            .toLocalDateTime(TimeZone.currentSystemDefault())
                            .date,
                        weekPlan,
                    ).days?.flatMap { it.lessons.orEmpty() }?.map {
                        TimeTableLesson(0, 0, it.nr, it.subject, null, it.teachers, it.rooms)
                    },
            )

        val intervalsByYear = years.associate { year -> year.id to generateIntervalsForYear(year) }
        val absencesByYear = years.associate { year -> year.id to generateAbsencesForYear(year, student, subjects, weekPlan, now) }

        val dayStudentCountsByYear = mutableMapOf<Int, JournalDayStudentCount>()
        val lessonStudentCountsByYear = mutableMapOf<Int, JournalLessonStudentCount>()
        val lessonStudentBySlotByYear = mutableMapOf<Int, List<JournalLessonStudentBySlot>>()
        years.forEachIndexed { index, year ->
            val attendanceData = generateAttendanceData(isCurrentYear = index == years.lastIndex)
            dayStudentCountsByYear[year.id] = attendanceData.toDayStudentCount(student)
            lessonStudentCountsByYear[year.id] = attendanceData.toLessonStudentCount(student)
            lessonStudentBySlotByYear[year.id] = generateLessonStudentBySlot(student, weekPlan, attendanceData)
        }

        val totalDayStudentCount =
            JournalDayStudentCount(
                count = dayStudentCountsByYear.values.sumOf { it.count ?: 0 },
                lessonsCount = lessonStudentCountsByYear.values.sumOf { it.count ?: 0 }.toString(),
                notPresentCount = dayStudentCountsByYear.values.sumOf { it.notPresentCount ?: 0 },
                notPresentWithAbsenceCount = dayStudentCountsByYear.values.sumOf { it.notPresentWithAbsenceCount ?: 0 },
                notPresentWithoutAbsenceCount = dayStudentCountsByYear.values.sumOf { it.notPresentWithoutAbsenceCount ?: 0 },
                studentId = student.id,
                student = student,
            )
        val totalLessonStudentCount =
            JournalLessonStudentCount(
                count = lessonStudentCountsByYear.values.sumOf { it.count ?: 0 },
                notPresentCount = lessonStudentCountsByYear.values.sumOf { it.notPresentCount ?: 0 },
                notPresentWithAbsenceCount = lessonStudentCountsByYear.values.sumOf { it.notPresentWithAbsenceCount ?: 0 },
                tooLateSum = lessonStudentCountsByYear.values.sumOf { it.tooLateSum ?: 0 },
                tooEarlySum = lessonStudentCountsByYear.values.sumOf { it.tooEarlySum ?: 0 },
                missingHomeworkSum = lessonStudentCountsByYear.values.sumOf { it.missingHomeworkSum ?: 0 },
                missingEquipmentSum = lessonStudentCountsByYear.values.sumOf { it.missingEquipmentSum ?: 0 },
                studentId = student.id,
                student = student,
            )
        val totalLessonStudentBySlot =
            lessonStudentBySlotByYear.values
                .flatten()
                .groupBy { it.weekday to it.lessonNr }
                .map { (slot, entries) ->
                    JournalLessonStudentBySlot(
                        studentId = student.id,
                        weekday = slot.first,
                        lessonNr = slot.second,
                        count = entries.sumOf { it.count ?: 0 },
                        presentCount = entries.sumOf { it.presentCount ?: 0 },
                        notPresentCount = entries.sumOf { it.notPresentCount ?: 0 },
                        notPresentWithAbsenceCount = entries.sumOf { it.notPresentWithAbsenceCount ?: 0 },
                        notPresentWithoutAbsenceCount = entries.sumOf { it.notPresentWithoutAbsenceCount ?: 0 },
                    )
                }.sortedWith(compareBy({ it.weekday }, { it.lessonNr?.toIntOrNull() }))

        val levelsByYear =
            years
                .mapIndexed { index, year ->
                    val grade = startGrade + index
                    val isSecondaryTwoYear = grade >= 11
                    year.id to
                        Level(
                            id = grade,
                            name = grade.toString(),
                            intervalType = if (isSecondaryTwoYear) "Sek 2" else "Sek 1",
                            timeType = if (isSecondaryTwoYear) "Sek 2" else "Sek 1",
                            bestGrade = if (isSecondaryTwoYear) 15 else 1,
                            worstGrade = if (isSecondaryTwoYear) 0 else 6,
                            intervals = intervalsByYear[year.id],
                        )
                }.toMap()
        val schoolTimes =
            TimeTableTime(
                id = 1,
                name = "Zeitplan",
                type = if (isSecondaryTwoUser) "Sek 2" else "Sek 1",
                validFrom = years.last().from,
                validTo = years.last().to,
                default = 1,
                lessons =
                    timeSlots.mapIndexed { index, slot ->
                        TimeTableTimeLesson(
                            id = "time-${index + 1}",
                            nr = (index + 1).toString(),
                            from = slot.first,
                            to = slot.second,
                        )
                    },
            )
        val level = levelsByYear.getValue(years.last().id).copy(times = listOf(schoolTimes))
        val school =
            School(
                id = 0,
                customer = true,
                name = "Demonstrationsschule",
                email = "schule@beispiel.de",
                type = if (options.vocational) "Berufliches Gymnasium" else "Gymnasium",
                street = "Schulstraße",
                streetNr = "1",
                postalCode = "01234",
                city = "Musterstadt",
                state = options.state,
                times = listOf(schoolTimes),
            )
        val user =
            User(
                id = 1234,
                username = "${student.forename} (Demo)",
                email = "${student.forename?.lowercase()}.${student.name?.lowercase()}@schule.de",
                role = "student",
                school = school,
                year = years.last(),
                students = listOf(student),
                guardians =
                    listOf(
                        Guardian(
                            id = 2345,
                            forename = "Peter",
                            name = student.name ?: "",
                        ),
                    ),
            )

        return DemoInitData(
            years = years,
            subjects = subjects,
            gradeCollections = gradeCollections,
            timeTable = timeTable,
            level = level,
            levelsByYear = levelsByYear + (years.last().id to level),
            school = school,
            user = user,
            weekPlan = weekPlan,
            student = student,
            intervalsByYear = intervalsByYear,
            groupsByYear = groupsByYear,
            absencesByYear = absencesByYear,
            dayStudentCountsByYear = dayStudentCountsByYear,
            lessonStudentCountsByYear = lessonStudentCountsByYear,
            lessonStudentBySlotByYear = lessonStudentBySlotByYear,
            totalDayStudentCount = totalDayStudentCount,
            totalLessonStudentCount = totalLessonStudentCount,
            totalLessonStudentBySlot = totalLessonStudentBySlot,
        )
    }

    fun generateJournalWeek(
        date: LocalDate,
        weekPlan: List<List<Subject>>,
    ): JournalWeek {
        val monday = date.minus(date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val nowDate =
            Clock.System
                .now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
        val days = mutableListOf<JournalDay>()
        weekPlan.forEachIndexed { dayIndex, plan ->
            val dayDate = monday.plus(dayIndex, DateTimeUnit.DAY)
            val dayRnd = Random.nextInt(100)
            val dayNotes =
                when {
                    dayRnd < 25 -> {
                        listOf(
                            JournalNote(
                                description =
                                    listOf(
                                        "Die Programmier-AG muss heute leider ausfallen.",
                                        "Die Informatik-AG muss heute leider ausfallen.",
                                        "Die Robotik-AG muss heute leider ausfallen.",
                                        "Heute findet ab 15:00 Uhr der Nachschreibetermin im Zimmer R100 statt.",
                                        "Diese Woche entfällt der Nachschreibetermin.",
                                        "Aufgrund einer Schulveranstaltung kann es heute vermehrt zu Ausfällen kommen.",
                                    ).random(),
                            ),
                        )
                    }

                    dayRnd < 40 -> {
                        listOf(
                            JournalNote(
                                description =
                                    listOf(
                                        "Die Programmier-AG muss heute leider ausfallen.",
                                        "Die Informatik-AG muss heute leider ausfallen.",
                                        "Die Robotik-AG muss heute leider ausfallen.",
                                        "Heute findet ab 15 Uhr der Nachschreibetermin im Zimmer R100 statt.",
                                        "Diese Woche entfällt der Nachschreibetermin.",
                                        "Aufgrund einer Schulveranstaltung kann es heute vermehrt zu Ausfällen kommen.",
                                    ).random(),
                            ),
                            JournalNote(
                                description =
                                    listOf(
                                        "Heute ist der Fotograf in Mittagspause im Schulclub am Hauptstandort. Schülerinnen und Schüler, " +
                                            "die sich noch nicht fotografieren lassen konnten, haben nun die Chance, dies nachzuholen.",
                                        "Der Schulclub ist heute geschlossen.",
                                    ).random(),
                            ),
                        )
                    }

                    else -> {
                        emptyList()
                    }
                }
            var previousSubject: Subject? = null
            var previousNotes: List<JournalNote> = emptyList()
            var previousRoom: Room? = null
            val lessons =
                plan.mapIndexed { lessonIndex, subject ->
                    val slot = timeSlots[lessonIndex]
                    val isDoubleLesson = subject == previousSubject
                    val rndStatus = Random.nextInt(100)
                    val status =
                        if (dayDate < nowDate) {
                            when {
                                rndStatus < 90 -> "hold"
                                rndStatus < 98 -> "canceled"
                                else -> "initial"
                            }
                        } else if (dayDate > nowDate) {
                            when {
                                rndStatus < 85 -> "initial"
                                rndStatus < 92 -> "planned"
                                else -> "canceled"
                            }
                        } else {
                            when {
                                rndStatus < 70 -> "hold"
                                rndStatus < 80 -> "canceled"
                                else -> "planned"
                            }
                        }
                    val rndNote = Random.nextInt(100)
                    val notes =
                        when {
                            isDoubleLesson -> {
                                previousNotes
                            }

                            rndNote < 5 -> {
                                listOf(
                                    JournalNote(
                                        description = "Thema des Tests",
                                        type = JournalNoteType(name = "Test", color = "#27F54D"),
                                    ),
                                )
                            }

                            rndNote < 8 -> {
                                listOf(
                                    JournalNote(
                                        description = "Thema der Klassenarbeit",
                                        type = JournalNoteType(name = "Klassenarbeit", color = "#F54927"),
                                    ),
                                )
                            }

                            rndNote < 10 -> {
                                listOf(
                                    JournalNote(
                                        description = "In dieser Stunde findet irgendein besonderes Ereignis statt",
                                        type = JournalNoteType(name = "Ereignis"),
                                    ),
                                )
                            }

                            else -> {
                                emptyList()
                            }
                        }
                    val room =
                        if (isDoubleLesson) {
                            previousRoom!!
                        } else {
                            Room(id = lessonIndex, localId = "R${Random.nextInt(100, 300)}")
                        }
                    previousSubject = subject
                    previousNotes = notes
                    previousRoom = room

                    JournalLesson(
                        id = "demo-$dayIndex-$lessonIndex",
                        nr = (lessonIndex + 1).toString(),
                        status = status,
                        times =
                            listOf(
                                TimeTableTimeLesson(
                                    id = "time-${lessonIndex + 1}",
                                    nr = (lessonIndex + 1).toString(),
                                    from = slot.first,
                                    to = slot.second,
                                ),
                            ),
                        time =
                            TimeTableTimeLesson(
                                id = "time-${lessonIndex + 1}",
                                nr = (lessonIndex + 1).toString(),
                                from = slot.first,
                                to = slot.second,
                            ),
                        subject = subject,
                        teachers = subject.teachers,
                        rooms = listOf(room),
                        notes = notes,
                    )
                }
            days.add(
                JournalDay(
                    id = "day-$dayIndex",
                    date = dayDate.toString(),
                    lessons = lessons,
                    notes = dayNotes,
                ),
            )
        }
        val weekId = "${monday.year}-${monday.weekOfYear}"
        return JournalWeek(
            id = weekId,
            calendarYear = monday.year,
            nr = monday.weekOfYear,
            days = days,
        )
    }

    private fun generateNoSchoolDatesForYear(year: Year): List<String> {
        val yearStart = LocalDate.parse(year.from)
        return listOf(0 to 10, 72 to 12, 143 to 12, 192 to 12, 243 to 10, 286 to 2, 339 to 26)
            .flatMap { (offset, days) -> (0 until days).map { yearStart.plus(offset + it, DateTimeUnit.DAY).toString() } }
    }

    private fun generateIntervalsForYear(year: Year): List<Interval> {
        val secondHalfStart = LocalDate.parse(year.from).plus(6, DateTimeUnit.MONTH)
        val firstHalfEnd = secondHalfStart.minus(1, DateTimeUnit.DAY)

        val firstId = year.id * 10 + 1
        val secondId = year.id * 10 + 2
        val allIds = listOf(firstId.toString(), secondId.toString())

        return listOf(
            Interval(
                id = firstId,
                name = "1.HJ ${year.name}",
                type = "half_year",
                from = year.from,
                to = firstHalfEnd.toString(),
                editableTo = firstHalfEnd.toString(),
                intervalIds = allIds,
                yearId = year.id,
            ),
            Interval(
                id = secondId,
                name = "2.HJ ${year.name}",
                type = "half_year",
                from = secondHalfStart.toString(),
                to = year.to,
                editableTo = year.to,
                intervalIds = allIds,
                yearId = year.id,
            ),
        )
    }

    private fun generateAttendanceData(isCurrentYear: Boolean): DemoAttendanceData {
        val schoolDays = if (isCurrentYear) Random.nextInt(72, 138) else Random.nextInt(170, 196)
        val lessonsPerDay = Random.nextInt(5, 8)
        val lessonCount = (schoolDays * lessonsPerDay + Random.nextInt(-8, 13)).coerceAtLeast(1)

        val notPresentDaysWithAbsence = if (isCurrentYear) Random.nextInt(1, 8) else Random.nextInt(2, 13)
        val notPresentDaysWithoutAbsence = Random.nextInt(0, if (isCurrentYear) 3 else 5)

        var notPresentLessonsWithAbsence =
            (notPresentDaysWithAbsence * lessonsPerDay + Random.nextInt(0, lessonsPerDay + 2))
                .coerceAtMost(lessonCount - 1)
        var notPresentLessonsWithoutAbsence =
            (notPresentDaysWithoutAbsence * lessonsPerDay + Random.nextInt(0, 4))
                .coerceAtMost(lessonCount - 1)
        if (notPresentLessonsWithAbsence + notPresentLessonsWithoutAbsence >= lessonCount) {
            notPresentLessonsWithoutAbsence =
                (lessonCount - notPresentLessonsWithAbsence - 1)
                    .coerceAtLeast(0)
        }
        if (notPresentLessonsWithAbsence + notPresentLessonsWithoutAbsence >= lessonCount) {
            notPresentLessonsWithAbsence = (lessonCount - 1).coerceAtLeast(0)
            notPresentLessonsWithoutAbsence = 0
        }

        return DemoAttendanceData(
            schoolDays = schoolDays,
            lessonCount = lessonCount,
            notPresentDaysWithAbsence = notPresentDaysWithAbsence,
            notPresentDaysWithoutAbsence = notPresentDaysWithoutAbsence,
            notPresentLessonsWithAbsence = notPresentLessonsWithAbsence,
            notPresentLessonsWithoutAbsence = notPresentLessonsWithoutAbsence,
            tooLateSum = Random.nextInt(0, if (isCurrentYear) 8 else 16),
            tooEarlySum = Random.nextInt(0, if (isCurrentYear) 4 else 9),
            missingHomeworkSum = Random.nextInt(0, if (isCurrentYear) 5 else 13),
            missingEquipmentSum = Random.nextInt(0, if (isCurrentYear) 4 else 9),
        )
    }

    private fun DemoAttendanceData.toDayStudentCount(student: Student): JournalDayStudentCount =
        JournalDayStudentCount(
            count = schoolDays,
            lessonsCount = lessonCount.toString(),
            notPresentCount = notPresentDaysWithAbsence + notPresentDaysWithoutAbsence,
            notPresentWithAbsenceCount = notPresentDaysWithAbsence,
            notPresentWithoutAbsenceCount = notPresentDaysWithoutAbsence,
            studentId = student.id,
            student = student,
        )

    private fun DemoAttendanceData.toLessonStudentCount(student: Student): JournalLessonStudentCount =
        JournalLessonStudentCount(
            count = lessonCount,
            notPresentCount = notPresentLessonsWithAbsence + notPresentLessonsWithoutAbsence,
            notPresentWithAbsenceCount = notPresentLessonsWithAbsence,
            tooLateSum = tooLateSum,
            tooEarlySum = tooEarlySum,
            missingHomeworkSum = missingHomeworkSum,
            missingEquipmentSum = missingEquipmentSum,
            studentId = student.id,
            student = student,
        )

    private fun generateLessonStudentBySlot(
        student: Student,
        weekPlan: List<List<Subject>>,
        attendanceData: DemoAttendanceData,
    ): List<JournalLessonStudentBySlot> {
        val totalMissing = attendanceData.notPresentLessonsWithAbsence + attendanceData.notPresentLessonsWithoutAbsence
        return weekPlan.flatMapIndexed { weekday, lessons ->
            List(lessons.size) { lessonIndex ->
                val count = (attendanceData.schoolDays / 5 + Random.nextInt(-2, 3)).coerceAtLeast(1)
                val notPresentCount =
                    ((count * totalMissing.toFloat() / attendanceData.lessonCount).toInt() + Random.nextInt(0, 2))
                        .coerceIn(0, count)
                val withAbsence =
                    if (totalMissing == 0) {
                        0
                    } else {
                        (notPresentCount * attendanceData.notPresentLessonsWithAbsence.toFloat() / totalMissing).toInt()
                    }
                JournalLessonStudentBySlot(
                    studentId = student.id,
                    weekday = weekday + 1,
                    lessonNr = (lessonIndex + 1).toString(),
                    count = count,
                    presentCount = count - notPresentCount,
                    notPresentCount = notPresentCount,
                    notPresentWithAbsenceCount = withAbsence,
                    notPresentWithoutAbsenceCount = notPresentCount - withAbsence,
                )
            }
        }
    }

    private fun generateAbsencesForYear(
        year: Year,
        student: Student,
        subjects: List<Subject>,
        weekPlan: List<List<Subject>>,
        nowDate: LocalDate,
    ): List<Absence> {
        val fromDate = LocalDate.parse(year.from)
        val toDate = LocalDate.parse(year.to)
        val teacherPool = subjects.flatMap { it.teachers.orEmpty() }

        fun lessonTime(lessonIndex: Int): Pair<String, String> {
            val safeLessonIndex = lessonIndex.coerceIn(0, timeSlots.lastIndex)
            val slot = timeSlots[safeLessonIndex]
            return "${slot.first}:00" to "${slot.second}:00"
        }

        fun randomSchoolDay(): LocalDate {
            val span = fromDate.daysUntil(toDate).coerceAtLeast(1)
            var date = fromDate.plus(Random.nextInt(span + 1), DateTimeUnit.DAY)
            while (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY) {
                date = date.plus(1, DateTimeUnit.DAY)
                if (date > toDate) date = date.minus(3, DateTimeUnit.DAY)
            }
            return date
        }

        fun addSchoolDays(
            date: LocalDate,
            days: Int,
        ): LocalDate {
            var current = date
            var remaining = days
            while (remaining > 0) {
                current = current.plus(1, DateTimeUnit.DAY)
                if (current.dayOfWeek != DayOfWeek.SATURDAY && current.dayOfWeek != DayOfWeek.SUNDAY) {
                    remaining--
                }
            }
            return current
        }

        val entries = mutableListOf<Absence>()
        val entriesCount = Random.nextInt(20, 30)
        repeat(entriesCount) { index ->
            val id = (year.id * 1000) + index + 1
            val teacher = teacherPool.random()

            val kindRoll = Random.nextInt(100)
            val startDate = randomSchoolDay()
            val from: String
            val to: String
            when {
                kindRoll < 40 -> {
                    val duration =
                        when (Random.nextInt(100)) {
                            in 0..61 -> 1
                            in 62..89 -> 2
                            else -> 3
                        }
                    var endDate = addSchoolDays(startDate, duration - 1)
                    if (endDate > toDate) endDate = toDate
                    from = "$startDate 00:00:00"
                    to = "$endDate 23:59:59"
                }

                kindRoll < 70 -> {
                    val dayIndex = startDate.dayOfWeek.isoDayNumber.let { (it - 1).coerceIn(0, 4) }
                    val lessonsPerDay = weekPlan.getOrNull(dayIndex)?.size ?: 6
                    val startLessonUpperBound = (lessonsPerDay - 1).coerceAtLeast(1)
                    val startLesson = Random.nextInt(0, startLessonUpperBound)
                    val endLesson = (startLesson + Random.nextInt(1, 4)).coerceAtMost(lessonsPerDay - 1)
                    val (startTime, _) = lessonTime(startLesson)
                    val (_, endTime) = lessonTime(endLesson)
                    from = "$startDate $startTime"
                    to = "$startDate $endTime"
                }

                else -> {
                    val dayIndex = startDate.dayOfWeek.isoDayNumber.let { (it - 1).coerceIn(0, 4) }
                    val lessonsPerDay = weekPlan.getOrNull(dayIndex)?.size ?: 6
                    val lesson = Random.nextInt(0, lessonsPerDay.coerceAtLeast(1))
                    val (startTime, endTime) = lessonTime(lesson)
                    from = "$startDate $startTime"
                    to = "$startDate $endTime"
                }
            }

            val typeName =
                if (kindRoll >= 40) {
                    "Schulveranstaltung"
                } else {
                    when (Random.nextInt(100)) {
                        in 0..59 -> "Krank"
                        in 60..84 -> "Schulveranstaltung"
                        else -> "Entschuldigt"
                    }
                }

            val absenceType =
                AbsenceType(
                    id = 0,
                    name = typeName,
                    default = 0,
                    editableAs = "absence",
                )

            val recordedDate = startDate.minus(Random.nextInt(0, 3), DateTimeUnit.DAY)
            val recordedAt = "$recordedDate ${listOf("07:10:00", "07:25:00", "08:05:00", "12:15:00").random()}"
            val confirmed = Random.nextInt(100) < 82
            val verificationRecordedAt =
                if (confirmed) {
                    "$startDate ${listOf("08:00:00", "10:20:00", "13:45:00").random()}"
                } else {
                    null
                }

            entries.add(
                Absence(
                    id = id,
                    from = from,
                    to = to,
                    recordedAt = recordedAt,
                    type = absenceType,
                    teacher = teacher,
                    student = student,
                    verification =
                        AbsenceVerification(
                            id = id.toString(),
                            confirmed = confirmed,
                            recordedAt = verificationRecordedAt,
                            teacher = teacher,
                        ),
                ),
            )
        }

        if (nowDate in fromDate..toDate) {
            fun toSchoolDay(date: LocalDate): LocalDate {
                var result = date
                if (result.dayOfWeek == DayOfWeek.SATURDAY) result = result.plus(2, DateTimeUnit.DAY)
                if (result.dayOfWeek == DayOfWeek.SUNDAY) result = result.plus(1, DateTimeUnit.DAY)
                if (result < fromDate) result = fromDate
                if (result > toDate) result = toDate
                while (result.dayOfWeek == DayOfWeek.SATURDAY || result.dayOfWeek == DayOfWeek.SUNDAY) {
                    result = result.minus(1, DateTimeUnit.DAY)
                    if (result < fromDate) {
                        result = result.plus(3, DateTimeUnit.DAY)
                    }
                }
                return result
            }

            val teacher = teacherPool.random()
            val referenceDate = toSchoolDay(nowDate)
            val fullDayDuration = Random.nextInt(1, 3)
            var fullDayTo = addSchoolDays(referenceDate, fullDayDuration - 1)
            if (fullDayTo > toDate) fullDayTo = toDate

            val ensuredIdBase = year.id * 1000 + entriesCount + 200
            entries.add(
                Absence(
                    id = ensuredIdBase,
                    from = "$referenceDate 00:00:00",
                    to = "$fullDayTo 23:59:59",
                    recordedAt = "${referenceDate.minus(1, DateTimeUnit.DAY)} 07:20:00",
                    type = AbsenceType(id = 1, name = "Krankheit", default = 0, editableAs = "absence"),
                    teacher = teacher,
                    student = student,
                    verification =
                        AbsenceVerification(
                            id = ensuredIdBase.toString(),
                            confirmed = true,
                            recordedAt = "$referenceDate 08:00:00",
                            teacher = teacher,
                        ),
                ),
            )

            val monday = referenceDate.minus(referenceDate.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)

            fun pickSchoolDayForPartial(): LocalDate {
                var day = monday.plus(Random.nextInt(0, 5), DateTimeUnit.DAY)
                if (day < fromDate) day = fromDate
                if (day > toDate) day = toDate
                var tries = 0
                while (day in referenceDate..fullDayTo && tries < 6) {
                    day = day.plus(1, DateTimeUnit.DAY)
                    if (day.dayOfWeek == DayOfWeek.SATURDAY || day.dayOfWeek == DayOfWeek.SUNDAY || day > toDate) {
                        day = monday.plus(Random.nextInt(0, 5), DateTimeUnit.DAY)
                    }
                    tries++
                }
                while (day.dayOfWeek == DayOfWeek.SATURDAY || day.dayOfWeek == DayOfWeek.SUNDAY) {
                    day = day.minus(1, DateTimeUnit.DAY)
                }
                if (day < fromDate) return fromDate
                if (day > toDate) return toDate
                return day
            }

            fun addPartialAbsence(
                id: Int,
                date: LocalDate,
                forceMultiHour: Boolean = false,
            ) {
                val lessonsPerDay = weekPlan.getOrNull((date.dayOfWeek.isoDayNumber - 1).coerceIn(0, 4))?.size ?: 6
                val lessonIndex =
                    if (forceMultiHour) {
                        val upperBound = (lessonsPerDay - 1).coerceAtLeast(1)
                        Random.nextInt(0, upperBound)
                    } else {
                        Random.nextInt(0, lessonsPerDay.coerceAtLeast(1))
                    }
                val endLessonIndex =
                    if (forceMultiHour) {
                        (lessonIndex + Random.nextInt(1, 3)).coerceAtMost(lessonsPerDay - 1)
                    } else {
                        (lessonIndex + Random.nextInt(0, 2)).coerceAtMost(lessonsPerDay - 1)
                    }
                val (fromTime, _) = lessonTime(lessonIndex)
                val (_, toTime) = lessonTime(endLessonIndex)
                entries.add(
                    Absence(
                        id = id,
                        from = "$date $fromTime",
                        to = "$date $toTime",
                        recordedAt = "$date 07:25:00",
                        type = AbsenceType(id = 2, name = "Schulveranstaltung", default = 0, editableAs = "absence"),
                        teacher = teacher,
                        student = student,
                    ),
                )
            }

            addPartialAbsence(ensuredIdBase + 1, pickSchoolDayForPartial(), forceMultiHour = true)
        }

        return entries.sortedByDescending { it.from }
    }
}
