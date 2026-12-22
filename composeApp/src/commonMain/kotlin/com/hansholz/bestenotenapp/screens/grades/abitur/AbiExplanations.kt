package com.hansholz.bestenotenapp.screens.grades.abitur

import kotlin.math.roundToInt

val abiInfoTitles = listOf("Abitur-Prognose", "Kurse", "Prüfungen", "Zielrechner")

fun abiInfoSections(
    index: Int,
    rules: AbiRuleSet,
    exams: List<AbiExam>,
): List<Pair<String, String>> =
    when (index) {
        0 -> {
            listOf(
                "Gesamtpunkte" to "Die Abiturnote ergibt sich aus höchstens 900 Punkten: Block I aus deinen Kursen (bis 600) und Block II aus den Prüfungen (bis 300).",
                "Bestehen" to
                    "Du brauchst mindestens 300 Punkte, davon mindestens 200 in Block I und 100 in Block II. Dazu kommen Regeln für Kurse unter 5 Punkten, die unter „Hinweise“ geprüft werden.",
                "Notenstufen" to listOf(10, 15, 20, 25, 30, 35).joinToString(" · ") { "${formatTenths(it)} ab ${abiThreshold(it)}" } + " · 4,0 ab 300 Punkten",
                "Prognose" to "Halbjahre und Prüfungen ohne Noten werden aus deinem bisherigen Schnitt geschätzt, bis du eigene Werte einträgst oder planst.",
                "Regeln" to
                    "${rules.name}: " +
                    if (rules.exact) {
                        "Die Regeln sind vollständig umgesetzt."
                    } else {
                        "Es werden vereinfachte Regeln verwendet, das Ergebnis ist eine Orientierung. Das Bundesland lässt sich in den Einstellungen ändern."
                    },
            )
        }

        1 -> {
            listOfNotNull(
                "Halbjahre" to "Q1 bis Q4 sind die vier Halbjahre der Qualifikationsphase. Die Punkte sind deine Halbjahresergebnisse aus den eingetragenen Noten.",
                "Einbringen" to
                    "Für Block I werden ${if (rules.minCourses == rules.courses) "${rules.courses}" else "${rules.minCourses} bis ${rules.courses}"} Kurse eingebracht. " +
                    "Der Rechner wählt die Kombination mit dem besten Ergebnis. Tippe einen Kurs an, um ihn selbst ein- oder auszuschließen.",
                "Pflichtkurse" to
                    "Alle Kurse deiner Prüfungsfächer müssen eingebracht werden." +
                    if (rules.requirements.isNotEmpty()) " Außerdem: " + rules.requirements.joinToString { "${it.courses} Kurse ${it.label}" } + "." else "",
                if (rules.doubledLks > 0) {
                    "Leistungskurse" to
                        "Die Kurse von ${rules.doubledLks} Leistungskursen zählen doppelt und sind mit „2×“ markiert" +
                        if (rules.lkDoubleOptional) ", sofern das dein Ergebnis verbessert." else "."
                } else {
                    null
                },
                "Unterkurse" to
                    "Höchstens ${rules.maxUnder(rules.courses)} eingebrachte Kurse dürfen unter 5 Punkten liegen" +
                    (rules.maxUnderLk?.let { ", davon höchstens $it in Leistungskursen" } ?: "") +
                    ". Ein Kurs mit 0 Punkten verhindert die Zulassung.",
                "Block I" to "Eingebrachte Punkte × 40 ÷ Anzahl der Kurse, doppelt gewertete Kurse zählen dabei zweimal.",
                "Planen" to "Halte einen Kurs gedrückt oder klicke ihn mit rechts an, um Punkte für ein offenes Halbjahr einzuplanen.",
            )
        }

        2 -> {
            listOfNotNull(
                "Prüfungsfächer" to
                    "Du legst ${rules.examCount} Prüfungen ab. P1 bis P${rules.lkCount} sind deine Leistungskurse, die übrigen wählst du selbst." +
                    if (rules.fifthOptional) " Die fünfte Prüfung ist freiwillig." else "",
                "Schriftlich und mündlich" to
                    "P1 bis P${rules.writtenExams} werden schriftlich geprüft, die übrigen mündlich. Ein Fach kann nur einmal Prüfungsfach sein.",
                exams
                    .filter { it.part != null }
                    .takeIf { it.isNotEmpty() }
                    ?.let { partExams ->
                        "Prüfungsteile" to
                            partExams.joinToString(" ") { exam ->
                                "${exam.label}: schriftlicher Teil und ${exam.part!!.first} (${(exam.part.second * 100).roundToInt()} %)."
                            }
                    },
                "Vorgaben" to
                    "Deine Prüfungsfächer müssen zusammen alle drei Aufgabenfelder abdecken: sprachlich-künstlerisch, " +
                    "gesellschaftswissenschaftlich und mathematisch-naturwissenschaftlich." +
                    (if (rules.religionCoversSocial) " Religion oder Ethik zählt dabei für das gesellschaftswissenschaftliche Feld." else "") +
                    (if (rules.examRequirements.isNotEmpty()) " Außerdem Pflicht: ${rules.examRequirements.joinToString { it.first }}." else "") +
                    (
                        if (rules.sportExam) {
                            ""
                        } else if (rules.id == "SN") {
                            " Sport kann nur als Leistungskurs Prüfungsfach sein."
                        } else {
                            " Sport ist kein Prüfungsfach."
                        }
                    ) +
                    (rules.p3Groups?.let { groups -> " P3 muss aus ${groups.joinToString { it.label }} stammen." } ?: ""),
                "Zusatzprüfung" to
                    "In schriftlichen Fächern kannst du dich freiwillig zusätzlich mündlich prüfen lassen. Die schriftliche Note zählt dann doppelt, die mündliche einfach. Das lohnt sich vor allem, wenn die schriftliche Prüfung schlechter als erwartet war.",
                "Wertung" to
                    "Jede Prüfung zählt ${300 / (exams.size * 15)}-fach. Mindestens ${rules.minGoodExams} Prüfungen müssen 5 Punkte erreichen" +
                    (if (rules.goodExamsLk > 0) ", davon ${rules.goodExamsLk} in einem Leistungskurs" else "") +
                    ". Eine Prüfung mit 0 Punkten führt zum Nichtbestehen.",
                if (rules.examCount == 5) {
                    "Besondere Lernleistung" to
                        "Statt P5 kannst du eine eigene Arbeit mit Kolloquium einbringen. " +
                        if (rules.bellWrittenDouble) "Die Arbeit zählt doppelt, das Kolloquium einfach." else "Das Kolloquium zählt doppelt, die Arbeit einfach."
                } else {
                    null
                },
            )
        }

        else -> {
            listOf(
                "Benötigter Schnitt" to
                    "Für jede Note siehst du, welchen Punkteschnitt du in allen noch offenen Halbjahren und Prüfungen erreichen musst. Eingetragene und geplante Werte bleiben dabei fest.",
                "Bereits sicher" to "Die Note erreichst du selbst dann, wenn alle offenen Werte 0 Punkte wären.",
                "Nicht erreichbar" to "Auch mit 15 Punkten in allen offenen Werten reicht es nicht mehr.",
            )
        }
    }
