package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_got_it
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Info
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import org.jetbrains.compose.resources.stringResource

@Composable
fun InfoDialog(
    visible: MutableState<Boolean>,
    title: String,
    message: AnnotatedString,
) {
    EnhancedAlertDialog(
        visible = visible.value,
        onDismissRequest = { visible.value = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    visible.value = false
                },
            ) {
                Text(stringResource(Res.string.action_got_it))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Info, null) },
        title = { Text(title) },
        text = {
            val scrollState = rememberScrollState()
            Text(message, Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState))
        },
    )
}
