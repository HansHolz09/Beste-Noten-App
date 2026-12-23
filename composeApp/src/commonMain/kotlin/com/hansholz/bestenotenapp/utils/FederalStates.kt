package com.hansholz.bestenotenapp.utils

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.state_baden_wuerttemberg
import bestenotenapp.composeapp.generated.resources.state_bavaria
import bestenotenapp.composeapp.generated.resources.state_berlin
import bestenotenapp.composeapp.generated.resources.state_brandenburg
import bestenotenapp.composeapp.generated.resources.state_bremen
import bestenotenapp.composeapp.generated.resources.state_hamburg
import bestenotenapp.composeapp.generated.resources.state_hesse
import bestenotenapp.composeapp.generated.resources.state_lower_saxony
import bestenotenapp.composeapp.generated.resources.state_mecklenburg_western_pomerania
import bestenotenapp.composeapp.generated.resources.state_north_rhine_westphalia
import bestenotenapp.composeapp.generated.resources.state_rhineland_palatinate
import bestenotenapp.composeapp.generated.resources.state_saarland
import bestenotenapp.composeapp.generated.resources.state_saxony
import bestenotenapp.composeapp.generated.resources.state_saxony_anhalt
import bestenotenapp.composeapp.generated.resources.state_schleswig_holstein
import bestenotenapp.composeapp.generated.resources.state_thuringia
import org.jetbrains.compose.resources.StringResource

val federalStates: Map<String, StringResource> =
    mapOf(
        "Baden-Württemberg" to Res.string.state_baden_wuerttemberg,
        "Bayern" to Res.string.state_bavaria,
        "Berlin" to Res.string.state_berlin,
        "Brandenburg" to Res.string.state_brandenburg,
        "Bremen" to Res.string.state_bremen,
        "Hamburg" to Res.string.state_hamburg,
        "Hessen" to Res.string.state_hesse,
        "Mecklenburg-Vorpommern" to Res.string.state_mecklenburg_western_pomerania,
        "Niedersachsen" to Res.string.state_lower_saxony,
        "Nordrhein-Westfalen" to Res.string.state_north_rhine_westphalia,
        "Rheinland-Pfalz" to Res.string.state_rhineland_palatinate,
        "Saarland" to Res.string.state_saarland,
        "Sachsen" to Res.string.state_saxony,
        "Sachsen-Anhalt" to Res.string.state_saxony_anhalt,
        "Schleswig-Holstein" to Res.string.state_schleswig_holstein,
        "Thüringen" to Res.string.state_thuringia,
    )
