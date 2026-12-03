package com.example.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.graphics.Color
import android.widget.RemoteViews
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
        schedulePeriodicRefresh(context)
    }

    override fun onEnabled(context: Context) {
        schedulePeriodicRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            schedulePeriodicRefresh(context)
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(android.content.ComponentName(context, ScheduleWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }
    }

    companion object {
        private val clock = DateTimeFormatter.ofPattern("HH:mm")

        fun schedulePeriodicRefresh(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "school_widget_refresh", ExistingPeriodicWorkPolicy.UPDATE, request
            )
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(android.content.ComponentName(context, ScheduleWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val now = LocalTime.now()
            val today = LocalDate.now().dayOfWeek
            val lessons = ScheduleData.week[today].orEmpty()
            val current = lessons.firstOrNull { !now.isBefore(it.start) && now.isBefore(it.end) }
            val next = lessons.firstOrNull { now.isBefore(it.start) }

            views.setTextViewText(R.id.day_label, ScheduleData.dayName(today))
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context, 0, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val currentTitle: String
            val nextLine: String
            val badge: String
            var progress = 0
            var percent = "—"

            when {
                current != null -> {
                    currentTitle = current.title
                    val upcoming = lessons.firstOrNull { it.start >= current.end }
                    nextLine = if (upcoming != null) "Далее: ${upcoming.title} · ${upcoming.start.format(clock)}" else "Это последнее занятие сегодня"
                    badge = current.number?.let { "УРОК $it" } ?: "ЗАНЯТИЕ"
                    val total = Duration.between(current.start, current.end).seconds.coerceAtLeast(1)
                    val elapsed = Duration.between(current.start, now).seconds.coerceIn(0, total)
                    progress = ((elapsed * 100) / total).toInt()
                    percent = "$progress%"
                }
                next != null -> {
                    currentTitle = if (lessons.any { now.isBefore(it.start) }) "Скоро: ${next.title}" else next.title
                    nextLine = "Начало: ${next.start.format(clock)} · ${next.end.format(clock)}"
                    badge = next.number?.let { "СЛЕДУЮЩИЙ · $it" } ?: "СЛЕДУЮЩЕЕ"
                    val minutes = Duration.between(now, next.start).toMinutes().coerceAtLeast(0)
                    percent = if (minutes < 60) "${minutes}м" else "${minutes / 60}ч"
                }
                lessons.isNotEmpty() -> {
                    currentTitle = "Уроки закончились"
                    nextLine = "Хорошего отдыха!"
                    badge = "ГОТОВО"
                    percent = "✓"
                }
                else -> {
                    currentTitle = "Сегодня выходной"
                    nextLine = "Занятий по расписанию нет"
                    badge = "ВЫХОДНОЙ"
                    percent = "—"
                }
            }

            views.setTextViewText(R.id.current_title, currentTitle)
            views.setTextViewText(R.id.next_line, nextLine)
            views.setTextViewText(R.id.lesson_badge, badge)
            views.setTextViewText(R.id.progress_percent, percent)
            views.setProgressBar(R.id.progress_bar, 100, progress, false)

            val lines = lessons.map { lesson ->
                val number = lesson.number?.let { "$it." } ?: "•"
                "$number  ${lesson.title}   ${lesson.start.format(clock)}–${lesson.end.format(clock)}"
            }
            val fullText = if (lines.isEmpty()) "На сегодня занятий нет" else lines.joinToString("\n")
            val styled = SpannableString(fullText)
            val activeIndex = lessons.indexOfFirst { it == current }.takeIf { it >= 0 }
                ?: lessons.indexOfFirst { it == next }.takeIf { it >= 0 }
            if (activeIndex != null) {
                var start = 0
                repeat(activeIndex) { i -> start += lines[i].length + 1 }
                val end = start + lines[activeIndex].length
                styled.setSpan(ForegroundColorSpan(Color.rgb(105, 174, 255)), start, end, 0)
            }
            views.setTextViewText(R.id.schedule_list, styled)
            views.setTextViewText(R.id.footer, "7В  ·  ${LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM"))}  ·  автообновление")
            manager.updateAppWidget(widgetId, views)
        }
    }
}
