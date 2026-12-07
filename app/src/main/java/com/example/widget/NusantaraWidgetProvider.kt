package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.HolidayRepository
import com.example.data.PersonalEventStore
import com.example.model.CalendarEvent
import com.example.model.NusantaraDate
import com.example.util.NusantaraCalendarEngine

data class WidgetDisplayData(
  val dayName: String,
  val masehiDay: String,
  val masehiMonthYear: String,
  val hijriFull: String,
  val javaneseLabel: String,
  val eventsSummary: String,
  val isRedDay: Boolean,
  val hasEvents: Boolean,
)

class NusantaraWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    appWidgetIds.forEach { appWidgetId ->
      updateAppWidget(context, appWidgetManager, appWidgetId)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    val action = intent.action
    if (
      action == ACTION_WIDGET_REFRESH ||
        action == Intent.ACTION_DATE_CHANGED ||
        action == Intent.ACTION_TIME_CHANGED ||
        action == Intent.ACTION_TIMEZONE_CHANGED
    ) {
      updateAllWidgets(context)
    }
  }

  companion object {
    const val ACTION_WIDGET_REFRESH = "com.example.widget.ACTION_WIDGET_REFRESH"

    fun notifyWidgetDataChanged(context: Context) {
      updateAllWidgets(context)
    }

    fun updateAllWidgets(context: Context) {
      val appWidgetManager = AppWidgetManager.getInstance(context)
      val componentName = ComponentName(context, NusantaraWidgetProvider::class.java)
      val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
      widgetIds.forEach { appWidgetId ->
        updateAppWidget(context, appWidgetManager, appWidgetId)
      }
    }

    fun updateAppWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
    ) {
      val today = NusantaraCalendarEngine.today()
      val personalEvents = PersonalEventStore(context).loadPersonalEvents()
      val allEvents = HolidayRepository.getBuiltInEvents() + personalEvents
      val data = buildWidgetDisplayData(today, allEvents)

      val views = RemoteViews(context.packageName, R.layout.widget_kalender_nusantara)
      views.setTextViewText(R.id.widget_day_name, data.dayName)
      views.setTextViewText(R.id.widget_masehi_day, data.masehiDay)
      views.setTextViewText(R.id.widget_masehi_month_year, data.masehiMonthYear)
      views.setTextViewText(R.id.widget_hijri_date, data.hijriFull)
      views.setTextViewText(R.id.widget_javanese_pasaran, data.javaneseLabel)
      views.setTextViewText(R.id.widget_events_summary, data.eventsSummary)

      val dayColorRes =
        if (data.isRedDay) R.color.widget_holiday_red else R.color.widget_text_primary
      val headerColorRes =
        if (data.isRedDay) R.color.widget_holiday_red else R.color.widget_primary
      val eventsColorRes =
        if (data.hasEvents) R.color.widget_text_primary else R.color.widget_text_secondary

      views.setTextColor(R.id.widget_masehi_day, ContextCompat.getColor(context, dayColorRes))
      views.setTextColor(R.id.widget_day_name, ContextCompat.getColor(context, headerColorRes))
      views.setTextColor(
        R.id.widget_events_summary,
        ContextCompat.getColor(context, eventsColorRes),
      )

      // Tap widget to open MainActivity
      val openAppIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val openAppPendingIntent =
        PendingIntent.getActivity(
          context,
          0,
          openAppIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

      // Tap refresh icon to force widget refresh
      val refreshIntent =
        Intent(context, NusantaraWidgetProvider::class.java).apply {
          action = ACTION_WIDGET_REFRESH
        }
      val refreshPendingIntent =
        PendingIntent.getBroadcast(
          context,
          1,
          refreshIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_refresh_button, refreshPendingIntent)

      appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun buildWidgetDisplayData(
      date: NusantaraDate,
      allEvents: List<CalendarEvent>,
    ): WidgetDisplayData {
      val hijri = NusantaraCalendarEngine.getHijriDateInfo(date)
      val javanese = NusantaraCalendarEngine.getJavaneseDateInfo(date)
      val isSunday = NusantaraCalendarEngine.dayOfWeekIndex(date) == 0
      val todayEvents = allEvents.filter { it.date == date }
      val isRedDay = isSunday || todayEvents.any { it.isRedDay }

      val eventsSummary =
        when {
          todayEvents.isEmpty() -> "Tidak ada agenda hari ini"
          todayEvents.size == 1 -> "• ${todayEvents[0].title}"
          todayEvents.size == 2 -> "• ${todayEvents[0].title}\n• ${todayEvents[1].title}"
          else ->
            "• ${todayEvents[0].title}\n• ${todayEvents[1].title} (+${todayEvents.size - 2})"
        }

      val monthShort = NusantaraCalendarEngine.monthName(date.month).take(3)

      return WidgetDisplayData(
        dayName = javanese.dayName.uppercase(),
        masehiDay = date.day.toString(),
        masehiMonthYear = "$monthShort ${date.year}",
        hijriFull = hijri.formattedFull(),
        javaneseLabel = "${javanese.pasaran} • Wuku ${javanese.wuku}",
        eventsSummary = eventsSummary,
        isRedDay = isRedDay,
        hasEvents = todayEvents.isNotEmpty(),
      )
    }
  }
}
