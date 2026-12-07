package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSLocale
import platform.Foundation.NSRunLoop
import platform.Foundation.NSRunLoopCommonModes
import platform.Foundation.NSSelectorFromString
import platform.Foundation.NSTimeZone
import platform.Foundation.timeZoneForSecondsFromGMT
import platform.QuartzCore.CADisplayLink
import platform.UIKit.UICalendarSelectionSingleDate
import platform.UIKit.UICalendarSelectionSingleDateDelegateProtocol
import platform.UIKit.UICalendarView
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UIFont
import platform.UIKit.UILabel
import platform.UIKit.UIView
import platform.darwin.NSObject
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

private const val REFERENCE_DATE_UNIX_OFFSET_SECONDS = 978_307_200.0
internal const val APP_BODY_FONT_NAME = "Sniglet-Regular"

private val activeNativeDateTimePickers = mutableMapOf<UIView, Int>()
private var nativeDateTimePickerGeneration = 0

@OptIn(ExperimentalForeignApi::class)
private class AppDatePicker : UIDatePicker {
    private val applyCalendarTypography: Boolean
    private val typographyDisplayLink = TypographyDisplayLink(this)
    var fadeInOnAppear = false

    constructor(applyCalendarTypography: Boolean) : super(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
        this.applyCalendarTypography = applyCalendarTypography
        preservesSuperviewLayoutMargins = false
        insetsLayoutMarginsFromSafeArea = false
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        tintColor = window?.tintColor ?: superview?.tintColor ?: UIColor.yellowColor
        if (applyCalendarTypography) applyCalendarTypography()
    }

    override fun didMoveToWindow() {
        super.didMoveToWindow()
        if (fadeInOnAppear && window != null) {
            fadeInOnAppear = false
            animateWithDuration(0.25) {
                alpha = 1.0
            }
        }
        if (applyCalendarTypography) typographyDisplayLink.update()
    }
}

@OptIn(ExperimentalForeignApi::class)
private class AppCalendarView : UICalendarView {
    private val typographyDisplayLink = TypographyDisplayLink(this)

    constructor() : super(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
        preservesSuperviewLayoutMargins = false
        insetsLayoutMarginsFromSafeArea = false
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        tintColor = window?.tintColor ?: superview?.tintColor ?: UIColor.yellowColor
        applyCalendarTypography()
    }

    override fun didMoveToWindow() {
        super.didMoveToWindow()
        if (alpha == 0.0 && window != null) {
            animateWithDuration(0.25) {
                alpha = 1.0
            }
        }
        typographyDisplayLink.update()
    }
}

@OptIn(ExperimentalForeignApi::class)
private class TypographyDisplayLink(
    private val view: UIView,
) {
    private var displayLink: CADisplayLink? = null

    fun update() {
        if (view.window == null) {
            displayLink?.invalidate()
            displayLink = null
        } else if (displayLink == null) {
            displayLink =
                CADisplayLink.displayLinkWithTarget(DisplayLinkTarget { view.applyCalendarTypography() }, NSSelectorFromString("tick")).apply {
                    addToRunLoop(NSRunLoop.mainRunLoop, NSRunLoopCommonModes)
                }
        }
    }
}

@OptIn(BetaInteropApi::class)
private class DisplayLinkTarget(
    private val onTick: () -> Unit,
) : NSObject() {
    @ObjCAction
    fun tick() {
        onTick()
    }
}

private fun UIView.applyCalendarTypography() {
    (this as? UILabel)?.let { label ->
        val currentFontName = label.font.fontName
        if (currentFontName != APP_BODY_FONT_NAME) {
            UIFont.fontWithName(APP_BODY_FONT_NAME, label.font.pointSize)?.let { label.font = it }
        }
    }
    subviews.forEach { (it as UIView).applyCalendarTypography() }
}

internal fun isNativeDateTimePickerVisible() = activeNativeDateTimePickers.keys.any { !it.hidden && it.window != null }

internal fun hideVisibleNativeDateTimePickers() {
    nativeDateTimePickerGeneration++
    activeNativeDateTimePickers.keys.forEach { it.hidden = true }
}

private fun <T : UIView> T.registerAsVisiblePicker(): T =
    also {
        activeNativeDateTimePickers[it] = nativeDateTimePickerGeneration
        tintColor = superview?.tintColor ?: UIColor.yellowColor
    }

private fun UIView.updateNativeAppearance() {
    hidden = activeNativeDateTimePickers[this] != nativeDateTimePickerGeneration
    tintColor = window?.tintColor ?: superview?.tintColor ?: UIColor.yellowColor
}

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun NativeDatePicker(
    selectedDateMillis: Long?,
    onSelectedDateChanged: (Long) -> Unit,
    modifier: Modifier,
) {
    val target = remember { DatePickerTarget(onSelectedDateChanged) }
    target.onSelectedDateChanged = onSelectedDateChanged
    if (!rememberNativePickerCreated()) {
        Spacer(modifier)
        return
    }
    UIKitView(
        factory = {
            AppDatePicker(applyCalendarTypography = true)
                .apply {
                    alpha = 0.0
                    fadeInOnAppear = true
                    datePickerMode = UIDatePickerMode.UIDatePickerModeDate
                    // Material date selections represent calendar days at UTC midnight.
                    timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
                    preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
                    addTarget(target, NSSelectorFromString("valueChanged:"), UIControlEventValueChanged)
                }.registerAsVisiblePicker()
        },
        update = { picker ->
            picker.updateNativeAppearance()
            selectedDateMillis?.let { millis ->
                val seconds = millis.toDouble() / 1000.0
                val currentSeconds = picker.date.timeIntervalSinceReferenceDate + REFERENCE_DATE_UNIX_OFFSET_SECONDS
                if (abs(currentSeconds - seconds) > 1.0) {
                    picker.setDate(
                        NSDate(timeIntervalSinceReferenceDate = seconds - REFERENCE_DATE_UNIX_OFFSET_SECONDS),
                        animated = false,
                    )
                }
            }
        },
        modifier = modifier,
        onRelease = { activeNativeDateTimePickers.remove(it) },
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.Cooperative(),
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun NativeCalendarDatePicker(
    selectedDateMillis: Long?,
    onSelectedDateChanged: (Long) -> Unit,
    isSelectableDate: (Long) -> Boolean,
    modifier: Modifier,
) {
    val target = remember { CalendarSelectionTarget(onSelectedDateChanged, isSelectableDate) }
    target.onSelectedDateChanged = onSelectedDateChanged
    target.isSelectableDate = isSelectableDate
    if (!rememberNativePickerCreated()) {
        Spacer(modifier.padding(horizontal = 12.dp))
        return
    }
    UIKitView(
        factory = {
            AppCalendarView()
                .apply {
                    alpha = 0.0
                    selectionBehavior = UICalendarSelectionSingleDate(target)
                }.registerAsVisiblePicker()
        },
        update = { calendarView ->
            calendarView.updateNativeAppearance()
            val selection = calendarView.selectionBehavior as UICalendarSelectionSingleDate
            selectedDateMillis?.takeIf { it != selection.selectedDate?.toUtcMillis() }?.let { millis ->
                val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
                val dateComponents =
                    NSDateComponents().apply {
                        year = date.year.toLong()
                        month = date.month.number.toLong()
                        day = date.day.toLong()
                    }
                selection.setSelectedDate(dateComponents, animated = false)
                calendarView.setVisibleDateComponents(dateComponents, animated = false)
            }
        },
        modifier = modifier.padding(horizontal = 12.dp),
        onRelease = { activeNativeDateTimePickers.remove(it) },
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.Cooperative(),
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

@Composable
private fun rememberNativePickerCreated(): Boolean {
    var pickerCreated by remember { mutableStateOf(false) }
    val pickerGeneration = remember { nativeDateTimePickerGeneration }
    LaunchedEffect(Unit) {
        delay(120.milliseconds)
        if (pickerGeneration == nativeDateTimePickerGeneration) pickerCreated = true
    }
    return pickerCreated
}

private fun NSDateComponents.toUtcMillis() = LocalDate(year.toInt(), month.toInt(), day.toInt()).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun NativeTimePicker(
    hour: Int,
    minute: Int,
    onTimeChanged: (Int, Int) -> Unit,
    modifier: Modifier,
) {
    val target = remember { TimePickerTarget(onTimeChanged) }
    target.onTimeChanged = onTimeChanged
    UIKitView(
        factory = {
            AppDatePicker(applyCalendarTypography = true)
                .apply {
                    datePickerMode = UIDatePickerMode.UIDatePickerModeTime
                    preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
                    locale = NSLocale(localeIdentifier = "de_DE")
                    addTarget(target, NSSelectorFromString("valueChanged:"), UIControlEventValueChanged)
                }.registerAsVisiblePicker()
        },
        update = { picker ->
            picker.updateNativeAppearance()
            val calendar = NSCalendar.currentCalendar
            val currentHour = calendar.component(NSCalendarUnitHour, picker.date).toInt()
            val currentMinute = calendar.component(NSCalendarUnitMinute, picker.date).toInt()
            if (currentHour != hour || currentMinute != minute) {
                calendar
                    .dateBySettingHour(hour.toLong(), minute.toLong(), 0, picker.date, 0u)
                    ?.let { picker.setDate(it, animated = false) }
            }
        },
        modifier = modifier,
        onRelease = { activeNativeDateTimePickers.remove(it) },
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.Cooperative(),
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

@OptIn(BetaInteropApi::class)
private class DatePickerTarget(
    var onSelectedDateChanged: (Long) -> Unit,
) : NSObject() {
    @ObjCAction
    fun valueChanged(sender: UIDatePicker) {
        val unixSeconds = sender.date.timeIntervalSinceReferenceDate + REFERENCE_DATE_UNIX_OFFSET_SECONDS
        val unixMillis = (unixSeconds * 1000.0).toLong()
        onSelectedDateChanged(unixMillis.floorDiv(86_400_000L) * 86_400_000L)
    }
}

private class CalendarSelectionTarget(
    var onSelectedDateChanged: (Long) -> Unit,
    var isSelectableDate: (Long) -> Boolean,
) : NSObject(),
    UICalendarSelectionSingleDateDelegateProtocol {
    @ObjCSignatureOverride
    override fun dateSelection(
        selection: UICalendarSelectionSingleDate,
        didSelectDate: NSDateComponents?,
    ) {
        didSelectDate?.let { onSelectedDateChanged(it.toUtcMillis()) }
    }

    @ObjCSignatureOverride
    override fun dateSelection(
        selection: UICalendarSelectionSingleDate,
        canSelectDate: NSDateComponents?,
    ) = canSelectDate?.let { isSelectableDate(it.toUtcMillis()) } ?: false
}

@OptIn(BetaInteropApi::class)
private class TimePickerTarget(
    var onTimeChanged: (Int, Int) -> Unit,
) : NSObject() {
    @ObjCAction
    fun valueChanged(sender: UIDatePicker) {
        val calendar = NSCalendar.currentCalendar
        onTimeChanged(
            calendar.component(NSCalendarUnitHour, sender.date).toInt(),
            calendar.component(NSCalendarUnitMinute, sender.date).toInt(),
        )
    }
}
