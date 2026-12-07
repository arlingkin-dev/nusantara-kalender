package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DateOffsetUnit
import com.example.model.NusantaraDate
import com.example.model.PresetEstimateItem
import com.example.ui.components.NusantaraDatePickerDialog
import com.example.ui.theme.LocalNusantaraColors
import com.example.util.NusantaraCalendarEngine
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.KalenderUiState
import kotlin.math.abs

private enum class ActiveDatePickerTarget {
  DIFF_START,
  DIFF_END,
  OFFSET_BASE,
  PRESET_BASE,
}

@Composable
fun CalculatorScreen(
  uiState: KalenderUiState,
  onSelectMode: (CalculatorMode) -> Unit,
  onSetDiffStartDate: (NusantaraDate) -> Unit,
  onSetDiffEndDate: (NusantaraDate) -> Unit,
  onSwapDiffDates: () -> Unit,
  onSetOffsetBaseDate: (NusantaraDate) -> Unit,
  onSetOffsetAmountText: (String) -> Unit,
  onSetOffsetUnit: (DateOffsetUnit) -> Unit,
  onSetOffsetIsAdd: (Boolean) -> Unit,
  onSetPresetBaseDate: (NusantaraDate) -> Unit,
  onOpenDateInCalendar: (NusantaraDate) -> Unit,
  onSaveResultAsNote: (NusantaraDate, String, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickerTarget by remember { mutableStateOf<ActiveDatePickerTarget?>(null) }

  pickerTarget?.let { target ->
    val initialDate =
      when (target) {
        ActiveDatePickerTarget.DIFF_START -> uiState.diffStartDate
        ActiveDatePickerTarget.DIFF_END -> uiState.diffEndDate
        ActiveDatePickerTarget.OFFSET_BASE -> uiState.offsetBaseDate
        ActiveDatePickerTarget.PRESET_BASE -> uiState.presetBaseDate
      }
    NusantaraDatePickerDialog(
      initialDate = initialDate,
      onDismiss = { pickerTarget = null },
      onDateSelected = { picked ->
        when (target) {
          ActiveDatePickerTarget.DIFF_START -> onSetDiffStartDate(picked)
          ActiveDatePickerTarget.DIFF_END -> onSetDiffEndDate(picked)
          ActiveDatePickerTarget.OFFSET_BASE -> onSetOffsetBaseDate(picked)
          ActiveDatePickerTarget.PRESET_BASE -> onSetPresetBaseDate(picked)
        }
        pickerTarget = null
      },
    )
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Column {
      Text(
        text = "Kalkulator Tanggal",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Hitung selisih, jatuh tempo, weton & estimasi hari perkiraan",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // MIUI-style segmented mode switcher
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
        CalculatorMode.entries.forEach { mode ->
          val selected = uiState.calculatorMode == mode
          Surface(
            onClick = { onSelectMode(mode) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = if (selected) 1.dp else 0.dp,
            modifier = Modifier.weight(1f).testTag("calc_mode_${mode.name}"),
          ) {
            Text(
              text = mode.label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(vertical = 10.dp),
            )
          }
        }
      }
    }

    when (uiState.calculatorMode) {
      CalculatorMode.DIFFERENCE ->
        DifferenceCalculatorTab(
          uiState = uiState,
          onPickStart = { pickerTarget = ActiveDatePickerTarget.DIFF_START },
          onPickEnd = { pickerTarget = ActiveDatePickerTarget.DIFF_END },
          onSwap = onSwapDiffDates,
        )

      CalculatorMode.OFFSET ->
        OffsetCalculatorTab(
          uiState = uiState,
          onPickBase = { pickerTarget = ActiveDatePickerTarget.OFFSET_BASE },
          onAmountChange = onSetOffsetAmountText,
          onUnitChange = onSetOffsetUnit,
          onIsAddChange = onSetOffsetIsAdd,
          onOpenInCalendar = onOpenDateInCalendar,
          onSaveAsNote = onSaveResultAsNote,
        )

      CalculatorMode.ESTIMATES ->
        PresetEstimatesTab(
          uiState = uiState,
          onPickBase = { pickerTarget = ActiveDatePickerTarget.PRESET_BASE },
          onOpenInCalendar = onOpenDateInCalendar,
          onSaveAsNote = onSaveResultAsNote,
        )
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun DifferenceCalculatorTab(
  uiState: KalenderUiState,
  onPickStart: () -> Unit,
  onPickEnd: () -> Unit,
  onSwap: () -> Unit,
) {
  val result = uiState.diffResult
  val semanticColors = LocalNusantaraColors.current

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      DatePickerFieldRow(
        label = "Tanggal Awal",
        date = uiState.diffStartDate,
        onClick = onPickStart,
        testTag = "diff_start_picker",
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        IconButton(
          onClick = onSwap,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .testTag("swap_diff_dates_button"),
        ) {
          Icon(
            imageVector = Icons.Default.SwapVert,
            contentDescription = "Tukar Tanggal",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      DatePickerFieldRow(
        label = "Tanggal Akhir",
        date = uiState.diffEndDate,
        onClick = onPickEnd,
        testTag = "diff_end_picker",
      )
    }
  }

  // Hero Result Card
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "TOTAL SELISIH WAKTU",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "${result.totalDays} Hari",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.testTag("diff_total_days_text"),
      )
      Text(
        text = "${result.years} Tahun • ${result.months} Bulan • ${result.days} Hari",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
      )
    }
  }

  // Detailed Breakdown Grid
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    StatMiniCard(
      title = "Minggu + Hari",
      value = "${result.weeks} Mgg ${result.remainingDaysAfterWeeks} Hr",
      modifier = Modifier.weight(1f),
    )
    StatMiniCard(
      title = "Hari Kerja",
      value = "${result.workDays} Hari",
      modifier = Modifier.weight(1f),
    )
    StatMiniCard(
      title = "Akhir Pekan",
      value = "${result.weekendDays} Hari",
      accentColor = semanticColors.holidayRed,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun OffsetCalculatorTab(
  uiState: KalenderUiState,
  onPickBase: () -> Unit,
  onAmountChange: (String) -> Unit,
  onUnitChange: (DateOffsetUnit) -> Unit,
  onIsAddChange: (Boolean) -> Unit,
  onOpenInCalendar: (NusantaraDate) -> Unit,
  onSaveAsNote: (NusantaraDate, String, String) -> Unit,
) {
  val result = uiState.offsetResult
  val semanticColors = LocalNusantaraColors.current

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      DatePickerFieldRow(
        label = "Tanggal Mulai",
        date = uiState.offsetBaseDate,
        onClick = onPickBase,
        testTag = "offset_base_picker",
      )

      // Add (+) or Subtract (-)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          onClick = { onIsAddChange(true) },
          shape = RoundedCornerShape(14.dp),
          color =
            if (uiState.offsetIsAdd) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.weight(1f).testTag("offset_add_button"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = null,
              tint =
                if (uiState.offsetIsAdd) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Maju (+)",
              style = MaterialTheme.typography.labelLarge,
              color =
                if (uiState.offsetIsAdd) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          onClick = { onIsAddChange(false) },
          shape = RoundedCornerShape(14.dp),
          color =
            if (!uiState.offsetIsAdd) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.weight(1f).testTag("offset_sub_button"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Default.Remove,
              contentDescription = null,
              tint =
                if (!uiState.offsetIsAdd) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Mundur (-)",
              style = MaterialTheme.typography.labelLarge,
              color =
                if (!uiState.offsetIsAdd) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Numeric input + unit selector
      OutlinedTextField(
        value = uiState.offsetAmountText,
        onValueChange = onAmountChange,
        label = { Text("Jumlah (${uiState.offsetUnit.label})") },
        placeholder = { Text("Masukkan angka, misal 40 atau 100") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("offset_amount_input"),
      )

      // Unit chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DateOffsetUnit.entries.forEach { unit ->
          FilterChip(
            selected = uiState.offsetUnit == unit,
            onClick = { onUnitChange(unit) },
            label = { Text(unit.label) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Quick Nusantara day presets
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(listOf(7, 30, 40, 100, 280, 1000)) { quickVal ->
          Surface(
            onClick = {
              onUnitChange(DateOffsetUnit.DAYS)
              onAmountChange(quickVal.toString())
            },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "$quickVal Hari",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }

  // Output Result Card
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "HASIL PERHITUNGAN",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        CountdownBadge(daysFromToday = result.daysFromToday)
      }

      Text(
        text = result.formattedMasehi,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag("offset_result_date"),
      )

      HorizontalDivider(color = semanticColors.subtleDivider)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "Weton & Pasaran Jawa",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${result.javanese.weton} (Neptu ${result.javanese.totalNeptu})",
            style = MaterialTheme.typography.titleSmall,
            color = semanticColors.javaneseGold,
          )
          Text(
            text = "Wuku ${result.javanese.wuku}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Tanggal Hijriah",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = result.hijri.formattedFull(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { onOpenInCalendar(result.targetDate) },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text("Lihat di Kalender")
        }
        Button(
          onClick = {
            val amountLabel = uiState.offsetAmountText.ifBlank { "0" }
            val dir = if (uiState.offsetIsAdd) "+" else "-"
            onSaveAsNote(
              result.targetDate,
              "Target $dir$amountLabel ${uiState.offsetUnit.label}",
              "Dihitung dari ${NusantaraCalendarEngine.formatMasehiShort(uiState.offsetBaseDate)} (${result.javanese.weton})",
            )
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Default.BookmarkAdd,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Simpan")
        }
      }
    }
  }
}

@Composable
private fun PresetEstimatesTab(
  uiState: KalenderUiState,
  onPickBase: () -> Unit,
  onOpenInCalendar: (NusantaraDate) -> Unit,
  onSaveAsNote: (NusantaraDate, String, String) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      DatePickerFieldRow(
        label = "Tanggal Acuan (HPHT / Mulai)",
        date = uiState.presetBaseDate,
        onClick = onPickBase,
        testTag = "preset_base_picker",
      )
    }
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    uiState.presetItems.forEach { preset ->
      PresetEstimateCard(
        item = preset,
        baseDate = uiState.presetBaseDate,
        onClick = { onOpenInCalendar(preset.result.targetDate) },
        onSaveClick = {
          onSaveAsNote(
            preset.result.targetDate,
            preset.label,
            "Estimasi dari ${NusantaraCalendarEngine.formatMasehiShort(uiState.presetBaseDate)} (${preset.result.javanese.weton})",
          )
        },
      )
    }
  }
}

@Composable
private fun PresetEstimateCard(
  item: PresetEstimateItem,
  baseDate: NusantaraDate,
  onClick: () -> Unit,
  onSaveClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().testTag("preset_card_${item.offsetDays}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = item.label,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        CountdownBadge(daysFromToday = item.result.daysFromToday)
      }

      Text(
        text = item.result.formattedMasehi,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "${item.result.javanese.weton} • ${item.result.hijri.formattedFull()}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = item.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
          )
        }

        Button(
          onClick = onSaveClick,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.primary,
            ),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        ) {
          Icon(
            imageVector = Icons.Default.BookmarkAdd,
            contentDescription = "Simpan ke Kalender",
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Simpan",
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun DatePickerFieldRow(
  label: String,
  date: NusantaraDate,
  onClick: () -> Unit,
  testTag: String,
) {
  val jav = remember(date) { NusantaraCalendarEngine.getJavaneseDateInfo(date) }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = NusantaraCalendarEngine.formatMasehiFull(date),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${jav.weton} • ${NusantaraCalendarEngine.getHijriDateInfo(date).formattedFull()}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Icon(
        imageVector = Icons.Default.CalendarMonth,
        contentDescription = "Pilih $label",
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun StatMiniCard(
  title: String,
  value: String,
  modifier: Modifier = Modifier,
  accentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = accentColor,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun CountdownBadge(daysFromToday: Long) {
  val text =
    when {
      daysFromToday == 0L -> "Hari Ini"
      daysFromToday > 0L -> "$daysFromToday hari lagi"
      else -> "${abs(daysFromToday)} hari lalu"
    }
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
