package com.example.data

import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.NusantaraDate

object HolidayRepository {

  fun getBuiltInEvents(): List<CalendarEvent> = builtInEvents

  private val builtInEvents: List<CalendarEvent> =
    listOf(
      // ===================== 2025 =====================
      holiday(2025, 1, 1, "Tahun Baru 2025 Masehi", "Hari Libur Nasional"),
      holiday(2025, 1, 27, "Isra Mikraj Nabi Muhammad SAW", "Hari Libur Nasional"),
      jointLeave(2025, 1, 28, "Cuti Bersama Tahun Baru Imlek 2576", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 1, 29, "Tahun Baru Imlek 2576 Kongzili", "Hari Libur Nasional"),
      jointLeave(2025, 3, 28, "Cuti Bersama Hari Suci Nyepi", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 3, 29, "Hari Suci Nyepi Tahun Baru Saka 1947", "Hari Libur Nasional"),
      holiday(2025, 3, 31, "Hari Raya Idul Fitri 1446 Hijriah", "Hari Libur Nasional"),
      holiday(2025, 4, 1, "Hari Raya Idul Fitri 1446 Hijriah", "Hari Libur Nasional"),
      jointLeave(2025, 4, 2, "Cuti Bersama Idul Fitri 1446 H", "Cuti Bersama SKB 3 Menteri"),
      jointLeave(2025, 4, 3, "Cuti Bersama Idul Fitri 1446 H", "Cuti Bersama SKB 3 Menteri"),
      jointLeave(2025, 4, 4, "Cuti Bersama Idul Fitri 1446 H", "Cuti Bersama SKB 3 Menteri"),
      jointLeave(2025, 4, 7, "Cuti Bersama Idul Fitri 1446 H", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 4, 18, "Wafat Yesus Kristus", "Hari Libur Nasional"),
      holiday(2025, 4, 20, "Kebangkitan Yesus Kristus (Paskah)", "Hari Libur Nasional"),
      holiday(2025, 5, 1, "Hari Buruh Internasional", "Hari Libur Nasional"),
      holiday(2025, 5, 12, "Hari Raya Waisak 2569 BE", "Hari Libur Nasional"),
      jointLeave(2025, 5, 13, "Cuti Bersama Hari Raya Waisak", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 5, 29, "Kenaikan Yesus Kristus", "Hari Libur Nasional"),
      jointLeave(2025, 5, 30, "Cuti Bersama Kenaikan Yesus Kristus", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 6, 1, "Hari Lahir Pancasila", "Hari Libur Nasional"),
      holiday(2025, 6, 6, "Hari Raya Idul Adha 1446 Hijriah", "Hari Libur Nasional"),
      jointLeave(2025, 6, 9, "Cuti Bersama Idul Adha 1446 H", "Cuti Bersama SKB 3 Menteri"),
      holiday(2025, 6, 27, "Tahun Baru Islam 1447 Hijriah", "Hari Libur Nasional"),
      holiday(2025, 8, 17, "Hari Kemerdekaan Republik Indonesia", "Hari Libur Nasional (HUT RI ke-80)"),
      holiday(2025, 9, 5, "Maulid Nabi Muhammad SAW", "Hari Libur Nasional"),
      holiday(2025, 12, 25, "Hari Raya Natal", "Hari Libur Nasional"),
      jointLeave(2025, 12, 26, "Cuti Bersama Hari Raya Natal", "Cuti Bersama SKB 3 Menteri"),

      // ===================== 2026 =====================
      holiday(2026, 1, 1, "Tahun Baru 2026 Masehi", "Hari Libur Nasional"),
      holiday(2026, 1, 16, "Isra Mikraj Nabi Muhammad SAW", "Hari Libur Nasional"),
      jointLeave(2026, 2, 16, "Cuti Bersama Tahun Baru Imlek 2577", "Cuti Bersama Nasional"),
      holiday(2026, 2, 17, "Tahun Baru Imlek 2577 Kongzili", "Hari Libur Nasional"),
      jointLeave(2026, 3, 18, "Cuti Bersama Hari Suci Nyepi", "Cuti Bersama Nasional"),
      holiday(2026, 3, 19, "Hari Suci Nyepi Tahun Baru Saka 1948", "Hari Libur Nasional"),
      jointLeave(2026, 3, 20, "Cuti Bersama Idul Fitri 1447 H", "Cuti Bersama Nasional"),
      holiday(2026, 3, 21, "Hari Raya Idul Fitri 1447 Hijriah", "Hari Libur Nasional"),
      holiday(2026, 3, 22, "Hari Raya Idul Fitri 1447 Hijriah", "Hari Libur Nasional"),
      jointLeave(2026, 3, 23, "Cuti Bersama Idul Fitri 1447 H", "Cuti Bersama Nasional"),
      jointLeave(2026, 3, 24, "Cuti Bersama Idul Fitri 1447 H", "Cuti Bersama Nasional"),
      holiday(2026, 4, 3, "Wafat Yesus Kristus", "Hari Libur Nasional"),
      holiday(2026, 4, 5, "Kebangkitan Yesus Kristus (Paskah)", "Hari Libur Nasional"),
      holiday(2026, 5, 1, "Hari Buruh Internasional", "Hari Libur Nasional"),
      holiday(2026, 5, 14, "Kenaikan Yesus Kristus", "Hari Libur Nasional"),
      jointLeave(2026, 5, 15, "Cuti Bersama Kenaikan Yesus Kristus", "Cuti Bersama Nasional"),
      holiday(2026, 5, 27, "Hari Raya Idul Adha 1447 Hijriah", "Hari Libur Nasional"),
      jointLeave(2026, 5, 28, "Cuti Bersama Idul Adha 1447 H", "Cuti Bersama Nasional"),
      holiday(2026, 5, 31, "Hari Raya Waisak 2570 BE", "Hari Libur Nasional"),
      holiday(2026, 6, 1, "Hari Lahir Pancasila", "Hari Libur Nasional"),
      holiday(2026, 6, 16, "Tahun Baru Islam 1448 Hijriah", "Hari Libur Nasional"),
      holiday(2026, 8, 17, "Hari Kemerdekaan Republik Indonesia", "Hari Libur Nasional (HUT RI ke-81)"),
      holiday(2026, 8, 25, "Maulid Nabi Muhammad SAW", "Hari Libur Nasional"),
      jointLeave(2026, 12, 24, "Cuti Bersama Hari Raya Natal", "Cuti Bersama Nasional"),
      holiday(2026, 12, 25, "Hari Raya Natal", "Hari Libur Nasional"),

      // ===================== 2027 =====================
      holiday(2027, 1, 1, "Tahun Baru 2027 Masehi", "Hari Libur Nasional"),
      holiday(2027, 1, 5, "Isra Mikraj Nabi Muhammad SAW", "Hari Libur Nasional"),
      holiday(2027, 2, 6, "Tahun Baru Imlek 2578 Kongzili", "Hari Libur Nasional"),
      jointLeave(2027, 2, 8, "Cuti Bersama Tahun Baru Imlek 2578", "Cuti Bersama Nasional"),
      holiday(2027, 3, 9, "Hari Suci Nyepi Tahun Baru Saka 1949", "Hari Libur Nasional"),
      holiday(2027, 3, 10, "Hari Raya Idul Fitri 1448 Hijriah", "Hari Libur Nasional"),
      holiday(2027, 3, 11, "Hari Raya Idul Fitri 1448 Hijriah", "Hari Libur Nasional"),
      jointLeave(2027, 3, 12, "Cuti Bersama Idul Fitri 1448 H", "Cuti Bersama Nasional"),
      holiday(2027, 3, 26, "Wafat Yesus Kristus", "Hari Libur Nasional"),
      holiday(2027, 3, 28, "Kebangkitan Yesus Kristus (Paskah)", "Hari Libur Nasional"),
      holiday(2027, 5, 1, "Hari Buruh Internasional", "Hari Libur Nasional"),
      holiday(2027, 5, 6, "Kenaikan Yesus Kristus", "Hari Libur Nasional"),
      holiday(2027, 5, 17, "Hari Raya Idul Adha 1448 Hijriah", "Hari Libur Nasional"),
      holiday(2027, 5, 20, "Hari Raya Waisak 2571 BE", "Hari Libur Nasional"),
      holiday(2027, 6, 1, "Hari Lahir Pancasila", "Hari Libur Nasional"),
      holiday(2027, 6, 6, "Tahun Baru Islam 1449 Hijriah", "Hari Libur Nasional"),
      holiday(2027, 8, 15, "Maulid Nabi Muhammad SAW", "Hari Libur Nasional"),
      holiday(2027, 8, 17, "Hari Kemerdekaan Republik Indonesia", "Hari Libur Nasional (HUT RI ke-82)"),
      holiday(2027, 12, 25, "Hari Raya Natal", "Hari Libur Nasional"),
      holiday(2027, 12, 26, "Isra Mikraj Nabi Muhammad SAW (1449 H)", "Hari Libur Nasional"),
    ) + buildRecurringObservances(listOf(2025, 2026, 2027))

  private fun buildRecurringObservances(years: List<Int>): List<CalendarEvent> {
    val templates =
      listOf(
        Triple(2, 4, "Hari Kanker Sedunia" to "Peringatan Internasional"),
        Triple(2, 9, "Hari Pers Nasional" to "Peringatan Nasional Indonesia"),
        Triple(3, 8, "Hari Perempuan Internasional" to "Peringatan PBB"),
        Triple(3, 22, "Hari Air Sedunia" to "Peringatan PBB"),
        Triple(4, 7, "Hari Kesehatan Dunia" to "Peringatan WHO"),
        Triple(4, 21, "Hari Kartini" to "Peringatan Nasional Indonesia"),
        Triple(4, 22, "Hari Bumi Sedunia" to "Peringatan Internasional"),
        Triple(5, 2, "Hari Pendidikan Nasional" to "Peringatan Nasional Indonesia"),
        Triple(5, 20, "Hari Kebangkitan Nasional" to "Peringatan Nasional Indonesia"),
        Triple(5, 31, "Hari Tanpa Tembakau Sedunia" to "Peringatan WHO"),
        Triple(6, 5, "Hari Lingkungan Hidup Sedunia" to "Peringatan PBB"),
        Triple(7, 23, "Hari Anak Nasional" to "Peringatan Nasional Indonesia"),
        Triple(8, 14, "Hari Pramuka" to "Peringatan Nasional Indonesia"),
        Triple(9, 21, "Hari Perdamaian Internasional" to "Peringatan PBB"),
        Triple(10, 2, "Hari Batik Nasional" to "Warisan Budaya Takbenda UNESCO"),
        Triple(10, 5, "Hari Guru Sedunia" to "Peringatan UNESCO"),
        Triple(10, 24, "Hari Perserikatan Bangsa-Bangsa" to "Peringatan Internasional"),
        Triple(10, 28, "Hari Sumpah Pemuda" to "Peringatan Nasional Indonesia"),
        Triple(11, 10, "Hari Pahlawan" to "Peringatan Nasional Indonesia"),
        Triple(11, 25, "Hari Guru Nasional" to "Peringatan Nasional Indonesia"),
        Triple(12, 1, "Hari AIDS Sedunia" to "Peringatan WHO"),
        Triple(12, 3, "Hari Disabilitas Internasional" to "Peringatan PBB"),
        Triple(12, 10, "Hari Hak Asasi Manusia" to "Peringatan Internasional"),
        Triple(12, 22, "Hari Ibu Nasional" to "Peringatan Nasional Indonesia"),
      )

    return years.flatMap { year ->
      templates.map { (month, day, text) ->
        val date = NusantaraDate(year, month, day)
        CalendarEvent(
          id = "obs_${date.toIsoString()}_${text.first.hashCode()}",
          date = date,
          title = text.first,
          description = text.second,
          category = EventCategory.INTERNATIONAL,
        )
      }
    }
  }

  private fun holiday(year: Int, month: Int, day: Int, title: String, desc: String): CalendarEvent {
    val date = NusantaraDate(year, month, day)
    return CalendarEvent(
      id = "hol_${date.toIsoString()}_${title.hashCode()}",
      date = date,
      title = title,
      description = desc,
      category = EventCategory.NATIONAL_HOLIDAY,
    )
  }

  private fun jointLeave(year: Int, month: Int, day: Int, title: String, desc: String): CalendarEvent {
    val date = NusantaraDate(year, month, day)
    return CalendarEvent(
      id = "cuti_${date.toIsoString()}_${title.hashCode()}",
      date = date,
      title = title,
      description = desc,
      category = EventCategory.JOINT_LEAVE,
    )
  }
}
