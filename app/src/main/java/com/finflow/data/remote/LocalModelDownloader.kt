package com.finflow.data.remote

import com.finflow.data.local.AiEngineMode
import com.finflow.data.local.AiSettingsStore
import com.finflow.data.local.LocalLlmModelSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption

sealed interface ModelDownloadState {
    data object NotDownloaded : ModelDownloadState
    data class Downloading(val progress: Float, val downloadedMb: Long, val totalMb: Long) : ModelDownloadState
    data class Ready(val sizeMb: Long) : ModelDownloadState
    data class Error(val message: String) : ModelDownloadState
}

class LocalModelDownloader(
    private val aiSettingsStore: AiSettingsStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var downloadJob: Job? = null

    private val _state = MutableStateFlow<ModelDownloadState>(ModelDownloadState.NotDownloaded)
    val state: StateFlow<ModelDownloadState> = _state.asStateFlow()

    fun refreshStatus(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC) {
        if (downloadJob?.isActive == true) return
        _state.value = if (aiSettingsStore.isModelReady(spec)) {
            ModelDownloadState.Ready(aiSettingsStore.installedModelSizeMb(spec))
        } else {
            ModelDownloadState.NotDownloaded
        }
    }

    fun startDownload(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC) {
        if (downloadJob?.isActive == true) return
        val targetFile = aiSettingsStore.resolveModelFile(spec) ?: run {
            _state.value = ModelDownloadState.Error("Direktori penyimpanan belum siap")
            return
        }
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
        downloadJob = scope.launch {
            var connection: HttpURLConnection? = null
            try {
                _state.value = ModelDownloadState.Downloading(0f, 0L, spec.approxSizeMb.toLong())
                connection = openFollowingRedirects(spec.downloadUrl)
                val code = connection.responseCode
                if (code !in 200..299) {
                    throw IllegalStateException("Server mengembalikan status HTTP $code")
                }
                val totalBytes = connection.contentLengthLong.takeIf { it > 0L }
                    ?: (spec.approxSizeMb.toLong() * 1024L * 1024L)

                var downloaded = 0L
                val buffer = ByteArray(64 * 1024)
                BufferedInputStream(connection.inputStream, 64 * 1024).use { input ->
                    FileOutputStream(tempFile).use { output ->
                        var lastReportBytes = 0L
                        while (isActive) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (downloaded - lastReportBytes >= 512 * 1024) {
                                lastReportBytes = downloaded
                                val pct = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                _state.value = ModelDownloadState.Downloading(
                                    progress = pct,
                                    downloadedMb = downloaded / (1024L * 1024L),
                                    totalMb = totalBytes / (1024L * 1024L)
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (!isActive || downloaded < AiSettingsStore.MIN_VALID_MODEL_BYTES) {
                    tempFile.delete()
                    refreshStatus(spec)
                    return@launch
                }

                Files.move(tempFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                targetFile.parentFile?.listFiles()?.forEach { sibling ->
                    if (sibling.name != targetFile.name && (sibling.name.endsWith(".task") || sibling.name.endsWith(".litertlm"))) {
                        sibling.delete()
                    }
                }
                aiSettingsStore.setMode(AiEngineMode.ON_DEVICE_OFFLINE)
                _state.value = ModelDownloadState.Ready(targetFile.length() / (1024L * 1024L))
            } catch (e: Exception) {
                tempFile.delete()
                if (isActive) {
                    _state.value = ModelDownloadState.Error(e.localizedMessage ?: "Gagal mengunduh model")
                } else {
                    refreshStatus(spec)
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun cancelDownload(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC) {
        downloadJob?.cancel()
        downloadJob = null
        aiSettingsStore.resolveModelFile(spec)?.let { File(it.parentFile, "${it.name}.part").delete() }
        refreshStatus(spec)
    }

    fun deleteModel(
        spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC,
        onUnloadInference: () -> Unit = {}
    ) {
        cancelDownload(spec)
        onUnloadInference()
        aiSettingsStore.resolveModelFile(spec)?.delete()
        aiSettingsStore.setMode(AiEngineMode.CLOUD_API)
        _state.value = ModelDownloadState.NotDownloaded
    }

    private fun openFollowingRedirects(rawUrl: String): HttpURLConnection {
        var url = URL(rawUrl)
        repeat(6) {
            val conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "FinFlow-Android/1.0")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val next = conn.getHeaderField("Location")
                conn.disconnect()
                if (next.isNullOrBlank()) throw IllegalStateException("Redirect kosong dari server")
                url = URL(url, next)
            } else {
                return conn
            }
        }
        throw IllegalStateException("Terlalu banyak redirect saat mengunduh model")
    }
}
