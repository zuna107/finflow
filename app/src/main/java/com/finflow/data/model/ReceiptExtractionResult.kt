package com.finflow.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ReceiptExtractionResult(
    val is_receipt: Boolean,
    val is_income: Boolean = false,
    val merchant: String = "Transaksi Umum",
    val total_amount: Double = 0.0,
    val date: String = "",
    val category: String = "Others",
    val suggested_custom_category: String? = null,
    val suggested_wallet: String? = null,
    val items: List<ReceiptItem> = emptyList(),
    val raw_note: String? = null
)

@Serializable
data class ReceiptItem(
    val name: String,
    val quantity: Int = 1,
    val price: Double = 0.0
)

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Scanning : ScanUiState
    data class Success(val data: ReceiptExtractionResult) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

