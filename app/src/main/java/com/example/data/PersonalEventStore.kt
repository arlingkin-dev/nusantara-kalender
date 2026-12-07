package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.NusantaraDate
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode(val label: String) {
  SYSTEM("Otomatis"),
  LIGHT("Terang"),
  DARK("Gelap"),
}

class PersonalEventStore(context: Context) {

  private val prefs: SharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadPersonalEvents(): List<CalendarEvent> {
    val raw = prefs.getString(KEY_PERSONAL_EVENTS, null) ?: return emptyList()
    return runCatching {
        val array = JSONArray(raw)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.optString("id")
            val dateIso = obj.optString("dateIso")
            val title = obj.optString("title")
            val description = obj.optString("description", "")
            val parsedDate = NusantaraDate.fromIsoString(dateIso)
            if (id.isNotBlank() && title.isNotBlank() && parsedDate != null) {
              add(
                CalendarEvent(
                  id = id,
                  date = parsedDate,
                  title = title,
                  description = description,
                  category = EventCategory.PERSONAL,
                )
              )
            }
          }
        }
      }
      .getOrDefault(emptyList())
  }

  fun savePersonalEvents(events: List<CalendarEvent>) {
    val array = JSONArray()
    events.forEach { event ->
      val obj =
        JSONObject().apply {
          put("id", event.id)
          put("dateIso", event.date.toIsoString())
          put("title", event.title)
          put("description", event.description)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_PERSONAL_EVENTS, array.toString()).apply()
  }

  fun loadThemeMode(): ThemeMode {
    val saved = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
    return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
  }

  fun saveThemeMode(mode: ThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
  }

  companion object {
    private const val PREFS_NAME = "kalender_nusantara_prefs"
    private const val KEY_PERSONAL_EVENTS = "personal_events_json"
    private const val KEY_THEME_MODE = "theme_mode"
  }
}
