package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.main.ViewModel as AppViewModel

class AbiturViewModel : ViewModel() {
    var isLoading by mutableStateOf(true)
    var evaluation by mutableStateOf<AbiEvaluation?>(null)
    var suggestedLeistungskurse by mutableStateOf(emptyList<Int>())

    var showPlanDialog by mutableStateOf(false)
    var showExamPointsDialog by mutableStateOf(false)
    var showExamSubjectDialog by mutableStateOf(false)
    var showLeistungskursDialog by mutableStateOf(false)
    var showInfoDialog by mutableStateOf(false)
    var planKey by mutableStateOf(courseKey(0, 0))
    var examIndex by mutableIntStateOf(0)
    var examPart by mutableIntStateOf(0)
    var infoIndex by mutableIntStateOf(0)

    suspend fun loadData(
        viewModel: AppViewModel,
        config: AbiConfig,
    ) {
        loadAbiData(viewModel)
        viewModel.getCurrentTimetable()
        if (!config.setupDone) {
            val evaluation = evaluateAbi(viewModel, config, GradeAverageCalculator.GradeWeightingStore(), withTargets = false)
            if (evaluation.subjects.isNotEmpty()) {
                suggestedLeistungskurse = config.leistungskurse ?: detectLeistungskurse(viewModel, evaluation.subjects, evaluation.rules.lkCount)
                showLeistungskursDialog = true
            }
        }
        isLoading = false
    }
}
