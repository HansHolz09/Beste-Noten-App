package com.hansholz.bestenotenapp.screens.website

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.website_attachment_choose_file
import bestenotenapp.composeapp.generated.resources.website_attachment_choose_photo
import bestenotenapp.composeapp.generated.resources.website_attachment_remember_choice
import bestenotenapp.composeapp.generated.resources.website_attachment_take_photo
import bestenotenapp.composeapp.generated.resources.website_attachment_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Attach_file
import com.composables.icons.materialsymbols.rounded.Folder_open
import com.composables.icons.materialsymbols.rounded.Photo_camera
import com.composables.icons.materialsymbols.rounded.Photo_library
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal enum class AttachmentSource(
    val title: StringResource,
    val icon: ImageVector,
    val position: PreferencePosition,
) {
    Camera(Res.string.website_attachment_take_photo, MaterialSymbols.Rounded.Photo_camera, PreferencePosition.Top),
    Gallery(Res.string.website_attachment_choose_photo, MaterialSymbols.Rounded.Photo_library, PreferencePosition.Middle),
    Files(Res.string.website_attachment_choose_file, MaterialSymbols.Rounded.Folder_open, PreferencePosition.Bottom),
}

@Composable
internal fun AttachmentSourceDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onSelect: (AttachmentSource, remember: Boolean) -> Unit,
) {
    val vibrator = rememberEnhancedVibrator()
    var rememberChoice by remember(visible) { mutableStateOf(false) }

    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            EnhancedOutlinedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Attach_file, null) },
        title = { Text(stringResource(Res.string.website_attachment_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AttachmentSource.entries.forEach { source ->
                    PreferenceItem(
                        title = stringResource(source.title),
                        icon = source.icon,
                        position = source.position,
                        onClick = {
                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                            onSelect(source, rememberChoice)
                        },
                        backgroundColor = colorScheme.surfaceContainerLow,
                    )
                }
                Spacer(Modifier.height(12.dp))
                PreferenceItem(
                    title = stringResource(Res.string.website_attachment_remember_choice),
                    onClick = {
                        rememberChoice = !rememberChoice
                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                    },
                    trailingContent = {
                        EnhancedCheckbox(checked = rememberChoice, onCheckedChange = { rememberChoice = it }, modifier = Modifier.size(24.dp))
                    },
                    backgroundColor = colorScheme.surfaceContainerLow,
                )
            }
        },
    )
}
