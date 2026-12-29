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

    @Test
    fun myBcaQrisReceipt_extractsMerchantAnd15000InsteadOfLocationOrRefHex() {
        val bcaQrisOcr = """
            BCA
            Pembayaran QRIS Berhasil
            Rp15.000,00
            22/12/2026 - 12:39:57 WIB
            Pembayaran ke | OEMAH LAUNDRY
            KALIBEBER
            Pengakuisisi | BTN
            Lokasi Merchant | WONOSOBO, 56351, ID
            Merchant PAN | 9360020010721000010
            Terminal ID | A01
            Dari | 2390****32
            Customer PAN | 9360001410095810627
            RRN | 474865654
            Ref | 95031202612221239570359
            72036C0DAC6F
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = bcaQrisOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals("OEMAH LAUNDRY KALIBEBER", result.merchant)
        assertEquals(15000.0, result.total_amount, 0.01)
        assertEquals("2026-12-22", result.date)
        assertEquals("Bank BCA", result.suggested_wallet)
    }

    @Test
    fun myBcaQrisReceipt_ignoresCorruptedNumericRefDigits() {
        val corruptedOcr = """
            BCA
            Pembayaran QRIS Berhasil
            Rp15.000,00
            22/12/2026 - 12:39:57 WIB
            Pembayaran ke | OEMAH LAUNDRY KALIBEBER
            Lokasi Merchant | WONOSOBO, 56351, ID
            Ref | 95031202612221239570359
            720360DAC6F
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = corruptedOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertEquals(15000.0, result.total_amount, 0.01)
        assertEquals("OEMAH LAUNDRY KALIBEBER", result.merchant)
    }

    @Test
    fun unitedMartPhysicalReceipt_isAcceptedAndExtractsTotalMerchantCash() {
        val unitedMartOcr = """
            UNITED MART
            ANDONGSILI
            WONOSOBO 0859-4766-1168
            WCVZ12-2612282181 : tari
            Date : 28/12/2026 18:12:33
            003284 SEDAAP MIE KUAH SOTO MADURA
            ( 2 PCS x 2,800 ) = 5,600
            003307 SUKSES MIE GORENG AYAM KREMES ISI
            ( 1 BKS x 4,000 ) = 4,000
            003308 SUKSES MIE GORENG ISI 2 RENDANG
            ( 1 PCS x 4,000 ) = 4,000
            012702 LE MINERALE 600 ML
            ( 1 BTL x 3,500 ) = 3,500
            0258B5 SO NICE SOSIS SAPI PEDAS 20GR
            ( 2 Pcs x 1,000 ) = 2,000
            Tunai Rp. 20,000 | Bruto Rp. 19,100
            Kembali Rp. 900 | Diskon Rp. 0
            | Total Rp. 19,100
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = unitedMartOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals("UNITED MART", result.merchant)
        assertEquals(19100.0, result.total_amount, 0.01)
        assertEquals("2026-12-28", result.date)
        assertEquals("Cash", result.suggested_wallet)
        assertEquals("Shopping", result.category)
    }

    @Test
    fun unitedMartMergedTotalAndKembaliLine_stillExtracts19100() {
        val mergedOcr = """
            UNITED MART
            Date : 28/12/2026 18:12:33
            Kembali Rp. 900 | Total Rp. 19,100
            Tunai Rp. 20,000
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = mergedOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals(19100.0, result.total_amount, 0.01)
    }

    @Test
    fun llmHallucinatedRefAmount_isOverriddenByGroundedOcrTotal() {
        val bcaQrisOcr = """
            BCA
            Pembayaran QRIS Berhasil
            Rp15.000,00
            22/12/2026 - 12:39:57 WIB
            Pembayaran ke | OEMAH LAUNDRY KALIBEBER
            Lokasi Merchant | WONOSOBO, 56351, ID
            Ref | 95031202612221239570359
            72036C0DAC6F
        """.trimIndent()

        val hallucinated = ReceiptExtractionResult(
            is_receipt = true,
            merchant = "Lokasi Merchant",
            total_amount = 720360.0,
            date = "2026-12-22",
            category = "Others",
            suggested_wallet = "Bank BCA"
        )

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = hallucinated,
            ocrText = bcaQrisOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertEquals(15000.0, result.total_amount, 0.01)
        assertEquals("OEMAH LAUNDRY KALIBEBER", result.merchant)
        assertEquals("Bank BCA", result.suggested_wallet)
    }

    @Test
    fun llmPickingTunaiOrKembali_isOverriddenByGrandTotal() {
        val physicalOcr = """
            UNITED MART
            Date : 28/12/2026 18:12:33
            Total Item : 7
            Tunai Rp. 20,000 | Bruto Rp. 19,100
            Kembali Rp. 900 | Diskon Rp. 0
            | Total Rp. 19,100
        """.trimIndent()

        val pickedTunai = ReceiptExtractionResult(
            is_receipt = true,
            merchant = "UNITED MART",
            total_amount = 20000.0,
            date = "2026-12-28",
            category = "Shopping",
            suggested_wallet = "Cash"
        )

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = pickedTunai,
            ocrText = physicalOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertEquals(19100.0, result.total_amount, 0.01)
        assertEquals("Cash", result.suggested_wallet)
    }

    @Test
    fun restaurantWithSubtotalTaxServiceAndTotalItem_picksGrandTotal() {
        val restoOcr = """
            KOPI KENANGAN
            Order ID: ORD-20261229-9988
            Total Item: 3
            Subtotal: Rp 50.000
            PB1 10%: Rp 5.000
            Diskon: Rp 2.000
            Grand Total: Rp 53.000
            Metode Pembayaran: SeaBank
            29/12/2026
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = restoOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals("Kopi Kenangan", result.merchant)
        assertEquals(53000.0, result.total_amount, 0.01)
        assertEquals("SeaBank", result.suggested_wallet)
        assertEquals("Food", result.category)
    }

    @Test
    fun plnVaPaymentViaBankJago_detectsBillsAndJagoWallet() {
        val plnOcr = """
            Bank Jago
            Pembayaran Berhasil
            Tujuan | PLN Pascabayar
            ID Pelanggan | 541200998877
            No. VA | 88081234567890
            Total Bayar | Rp 185.500
            29 Des 2026
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = plnOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals("PLN", result.merchant)
        assertEquals(185500.0, result.total_amount, 0.01)
        assertEquals("Bank Jago", result.suggested_wallet)
        assertEquals("Bills", result.category)
    }

    @Test
    fun danaSendMoneyRealLogcatOcr_extractsChaesarAnd2500WithoutWatermarkNoise() {
        val realDanaOcr = """
            ODANA
            ,DANA | DAnA | DA
            23 Des 2026 • 16:38 | ID DANA 0851**5171
            Transaksi berhasil!
            Kirim Uang Rp2.500 ke Chaesar -
            081585891711
            Total Bayar | Rp2.500
            Metode Pembayaran | Saldo DANA
            (SmartPay)
            Detail Penerima
            Nama | Chaesar
        """.trimIndent()

        val result = ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = realDanaOcr,
            today = LocalDate.of(2026, 12, 29)
        )

        assertTrue(result.is_receipt)
        assertEquals("Chaesar", result.merchant)
        assertEquals(2500.0, result.total_amount, 0.01)
        assertEquals("2026-12-23", result.date)
        assertEquals("DANA", result.suggested_wallet)
    }
}
