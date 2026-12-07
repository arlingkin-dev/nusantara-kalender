package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NusantaraDate
import com.example.util.NusantaraCalendarEngine

@Composable
fun AddNoteDialog(
  date: NusantaraDate,
  initialTitle: String = "",
  initialDescription: String = "",
  onDismiss: () -> Unit,
  onSave: (title: String, description: String) -> Unit,
) {
  var title by remember { mutableStateOf(initialTitle) }
  var description by remember { mutableStateOf(initialDescription) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    title = {
      Column {
        Text(
          text = "Tambah Catatan Pribadi",
          style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = NusantaraCalendarEngine.formatMasehiFull(date),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Judul Catatan / Acara") },
          placeholder = { Text("Contoh: Rapat, Jatuh Tempo, Pengajian") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Detail (Opsional)") },
          placeholder = { Text("Tambahkan catatan atau lokasi...") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("note_description_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(title, description)
          }
        },
        enabled = title.isNotBlank(),
        modifier = Modifier.testTag("save_note_button"),
      ) {
        Text("Simpan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NusantaraDatePickerDialog(
  initialDate: NusantaraDate,
  onDismiss: () -> Unit,
  onDateSelected: (NusantaraDate) -> Unit,
) {
  // M3 DatePicker uses UTC midnight millis since 1970-01-01 (JDN 2440588)
  val initialEpochMillis = remember(initialDate) {
    val epochDays = NusantaraCalendarEngine.toJdn(initialDate) - 2440588L
    epochDays * 86_400_000L
  }
  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialEpochMillis)

  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          val millis = datePickerState.selectedDateMillis
          if (millis != null) {
            val epochDays = Math.floorDiv(millis, 86_400_000L)
            val jdn = epochDays + 2440588L
            onDateSelected(NusantaraCalendarEngine.fromJdn(jdn))
          } else {
            onDismiss()
          }
        }
      ) {
        Text("Pilih")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  ) {
    DatePicker(state = datePickerState)
  }
}

@Composable
fun MonthYearPickerDialog(
  currentYear: Int,
  currentMonth: Int,
  onDismiss: () -> Unit,
  onConfirm: (year: Int, month: Int) -> Unit,
) {
  var selectedYear by remember { mutableIntStateOf(currentYear) }
  var selectedMonth by remember { mutableIntStateOf(currentMonth) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    title = { Text("Pilih Bulan & Tahun", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = { selectedYear -= 1 }) {
            Text("< ${selectedYear - 1}")
          }
          Text(
            text = selectedYear.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          TextButton(onClick = { selectedYear += 1 }) {
            Text("${selectedYear + 1} >")
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          for (row in 0 until 4) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              for (col in 0 until 3) {
                val month = row * 3 + col + 1
                val isSelected = month == selectedMonth
                Surface(
                  onClick = { selectedMonth = month },
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.weight(1f),
                ) {
                  Text(
                    text = NusantaraCalendarEngine.monthName(month).take(3),
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { onConfirm(selectedYear, selectedMonth) }) {
        Text("Terapkan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Batal")
      }
    },
  )
}
