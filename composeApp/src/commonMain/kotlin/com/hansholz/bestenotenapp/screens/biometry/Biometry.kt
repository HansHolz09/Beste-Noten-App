package com.hansholz.bestenotenapp.screens.biometry

import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_log_out
import bestenotenapp.composeapp.generated.resources.action_retry
import bestenotenapp.composeapp.generated.resources.authenticate
import bestenotenapp.composeapp.generated.resources.message_biometry_locked
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Lock
import com.hansholz.bestenotenapp.components.EmptyStateMessage
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.main.LocalShowGreetings
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.navigation.Screen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun Biometry(
    viewModel: ViewModel,
    onNavigateToScreen: (Screen) -> Unit,
) {
    val biometryViewModel = viewModel { BiometryViewModel() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val showGreetings = LocalShowGreetings.current

    LaunchedEffect(Unit) {
        biometryViewModel.tryBiometricAuthentication(showGreetings.value, onNavigateToScreen)
    }

    TopAppBarScaffold(
        title = stringResource(Res.string.authenticate),
        hazeState = viewModel.hazeBackgroundState2,
    ) { innerPadding, topAppBarBackground ->
        EmptyStateMessage(
            title = stringResource(Res.string.message_biometry_locked),
            button = {
                EnhancedAnimatedVisibility(
                    visible = biometryViewModel.isFailure,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column {
                        EnhancedButton(
                            onClick = {
                                biometryViewModel.tryBiometricAuthentication(showGreetings.value, onNavigateToScreen)
                            },
                            modifier = Modifier.sizeIn(maxWidth = 300.dp).fillMaxWidth().padding(10.dp),
                        ) {
                            Text(stringResource(Res.string.action_retry))
                        }
                        EnhancedButton(
                            onClick = {
                                scope.launch {
                                    viewModel.logout { uriHandler.openUri("https://beste.schule/me/passport") }
                                    onNavigateToScreen(Screen.Login)
                                }
                            },
                            modifier = Modifier.sizeIn(maxWidth = 300.dp).fillMaxWidth().padding(10.dp),
                        ) {
                            Text(stringResource(Res.string.action_log_out))
                        }
                    }
                }
            },
            modifier = Modifier.padding(innerPadding),
            icon = MaterialSymbols.Rounded.Lock,
        )

        topAppBarBackground(innerPadding.calculateTopPadding())
    }
}
