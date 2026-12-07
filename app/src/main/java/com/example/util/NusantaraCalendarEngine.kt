package com.example.util

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.model.CalendarEvent
import com.example.model.DateDifferenceResult
import com.example.model.DateOffsetResult
import com.example.model.DateOffsetUnit
import com.example.model.DayCellInfo
import com.example.model.HijriDateInfo
import com.example.model.JavaneseDateInfo
import com.example.model.NusantaraDate
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Calendar
import kotlin.math.abs

object NusantaraCalendarEngine {

  private val masehiMonthNames =
    listOf(
      "Januari",
      "Februari",
      "Maret",
      "April",
      "Mei",
      "Juni",
      "Juli",
      "Agustus",
      "September",
      "Oktober",
      "November",
      "Desember",
    )

  private val hijriMonthNames =
    listOf(
      "Muharram",
      "Safar",
      "Rabiul Awal",
      "Rabiul Akhir",
      "Jumadil Awal",
      "Jumadil Akhir",
      "Rajab",
      "Syaban",
      "Ramadan",
      "Syawal",
      "Zulkaidah",
      "Zulhijah",
    )

  // Day of week index: 0 = Minggu .. 6 = Sabtu
  private val indonesianDayNames =
    listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

  private val dayNeptuValues = listOf(5, 4, 3, 7, 8, 6, 9)

  // Pasaran index aligned with JDN % 5: 0=Legi, 1=Pahing, 2=Pon, 3=Wage, 4=Kliwon
  // Verified against 17 Agustus 1945 (JDN 2431685 -> % 5 == 0 -> Jumat Legi)
  private val pasaranNames = listOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")

  private val pasaranNeptuValues = listOf(5, 9, 7, 4, 8)

  private val wukuNames =
    listOf(
      "Sinta",
      "Landep",
      "Wukir",
      "Kurantil",
      "Tolu",
      "Gumbreg",
      "Warigalit",
      "Warigagung",
      "Julungwangi",
      "Sungsang",
      "Galungan",
      "Kuningan",
      "Langkir",
      "Mandasiya",
      "Julungpujut",
      "Pahang",
      "Kuruwelut",
      "Marakeh",
      "Tambir",
      "Medangkungan",
      "Maktal",
      "Wuye",
      "Manahil",
      "Prangbakat",
      "Bala",
      "Wugu",
      "Wayang",
      "Kulawu",
      "Dukut",
      "Watugunung",
    )

  fun today(): NusantaraDate {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val now = LocalDate.now()
      NusantaraDate(now.year, now.monthValue, now.dayOfMonth)
    } else {
      val cal = Calendar.getInstance()
      NusantaraDate(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
      )
    }
  }

  fun monthName(month: Int): String =
    masehiMonthNames.getOrElse(month - 1) { "Bulan $month" }

  fun hijriMonthName(month: Int): String =
    hijriMonthNames.getOrElse(month - 1) { "Bulan $month" }

  fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

  fun daysInMonth(year: Int, month: Int): Int {
    return when (month) {
      1,
      3,
      5,
      7,
      8,
      10,
      12 -> 31
      4,
      6,
      9,
      11 -> 30
      2 -> if (isLeapYear(year)) 29 else 28
      else -> 30
    }
  }

  /** Fliegel-Van Flandern algorithm: Gregorian date -> Julian Day Number. */
  fun toJdn(date: NusantaraDate): Long {
    val a = (14L - date.month) / 12L
    val y = date.year + 4800L - a
    val m = date.month + 12L * a - 3L
    return date.day +
      (153L * m + 2L) / 5L +
      365L * y +
      y / 4L -
      y / 100L +
      y / 400L -
      32045L
  }

  /** Inverse Fliegel-Van Flandern algorithm: Julian Day Number -> Gregorian date. */
  fun fromJdn(jdn: Long): NusantaraDate {
    val a = jdn + 32044L
    val b = (4L * a + 3L) / 146097L
    val c = a - (146097L * b) / 4L
    val d = (4L * c + 3L) / 1461L
    val e = c - (1461L * d) / 4L
    val m = (5L * e + 2L) / 153L
    val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
    val month = (m + 3L - 12L * (m / 10L)).toInt()
    val year = (100L * b + d - 4800L + m / 10L).toInt()
    return NusantaraDate(year, month, day)
  }

  /** 0 = Minggu, 1 = Senin, ..., 6 = Sabtu */
  fun dayOfWeekIndex(date: NusantaraDate): Int {
    val jdn = toJdn(date)
    return (((jdn + 1L) % 7L + 7L) % 7L).toInt()
  }

  fun plusDays(date: NusantaraDate, days: Long): NusantaraDate =
    fromJdn(toJdn(date) + days)

  fun plusMonths(date: NusantaraDate, months: Int): NusantaraDate {
    val totalMonths = (date.year * 12 + (date.month - 1)) + months
    val newYear = Math.floorDiv(totalMonths, 12)
    val newMonth = Math.floorMod(totalMonths, 12) + 1
    val maxDay = daysInMonth(newYear, newMonth)
    return NusantaraDate(newYear, newMonth, minOf(date.day, maxDay))
  }

  fun daysBetween(start: NusantaraDate, end: NusantaraDate): Long =
    toJdn(end) - toJdn(start)

  fun formatMasehiFull(date: NusantaraDate): String {
    val dayName = indonesianDayNames[dayOfWeekIndex(date)]
    return "$dayName, ${date.day} ${monthName(date.month)} ${date.year}"
  }

  fun formatMasehiShort(date: NusantaraDate): String =
    "${date.day} ${monthName(date.month)} ${date.year}"

  fun getJavaneseDateInfo(date: NusantaraDate): JavaneseDateInfo {
    val jdn = toJdn(date)
    val dowIndex = (((jdn + 1L) % 7L + 7L) % 7L).toInt()
    val pasaranIndex = (((jdn % 5L) + 5L) % 5L).toInt()
    // 210-day Pawukon cycle aligned to Sinta (Minggu Pahing) where jdn % 210 == 146
    val pawukonDay = (((jdn - 146L) % 210L) + 210L) % 210L
    val wukuIndex = (pawukonDay / 7L).toInt()

    val dayName = indonesianDayNames[dowIndex]
    val pasaran = pasaranNames[pasaranIndex]
    val dayNeptu = dayNeptuValues[dowIndex]
    val pasaranNeptu = pasaranNeptuValues[pasaranIndex]

    return JavaneseDateInfo(
      dayName = dayName,
      pasaran = pasaran,
      weton = "$dayName $pasaran",
      wuku = wukuNames[wukuIndex],
      dayNeptu = dayNeptu,
      pasaranNeptu = pasaranNeptu,
      totalNeptu = dayNeptu + pasaranNeptu,
    )
  }

  fun getHijriDateInfo(date: NusantaraDate): HijriDateInfo {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      getHijriUsingJavaTime(date)
    } else {
      getHijriTabularFallback(date)
    }
  }

  @RequiresApi(Build.VERSION_CODES.O)
  private fun getHijriUsingJavaTime(date: NusantaraDate): HijriDateInfo {
    val localDate = LocalDate.of(date.year, date.month, date.day)
    val hijrah = HijrahDate.from(localDate)
    val hYear = hijrah.get(ChronoField.YEAR)
    val hMonth = hijrah.get(ChronoField.MONTH_OF_YEAR)
    val hDay = hijrah.get(ChronoField.DAY_OF_MONTH)
    return HijriDateInfo(
      year = hYear,
      month = hMonth,
      day = hDay,
      monthName = hijriMonthName(hMonth),
    )
  }

  /**
   * Kuwaiti/Tabular Islamic calendar fallback for API 24-25.
   * API 26+ devices use java.time.chrono.HijrahDate directly.
   */
  private fun getHijriTabularFallback(date: NusantaraDate): HijriDateInfo {
    val jdn = toJdn(date)
    var l = jdn - 1948440L + 10632L
    val n = (l - 1L) / 10631L
    l = l - 10631L * n + 354L
    val j =
      ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
        (l / 5670L) * ((43L * l) / 15238L)
    l =
      l -
        ((30L - j) / 15L) * ((17719L * j) / 50L) -
        (j / 16L) * ((15238L * j) / 43L) +
        29L
    val hMonth = ((24L * l) / 709L).toInt()
    val hDay = (l - (709L * hMonth) / 24L).toInt()
    val hYear = (30L * n + j - 30L).toInt()
    return HijriDateInfo(
      year = hYear,
      month = hMonth,
      day = hDay,
      monthName = hijriMonthName(hMonth),
    )
  }

  fun getHijriRangeLabel(year: Int, month: Int): String {
    val firstDay = getHijriDateInfo(NusantaraDate(year, month, 1))
    val lastDay = getHijriDateInfo(NusantaraDate(year, month, daysInMonth(year, month)))
    return when {
      firstDay.year == lastDay.year && firstDay.month == lastDay.month ->
        "${firstDay.monthName} ${firstDay.year} H"
      firstDay.year == lastDay.year ->
        "${firstDay.monthName} - ${lastDay.monthName} ${firstDay.year} H"
      else ->
        "${firstDay.monthName} ${firstDay.year} - ${lastDay.monthName} ${lastDay.year} H"
    }
  }

  fun buildMonthGrid(
    year: Int,
    month: Int,
    eventsByDate: Map<String, List<CalendarEvent>>,
    todayDate: NusantaraDate = today(),
  ): List<DayCellInfo> {
    val firstOfMonth = NusantaraDate(year, month, 1)
    val startOffset = dayOfWeekIndex(firstOfMonth) // 0 = Minggu .. 6 = Sabtu
    val gridStart = plusDays(firstOfMonth, -startOffset.toLong())
    val totalDaysInMonth = daysInMonth(year, month)
    val totalCells = if (startOffset + totalDaysInMonth > 35) 42 else 35

    return (0 until totalCells).map { index ->
      val cellDate = plusDays(gridStart, index.toLong())
      val dow = dayOfWeekIndex(cellDate)
      val events = eventsByDate[cellDate.toIsoString()].orEmpty()
      DayCellInfo(
        date = cellDate,
        isCurrentMonth = cellDate.year == year && cellDate.month == month,
        isToday = cellDate == todayDate,
        isSunday = dow == 0,
        hijri = getHijriDateInfo(cellDate),
        javanese = getJavaneseDateInfo(cellDate),
        events = events,
      )
    }
  }

  fun calculateDifference(
    startDate: NusantaraDate,
    endDate: NusantaraDate,
  ): DateDifferenceResult {
    val orderedStart = if (startDate <= endDate) startDate else endDate
    val orderedEnd = if (startDate <= endDate) endDate else startDate

    val totalDays = daysBetween(orderedStart, orderedEnd)
    val weeks = totalDays / 7L
    val remainingDaysAfterWeeks = totalDays % 7L

    // Calendar-accurate Years + Months + Days
    var years = orderedEnd.year - orderedStart.year
    var months = orderedEnd.month - orderedStart.month
    var days = orderedEnd.day - orderedStart.day

    if (days < 0) {
      months -= 1
      val prevMonth = if (orderedEnd.month == 1) 12 else orderedEnd.month - 1
      val prevMonthYear = if (orderedEnd.month == 1) orderedEnd.year - 1 else orderedEnd.year
      days += daysInMonth(prevMonthYear, prevMonth)
    }
    if (months < 0) {
      years -= 1
      months += 12
    }

    // Exact workdays & weekends count in O(1)
    val fullWeeks = totalDays / 7L
    var workDays = fullWeeks * 5L
    var weekendDays = fullWeeks * 2L
    val extraDays = (totalDays % 7L).toInt()
    val startDow = dayOfWeekIndex(orderedStart)
    for (i in 0 until extraDays) {
      val dow = (startDow + i) % 7
      if (dow == 0 || dow == 6) {
        weekendDays++
      } else {
        workDays++
      }
    }

    return DateDifferenceResult(
      totalDays = totalDays,
      weeks = weeks,
      remainingDaysAfterWeeks = remainingDaysAfterWeeks,
      years = years,
      months = months,
      days = days,
      workDays = workDays,
      weekendDays = weekendDays,
    )
  }

  fun calculateOffset(
    baseDate: NusantaraDate,
    amount: Int,
    unit: DateOffsetUnit,
    isAdd: Boolean,
    todayDate: NusantaraDate = today(),
  ): DateOffsetResult {
    val signedAmount = if (isAdd) abs(amount) else -abs(amount)
    val targetDate =
      when (unit) {
        DateOffsetUnit.DAYS -> plusDays(baseDate, signedAmount.toLong())
        DateOffsetUnit.WEEKS -> plusDays(baseDate, signedAmount.toLong() * 7L)
        DateOffsetUnit.MONTHS -> plusMonths(baseDate, signedAmount)
      }

    return DateOffsetResult(
      targetDate = targetDate,
      hijri = getHijriDateInfo(targetDate),
      javanese = getJavaneseDateInfo(targetDate),
      formattedMasehi = formatMasehiFull(targetDate),
      daysFromToday = daysBetween(todayDate, targetDate),
    )
  }
}
