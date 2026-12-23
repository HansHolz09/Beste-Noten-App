package com.hansholz.bestenotenapp.sync

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.settings_export_abitur_calculator
import bestenotenapp.composeapp.generated.resources.settings_export_app_settings
import bestenotenapp.composeapp.generated.resources.settings_export_entry_types
import bestenotenapp.composeapp.generated.resources.settings_export_grade_weightings
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

enum class SyncCategory {
    APP_SETTINGS,
    GRADE_WEIGHTINGS,
    ENTRY_TYPES,
    ABITUR,
    ;

    companion object {
        fun of(key: String) =
            when {
                key == "gradeWeightingData" -> GRADE_WEIGHTINGS
                key == "homeworkTypes" -> ENTRY_TYPES
                key.startsWith("abiConfig_") -> ABITUR
                else -> APP_SETTINGS
            }
    }
}

val SyncCategory.title
    get() =
        when (this) {
            SyncCategory.APP_SETTINGS -> Res.string.settings_export_app_settings
            SyncCategory.GRADE_WEIGHTINGS -> Res.string.settings_export_grade_weightings
            SyncCategory.ENTRY_TYPES -> Res.string.settings_export_entry_types
            SyncCategory.ABITUR -> Res.string.settings_export_abitur_calculator
        }

// 0 as changedAt marks a default nobody chose. Defaults and automatic values are never adopted by other devices
@Serializable
data class SyncedValue(
    val value: JsonElement,
    val changedAt: Long,
    val automatic: Boolean = false,
)

@Serializable
data class DeviceSyncState(
    val enabled: Boolean = false,
    val categories: Set<SyncCategory> = SyncCategory.entries.toSet(),
    val fileId: String? = null,
    val values: Map<String, SyncedValue> = emptyMap(),
    val automaticValues: Map<String, Boolean> = emptyMap(),
)

// available is null as long as it depends on data that is not loaded yet
class SyncItem(
    val key: String,
    val available: Boolean?,
    val default: JsonElement? = null,
    val read: () -> JsonElement,
    val write: (JsonElement) -> Unit,
)
