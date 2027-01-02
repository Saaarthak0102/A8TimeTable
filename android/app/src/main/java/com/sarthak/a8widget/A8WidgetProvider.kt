package com.sarthak.a8widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import java.time.Duration
import java.time.LocalDateTime

class A8WidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAll(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateAll(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onDisabled(context: Context) {
        WidgetAlarmScheduler.cancel(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            WidgetAlarmScheduler.ACTION_ALARM_TICK -> {
                refreshAll(context)
            }
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, A8WidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) {
                WidgetAlarmScheduler.cancel(context)
                return
            }
            updateAll(context, manager, ids)
        }

        private fun updateAll(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray
        ) {
            val now = LocalDateTime.now()
            val state = try {
                val data = ScheduleRepository.load(context)
                WidgetStateResolver.resolve(data, now)
            } catch (_: Exception) {
                WidgetState(
                    mode = WidgetMode.EMPTY,
                    header = "ERROR",
                    showLiveDot = false,
                    subject = "Schedule unavailable",
                    subjectShort = "Error",
                    details = "Could not read schedule.json",
                    bottomLine = "",
                    countdownTarget = null,
                    countdownFormat = null,
                    nextTransition = now.toLocalDate().plusDays(1).atStartOfDay()
                )
            }

            val views = buildRemoteViews(context, state, now)
            ids.forEach { id ->
                manager.updateAppWidget(id, views)
            }
            WidgetAlarmScheduler.scheduleNext(context, state.nextTransition)
        }

        private fun buildRemoteViews(
            context: Context,
            state: WidgetState,
            now: LocalDateTime
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_a8)
            views.setViewVisibility(
                R.id.widget_status_dot,
                if (state.showLiveDot) View.VISIBLE else View.GONE
            )
            views.setTextViewText(R.id.widget_header, state.header)
            views.setTextViewText(R.id.widget_subject, state.subject)
            views.setTextViewText(R.id.widget_details, state.details)
            views.setTextViewText(R.id.widget_bottom, state.bottomLine)

            val target = state.countdownTarget
            if (target != null && target.isAfter(now)) {
                val remainingMillis = Duration.between(now, target).toMillis()
                val baseElapsed = SystemClock.elapsedRealtime() + remainingMillis
                views.setChronometerCountDown(R.id.widget_countdown, true)
                views.setChronometer(
                    R.id.widget_countdown,
                    baseElapsed,
                    state.countdownFormat,
                    true
                )
                views.setViewVisibility(R.id.widget_countdown, View.VISIBLE)
            } else {
                views.setChronometer(
                    R.id.widget_countdown,
                    SystemClock.elapsedRealtime(),
                    null,
                    false
                )
                views.setViewVisibility(R.id.widget_countdown, View.GONE)
            }

            return views
        }
    }
}
