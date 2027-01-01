package com.hansholz.bestenotenapp.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.home_times_empty
import bestenotenapp.composeapp.generated.resources.home_times_lesson
import bestenotenapp.composeapp.generated.resources.home_times_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Calendar_clock
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.ViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TimesDialog(
    viewModel: ViewModel,
    homeViewModel: HomeViewModel,
) {
    LaunchedEffect(homeViewModel.isTimesDialogShown) {
        if (homeViewModel.isTimesDialogShown && viewModel.times.isEmpty()) {
            homeViewModel.isTimesDialogLoading = true
            if (viewModel.times.isEmpty()) {
                viewModel.getTimes()?.let { viewModel.times.addAll(it) }
            }
        }
        if (homeViewModel.isTimesDialogShown) homeViewModel.isTimesDialogLoading = false
    }

    EnhancedAlertDialog(
        visible = homeViewModel.isTimesDialogShown,
        onDismissRequest = { homeViewModel.isTimesDialogShown = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    homeViewModel.isTimesDialogShown = false
                },
            ) {
                Text(stringResource(Res.string.action_close))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Calendar_clock, null) },
        title = { Text(stringResource(Res.string.home_times_title)) },
        text = {
            EnhancedAnimatedContent(homeViewModel.isTimesDialogLoading) { isLoading ->
                if (isLoading) {
                    ContainedLoadingIndicator(Modifier.padding(70.dp))
                } else if (viewModel.times.isEmpty()) {
                    Text(stringResource(Res.string.home_times_empty))
                } else {
                    val scrollState = rememberScrollState()
                    Column(Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState)) {
                        SelectionContainer {
                            Text(
                                text =
                                    buildAnnotatedString {
                                        viewModel.times.forEachIndexed { index, times ->
                                            if (index > 0) append("\n\n")
                                            withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                                append("${times.name}:")
                                            }
                                            times.lessons.forEach { lesson ->
                                                append("\n" + stringResource(Res.string.home_times_lesson, "${lesson.nr}", "${lesson.from}", "${lesson.to}"))
                                            }
                                        }
                                    },
                                color = colorScheme.onSurface.copy(0.8f),
                            )
                        }
                    }
                }
            }
        },
    )
}
