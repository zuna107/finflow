package com.finflow.data.local

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.utils.BitmapUtils
import com.finflow.utils.awaitResult
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.InputData
import com.google.ai.edge.litertlm.ResponseCallback
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.Session
import com.google.ai.edge.litertlm.SessionConfig
import com.google.mlkit.common.MlKit
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import java.time.LocalDate

class OnDeviceReceiptScanner(
    private val aiSettingsStore: AiSettingsStore
) {
    @Volatile
    private var appContext: Context? = null

    private val inferenceMutex = Mutex()
    private var cachedEngine: Engine? = null
    private var cachedModelPath: String? = null
    private var cachedTextRecognizer: TextRecognizer? = null

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun unloadModel() {
        runCatching { cachedEngine?.close() }
        cachedEngine = null
        cachedModelPath = null
    }

    private fun getOrCreateTextRecognizer(): TextRecognizer {
        cachedTextRecognizer?.let { return it }
        val ctx = appContext ?: throw IllegalStateException("Context aplikasi belum siap")
        runCatching { MlKit.initialize(ctx) }
        return TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).also {
            cachedTextRecognizer = it
        }
    }

    suspend fun scanReceipt(sourceBitmap: Bitmap): Result<ReceiptExtractionResult> = withContext(Dispatchers.IO) {
        var scaled: Bitmap? = null
        try {
            val modelFile = aiSettingsStore.resolveModelFile()
            if (modelFile == null || !aiSettingsStore.isModelReady()) {
                return@withContext Result.failure(
                    IllegalStateException("Paket AI Offline belum diunduh. Aktifkan di Pengaturan.")
                )
            }

            val t0 = SystemClock.elapsedRealtime()
            scaled = BitmapUtils.downscaleBitmap(sourceBitmap, maxDimension = 1600)
            val recognizer = getOrCreateTextRecognizer()
            val visionText = recognizer.process(InputImage.fromBitmap(scaled, 0)).awaitResult()
            val fullOcrText = extractStructuredOcrText(visionText)
            Log.d(TAG, "OCR done in ${SystemClock.elapsedRealtime() - t0}ms, len=${fullOcrText.length}")

            if (fullOcrText.length < 6) {
                return@withContext Result.success(
                    ReceiptExtractionResult(
                        is_receipt = false,
                        merchant = "Gambar Tidak Terbaca",
                        total_amount = 0.0,
                        date = LocalDate.now().toString(),
                        category = "Others",
                        raw_note = "Teks struk atau bukti pembayaran tidak terdeteksi"
                    )
                )
            }

            val isGemma = isGemmaModelFile(modelFile.name)
            val compactOcr = ReceiptTextHeuristics.compactOcrForLlm(fullOcrText, maxChars = 450)
            val prompt = buildReceiptPrompt(compactOcr, LocalDate.now().toString(), isGemma)
            val rawResponse = runLlmSessionWithTimeout(modelFile.absolutePath, prompt, timeoutMs = 45_000L)
            Log.i(TAG, "Offline scan total=${SystemClock.elapsedRealtime() - t0}ms, llmHit=${rawResponse != null}, raw=${rawResponse?.take(180)}")

            val decoded = rawResponse?.let { raw ->
                val jsonStr = AiSettingsStore.extractJsonObject(raw)
                runCatching { json.decodeFromString<ReceiptExtractionResult>(jsonStr) }.getOrNull()
            }
            val finalResult = ReceiptTextHeuristics.reconcileLlmResult(decoded, fullOcrText, LocalDate.now())
            Result.success(finalResult)
        } catch (e: Exception) {
            Log.e(TAG, "Gagal inferensi AI offline", e)
            Result.failure(e)
        } finally {
            if (scaled != null && scaled !== sourceBitmap) scaled.recycle()
        }
    }

    suspend fun parseVoiceTranscript(transcript: String): Result<ReceiptExtractionResult> = withContext(Dispatchers.IO) {
        try {
            val modelFile = aiSettingsStore.resolveModelFile()
            if (modelFile == null || !aiSettingsStore.isModelReady()) {
                return@withContext Result.failure(IllegalStateException("Paket AI Offline belum tersedia"))
            }
            val isGemma = isGemmaModelFile(modelFile.name)
            val prompt = buildVoicePrompt(transcript.trim(), LocalDate.now().toString(), isGemma)
            val rawResponse = runLlmSessionWithTimeout(modelFile.absolutePath, prompt, timeoutMs = 15_000L)
                ?: return@withContext Result.failure(IllegalStateException("Timeout inferensi suara"))
            val jsonStr = AiSettingsStore.extractJsonObject(rawResponse)
            val parsed = json.decodeFromString<ReceiptExtractionResult>(jsonStr)
            Result.success(parsed.copy(is_receipt = true, raw_note = transcript.trim()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun runLlmSessionWithTimeout(modelPath: String, prompt: String, timeoutMs: Long): String? {
        return inferenceMutex.withLock {
            val engine = getOrCreateEngine(modelPath)
            var activeSession: Session? = null
            val result = withTimeoutOrNull(timeoutMs) {
                val sessionConfig = SessionConfig(
                    samplerConfig = SamplerConfig(
                        topK = 1,
                        topP = 1.0,
                        temperature = 0.05
                    )
                )
                val session = engine.createSession(sessionConfig)
                activeSession = session
                val tInfer = SystemClock.elapsedRealtime()
                var firstTokenLogged = false
                var chunkCount = 0
                val builder = StringBuilder("{")
                val deferred = CompletableDeferred<String>()
                try {
                    session.generateContentStream(
                        listOf(InputData.Text(prompt)),
                        object : ResponseCallback {
                            override fun onNext(response: String) {
                                chunkCount++
                                if (!firstTokenLogged) {
                                    firstTokenLogged = true
                                    Log.d(TAG, "LLM TTFT=${SystemClock.elapsedRealtime() - tInfer}ms")
                                }
                                builder.append(response)
                                val acc = builder.toString().replaceFirst("{{", "{")
                                extractBalancedJsonIfComplete(acc)?.let { deferred.complete(it) }
                            }

                            override fun onDone() {
                                Log.d(TAG, "LLM done in ${SystemClock.elapsedRealtime() - tInfer}ms, chunks=$chunkCount, chars=${builder.length}")
                                if (!deferred.isCompleted) {
                                    deferred.complete(builder.toString().replaceFirst("{{", "{"))
                                }
                            }

                            override fun onError(throwable: Throwable) {
                                Log.e(TAG, "LLM stream error after ${SystemClock.elapsedRealtime() - tInfer}ms", throwable)
                                if (!deferred.isCompleted) deferred.completeExceptionally(throwable)
                            }
                        }
                    )
                    try {
                        deferred.await()
                    } finally {
                        runCatching { session.cancelProcess() }
                    }
                } finally {
                    if (!firstTokenLogged) {
                        Log.w(TAG, "LLM timeout/exit before first token (${SystemClock.elapsedRealtime() - tInfer}ms)")
                    } else if (!deferred.isCompleted) {
                        Log.w(TAG, "LLM partial before exit: chunks=$chunkCount, text=${builder.toString().take(120)}")
                    }
                    runCatching { session.close() }
                    activeSession = null
                }
            }
            if (result == null) {
                runCatching { activeSession?.cancelProcess() }
            }
            result
        }
    }

    private fun extractBalancedJsonIfComplete(text: String): String? {
        val start = text.indexOf('{')
        if (start < 0) return null
        var depth = 0
        var inQuotes = false
        var escaped = false
        for (i in start until text.length) {
            val ch = text[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inQuotes) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inQuotes = !inQuotes
                continue
            }
            if (!inQuotes) {
                if (ch == '{') depth++
                else if (ch == '}') {
                    depth--
                    if (depth == 0) return text.substring(start, i + 1)
                }
            }
        }
        return null
    }

    private fun extractStructuredOcrText(visionText: Text): String {
        val lineBoxes = visionText.textBlocks.flatMap { block ->
            block.lines.mapNotNull { line ->
                val box = line.boundingBox ?: return@mapNotNull null
                OcrLineBox(line.text, box.left, box.top, box.bottom)
            }
        }
        val spatial = ReceiptTextHeuristics.reconstructSpatialLines(lineBoxes)
        return spatial.ifBlank { visionText.text.trim() }
    }

    private fun getOrCreateEngine(modelPath: String): Engine {
        val current = cachedEngine
        if (current != null && cachedModelPath == modelPath && current.isInitialized()) return current
        runCatching { current?.close() }

        val ctx = appContext ?: throw IllegalStateException("Context belum diinisialisasi")
        val tInit = SystemClock.elapsedRealtime()
        val engine = initEngineWithBackendFallback(modelPath, ctx.cacheDir.absolutePath)
        Log.d(TAG, "LiteRT-LM total init took ${SystemClock.elapsedRealtime() - tInit}ms")
        cachedEngine = engine
        cachedModelPath = modelPath
        return engine
    }

    private fun initEngineWithBackendFallback(modelPath: String, cacheDir: String): Engine {
        val backends = listOf("GPU" to Backend.GPU(), "CPU" to Backend.CPU())
        var lastError: Throwable? = null
        for ((name, backend) in backends) {
            val tBackend = SystemClock.elapsedRealtime()
            val attempt = runCatching {
                val config = EngineConfig(
                    modelPath = modelPath,
                    backend = backend,
                    maxNumTokens = 512,
                    cacheDir = cacheDir
                )
                Engine(config).apply { initialize() }
            }
            if (attempt.isSuccess) {
                Log.d(TAG, "LiteRT-LM $name init succeeded in ${SystemClock.elapsedRealtime() - tBackend}ms")
                return attempt.getOrThrow()
            }
            lastError = attempt.exceptionOrNull()
            Log.w(TAG, "LiteRT-LM $name init failed (${SystemClock.elapsedRealtime() - tBackend}ms): ${lastError?.message}")
        }
        throw IllegalStateException("Gagal inisialisasi LiteRT-LM di GPU maupun CPU", lastError)
    }

    companion object {
        private const val TAG = "OnDeviceReceiptScanner"

        internal fun isGemmaModelFile(fileName: String): Boolean =
            fileName.endsWith(".litertlm", ignoreCase = true) ||
                fileName.contains("gemma", ignoreCase = true)

        internal fun buildReceiptPrompt(
            ocrText: String,
            todayIso: String,
            isGemma: Boolean = true
        ): String {
            val rules = """
                Ekstrak ke SATU JSON valid:
                - merchant: nama toko/penerima.
                - suggested_wallet: sumber dana (Bank BRI, Bank BCA, Bank Mandiri, Bank BNI, GoPay, DANA, OVO, ShopeePay, SeaBank, Cash) atau null. "Sumber Dana" bukan nama dompet.
                - total_amount: angka grand total tanpa "Rp"/titik.
                - date: YYYY-MM-DD (default $todayIso).
                - category: Food, Transport, Shopping, Entertainment, Health, Education, Bills, Investment, Hutang, Bon, Others.
            """.trimIndent()
            return if (isGemma) {
                "<start_of_turn>user\n$rules\n\n$ocrText<end_of_turn>\n<start_of_turn>model\n{"
            } else {
                "<|im_start|>system\n$rules\nFormat: {\"is_receipt\":true,\"is_income\":false,\"merchant\":\"Nama\",\"total_amount\":0,\"date\":\"$todayIso\",\"category\":\"Others\",\"suggested_wallet\":null,\"raw_note\":\"Ringkasan\"}<|im_end|>\n<|im_start|>user\n$ocrText<|im_end|>\n<|im_start|>assistant\n{"
            }
        }

        internal fun buildVoicePrompt(
            transcript: String,
            todayIso: String,
            isGemma: Boolean = true
        ): String {
            val instruction = "Keluarkan SATU JSON saja. suggested_wallet diisi sumber bayar (Cash, Bank BRI, Bank BCA, Bank Mandiri, Bank BNI, GoPay, DANA, OVO, ShopeePay) atau null:\n{\"is_receipt\":true,\"is_income\":false,\"merchant\":\"Nama\",\"total_amount\":10000,\"date\":\"$todayIso\",\"category\":\"Food\",\"suggested_wallet\":null}"
            return if (isGemma) {
                "<start_of_turn>user\n$instruction\n\n$transcript<end_of_turn>\n<start_of_turn>model\n{"
            } else {
                "<|im_start|>system\n$instruction<|im_end|>\n<|im_start|>user\n$transcript<|im_end|>\n<|im_start|>assistant\n{"
            }
        }
    }
}
