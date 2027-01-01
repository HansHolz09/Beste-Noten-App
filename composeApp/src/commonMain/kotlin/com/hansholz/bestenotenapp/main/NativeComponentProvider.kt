package com.hansholz.bestenotenapp.main

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.input.PlatformImeOptions
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val LocalNativeComponentsEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalNativeSwitch =
    compositionLocalOf<(@Composable (Boolean, (Boolean) -> Unit, Boolean, Modifier, Boolean, Boolean, String) -> Unit)?> { null }
internal val LocalNativeAppearanceSelector =
    compositionLocalOf<(@Composable (Int, (Int) -> Unit, Modifier) -> Unit)?> { null }
internal val LocalNativeSlider =
    compositionLocalOf<(@Composable (Int, (Int) -> Unit, Boolean, Modifier, Int, String, String) -> Unit)?> { null }
internal val LocalNativeDropdownMenu =
    compositionLocalOf<(@Composable (Boolean, () -> Unit, () -> Unit, List<String>, Int?, (Int) -> Unit, Modifier) -> Unit)?> { null }
internal val LocalNativeDropdownIcon = compositionLocalOf<ImageBitmap?> { null }
internal val LocalNativeAlignmentHaptic = compositionLocalOf<((Offset) -> Unit)?> { null }
internal val LocalNativeDialogBackdrop =
    compositionLocalOf<(@Composable (Modifier, () -> List<Rect>) -> Unit)?> { null }
internal val LocalNativePrimaryTabRow =
    compositionLocalOf<(@Composable (List<String>, Int, (Int) -> Unit, Boolean, Modifier, AnimatedVisibilityScope?) -> Unit)?> { null }
internal val LocalNativeInfoPopover = compositionLocalOf<((String, Rect?) -> Unit)?> { null }
internal val LocalNativeTopBarAction =
    compositionLocalOf<(@Composable (String?, String, () -> Unit) -> Unit)?> { null }
internal val LocalNativeDatePicker =
    compositionLocalOf<(@Composable (Long?, (Long) -> Unit, ((Long) -> Boolean)?, Modifier) -> Unit)?> { null }
internal val LocalNativeColorPicker =
    compositionLocalOf<(@Composable (Color, Rect, (Color) -> Unit, () -> Unit) -> Unit)?> { null }
internal val LocalNativeTimePicker =
    compositionLocalOf<(@Composable (Int, Int, (Int, Int) -> Unit, Modifier) -> Unit)?> { null }
internal val LocalHideNativeDateTimePickers = compositionLocalOf { {} }
internal val LocalPrewarmNativeDateTimePickers = compositionLocalOf<(calendarView: Boolean) -> Unit> { {} }
internal val LocalGlobalEasterEgg = compositionLocalOf<((String) -> Unit)?> { null }
internal val LocalHideNativeInterop = compositionLocalOf { {} }
internal val LocalNavigationDrawerTopPadding = compositionLocalOf<Dp?> { null }
internal val LocalNativeContentTopPadding = compositionLocalOf<Dp?> { null }
internal val LocalNativeToastLift = compositionLocalOf { 0.dp }
internal val LocalNativeBottomBarPadding = compositionLocalOf<Dp?> { null }
internal val LocalVerticalBarInsetReduction = compositionLocalOf<WindowInsets?> { null }
internal val LocalNativeKeyboardHandoff = compositionLocalOf<((() -> Unit) -> Unit)?> { null }
internal val LocalNativeTextInputOptions = compositionLocalOf<((ContentType?) -> PlatformImeOptions)?> { null }
