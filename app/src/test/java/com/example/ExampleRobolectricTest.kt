package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PersonalEventStore
import com.example.model.DateOffsetUnit
import com.example.model.NusantaraDate
import com.example.util.NusantaraCalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kalender Nusantara", appName)
  }

  @Test
  fun `verify historical Indonesian independence weton and neptu`() {
    val independence = NusantaraDate(1945, 8, 17)
    val jav = NusantaraCalendarEngine.getJavaneseDateInfo(independence)
    assertEquals("Jumat", jav.dayName)
    assertEquals("Legi", jav.pasaran)
    assertEquals("Jumat Legi", jav.weton)
    assertEquals(11, jav.totalNeptu) // Jumat(6) + Legi(5)
    assertEquals("Manahil", jav.wuku)
  }

  @Test
  fun `verify galungan wuku and weton cycle`() {
    val galungan2024 = NusantaraDate(2024, 9, 25)
    val jav = NusantaraCalendarEngine.getJavaneseDateInfo(galungan2024)
    assertEquals("Rabu Kliwon", jav.weton)
    assertEquals("Galungan", jav.wuku)
  }

  @Test
  fun `verify hijri conversion produces valid islamic date`() {
    val date = NusantaraDate(2026, 3, 21)
    val hijri = NusantaraCalendarEngine.getHijriDateInfo(date)
    assertTrue(hijri.year in 1446..1448)
    assertTrue(hijri.month in 1..12)
    assertTrue(hijri.day in 1..30)
  }

  @Test
  fun `verify date difference and offset calculations`() {
    val start = NusantaraDate(2026, 1, 1)
    val end = NusantaraDate(2026, 1, 31)
    val diff = NusantaraCalendarEngine.calculateDifference(start, end)
    assertEquals(30L, diff.totalDays)
    assertEquals(4L, diff.weeks)
    assertEquals(2L, diff.remainingDaysAfterWeeks)

    val plus40 =
      NusantaraCalendarEngine.calculateOffset(
        baseDate = start,
        amount = 40,
        unit = DateOffsetUnit.DAYS,
        isAdd = true,
        todayDate = start,
      )
    assertEquals(NusantaraDate(2026, 2, 10), plus40.targetDate)
    assertEquals(40L, plus40.daysFromToday)
  }

  @Test
  fun `verify personal event store roundtrip`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = PersonalEventStore(context)
    val event =
      com.example.model.CalendarEvent(
        id = "test_1",
        date = NusantaraDate(2026, 12, 7),
        title = "Rapat Tim",
        description = "Evaluasi bulanan",
        category = com.example.model.EventCategory.PERSONAL,
      )
    store.savePersonalEvents(listOf(event))
    val loaded = store.loadPersonalEvents()
    assertEquals(1, loaded.size)
    assertEquals("Rapat Tim", loaded.first().title)
    assertEquals(NusantaraDate(2026, 12, 7), loaded.first().date)
  }
}
