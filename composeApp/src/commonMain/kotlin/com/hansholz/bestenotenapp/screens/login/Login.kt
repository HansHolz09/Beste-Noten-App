package com.hansholz.bestenotenapp.screens.login

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.login_access_token
import bestenotenapp.composeapp.generated.resources.login_biometry_reason
import bestenotenapp.composeapp.generated.resources.login_biometry_reason_macos
import bestenotenapp.composeapp.generated.resources.login_confirm_code
import bestenotenapp.composeapp.generated.resources.login_direct
import bestenotenapp.composeapp.generated.resources.login_error_failed
import bestenotenapp.composeapp.generated.resources.login_error_no_code_in_clipboard
import bestenotenapp.composeapp.generated.resources.login_forgot_password
import bestenotenapp.composeapp.generated.resources.login_headline
import bestenotenapp.composeapp.generated.resources.login_hide_password
import bestenotenapp.composeapp.generated.resources.login_identifier
import bestenotenapp.composeapp.generated.resources.login_more_options
import bestenotenapp.composeapp.generated.resources.login_open_grades_from_json
import bestenotenapp.composeapp.generated.resources.login_or
import bestenotenapp.composeapp.generated.resources.login_password
import bestenotenapp.composeapp.generated.resources.login_paste_code
import bestenotenapp.composeapp.generated.resources.login_paste_from_clipboard
import bestenotenapp.composeapp.generated.resources.login_please_wait
import bestenotenapp.composeapp.generated.resources.login_privacy_policy
import bestenotenapp.composeapp.generated.resources.login_require_biometry
import bestenotenapp.composeapp.generated.resources.login_show_password
import bestenotenapp.composeapp.generated.resources.login_stay_logged_in
import bestenotenapp.composeapp.generated.resources.login_submit
import bestenotenapp.composeapp.generated.resources.login_title
import bestenotenapp.composeapp.generated.resources.login_two_factor_code
import bestenotenapp.composeapp.generated.resources.login_use_demo_account
import bestenotenapp.composeapp.generated.resources.login_with_beste_schule
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Content_paste
import com.composables.icons.materialsymbols.rounded.Login
import com.composables.icons.materialsymbols.rounded.Visibility
import com.composables.icons.materialsymbols.rounded.Visibility_off
import com.hansholz.bestenotenapp.api.ManagedPersonalAccessToken
import com.hansholz.bestenotenapp.api.PasswordLoginException
import com.hansholz.bestenotenapp.api.PasswordLoginStep
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedBasicTextField
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextField
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrate
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.onSecondaryClick
import com.hansholz.bestenotenapp.data.DemoOptions
import com.hansholz.bestenotenapp.main.ExactPlatform
import com.hansholz.bestenotenapp.main.LocalBiometricAuthenticationAvailable
import com.hansholz.bestenotenapp.main.LocalRequireBiometricAuthentification
import com.hansholz.bestenotenapp.main.LocalTimetableBlockViewEnabled
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.main.getExactPlatform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.main.isStoreDistribution
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.resolve
import dev.chrisbanes.haze.hazeSource
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalComposeUiApi::class)
@Composable
fun Login(
    viewModel: ViewModel,
    onNavigateHome: () -> Unit,
    onNavigateToGrades: () -> Unit,
) = kSafeProviderCompose(viewModel.kSafe) {
    val loginViewModel = viewModel { LoginViewModel() }

    val scope = viewModel.viewModelScope

    val vibrator = rememberEnhancedVibrator()

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val biometryReason =
        stringResource(if (getExactPlatform() == ExactPlatform.MACOS) Res.string.login_biometry_reason_macos else Res.string.login_biometry_reason)
    val animationsEnabled by LocalAnimationsEnabled.current
    var timetableBlockViewEnabled by LocalTimetableBlockViewEnabled.current
    var requireBiometricAuthentification by LocalRequireBiometricAuthentification.current

    var showWelcomeIntro by rememberSaveable { mutableStateOf(!get("loginWelcomeCompleted", false)) }
    var welcomeChromeAlpha by remember { mutableFloatStateOf(if (showWelcomeIntro && animationsEnabled) 0f else 1f) }
    var stayLoggedIn by rememberSaveable { mutableStateOf(true) }
    var otherOptions by rememberSaveable { mutableStateOf(getPlatform() == Platform.WEB) }
    val identifier = rememberTextFieldState()
    val password = rememberTextFieldState()
    var passwordVisible by remember { mutableStateOf(false) }
    var demoOptions by remember { mutableStateOf(DemoOptions.random(true)) }
    var demoOptionsVisible by remember { mutableStateOf(false) }

    val startDemo: (DemoOptions) -> Unit = { options ->
        if (!viewModel.isDemoAccount.value) {
            viewModel.loginDemo(
                options = options,
                isLoading = { loginViewModel.isLoading = it },
                applySettings = { timetableBlockViewEnabled = it },
                onNavigateHome = onNavigateHome,
            )
        }
    }
    val code = rememberTextFieldState()
    val passwordFocus = remember { FocusRequester() }
    val codeFocus = remember { FocusRequester() }
    var identifierFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }
    var tokenFocused by remember { mutableStateOf(false) }
    var codeFocused by remember { mutableStateOf(false) }
    val loginScrollState = rememberScrollState()
    var loginViewportBottom by remember { mutableStateOf(0f) }
    var loginOptionsBottom by remember { mutableStateOf(0f) }
    val loginOptionsModifier =
        Modifier.onGloballyPositioned {
            loginOptionsBottom = it.positionInRoot().y + it.size.height + loginScrollState.value
        }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val loginInputFocused = identifierFocused || passwordFocused || tokenFocused || codeFocused

    LaunchedEffect(imeBottom, identifierFocused, passwordFocused, tokenFocused, codeFocused) {
        if (imeBottom > 0 && loginInputFocused) {
            withFrameNanos {}
            if (loginOptionsBottom > 0 && loginViewportBottom > 0) {
                val target = (loginOptionsBottom - loginViewportBottom + imeBottom).roundToInt().coerceIn(0, loginScrollState.maxValue)
                loginScrollState.animateScrollTo(target)
            }
        }
    }

    LaunchedEffect(loginViewModel.twoFactorRequired) {
        if (loginViewModel.twoFactorRequired) {
            withFrameNanos {}
            codeFocus.requestFocus()
        }
    }

    suspend fun runLogin(handleToken: suspend () -> Unit): Boolean {
        if (loginViewModel.isLoading) return false
        return viewModel.login(
            stayLoggedIn = stayLoggedIn,
            isLoading = { loginViewModel.isLoading = it },
            applySettings = { timetableBlockViewEnabled = it },
            onNavigateHome = onNavigateHome,
            chooseStudent = { students ->
                loginViewModel.chosenStudent = null
                loginViewModel.students = students
                snapshotFlow { loginViewModel.chosenStudent }.filterNotNull().first()
            },
            handleToken = handleToken,
        )
    }

    suspend fun completeNativeLogin(credential: ManagedPersonalAccessToken) {
        val success = runLogin { viewModel.acceptManagedPat(credential) }
        if (!success) viewModel.discardManagedPat(credential) { uriHandler.openUri("https://beste.schule/me/passport") }
        loginViewModel.resetPasswordLogin()
    }

    fun submitNativeLogin() {
        if (loginViewModel.isSubmitting) return
        if (if (loginViewModel.twoFactorRequired) code.text.length != 6 else identifier.text.isBlank() || password.text.isBlank()) return
        scope.launch {
            loginViewModel.isSubmitting = true
            loginViewModel.loginError = null
            try {
                val step =
                    if (loginViewModel.twoFactorRequired) {
                        loginViewModel.passwordLogin.submitCode(code.text.toString())
                    } else {
                        loginViewModel.passwordLogin.submitCredentials(identifier.text.trim().toString(), password.text.toString())
                    }
                when (step) {
                    PasswordLoginStep.TwoFactorRequired -> {
                        code.clearText()
                        loginViewModel.twoFactorRequired = true
                    }

                    is PasswordLoginStep.Complete -> {
                        completeNativeLogin(step.credential)
                        password.clearText()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                loginViewModel.loginError = (e as? PasswordLoginException)?.text ?: localizedText(Res.string.login_error_failed)
            } finally {
                loginViewModel.isSubmitting = false
            }
        }
    }

    @Suppress("DEPRECATION")
    BackHandler(enabled = otherOptions && !loginViewModel.isLoading && getPlatform() != Platform.WEB) { otherOptions = false }

    @Suppress("DEPRECATION")
    BackHandler(enabled = loginViewModel.twoFactorRequired && !loginViewModel.isSubmitting) {
        loginViewModel.resetPasswordLogin()
        code.clearText()
    }

    TopAppBarScaffold(
        title = stringResource(Res.string.login_title),
        topBarModifier = Modifier.graphicsLayer { alpha = welcomeChromeAlpha },
        hazeState = viewModel.hazeBackgroundState3,
    ) { innerPadding, topAppBarBackground ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .hazeSource(viewModel.hazeBackgroundState3)
                    .hazeSourceTopFade()
                    .onGloballyPositioned { loginViewportBottom = it.boundsInRoot().bottom },
            contentAlignment = Alignment.Center,
        ) {
            val width = this.maxWidth
            val modifier = if (width >= 780.dp) Modifier.width(400.dp) else Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            EnhancedAnimatedContent(
                targetState = loginViewModel.isLoading,
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center,
            ) { targetState ->
                if (targetState) {
                    ContainedLoadingIndicator(Modifier.padding(innerPadding))
                } else {
                    LoginWelcome(
                        playIntro = showWelcomeIntro,
                        animationsEnabled = animationsEnabled,
                        onChromeAlphaChanged = { welcomeChromeAlpha = it },
                        onIntroCompleted = {
                            showWelcomeIntro = false
                            put("loginWelcomeCompleted", true)
                        },
                    ) { welcomeHeader, formModifier, introFinished ->
                        Box(
                            modifier = Modifier.fillMaxWidth().verticalScroll(loginScrollState, enabled = introFinished),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .padding(vertical = 20.dp)
                                        .padding(innerPadding)
                                        .consumeWindowInsets(innerPadding)
                                        .imePadding(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                welcomeHeader()
                                Column(
                                    modifier = formModifier,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Spacer(Modifier.height(30.dp))
                                    Text(
                                        text = stringResource(Res.string.login_headline),
                                        modifier = modifier,
                                        fontFamily = FontFamilies.Schoolbell,
                                        textAlign = TextAlign.Center,
                                        style = typography.headlineMedium,
                                    )
                                    Spacer(Modifier.height(30.dp))
                                    EnhancedAnimatedContent(
                                        targetState = otherOptions,
                                        modifier = modifier,
                                        contentAlignment = Alignment.Center,
                                    ) { showOtherOptions ->
                                        if (showOtherOptions) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                val textFieldState = rememberTextFieldState()
                                                EnhancedTextField(
                                                    state = textFieldState,
                                                    modifier = Modifier.fillMaxWidth().onFocusChanged { tokenFocused = it.isFocused },
                                                    leadingIcon = {
                                                        EnhancedIconButton(onClick = {
                                                            scope.launch { textFieldState.setTextAndPlaceCursorAtEnd(clipboard.getText()?.text ?: "") }
                                                        }) {
                                                            Icon(
                                                                imageVector = MaterialSymbols.Rounded.Content_paste,
                                                                contentDescription = stringResource(Res.string.login_paste_from_clipboard),
                                                            )
                                                        }
                                                    },
                                                    trailingIcon = {
                                                        EnhancedIconButton(
                                                            onClick = { scope.launch { runLogin { viewModel.authToken.value = textFieldState.text.trim().toString() } } },
                                                            enabled = textFieldState.text.isNotBlank(),
                                                        ) {
                                                            Icon(
                                                                imageVector = MaterialSymbols.Rounded.Login,
                                                                contentDescription = stringResource(Res.string.login_submit),
                                                            )
                                                        }
                                                    },
                                                    placeholder = { Text(stringResource(Res.string.login_access_token)) },
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                    onKeyboardAction =
                                                        KeyboardActionHandler {
                                                            if (textFieldState.text.isNotBlank()) {
                                                                scope.launch { runLogin { viewModel.authToken.value = textFieldState.text.trim().toString() } }
                                                            }
                                                        },
                                                    lineLimits = TextFieldLineLimits.SingleLine,
                                                )
                                                Text(stringResource(Res.string.login_or))
                                                EnhancedButton(
                                                    onClick = {
                                                        scope.launch {
                                                            runLogin {
                                                                if (!viewModel.getAccessToken()) error("Could not get Token")
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(Res.string.login_with_beste_schule))
                                                }
                                                EnhancedButton(
                                                    onClick = { scope.launch { viewModel.openGradesFromJson(onNavigateToGrades) } },
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Text(stringResource(Res.string.login_open_grades_from_json))
                                                }
                                                EnhancedButton(
                                                    onClick = { startDemo(DemoOptions.random(false)) },
                                                    modifier =
                                                        Modifier.fillMaxWidth().onSecondaryClick {
                                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                            demoOptions = DemoOptions.random(true)
                                                            demoOptionsVisible = true
                                                        },
                                                ) {
                                                    Text(stringResource(Res.string.login_use_demo_account))
                                                }
                                            }
                                        } else {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                EnhancedTextField(
                                                    state = identifier,
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .onFocusChanged { identifierFocused = it.isFocused },
                                                    label = { Text(stringResource(Res.string.login_identifier)) },
                                                    lineLimits = TextFieldLineLimits.SingleLine,
                                                    enabled = !loginViewModel.isSubmitting && !loginViewModel.twoFactorRequired,
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                                    onKeyboardAction = { passwordFocus.requestFocus() },
                                                    contentType = ContentType.Username,
                                                )
                                                EnhancedTextField(
                                                    state = password,
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .focusRequester(passwordFocus)
                                                            .onFocusChanged { passwordFocused = it.isFocused },
                                                    label = { Text(stringResource(Res.string.login_password)) },
                                                    trailingIcon = {
                                                        EnhancedIconButton(
                                                            onClick = { passwordVisible = !passwordVisible },
                                                            enabled = !loginViewModel.isSubmitting && !loginViewModel.twoFactorRequired,
                                                        ) {
                                                            EnhancedAnimatedContent(passwordVisible) { visible ->
                                                                Icon(
                                                                    imageVector = if (visible) MaterialSymbols.Rounded.Visibility_off else MaterialSymbols.Rounded.Visibility,
                                                                    contentDescription =
                                                                        stringResource(
                                                                            if (visible) Res.string.login_hide_password else Res.string.login_show_password,
                                                                        ),
                                                                )
                                                            }
                                                        }
                                                    },
                                                    enabled = !loginViewModel.isSubmitting && !loginViewModel.twoFactorRequired,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                                    onKeyboardAction = { submitNativeLogin() },
                                                    textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                                                    contentType = ContentType.Password,
                                                )
                                                EnhancedAnimatedVisibility(loginViewModel.twoFactorRequired) {
                                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text(
                                                            text = stringResource(Res.string.login_two_factor_code),
                                                            modifier = Modifier.fillMaxWidth(),
                                                            textAlign = TextAlign.Center,
                                                        )
                                                        EnhancedBasicTextField(
                                                            state = code,
                                                            inputTransformation =
                                                                InputTransformation {
                                                                    val digits = asCharSequence().filter(Char::isDigit).take(6)
                                                                    if (digits.length != length) replace(0, length, digits)
                                                                },
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxWidth()
                                                                    .height(56.dp)
                                                                    .focusRequester(codeFocus)
                                                                    .onFocusChanged { codeFocused = it.isFocused },
                                                            enabled = !loginViewModel.isSubmitting,
                                                            lineLimits = TextFieldLineLimits.SingleLine,
                                                            textStyle = typography.titleLarge.copy(color = Color.Transparent),
                                                            cursorBrush = SolidColor(Color.Transparent),
                                                            keyboardOptions =
                                                                KeyboardOptions(
                                                                    keyboardType = KeyboardType.Number,
                                                                    imeAction = ImeAction.Done,
                                                                ),
                                                            onKeyboardAction = { submitNativeLogin() },
                                                            decorator = { innerTextField ->
                                                                Box {
                                                                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                        repeat(6) { index ->
                                                                            Box(
                                                                                modifier =
                                                                                    Modifier
                                                                                        .weight(1f)
                                                                                        .fillMaxHeight()
                                                                                        .border(
                                                                                            1.dp,
                                                                                            if (index == code.text.length) colorScheme.primary else colorScheme.outline,
                                                                                            RoundedCornerShape(12.dp),
                                                                                        ),
                                                                                contentAlignment = Alignment.Center,
                                                                            ) {
                                                                                Text(
                                                                                    code.text
                                                                                        .getOrNull(index)
                                                                                        ?.toString()
                                                                                        .orEmpty(),
                                                                                    style = typography.titleLarge,
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                    Box(Modifier.matchParentSize()) { innerTextField() }
                                                                }
                                                            },
                                                            contentType = ContentType.SmsOtpCode,
                                                        )
                                                        EnhancedTextButton(
                                                            onClick = {
                                                                val digits =
                                                                    clipboard
                                                                        .getText()
                                                                        ?.text
                                                                        .orEmpty()
                                                                        .filter(Char::isDigit)
                                                                if (digits.length == 6) {
                                                                    code.setTextAndPlaceCursorAtEnd(digits)
                                                                    loginViewModel.loginError = null
                                                                } else {
                                                                    loginViewModel.loginError = localizedText(Res.string.login_error_no_code_in_clipboard)
                                                                }
                                                            },
                                                            modifier = Modifier.align(Alignment.CenterHorizontally),
                                                            enabled = !loginViewModel.isSubmitting,
                                                        ) {
                                                            Icon(MaterialSymbols.Rounded.Content_paste, null)
                                                            Spacer(Modifier.width(8.dp))
                                                            Text(stringResource(Res.string.login_paste_code))
                                                        }
                                                    }
                                                }
                                                EnhancedAnimatedVisibility(loginViewModel.loginError != null) {
                                                    Text(
                                                        text = loginViewModel.loginError?.resolve().orEmpty(),
                                                        modifier = Modifier.fillMaxWidth(),
                                                        color = colorScheme.error,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                                EnhancedButton(
                                                    onClick = ::submitNativeLogin,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    enabled =
                                                        !loginViewModel.isSubmitting &&
                                                            if (loginViewModel.twoFactorRequired) {
                                                                code.text.length == 6
                                                            } else {
                                                                identifier.text.isNotBlank() &&
                                                                    password.text.isNotBlank()
                                                            },
                                                ) {
                                                    EnhancedAnimatedContent(
                                                        if (loginViewModel.isSubmitting) {
                                                            Res.string.login_please_wait
                                                        } else if (loginViewModel.twoFactorRequired) {
                                                            Res.string.login_confirm_code
                                                        } else {
                                                            Res.string.login_submit
                                                        },
                                                    ) { Text(stringResource(it)) }
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(modifier.padding(top = 10.dp))
                                    Row(
                                        modifier =
                                            modifier
                                                .then(if (LocalBiometricAuthenticationAvailable.current) Modifier else loginOptionsModifier)
                                                .clip(shapes.medium)
                                                .clickable {
                                                    val newValue = !stayLoggedIn
                                                    stayLoggedIn = newValue
                                                    vibrator.enhancedVibrate(
                                                        if (newValue) {
                                                            EnhancedVibrations.TOGGLE_ON
                                                        } else {
                                                            EnhancedVibrations.TOGGLE_OFF
                                                        },
                                                    )
                                                }.padding(start = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        val stayLoggedInText = stringResource(Res.string.login_stay_logged_in)
                                        Text(
                                            text = stayLoggedInText,
                                            modifier = Modifier.weight(1f),
                                            style = typography.bodyLarge,
                                        )
                                        EnhancedCheckbox(
                                            checked = stayLoggedIn,
                                            onCheckedChange = { stayLoggedIn = it },
                                            modifier = Modifier.semantics { contentDescription = stayLoggedInText },
                                        )
                                    }
                                    if (LocalBiometricAuthenticationAvailable.current) {
                                        Row(
                                            modifier =
                                                modifier
                                                    .then(loginOptionsModifier)
                                                    .clip(shapes.medium)
                                                    .clickable {
                                                        val newValue = !requireBiometricAuthentification
                                                        if (newValue) {
                                                            KSafeBiometrics.verifyBiometricDirect(biometryReason) { isSuccessful ->
                                                                if (isSuccessful) {
                                                                    requireBiometricAuthentification = newValue
                                                                    putSecure("requireBiometricAuthentification", newValue)
                                                                }
                                                            }
                                                        } else {
                                                            requireBiometricAuthentification = newValue
                                                            putSecure("requireBiometricAuthentification", newValue)
                                                        }
                                                        vibrator.enhancedVibrate(
                                                            if (newValue) {
                                                                EnhancedVibrations.TOGGLE_ON
                                                            } else {
                                                                EnhancedVibrations.TOGGLE_OFF
                                                            },
                                                        )
                                                    }.padding(start = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            val requireBiometryText = stringResource(Res.string.login_require_biometry)
                                            Text(
                                                text = requireBiometryText,
                                                modifier = Modifier.weight(1f),
                                                style = typography.bodyLarge,
                                            )
                                            EnhancedCheckbox(
                                                checked = requireBiometricAuthentification,
                                                onCheckedChange = {
                                                    if (it) {
                                                        KSafeBiometrics.verifyBiometricDirect(biometryReason) { isSuccessful ->
                                                            if (isSuccessful) {
                                                                requireBiometricAuthentification = it
                                                                putSecure("requireBiometricAuthentification", it)
                                                            }
                                                        }
                                                    } else {
                                                        requireBiometricAuthentification = it
                                                        putSecure("requireBiometricAuthentification", it)
                                                    }
                                                },
                                                modifier = Modifier.semantics { contentDescription = requireBiometryText },
                                            )
                                        }
                                    }
                                    if (getPlatform() != Platform.WEB) {
                                        EnhancedOutlinedButton(
                                            onClick = {
                                                otherOptions = !otherOptions
                                                loginViewModel.resetPasswordLogin()
                                                password.clearText()
                                                code.clearText()
                                            },
                                            modifier = modifier,
                                        ) {
                                            EnhancedAnimatedContent(otherOptions) {
                                                Text(stringResource(if (it) Res.string.login_direct else Res.string.login_more_options))
                                            }
                                        }
                                    }
                                    EnhancedAnimatedVisibility(!otherOptions) {
                                        EnhancedTextButton(
                                            onClick = { uriHandler.openUri("https://beste.schule/password/reset") },
                                            modifier = modifier,
                                        ) {
                                            Text(stringResource(Res.string.login_forgot_password))
                                        }
                                    }
                                    if (isStoreDistribution()) {
                                        EnhancedTextButton(
                                            onClick = { uriHandler.openUri("https://github.com/HansHolz09/Beste-Noten-App/blob/main/PRIVACY.md") },
                                            modifier = modifier,
                                            colors = ButtonDefaults.textButtonColors(contentColor = colorScheme.onSurfaceVariant),
                                        ) {
                                            Text(stringResource(Res.string.login_privacy_policy))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        topAppBarBackground(innerPadding.calculateTopPadding())
    }

    ChooseStudentDialog(
        visible = loginViewModel.students.isNotEmpty(),
        students = loginViewModel.students,
    ) {
        loginViewModel.chosenStudent = it
        loginViewModel.students = emptyList()
    }
    DemoOptionsDialog(
        visible = demoOptionsVisible,
        options = demoOptions,
        onOptionsChange = { demoOptions = it },
        onConfirm = {
            demoOptionsVisible = false
            startDemo(demoOptions)
        },
        onDismissRequest = { demoOptionsVisible = false },
    )
}
