package com.hansholz.bestenotenapp.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import bestenotenapp.composeapp.generated.resources.KeaniaOne_Regular
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.Schoolbell_Regular
import bestenotenapp.composeapp.generated.resources.Sniglet_Regular
import org.jetbrains.compose.resources.Font

object FontFamilies {
    val Sniglet @Composable get() = Font(Res.font.Sniglet_Regular).let { remember(it) { FontFamily(it) } }

    val KeaniaOne @Composable get() = Font(Res.font.KeaniaOne_Regular).let { remember(it) { FontFamily(it) } }

    val Schoolbell @Composable get() = Font(Res.font.Schoolbell_Regular, weight = FontWeight.Normal).let { remember(it) { FontFamily(it) } }

    val allFontResources @Composable get() =
        listOf(
            Res.font.Sniglet_Regular,
            Res.font.KeaniaOne_Regular,
            Res.font.Schoolbell_Regular,
        )
}

val AppTypography
    @Composable get() =
        Typography().run {
            val fontFamily = FontFamilies.Sniglet
            val alternativeFontFamily = FontFamilies.KeaniaOne
            copy(
                displayLarge = displayLarge.copy(fontFamily = alternativeFontFamily),
                displayMedium = displayMedium.copy(fontFamily = alternativeFontFamily),
                displaySmall = displaySmall.copy(fontFamily = alternativeFontFamily),
                headlineLarge = headlineLarge.copy(fontFamily = alternativeFontFamily),
                headlineMedium = headlineMedium.copy(fontFamily = alternativeFontFamily),
                headlineSmall = headlineSmall.copy(fontFamily = alternativeFontFamily),
                titleLarge = titleLarge.copy(fontFamily = alternativeFontFamily),
                titleMedium = titleMedium.copy(fontFamily = alternativeFontFamily),
                titleSmall = titleSmall.copy(fontFamily = alternativeFontFamily),
                bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
                bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
                bodySmall = bodySmall.copy(fontFamily = fontFamily),
                labelLarge = labelLarge.copy(fontFamily = fontFamily),
                labelMedium = labelMedium.copy(fontFamily = fontFamily),
                labelSmall = labelSmall.copy(fontFamily = fontFamily),
            )
        }
