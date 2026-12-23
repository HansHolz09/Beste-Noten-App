package com.hansholz.bestenotenapp

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.allPluralStringResources
import bestenotenapp.composeapp.generated.resources.allStringArrayResources
import bestenotenapp.composeapp.generated.resources.allStringResources
import bestenotenapp.composeapp.generated.resources.language_tag
import bestenotenapp.composeapp.generated.resources.logo
import com.hansholz.bestenotenapp.main.App
import com.hansholz.bestenotenapp.security.kSafe
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.utils.appLanguageTag
import eu.anifantakis.lib.ksafe.awaitCacheReady
import io.ktor.http.Url
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.preloadFont
import org.jetbrains.compose.resources.preloadImageBitmap
import org.jetbrains.skia.Graphics
import org.publicvalue.multiplatform.oidc.ExperimentalOpenIdConnect
import org.publicvalue.multiplatform.oidc.appsupport.PlatformCodeAuthFlow

@OptIn(ExperimentalBrowserHistoryApi::class, ExperimentalOpenIdConnect::class, ExperimentalWasmJsInterop::class)
fun main() {
    overrideLanguages(
        appLanguageTag(
            window.navigator.languages
                .toList()
                .map { it.toString() },
        ),
    )
    ComposeViewport(document.body!!) {
        remember {
            Graphics.fontCacheLimit = 16 shl 20 // Skia's 2 MB default is too small for retina glyphs, so animated text keeps getting re-rasterized
            Graphics.fontCacheCountLimit = 8192
        }
        FontFamilies.allFontResources.forEach {
            preloadFont(it)
        }
        preloadImageBitmap(Res.drawable.logo)
        val parameters = Url(window.location.href).parameters
        if ("code" in parameters || "error" in parameters) {
            LaunchedEffect(Unit) {
                PlatformCodeAuthFlow.handleRedirect()
            }
        } else {
            var cacheReady by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                document.documentElement?.setAttribute("lang", getString(Res.string.language_tag))
                // Loaded asynchronously on web, so uncached texts would be empty in their first frame
                (
                    Res.allStringResources.values.map { async { getString(it) } } +
                        Res.allPluralStringResources.values.map { async { getPluralString(it, 1) } } +
                        Res.allStringArrayResources.values.map { async { getStringArray(it) } }
                ).awaitAll()
                kSafe.awaitCacheReady()
                cacheReady = true
            }
            if (cacheReady) {
                App(
                    onNavHostReady = { it.bindToBrowserNavigation() },
                )
            }
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun overrideLanguages(language: String): Unit = js("Object.defineProperty(window.navigator, 'languages', { value: [language], configurable: true })")
