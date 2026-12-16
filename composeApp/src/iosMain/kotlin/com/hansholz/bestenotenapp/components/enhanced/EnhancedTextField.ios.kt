package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.uikit.LocalUIView
import com.hansholz.bestenotenapp.main.LocalNativeKeyboardHandoff
import com.hansholz.bestenotenapp.main.LocalNativeTextInputOptions
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.COpaquePointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.staticCFunction
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreGraphics.CGRectIsEmpty
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIScrollView
import platform.UIKit.UITextContentType
import platform.UIKit.UITextContentTypeOneTimeCode
import platform.UIKit.UITextContentTypePassword
import platform.UIKit.UITextContentTypeUsername
import platform.UIKit.UITextField
import platform.UIKit.UITextInputProtocol
import platform.UIKit.UIView
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.objc.class_replaceMethod
import platform.objc.object_getClass
import platform.objc.sel_registerName
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun EnhancedNativeTextInputProvider(content: @Composable () -> Unit) {
    val options =
        remember {
            { contentType: ContentType? ->
                PlatformImeOptions {
                    usingNativeTextInput(true)
                    contentType?.toTextContentType()?.let { textContentType(it) }
                }
            }
        }
    CompositionLocalProvider(
        LocalNativeTextInputOptions provides options,
        LocalEnhancedTextFieldFocusOwner provides remember { mutableStateOf(null) },
        LocalNativeTextInputRefresh provides rememberNativeTextInputRefresh(),
        LocalNativeAutofillPreparation provides rememberNativeAutofillPreparation(),
        LocalNativeKeyboardHandoff provides rememberNativeKeyboardHandoff(),
        content = content,
    )
}

@Composable
private fun rememberNativeKeyboardHandoff(): ((() -> Unit) -> Unit) {
    val view = LocalUIView.current
    val scope = rememberCoroutineScope()
    return remember(view, scope) {
        { action ->
            action()
            dispatch_async(dispatch_get_main_queue()) {
                val input = view.focusedTextInput() as? UIView
                if (input == null || input.canBecomeFirstResponder()) return@dispatch_async
                // Keep the keyboard active while Compose replaces its native text input view.
                // The keeper refuses to resign, so Compose's overlay view (which has no keyboard)
                // cannot grab first responder in between; it hands over to the next text input itself.
                val keeper = KeyboardKeeper()
                keeper.alpha = 0.01
                view.addSubview(keeper)
                keeper.becomeFirstResponder()
                scope.launch {
                    try {
                        withTimeoutOrNull(750.milliseconds) {
                            while (keeper.isFirstResponder()) {
                                val next = view.findTextInput { it !== keeper && it !== input && it.canBecomeFirstResponder() }
                                if (next != null) {
                                    keeper.holding = false
                                    next.becomeFirstResponder()
                                    break
                                }
                                withFrameNanos {}
                            }
                        }
                    } finally {
                        keeper.holding = false
                        keeper.resignFirstResponder()
                        keeper.removeFromSuperview()
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberNativeTextInputRefresh(): () -> Unit {
    val view = LocalUIView.current
    return remember(view) {
        {
            view.focusedTextInput()?.let { input ->
                input.inputDelegate()?.selectionWillChange(input)
                input.inputDelegate()?.selectionDidChange(input)
            }
        }
    }
}

// UIKit only autofills text inputs that are editable and have a size before they are focused.
// Compose 1.13.0 provides neither (CMP-11173).
@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
@Composable
private fun rememberNativeAutofillPreparation(): () -> Unit {
    val view = LocalUIView.current
    return remember(view) {
        {
            dispatch_async(dispatch_get_main_queue()) {
                generateSequence {
                    view.findTextInput { input ->
                        CGRectIsEmpty(input.frame) && (input.superview as? UIScrollView)?.let { !CGRectIsEmpty(it.bounds) } == true
                    }
                }.forEach { input ->
                    input.superview?.let { input.setFrame(it.bounds) }
                    class_replaceMethod(object_getClass(input), sel_registerName("isEditable"), alwaysEditable.reinterpret(), "B@:")
                }
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private val alwaysEditable = staticCFunction { _: COpaquePointer?, _: COpaquePointer? -> true }

private fun ContentType.toTextContentType(): UITextContentType =
    when (this) {
        ContentType.Username -> UITextContentTypeUsername
        ContentType.Password -> UITextContentTypePassword
        ContentType.SmsOtpCode -> UITextContentTypeOneTimeCode
        else -> null
    }

@OptIn(ExperimentalForeignApi::class)
private class KeyboardKeeper : UITextField(frame = CGRectMake(0.0, 0.0, 1.0, 1.0)) {
    var holding = true

    override fun canResignFirstResponder(): Boolean = !holding
}

private fun UIView.findTextInput(predicate: (UIView) -> Boolean): UIView? =
    subviews.firstNotNullOfOrNull { child ->
        (child as? UIView)?.let { if (it is UITextInputProtocol && predicate(it)) it else it.findTextInput(predicate) }
    }

private fun UIView.focusedTextInput(): UITextInputProtocol? {
    if (isFirstResponder()) return this as? UITextInputProtocol
    return subviews.firstNotNullOfOrNull { (it as? UIView)?.focusedTextInput() }
}
