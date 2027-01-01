package com.hansholz.bestenotenapp.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.login_choose_student_confirm
import bestenotenapp.composeapp.generated.resources.login_choose_student_title
import com.hansholz.bestenotenapp.api.models.Student
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChooseStudentDialog(
    visible: Boolean,
    students: List<Student>,
    currentStudent: String? = null,
    onDismissRequest: () -> Unit = {},
    onChoose: (String) -> Unit,
) {
    val vibrator = rememberEnhancedVibrator()

    var selectedStudent by remember(visible, currentStudent) { mutableStateOf(currentStudent.orEmpty()) }
    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            EnhancedButton(
                onClick = { if (currentStudent == null) onChoose(selectedStudent) else onDismissRequest() },
                enabled = selectedStudent.isNotEmpty(),
            ) {
                Text(stringResource(if (currentStudent == null) Res.string.login_choose_student_confirm else Res.string.action_close))
            }
        },
        title = {
            Text(
                text = stringResource(Res.string.login_choose_student_title),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        },
        text = {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier.scrollableEdgeFade(listState),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                students.forEachIndexed { index, student ->
                    item {
                        PreferenceItem(
                            title = listOfNotNull(student.forename, student.name).joinToString(" ").ifBlank { student.id.toString() },
                            position =
                                when {
                                    students.size == 1 -> PreferencePosition.Single
                                    index == 0 -> PreferencePosition.Top
                                    index == students.lastIndex -> PreferencePosition.Bottom
                                    else -> PreferencePosition.Middle
                                },
                            onClick = {
                                if (currentStudent == null) selectedStudent = student.id.toString() else onChoose(student.id.toString())
                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                            },
                            trailingContent = {
                                RadioButton(
                                    selected = student.id.toString() == selectedStudent,
                                    onClick = null,
                                    modifier = Modifier.semantics { selected = student.id.toString() == selectedStudent },
                                )
                            },
                            backgroundColor = colorScheme.surfaceContainerLow,
                        )
                    }
                }
            }
        },
    )
}
