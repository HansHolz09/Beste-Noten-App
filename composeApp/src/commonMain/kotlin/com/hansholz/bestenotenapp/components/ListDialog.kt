package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import org.jetbrains.compose.resources.stringResource

data class ListDialogOption(
    val title: String,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListDialog(
    visible: Boolean,
    title: String,
    icon: ImageVector,
    options: List<ListDialogOption>,
    selected: Set<Int>,
    onSelect: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    multiSelect: Boolean = false,
    text: String? = null,
    dismissible: Boolean = true,
    confirmText: String = stringResource(Res.string.action_close),
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit = onDismissRequest,
    dismissText: String? = null,
    onDismissClick: () -> Unit = onDismissRequest,
    isLoading: Boolean = false,
) {
    val vibrator = rememberEnhancedVibrator()
    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = if (dismissible) onDismissRequest else ({}),
        maxWidth = 420.dp,
        icon = { Icon(icon, null) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            EnhancedAnimatedContent(isLoading) { isLoading ->
                if (isLoading) {
                    Box(Modifier.fillMaxWidth().sizeIn(minHeight = 100.dp)) {
                        ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        text?.let { Text(it, Modifier.fillMaxWidth(), colorScheme.onSurface.copy(alpha = 0.9f), textAlign = TextAlign.Center) }
                        val listState = rememberLazyListState()
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.scrollableEdgeFade(listState),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            itemsIndexed(options) { index, option ->
                                PreferenceItem(
                                    title = option.title,
                                    subtitle = option.subtitle,
                                    enabled = option.enabled,
                                    position =
                                        when {
                                            options.lastIndex == 0 -> PreferencePosition.Single
                                            index == 0 -> PreferencePosition.Top
                                            index == options.lastIndex -> PreferencePosition.Bottom
                                            else -> PreferencePosition.Middle
                                        },
                                    onClick = {
                                        onSelect(index)
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                    },
                                    trailingContent = {
                                        if (multiSelect) {
                                            EnhancedCheckbox(
                                                checked = index in selected,
                                                onCheckedChange = { onSelect(index) },
                                                modifier = Modifier.size(24.dp).semantics { contentDescription = option.title },
                                                enabled = option.enabled,
                                            )
                                        } else {
                                            RadioButton(
                                                selected = index in selected,
                                                onClick = null,
                                                modifier = Modifier.semantics { this.selected = index in selected },
                                                enabled = option.enabled,
                                            )
                                        }
                                    },
                                    backgroundColor = colorScheme.surfaceContainerLow,
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton =
            dismissText?.let {
                {
                    EnhancedOutlinedButton(onClick = onDismissClick) {
                        Text(it)
                    }
                }
            },
        confirmButton = {
            EnhancedButton(onClick = onConfirm, enabled = confirmEnabled) {
                Text(confirmText)
            }
        },
    )
}
