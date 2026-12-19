package com.finflow.domain.repository

import com.finflow.data.model.ReceiptExtractionResult

interface ReceiptScannerRepository {
    suspend fun scanReceiptBytes(jpegBytes: ByteArray): Result<ReceiptExtractionResult>
    fun parseVoiceCommand(transcript: String): ReceiptExtractionResult
    suspend fun parseVoiceCommandSmart(transcript: String): ReceiptExtractionResult = parseVoiceCommand(transcript)
}
