package com.sarthak.a8widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.sarthak.dotslot.MainActivity
import com.sarthak.dotslot.R
import com.sarthak.dotslot.data.ProfilePrefs
import com.sarthak.dotslot.data.ScheduleRepository
import com.sarthak.dotslot.domain.WidgetMode
import com.sarthak.dotslot.domain.WidgetState
import com.sarthak.dotslot.domain.WidgetStateResolver
import com.sarthak.dotslot.widget.WidgetAlarmScheduler
import com.sarthak.dotslot.widget.WidgetTextBitmap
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
            val profileId = ProfilePrefs.getProfileId(context)

            if (profileId == null) {
                val setupViews = buildSetupRequiredViews(context)
                ids.forEach { manager.updateAppWidget(it, setupViews) }
                WidgetAlarmScheduler.cancel(context)
                return
            }

            val state = try {
                val rootData = ScheduleRepository.load(context)
                val profileData = rootData.resolveProfile(profileId)
                WidgetStateResolver.resolve(profileData, now)
            } catch (_: Exception) {
                WidgetState(
                    mode = WidgetMode.EMPTY,
                    header = "UPCOMING",
                    showLiveDot = false,
                    subject = "Schedule unavailable",
                    subjectShort = "Error",
                    details = "Could not read schedule.json",
                    bottomLine = "NEXT  End of day",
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

        private fun buildSetupRequiredViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_a8)
            val muted = context.getColor(R.color.widget_text_muted)
            val primary = context.getColor(R.color.widget_text_primary)

            views.setViewVisibility(R.id.widget_status_dot, View.GONE)
            views.setViewVisibility(R.id.widget_countdown, View.GONE)
            views.setImageViewBitmap(
                R.id.widget_header_img,
                WidgetTextBitmap.render(
                    context = context,
                    text = "DOTSLOT",
                    fontResId = R.font.doto_static,
                    textSizeSp = 12f,
                    color = muted,
                    maxWidthDp = 220f,
                    letterSpacingEm = 0.12f,
                    uppercase = true
                )
            )
            views.setContentDescription(R.id.widget_header_img, "DotSlot")

            views.setImageViewBitmap(
                R.id.widget_subject_img,
                WidgetTextBitmap.render(
                    context = context,
                    text = "Open DotSlot to set up",
                    fontResId = R.font.instrument_serif,
                    textSizeSp = 24f,
                    color = primary,
                    maxWidthDp = 290f
                )
            )
            views.setContentDescription(R.id.widget_subject_img, "Open DotSlot to set up")
            views.setTextViewText(R.id.widget_details, "Tap to choose Sarthak or Pratyaksh")
            views.setTextViewText(R.id.widget_bottom, "Batch A8 · Sem VI · Even 2027")

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                9001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(android.R.id.background, pendingIntent)
            return views
        }

        private fun buildRemoteViews(
            context: Context,
            state: WidgetState,
            now: LocalDateTime
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_a8)
            val muted = context.getColor(R.color.widget_text_muted)
            val primary = context.getColor(R.color.widget_text_primary)

            // Clear any setup tap action once configured
            views.setOnClickPendingIntent(android.R.id.background, null)

            views.setViewVisibility(
                R.id.widget_status_dot,
                if (state.showLiveDot) View.VISIBLE else View.GONE
            )

            // Render Doto header as bitmap (Nothing Launcher ignores @font in RemoteViews TextView)
            views.setImageViewBitmap(
                R.id.widget_header_img,
                WidgetTextBitmap.render(
                    context = context,
                    text = state.header,
                    fontResId = R.font.doto_static,
                    textSizeSp = 12f,
                    color = muted,
                    maxWidthDp = if (state.countdownTarget != null) 195f else 270f,
                    letterSpacingEm = 0.12f,
                    uppercase = true
                )
            )
            views.setContentDescription(R.id.widget_header_img, state.header)

            // Render Instrument Serif subject as bitmap
            views.setImageViewBitmap(
                R.id.widget_subject_img,
                WidgetTextBitmap.render(
                    context = context,
                    text = state.subject,
                    fontResId = R.font.instrument_serif,
                    textSizeSp = 26f,
                    color = primary,
                    maxWidthDp = 290f
                )
            )
            views.setContentDescription(R.id.widget_subject_img, state.subject)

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
