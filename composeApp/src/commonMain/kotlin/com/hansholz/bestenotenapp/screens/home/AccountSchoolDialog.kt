package com.hansholz.bestenotenapp.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.home_account_address
import bestenotenapp.composeapp.generated.resources.home_account_email
import bestenotenapp.composeapp.generated.resources.home_account_gender
import bestenotenapp.composeapp.generated.resources.home_account_gender_female
import bestenotenapp.composeapp.generated.resources.home_account_gender_male
import bestenotenapp.composeapp.generated.resources.home_account_guardians
import bestenotenapp.composeapp.generated.resources.home_account_id
import bestenotenapp.composeapp.generated.resources.home_account_level
import bestenotenapp.composeapp.generated.resources.home_account_level_lower_secondary
import bestenotenapp.composeapp.generated.resources.home_account_level_upper_secondary
import bestenotenapp.composeapp.generated.resources.home_account_name
import bestenotenapp.composeapp.generated.resources.home_account_role
import bestenotenapp.composeapp.generated.resources.home_account_role_admin
import bestenotenapp.composeapp.generated.resources.home_account_role_guardian
import bestenotenapp.composeapp.generated.resources.home_account_role_management
import bestenotenapp.composeapp.generated.resources.home_account_role_moderator
import bestenotenapp.composeapp.generated.resources.home_account_role_student
import bestenotenapp.composeapp.generated.resources.home_account_role_teacher
import bestenotenapp.composeapp.generated.resources.home_account_student
import bestenotenapp.composeapp.generated.resources.home_account_this_account
import bestenotenapp.composeapp.generated.resources.home_account_title
import bestenotenapp.composeapp.generated.resources.home_account_username
import bestenotenapp.composeapp.generated.resources.unknown
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Apartment
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.secondaryStage
import io.ktor.http.encodeURLParameter
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountSchoolDialog(
    viewModel: ViewModel,
    homeViewModel: HomeViewModel,
) {
    val vibrator = rememberEnhancedVibrator()
    val uriHandler = LocalUriHandler.current

    EnhancedAlertDialog(
        visible = homeViewModel.isAccountSchoolDialogShown,
        onDismissRequest = { homeViewModel.isAccountSchoolDialogShown = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    homeViewModel.isAccountSchoolDialogShown = false
                },
            ) {
                Text(stringResource(Res.string.action_close))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Apartment, null) },
        title = { Text(stringResource(Res.string.home_account_title)) },
        text = {
            val user = viewModel.user.value
            val student =
                viewModel.user.value
                    ?.students
                    ?.find { it.id.toString() == viewModel.studentId.value }
            val level = viewModel.level.value
            val school = viewModel.user.value?.school
            val schoolAdress = listOfNotNull(school?.street, school?.streetNr, school?.postalCode, school?.city).joinToString(" ")
            val scrollState = rememberScrollState()
            Column(Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState)) {
                SelectionContainer {
                    Text(
                        text =
                            buildAnnotatedString {
                                withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                    append(stringResource(Res.string.home_account_this_account))
                                }
                                append("\n• " + stringResource(Res.string.home_account_id, "${user?.id}"))
                                if (user?.email != null) {
                                    append("\n• " + stringResource(Res.string.home_account_email) + " ")
                                    withLink(
                                        LinkAnnotation.Clickable("mailto_user") {
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                            uriHandler.openUri("mailto:${user.email.encodeURLParameter()}")
                                        },
                                    ) {
                                        append(user.email)
                                    }
                                }
                                if (user?.username != null) {
                                    append("\n• " + stringResource(Res.string.home_account_username, user.username))
                                }
                                if (user?.role != null) {
                                    val role =
                                        when (user.role) {
                                            "student" -> Res.string.home_account_role_student
                                            "guardian" -> Res.string.home_account_role_guardian
                                            "teacher" -> Res.string.home_account_role_teacher
                                            "management" -> Res.string.home_account_role_management
                                            "mod" -> Res.string.home_account_role_moderator
                                            "admin" -> Res.string.home_account_role_admin
                                            else -> Res.string.unknown
                                        }
                                    append("\n• " + stringResource(Res.string.home_account_role, stringResource(role)))
                                }
                                withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                    append("\n\n" + stringResource(Res.string.home_account_student))
                                }
                                append("\n• " + stringResource(Res.string.home_account_id, "${student?.id}"))
                                if (student?.forename != null && student.name != null) {
                                    append("\n• " + stringResource(Res.string.home_account_name, "${student.forename} ${student.name}"))
                                }
                                if (level != null) {
                                    val levelText =
                                        when (level.secondaryStage()) {
                                            SecondaryStage.ONE -> Res.string.home_account_level_lower_secondary
                                            SecondaryStage.TWO -> Res.string.home_account_level_upper_secondary
                                            null -> Res.string.home_account_level
                                        }
                                    append("\n• " + stringResource(levelText, level.name))
                                }
                                if (student?.gender != null) {
                                    val gender =
                                        when (student.gender) {
                                            "male" -> Res.string.home_account_gender_male
                                            "female" -> Res.string.home_account_gender_female
                                            else -> Res.string.unknown
                                        }
                                    append("\n• " + stringResource(Res.string.home_account_gender, stringResource(gender)))
                                }
                                if (!user?.guardians.isNullOrEmpty()) {
                                    append("\n• " + stringResource(Res.string.home_account_guardians, user.guardians.joinToString { "${it.forename} ${it.name}" }))
                                }
                                if (school?.name != null) {
                                    withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                        append("\n\n${school.name}:")
                                    }
                                    if (school.email != null) {
                                        append("\n• " + stringResource(Res.string.home_account_email) + " ")
                                        withLink(
                                            LinkAnnotation.Clickable("mailto_school") {
                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                uriHandler.openUri("mailto:${school.email.encodeURLParameter()}")
                                            },
                                        ) {
                                            append(school.email)
                                        }
                                    }
                                    if (schoolAdress.isNotBlank()) {
                                        append("\n• " + stringResource(Res.string.home_account_address) + " ")
                                        withLink(
                                            LinkAnnotation.Clickable("open_maps") {
                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                uriHandler.openUri(
                                                    "https://maps.google.com/?q=" +
                                                        "${school.name} $schoolAdress".encodeURLParameter(),
                                                )
                                            },
                                        ) {
                                            append(schoolAdress)
                                        }
                                    }
                                }
                            },
                        color = colorScheme.onSurface.copy(0.8f),
                    )
                }
            }
        },
    )
}
