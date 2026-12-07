package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CalendarEvent
import com.example.model.EventCategory
import com.example.model.NusantaraDate
import com.example.ui.components.AddNoteDialog
import com.example.ui.theme.LocalNusantaraColors
import com.example.util.NusantaraCalendarEngine
import com.example.viewmodel.AgendaFilter
import com.example.viewmodel.KalenderUiState

@Composable
fun AgendaScreen(
  uiState: KalenderUiState,
  onSelectYear: (Int) -> Unit,
  onSelectFilter: (AgendaFilter) -> Unit,
  onOpenDateInCalendar: (NusantaraDate) -> Unit,
  onAddPersonalNote: (NusantaraDate, String, String) -> Unit,
  onDeletePersonalNote: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddNoteDialog by remember { mutableStateOf(false) }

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

  Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Libur & Agenda",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Libur Nasional, Cuti Bersama, Hari Besar & Catatan",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Year Selector Pills
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(2025, 2026, 2027).forEach { year ->
          val selected = uiState.agendaYear == year
          Surface(
            onClick = { onSelectYear(year) },
            shape = RoundedCornerShape(14.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surface,
            border =
              if (selected) null
              else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier.testTag("agenda_year_$year"),
          ) {
            Text(
              text = year.toString(),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color =
                if (selected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Category Filter Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(AgendaFilter.entries) { filter ->
          FilterChip(
            selected = uiState.agendaFilter == filter,
            onClick = { onSelectFilter(filter) },
            label = { Text(filter.label) },
            modifier = Modifier.testTag("agenda_filter_${filter.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (uiState.filteredAgendaEvents.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.EventAvailable,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Belum ada agenda pada kategori ini.",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Tekan tombol + untuk menambah catatan pribadi.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 84.dp),
        ) {
          items(uiState.filteredAgendaEvents, key = { it.id }) { event ->
            AgendaEventCard(
              event = event,
              onClick = { onOpenDateInCalendar(event.date) },
              onDelete =
                if (event.category == EventCategory.PERSONAL) {
                  { onDeletePersonalNote(event.id) }
                } else null,
            )
          }
        }
      }
    }

    FloatingActionButton(
      onClick = { showAddNoteDialog = true },
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(16.dp)
          .testTag("agenda_add_note_fab"),
    ) {
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = "Tambah Catatan Pribadi",
      )
    }
  }
}

@Composable
private fun AgendaEventCard(
  event: CalendarEvent,
  onClick: () -> Unit,
  onDelete: (() -> Unit)?,
) {
  val semanticColors = LocalNusantaraColors.current
  val (accentColor, badgeContainer) =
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
  val jav = remember(event.date) { NusantaraCalendarEngine.getJavaneseDateInfo(event.date) }
  val hijri = remember(event.date) { NusantaraCalendarEngine.getHijriDateInfo(event.date) }

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Date pill box
      Box(
        modifier =
          Modifier.width(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(badgeContainer)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = event.date.day.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = accentColor,
          )
          Text(
            text = NusantaraCalendarEngine.monthName(event.date.month).take(3),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.category.label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
        Text(
          text = event.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${jav.weton}  •  ${hijri.formattedFull()}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.minimumInteractiveComponentSize(),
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
