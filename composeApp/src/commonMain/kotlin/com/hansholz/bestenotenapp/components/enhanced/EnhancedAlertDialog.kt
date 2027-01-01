package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.dialog
import com.hansholz.bestenotenapp.components.FullscreenDialog
import com.hansholz.bestenotenapp.components.clippedShadow
import com.hansholz.bestenotenapp.components.trackpadSwipeToDismiss
import com.hansholz.bestenotenapp.main.LocalAppHazeState
import com.hansholz.bestenotenapp.main.LocalDropdownHazeState
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeDialogBackdrop
import com.hansholz.bestenotenapp.main.LocalVerticalBarInsetReduction
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

private val LocalEnhancedDialogDepth = compositionLocalOf { 0 }
private val LocalNativeDialogBoundsReporter = compositionLocalOf<((Rect) -> Unit)?> { null }
private val ActiveEnhancedDialogCount = mutableIntStateOf(0)
private val ActiveEnhancedDialogIds = mutableStateListOf<Int>()
private val ActiveNativeDialogFrames = mutableStateMapOf<Int, Rect>()
private var nextEnhancedDialogId = 0
private val IosDialogEnterEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private val IosDialogExitEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)

internal val hasActiveEnhancedDialogs: Boolean get() = ActiveEnhancedDialogCount.intValue > 0

private fun Rect.isValidNativeDialogFrame() =
    !isEmpty &&
        left.isFinite() &&
        top.isFinite() &&
        right.isFinite() &&
        bottom.isFinite()

@Composable
fun EnhancedAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    maxWidth: Dp? = null,
    withBlur: Boolean = true,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = AlertDialogDefaults.shape,
    containerColor: Color = AlertDialogDefaults.containerColor,
    iconContentColor: Color = AlertDialogDefaults.iconContentColor,
    titleContentColor: Color = AlertDialogDefaults.titleContentColor,
    textContentColor: Color = AlertDialogDefaults.textContentColor,
    shadowElevation: Dp = ShadowElevation,
) {
    val blurEnabled = LocalBlurEnabled.current
    CompositionLocalProvider(
        LocalBlurEnabled provides if (withBlur) blurEnabled else mutableStateOf(false),
    ) {
        BasicEnhancedAlertDialog(
            visible = visible,
            onDismissRequest = onDismissRequest,
            content = {
                val dialogTitle = stringResource(Res.string.dialog)
                EnhancedAlertDialogContent(
                    buttons = {
                        FlowRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    space = ButtonsHorizontalSpacing,
                                    alignment = Alignment.End,
                                ),
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    space = ButtonsVerticalSpacing,
                                    alignment = Alignment.Bottom,
                                ),
                        ) {
                            dismissButton?.invoke()
                            confirmButton()
                        }
                    },
                    icon = icon,
                    title = title,
                    text = text,
                    shape = shape,
                    containerColor = containerColor,
                    shadowElevation = shadowElevation,
                    // Note that a button content color is provided here from the dialog's token, but in
                    // most cases, TextButtons should be used for dismiss and confirm buttons.
                    // TextButtons will not consume this provided content color value, and will use their
                    // own defined or default colors.
                    buttonContentColor = MaterialTheme.colorScheme.primary,
                    iconContentColor = iconContentColor,
                    titleContentColor = titleContentColor,
                    textContentColor = textContentColor,
                    modifier =
                        modifier
                            .sizeIn(
                                minWidth = DialogMinWidth,
                                maxWidth = maxWidth ?: DialogMaxWidth,
                            ).then(if (maxWidth == Dp.Unspecified && getPlatform() == Platform.DESKTOP) Modifier.padding(top = 30.dp) else Modifier)
                            .then(Modifier.semantics { paneTitle = dialogTitle }),
                )
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BasicEnhancedAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val vibrator = rememberEnhancedVibrator()
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val nativeDialogBackdrop = LocalNativeDialogBackdrop.current
    val verticalBarInsetReduction = LocalVerticalBarInsetReduction.current
    val dialogDepth = LocalEnhancedDialogDepth.current
    val density = LocalDensity.current.density
    val dialogId = remember { nextEnhancedDialogId++ }

    var visibleAnimated by remember { mutableStateOf(false) }
    if (!visible && !visibleAnimated) return

    var scale by remember {
        mutableFloatStateOf(1f)
    }
    val animatedScale by animateFloatAsState(scale)

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var dragSpringBack by remember { mutableStateOf<Job?>(null) }
    var dismissedByDrag by remember { mutableStateOf(false) }
    var textInputActive by remember { mutableStateOf(false) }
    val dragExitDistance = remember { floatArrayOf(0f) }
    val dragScope = rememberCoroutineScope()
    val currentVisible by rememberUpdatedState(visible)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val releaseDrag: (Float, Float) -> Unit = { offset, velocity ->
        val dismiss = velocity > -100 * density && offset + velocity * 0.2f > 140 * density
        if (dismiss) {
            dismissedByDrag = true
            currentOnDismissRequest()
        }
        dragSpringBack =
            dragScope.launch {
                if (dismiss) {
                    val exit =
                        launch {
                            animate(
                                initialValue = offset,
                                targetValue = maxOf(dragExitDistance[0], offset),
                                initialVelocity = velocity.coerceAtLeast(0f),
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            ) { value, _ -> dragOffset = value }
                        }
                    repeat(2) { withFrameNanos {} }
                    if (!currentVisible) {
                        if (getPlatform() != Platform.IOS) vibrator.enhancedVibrateN(EnhancedVibrations.QUICK_FALL)
                        return@launch
                    }
                    exit.cancel()
                    dismissedByDrag = false
                }
                val settle = AnimationState(dragOffset, if (dismiss) 0f else velocity)
                settle.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) {
                    dragOffset = value
                    if (value < 0f && this.velocity > 0f) cancelAnimation()
                }
                settle.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow), sequentialAnimation = true) {
                    dragOffset = value
                }
            }
    }
    val dragState = rememberDraggableState { delta -> dragOffset += delta }
    val dragNestedScroll =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    val consumed =
                        when {
                            dragOffset > 0f && available.y < 0f -> maxOf(available.y, -dragOffset)
                            dragOffset < 0f && available.y > 0f -> minOf(available.y, -dragOffset)
                            else -> return Offset.Zero
                        }
                    dragOffset += consumed
                    return Offset(0f, consumed)
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (textInputActive || available.y == 0f || source != NestedScrollSource.UserInput) return Offset.Zero
                    dragSpringBack?.cancel()
                    dragOffset += available.y
                    return Offset(0f, available.y)
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    if (dragOffset == 0f) return Velocity.Zero
                    releaseDrag(dragOffset, available.y)
                    return available
                }
            }
        }

    LaunchedEffect(visible) {
        if (visible) {
            scale = 1f
            dragSpringBack?.cancel()
            dragOffset = 0f
            dismissedByDrag = false
            visibleAnimated = true
        } else if (nativeComponentsEnabled) {
            delay(320.milliseconds)
            visibleAnimated = false
        } else {
            delay(if (getPlatform() == Platform.ANDROID) 400.milliseconds else 200.milliseconds)
            visibleAnimated = false
        }
    }

    if (visibleAnimated) {
        DisposableEffect(Unit) {
            ActiveEnhancedDialogCount.intValue++
            ActiveEnhancedDialogIds.add(dialogId)
            onDispose {
                ActiveEnhancedDialogCount.intValue = (ActiveEnhancedDialogCount.intValue - 1).coerceAtLeast(0)
                ActiveEnhancedDialogIds.remove(dialogId)
                ActiveNativeDialogFrames.remove(dialogId)
                visibleAnimated = false
            }
        }
        val ownsNativeBackdrop = ActiveEnhancedDialogIds.firstOrNull() == dialogId
        val dialogCount = ActiveEnhancedDialogCount.intValue
        val nativeScrimAlpha by
            animateFloatAsState(
                targetValue = if (dialogCount > 1) 0.07f else 0.16f,
                animationSpec = tween(180, easing = IosDialogEnterEasing),
                label = "native dialog scrim alpha",
            )
        FullscreenDialog(onDismiss = onDismissRequest) {
            val dropdownHazeState = remember { HazeState() }.takeIf { !nativeComponentsEnabled && LocalBlurEnabled.current.value }
            CompositionLocalProvider(
                LocalEnhancedDialogDepth provides dialogDepth + 1,
                LocalDropdownHazeState provides dropdownHazeState,
            ) {
                BoxWithConstraints(
                    modifier =
                        Modifier.fillMaxSize().then(if (dropdownHazeState != null) Modifier.hazeSource(dropdownHazeState) else Modifier).trackpadSwipeToDismiss(
                            enabled = nativeComponentsEnabled && visible && !textInputActive,
                            onDrag = { offset ->
                                dragSpringBack?.cancel()
                                dragOffset = offset
                            },
                            onRelease = releaseDrag,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    var animateIn by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        if (nativeComponentsEnabled) delay(34.milliseconds)
                        animateIn = true
                    }
                    if (nativeComponentsEnabled && nativeDialogBackdrop != null && ownsNativeBackdrop) {
                        nativeDialogBackdrop(
                            Modifier.fillMaxSize(),
                        ) {
                            ActiveEnhancedDialogIds
                                .mapNotNull(ActiveNativeDialogFrames::get)
                                .filter(Rect::isValidNativeDialogFrame)
                        }
                    }
                    EnhancedAnimatedVisibility(
                        visible = animateIn && visible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        val scrimColor = MaterialTheme.colorScheme.scrim
                        Box(
                            modifier =
                                Modifier
                                    .pointerInput(Unit) {
                                        detectTapGestures {
                                            onDismissRequest.invoke()
                                            vibrator.enhancedVibrateN(EnhancedVibrations.QUICK_FALL)
                                        }
                                    }.then(
                                        if (nativeComponentsEnabled) {
                                            Modifier.drawBehind {
                                                val dragFraction =
                                                    if (constraints.hasBoundedHeight) {
                                                        (dragOffset.coerceAtLeast(0f) / constraints.maxHeight).coerceIn(0f, 1f)
                                                    } else {
                                                        0f
                                                    }
                                                drawRect(scrimColor.copy(alpha = nativeScrimAlpha * animatedScale * (1f - dragFraction)))
                                            }
                                        } else {
                                            Modifier.enhancedHazeEffect(
                                                LocalAppHazeState.current.value,
                                                scrimColor,
                                                fallbackAlpha = 0.5f * animatedScale,
                                            )
                                        },
                                    ).fillMaxSize(),
                        )
                    }
                    val dialogContentModifier =
                        modifier
                            .windowInsetsPadding(verticalBarInsetReduction?.let(WindowInsets.safeDrawing::exclude) ?: WindowInsets.safeDrawing)
                            .then(if (getPlatform() == Platform.IOS) Modifier.imePadding() else Modifier)
                            .padding(DialogOuterPadding)
                            .then(
                                if (nativeComponentsEnabled) {
                                    // Block hits to the scrim without consuming the content's pointer events.
                                    Modifier.pointerInput(Unit) {}
                                } else {
                                    Modifier
                                },
                            )
                    if (nativeComponentsEnabled) {
                        val hiddenPanelOffset =
                            if (constraints.hasBoundedHeight) {
                                maxHeight + 48.dp
                            } else {
                                48.dp
                            }
                        dragExitDistance[0] = hiddenPanelOffset.value * density
                        val panelOffset by
                            animateDpAsState(
                                targetValue = if ((animateIn && visible) || dismissedByDrag) 0.dp else hiddenPanelOffset,
                                animationSpec =
                                    tween(
                                        durationMillis = if (visible) 480 else 300,
                                        easing = if (visible) IosDialogEnterEasing else IosDialogExitEasing,
                                    ),
                                label = "native dialog vertical offset",
                            )
                        CompositionLocalProvider(
                            LocalNativeDialogBoundsReporter provides
                                { bounds ->
                                    val frame =
                                        Rect(
                                            left = bounds.left / density,
                                            top = bounds.top / density,
                                            right = bounds.right / density,
                                            bottom = bounds.bottom / density,
                                        )
                                    if (frame.isValidNativeDialogFrame()) {
                                        ActiveNativeDialogFrames[dialogId] = frame
                                    }
                                },
                        ) {
                            Box(
                                modifier =
                                    dialogContentModifier
                                        .offset { IntOffset(0, panelOffset.roundToPx() + rubberBand(dragOffset, 80.dp.toPx()).roundToInt()) }
                                        .onFocusChanged { textInputActive = it.hasFocus }
                                        .nestedScroll(dragNestedScroll)
                                        .draggable(
                                            state = dragState,
                                            orientation = Orientation.Vertical,
                                            enabled = visible && !textInputActive,
                                            onDragStarted = { dragSpringBack?.cancel() },
                                            onDragStopped = { velocity -> releaseDrag(dragOffset, velocity) },
                                        ),
                                contentAlignment = Alignment.Center,
                                content = content,
                            )
                        }
                    } else {
                        EnhancedAnimatedVisibility(
                            visible = animateIn && visible,
                            enter =
                                fadeIn(tween(300)) +
                                    scaleIn(
                                        initialScale = .8f,
                                        animationSpec =
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                    ),
                            exit =
                                fadeOut(tween(300)) +
                                    scaleOut(
                                        targetScale = .8f,
                                        animationSpec =
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                    ),
                            modifier = Modifier.scale(animatedScale),
                        ) {
                            Box(
                                modifier = dialogContentModifier,
                                contentAlignment = Alignment.Center,
                                content = content,
                            )
                        }
                    }
                }
            }
            @Suppress("DEPRECATION")
            PredictiveBackHandler(enabled = visible) { progress ->
                try {
                    progress.collect { event ->
                        if (event.progress <= 0.05f) {
                            scale = 1f
                        }
                        scale = (1f - event.progress * 1.5f).coerceAtLeast(0.75f)
                    }
                    onDismissRequest()
                    delay(400.milliseconds)
                    scale = 1f
                } catch (_: Exception) {
                    scale = 1f
                }
            }
        }
    }
}

private fun rubberBand(
    offset: Float,
    limit: Float,
) = if (offset >= 0f) offset else -(1f - 1f / (-offset * 0.55f / limit + 1f)) * limit

@Composable
private fun EnhancedAlertDialogContent(
    buttons: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)?,
    title: (@Composable () -> Unit)?,
    text: @Composable (() -> Unit)?,
    shape: Shape,
    containerColor: Color,
    shadowElevation: Dp,
    buttonContentColor: Color,
    iconContentColor: Color,
    titleContentColor: Color,
    textContentColor: Color,
) {
    val blurEnabled = LocalBlurEnabled.current
    val nativeDialogBoundsReporter = LocalNativeDialogBoundsReporter.current
    val nativeDialogBackdrop = LocalNativeDialogBackdrop.current
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val useNativeDialogBackground = nativeComponentsEnabled && nativeDialogBackdrop != null
    var iconHeight by remember { mutableIntStateOf(0) }
    var titleHeight by remember { mutableIntStateOf(0) }
    val imeInsets = WindowInsets.ime.exclude(WindowInsets.navigationBars)
    val dialogModifier =
        Modifier
            .layout { measurable, constraints ->
                val imeHeight = if (constraints.hasBoundedHeight) imeInsets.getBottom(this) else 0
                val topOverflow = min(imeHeight, (DialogOuterPadding + DialogPadding.calculateTopPadding()).roundToPx() + iconHeight + titleHeight)
                val bottomOverflow = min(imeHeight, (DialogOuterPadding + DialogPadding.calculateBottomPadding() - DialogImeSpacing).roundToPx())
                val placeable = measurable.measure(constraints.copy(maxHeight = constraints.maxHeight + topOverflow + bottomOverflow))
                val height = min(placeable.height, constraints.maxHeight)
                layout(placeable.width, height) { placeable.place(0, min(0, height - placeable.height + bottomOverflow)) }
            }.then(modifier)

    val dialogContent: @Composable () -> Unit = {
        Box {
            if (useNativeDialogBackground) {
                Box(Modifier.matchParentSize().background(containerColor.copy(alpha = 0.14f)))
            }
            Column(modifier = Modifier.padding(DialogPadding)) {
                icon?.let {
                    CompositionLocalProvider(LocalContentColor provides iconContentColor) {
                        Box(
                            Modifier
                                .onSizeChanged { iconHeight = it.height }
                                .padding(IconPadding)
                                .align(Alignment.CenterHorizontally),
                        ) {
                            icon()
                        }
                    }
                }
                title?.let {
                    ProvideContentColorTextStyle(
                        contentColor = titleContentColor,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center),
                    ) {
                        Box(
                            Modifier
                                .onSizeChanged { titleHeight = it.height }
                                .padding(TitlePadding)
                                .align(
                                    if (icon == null) {
                                        Alignment.Start
                                    } else {
                                        Alignment.CenterHorizontally
                                    },
                                ),
                        ) {
                            title()
                        }
                    }
                }
                text?.let {
                    val textStyle = MaterialTheme.typography.bodyMedium
                    ProvideContentColorTextStyle(
                        contentColor = textContentColor,
                        textStyle = textStyle,
                    ) {
                        Box(
                            Modifier
                                .weight(weight = 1f, fill = false)
                                .padding(TextPadding)
                                .align(Alignment.Start),
                        ) {
                            text()
                        }
                    }
                }
                Box(modifier = Modifier.align(Alignment.End)) {
                    val textStyle = MaterialTheme.typography.labelLarge
                    ProvideContentColorTextStyle(
                        contentColor = buttonContentColor,
                        textStyle = textStyle,
                        content = buttons,
                    )
                }
            }
        }
    }

    if (useNativeDialogBackground) {
        Surface(
            modifier =
                dialogModifier
                    .drawBehind {
                        drawPath(
                            path =
                                Path().apply {
                                    addOutline(shape.createOutline(size, layoutDirection, this@drawBehind))
                                },
                            color = Color.Transparent,
                            blendMode = BlendMode.Clear,
                        )
                    }.then(
                        if (nativeDialogBoundsReporter != null) {
                            Modifier.onGloballyPositioned { coordinates ->
                                nativeDialogBoundsReporter(coordinates.boundsInRoot())
                            }
                        } else {
                            Modifier
                        },
                    ),
            shape = shape,
            color = Color.Transparent,
            content = dialogContent,
        )
    } else {
        Surface(
            modifier = dialogModifier.clippedShadow(shadowElevation, shape),
            shape = shape,
            color = containerColor.copy(if (blurEnabled.value) 0.7f else 1f),
            content = dialogContent,
        )
    }
}

@Composable
fun ProvideContentColorTextStyle(
    contentColor: Color,
    textStyle: TextStyle,
    content: @Composable () -> Unit,
) {
    val mergedStyle = LocalTextStyle.current.merge(textStyle)
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        LocalTextStyle provides mergedStyle,
        content = content,
    )
}

private val DialogMinWidth = 200.dp
private val DialogMaxWidth = 560.dp

private val ButtonsHorizontalSpacing = 8.dp
private val ButtonsVerticalSpacing = 12.dp

// Paddings for each of the dialog's parts.
private val DialogOuterPadding = 12.dp
private val DialogImeSpacing = 10.dp
private val DialogPadding = PaddingValues(all = 24.dp)
private val IconPadding = PaddingValues(bottom = 16.dp)
private val TitlePadding = PaddingValues(bottom = 16.dp)
private val TextPadding = PaddingValues(bottom = 24.dp)

private val ShadowElevation = 8.dp
