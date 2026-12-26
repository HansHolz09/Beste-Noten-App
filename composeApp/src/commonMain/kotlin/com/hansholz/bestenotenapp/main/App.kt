package com.hansholz.bestenotenapp.main

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.authenticate
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Airport_shuttle
import com.composables.icons.materialsymbols.rounded.Backpack
import com.composables.icons.materialsymbols.rounded.Book_2
import com.composables.icons.materialsymbols.rounded.Dictionary
import com.composables.icons.materialsymbols.rounded.Directions_bus
import com.composables.icons.materialsymbols.rounded.Directions_car
import com.composables.icons.materialsymbols.rounded.Diversity_2
import com.composables.icons.materialsymbols.rounded.Diversity_3
import com.composables.icons.materialsymbols.rounded.Ink_pen
import com.composables.icons.materialsymbols.rounded.Jamboard_kiosk
import com.composables.icons.materialsymbols.rounded.Nest_clock_farsight_analog
import com.composables.icons.materialsymbols.rounded.Pinboard
import com.composables.icons.materialsymbols.rounded.School
import com.composables.icons.materialsymbols.rounded.Stylus
import com.dokar.sonner.ToastSwipeDirections
import com.dokar.sonner.Toaster
import com.hansholz.bestenotenapp.components.LocalAppBackgroundCapture
import com.hansholz.bestenotenapp.components.LocalScatterColors
import com.hansholz.bestenotenapp.components.ProvideCupertinoOverscrollEffect
import com.hansholz.bestenotenapp.components.ProvidePlatformInteractionFeedback
import com.hansholz.bestenotenapp.components.ScatterConfig
import com.hansholz.bestenotenapp.components.ScatterItem
import com.hansholz.bestenotenapp.components.ScatteredIconBackground
import com.hansholz.bestenotenapp.components.cacheAsBitmap
import com.hansholz.bestenotenapp.components.capturable
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeEffect
import com.hansholz.bestenotenapp.components.rememberCaptureController
import com.hansholz.bestenotenapp.components.rememberScatterColors
import com.hansholz.bestenotenapp.navigation.AppNavigation
import com.hansholz.bestenotenapp.reviews.StoreReviewHost
import com.hansholz.bestenotenapp.sync.DeviceSyncHost
import com.hansholz.bestenotenapp.theme.AppTheme
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalThemeIsDark
import com.hansholz.bestenotenapp.theme.LocalUseSystemIsDark
import com.hansholz.bestenotenapp.updates.StoreUpdateHost
import com.hansholz.bestenotenapp.updates.UpdateDialogHost
import dev.chrisbanes.haze.hazeSource
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import org.jetbrains.compose.resources.stringResource

@Composable
fun App(
    toastModifier: Modifier = Modifier,
    theme: (Boolean, Boolean) -> Unit = { _, _ -> },
    colors: (ColorScheme) -> Unit = {},
    onNavHostReady: suspend (NavController) -> Unit = {},
    onRootDestinationChanged: (String) -> Unit = {},
    onFragmentDestinationChanged: (String) -> Unit = {},
    onCanNavigateBackChanged: (Boolean) -> Unit = {},
    onOfflineStatusChanged: (Boolean) -> Unit = {},
    onAnimationsEnabledChanged: (Boolean) -> Unit = {},
    onNativeHapticsEnabledChanged: (Boolean) -> Unit = {},
) {
    KSafeBiometrics.defaultTitle = stringResource(Res.string.authenticate)

    AppTheme(colors) {
        val isDark = LocalThemeIsDark.current
        theme(isDark, LocalUseSystemIsDark.current.value)
        onAnimationsEnabledChanged(LocalAnimationsEnabled.current.value)
        ProvidePlatformInteractionFeedback {
            ProvideCupertinoOverscrollEffect(getPlatform() != Platform.DESKTOP) {
                val viewModel = viewModel { ViewModel() }
                SettingsProvider(viewModel) {
                    val lifecycle = LocalLifecycleOwner.current.lifecycle
                    DisposableEffect(lifecycle, viewModel) {
                        var wasBackgrounded = false
                        val observer =
                            LifecycleEventObserver { _, event ->
                                if (event == Lifecycle.Event.ON_STOP) {
                                    wasBackgrounded = true
                                } else if (event == Lifecycle.Event.ON_START && wasBackgrounded) {
                                    wasBackgrounded = false
                                    viewModel.onForeground()
                                }
                            }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }
                    LaunchedEffect(viewModel.isUsingOfflineCache.value) {
                        onOfflineStatusChanged(viewModel.isUsingOfflineCache.value)
                    }
                    val nativeHapticsEnabled = LocalHapticsEnabled.current.value || !LocalNativeComponentsEnabled.current.value
                    LaunchedEffect(nativeHapticsEnabled) {
                        onNativeHapticsEnabledChanged(nativeHapticsEnabled)
                    }

                    val backgroundCapture =
                        if (getPlatform() == Platform.DESKTOP || getPlatform() == Platform.IOS) rememberCaptureController() else null
                    val scatterColors = rememberScatterColors()
                    val blurEnabled = LocalBlurEnabled.current.value
                    val targetBackgroundAlpha = if (LocalBackgroundEnabled.current.value) (if (blurEnabled) 0.5f else 0.15f) else 0f
                    val backgroundAlpha by animateFloatAsState(targetBackgroundAlpha, tween(750))
                    if (targetBackgroundAlpha > 0f || backgroundAlpha > 0.01f) {
                        ScatteredIconBackground(
                            items =
                                remember {
                                    listOf(
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.School),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Nest_clock_farsight_analog),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Jamboard_kiosk),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Pinboard),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Stylus),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Ink_pen),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Dictionary),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Book_2),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Backpack),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Diversity_2),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Diversity_3),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Directions_bus),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Directions_car),
                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Airport_shuttle),
                                    )
                                },
                            modifier =
                                Modifier
                                    .hazeSource(viewModel.hazeBackgroundState)
                                    .hazeSource(viewModel.hazeBackgroundState1)
                                    .hazeSource(viewModel.hazeBackgroundState2)
                                    .hazeSource(viewModel.hazeBackgroundState3)
                                    .then(backgroundCapture?.let { Modifier.capturable(it) } ?: Modifier)
                                    .cacheAsBitmap(backgroundAlpha, blurEnabled, scatterColors.map { it.value }, scale = if (blurEnabled) 0.5f else 1f)
                                    .enhancedHazeEffect(),
                            colors = scatterColors,
                            config =
                                ScatterConfig(
                                    cellSize = 100.dp,
                                    itemSizeFraction = 0.7f,
                                ),
                            alpha = backgroundAlpha,
                        )
                    }

                    StoreReviewHost(viewModel) {
                        CompositionLocalProvider(
                            LocalUsingOfflineCache provides viewModel.isUsingOfflineCache,
                            LocalAppBackgroundCapture provides backgroundCapture,
                            LocalScatterColors provides scatterColors,
                        ) {
                            AppNavigation(
                                viewModel = viewModel,
                                onNavHostReady = onNavHostReady,
                                onRootDestinationChanged = onRootDestinationChanged,
                                onFragmentDestinationChanged = onFragmentDestinationChanged,
                                onCanNavigateBackChanged = onCanNavigateBackChanged,
                            )
                        }
                    }

                    DeviceSyncHost(viewModel)

                    if (isStoreDistribution()) StoreUpdateHost(viewModel.toaster) else UpdateDialogHost()

                    val verticalBarInsetReduction = LocalVerticalBarInsetReduction.current?.asPaddingValues()
                    val toastLift by animateDpAsState(LocalNativeToastLift.current, tween(320))
                    val toastLayers = remember { generateSequence(1f) { it + 1f }.iterator() }
                    Toaster(
                        state = viewModel.toaster,
                        modifier = toastModifier.padding(bottom = toastLift),
                        richColors = true,
                        darkTheme = isDark,
                        swipeDirections = ToastSwipeDirections.Down + ToastSwipeDirections.Horizontal,
                        shape = { ToastShape },
                        elevation = 8.dp,
                        background = { SolidColor(Color.Transparent) },
                        border = { BorderStroke(0.dp, Color.Transparent) },
                        contentPadding = { PaddingValues(0.dp) },
                        iconSlot = {},
                        actionSlot = {},
                        messageSlot = { toast -> AppToast(toast, remember(toast.id) { toastLayers.next() }) },
                        toastBox = { _, content ->
                            if (verticalBarInsetReduction == null) {
                                content()
                            } else {
                                // The toaster popup is always inset by the full system bars, so give back what is reduced next to the vertical bar
                                Box(
                                    Modifier.layout { measurable, constraints ->
                                        val left = verticalBarInsetReduction.calculateLeftPadding(layoutDirection).roundToPx()
                                        val right = verticalBarInsetReduction.calculateRightPadding(layoutDirection).roundToPx()
                                        val placeable = measurable.measure(constraints.offset(horizontal = left + right))
                                        layout(placeable.width - left - right, placeable.height) { placeable.place(-left, 0) }
                                    },
                                ) { content() }
                            }
                        },
                    )
                }
            }
        }
    }
}
