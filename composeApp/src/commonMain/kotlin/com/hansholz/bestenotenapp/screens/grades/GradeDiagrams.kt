package com.hansholz.bestenotenapp.screens.grades

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSizeIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.grades_charts_average_text
import bestenotenapp.composeapp.generated.resources.grades_charts_axis_average
import bestenotenapp.composeapp.generated.resources.grades_charts_axis_count
import bestenotenapp.composeapp.generated.resources.grades_charts_axis_grade
import bestenotenapp.composeapp.generated.resources.grades_charts_axis_year
import bestenotenapp.composeapp.generated.resources.grades_charts_compare_years
import bestenotenapp.composeapp.generated.resources.grades_charts_compare_years_lower_secondary
import bestenotenapp.composeapp.generated.resources.grades_charts_filter_subjects
import bestenotenapp.composeapp.generated.resources.grades_charts_grade_value
import bestenotenapp.composeapp.generated.resources.grades_charts_hide_filter
import bestenotenapp.composeapp.generated.resources.grades_charts_no_grades
import bestenotenapp.composeapp.generated.resources.grades_charts_not_enough_space
import bestenotenapp.composeapp.generated.resources.grades_charts_show_filter
import bestenotenapp.composeapp.generated.resources.grades_charts_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Remove
import com.composables.icons.materialsymbols.rounded.Screen_rotation
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedFilterChip
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeEffect
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.main.LocalNativeInfoPopover
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.gradeScale
import com.hansholz.bestenotenapp.utils.normalizeGrade
import com.hansholz.bestenotenapp.utils.parseGradeValue
import com.hansholz.bestenotenapp.utils.secondaryStage
import com.hansholz.bestenotenapp.utils.shortSubjectName
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import io.github.koalaplot.core.ChartLayout
import io.github.koalaplot.core.Symbol
import io.github.koalaplot.core.bar.DefaultVerticalBar
import io.github.koalaplot.core.bar.DefaultVerticalBarPlotEntry
import io.github.koalaplot.core.bar.DefaultVerticalBarPosition
import io.github.koalaplot.core.bar.GroupedVerticalBarPlot
import io.github.koalaplot.core.bar.StackedVerticalBarPlot
import io.github.koalaplot.core.bar.VerticalBarPlot
import io.github.koalaplot.core.bar.VerticalBarPlotGroupedPointEntry
import io.github.koalaplot.core.bar.VerticalBarPlotStackedPointEntry
import io.github.koalaplot.core.legend.FlowLegend
import io.github.koalaplot.core.legend.LegendLocation
import io.github.koalaplot.core.line.AreaBaseline
import io.github.koalaplot.core.line.AreaPlot
import io.github.koalaplot.core.polar.DefaultPolarPoint
import io.github.koalaplot.core.polar.PolarGraph
import io.github.koalaplot.core.polar.PolarPlotSeries
import io.github.koalaplot.core.polar.PolarPoint
import io.github.koalaplot.core.polar.rememberCategoryAngularAxisModel
import io.github.koalaplot.core.polar.rememberFloatRadialAxisModel
import io.github.koalaplot.core.style.AreaStyle
import io.github.koalaplot.core.style.KoalaPlotTheme
import io.github.koalaplot.core.style.LineStyle
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import io.github.koalaplot.core.util.generateHueColorPalette
import io.github.koalaplot.core.util.toString
import io.github.koalaplot.core.xygraph.CategoryAxisModel
import io.github.koalaplot.core.xygraph.DefaultPoint
import io.github.koalaplot.core.xygraph.FloatLinearAxisModel
import io.github.koalaplot.core.xygraph.Point
import io.github.koalaplot.core.xygraph.XYGraph
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil
import kotlin.math.roundToInt

@OptIn(ExperimentalKoalaPlotApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GradeDiagrams(
    viewModel: ViewModel,
    gradesViewModel: GradesViewModel,
) {
    val density = LocalDensity.current
    val vibrator = rememberEnhancedVibrator()

    LaunchedEffect(gradesViewModel.analyzeYears) {
        if (gradesViewModel.analyzeYears && !viewModel.allGradeCollectionsLoaded.value) {
            gradesViewModel.isLoading = true
            try {
                viewModel.loadAllGradeCollections()
            } finally {
                gradesViewModel.isLoading = false
            }
        }
    }

    val hazeState = rememberHazeState()

    BoxWithConstraints {
        var headlineHeight by remember { mutableStateOf(0.dp) }
        var optionsHeight by remember { mutableStateOf(0.dp) }
        val availableChartHeight = maxHeight - headlineHeight - optionsHeight - gradesViewModel.closeBarHeight - 20.dp
        val chartsFit = availableChartHeight >= 200.dp
        val chartHeight = availableChartHeight.coerceIn(200.dp, 400.dp)
        val firstLazyListState = rememberLazyListState()
        val secondLazyListState = rememberLazyListState()
        val lazyListState = if (gradesViewModel.analyzeYears) secondLazyListState else firstLazyListState

        val deselectedSubjects by remember {
            derivedStateOf { gradesViewModel.deselectedSubjects.toSet() }
        }
        val filteredGrades by remember {
            derivedStateOf {
                val halfYearsByYear = halfYearsByYear(viewModel)
                viewModel.gradeCollections
                    .asSequence()
                    .distinctBy { it.id }
                    .filter { gradesViewModel.isSelected(viewModel, it, halfYearsByYear) }
                    .filter {
                        val value = parseGradeValue(it.grades?.firstOrNull()?.value)
                        value != null && viewModel.levelFor(it)?.gradeScale()?.contains(value) != false
                    }.toList()
            }
        }
        val allFilteredGrades by remember {
            derivedStateOf {
                viewModel.gradeCollections
                    .asSequence()
                    .distinctBy { it.id }
                    .filter { it.interval?.yearId != null && !it.grades.isNullOrEmpty() }
                    .filter { viewModel.levelFor(it)?.secondaryStage() == SecondaryStage.ONE }
                    .toList()
            }
        }
        val visibleFilteredGrades by remember {
            derivedStateOf {
                if (gradesViewModel.filterSubjects) {
                    filteredGrades.filter { it.subject?.name !in deselectedSubjects }
                } else {
                    filteredGrades
                }
            }
        }
        val subjectFilterOptions by remember {
            derivedStateOf {
                (if (gradesViewModel.analyzeYears) allFilteredGrades else filteredGrades)
                    .asSequence()
                    .map { (it.subject?.name ?: "") to (it.subject?.let(::shortSubjectName) ?: "") }
                    .distinct()
                    .sortedBy { it.first }
                    .toList()
            }
        }
        val diagramGrades by remember {
            derivedStateOf {
                visibleFilteredGrades
                    .mapNotNull { parseGradeValue(it.grades?.firstOrNull()?.value) }
                    .sorted()
            }
        }
        val averageGrade =
            if (!gradesViewModel.analyzeYears && diagramGrades.isNotEmpty()) {
                LocalFormats.current.decimal(diagramGrades.average().toString(2))
            } else {
                null
            }

        KoalaPlotTheme(animationSpec = if (LocalAnimationsEnabled.current.value) spring(2f) else snap()) {
            EnhancedAnimatedContent(gradesViewModel.analyzeYears, Modifier.hazeSource(hazeState)) { analyzeYears ->
                if (!analyzeYears) {
                    LazyColumn(
                        state = firstLazyListState,
                        contentPadding = PaddingValues(top = gradesViewModel.titleHeight, bottom = gradesViewModel.closeBarHeight),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            if (!chartsFit) return@item
                            if (diagramGrades.isNotEmpty()) {
                                val counts: Map<Int, Int> = diagramGrades.groupingBy { it.roundToInt() }.eachCount()

                                val selectedScale =
                                    gradesViewModel.selectedYears.firstNotNullOfOrNull {
                                        viewModel.levelsByYear[it.id]?.gradeScale()
                                    }
                                val minX = selectedScale?.min ?: counts.keys.minOrNull()!!
                                val maxX = selectedScale?.max ?: counts.keys.maxOrNull()!!

                                val completeGrades: List<Pair<Int, Int>> = (minX..maxX).map { x -> x to (counts[x] ?: 0) }

                                val barChartEntries =
                                    buildList {
                                        completeGrades.forEach { [x, c] ->
                                            add(
                                                DefaultVerticalBarPlotEntry(
                                                    x.toFloat(),
                                                    DefaultVerticalBarPosition(0f, c.toFloat()),
                                                ),
                                            )
                                        }
                                    }

                                val yMax = maxOf(1, completeGrades.maxOf { it.second })

                                XYGraph(
                                    xAxisModel =
                                        FloatLinearAxisModel(
                                            (minX - 1).toFloat()..(maxX + 1).toFloat(),
                                            minimumMajorTickIncrement = 1f,
                                            minimumMajorTickSpacing = with(density) { 14.sp.toDp() },
                                            minorTickCount = 0,
                                        ),
                                    yAxisModel =
                                        FloatLinearAxisModel(
                                            0f..yMax.toFloat(),
                                            minimumMajorTickIncrement = 1f,
                                            minorTickCount = 0,
                                        ),
                                    modifier = Modifier.padding(10.dp).height(chartHeight),
                                    xAxisLabels = {
                                        try {
                                            if (it != (minX - 1).toFloat() && it != (maxX + 1).toFloat()) it.toString(0) else ""
                                        } catch (_: Exception) {
                                            ""
                                        }
                                    },
                                    xAxisTitle = null,
                                    yAxisLabels = { it.toString(0) },
                                    verticalMajorGridLineStyle = null,
                                ) {
                                    VerticalBarPlot(
                                        barChartEntries,
                                        bar = { index ->
                                            DefaultVerticalBar(
                                                brush = SolidColor(colorScheme.primary),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(8.dp),
                                            ) {
                                                Surface(
                                                    shadowElevation = 2.dp,
                                                    shape = MaterialTheme.shapes.small,
                                                    color = colorScheme.surfaceContainerHighest,
                                                ) {
                                                    Box(Modifier.padding(5.dp)) {
                                                        Text(completeGrades[index].second.toString())
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            } else {
                                Text(
                                    stringResource(Res.string.grades_charts_no_grades),
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    EnhancedAnimatedContent(gradesViewModel.isLoading) { targetState ->
                        Box(Modifier.fillMaxWidth().sizeIn(minHeight = 300.dp)) {
                            if (targetState) {
                                ContainedLoadingIndicator(
                                    Modifier.align(Alignment.Center).padding(
                                        top = gradesViewModel.titleHeight,
                                        bottom = gradesViewModel.closeBarHeight,
                                    ),
                                )
                            } else if (chartsFit) {
                                val years = viewModel.years
                                val processedData =
                                    remember(allFilteredGrades, years.toList(), gradesViewModel.filterSubjects, deselectedSubjects) {
                                        val allGradesByYear =
                                            allFilteredGrades
                                                .filter {
                                                    !gradesViewModel.filterSubjects || it.subject?.name !in deselectedSubjects
                                                }.flatMap { gc -> gc.grades!!.map { gc.interval!!.yearId to normalizeGrade(it.value) } }
                                                .filter { it.second != "N/A" }
                                                .toList()

                                        val groupedByYear =
                                            allGradesByYear
                                                .groupBy({ it.first }, { it.second })
                                                .mapValues { it.value.groupingBy { grade -> grade }.eachCount() }

                                        val sortedYears = groupedByYear.keys.sorted()
                                        val uniqueGrades =
                                            groupedByYear.values
                                                .flatMap { it.keys }
                                                .distinct()
                                                .sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }

                                        val barChartEntries =
                                            sortedYears.map { yearId ->
                                                val yearName =
                                                    years
                                                        .firstOrNull { it.id == yearId }
                                                        ?.name
                                                        .orEmpty()
                                                        .let(::comparisonYearName)
                                                val counts = groupedByYear[yearId] ?: emptyMap()
                                                object : VerticalBarPlotGroupedPointEntry<String, Float> {
                                                    override val x = yearName.ifEmpty { yearId.toString() }
                                                    override val y =
                                                        uniqueGrades.map { grade ->
                                                            DefaultVerticalBarPosition(0f, counts[grade]?.toFloat() ?: 0f)
                                                        }
                                                }
                                            }

                                        val pivotedData = mutableMapOf<String, MutableMap<Int, Int>>()
                                        groupedByYear.forEach { [yearId, grades] ->
                                            grades.forEach { [grade, count] ->
                                                pivotedData.getOrPut(grade) { mutableMapOf() }[yearId] = count
                                            }
                                        }
                                        val yearColors = generateHueColorPalette(sortedYears.size)

                                        val stackedEntries =
                                            uniqueGrades.map { grade ->
                                                object : VerticalBarPlotStackedPointEntry<String, Float> {
                                                    override val x = grade
                                                    override val yOrigin = 0f
                                                    override val y =
                                                        pivotedData[grade]
                                                            ?.let { counts ->
                                                                sortedYears
                                                                    .map { counts[it]?.toFloat() ?: 0f }
                                                                    .scan(0f) { acc, v -> acc + v }
                                                                    .drop(1)
                                                            }
                                                            ?: emptyList()
                                                }
                                            }

                                        val averageGrades =
                                            groupedByYear
                                                .mapNotNull { [yearId, counts] ->
                                                    comparisonAverage(counts)?.let { yearId to it }
                                                }.toMap()

                                        val avgPlot =
                                            averageGrades.keys.sorted().map { yearId ->
                                                val yearName =
                                                    years
                                                        .firstOrNull { it.id == yearId }
                                                        ?.name
                                                        .orEmpty()
                                                        .let(::comparisonYearName)
                                                DefaultPoint(yearName.ifEmpty { yearId.toString() }, averageGrades[yearId]!!)
                                            }

                                        val polarData =
                                            uniqueGrades.map { grade ->
                                                sortedYears.map { yearId ->
                                                    val count = groupedByYear[yearId]?.get(grade)?.toFloat() ?: 0f
                                                    val yearName = years.firstOrNull { it.id == yearId }?.name.orEmpty()
                                                    DefaultPolarPoint(count, yearName.ifEmpty { yearId.toString() })
                                                }
                                            }

                                        mapOf(
                                            "grouped" to groupedByYear,
                                            "sortedYears" to sortedYears,
                                            "uniqueGrades" to uniqueGrades,
                                            "barEntries" to barChartEntries,
                                            "stackedEntries" to stackedEntries,
                                            "avgPlot" to avgPlot,
                                            "polarData" to polarData,
                                            "yearColors" to yearColors,
                                        )
                                    }

                                @Suppress("UNCHECKED_CAST")
                                LazyColumn(
                                    state = secondLazyListState,
                                    contentPadding = PaddingValues(top = gradesViewModel.titleHeight, bottom = gradesViewModel.closeBarHeight),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    item {
                                        val grouped = processedData["grouped"] as Map<Int, Map<String, Int>>
                                        val uniqueGrades = processedData["uniqueGrades"] as List<String>
                                        val barEntries = processedData["barEntries"] as List<VerticalBarPlotGroupedPointEntry<String, Float>>
                                        val maxCount = grouped.values.maxOfOrNull { it.values.maxOrNull() ?: 0 }?.toFloat() ?: 1f
                                        if (barEntries.isEmpty() || uniqueGrades.isEmpty() || !maxCount.isFinite() || maxCount < 1f) return@item

                                        val gradeColors =
                                            listOf(
                                                Color(0xFF4CAF50),
                                                Color(0xFF8BC34A),
                                                Color(0xFFCDDC39),
                                                Color(0xFFFFEB3B),
                                                Color(0xFFFF9800),
                                                Color(0xFFF44336),
                                            )

                                        ChartLayout(
                                            modifier = Modifier.padding(10.dp).height(chartHeight),
                                            legend = {
                                                FlowLegend(
                                                    itemCount = uniqueGrades.size,
                                                    symbol = { i ->
                                                        Symbol(
                                                            modifier = Modifier.size(12.dp).clip(CircleShape),
                                                            fillBrush =
                                                                SolidColor(
                                                                    gradeColors[
                                                                        i %
                                                                            gradeColors.size,
                                                                    ],
                                                                ),
                                                        )
                                                    },
                                                    label = { i -> Text(stringResource(Res.string.grades_charts_grade_value, uniqueGrades[i])) },
                                                    modifier = Modifier.padding(top = 16.dp),
                                                )
                                            },
                                            legendLocation = LegendLocation.BOTTOM,
                                        ) {
                                            XYGraph(
                                                xAxisModel = CategoryAxisModel(categories = barEntries.map { it.x }),
                                                yAxisModel =
                                                    FloatLinearAxisModel(
                                                        range = 0f..maxCount,
                                                        minimumMajorTickIncrement = 1f,
                                                        minorTickCount = 0,
                                                    ),
                                                xAxisLabels = { it },
                                                yAxisLabels = { it.toInt().toString() },
                                                xAxisTitle = stringResource(Res.string.grades_charts_axis_year),
                                                yAxisTitle = stringResource(Res.string.grades_charts_axis_count),
                                            ) {
                                                GroupedVerticalBarPlot(
                                                    data = barEntries,
                                                    bar = { _, groupIndex, _ ->
                                                        DefaultVerticalBar(
                                                            brush = SolidColor(gradeColors[groupIndex % gradeColors.size]),
                                                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                                                        )
                                                    },
                                                    animationSpec = KoalaPlotTheme.animationSpec,
                                                )
                                            }
                                        }
                                    }
                                    item { Spacer(Modifier.height(20.dp)) }
                                    item {
                                        val stacked = processedData["stackedEntries"] as List<VerticalBarPlotStackedPointEntry<String, Float>>
                                        val sortedGrades = processedData["uniqueGrades"] as List<String>
                                        val sortedYears = processedData["sortedYears"] as List<Int>
                                        val yearColors = processedData["yearColors"] as List<Color>
                                        val maxY = stacked.maxOfOrNull { it.y.lastOrNull() ?: 0f } ?: 1f
                                        if (stacked.isEmpty() || sortedYears.isEmpty() || !maxY.isFinite() || maxY < 5f) return@item

                                        ChartLayout(
                                            modifier = Modifier.padding(10.dp).fillMaxWidth().height(chartHeight),
                                            legend = {
                                                FlowLegend(
                                                    itemCount = sortedYears.size,
                                                    symbol = { i ->
                                                        Symbol(
                                                            modifier = Modifier.size(12.dp).clip(CircleShape),
                                                            fillBrush = SolidColor(yearColors[i]),
                                                        )
                                                    },
                                                    label = { i -> Text(years.firstOrNull { it.id == sortedYears[i] }?.name.orEmpty()) },
                                                    modifier = Modifier.padding(top = 16.dp),
                                                )
                                            },
                                            legendLocation = LegendLocation.BOTTOM,
                                        ) {
                                            XYGraph(
                                                xAxisModel = CategoryAxisModel(categories = sortedGrades),
                                                yAxisModel = FloatLinearAxisModel(range = 0f..maxY, minimumMajorTickIncrement = 5f),
                                                xAxisLabels = { it },
                                                yAxisLabels = { it.toInt().toString() },
                                                xAxisTitle = stringResource(Res.string.grades_charts_axis_grade),
                                                yAxisTitle = stringResource(Res.string.grades_charts_axis_count),
                                            ) {
                                                StackedVerticalBarPlot(
                                                    data = stacked,
                                                    bar = { _, barIndex ->
                                                        DefaultVerticalBar(
                                                            brush = SolidColor(yearColors[barIndex % yearColors.size]),
                                                            shape = RoundedCornerShape(8.dp),
                                                        )
                                                    },
                                                )
                                            }
                                        }
                                    }
                                    item { Spacer(Modifier.height(20.dp)) }
                                    item {
                                        val avgPlot = processedData["avgPlot"] as List<Point<String, Float>>
                                        if (avgPlot.size >= 2 && avgPlot.all { it.y.isFinite() }) {
                                            ChartLayout(modifier = Modifier.padding(10.dp).fillMaxWidth().height(chartHeight)) {
                                                XYGraph(
                                                    xAxisModel = CategoryAxisModel(categories = avgPlot.map { it.x }),
                                                    yAxisModel = FloatLinearAxisModel(range = 0.5f..6.5f),
                                                    xAxisLabels = { it },
                                                    yAxisLabels = { it.toString(0) },
                                                    xAxisTitle = stringResource(Res.string.grades_charts_axis_year),
                                                    yAxisTitle = stringResource(Res.string.grades_charts_axis_average),
                                                ) {
                                                    AreaPlot(
                                                        data = avgPlot,
                                                        lineStyle = LineStyle(brush = SolidColor(colorScheme.primary), strokeWidth = 3.dp),
                                                        areaStyle =
                                                            AreaStyle(
                                                                brush = SolidColor(colorScheme.primary.copy(alpha = 0.5f)),
                                                                alpha = 0.5f,
                                                            ),
                                                        areaBaseline = AreaBaseline.ConstantLine(0.5f),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (years.size > 2) {
                                        item {
                                            val polarData = processedData["polarData"] as List<List<PolarPoint<Float, String>>>
                                            val sortedYears = processedData["sortedYears"] as List<Int>
                                            val uniqueGrades = processedData["uniqueGrades"] as List<String>
                                            val radialMax = polarData.flatten().maxOfOrNull { it.r } ?: 0f
                                            if (polarData.isEmpty() || sortedYears.size < 3 || !radialMax.isFinite() || radialMax <= 0f) return@item
                                            val tick =
                                                when {
                                                    radialMax <= 20f -> 5
                                                    radialMax <= 50f -> 10
                                                    radialMax <= 100f -> 20
                                                    else -> 25
                                                }
                                            val radialMaxRounded = ceil(radialMax / tick) * tick
                                            val ticks = (0..radialMaxRounded.toInt() step tick).map { it.toFloat() }

                                            val gradeColors =
                                                listOf(
                                                    Color(0xFF4CAF50),
                                                    Color(0xFF8BC34A),
                                                    Color(0xFFCDDC39),
                                                    Color(0xFFFFEB3B),
                                                    Color(0xFFFF9800),
                                                    Color(0xFFF44336),
                                                )

                                            ChartLayout(
                                                modifier =
                                                    Modifier
                                                        .padding(10.dp)
                                                        .fillMaxWidth()
                                                        .height(minOf(this@BoxWithConstraints.maxWidth - 20.dp, availableChartHeight).coerceAtLeast(400.dp)),
                                                legend = {
                                                    FlowLegend(
                                                        itemCount = uniqueGrades.size,
                                                        symbol = { i ->
                                                            Symbol(
                                                                modifier = Modifier.size(12.dp).clip(CircleShape),
                                                                fillBrush = SolidColor(gradeColors[i % gradeColors.size]),
                                                            )
                                                        },
                                                        label = { Text(stringResource(Res.string.grades_charts_grade_value, uniqueGrades[it])) },
                                                    )
                                                },
                                                legendLocation = LegendLocation.BOTTOM,
                                            ) {
                                                PolarGraph(
                                                    radialAxisModel = rememberFloatRadialAxisModel(tickValues = ticks),
                                                    angularAxisModel =
                                                        rememberCategoryAngularAxisModel(
                                                            categories =
                                                                sortedYears.map { yearId ->
                                                                    years
                                                                        .firstOrNull { it.id == yearId }
                                                                        ?.name
                                                                        .orEmpty()
                                                                        .ifEmpty { yearId.toString() }
                                                                },
                                                        ),
                                                    radialAxisLabels = { Text(it.toInt().toString(), Modifier.wrapContentHeight(unbounded = true)) },
                                                    angularAxisLabels = { Text(it) },
                                                    modifier = Modifier.requiredSizeIn(minWidth = 100.dp, minHeight = 100.dp),
                                                ) {
                                                    polarData.forEachIndexed { index, series ->
                                                        PolarPlotSeries(
                                                            data = series,
                                                            lineStyle = LineStyle(SolidColor(gradeColors[index % gradeColors.size]), strokeWidth = 2.dp),
                                                            areaStyle = AreaStyle(SolidColor(gradeColors[index % gradeColors.size]), alpha = 0.3f),
                                                            symbols = { Symbol(shape = CircleShape, fillBrush = SolidColor(gradeColors[index % gradeColors.size])) },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = gradesViewModel.closeBarHeight)
                .align(Alignment.TopCenter)
                .enhancedHazeEffect(hazeState, colorScheme.surfaceContainerHighest) {
                    if (!lazyListState.canScrollForward && !lazyListState.canScrollBackward) blurEnabled(false)
                    progressive(HazeProgressive.verticalGradient(startIntensity = 1f, endIntensity = 0f))
                }.onGloballyPositioned {
                    gradesViewModel.titleHeight = with(density) { it.size.height.toDp() }
                },
        ) {
            Text(
                text = stringResource(Res.string.grades_charts_title),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { headlineHeight = with(density) { it.size.height.toDp() } }
                        .padding(15.dp)
                        .align(Alignment.CenterHorizontally),
                color = colorScheme.onSurface,
                style = typography.headlineSmall,
                textAlign = TextAlign.Center,
            )

            EnhancedAnimatedVisibility(chartsFit) {
                Column(Modifier.onGloballyPositioned { optionsHeight = with(density) { it.size.height.toDp() } }) {
                    val analyzeYearsText = stringResource(Res.string.grades_charts_compare_years)
                    val filterSubjectsText = stringResource(Res.string.grades_charts_filter_subjects)
                    val canAnalyzeYears = viewModel.levelsByYear.values.count { it.secondaryStage() == SecondaryStage.ONE } > 1
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !gradesViewModel.isLoading && canAnalyzeYears) {
                                    gradesViewModel.analyzeYears = !gradesViewModel.analyzeYears
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                }.padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EnhancedCheckbox(
                            checked = gradesViewModel.analyzeYears,
                            onCheckedChange = { gradesViewModel.analyzeYears = it },
                            modifier = Modifier.semantics { contentDescription = analyzeYearsText },
                            enabled = !gradesViewModel.isLoading && canAnalyzeYears,
                        )
                        Text(
                            text =
                                if (viewModel.level.value?.secondaryStage() == SecondaryStage.TWO) {
                                    stringResource(Res.string.grades_charts_compare_years_lower_secondary)
                                } else {
                                    analyzeYearsText
                                },
                            modifier = Modifier.alpha(if (canAnalyzeYears) 1f else 0.5f),
                            style = typography.bodyLarge,
                        )
                    }

                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !gradesViewModel.isLoading) {
                                    gradesViewModel.filterSubjects = !gradesViewModel.filterSubjects
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                }.padding(horizontal = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EnhancedCheckbox(
                            checked = gradesViewModel.filterSubjects,
                            onCheckedChange = { gradesViewModel.filterSubjects = it },
                            modifier = Modifier.semantics { contentDescription = filterSubjectsText },
                            enabled = !gradesViewModel.isLoading,
                        )
                        Text(
                            text = filterSubjectsText,
                            modifier = Modifier.weight(1f),
                            style = typography.bodyLarge,
                        )
                        EnhancedAnimatedVisibility(gradesViewModel.filterSubjects) {
                            EnhancedIconButton(
                                onClick = {
                                    gradesViewModel.filterShown = !gradesViewModel.filterShown
                                },
                            ) {
                                EnhancedAnimatedContent(gradesViewModel.filterShown) {
                                    if (it) {
                                        Icon(
                                            imageVector = MaterialSymbols.Rounded.Remove,
                                            contentDescription = stringResource(Res.string.grades_charts_hide_filter),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = MaterialSymbols.Rounded.Add,
                                            contentDescription = stringResource(Res.string.grades_charts_show_filter),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            EnhancedAnimatedVisibility(chartsFit && gradesViewModel.filterSubjects && gradesViewModel.filterShown) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 15.dp).padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    subjectFilterOptions.forEach { [subject, label] ->
                        EnhancedFilterChip(
                            selected = !gradesViewModel.deselectedSubjects.contains(subject),
                            onClick = {
                                if (gradesViewModel.deselectedSubjects.contains(subject)) {
                                    gradesViewModel.deselectedSubjects.remove(subject)
                                } else if (subjectFilterOptions.count { it.first !in gradesViewModel.deselectedSubjects } > 1) {
                                    gradesViewModel.deselectedSubjects.add(subject)
                                }
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }

            EnhancedAnimatedVisibility(!chartsFit) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colorScheme.primaryContainer.copy(0.7f))
                            .border(BorderStroke(2.dp, colorScheme.primary), RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Screen_rotation,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(Res.string.grades_charts_not_enough_space),
                        color = colorScheme.onPrimaryContainer,
                        style = typography.bodyLarge,
                    )
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .enhancedHazeEffect(hazeState, colorScheme.surfaceContainerHighest) {
                    if (!lazyListState.canScrollForward && !lazyListState.canScrollBackward) blurEnabled(false)
                    progressive(HazeProgressive.verticalGradient())
                }.onGloballyPositioned {
                    gradesViewModel.closeBarHeight = with(density) { it.size.height.toDp() }
                },
        ) {
            EnhancedAnimatedContent(
                targetState = averageGrade,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp).align(Alignment.CenterStart),
                contentAlignment = Alignment.Center,
            ) { average ->
                if (average != null) {
                    val showPopover = LocalNativeInfoPopover.current
                    val info = stringResource(Res.string.grades_charts_average_text)
                    var anchor by remember { mutableStateOf(Rect.Zero) }
                    EnhancedTextButton(
                        modifier = Modifier.onGloballyPositioned { anchor = it.boundsInWindow() },
                        onClick = {
                            showPopover?.invoke(info, anchor) ?: viewModel.toaster.show(Toast(message = info, id = "averageInfo", type = ToastType.Info))
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Text(
                            text = "∅ $average",
                            color = colorScheme.primary,
                            style = typography.bodyLarge,
                        )
                    }
                }
            }
            EnhancedButton(
                onClick = {
                    gradesViewModel.closeToolbar()
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).align(Alignment.CenterEnd),
            ) {
                Text(stringResource(Res.string.action_close))
            }
        }
    }
}

private fun comparisonYearName(name: String): String = if (name.matches(Regex("\\d{4}/\\d{4}"))) name.removeRange(0, 2).removeRange(3, 5) else name

private fun comparisonAverage(counts: Map<String, Int>): Float? {
    val total = counts.values.sum()
    if (total <= 0) return null
    val sum = counts.entries.sumOf { [grade, count] -> (parseGradeValue(grade)?.takeIf { it.isFinite() }?.roundToInt() ?: 0) * count }
    return sum.toFloat() / total
}
