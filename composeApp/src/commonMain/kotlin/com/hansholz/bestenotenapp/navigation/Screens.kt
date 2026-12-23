package com.hansholz.bestenotenapp.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.nav_grades
import bestenotenapp.composeapp.generated.resources.nav_home
import bestenotenapp.composeapp.generated.resources.nav_settings
import bestenotenapp.composeapp.generated.resources.nav_subjects_and_teachers
import bestenotenapp.composeapp.generated.resources.nav_timetable
import bestenotenapp.composeapp.generated.resources.nav_website
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Date_range
import com.composables.icons.materialsymbols.rounded.Demography
import com.composables.icons.materialsymbols.rounded.Home
import com.composables.icons.materialsymbols.rounded.Language
import com.composables.icons.materialsymbols.rounded.School
import com.composables.icons.materialsymbols.rounded.Settings
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

@Serializable
sealed class Screen(
    val route: String,
) {
    @Serializable
    data object Biometry : Screen("biometry")

    @Serializable
    data object Login : Screen("login")

    @Serializable
    data object Main : Screen("main")

    @Serializable
    data object Grades : Screen("grades")
}

@Serializable
sealed class Fragment(
    @Contextual val label: StringResource,
    @Contextual val icon: ImageVector,
    val route: String,
) {
    @Serializable
    data object Home : Fragment(Res.string.nav_home, MaterialSymbols.Rounded.Home, "home")

    @Serializable
    data object Grades : Fragment(Res.string.nav_grades, MaterialSymbols.Rounded.School, "grades")

    @Serializable
    data object Timetable : Fragment(Res.string.nav_timetable, MaterialSymbols.Rounded.Date_range, "timetable")

    @Serializable
    data object SubjectsAndTeachers : Fragment(Res.string.nav_subjects_and_teachers, MaterialSymbols.Rounded.Demography, "subjects_and_teachers")

    @Serializable
    data object Website : Fragment(Res.string.nav_website, MaterialSymbols.Rounded.Language, "website")

    @Serializable
    data object Settings : Fragment(Res.string.nav_settings, MaterialSymbols.Rounded.Settings, "settings")

    suspend fun loadLabel(): String = getString(label)

    companion object {
        fun entries(showWebsite: Boolean): List<Fragment> =
            listOfNotNull(
                Home,
                Grades,
                Timetable,
                SubjectsAndTeachers,
                Website.takeIf { showWebsite },
            )
    }
}
