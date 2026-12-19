package com.finflow.domain.usecase

import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.domain.repository.ReceiptScannerRepository

class ScanReceiptUseCase(
    private val receiptScannerRepository: ReceiptScannerRepository
) {
    suspend operator fun invoke(jpegBytes: ByteArray): Result<ReceiptExtractionResult> {
        return receiptScannerRepository.scanReceiptBytes(jpegBytes)
    }

    fun parseVoiceCommand(transcript: String): ReceiptExtractionResult {
        return receiptScannerRepository.parseVoiceCommand(transcript)
    }

    suspend fun parseVoiceCommandSmart(transcript: String): ReceiptExtractionResult {
        return receiptScannerRepository.parseVoiceCommandSmart(transcript)
    }
}
