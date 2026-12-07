package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.HolidayRepository
import com.example.data.PersonalEventStore
import com.example.data.ThemeMode
import com.example.model.CalendarEvent
import com.example.model.DateDifferenceResult
import com.example.model.DateOffsetResult
import com.example.model.DateOffsetUnit
import com.example.model.DayCellInfo
import com.example.model.EventCategory
import com.example.model.HijriDateInfo
import com.example.model.JavaneseDateInfo
import com.example.model.NusantaraDate
import com.example.model.PresetEstimateItem
import com.example.util.NusantaraCalendarEngine
import com.example.widget.NusantaraWidgetProvider
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab {
  CALENDAR,
  AGENDA,
  CALCULATOR,
}

enum class CalculatorMode(val label: String) {
  DIFFERENCE("Selisih"),
  OFFSET("Hitung"),
  ESTIMATES("Estimasi"),
}

enum class AgendaFilter(val label: String) {
  ALL("Semua"),
  HOLIDAYS("Libur & Cuti"),
  INTERNATIONAL("Hari Besar"),
  PERSONAL("Catatan Saya"),
}

data class SelectedDayDetails(
  val date: NusantaraDate,
  val formattedMasehi: String,
  val hijri: HijriDateInfo,
  val javanese: JavaneseDateInfo,
  val events: List<CalendarEvent>,
  val isToday: Boolean,
  val isSunday: Boolean,
)

data class KalenderUiState(
  val activeTab: AppTab = AppTab.CALENDAR,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val today: NusantaraDate,
  val displayedYear: Int,
  val displayedMonth: Int,
  val selectedDate: NusantaraDate,
  val hijriRangeLabel: String,
  val monthGrid: List<DayCellInfo>,
  val selectedDayDetails: SelectedDayDetails,
  val personalEvents: List<CalendarEvent> = emptyList(),
  val agendaYear: Int,
  val agendaFilter: AgendaFilter = AgendaFilter.ALL,
  val filteredAgendaEvents: List<CalendarEvent> = emptyList(),
  // Calculator state
  val calculatorMode: CalculatorMode = CalculatorMode.DIFFERENCE,
  val diffStartDate: NusantaraDate,
  val diffEndDate: NusantaraDate,
  val diffResult: DateDifferenceResult,
  val offsetBaseDate: NusantaraDate,
  val offsetAmountText: String = "40",
  val offsetUnit: DateOffsetUnit = DateOffsetUnit.DAYS,
  val offsetIsAdd: Boolean = true,
  val offsetResult: DateOffsetResult,
  val presetBaseDate: NusantaraDate,
  val presetItems: List<PresetEstimateItem> = emptyList(),
)

class KalenderViewModel(application: Application) : AndroidViewModel(application) {

  private val store = PersonalEventStore(application.applicationContext)
  private val builtInEvents = HolidayRepository.getBuiltInEvents()

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<KalenderUiState> = _uiState.asStateFlow()

  private fun createInitialState(): KalenderUiState {
    val today = NusantaraCalendarEngine.today()
    val personal = store.loadPersonalEvents()
    val themeMode = store.loadThemeMode()
    val eventsMap = buildEventsMap(personal)
    val initialOffsetEnd = NusantaraCalendarEngine.plusDays(today, 30)

    return rebuildDerivedState(
      KalenderUiState(
        themeMode = themeMode,
        today = today,
        displayedYear = today.year,
        displayedMonth = today.month,
        selectedDate = today,
        hijriRangeLabel = NusantaraCalendarEngine.getHijriRangeLabel(today.year, today.month),
        monthGrid = emptyList(),
        selectedDayDetails = buildSelectedDayDetails(today, eventsMap, today),
        personalEvents = personal,
        agendaYear = today.year,
        diffStartDate = today,
        diffEndDate = initialOffsetEnd,
        diffResult = NusantaraCalendarEngine.calculateDifference(today, initialOffsetEnd),
        offsetBaseDate = today,
        offsetAmountText = "40",
        offsetUnit = DateOffsetUnit.DAYS,
        offsetIsAdd = true,
        offsetResult =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = today,
            amount = 40,
            unit = DateOffsetUnit.DAYS,
            isAdd = true,
            todayDate = today,
          ),
        presetBaseDate = today,
        presetItems = buildPresetItems(today, today),
      )
    )
  }

  private fun buildEventsMap(personalEvents: List<CalendarEvent>): Map<String, List<CalendarEvent>> {
    return (builtInEvents + personalEvents).groupBy { it.date.toIsoString() }
  }

  private fun buildSelectedDayDetails(
    date: NusantaraDate,
    eventsMap: Map<String, List<CalendarEvent>>,
    today: NusantaraDate,
  ): SelectedDayDetails {
    return SelectedDayDetails(
      date = date,
      formattedMasehi = NusantaraCalendarEngine.formatMasehiFull(date),
      hijri = NusantaraCalendarEngine.getHijriDateInfo(date),
      javanese = NusantaraCalendarEngine.getJavaneseDateInfo(date),
      events = eventsMap[date.toIsoString()].orEmpty(),
      isToday = date == today,
      isSunday = NusantaraCalendarEngine.dayOfWeekIndex(date) == 0,
    )
  }

  private fun buildPresetItems(
    baseDate: NusantaraDate,
    today: NusantaraDate,
  ): List<PresetEstimateItem> {
    val definitions =
      listOf(
        Triple(7, "7 Hari (Selamatan / 1 Minggu)", "Jatuh tempo mingguan atau tahlilan 7 hari"),
        Triple(30, "30 Hari (1 Bulan Penuh)", "Estimasi siklus bulanan / tagihan"),
        Triple(40, "40 Hari", "Peringatan 40 hari / masa nifas"),
        Triple(100, "100 Hari", "Peringatan 100 hari / target kuartal"),
        Triple(280, "280 Hari (Estimasi HPL)", "Perkiraan Hari Lahir (40 minggu dari HPHT)"),
        Triple(365, "365 Hari (1 Tahun)", "Evaluasi atau peringatan tahunan"),
        Triple(1000, "1000 Hari", "Peringatan 1000 hari / rencana jangka panjang"),
      )
    return definitions.map { (days, title, subtitle) ->
      PresetEstimateItem(
        label = title,
        subtitle = subtitle,
        offsetDays = days,
        result =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = baseDate,
            amount = days,
            unit = DateOffsetUnit.DAYS,
            isAdd = true,
            todayDate = today,
          ),
      )
    }
  }

  private fun rebuildDerivedState(state: KalenderUiState): KalenderUiState {
    val eventsMap = buildEventsMap(state.personalEvents)
    val grid =
      NusantaraCalendarEngine.buildMonthGrid(
        year = state.displayedYear,
        month = state.displayedMonth,
        eventsByDate = eventsMap,
        todayDate = state.today,
      )
    val details = buildSelectedDayDetails(state.selectedDate, eventsMap, state.today)
    val hijriRange =
      NusantaraCalendarEngine.getHijriRangeLabel(state.displayedYear, state.displayedMonth)
    val allEvents = (builtInEvents + state.personalEvents).sortedBy { it.date }
    val filteredAgenda =
      allEvents.filter { event ->
        val matchesYear =
          event.date.year == state.agendaYear || event.category == EventCategory.PERSONAL
        val matchesFilter =
          when (state.agendaFilter) {
            AgendaFilter.ALL -> true
            AgendaFilter.HOLIDAYS ->
              event.category == EventCategory.NATIONAL_HOLIDAY ||
                event.category == EventCategory.JOINT_LEAVE
            AgendaFilter.INTERNATIONAL -> event.category == EventCategory.INTERNATIONAL
            AgendaFilter.PERSONAL -> event.category == EventCategory.PERSONAL
          }
        matchesYear && matchesFilter
      }

    return state.copy(
      hijriRangeLabel = hijriRange,
      monthGrid = grid,
      selectedDayDetails = details,
      filteredAgendaEvents = filteredAgenda,
    )
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun cycleThemeMode() {
    _uiState.update { state ->
      val next =
        when (state.themeMode) {
          ThemeMode.SYSTEM -> ThemeMode.LIGHT
          ThemeMode.LIGHT -> ThemeMode.DARK
          ThemeMode.DARK -> ThemeMode.SYSTEM
        }
      store.saveThemeMode(next)
      state.copy(themeMode = next)
    }
  }

  fun selectDate(date: NusantaraDate) {
    _uiState.update { state ->
      val updated =
        state.copy(
          displayedYear = date.year,
          displayedMonth = date.month,
          selectedDate = date,
        )
      rebuildDerivedState(updated)
    }
  }

  fun previousMonth() {
    _uiState.update { state ->
      val (newYear, newMonth) =
        if (state.displayedMonth == 1) state.displayedYear - 1 to 12
        else state.displayedYear to state.displayedMonth - 1
      val clampedDay =
        minOf(state.selectedDate.day, NusantaraCalendarEngine.daysInMonth(newYear, newMonth))
      rebuildDerivedState(
        state.copy(
          displayedYear = newYear,
          displayedMonth = newMonth,
          selectedDate = NusantaraDate(newYear, newMonth, clampedDay),
        )
      )
    }
  }

  fun nextMonth() {
    _uiState.update { state ->
      val (newYear, newMonth) =
        if (state.displayedMonth == 12) state.displayedYear + 1 to 1
        else state.displayedYear to state.displayedMonth + 1
      val clampedDay =
        minOf(state.selectedDate.day, NusantaraCalendarEngine.daysInMonth(newYear, newMonth))
      rebuildDerivedState(
        state.copy(
          displayedYear = newYear,
          displayedMonth = newMonth,
          selectedDate = NusantaraDate(newYear, newMonth, clampedDay),
        )
      )
    }
  }

  fun jumpToYearMonth(year: Int, month: Int) {
    _uiState.update { state ->
      val clampedDay =
        minOf(state.selectedDate.day, NusantaraCalendarEngine.daysInMonth(year, month))
      rebuildDerivedState(
        state.copy(
          displayedYear = year,
          displayedMonth = month,
          selectedDate = NusantaraDate(year, month, clampedDay),
        )
      )
    }
  }

  fun jumpToToday() {
    _uiState.update { state ->
      val today = NusantaraCalendarEngine.today()
      rebuildDerivedState(
        state.copy(
          today = today,
          displayedYear = today.year,
          displayedMonth = today.month,
          selectedDate = today,
        )
      )
    }
  }

  fun openDateInCalendar(date: NusantaraDate) {
    _uiState.update { state ->
      rebuildDerivedState(
        state.copy(
          activeTab = AppTab.CALENDAR,
          displayedYear = date.year,
          displayedMonth = date.month,
          selectedDate = date,
        )
      )
    }
  }

  fun addPersonalNote(date: NusantaraDate, title: String, description: String) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return
    val newEvent =
      CalendarEvent(
        id = "note_${UUID.randomUUID()}",
        date = date,
        title = cleanTitle,
        description = description.trim(),
        category = EventCategory.PERSONAL,
      )
    _uiState.update { state ->
      val updatedList = state.personalEvents + newEvent
      store.savePersonalEvents(updatedList)
      rebuildDerivedState(state.copy(personalEvents = updatedList))
    }
    NusantaraWidgetProvider.notifyWidgetDataChanged(getApplication())
  }

  fun deletePersonalNote(eventId: String) {
    _uiState.update { state ->
      val updatedList = state.personalEvents.filterNot { it.id == eventId }
      store.savePersonalEvents(updatedList)
      rebuildDerivedState(state.copy(personalEvents = updatedList))
    }
    NusantaraWidgetProvider.notifyWidgetDataChanged(getApplication())
  }

  fun setAgendaYear(year: Int) {
    _uiState.update { state -> rebuildDerivedState(state.copy(agendaYear = year)) }
  }

  fun setAgendaFilter(filter: AgendaFilter) {
    _uiState.update { state -> rebuildDerivedState(state.copy(agendaFilter = filter)) }
  }

  // ===================== Calculator Actions =====================

  fun setCalculatorMode(mode: CalculatorMode) {
    _uiState.update { it.copy(calculatorMode = mode) }
  }

  fun setDiffStartDate(date: NusantaraDate) {
    _uiState.update { state ->
      state.copy(
        diffStartDate = date,
        diffResult = NusantaraCalendarEngine.calculateDifference(date, state.diffEndDate),
      )
    }
  }

  fun setDiffEndDate(date: NusantaraDate) {
    _uiState.update { state ->
      state.copy(
        diffEndDate = date,
        diffResult = NusantaraCalendarEngine.calculateDifference(state.diffStartDate, date),
      )
    }
  }

  fun swapDiffDates() {
    _uiState.update { state ->
      val newStart = state.diffEndDate
      val newEnd = state.diffStartDate
      state.copy(
        diffStartDate = newStart,
        diffEndDate = newEnd,
        diffResult = NusantaraCalendarEngine.calculateDifference(newStart, newEnd),
      )
    }
  }

  fun setOffsetBaseDate(date: NusantaraDate) {
    _uiState.update { state ->
      val amount = state.offsetAmountText.toIntOrNull() ?: 0
      state.copy(
        offsetBaseDate = date,
        offsetResult =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = date,
            amount = amount,
            unit = state.offsetUnit,
            isAdd = state.offsetIsAdd,
            todayDate = state.today,
          ),
      )
    }
  }

  fun setOffsetAmountText(rawText: String) {
    val digitsOnly = rawText.filter { it.isDigit() }.take(5)
    val amount = digitsOnly.toIntOrNull() ?: 0
    _uiState.update { state ->
      state.copy(
        offsetAmountText = digitsOnly,
        offsetResult =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = state.offsetBaseDate,
            amount = amount,
            unit = state.offsetUnit,
            isAdd = state.offsetIsAdd,
            todayDate = state.today,
          ),
      )
    }
  }

  fun setOffsetUnit(unit: DateOffsetUnit) {
    _uiState.update { state ->
      val amount = state.offsetAmountText.toIntOrNull() ?: 0
      state.copy(
        offsetUnit = unit,
        offsetResult =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = state.offsetBaseDate,
            amount = amount,
            unit = unit,
            isAdd = state.offsetIsAdd,
            todayDate = state.today,
          ),
      )
    }
  }

  fun setOffsetIsAdd(isAdd: Boolean) {
    _uiState.update { state ->
      val amount = state.offsetAmountText.toIntOrNull() ?: 0
      state.copy(
        offsetIsAdd = isAdd,
        offsetResult =
          NusantaraCalendarEngine.calculateOffset(
            baseDate = state.offsetBaseDate,
            amount = amount,
            unit = state.offsetUnit,
            isAdd = isAdd,
            todayDate = state.today,
          ),
      )
    }
  }

  fun setPresetBaseDate(date: NusantaraDate) {
    _uiState.update { state ->
      state.copy(
        presetBaseDate = date,
        presetItems = buildPresetItems(date, state.today),
      )
    }
  }
}
