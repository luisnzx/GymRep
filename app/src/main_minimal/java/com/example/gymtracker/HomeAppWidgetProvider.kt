package com.example.gymtracker

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * Classic RemoteViews home widget (no Glance dependency, so Kotlin 1.9.24 /
 * Compose 1.6 stays compatible). Utility-only: today's routine + summary, a
 * Start shortcut that opens the app straight into the session, and an Empty
 * shortcut that opens the app home.
 */
class HomeAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HomeAppWidgetProvider::class.java))
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.gymtracker.UPDATE_WIDGET"
        const val EXTRA_START_TODAY = "start_today"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HomeAppWidgetProvider::class.java))
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        }

        private fun launch(context: Context, startToday: Boolean): PendingIntent {
            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
            intent.setClassName(context.packageName, context.packageName + ".MainActivity")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (startToday) intent.putExtra(EXTRA_START_TODAY, true)
            return PendingIntent.getActivity(
                context,
                if (startToday) 1 else 2,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences("widget", Context.MODE_PRIVATE)
            val routine = prefs.getString("routine_name", null) ?: "Ready to train"
            val summary = prefs.getString("routine_summary", null) ?: "Sin plan para hoy"
            val views = RemoteViews(context.packageName, R.layout.home_widget)
            views.setTextViewText(R.id.widget_routine, routine)
            views.setTextViewText(R.id.widget_summary, summary)
            views.setOnClickPendingIntent(
                R.id.widget_start,
                launch(context, startToday = true)
            )
            views.setOnClickPendingIntent(
                R.id.widget_empty,
                launch(context, startToday = false)
            )
            return views
        }
    }
}