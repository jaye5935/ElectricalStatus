package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ThemeMode
import com.example.ui.MainTab
import com.example.ui.PowerViewModel
import com.example.ui.components.AddReplySheet
import com.example.ui.components.DeviceEditorSheet
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.BatchSendScreen
import com.example.ui.screens.DeviceDetailScreen
import com.example.ui.screens.DevicesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: PowerViewModel = viewModel()
      val state by vm.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDark =
        when (state.settings.themeMode) {
          ThemeMode.SYSTEM -> systemDark
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
        }

      MyApplicationTheme(darkTheme = isDark) {
        PowerMonitorApp(viewModel = vm)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PowerMonitorApp(viewModel: PowerViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val selectedDevice = state.selectedDeviceId?.let { id -> state.devices.firstOrNull { it.id == id } }

  if (selectedDevice != null) {
    val deviceLogs = remember(state.logs, selectedDevice.id) {
      state.logs.filter { it.deviceId == selectedDevice.id }
    }
    DeviceDetailScreen(
      device = selectedDevice,
      logs = deviceLogs,
      onBack = viewModel::closeDeviceDetail,
      onEdit = { viewModel.openEditDevice(selectedDevice) },
      onDelete = { viewModel.deleteDevice(selectedDevice) },
      onSendStatus = { viewModel.sendCommandToDevice(selectedDevice) },
      onDial = { viewModel.dialDevice(selectedDevice) },
      onOpenAddReply = { viewModel.openAddReply(selectedDevice.id) },
      onManualStatusChange = { status -> viewModel.updateManualStatus(selectedDevice, status) },
      onDeleteLog = viewModel::deleteLog,
      onCopied = viewModel::notifyMessage,
    )
  } else {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 840.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            title = {
              Text(
                text =
                  when (state.activeTab) {
                    MainTab.DEVICES -> stringResource(R.string.app_name)
                    MainTab.BATCH -> "ارسال گروهی فرمان"
                    MainTab.HISTORY -> "تاریخچه و پاسخ‌ها"
                  },
                fontWeight = FontWeight.Bold,
              )
            },
            actions = {
              if (state.devices.isNotEmpty()) {
                IconButton(
                  onClick = { viewModel.openAddReply(null) },
                  modifier = Modifier.testTag("topbar_add_reply_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AddComment,
                    contentDescription = stringResource(R.string.action_add_reply),
                  )
                }
              }
              IconButton(
                onClick = viewModel::openSettings,
                modifier = Modifier.testTag("topbar_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = stringResource(R.string.cd_settings),
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
          )
        },
        bottomBar = {
          if (!useRail) {
            NavigationBar(
              modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 4.dp,
            ) {
              MainTab.entries.forEach { tab ->
                val selected = state.activeTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.setTab(tab) },
                  icon = {
                    Icon(
                      imageVector = tabIcon(tab, selected),
                      contentDescription = tabLabel(tab),
                    )
                  },
                  label = { Text(tabLabel(tab)) },
                  modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                )
              }
            }
          }
        },
        floatingActionButton = {
          when (state.activeTab) {
            MainTab.DEVICES -> {
              ExtendedFloatingActionButton(
                onClick = viewModel::openAddDevice,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.action_add_device), fontWeight = FontWeight.SemiBold) },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_device"),
              )
            }
            MainTab.HISTORY -> {
              if (state.devices.isNotEmpty()) {
                ExtendedFloatingActionButton(
                  onClick = { viewModel.openAddReply(null) },
                  icon = { Icon(Icons.Rounded.AddComment, contentDescription = null) },
                  text = { Text(stringResource(R.string.action_add_reply), fontWeight = FontWeight.SemiBold) },
                  shape = RoundedCornerShape(16.dp),
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("fab_add_reply"),
                )
              }
            }
            MainTab.BATCH -> Unit
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useRail) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
              Spacer(Modifier.height(16.dp))
              MainTab.entries.forEach { tab ->
                val selected = state.activeTab == tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { viewModel.setTab(tab) },
                  icon = {
                    Icon(
                      imageVector = tabIcon(tab, selected),
                      contentDescription = tabLabel(tab),
                    )
                  },
                  label = { Text(tabLabel(tab)) },
                  modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            when (state.activeTab) {
              MainTab.DEVICES -> {
                DevicesScreen(
                  state = state,
                  onSearchChange = viewModel::setSearchQuery,
                  onFilterChange = viewModel::setStatusFilter,
                  onAddDevice = viewModel::openAddDevice,
                  onOpenDetail = viewModel::openDeviceDetail,
                  onSendStatusSms = { viewModel.sendCommandToDevice(it) },
                  onOpenAddReply = { deviceId -> viewModel.openAddReply(deviceId) },
                )
              }
              MainTab.BATCH -> {
                BatchSendScreen(
                  state = state,
                  presetCommands = viewModel.presetCommands,
                  onCommandChange = viewModel::setBatchCommandText,
                  onToggleDevice = viewModel::toggleBatchDevice,
                  onSelectAll = { viewModel.selectAllBatchDevices(state.devices) },
                  onClearSelection = viewModel::clearBatchSelection,
                  onSendSingle = viewModel::sendBatchToSingle,
                  onSendGroupDraft = { viewModel.sendBatchGroupDraft(state.devices) },
                  onResetQueue = viewModel::resetBatchQueue,
                  onAddDevice = viewModel::openAddDevice,
                  onCopied = viewModel::notifyMessage,
                )
              }
              MainTab.HISTORY -> {
                HistoryScreen(
                  state = state,
                  onFilterChange = viewModel::setHistoryFilter,
                  onDeviceFilterChange = viewModel::setHistoryDeviceFilter,
                  onAddReplyClick = { viewModel.openAddReply(null) },
                  onDeleteLog = viewModel::deleteLog,
                  onClearAllLogs = viewModel::clearAllLogs,
                )
              }
            }
          }
        }
      }
    }
  }

  // Modal Sheets & Dialogs
  if (state.showDeviceEditor) {
    DeviceEditorSheet(
      initialDevice = state.editingDevice,
      defaultCommand = state.settings.defaultCommand,
      defaultOnKeywords = state.settings.defaultOnKeywords,
      defaultOffKeywords = state.settings.defaultOffKeywords,
      onDismiss = viewModel::dismissDeviceEditor,
      onSave = viewModel::saveDevice,
    )
  }

  if (state.showAddReplySheet) {
    AddReplySheet(
      devices = state.devices,
      initialDeviceId = state.replyTargetDeviceId,
      previewParse = { text, dev -> viewModel.previewParseReply(text, dev) },
      onDismiss = viewModel::dismissAddReply,
      onSaveReply = { device, text, overrideStatus ->
        viewModel.saveDeviceReply(device, text, overrideStatus)
      },
    )
  }

  if (state.showSettingsDialog) {
    SettingsDialog(
      settings = state.settings,
      onDismiss = viewModel::dismissSettings,
      onSave = viewModel::saveSettings,
    )
  }
}

@Composable
private fun tabLabel(tab: MainTab): String =
  when (tab) {
    MainTab.DEVICES -> stringResource(R.string.tab_devices)
    MainTab.BATCH -> stringResource(R.string.tab_batch)
    MainTab.HISTORY -> stringResource(R.string.tab_history)
  }

private fun tabIcon(tab: MainTab, selected: Boolean) =
  when (tab) {
    MainTab.DEVICES -> if (selected) Icons.Filled.ElectricBolt else Icons.Outlined.ElectricBolt
    MainTab.BATCH -> if (selected) Icons.AutoMirrored.Filled.Send else Icons.AutoMirrored.Outlined.Send
    MainTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
  }
