package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_drop_down
import com.composables.icons.materialsymbols.rounded.Cancel
import com.composables.icons.materialsymbols.rounded.Check_circle
import com.composables.icons.materialsymbols.rounded.Edit_calendar
import com.composables.icons.materialsymbols.rounded.Gavel
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Lightbulb
import com.composables.icons.materialsymbols.rounded.Radio_button_unchecked
import com.composables.icons.materialsymbols.rounded.Target
import com.composables.icons.materialsymbols.rounded.Warning
import com.composables.icons.materialsymbols.rounded.Workspace_premium
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSwitch
import com.hansholz.bestenotenapp.components.gradeQualityColor
import com.hansholz.bestenotenapp.components.onSecondaryClick
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.utils.roundToDecimals
import kotlin.math.roundToInt

@Composable
fun AbiIntroCard(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AbiCard("So funktioniert der Abiturrechner", MaterialSymbols.Rounded.Lightbulb, modifier, color = colorScheme.secondaryContainer.copy(0.7f)) {
        Text(
            text = "Aus deinen Halbjahresergebnissen und Prüfungen wird deine Abiturnote berechnet. Fehlende Werte werden geschätzt, bis du sie einträgst.",
            style = typography.bodyMedium,
        )
        AbiLegend()
        EnhancedButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
            Text("Verstanden")
        }
    }
}

@Composable
fun AbiSummaryCard(
    rules: AbiRuleSet,
    result: AbiResult,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tenths = abiTenths(result.total)
    val total by animateIntAsState(result.total)
    AbiCard("Abitur-Prognose", MaterialSymbols.Rounded.Workspace_premium, modifier, onInfo) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            EnhancedAnimatedContent(tenths, contentAlignment = Alignment.Center) { tenths ->
                Text(
                    text = tenths?.let(::formatTenths) ?: "Nicht bestanden",
                    fontFamily = FontFamilies.Sniglet,
                    fontSize = if (tenths != null) 56.sp else 32.sp,
                    color = colorScheme.primary,
                )
            }
            Text("$total von 900 Punkten", style = typography.titleSmall)
            Text(
                text =
                    when {
                        tenths == null -> "Noch ${300 - result.total} ${if (result.total == 299) "Punkt" else "Punkte"} bis zum Bestehen"
                        tenths > 10 -> (abiThreshold(tenths - 1) - result.total).let { "Noch $it ${if (it == 1) "Punkt" else "Punkte"} bis zur ${formatTenths(tenths - 1)}" }
                        else -> "Bestmögliche Note erreicht"
                    },
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 4.dp)) {
            AbiBlockProgress("Block I · Kurse", result.blockI, 600, Modifier.weight(1f))
            AbiBlockProgress("Block II · Prüfungen", result.blockII, 300, Modifier.weight(1f))
        }
        Text(
            text = rules.name + if (rules.exact) "" else " · vereinfachte Regeln",
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
        )
    }
}

@Composable
private fun AbiBlockProgress(
    label: String,
    value: Int,
    max: Int,
    modifier: Modifier = Modifier,
) {
    val animatedValue by animateIntAsState(value)
    val progress by animateFloatAsState(value / max.toFloat())
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = typography.labelMedium, color = colorScheme.onSurfaceVariant)
        Text("$animatedValue / $max", style = typography.titleSmall)
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun AbiWarningsCard(
    warnings: List<String>,
    modifier: Modifier = Modifier,
) {
    AbiCard("Hinweise", MaterialSymbols.Rounded.Warning, modifier, color = colorScheme.errorContainer.copy(0.7f)) {
        warnings.forEach { warning ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(MaterialSymbols.Rounded.Warning, null, Modifier.size(20.dp), tint = colorScheme.onErrorContainer)
                Text(warning, style = typography.bodyMedium, color = colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
fun AbiCoursesCard(
    rules: AbiRuleSet,
    subjects: List<AbiSubject>,
    result: AbiResult,
    onCourseClick: (String) -> Unit,
    onPlan: (String) -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AbiCard("Kurse", MaterialSymbols.Rounded.Edit_calendar, modifier, onInfo) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Fach", Modifier.weight(1f), style = typography.labelLarge)
            repeat(4) { Text("Q${it + 1}", Modifier.width(44.dp), textAlign = TextAlign.Center, style = typography.labelLarge) }
        }
        subjects.forEach { subject ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(subject.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (subject.isLk) "Leistungskurs" else subject.group.label,
                        style = typography.bodySmall,
                        color = if (subject.isLk) colorScheme.primary else colorScheme.onSurfaceVariant,
                    )
                }
                subject.courses.forEachIndexed { slot, course ->
                    val key = courseKey(subject.id, slot)
                    AbiCell(
                        text = course?.points?.let(::formatAbiPoints) ?: "–",
                        included = key in result.included,
                        mandatory = key in result.mandatory,
                        estimated = course?.source == PointSource.ESTIMATED,
                        planned = course?.source == PointSource.PLANNED,
                        doubled = subject.id in result.doubled && slot < rules.lkDoubledSlots,
                        modifier =
                            Modifier
                                .onSecondaryClick { onPlan(key) }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { if (course != null) onCourseClick(key) else onPlan(key) }
                                .semantics {
                                    onLongClick("Punkte planen") {
                                        onPlan(key)
                                        true
                                    }
                                    stateDescription =
                                        listOfNotNull(
                                            if (key in result.included) "eingebracht" else "nicht eingebracht",
                                            "Pflichtkurs".takeIf { key in result.mandatory },
                                            "geschätzt".takeIf { course?.source == PointSource.ESTIMATED },
                                            "geplant".takeIf { course?.source == PointSource.PLANNED },
                                        ).joinToString()
                                },
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Durchschnitt", Modifier.weight(1f), style = typography.labelLarge)
            repeat(4) { slot ->
                val courses = subjects.mapNotNull { it.courses[slot] }
                val average = if (courses.isEmpty()) "–" else formatAbiAverage(courses.map { it.points }.average())
                EnhancedAnimatedContent(average, Modifier.width(44.dp), contentAlignment = Alignment.Center) { average ->
                    Text(
                        text = average,
                        modifier = Modifier.fillMaxWidth().alpha(if (courses.any { it.source == PointSource.ESTIMATED }) 0.5f else 1f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        style = typography.labelLarge,
                        fontFamily = FontFamilies.Sniglet,
                    )
                }
            }
        }
    }
}

@Composable
fun AbiExamsCard(
    rules: AbiRuleSet,
    subjects: List<AbiSubject>,
    result: AbiResult,
    config: AbiConfig,
    onSubjectClick: (Int) -> Unit,
    onPointsClick: (Int, Int) -> Unit,
    onBellChange: (Boolean) -> Unit,
    controlsVisible: () -> Boolean,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val factor = 300 / (result.exams.size * 15)
    AbiCard("Prüfungen", MaterialSymbols.Rounded.Gavel, modifier, onInfo) {
        val lastExams = remember(rules.examCount) { arrayOfNulls<AbiExam>(rules.examCount) }
        repeat(rules.examCount) { index ->
            val currentExam = result.exams.getOrNull(index)
            if (currentExam != null && index < lastExams.size) lastExams[index] = currentExam
            val isOptional = currentExam == null && index == result.exams.size
            EnhancedAnimatedVisibility(currentExam != null) {
                val exam = currentExam ?: lastExams.getOrNull(index) ?: return@EnhancedAnimatedVisibility
                val isBell = config.bell && index == 4
                val examResult by animateIntAsState(exam.result)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(exam.label, Modifier.width(44.dp), style = typography.titleSmall, color = colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = !isBell) { onSubjectClick(index) },
                            ) {
                                EnhancedAnimatedContent(
                                    targetState = if (isBell) "Besondere Lernleistung" else exam.subjectId?.let { id -> subjects.find { it.id == id }?.name },
                                    modifier = Modifier.weight(1f, fill = false),
                                ) { name ->
                                    Text(
                                        text = name ?: "Fach wählen",
                                        color = if (name == null) colorScheme.primary else colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                EnhancedAnimatedVisibility(!isBell) {
                                    Icon(MaterialSymbols.Rounded.Arrow_drop_down, null)
                                }
                            }
                            val form =
                                when {
                                    isBell -> "Arbeit und Kolloquium"
                                    exam.part != null -> "schriftlich + ${exam.part.first}"
                                    exam.written -> "schriftlich"
                                    else -> "mündlich"
                                }
                            EnhancedAnimatedContent(form) { form ->
                                Text(
                                    text = "$form · ${if (exam.estimated) "≈ " else ""}${formatAbiPoints(exam.points)} P. × $factor",
                                    style = typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(examResult.toString(), fontFamily = FontFamilies.Sniglet, fontSize = 20.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                    val chips =
                        if (isBell) {
                            listOf(Triple("Arbeit", config.bellWritten, 0), Triple("Kolloquium", config.bellColloquium, 1))
                        } else {
                            exam.subjectId
                                ?.let { id ->
                                    listOfNotNull(
                                        Triple(if (exam.part != null) "Schriftlich" else "Prüfung", config.examPoints[id], 0),
                                        exam.part?.let { Triple(it.first, config.partPoints[id], 2) },
                                        Triple("Zusatzprüfung", config.extraPoints[id], 1).takeIf { exam.written },
                                    )
                                }.orEmpty()
                        }
                    EnhancedAnimatedContent(chips, contentKey = { chips -> chips.map { it.first } }) { chips ->
                        FlowRow(
                            modifier = Modifier.padding(start = 44.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            chips.forEach { [label, points, part] ->
                                AbiValueChip(label, points) { onPointsClick(index, part) }
                            }
                        }
                    }
                }
            }
            EnhancedAnimatedVisibility(isOptional) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("P${index + 1}", Modifier.width(44.dp), style = typography.titleSmall, color = colorScheme.primary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onSubjectClick(index) },
                    ) {
                        Text("Freiwillig · Fach wählen", color = colorScheme.primary)
                        Icon(MaterialSymbols.Rounded.Arrow_drop_down, null)
                    }
                }
            }
        }
        if (rules.examCount == 5) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Besondere Lernleistung statt P5", Modifier.weight(1f))
                EnhancedSwitch(
                    checked = config.bell,
                    onCheckedChange = onBellChange,
                    contentDescription = "Besondere Lernleistung statt P5",
                    nativeFadeIn = true,
                    nativeVisible = controlsVisible,
                )
            }
        }
        Text("Vorgaben für die Prüfungsfächer", style = typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
        val complete = result.exams.none { it.subjectId == null && it.label != "BeLL" }
        result.examChecks.forEach { [label, fulfilled] ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EnhancedAnimatedContent(
                    targetState =
                        when {
                            fulfilled -> 0
                            complete -> 1
                            else -> 2
                        },
                    transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() },
                ) { state ->
                    Icon(
                        imageVector = listOf(MaterialSymbols.Rounded.Check_circle, MaterialSymbols.Rounded.Cancel, MaterialSymbols.Rounded.Radio_button_unchecked)[state],
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = listOf(colorScheme.primary, colorScheme.error, colorScheme.onSurfaceVariant)[state],
                    )
                }
                Text(label, style = typography.bodyMedium)
            }
        }
    }
}

@Composable
fun AbiTargetsCard(
    targets: List<Pair<Int, Int?>>,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AbiCard("Zielrechner", MaterialSymbols.Rounded.Target, modifier, onInfo) {
        Text("Benötigter Schnitt in allen noch offenen Kursen und Prüfungen", style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        targets.forEach { [tenths, needed] ->
            Row {
                Text("Note ${formatTenths(tenths)}", Modifier.weight(1f))
                EnhancedAnimatedContent(needed) { needed ->
                    Text(
                        text =
                            when (needed) {
                                null -> "nicht erreichbar"
                                0 -> "bereits sicher"
                                1 -> "1 Punkt"
                                else -> "$needed Punkte"
                            },
                        color = if (needed == null) colorScheme.error else colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun AbiLegend() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            "Eingebracht, zählt für Block I",
            "Pflichtkurs eines Prüfungsfachs",
            "Nicht eingebracht",
            "Geschätzt aus deinem Schnitt",
            "Von dir geplant",
            "Doppelt gewertet",
        ).forEachIndexed { index, label ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AbiCell(
                    text = "11",
                    included = index != 2,
                    mandatory = index == 1,
                    estimated = index == 3,
                    planned = index == 4,
                    doubled = index == 5,
                )
                Text(label, style = typography.bodyMedium)
            }
        }
        Text("Tippen: Kurs einbringen oder streichen", style = typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        Text("Gedrückt halten oder Rechtsklick: Punkte planen", style = typography.bodyMedium)
    }
}

@Composable
private fun AbiCell(
    text: String,
    included: Boolean,
    mandatory: Boolean,
    estimated: Boolean,
    planned: Boolean,
    doubled: Boolean,
    modifier: Modifier = Modifier,
) {
    val background by animateColorAsState(
        when {
            mandatory && included -> colorScheme.primary
            included -> colorScheme.primaryContainer
            else -> Color.Transparent
        },
    )
    val contentColor by animateColorAsState(
        when {
            mandatory && included -> colorScheme.onPrimary
            included -> colorScheme.onPrimaryContainer
            else -> colorScheme.onSurface
        },
    )
    val borderColor by animateColorAsState(if (planned) colorScheme.tertiary else colorScheme.outlineVariant)
    Box(Modifier.padding(4.dp).size(36.dp)) {
        Box(
            modifier =
                Modifier
                    .size(36.dp)
                    .then(modifier)
                    .clip(RoundedCornerShape(10.dp))
                    .background(background)
                    .border(if (planned) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            EnhancedAnimatedContent(text, contentAlignment = Alignment.Center) { text ->
                Text(
                    text = text,
                    modifier = Modifier.alpha(if (estimated) 0.5f else 1f),
                    fontFamily = FontFamilies.Sniglet,
                    color = contentColor,
                )
            }
        }
        if (doubled) {
            Badge(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp),
                containerColor = colorScheme.tertiary,
                contentColor = colorScheme.onTertiary,
            ) {
                Text("2×", fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun AbiValueChip(
    label: String,
    value: Int?,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(value?.let { gradeQualityColor(it / 15f) } ?: colorScheme.surfaceContainerHigh)
    val contentColor by animateColorAsState(if (value != null) Color.Black else colorScheme.onSurface)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = color,
        contentColor = contentColor,
        border = if (value == null) BorderStroke(1.dp, colorScheme.outline) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, style = typography.labelLarge)
            EnhancedAnimatedContent(value) { value ->
                Text(value?.toString() ?: "–", fontFamily = FontFamilies.Sniglet)
            }
        }
    }
}

@Composable
private fun AbiCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onInfo: (() -> Unit)? = null,
    color: Color = colorScheme.surfaceContainerHighest.copy(0.7f),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(6.dp),
        shape = RoundedCornerShape(24.dp),
        color = color,
    ) {
        Column(
            modifier = Modifier.animateContentSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(icon, null, tint = colorScheme.primary)
                Text(title, style = typography.titleMedium, modifier = Modifier.weight(1f))
                if (onInfo != null) {
                    EnhancedIconButton(onClick = onInfo, modifier = Modifier.size(32.dp)) {
                        Icon(MaterialSymbols.Rounded.Info, "Erklärung", tint = colorScheme.onSurfaceVariant)
                    }
                }
            }
            content()
        }
    }
}

private fun formatAbiPoints(points: Float) =
    points
        .roundToDecimals(1)
        .toString()
        .removeSuffix(".0")
        .replace('.', ',')

private fun formatAbiAverage(average: Double) = (average * 100).roundToInt().let { "${it / 100},${(it % 100).toString().padStart(2, '0')}" }
