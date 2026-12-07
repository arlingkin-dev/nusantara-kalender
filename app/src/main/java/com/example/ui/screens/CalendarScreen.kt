package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ThemeMode
import com.example.model.CalendarEvent
import com.example.model.DayCellInfo
import com.example.model.EventCategory
import com.example.model.NusantaraDate
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.MonthYearPickerDialog
import com.example.ui.theme.LocalNusantaraColors
import com.example.util.NusantaraCalendarEngine
import com.example.viewmodel.KalenderUiState
import com.example.viewmodel.SelectedDayDetails

@Composable
fun CalendarScreen(
  uiState: KalenderUiState,
  onSelectDate: (NusantaraDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToYearMonth: (Int, Int) -> Unit,
  onJumpToToday: () -> Unit,
  onCycleThemeMode: () -> Unit,
  onAddPersonalNote: (NusantaraDate, String, String) -> Unit,
  onDeletePersonalNote: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMonthYearPicker by remember { mutableStateOf(false) }
  var showAddNoteDialog by remember { mutableStateOf(false) }
  var showWukuInfoDialog by remember { mutableStateOf(false) }

  if (showMonthYearPicker) {
    MonthYearPickerDialog(
      currentYear = uiState.displayedYear,
      currentMonth = uiState.displayedMonth,
      onDismiss = { showMonthYearPicker = false },
      onConfirm = { y, m ->
        onJumpToYearMonth(y, m)
        showMonthYearPicker = false
      },
    )
  }

  if (showAddNoteDialog) {
    AddNoteDialog(
      date = uiState.selectedDate,
      onDismiss = { showAddNoteDialog = false },
      onSave = { title, desc ->
        onAddPersonalNote(uiState.selectedDate, title, desc)
        showAddNoteDialog = false
      },
    )
  }

  if (showWukuInfoDialog) {
    val jav = uiState.selectedDayDetails.javanese
    AlertDialog(
      onDismissRequest = { showWukuInfoDialog = false },
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = "Info Weton & Wuku ${jav.wuku}",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text =
              "Pawukon adalah siklus 30 Wuku (masing-masing 7 hari, total 210 hari) dalam penanggalan tradisional Jawa & Bali.",
            style = MaterialTheme.typography.bodyMedium,
          )
          HorizontalDivider(color = LocalNusantaraColors.current.subtleDivider)
          Text(
            text = "Weton: ${jav.weton}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "Wuku saat ini: ${jav.wuku}",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text =
              "Neptu: ${jav.totalNeptu} (${jav.dayName} ${jav.dayNeptu} + ${jav.pasaran} ${jav.pasaranNeptu})",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showWukuInfoDialog = false }) { Text("Tutup") }
      },
    )
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideLayout = maxWidth >= 720.dp

    if (isWideLayout) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(modifier = Modifier.weight(1.15f).fillMaxHeight()) {
          CalendarHeaderBar(
            displayedYear = uiState.displayedYear,
            displayedMonth = uiState.displayedMonth,
            hijriRangeLabel = uiState.hijriRangeLabel,
            themeMode = uiState.themeMode,
            isViewingToday =
              uiState.displayedYear == uiState.today.year &&
                uiState.displayedMonth == uiState.today.month &&
                uiState.selectedDate == uiState.today,
            onOpenMonthPicker = { showMonthYearPicker = true },
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
            onJumpToToday = onJumpToToday,
            onCycleThemeMode = onCycleThemeMode,
          )
          Spacer(modifier = Modifier.height(8.dp))
          CalendarGridCard(
            displayedYear = uiState.displayedYear,
            displayedMonth = uiState.displayedMonth,
            cells = uiState.monthGrid,
            selectedDate = uiState.selectedDate,
            onSelectDate = onSelectDate,
            onPreviousMonth = onPreviousMonth,
            onNextMonth = onNextMonth,
          )
        }

        Column(
          modifier =
            Modifier.weight(0.85f).fillMaxHeight().verticalScroll(rememberScrollState()),
        ) {
          DayDetailPanel(
            details = uiState.selectedDayDetails,
            onAddNoteClick = { showAddNoteDialog = true },
            onDeletePersonalNote = onDeletePersonalNote,
            onWukuClick = { showWukuInfoDialog = true },
          )
          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
      ) {
        CalendarHeaderBar(
          displayedYear = uiState.displayedYear,
          displayedMonth = uiState.displayedMonth,
          hijriRangeLabel = uiState.hijriRangeLabel,
          themeMode = uiState.themeMode,
          isViewingToday =
            uiState.displayedYear == uiState.today.year &&
              uiState.displayedMonth == uiState.today.month &&
              uiState.selectedDate == uiState.today,
          onOpenMonthPicker = { showMonthYearPicker = true },
          onPreviousMonth = onPreviousMonth,
          onNextMonth = onNextMonth,
          onJumpToToday = onJumpToToday,
          onCycleThemeMode = onCycleThemeMode,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CalendarGridCard(
          displayedYear = uiState.displayedYear,
          displayedMonth = uiState.displayedMonth,
          cells = uiState.monthGrid,
          selectedDate = uiState.selectedDate,
          onSelectDate = onSelectDate,
          onPreviousMonth = onPreviousMonth,
          onNextMonth = onNextMonth,
        )
        Spacer(modifier = Modifier.height(12.dp))
        DayDetailPanel(
          details = uiState.selectedDayDetails,
          onAddNoteClick = { showAddNoteDialog = true },
          onDeletePersonalNote = onDeletePersonalNote,
          onWukuClick = { showWukuInfoDialog = true },
        )
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun CalendarHeaderBar(
  displayedYear: Int,
  displayedMonth: Int,
  hijriRangeLabel: String,
  themeMode: ThemeMode,
  isViewingToday: Boolean,
  onOpenMonthPicker: () -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToToday: () -> Unit,
  onCycleThemeMode: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(14.dp))
          .clickable(onClick = onOpenMonthPicker)
          .padding(horizontal = 6.dp, vertical = 4.dp)
          .testTag("month_year_header_button"),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "${NusantaraCalendarEngine.monthName(displayedMonth)} $displayedYear",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Default.KeyboardArrowDown,
          contentDescription = "Pilih Bulan dan Tahun",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = hijriRangeLabel,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (!isViewingToday) {
        Surface(
          onClick = onJumpToToday,
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.padding(end = 4.dp).testTag("today_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Today,
              contentDescription = "Lompat ke Hari Ini",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Hari Ini",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      IconButton(
        onClick = onPreviousMonth,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("prev_month_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
          contentDescription = "Bulan Sebelumnya",
        )
      }

      IconButton(
        onClick = onNextMonth,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("next_month_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = "Bulan Berikutnya",
        )
      }

      IconButton(
        onClick = onCycleThemeMode,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_button"),
      ) {
        val icon =
          when (themeMode) {
            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
            ThemeMode.LIGHT -> Icons.Default.LightMode
            ThemeMode.DARK -> Icons.Default.DarkMode
          }
        Icon(
          imageVector = icon,
          contentDescription = "Ubah Tema (${themeMode.label})",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun CalendarGridCard(
  displayedYear: Int,
  displayedMonth: Int,
  cells: List<DayCellInfo>,
  selectedDate: NusantaraDate,
  onSelectDate: (NusantaraDate) -> Unit,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
) {
  val semanticColors = LocalNusantaraColors.current
  val weekDays = remember { listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab") }
  var dragAccumulator by remember { mutableFloatStateOf(0f) }

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier =
      Modifier.fillMaxWidth().pointerInput(displayedYear, displayedMonth) {
        detectHorizontalDragGestures(
          onDragStart = { dragAccumulator = 0f },
          onHorizontalDrag = { _, dragAmount -> dragAccumulator += dragAmount },
          onDragEnd = {
            if (dragAccumulator > 90f) {
              onPreviousMonth()
            } else if (dragAccumulator < -90f) {
              onNextMonth()
            }
            dragAccumulator = 0f
          },
        )
      },
  ) {
    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
      // Weekday strip
      Row(modifier = Modifier.fillMaxWidth()) {
        weekDays.forEachIndexed { idx, label ->
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color =
              if (idx == 0) semanticColors.holidayRed
              else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      AnimatedContent(
        targetState = Pair(displayedYear, displayedMonth),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "calendar_month_grid_transition",
      ) { _ ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          val rows = cells.chunked(7)
          rows.forEach { week ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              week.forEach { cell ->
                CalendarDayCell(
                  cell = cell,
                  isSelected = cell.date == selectedDate,
                  onClick = { onSelectDate(cell.date) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      CalendarLegendRow()
    }
  }
}

@Composable
private fun CalendarDayCell(
  cell: DayCellInfo,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semanticColors = LocalNusantaraColors.current
  val contentAlpha = if (cell.isCurrentMonth) 1f else 0.34f
  val isRedDay = cell.isSunday || cell.isHoliday

  val cellBackground =
    when {
      isSelected -> MaterialTheme.colorScheme.primary
      cell.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
      else -> Color.Transparent
    }

  val masehiColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary
      isRedDay -> semanticColors.holidayRed.copy(alpha = contentAlpha)
      else -> MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
    }

  val secondaryTextColor =
    when {
      isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
      isRedDay && cell.isCurrentMonth -> semanticColors.holidayRed.copy(alpha = 0.78f)
      else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
    }

  val borderModifier =
    if (cell.isToday && !isSelected) {
      Modifier.border(
        width = 1.2.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
        shape = RoundedCornerShape(14.dp),
      )
    } else {
      Modifier
    }

  Box(
    modifier =
      modifier
        .height(58.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(cellBackground)
        .then(borderModifier)
        .clickable(onClick = onClick)
        .padding(horizontal = 2.dp, vertical = 3.dp)
        .testTag("day_cell_${cell.date.toIsoString()}"),
  ) {
    // 1. Tanggal Hijriah di sudut kanan atas
    val hijriLabel =
      if (cell.hijri.day == 1) "1 ${cell.hijri.monthName.take(3)}" else "${cell.hijri.day}"
    Text(
      text = hijriLabel,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
      color = secondaryTextColor,
      maxLines = 1,
      modifier = Modifier.align(Alignment.TopEnd).padding(end = 2.dp),
    )

    // 2. Angka Tanggal Masehi (utama)
    Text(
      text = cell.date.day.toString(),
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
      fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.SemiBold,
      color = masehiColor,
      modifier = Modifier.align(Alignment.Center).padding(bottom = 6.dp),
    )

    // 3. Pasaran Jawa + titik indikator event di bagian bawah
    Column(
      modifier = Modifier.align(Alignment.BottomCenter),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = cell.javanese.pasaran,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 10.sp),
        color = secondaryTextColor,
        maxLines = 1,
        overflow = TextOverflow.Clip,
      )

      if (cell.events.isNotEmpty()) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(top = 1.dp),
        ) {
          val distinctDots =
            cell.events
              .map { it.category }
              .distinct()
              .take(3)
              .map { category ->
                when {
                  isSelected -> MaterialTheme.colorScheme.onPrimary
                  category == EventCategory.NATIONAL_HOLIDAY -> semanticColors.holidayRed
                  category == EventCategory.JOINT_LEAVE -> semanticColors.jointLeaveAmber
                  category == EventCategory.INTERNATIONAL -> semanticColors.internationalTeal
                  else -> semanticColors.personalBlue
                }
              }
          distinctDots.forEach { dotColor ->
            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(dotColor))
          }
        }
      } else {
        Spacer(modifier = Modifier.height(5.dp))
      }
    }
  }
}

@Composable
private fun CalendarLegendRow() {
  val semanticColors = LocalNusantaraColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LegendDotItem(color = semanticColors.holidayRed, label = "Libur")
    LegendDotItem(color = semanticColors.jointLeaveAmber, label = "Cuti")
    LegendDotItem(color = semanticColors.internationalTeal, label = "Hari Besar")
    LegendDotItem(color = semanticColors.personalBlue, label = "Catatan")
  }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DayDetailPanel(
  details: SelectedDayDetails,
  onAddNoteClick: () -> Unit,
  onDeletePersonalNote: (String) -> Unit,
  onWukuClick: () -> Unit,
) {
  val semanticColors = LocalNusantaraColors.current

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      // Masehi & Today badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = details.formattedMasehi,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color =
                if (details.isSunday || details.events.any { it.isRedDay }) {
                  semanticColors.holidayRed
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.NightsStay,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = details.hijri.formattedFull(),
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (details.isToday) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "HARI INI",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Weton, Wuku & Neptu strip
      Surface(
        onClick = onWukuClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth().testTag("wuku_info_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = semanticColors.javaneseGold,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Weton ${details.javanese.weton}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text =
                "Wuku ${details.javanese.wuku}  •  Neptu ${details.javanese.totalNeptu} (${details.javanese.dayNeptu}+${details.javanese.pasaranNeptu})",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info Wuku",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      HorizontalDivider(color = semanticColors.subtleDivider)

      // Events header + Add Note button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Default.EventNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Agenda & Hari Penting",
            style = MaterialTheme.typography.titleSmall,
          )
        }

        Button(
          onClick = onAddNoteClick,
          shape = RoundedCornerShape(16.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.primary,
            ),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
          modifier = Modifier.testTag("add_note_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Catatan",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      if (details.events.isEmpty()) {
        Text(
          text = "Tidak ada hari libur atau catatan pada tanggal ini.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 4.dp),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          details.events.forEach { event ->
            EventItemRow(
              event = event,
              onDelete =
                if (event.category == EventCategory.PERSONAL) {
                  { onDeletePersonalNote(event.id) }
                } else null,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EventItemRow(
  event: CalendarEvent,
  onDelete: (() -> Unit)?,
) {
  val semanticColors = LocalNusantaraColors.current
  val (accentColor, containerColor) =
    when (event.category) {
      EventCategory.NATIONAL_HOLIDAY ->
        semanticColors.holidayRed to semanticColors.holidayContainer
      EventCategory.JOINT_LEAVE ->
        semanticColors.jointLeaveAmber to semanticColors.jointLeaveContainer
      EventCategory.INTERNATIONAL ->
        semanticColors.internationalTeal to semanticColors.internationalContainer
      EventCategory.PERSONAL ->
        semanticColors.personalBlue to semanticColors.personalContainer
    }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor.copy(alpha = 0.65f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.width(4.dp).height(34.dp).clip(RoundedCornerShape(4.dp)).background(accentColor)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.category.label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
        Text(
          text = event.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (event.description.isNotBlank()) {
          Text(
            text = event.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_note_${event.id}"),
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Hapus Catatan",
            tint = semanticColors.holidayRed,
          )
        }
      }
    }
  }
}
