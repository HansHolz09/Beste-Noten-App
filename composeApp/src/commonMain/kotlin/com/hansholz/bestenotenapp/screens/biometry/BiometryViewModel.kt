package com.hansholz.bestenotenapp.screens.biometry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_biometry_reason
import bestenotenapp.composeapp.generated.resources.message_biometry_reason_macos
import bestenotenapp.composeapp.generated.resources.message_biometry_reason_macos_neutral
import bestenotenapp.composeapp.generated.resources.message_biometry_reason_neutral
import com.hansholz.bestenotenapp.main.ExactPlatform
import com.hansholz.bestenotenapp.main.getExactPlatform
import com.hansholz.bestenotenapp.navigation.Screen
import com.hansholz.bestenotenapp.security.kSafe
import com.hansholz.bestenotenapp.security.kSafeProvider
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class BiometryViewModel : ViewModel() {
    var isFailure by mutableStateOf(false)

    val kSafe = kSafe()

    fun tryBiometricAuthentication(
        showGreetings: Boolean,
        onNavigateToScreen: (Screen) -> Unit,
    ) = kSafeProvider(kSafe) {
        viewModelScope.launch {
            KSafeBiometrics.verifyBiometricDirect(
                getString(
                    if (getExactPlatform() == ExactPlatform.MACOS) {
                        if (showGreetings) Res.string.message_biometry_reason_macos else Res.string.message_biometry_reason_macos_neutral
                    } else {
                        if (showGreetings) Res.string.message_biometry_reason else Res.string.message_biometry_reason_neutral
                    },
                ),
            ) { isSuccessful ->
                viewModelScope.launch {
                    if (isSuccessful) {
                        onNavigateToScreen(
                            if (get("authToken", "").isEmpty()) {
                                Screen.Login
                            } else {
                                Screen.Main
                            },
                        )
                    } else {
                        isFailure = true
                    }
                }
            }
        }
    }
}
