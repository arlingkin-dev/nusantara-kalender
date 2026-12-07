package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.theme.KalenderNusantaraTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.KalenderViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: KalenderViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      KalenderNusantaraTheme(themeMode = uiState.themeMode) {
        KalenderNusantaraApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun KalenderNusantaraApp(viewModel: KalenderViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  if (uiState.activeTab != AppTab.CALENDAR) {
    BackHandler { viewModel.selectTab(AppTab.CALENDAR) }
  }

  val navItems =
    listOf(
      Triple(AppTab.CALENDAR, "Kalender", Icons.Filled.CalendarMonth to Icons.Outlined.CalendarMonth),
      Triple(AppTab.AGENDA, "Agenda", Icons.Filled.EventNote to Icons.Outlined.EventNote),
      Triple(AppTab.CALCULATOR, "Kalkulator", Icons.Filled.Calculate to Icons.Outlined.Calculate),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 840.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavigationRail) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            navItems.forEach { (tab, label, icons) ->
              val selected = uiState.activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${tab.name}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavigationRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            navItems.forEach { (tab, label, icons) ->
              val selected = uiState.activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) icons.first else icons.second,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_rail_${tab.name}"),
              )
            }
          }
        }

        when (uiState.activeTab) {
          AppTab.CALENDAR ->
            CalendarScreen(
              uiState = uiState,
              onSelectDate = viewModel::selectDate,
              onPreviousMonth = viewModel::previousMonth,
              onNextMonth = viewModel::nextMonth,
              onJumpToYearMonth = viewModel::jumpToYearMonth,
              onJumpToToday = viewModel::jumpToToday,
              onCycleThemeMode = viewModel::cycleThemeMode,
              onAddPersonalNote = { date, title, desc ->
                viewModel.addPersonalNote(date, title, desc)
                scope.launch { snackbarHostState.showSnackbar("Catatan tersimpan") }
              },
              onDeletePersonalNote = { id ->
                viewModel.deletePersonalNote(id)
                scope.launch { snackbarHostState.showSnackbar("Catatan dihapus") }
              },
              modifier = Modifier.fillMaxSize(),
            )

          AppTab.AGENDA ->
            AgendaScreen(
              uiState = uiState,
              onSelectYear = viewModel::setAgendaYear,
              onSelectFilter = viewModel::setAgendaFilter,
              onOpenDateInCalendar = viewModel::openDateInCalendar,
              onAddPersonalNote = { date, title, desc ->
                viewModel.addPersonalNote(date, title, desc)
                scope.launch { snackbarHostState.showSnackbar("Catatan tersimpan") }
              },
              onDeletePersonalNote = { id ->
                viewModel.deletePersonalNote(id)
                scope.launch { snackbarHostState.showSnackbar("Catatan dihapus") }
              },
              modifier = Modifier.fillMaxSize(),
            )

          AppTab.CALCULATOR ->
            CalculatorScreen(
              uiState = uiState,
              onSelectMode = viewModel::setCalculatorMode,
              onSetDiffStartDate = viewModel::setDiffStartDate,
              onSetDiffEndDate = viewModel::setDiffEndDate,
              onSwapDiffDates = viewModel::swapDiffDates,
              onSetOffsetBaseDate = viewModel::setOffsetBaseDate,
              onSetOffsetAmountText = viewModel::setOffsetAmountText,
              onSetOffsetUnit = viewModel::setOffsetUnit,
              onSetOffsetIsAdd = viewModel::setOffsetIsAdd,
              onSetPresetBaseDate = viewModel::setPresetBaseDate,
              onOpenDateInCalendar = viewModel::openDateInCalendar,
              onSaveResultAsNote = { date, title, desc ->
                viewModel.addPersonalNote(date, title, desc)
                scope.launch {
                  snackbarHostState.showSnackbar(
                    "Disimpan ke ${com.example.util.NusantaraCalendarEngine.formatMasehiShort(date)}"
                  )
                }
              },
              modifier = Modifier.fillMaxSize(),
            )
        }
      }
    }
  }
}
