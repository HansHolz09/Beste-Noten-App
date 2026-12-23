package com.hansholz.bestenotenapp.updates

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_update_ready
import bestenotenapp.composeapp.generated.resources.message_update_restart
import com.dokar.sonner.TextToastAction
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.dokar.sonner.ToasterState
import com.hansholz.bestenotenapp.utils.localizedText
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration

internal enum class StoreUpdateStatus { None, Available, Downloaded }

internal expect object StoreUpdate {
    suspend fun checkForUpdate(onDownloaded: () -> Unit): StoreUpdateStatus

    fun startUpdate()

    fun completeUpdate()
}

@Composable
internal fun StoreUpdateHost(toaster: ToasterState) {
    LaunchedEffect(Unit) {
        val restartText = getString(Res.string.message_update_restart)
        val showDownloadedToast = {
            toaster.show(
                Toast(
                    id = "store-update",
                    message = localizedText(Res.string.message_update_ready),
                    action = TextToastAction(restartText) { StoreUpdate.completeUpdate() },
                    type = ToastType.Success,
                    duration = Duration.INFINITE,
                ),
            )
        }
        try {
            when (StoreUpdate.checkForUpdate(showDownloadedToast)) {
                StoreUpdateStatus.Downloaded -> {
                    showDownloadedToast()
                }

                StoreUpdateStatus.Available -> {
                    StoreUpdate.startUpdate()
                }

                StoreUpdateStatus.None -> {}
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
