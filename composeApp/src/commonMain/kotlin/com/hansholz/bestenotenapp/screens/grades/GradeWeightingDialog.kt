package com.hansholz.bestenotenapp.screens.grades

import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.action_reset
import bestenotenapp.composeapp.generated.resources.grades_weighting_assessment_types
import bestenotenapp.composeapp.generated.resources.grades_weighting_automatic_exam_share
import bestenotenapp.composeapp.generated.resources.grades_weighting_categories
import bestenotenapp.composeapp.generated.resources.grades_weighting_current_average
import bestenotenapp.composeapp.generated.resources.grades_weighting_decrease
import bestenotenapp.composeapp.generated.resources.grades_weighting_exams
import bestenotenapp.composeapp.generated.resources.grades_weighting_increase
import bestenotenapp.composeapp.generated.resources.grades_weighting_invalid_sum
import bestenotenapp.composeapp.generated.resources.grades_weighting_other
import bestenotenapp.composeapp.generated.resources.grades_weighting_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Balance
import com.composables.icons.materialsymbols.rounded.Remove
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedBasicTextField
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedFilterChip
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.preferenceShape
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.resolve
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GradeWeightingDialog(
    visible: Boolean,
    subjectTitle: String,
    collections: List<GradeCollection>,
    level: Level?,
    weighting: GradeAverageCalculator.SubjectWeightingConfig,
    useWeightingInsteadOfPercent: Boolean,
    onDismissRequest: () -> Unit,
    onCategoryWeightChanged: (categoryId: Int, weight: Int) -> Unit,
    onTypeCategoryChanged: (typeName: String, categoryId: Int) -> Unit,
    onResetToDefault: () -> Unit,
) {
    val gradeAverageCalculator = remember { GradeAverageCalculator() }
    val typeNames = remember(collections) { gradeAverageCalculator.subjectTypeNames(collections) }
    val averageResult =
        remember(collections, level, weighting, useWeightingInsteadOfPercent) {
            gradeAverageCalculator.calculateSubjectAverage(
                collections = collections,
                weighting = weighting,
                useWeightingInsteadOfPercent = useWeightingInsteadOfPercent,
                level = level,
            )
        }

    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        icon = { Icon(MaterialSymbols.Rounded.Balance, null) },
        title = { Text(stringResource(Res.string.grades_weighting_title, subjectTitle)) },
        modifier = Modifier.width(IntrinsicSize.Min).widthIn(min = 460.dp),
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.grades_weighting_current_average, gradeAverageCalculator.formatAverageLabel(averageResult, LocalFormats.current).resolve()),
                    color = colorScheme.onSurface.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                )
                EnhancedAnimatedVisibility(
                    visible = !useWeightingInsteadOfPercent && !averageResult.ignoreWeightingValidation && averageResult.weightsSum != 100,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = stringResource(Res.string.grades_weighting_invalid_sum),
                        color = colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
                EnhancedAnimatedVisibility(
                    visible = weighting.examShareByCount,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = stringResource(Res.string.grades_weighting_automatic_exam_share),
                        color = colorScheme.onSurfaceVariant,
                        style = typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
                Text(
                    text = stringResource(Res.string.grades_weighting_categories),
                    modifier = Modifier.padding(top = 8.dp),
                    style = typography.titleMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    WeightingItem(PreferencePosition.Top) {
                        WeightControlRow(
                            label = stringResource(Res.string.grades_weighting_exams),
                            value = weighting.examWeight,
                            useWeightingInsteadOfPercent = useWeightingInsteadOfPercent,
                            onValueChange = { onCategoryWeightChanged(GradeAverageCalculator.CATEGORY_EXAM, it) },
                        )
                    }
                    WeightingItem(PreferencePosition.Bottom) {
                        WeightControlRow(
                            label = stringResource(Res.string.grades_weighting_other),
                            value = weighting.otherWeight,
                            useWeightingInsteadOfPercent = useWeightingInsteadOfPercent,
                            onValueChange = { onCategoryWeightChanged(GradeAverageCalculator.CATEGORY_OTHER, it) },
                        )
                    }
                }
                if (typeNames.isNotEmpty()) {
                    Text(
                        text = stringResource(Res.string.grades_weighting_assessment_types),
                        style = typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        typeNames.forEachIndexed { index, typeName ->
                            WeightingItem(
                                when {
                                    typeNames.size == 1 -> PreferencePosition.Single
                                    index == 0 -> PreferencePosition.Top
                                    index == typeNames.lastIndex -> PreferencePosition.Bottom
                                    else -> PreferencePosition.Middle
                                },
                            ) {
                                TypeCategoryRow(
                                    typeName = typeName,
                                    selectedCategory = weighting.categoryFor(typeName),
                                    onCategorySelected = { onTypeCategoryChanged(typeName, it) },
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(
                onClick = onResetToDefault,
            ) {
                Text(stringResource(Res.string.action_reset))
            }
        },
        confirmButton = {
            EnhancedButton(
                onClick = onDismissRequest,
            ) {
                Text(stringResource(Res.string.action_close))
            }
        },
    )
}

@Composable
private fun WeightingItem(
    position: PreferencePosition,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = position.preferenceShape(),
        color = colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
    ) {
        Box(Modifier.padding(horizontal = 8.dp)) { content() }
    }
}

@Composable
private fun WeightControlRow(
    label: String,
    value: Int,
    useWeightingInsteadOfPercent: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val step =
        remember(useWeightingInsteadOfPercent) {
            if (useWeightingInsteadOfPercent) 1 else 10
        }
    val textFieldState = rememberTextFieldState(value.toString())
    LaunchedEffect(value) {
        if ((textFieldState.text.toString().toIntOrNull() ?: 0) != value) textFieldState.setTextAndPlaceCursorAtEnd(value.toString())
    }
    LaunchedEffect(textFieldState.text) {
        val number = textFieldState.text.toString().toIntOrNull() ?: 0
        if (number != value) onValueChange(number)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(end = 25.dp).weight(1f),
            style = typography.bodyLarge,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            EnhancedIconButton(
                onClick = {
                    onValueChange((value - step).coerceAtLeast(0))
                },
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Remove,
                    contentDescription = "$label: ${stringResource(Res.string.grades_weighting_decrease)}",
                )
            }
            EnhancedBasicTextField(
                state = textFieldState,
                inputTransformation =
                    InputTransformation {
                        val number = asCharSequence().filter(Char::isDigit)
                        if (number.length > 3 || (number.toString().toIntOrNull() ?: 0) > 100) {
                            revertAllChanges()
                        } else if (number.length != length) {
                            replace(0, length, number)
                        }
                    },
                modifier =
                    Modifier.width(60.dp).semantics {
                        // TalkBack reads a content description instead of the typed text
                        if (getPlatform() == Platform.ANDROID) hintText = label else contentDescription = label
                    },
                textStyle =
                    typography.bodyLarge.copy(
                        textAlign = TextAlign.Center,
                        color = colorScheme.onSurfaceVariant,
                    ),
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                lineLimits = TextFieldLineLimits.SingleLine,
                cursorBrush = SolidColor(colorScheme.primary),
                outputTransformation = if (useWeightingInsteadOfPercent) null else OutputTransformation { append("%") },
            )
            EnhancedIconButton(
                onClick = {
                    onValueChange((value + step).coerceAtMost(100))
                },
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Add,
                    contentDescription = "$label: ${stringResource(Res.string.grades_weighting_increase)}",
                )
            }
        }
    }
}

@Composable
private fun TypeCategoryRow(
    typeName: String,
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = typeName,
            modifier = Modifier.weight(1f).padding(vertical = 8.dp).padding(end = 20.dp),
            style = typography.bodyLarge,
        )
        Row(
            modifier = Modifier.width(IntrinsicSize.Max),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EnhancedFilterChip(
                selected = selectedCategory == GradeAverageCalculator.CATEGORY_EXAM,
                onClick = { onCategorySelected(GradeAverageCalculator.CATEGORY_EXAM) },
                label = { Text(stringResource(Res.string.grades_weighting_exams)) },
            )
            Spacer(Modifier.width(8.dp))
            EnhancedFilterChip(
                selected = selectedCategory == GradeAverageCalculator.CATEGORY_OTHER,
                onClick = { onCategorySelected(GradeAverageCalculator.CATEGORY_OTHER) },
                label = { Text(stringResource(Res.string.grades_weighting_other)) },
            )
        }
    }
}

data class SubjectWeightingDialogState(
    val subjectTitle: String,
    val subjectKey: String,
    val subjectCollections: List<GradeCollection>,
)
