package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Category
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsTypes
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.security.kSafeProviderCompose

@Composable
fun TimetableNotificationTypesDialog(
    settingsViewModel: SettingsViewModel,
    viewModel: ViewModel,
) = kSafeProviderCompose(viewModel.kSafe) {
    var types by LocalTimetableNotificationsTypes.current
    val options = TimetableNotificationEngine.selectableTypes
    ListDialog(
        visible = settingsViewModel.showTimetableNotificationTypesDialog,
        title = "Benachrichtigen über",
        icon = MaterialSymbols.Rounded.Category,
        options = options.map { ListDialogOption(it.plural.replaceFirstChar(Char::uppercase), it.description) },
        selected = options.indices.filterTo(mutableSetOf()) { options[it].name in types },
        onSelect = {
            val type = options[it].name
            types = if (type in types) types - type else types + type
            if (!viewModel.isDemoAccount.value) put("timetableNotificationsTypes", types)
        },
        onDismissRequest = { settingsViewModel.showTimetableNotificationTypesDialog = false },
        multiSelect = true,
        text = "Ändern sich mehrere Dinge an einer Stunde, z. B. Fach und Lehrkraft, wird das als eine Stundenänderung zusammengefasst.",
    )
}
