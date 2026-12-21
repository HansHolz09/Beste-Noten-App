package com.hansholz.bestenotenapp.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.hansholz.bestenotenapp.screens.website.toImageBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.delay
import platform.CoreGraphics.CGAffineTransformMakeTranslation
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSStringFromClass
import platform.QuartzCore.CALayer
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UICollectionView
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventEditingDidEnd
import platform.UIKit.UIControlEventEditingDidEndOnExit
import platform.UIKit.UIControlStateNormal
import platform.UIKit.UIFont
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIImage
import platform.UIKit.UIImageRenderingMode
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UILabel
import platform.UIKit.UIMenu
import platform.UIKit.UIMenuElementState
import platform.UIKit.UIStackView
import platform.UIKit.UIView
import platform.objc.object_getClass
import kotlin.time.Duration.Companion.milliseconds

private const val ICON_SIZE = 24.0
private const val MENU_TITLE_INSET = 20.0
private const val SELECTED_TITLE_OFFSET = 6.0

@OptIn(ExperimentalForeignApi::class)
private val dropdownImage: UIImage? by lazy {
    val symbol = UIImage.systemImageNamed("chevron.up.chevron.down", withConfiguration = UIImageSymbolConfiguration.configurationWithPointSize(15.0)) ?: return@lazy null
    UIGraphicsImageRenderer(size = CGSizeMake(ICON_SIZE, ICON_SIZE))
        .imageWithActions { _ ->
            symbol.size.useContents { symbol.drawInRect(CGRectMake((ICON_SIZE - width) / 2, (ICON_SIZE - height) / 2, width, height)) }
        }.imageWithRenderingMode(UIImageRenderingMode.UIImageRenderingModeAlwaysTemplate)
}

internal fun nativeDropdownIcon(): ImageBitmap? = dropdownImage?.toImageBitmap()

@OptIn(BetaInteropApi::class)
private fun UIView.applyMenuTypography(inMenu: Boolean = false): Boolean {
    val isMenu = inMenu || NSStringFromClass(object_getClass(this)!!).contains("ContextMenu")
    var changed = false
    if (isMenu) {
        (this as? UILabel)?.let { label ->
            if (label.font.fontName != APP_BODY_FONT_NAME) {
                UIFont.fontWithName(APP_BODY_FONT_NAME, label.font.pointSize)?.let {
                    label.font = it
                    label.invalidateIntrinsicContentSize()
                    changed = true
                }
            }
        }
    }
    subviews.forEach { if ((it as UIView).applyMenuTypography(isMenu)) changed = true }
    if (changed) {
        setNeedsLayout()
        if (this is UICollectionView) collectionViewLayout.invalidateLayout()
    }
    return changed
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun UIView.alignMenuTitles(selectedTitle: String?) {
    if (NSStringFromClass(object_getClass(this)!!).contains("ContextMenuCellContentView")) {
        subviews.filterIsInstance<UIStackView>().forEach { stack ->
            val offset =
                if (stack.subviews.any { (it as? UILabel)?.text == selectedTitle }) {
                    SELECTED_TITLE_OFFSET
                } else {
                    MENU_TITLE_INSET - (stack.center.useContents { x } - stack.bounds.useContents { size.width } / 2)
                }
            stack.transform = CGAffineTransformMakeTranslation(offset, 0.0)
        }
    } else {
        subviews.forEach { (it as UIView).alignMenuTitles(selectedTitle) }
    }
}

private fun CALayer.isAnimating(): Boolean = !animationKeys().isNullOrEmpty() || sublayers?.any { (it as CALayer).isAnimating() } == true

private fun UIButton.isSettled() = window != null && !hidden && !highlighted && ((layer.presentationLayer())?.opacity ?: layer.opacity) == 1f && !layer.isAnimating()

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NativeDropdownMenu(
    createButton: () -> UIButton,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onClosed: () -> Unit,
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val currentOnClosed by rememberUpdatedState(onClosed)
    val tint = LocalContentColor.current
    var closing by remember { mutableStateOf(false) }
    val button =
        remember {
            createButton().apply {
                setImage(dropdownImage, forState = UIControlStateNormal)
                showsMenuAsPrimaryAction = true
                addAction(UIAction.actionWithHandler { closing = true }, forControlEvents = UIControlEventEditingDidEnd)
                addAction(UIAction.actionWithHandler { currentOnClosed() }, forControlEvents = UIControlEventEditingDidEndOnExit)
            }
        }

    DisposableEffect(Unit) {
        onDispose { button.contextMenuInteraction?.dismissMenu() }
    }
    LaunchedEffect(expanded) {
        if (!expanded) return@LaunchedEffect
        closing = false
        while (button.window == null) withFrameNanos {}
        withFrameNanos {}
        button.performPrimaryAction()
        var frames = 0
        var menuSeen = false
        while (!closing && (menuSeen || frames++ < 120)) {
            button.window
                ?.windowScene
                ?.windows
                ?.forEach {
                    if ((it as UIView).applyMenuTypography()) menuSeen = true
                    if (menuSeen) it.alignMenuTitles(options.getOrNull(selectedIndex ?: -1))
                }
            withFrameNanos {}
        }
        if (!menuSeen && !closing) currentOnDismissRequest()
    }
    LaunchedEffect(closing) {
        if (!closing) return@LaunchedEffect
        delay(200.milliseconds)
        currentOnDismissRequest()
        while (button.isSettled()) withFrameNanos {}
        while (!button.isSettled()) withFrameNanos {}
        currentOnClosed()
    }

    UIKitView(
        factory = { button },
        modifier = modifier,
        update = {
            it.tintColor = UIColor.colorWithRed(tint.red.toDouble(), tint.green.toDouble(), tint.blue.toDouble(), tint.alpha.toDouble())
            if (!closing) {
                it.menu =
                    UIMenu.menuWithTitle(
                        title = "",
                        children =
                            options.mapIndexed { index, option ->
                                UIAction.actionWithTitle(option, image = null, identifier = null) { currentOnSelect(index) }.apply {
                                    state = if (index == selectedIndex) UIMenuElementState.UIMenuElementStateOn else UIMenuElementState.UIMenuElementStateOff
                                }
                            },
                    )
            }
        },
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}
