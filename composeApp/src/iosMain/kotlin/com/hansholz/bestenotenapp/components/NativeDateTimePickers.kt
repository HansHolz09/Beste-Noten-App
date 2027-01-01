package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrator
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.useContents
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import platform.CoreGraphics.CGAffineTransformMakeScale
import platform.CoreGraphics.CGPoint
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRect
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSBundle
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSRunLoop
import platform.Foundation.NSRunLoopCommonModes
import platform.Foundation.NSSelectorFromString
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.timeZoneForSecondsFromGMT
import platform.QuartzCore.CABasicAnimation
import platform.QuartzCore.CADisplayLink
import platform.QuartzCore.CAMediaTimingFunction
import platform.QuartzCore.kCAMediaTimingFunctionEaseOut
import platform.UIKit.UICalendarSelectionSingleDate
import platform.UIKit.UICalendarSelectionSingleDateDelegateProtocol
import platform.UIKit.UICalendarView
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UIEvent
import platform.UIKit.UIFont
import platform.UIKit.UILabel
import platform.UIKit.UIView
import platform.darwin.NSObject
import kotlin.math.abs
import kotlin.time.Instant

private const val REFERENCE_DATE_UNIX_OFFSET_SECONDS = 978_307_200.0
internal const val APP_BODY_FONT_NAME = "Sniglet-Regular"

private val activeNativeDateTimePickers = mutableMapOf<UIView, Int>()
private var nativeDateTimePickerGeneration = 0
private val nativeDatePickers = mutableListOf<AppDatePicker>()
private val nativeCalendarViews = mutableListOf<AppCalendarView>()
private var lastCalendarSize = 376.0 to 370.0

@OptIn(ExperimentalForeignApi::class)
private class AppDatePicker : UIDatePicker {
    private val applyCalendarTypography: Boolean
    private val typographyDisplayLink = TypographyDisplayLink(this)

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
        if (applyCalendarTypography) typographyDisplayLink.update()
    }

    override fun hitTest(
        point: CValue<CGPoint>,
        withEvent: UIEvent?,
    ): UIView? {
        if (applyCalendarTypography) typographyDisplayLink.update()
        return super.hitTest(point, withEvent)
    }

    override fun focusItemsInRect(rect: CValue<CGRect>): List<*> = emptyList<Any>()
}

@OptIn(ExperimentalForeignApi::class)
private class AppCalendarView : UICalendarView {
    private val typographyDisplayLink = TypographyDisplayLink(this)

    constructor() : super(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
        preservesSuperviewLayoutMargins = false
        insetsLayoutMarginsFromSafeArea = false
        calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian).apply { locale = NSLocale.currentLocale }
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        tintColor = window?.tintColor ?: superview?.tintColor ?: UIColor.yellowColor
        applyCalendarTypography()
        if (window != null) bounds.useContents { lastCalendarSize = size.width to size.height }
    }

    override fun didMoveToWindow() {
        super.didMoveToWindow()
        typographyDisplayLink.update()
    }

    override fun hitTest(
        point: CValue<CGPoint>,
        withEvent: UIEvent?,
    ): UIView? {
        typographyDisplayLink.update()
        return super.hitTest(point, withEvent)
    }

    override fun focusItemsInRect(rect: CValue<CGRect>): List<*> = emptyList<Any>()
}

// Keeps the picker at its final layout size and only scales it, so UIKit doesn't relayout it on every frame of the dialog animation
@OptIn(ExperimentalForeignApi::class)
private class ScaledPickerHost : UIView {
    val picker: UIView
    private var pickerWidth = 0.0
    private var pickerHeight = 0.0
    private var faded = false

    constructor(picker: UIView) : super(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
        this.picker = picker
        addSubview(picker)
    }

    fun setPickerSize(
        width: Double,
        height: Double,
    ) {
        if (width == pickerWidth && height == pickerHeight) return
        pickerWidth = width
        pickerHeight = height
        setNeedsLayout()
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        bounds.useContents {
            if (pickerWidth <= 0.0 || size.width <= 0.0) return
            picker.setBounds(CGRectMake(0.0, 0.0, pickerWidth, pickerHeight))
            picker.setCenter(CGPointMake(size.width / 2, size.height / 2))
            val scale = minOf(size.width / pickerWidth, size.height / pickerHeight)
            picker.setTransform(CGAffineTransformMakeScale(scale, scale))
        }
    }

    override fun didMoveToWindow() {
        super.didMoveToWindow()
        if (window != null && !faded) {
            faded = true
            // An explicit layer animation, as UIView animations are disabled while Compose attaches interop views
            layer.addAnimation(
                CABasicAnimation.animationWithKeyPath("opacity").apply {
                    fromValue = NSNumber(0.0)
                    toValue = NSNumber(1.0)
                    duration = 0.3
                    timingFunction = CAMediaTimingFunction.functionWithName(kCAMediaTimingFunctionEaseOut)
                },
                "fadeIn",
            )
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private class TypographyDisplayLink(
    private val view: UIView,
) {
    private var displayLink: CADisplayLink? = null
    private var idleFrames = 0

    fun update() {
        idleFrames = 0
        if (view.window == null) {
            displayLink?.invalidate()
            displayLink = null
        } else if (displayLink == null) {
            displayLink =
                CADisplayLink.displayLinkWithTarget(DisplayLinkTarget(::tick), NSSelectorFromString("tick")).apply {
                    addToRunLoop(NSRunLoop.mainRunLoop, NSRunLoopCommonModes)
                }
        }
    }

    private fun tick() {
        if ((idleFrames < 20 || idleFrames % 10 == 0) && view.applyCalendarTypography()) idleFrames = 0
        idleFrames++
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

private fun UIView.applyCalendarTypography(): Boolean {
    var changed = false
    (this as? UILabel)?.let { label ->
        if (label.font.fontName != APP_BODY_FONT_NAME) {
            UIFont.fontWithName(APP_BODY_FONT_NAME, label.font.pointSize)?.let {
                label.font = it
                label.adjustsFontSizeToFitWidth = true
                label.minimumScaleFactor = 0.7
                changed = true
            }
        }
    }
    subviews.forEach { if ((it as UIView).applyCalendarTypography()) changed = true }
    return changed
}

internal fun isNativeDateTimePickerVisible() = activeNativeDateTimePickers.keys.any { !it.hidden && it.window != null }

internal fun hideVisibleNativeDateTimePickers() {
    nativeDateTimePickerGeneration++
    activeNativeDateTimePickers.keys.forEach { it.hidden = true }
}

@OptIn(ExperimentalForeignApi::class)
internal fun prewarmNativeDateTimePickers(calendarView: Boolean) {
    if (!calendarView) {
        listOf(UIDatePickerMode.UIDatePickerModeDate, UIDatePickerMode.UIDatePickerModeTime)
            .firstOrNull { mode -> nativeDatePickers.none { it.datePickerMode == mode } }
            ?.let { nativeDatePickers.add(createDatePicker(it)) }
    } else if (nativeCalendarViews.isEmpty()) {
        nativeCalendarViews.add(
            AppCalendarView().apply {
                setFrame(CGRectMake(0.0, 0.0, lastCalendarSize.first, lastCalendarSize.second))
                layoutIfNeeded()
            },
        )
    }
}

private fun UIView.isUnused() = window == null && this !in activeNativeDateTimePickers && activeNativeDateTimePickers.keys.none { it == superview }

private fun createDatePicker(mode: UIDatePickerMode) =
    AppDatePicker(applyCalendarTypography = true).apply {
        datePickerMode = mode
        if (mode == UIDatePickerMode.UIDatePickerModeDate) {
            // Material date selections represent calendar days at UTC midnight.
            timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
        } else {
            preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleWheels
            locale = NSLocale(localeIdentifier = "${NSBundle.mainBundle.preferredLocalizations.first()}_DE") // DE for the 24-hour format
        }
    }

@OptIn(ExperimentalForeignApi::class)
private fun obtainDatePicker(
    mode: UIDatePickerMode,
    target: NSObject,
) = (
    nativeDatePickers
        .firstOrNull { it.datePickerMode == mode && it.isUnused() }
        ?.apply { removeFromSuperview() }
        ?: createDatePicker(mode).also(nativeDatePickers::add)
).apply {
    removeTarget(null, null, UIControlEventValueChanged)
    addTarget(target, NSSelectorFromString("valueChanged:"), UIControlEventValueChanged)
}

private fun obtainCalendarView(target: CalendarSelectionTarget) =
    (nativeCalendarViews.firstOrNull { it.isUnused() }?.apply { removeFromSuperview() } ?: AppCalendarView().also(nativeCalendarViews::add))
        .apply { selectionBehavior = UICalendarSelectionSingleDate(target) }

private fun <T : UIView> T.registerAsVisiblePicker(): T =
    also {
        activeNativeDateTimePickers[it] = nativeDateTimePickerGeneration
        tintColor = superview?.tintColor ?: UIColor.yellowColor
    }

private fun UIView.updateNativeAppearance() {
    hidden = activeNativeDateTimePickers[this] != nativeDateTimePickerGeneration
    tintColor = window?.tintColor ?: superview?.tintColor ?: UIColor.yellowColor
}

@Composable
internal fun NativeDatePicker(
    selectedDateMillis: Long?,
    onSelectedDateChanged: (Long) -> Unit,
    modifier: Modifier,
) {
    val target = remember { DatePickerTarget(onSelectedDateChanged) }
    target.onSelectedDateChanged = onSelectedDateChanged
    ScaledNativePicker(
        modifier = modifier,
        obtainPicker = { obtainDatePicker(UIDatePickerMode.UIDatePickerModeDate, target) },
    ) { picker ->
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
    }
}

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
    ScaledNativePicker(
        modifier = modifier.padding(horizontal = 12.dp),
        obtainPicker = { obtainCalendarView(target) },
    ) { calendarView ->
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
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun <T : UIView> ScaledNativePicker(
    modifier: Modifier,
    obtainPicker: () -> T,
    update: (T) -> Unit,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    var created by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // Creating the picker a few frames later keeps its setup out of the dialog's first, already busy frame
        repeat(3) { withFrameMillis {} }
        created = true
    }
    val sizedModifier = modifier.onSizeChanged { size = it }
    if (!created || size == IntSize.Zero) {
        Spacer(sizedModifier)
        return
    }
    val density = LocalDensity.current.density.toDouble()
    UIKitView(
        factory = { ScaledPickerHost(obtainPicker()).registerAsVisiblePicker() },
        update = { host ->
            host.updateNativeAppearance()
            host.setPickerSize(size.width / density, size.height / density)
            @Suppress("UNCHECKED_CAST")
            update(host.picker as T)
        },
        modifier = sizedModifier,
        onRelease = { activeNativeDateTimePickers.remove(it) },
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.Cooperative(),
                isNativeAccessibilityEnabled = true,
                placedAsOverlay = true,
            ),
    )
}

private fun NSDateComponents.toUtcMillis() = LocalDate(year.toInt(), month.toInt(), day.toInt()).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

@OptIn(ExperimentalComposeUiApi::class)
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
        factory = { obtainDatePicker(UIDatePickerMode.UIDatePickerModeTime, target).registerAsVisiblePicker() },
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
        EnhancedVibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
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
        didSelectDate?.let {
            EnhancedVibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
            onSelectedDateChanged(it.toUtcMillis())
        }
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
