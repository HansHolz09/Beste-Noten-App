package com.hansholz.bestenotenapp.screens.timetable

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.timetable_absence_confirmed
import bestenotenapp.composeapp.generated.resources.timetable_absence_confirmed_at
import bestenotenapp.composeapp.generated.resources.timetable_absence_confirmed_date_unknown
import bestenotenapp.composeapp.generated.resources.timetable_absence_created
import bestenotenapp.composeapp.generated.resources.timetable_absence_created_at
import bestenotenapp.composeapp.generated.resources.timetable_absence_created_at_by
import bestenotenapp.composeapp.generated.resources.timetable_absence_created_by
import bestenotenapp.composeapp.generated.resources.timetable_absence_not_confirmed
import bestenotenapp.composeapp.generated.resources.timetable_absence_period
import bestenotenapp.composeapp.generated.resources.timetable_absence_period_dates_and_times
import bestenotenapp.composeapp.generated.resources.timetable_absence_period_day
import bestenotenapp.composeapp.generated.resources.timetable_absence_period_days
import bestenotenapp.composeapp.generated.resources.timetable_absence_period_times
import bestenotenapp.composeapp.generated.resources.timetable_absence_status
import bestenotenapp.composeapp.generated.resources.timetable_absence_status_excused
import bestenotenapp.composeapp.generated.resources.timetable_absence_status_pending
import bestenotenapp.composeapp.generated.resources.timetable_absence_status_unexcused
import bestenotenapp.composeapp.generated.resources.timetable_absence_verification_note
import bestenotenapp.composeapp.generated.resources.unknown
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.How_to_reg
import com.hansholz.bestenotenapp.api.models.Absence
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.LocalShowTeachersWithFirstname
import com.hansholz.bestenotenapp.utils.formateDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbsenceInfoDialog(
    visible: MutableState<Boolean>,
    absence: Absence,
) {
    val showTeachersWithFirstname by LocalShowTeachersWithFirstname.current

    EnhancedAlertDialog(
        visible = visible.value,
        onDismissRequest = { visible.value = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    visible.value = false
                },
            ) {
                Text(stringResource(Res.string.action_close))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.How_to_reg, null) },
        title = { Text(absence.type.name, color = colorScheme.error) },
        text = {
            val scrollState = rememberScrollState()
            Text(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                            append(stringResource(Res.string.timetable_absence_period) + " ")
                        }
                        append(
                            if (absence.from.takeLast(8).take(5) == "00:00" && absence.to.takeLast(8).take(5) == "23:59") {
                                if (absence.from.take(10) == absence.to.take(10)) {
                                    stringResource(Res.string.timetable_absence_period_day, formateDate(absence.from.take(10)))
                                } else {
                                    stringResource(
                                        Res.string.timetable_absence_period_days,
                                        formateDate(absence.from.take(10)),
                                        formateDate(absence.to.take(10)),
                                    )
                                }
                            } else if (absence.from.take(10) == absence.to.take(10)) {
                                stringResource(
                                    Res.string.timetable_absence_period_times,
                                    formateDate(absence.from.take(10)),
                                    absence.from.takeLast(8).take(5),
                                    absence.to.takeLast(8).take(5),
                                )
                            } else {
                                stringResource(
                                    Res.string.timetable_absence_period_dates_and_times,
                                    formateDate(absence.from.take(10)),
                                    absence.from.takeLast(8).take(5),
                                    formateDate(absence.to.take(10)),
                                    absence.to.takeLast(8).take(5),
                                )
                            },
                        )
                        absence.status?.let { status ->
                            val localizedStatus =
                                when (status) {
                                    "excused" -> stringResource(Res.string.timetable_absence_status_excused)
                                    "pending" -> stringResource(Res.string.timetable_absence_status_pending)
                                    "unexcused" -> stringResource(Res.string.timetable_absence_status_unexcused)
                                    else -> status
                                }
                            withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                append("\n" + stringResource(Res.string.timetable_absence_status) + " ")
                            }
                            append(localizedStatus)
                        }
                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                            append("\n" + stringResource(Res.string.timetable_absence_created) + " ")
                        }
                        val teacher =
                            absence.teacher?.let {
                                listOfNotNull(if (showTeachersWithFirstname) it.forename else it.forename?.take(1)?.plus("."), it.name).joinToString(" ")
                            }
                        append(
                            if (absence.recordedAt != null) {
                                stringResource(
                                    if (teacher != null) Res.string.timetable_absence_created_at_by else Res.string.timetable_absence_created_at,
                                    formateDate(absence.recordedAt.take(10)),
                                    absence.recordedAt.takeLast(8).take(5),
                                    teacher.orEmpty(),
                                )
                            } else if (teacher != null) {
                                stringResource(Res.string.timetable_absence_created_by, teacher)
                            } else {
                                stringResource(Res.string.unknown)
                            },
                        )
                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                            append("\n" + stringResource(Res.string.timetable_absence_confirmed) + " ")
                        }
                        val verification = absence.verification
                        val verificationRecordedAt =
                            (absence.verificationRecordedAt ?: verification?.recordedAt)?.takeIf { it.isNotBlank() }
                        if (verificationRecordedAt != null || verification?.confirmed == true) {
                            append(
                                verificationRecordedAt?.let {
                                    stringResource(Res.string.timetable_absence_confirmed_at, formateDate(it.take(10)))
                                } ?: stringResource(Res.string.timetable_absence_confirmed_date_unknown),
                            )
                        } else {
                            append(stringResource(Res.string.timetable_absence_not_confirmed))
                        }
                        (absence.verificationNote ?: verification?.note)?.takeIf { it.isNotBlank() }?.let {
                            withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                append("\n" + stringResource(Res.string.timetable_absence_verification_note) + " ")
                            }
                            append(it)
                        }
                    },
                color = colorScheme.onSurface.copy(0.8f),
            )
        },
    )
}
