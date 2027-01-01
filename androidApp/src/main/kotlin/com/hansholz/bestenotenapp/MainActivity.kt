package com.hansholz.bestenotenapp

import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.hansholz.bestenotenapp.android.R
import com.hansholz.bestenotenapp.api.androidCodeAuthFlowFactory
import com.hansholz.bestenotenapp.components.enhanced.configureEnhancedVibrator
import com.hansholz.bestenotenapp.main.App
import com.hansholz.bestenotenapp.main.LocalBiometricAuthenticationAvailable
import com.hansholz.bestenotenapp.main.toastWindow
import com.hansholz.bestenotenapp.navigation.AppShortcuts
import com.hansholz.bestenotenapp.navigation.Fragment
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.reviews.StoreReviewActivity
import com.hansholz.bestenotenapp.utils.alignAppLanguage
import eu.anifantakis.lib.ksafe.biometrics.BiometricHelper
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState.takeIf { isProcessInitialized })
        isProcessInitialized = true
        alignAppLanguage()
        configureEnhancedVibrator(applicationContext)
        GradeNotifications.initialize(this)
        StoreReviewActivity.register(this)
        FileKit.init(this)
        androidCodeAuthFlowFactory.registerActivity(this)

        BiometricHelper.confirmationRequired = false

        lifecycleScope.launch { publishShortcuts() }
        if (savedInstanceState == null) openShortcut(intent)

        setContent {
            CompositionLocalProvider(
                LocalBiometricAuthenticationAvailable provides runBlocking { KSafeBiometrics.biometricsAvailable() },
            ) {
                App(toastModifier = Modifier.toastWindow())
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        alignAppLanguage()
        super.onConfigurationChanged(newConfig)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openShortcut(intent)
    }

    override fun onKeyDown(
        keyCode: Int,
        event: KeyEvent,
    ): Boolean {
        if (keyCode != KeyEvent.KEYCODE_ESCAPE || event.repeatCount != 0 || !onBackPressedDispatcher.hasEnabledCallbacks()) return super.onKeyDown(keyCode, event)
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun openShortcut(intent: Intent) {
        intent.getStringExtra(SHORTCUT_ROUTE)?.let { AppShortcuts.open(it, intent.getStringExtra(SHORTCUT_DATE), intent.getBooleanExtra(SHORTCUT_NOTIFICATION, false)) }
    }

    private suspend fun publishShortcuts() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val shortcuts =
            listOf(
                Fragment.Grades to R.drawable.ic_shortcut_grades,
                Fragment.Timetable to R.drawable.ic_shortcut_timetable,
                Fragment.Website to R.drawable.ic_shortcut_website,
            ).map { [fragment, icon] ->
                ShortcutInfoCompat
                    .Builder(this, fragment.route)
                    .setShortLabel(fragment.loadLabel())
                    .setIcon(IconCompat.createWithResource(this, icon))
                    .setIntent(
                        Intent(this, MainActivity::class.java)
                            .setAction(Intent.ACTION_MAIN)
                            .addCategory(Intent.CATEGORY_LAUNCHER)
                            .putExtra(SHORTCUT_ROUTE, fragment.route)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    ).build()
            }
        ShortcutManagerCompat.setDynamicShortcuts(this, shortcuts)
    }

    private companion object {
        var isProcessInitialized = false

        const val SHORTCUT_ROUTE = "shortcut_route"
        const val SHORTCUT_DATE = "shortcut_date"
        const val SHORTCUT_NOTIFICATION = "shortcut_notification"
    }
}
