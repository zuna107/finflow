package com.finflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.finflow.R
import com.finflow.domain.model.TransactionType
import com.finflow.utils.CurrencyFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class OverviewWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == FinFlowWidgetUpdater.ACTION_WIDGET_REFRESH) {
            FinFlowWidgetUpdater.updateAllWidgets(context)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        private val idLocale = Locale.forLanguageTag("id-ID")
        private val dayNameFormatter = DateTimeFormatter.ofPattern("EEEE", idLocale)
        private val monthYearFormatter = DateTimeFormatter.ofPattern("MMM yyyy", idLocale)

        private data class TxRowIds(
            val rowId: Int,
            val catId: Int,
            val walletId: Int,
            val titleId: Int,
            val amountId: Int
        )

        private val rowMappings = listOf(
            TxRowIds(R.id.row_tx_1, R.id.tv_tx_1_cat, R.id.tv_tx_1_wallet, R.id.tv_tx_1_title, R.id.tv_tx_1_amount),
            TxRowIds(R.id.row_tx_2, R.id.tv_tx_2_cat, R.id.tv_tx_2_wallet, R.id.tv_tx_2_title, R.id.tv_tx_2_amount),
            TxRowIds(R.id.row_tx_3, R.id.tv_tx_3_cat, R.id.tv_tx_3_wallet, R.id.tv_tx_3_title, R.id.tv_tx_3_amount)
        )

        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val data = FinFlowWidgetDataStore.loadForWidgets(context)
            val today = LocalDate.now()
            val dayName = today.format(dayNameFormatter).replaceFirstChar { it.uppercase() }
            val dayNum = today.dayOfMonth.toString()
            val monthYear = today.format(monthYearFormatter)

            val balanceText = if (data.isLoggedIn) {
                CurrencyFormatter.formatIdr(data.currentBalance, showSign = false, useDotSeparator = true)
            } else {
                "Ketuk untuk masuk"
            }
            val incomeText = CurrencyFormatter.formatSignedIdr(data.totalIncome, isPositivePrefix = true, useDotSeparator = true)
            val expenseText = CurrencyFormatter.formatSignedIdr(data.totalExpense, isPositivePrefix = false, useDotSeparator = true)

            val refreshIntent = Intent(context, OverviewWidgetProvider::class.java).apply {
                action = FinFlowWidgetUpdater.ACTION_WIDGET_REFRESH
            }
            val refreshPi = PendingIntent.getBroadcast(
                context,
                299,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_overview).apply {
                    setTextViewText(R.id.tv_overview_day_name, dayName)
                    setTextViewText(R.id.tv_overview_day_num, dayNum)
                    setTextViewText(R.id.tv_overview_month_year, monthYear)
                    setTextViewText(R.id.tv_overview_balance, balanceText)
                    setTextViewText(R.id.tv_overview_income, incomeText)
                    setTextViewText(R.id.tv_overview_expense, expenseText)

                    setOnClickPendingIntent(R.id.btn_overview_refresh, refreshPi)
                    setOnClickPendingIntent(
                        R.id.widget_overview_header,
                        FinFlowWidgetUpdater.mainActivityPendingIntent(context, requestCode = 200)
                    )
                    setOnClickPendingIntent(
                        R.id.btn_overview_open_app,
                        FinFlowWidgetUpdater.mainActivityPendingIntent(context, requestCode = 201)
                    )
                    setOnClickPendingIntent(
                        R.id.btn_overview_voice,
                        FinFlowWidgetUpdater.quickVoicePendingIntent(context, requestCode = 202)
                    )

                    val txs = data.latestTransactions
                    setViewVisibility(R.id.tv_overview_empty, if (txs.isEmpty()) View.VISIBLE else View.GONE)

                    rowMappings.forEachIndexed { idx, row ->
                        val tx = txs.getOrNull(idx)
                        if (tx == null) {
                            setViewVisibility(row.rowId, View.GONE)
                        } else {
                            setViewVisibility(row.rowId, View.VISIBLE)
                            setTextViewText(row.catId, tx.categoryName)
                            setTextViewText(row.walletId, tx.walletName ?: "Tanpa Wallet")
                            setTextViewText(row.titleId, tx.title.ifBlank { tx.categoryName })
                            val isIncome = tx.type == TransactionType.INCOME
                            val signed = CurrencyFormatter.formatSignedIdr(
                                amount = tx.amount,
                                isPositivePrefix = isIncome,
                                useDotSeparator = true
                            )
                            setTextViewText(row.amountId, signed)
                            setTextColor(
                                row.amountId,
                                if (isIncome) Color.parseColor("#FF34D399") else Color.parseColor("#FFFFFFFF")
                            )
                            setOnClickPendingIntent(
                                row.rowId,
                                FinFlowWidgetUpdater.mainActivityPendingIntent(
                                    context,
                                    requestCode = 210 + idx,
                                    action = FinFlowWidgetUpdater.ACTION_EDIT_TX,
                                    txId = tx.id
                                )
                            )
                        }
                    }
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
