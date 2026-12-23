package com.hansholz.bestenotenapp.sync

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hansholz.bestenotenapp.google.GoogleDriveApi
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.security.kSafeProvider
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Clock

class DeviceSync(
    private val kSafe: KSafe,
    private val driveApi: GoogleDriveApi,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    var state by mutableStateOf(kSafeProvider(kSafe) { get("deviceSync", DeviceSyncState()) })
        private set
    var items by mutableStateOf(emptyList<SyncItem>())
    var changes by mutableIntStateOf(0)
        private set
    var conflicts by mutableStateOf(emptySet<SyncCategory>())
        private set
    var showConflictDialog by mutableStateOf(false)
    private var conflictAnswer: Boolean? = null

    private fun update(newState: DeviceSyncState) {
        if (newState == state) return
        state = newState
        kSafeProvider(kSafe) { put("deviceSync", newState) }
    }

    fun discardConflict() {
        conflictAnswer = null
        showConflictDialog = false
    }

    fun setEnabled(enabled: Boolean) {
        discardConflict()
        update(state.copy(enabled = enabled, values = emptyMap()))
    }

    fun setCategories(categories: Set<SyncCategory>) = update(state.copy(categories = categories, values = state.values.filterKeys { SyncCategory.of(it) in categories }))

    fun answerConflict(useDeviceData: Boolean) {
        conflictAnswer = useDeviceData
        showConflictDialog = false
    }

    fun setAutomaticValue(
        key: String,
        value: Boolean,
    ) {
        val automatic = state.values[key]?.copy(value = JsonPrimitive(value), automatic = true)
        update(
            state.copy(
                values = if (automatic == null) state.values else state.values + (key to automatic),
                automaticValues = state.automaticValues + (key to value),
            ),
        )
    }

    private fun isChosen(item: SyncItem) = kSafe.getKeyInfo(item.key) != null && item.read() != (state.automaticValues[item.key]?.let(::JsonPrimitive) ?: item.default)

    fun trackChanges() {
        val now = Clock.System.now().toEpochMilliseconds()
        val values = state.values.toMutableMap()
        val automaticValues = state.automaticValues.toMutableMap()
        items.forEach { item ->
            val previous = values[item.key] ?: return@forEach
            if (item.available == false) {
                values -= item.key
            } else if (item.available == true && kSafe.getKeyInfo(item.key) != null) {
                val value = item.read()
                if (value != previous.value) {
                    values[item.key] = SyncedValue(value, maxOf(now, previous.changedAt + 1))
                    automaticValues -= item.key
                }
            }
        }
        if (values != state.values) {
            update(state.copy(values = values, automaticValues = automaticValues))
            changes++
        }
    }

    suspend fun sync(ask: Boolean): Unit =
        mutex.withLock {
            if (!state.enabled) return
            val files =
                coroutineScope {
                    driveApi
                        .listFiles()
                        .map { file ->
                            async {
                                val content = driveApi.readFile(file.id)
                                file.id to runCatching { json.decodeFromString<Map<String, SyncedValue>>(content) }.getOrDefault(emptyMap())
                            }
                        }.awaitAll()
                        .toMap()
                }
            if (!state.enabled) return

            trackChanges()
            val now = Clock.System.now().toEpochMilliseconds()
            val values = state.values.toMutableMap()
            val availableItems = items.filter { it.available == true && SyncCategory.of(it.key) in state.categories }

            val otherDevices = newestValues(files - state.fileId.orEmpty())
            val newItems = availableItems.filter { it.key !in values }
            val answer = conflictAnswer
            val answeredConflicts = if (answer == null) emptySet() else conflicts
            conflictAnswer = null
            val newConflicts =
                newItems
                    .filter { item -> isChosen(item) && otherDevices[item.key]?.let { it.value != item.read() } == true }
                    .map { SyncCategory.of(it.key) }
                    .toSet() - answeredConflicts
            if (newConflicts.isEmpty()) {
                showConflictDialog = false
            } else if (ask) {
                conflicts = newConflicts
                showConflictDialog = true
            }
            newItems.forEach { item ->
                val category = SyncCategory.of(item.key)
                if (category in newConflicts) return@forEach
                val useDeviceData = answer.takeIf { category in answeredConflicts }
                val existing = otherDevices[item.key]
                val changedAt =
                    when {
                        useDeviceData == true && existing != null -> maxOf(now, existing.changedAt + 1)
                        useDeviceData != false && existing == null && isChosen(item) -> now
                        else -> 0
                    }
                values[item.key] = SyncedValue(item.read(), changedAt)
            }

            val newest = newestValues(files)
            val adoptedKeys =
                availableItems.mapNotNull { item ->
                    val current = values[item.key]
                    val new = (if (item in newItems) otherDevices else newest)[item.key]
                    if (current == null || new == null || new.changedAt <= current.changedAt) return@mapNotNull null
                    runCatching { item.write(new.value) }.getOrElse { return@mapNotNull null }
                    values[item.key] = SyncedValue(item.read(), new.changedAt)
                    item.key
                }
            update(state.copy(values = values))
            if (adoptedKeys.any { "Notifications" in it }) GradeNotifications.onSettingsUpdated()

            if (files[state.fileId].orEmpty() != values) {
                val content = json.encodeToString<Map<String, SyncedValue>>(values)
                val fileId = state.fileId
                if (fileId in files) {
                    driveApi.updateFile(fileId!!, content)
                } else {
                    val file = driveApi.createFile("sync.json", content)
                    update(state.copy(fileId = file.id))
                }
            }
        }

    suspend fun deleteAll() =
        mutex.withLock {
            driveApi.listFiles().forEach { driveApi.deleteFile(it.id) }
            setEnabled(false)
        }

    private fun newestValues(files: Map<String, Map<String, SyncedValue>>) =
        files.values
            .flatMap { it.entries }
            .filter { it.value.changedAt > 0 && !it.value.automatic }
            .groupBy({ it.key }, { it.value })
            .mapValues { [_, values] -> values.maxBy { it.changedAt } }
}
