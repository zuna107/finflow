package com.finflow

import com.finflow.data.local.ReceiptTextHeuristics
import com.finflow.data.model.ReceiptExtractionResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReceiptTextHeuristicsTest {

    @Test
    fun brimoTransferWithSumberDana_ignoresGenericDanaPhraseAndOverridesLlmHallucination() {
        val brimoOcr = """
            BRImo
            Transaksi Berhasil
            15 Des 2026, 09:20 WIB
            Sumber Dana | 0123-01-004567-50-1
            Jenis Transaksi | Transfer Sesama BRI
            Tujuan | WARUNG MAKMUR
            Nominal | Rp 75.000
            Biaya Admin | Rp 0
            Total | Rp 75.000
        """.trimIndent()

        // Simulate Qwen 0.5B hallucinating "DANA" from prompt bias or "Sumber Dana"
        val hallucinatedLlm = ReceiptExtractionResult(
            is_receipt = true,
            merchant = "WARUNG MAKMUR",
            total_amount = 75000.0,
            date = "2026-12-15",
            category = "Food",
            suggested_wallet = "DANA"
        )

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = hallucinatedLlm,
            ocrText = brimoOcr,
            today = LocalDate.of(2026, 12, 15)
        )

        assertTrue(result.is_receipt)
        assertEquals("Bank BRI", result.suggested_wallet)
        assertEquals("WARUNG MAKMUR", result.merchant)
        assertEquals(75000.0, result.total_amount, 0.01)
        assertEquals("2026-12-15", result.date)
    }

    @Test
    fun brimoTopUpToDana_picksBankBriAsSourceWalletInsteadOfDanaDestination() {
        val brimoTopUpOcr = """
            Bank Rakyat Indonesia
            BRIVA
            Sumber Dana | BRI BritAma
            Produk | Top Up DANA
            Tujuan | DANA 085100001234
            Total Bayar | Rp 150.000
            15/12/2026
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = brimoTopUpOcr,
            today = LocalDate.of(2026, 12, 15)
        )

        assertEquals("Bank BRI", result.suggested_wallet)
        assertEquals(150000.0, result.total_amount, 0.01)
        assertEquals("2026-12-15", result.date)
    }

    @Test
    fun ungroundedLlmDanaGuessOnRetailReceipt_isRejected() {
        val indomaretOcr = """
            INDOMARET KOTA BARU
            ROTI TAWAR 15.000
            AIR MINERAL 4.000
            TOTAL BAYAR 19.000
            15-12-2026
        """.trimIndent()

        val hallucinatedLlm = ReceiptExtractionResult(
            is_receipt = true,
            merchant = "Indomaret",
            total_amount = 19000.0,
            date = "2026-12-15",
            category = "Shopping",
            suggested_wallet = "DANA"
        )

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = hallucinatedLlm,
            ocrText = indomaretOcr,
            today = LocalDate.of(2026, 12, 15)
        )

        assertNull(result.suggested_wallet)
        assertEquals("Indomaret", result.merchant)
        assertEquals(19000.0, result.total_amount, 0.01)
    }

    @Test
    fun genuineDanaSendingToBankBri_keepsDanaAsSourceWallet() {
        val danaToBriOcr = """
            ID DANA 08515171
            Transaksi Berhasil
            Tujuan | Bank BRI - Ahmad
            Metode Pembayaran | Saldo DANA
            Total Bayar | Rp 250.000
            15 Des 2026
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = danaToBriOcr,
            today = LocalDate.of(2026, 12, 15)
        )

        assertEquals("DANA", result.suggested_wallet)
        assertEquals(250000.0, result.total_amount, 0.01)
    }

    @Test
    fun livinAndMbcaWithSumberDana_detectCorrectBankWallet() {
        val livinOcr = """
            Livin' by Mandiri
            Transfer Berhasil
            Sumber Dana | Tabungan Mandiri
            Penerima | Kopi Kenangan
            Total Transaksi | Rp 32.000
        """.trimIndent()
        val mbcaOcr = """
            m-BCA
            m-Transfer BERHASIL
            Sumber Dana | Rekening BCA
            Kepada | Toko Sinar
            Nominal | Rp 85.000
        """.trimIndent()

        assertEquals("Bank Mandiri", ReceiptTextHeuristics.detectWallet(livinOcr))
        assertEquals("Bank BCA", ReceiptTextHeuristics.detectWallet(mbcaOcr))
    }

    @Test
    fun onDeviceScanner_usesGemmaPromptAndLitertlmSpecByDefault() {
        val defaultSpec = com.finflow.data.local.LocalLlmModelSpec.DEFAULT_OFFLINE_SPEC
        assertEquals("finflow-gemma3-1b-it.litertlm", defaultSpec.fileName)
        assertTrue(defaultSpec.downloadUrl.startsWith("https://huggingface.co/zuna107/finflow-gemma3-1b-it/"))
        assertTrue(com.finflow.data.local.OnDeviceReceiptScanner.isGemmaModelFile(defaultSpec.fileName))

        val gemmaPrompt = com.finflow.data.local.OnDeviceReceiptScanner.buildReceiptPrompt("BRImo Rp 50.000", "2026-12-15", isGemma = true)
        assertTrue(gemmaPrompt.startsWith("<start_of_turn>user\n"))
        assertTrue(gemmaPrompt.endsWith("<end_of_turn>\n<start_of_turn>model\n{"))
    }

    @Test
    fun verticalBrimoQrisReceipt_extractsPosInternasionalAndExactAmountInsteadOfIdDigits() {
        val realBrimoOcr = """
            Transaksi Berhasil
            05 Des 2026, 08:27:20 WIB
            Total Transaksi
            Rp168.979
            No. Ref | 265278194531
            Sumber Dana
            FY | Felix Fajar Adi Yaksa
            BRI
            3897 **** **** 533
            Tujuan
            POS_INTERNASIONAL | R
            QRIS Bayar
            ID ID2021115076808
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = realBrimoOcr,
            today = LocalDate.of(2026, 12, 15)
        )

        assertTrue(result.is_receipt)
        assertEquals("POS_INTERNASIONAL", result.merchant)
        assertEquals(168979.0, result.total_amount, 0.01)
        assertEquals("2026-12-05", result.date)
        assertEquals("Bank BRI", result.suggested_wallet)
        assertEquals("Shopping", result.category)
        assertEquals("Pembayaran POS_INTERNASIONAL via Bank BRI", result.raw_note)
    }
}
