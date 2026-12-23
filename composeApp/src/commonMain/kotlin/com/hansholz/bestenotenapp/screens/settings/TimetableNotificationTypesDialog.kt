package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.notifications_types_dialog_text
import bestenotenapp.composeapp.generated.resources.notifications_types_dialog_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Category
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsTypes
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import org.jetbrains.compose.resources.stringResource

@Composable
fun TimetableNotificationTypesDialog(
    settingsViewModel: SettingsViewModel,
    viewModel: ViewModel,
) = kSafeProviderCompose(viewModel.kSafe) {
    var types by LocalTimetableNotificationsTypes.current
    val options = TimetableNotificationEngine.selectableTypes
    ListDialog(
        visible = settingsViewModel.showTimetableNotificationTypesDialog,
        title = stringResource(Res.string.notifications_types_dialog_title),
        icon = MaterialSymbols.Rounded.Category,
        options = options.map { ListDialogOption(stringResource(it.label), it.description?.let { description -> stringResource(description) }) },
        selected = options.indices.filterTo(mutableSetOf()) { options[it].name in types },
        onSelect = {
            val type = options[it].name
            types = if (type in types) types - type else types + type
            if (!viewModel.isDemoAccount.value) put("timetableNotificationsTypes", types)
        },
        onDismissRequest = { settingsViewModel.showTimetableNotificationTypesDialog = false },
        multiSelect = true,
        text = stringResource(Res.string.notifications_types_dialog_text),
    )
}
