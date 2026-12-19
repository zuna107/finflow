package com.finflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.finflow.R
import com.finflow.utils.CurrencyFormatter

class QuickActionsWidgetProvider : AppWidgetProvider() {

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
        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val data = FinFlowWidgetDataStore.loadForWidgets(context)
            val balanceText = if (data.isLoggedIn) {
                CurrencyFormatter.formatIdr(data.currentBalance, showSign = false, useDotSeparator = true)
            } else {
                "Ketuk untuk masuk"
            }
            val incomeText = CurrencyFormatter.formatSignedIdr(
                data.totalIncome,
                isPositivePrefix = true,
                useDotSeparator = true
            )
            val expenseText = CurrencyFormatter.formatSignedIdr(
                data.totalExpense,
                isPositivePrefix = false,
                useDotSeparator = true
            )

            val refreshIntent = Intent(context, QuickActionsWidgetProvider::class.java).apply {
                action = FinFlowWidgetUpdater.ACTION_WIDGET_REFRESH
            }
            val refreshPi = PendingIntent.getBroadcast(
                context,
                199,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_quick_actions).apply {
                    setTextViewText(R.id.tv_quick_balance, balanceText)
                    setViewVisibility(R.id.row_quick_cashflow, if (data.isLoggedIn) View.VISIBLE else View.GONE)
                    setTextViewText(R.id.tv_quick_income, incomeText)
                    setTextViewText(R.id.tv_quick_expense, expenseText)

                    setOnClickPendingIntent(R.id.btn_quick_refresh, refreshPi)
                    setOnClickPendingIntent(
                        R.id.widget_quick_header,
                        FinFlowWidgetUpdater.mainActivityPendingIntent(context, requestCode = 100)
                    )
                    setOnClickPendingIntent(
                        R.id.btn_widget_scan,
                        FinFlowWidgetUpdater.mainActivityPendingIntent(
                            context,
                            requestCode = 101,
                            action = FinFlowWidgetUpdater.ACTION_OPEN_SCAN
                        )
                    )
                    setOnClickPendingIntent(
                        R.id.btn_widget_voice,
                        FinFlowWidgetUpdater.quickVoicePendingIntent(context, requestCode = 102)
                    )
                    setOnClickPendingIntent(
                        R.id.btn_widget_manual,
                        FinFlowWidgetUpdater.mainActivityPendingIntent(
                            context,
                            requestCode = 103,
                            action = FinFlowWidgetUpdater.ACTION_OPEN_MANUAL
                        )
                    )
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
