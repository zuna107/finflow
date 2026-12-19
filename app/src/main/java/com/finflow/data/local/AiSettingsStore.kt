package com.finflow.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

enum class AiEngineMode {
    CLOUD_API,
    ON_DEVICE_OFFLINE
}

enum class LocalLlmModelSpec(
    val id: String,
    val displayName: String,
    val fileName: String,
    val downloadUrl: String,
    val approxSizeMb: Int
) {
    GEMMA_3_1B_FINFLOW(
        id = "gemma3_1b_finflow",
        displayName = "FinFlow AI Offline (Gemma 3 1B)",
        fileName = "finflow-gemma3-1b-it.litertlm",
        downloadUrl = "https://huggingface.co/zuna107/finflow-gemma3-1b-it/resolve/main/finflow-gemma3-1b-it.litertlm",
        approxSizeMb = 504
    ),
    QWEN_2_5_0_5B(
        id = "qwen25_05b",
        displayName = "Paket AI Offline (Ringkas)",
        fileName = "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        downloadUrl = "https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/resolve/main/Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
        approxSizeMb = 521
    );

    companion object {
        val DEFAULT_OFFLINE_SPEC: LocalLlmModelSpec = GEMMA_3_1B_FINFLOW
    }
}

class AiSettingsStore {

    @Volatile
    private var appFilesDir: File? = null

    @Volatile
    private var prefs: SharedPreferences? = null

    private val _currentMode = MutableStateFlow(AiEngineMode.CLOUD_API)
    val currentMode: StateFlow<AiEngineMode> = _currentMode.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        val appCtx = context.applicationContext
        if (prefs != null) return
        appFilesDir = appCtx.filesDir
        val sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val savedName = sp.getString(KEY_MODE, AiEngineMode.CLOUD_API.name)
        val parsed = runCatching { AiEngineMode.valueOf(savedName.orEmpty()) }
            .getOrDefault(AiEngineMode.CLOUD_API)
        _currentMode.value = if (parsed == AiEngineMode.ON_DEVICE_OFFLINE && !isModelReady()) {
            AiEngineMode.CLOUD_API
        } else {
            parsed
        }
    }

    fun setMode(mode: AiEngineMode): Boolean {
        if (mode == AiEngineMode.ON_DEVICE_OFFLINE && !isModelReady()) {
            return false
        }
        prefs?.edit()?.putString(KEY_MODE, mode.name)?.apply()
        _currentMode.value = mode
        return true
    }

    fun isModelReady(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC): Boolean {
        val file = resolveModelFile(spec) ?: return false
        return file.exists() && file.length() > MIN_VALID_MODEL_BYTES
    }

    fun installedModelSizeMb(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC): Long {
        val file = resolveModelFile(spec) ?: return 0L
        return if (file.exists()) file.length() / (1024L * 1024L) else 0L
    }

    fun resolveModelFile(spec: LocalLlmModelSpec = LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC): File? {
        val root = appFilesDir ?: return null
        val dir = File(root, MODELS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, spec.fileName)
    }

    companion object {
        private const val PREFS_NAME = "finflow_ai_prefs"
        private const val KEY_MODE = "ai_engine_mode"
        private const val MODELS_DIR = "llm_models"
        const val MIN_VALID_MODEL_BYTES = 10L * 1024L * 1024L

        fun extractJsonObject(raw: String): String {
            val cleaned = raw
                .replace("```json", "", ignoreCase = true)
                .replace("```", "")
                .trim()
            val start = cleaned.indexOf('{')
            val end = cleaned.lastIndexOf('}')
            return if (start >= 0 && end > start) {
                cleaned.substring(start, end + 1)
            } else {
                cleaned
            }
        }

        fun extractOcrTotalFallback(ocrText: String): Double? =
            ReceiptTextHeuristics.extractGrandTotal(ocrText)
    }
}
