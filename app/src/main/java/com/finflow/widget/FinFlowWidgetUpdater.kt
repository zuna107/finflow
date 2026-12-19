package com.finflow.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.finflow.MainActivity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object FinFlowWidgetUpdater {
    private val _pinSuccessEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val pinSuccessEvents: SharedFlow<Unit> = _pinSuccessEvents.asSharedFlow()

    fun notifyWidgetPinned() {
        _pinSuccessEvents.tryEmit(Unit)
    }
    const val EXTRA_WIDGET_ACTION = "com.finflow.EXTRA_WIDGET_ACTION"
    const val EXTRA_TX_ID = "com.finflow.EXTRA_TX_ID"
    const val EXTRA_VOICE_TRANSCRIPT = "com.finflow.EXTRA_VOICE_TRANSCRIPT"

    const val ACTION_OPEN_SCAN = "scan"
    const val ACTION_OPEN_MANUAL = "manual"
    const val ACTION_EDIT_TX = "edit_tx"
    const val ACTION_OPEN_VOICE_REVIEW = "voice_review"
    const val ACTION_WIDGET_REFRESH = "com.finflow.ACTION_WIDGET_REFRESH"

    fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        updateProvider(appContext, manager, QuickActionsWidgetProvider::class.java) { ids ->
            QuickActionsWidgetProvider.updateWidgets(appContext, manager, ids)
        }
        updateProvider(appContext, manager, OverviewWidgetProvider::class.java) { ids ->
            OverviewWidgetProvider.updateWidgets(appContext, manager, ids)
        }
    }

    private fun updateProvider(
        context: Context,
        manager: AppWidgetManager,
        providerClass: Class<out AppWidgetProvider>,
        block: (IntArray) -> Unit
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        if (ids.isNotEmpty()) {
            block(ids)
        }
    }

    fun requestPinWidget(
        context: Context,
        providerClass: Class<out AppWidgetProvider>
    ): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, WidgetPinnedReceiver::class.java)
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val successCallback = PendingIntent.getBroadcast(context, 901, callbackIntent, flags)
            return manager.requestPinAppWidget(ComponentName(context, providerClass), null, successCallback)
        }
        return false
    }

    fun mainActivityPendingIntent(
        context: Context,
        requestCode: Int,
        action: String? = null,
        txId: String? = null
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!action.isNullOrBlank()) putExtra(EXTRA_WIDGET_ACTION, action)
            if (!txId.isNullOrBlank()) putExtra(EXTRA_TX_ID, txId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun quickVoicePendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, QuickVoiceActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
