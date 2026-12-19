package com.finflow.di

import com.finflow.data.remote.GeminiReceiptScanner

object NetworkModule {
    val geminiReceiptScanner: GeminiReceiptScanner by lazy {
        GeminiReceiptScanner()
    }
}
