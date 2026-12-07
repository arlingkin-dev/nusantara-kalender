package com.example.model

enum class EventCategory(val label: String) {
  NATIONAL_HOLIDAY("Libur Nasional"),
  JOINT_LEAVE("Cuti Bersama"),
  INTERNATIONAL("Hari Besar"),
  PERSONAL("Catatan Pribadi"),
}

data class NusantaraDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int, // 1..31
) : Comparable<NusantaraDate> {
  fun toIsoString(): String {
    val y = year.toString().padStart(4, '0')
    val m = month.toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "$y-$m-$d"
  }

  override fun compareTo(other: NusantaraDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  companion object {
    fun fromIsoString(iso: String): NusantaraDate? {
      val parts = iso.split("-")
      if (parts.size != 3) return null
      val y = parts[0].toIntOrNull() ?: return null
      val m = parts[1].toIntOrNull() ?: return null
      val d = parts[2].toIntOrNull() ?: return null
      return NusantaraDate(y, m, d)
    }
  }
}

data class HijriDateInfo(
  val year: Int,
  val month: Int, // 1..12
  val day: Int,
  val monthName: String,
) {
  fun formattedShort(): String = "$day"

  fun formattedFull(): String = "$day $monthName $year H"
}

data class JavaneseDateInfo(
  val dayName: String, // Minggu, Senin, ...
  val pasaran: String, // Legi, Pahing, Pon, Wage, Kliwon
  val weton: String, // e.g., "Jumat Legi"
  val wuku: String, // e.g., "Sinta"
  val dayNeptu: Int,
  val pasaranNeptu: Int,
  val totalNeptu: Int,
)

data class CalendarEvent(
  val id: String,
  val date: NusantaraDate,
  val title: String,
  val description: String = "",
  val category: EventCategory,
) {
  val isRedDay: Boolean
    get() =
      category == EventCategory.NATIONAL_HOLIDAY || category == EventCategory.JOINT_LEAVE
}

data class DayCellInfo(
  val date: NusantaraDate,
  val isCurrentMonth: Boolean,
  val isToday: Boolean,
  val isSunday: Boolean,
  val hijri: HijriDateInfo,
  val javanese: JavaneseDateInfo,
  val events: List<CalendarEvent>,
) {
  val isHoliday: Boolean
    get() = events.any { it.isRedDay }
}

enum class DateOffsetUnit(val label: String) {
  DAYS("Hari"),
  WEEKS("Minggu"),
  MONTHS("Bulan"),
}

data class DateDifferenceResult(
  val totalDays: Long,
  val weeks: Long,
  val remainingDaysAfterWeeks: Long,
  val years: Int,
  val months: Int,
  val days: Int,
  val workDays: Long,
  val weekendDays: Long,
)

data class DateOffsetResult(
  val targetDate: NusantaraDate,
  val hijri: HijriDateInfo,
  val javanese: JavaneseDateInfo,
  val formattedMasehi: String,
  val daysFromToday: Long,
)

data class PresetEstimateItem(
  val label: String,
  val subtitle: String,
  val offsetDays: Int,
  val result: DateOffsetResult,
)
