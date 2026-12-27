package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppSettings
import com.example.data.DeviceEntity
import com.example.data.LogType
import com.example.data.PowerLogEntity
import com.example.data.PowerRepository
import com.example.data.PowerStatus
import com.example.data.PresetCommand
import com.example.data.ReplyParseResult
import com.example.data.ReplyParser
import com.example.data.ThemeMode
import com.example.util.SmsIntentHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
  DEVICES,
  BATCH,
  HISTORY,
}

enum class StatusFilter(val labelFa: String) {
  ALL("همه"),
  ON("وصل"),
  OFF("قطع"),
  UNKNOWN("نامشخص"),
}

enum class HistoryFilter(val labelFa: String) {
  ALL("همه"),
  REPLIES("پاسخ‌ها"),
  SENT("ارسال‌شده"),
  OFF_EVENTS("قطعی برق"),
  ON_EVENTS("وصل برق"),
}

data class DashboardStats(
  val total: Int = 0,
  val onCount: Int = 0,
  val offCount: Int = 0,
  val unknownCount: Int = 0,
)

data class PowerUiState(
  val activeTab: MainTab = MainTab.DEVICES,
  val selectedDeviceId: Long? = null,
  val searchQuery: String = "",
  val statusFilter: StatusFilter = StatusFilter.ALL,
  val historyFilter: HistoryFilter = HistoryFilter.ALL,
  val historyDeviceFilterId: Long? = null,
  val devices: List<DeviceEntity> = emptyList(),
  val filteredDevices: List<DeviceEntity> = emptyList(),
  val logs: List<PowerLogEntity> = emptyList(),
  val filteredLogs: List<PowerLogEntity> = emptyList(),
  val stats: DashboardStats = DashboardStats(),
  val settings: AppSettings = AppSettings(),
  // Batch SMS screen state
  val selectedBatchDeviceIds: Set<Long> = emptySet(),
  val sentBatchDeviceIds: Set<Long> = emptySet(),
  val batchCommandText: String = "STATUS",
  // Modals
  val showDeviceEditor: Boolean = false,
  val editingDevice: DeviceEntity? = null,
  val showAddReplySheet: Boolean = false,
  val replyTargetDeviceId: Long? = null,
  val showSettingsDialog: Boolean = false,
)

class PowerViewModel(application: Application) : AndroidViewModel(application) {
  private val db = AppDatabase.getInstance(application)
  private val repository = PowerRepository(db.deviceDao(), db.powerLogDao(), application)

  private val _activeTab = MutableStateFlow(MainTab.DEVICES)
  private val _selectedDeviceId = MutableStateFlow<Long?>(null)
  private val _searchQuery = MutableStateFlow("")
  private val _statusFilter = MutableStateFlow(StatusFilter.ALL)
  private val _historyFilter = MutableStateFlow(HistoryFilter.ALL)
  private val _historyDeviceFilterId = MutableStateFlow<Long?>(null)
  private val _selectedBatchDeviceIds = MutableStateFlow<Set<Long>>(emptySet())
  private val _sentBatchDeviceIds = MutableStateFlow<Set<Long>>(emptySet())
  private val _batchCommandText = MutableStateFlow(repository.settings.value.defaultCommand)

  private val _showDeviceEditor = MutableStateFlow(false)
  private val _editingDevice = MutableStateFlow<DeviceEntity?>(null)
  private val _showAddReplySheet = MutableStateFlow(false)
  private val _replyTargetDeviceId = MutableStateFlow<Long?>(null)
  private val _showSettingsDialog = MutableStateFlow(false)

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  val presetCommands: List<PresetCommand> =
    listOf(
      PresetCommand("استعلام وضعیت", "STATUS", "دریافت گزارش لحظه‌ای وصل یا قطع بودن برق"),
      PresetCommand("وضعیت فارسی", "وضعیت برق", "مناسب دستگاه‌های دارای دستور فارسی"),
      PresetCommand("روشن کردن رله", "ON", "ارسال فرمان وصل خروجی"),
      PresetCommand("خاموش کردن رله", "OFF", "ارسال فرمان قطع خروجی"),
      PresetCommand("گزارش کامل", "REPORT", "دریافت گزارش جامع برق و سیگنال"),
    )

  private val navAndFilterFlow =
    combine(
      _activeTab,
      _selectedDeviceId,
      _searchQuery,
      _statusFilter,
      _historyFilter,
    ) { tab, selectedId, query, statusFilter, historyFilter ->
      NavFilterSlice(tab, selectedId, query, statusFilter, historyFilter)
    }

  private val batchAndModalFlow =
    combine(
      _historyDeviceFilterId,
      _selectedBatchDeviceIds,
      _sentBatchDeviceIds,
      _batchCommandText,
      combine(
        _showDeviceEditor,
        _editingDevice,
        _showAddReplySheet,
        _replyTargetDeviceId,
        _showSettingsDialog,
      ) { showEdit, editDev, showReply, replyDevId, showSettings ->
        ModalSlice(showEdit, editDev, showReply, replyDevId, showSettings)
      },
    ) { histDevId, selectedBatch, sentBatch, batchCmd, modals ->
      BatchModalSlice(histDevId, selectedBatch, sentBatch, batchCmd, modals)
    }

  val uiState: StateFlow<PowerUiState> =
    combine(
        repository.allDevices,
        repository.allLogs,
        repository.settings,
        navAndFilterFlow,
        batchAndModalFlow,
      ) { devices, logs, settings, nav, batch ->
        val stats =
          DashboardStats(
            total = devices.size,
            onCount = devices.count { it.statusEnum == PowerStatus.ON },
            offCount = devices.count { it.statusEnum == PowerStatus.OFF },
            unknownCount = devices.count { it.statusEnum == PowerStatus.UNKNOWN },
          )

        val trimmedQuery = nav.searchQuery.trim()
        val filteredDevices =
          devices.filter { device ->
            val matchesFilter =
              when (nav.statusFilter) {
                StatusFilter.ALL -> true
                StatusFilter.ON -> device.statusEnum == PowerStatus.ON
                StatusFilter.OFF -> device.statusEnum == PowerStatus.OFF
                StatusFilter.UNKNOWN -> device.statusEnum == PowerStatus.UNKNOWN
              }
            val matchesQuery =
              trimmedQuery.isEmpty() ||
                device.name.contains(trimmedQuery, ignoreCase = true) ||
                device.phoneNumber.contains(trimmedQuery, ignoreCase = true) ||
                device.location.contains(trimmedQuery, ignoreCase = true) ||
                device.lastReplyText.contains(trimmedQuery, ignoreCase = true)
            matchesFilter && matchesQuery
          }

        val filteredLogs =
          logs.filter { log ->
            val matchesDevice =
              batch.historyDeviceFilterId == null || log.deviceId == batch.historyDeviceFilterId
            val matchesType =
              when (nav.historyFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.REPLIES -> log.typeEnum != LogType.COMMAND_SENT
                HistoryFilter.SENT -> log.typeEnum == LogType.COMMAND_SENT
                HistoryFilter.OFF_EVENTS ->
                  log.typeEnum != LogType.COMMAND_SENT && log.statusEnum == PowerStatus.OFF
                HistoryFilter.ON_EVENTS ->
                  log.typeEnum != LogType.COMMAND_SENT && log.statusEnum == PowerStatus.ON
              }
            matchesDevice && matchesType
          }

        val existingIds = devices.map { it.id }.toSet()
        PowerUiState(
          activeTab = nav.activeTab,
          selectedDeviceId = nav.selectedDeviceId?.takeIf { it in existingIds },
          searchQuery = nav.searchQuery,
          statusFilter = nav.statusFilter,
          historyFilter = nav.historyFilter,
          historyDeviceFilterId = batch.historyDeviceFilterId?.takeIf { it in existingIds },
          devices = devices,
          filteredDevices = filteredDevices,
          logs = logs,
          filteredLogs = filteredLogs,
          stats = stats,
          settings = settings,
          selectedBatchDeviceIds = batch.selectedBatchDeviceIds.intersect(existingIds),
          sentBatchDeviceIds = batch.sentBatchDeviceIds.intersect(existingIds),
          batchCommandText = batch.batchCommandText,
          showDeviceEditor = batch.modals.showDeviceEditor,
          editingDevice = batch.modals.editingDevice,
          showAddReplySheet = batch.modals.showAddReplySheet,
          replyTargetDeviceId = batch.modals.replyTargetDeviceId?.takeIf { it in existingIds },
          showSettingsDialog = batch.modals.showSettingsDialog,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PowerUiState(),
      )

  fun setTab(tab: MainTab) {
    _activeTab.value = tab
    _selectedDeviceId.value = null
  }

  fun openDeviceDetail(deviceId: Long) {
    _selectedDeviceId.value = deviceId
  }

  fun closeDeviceDetail() {
    _selectedDeviceId.value = null
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setStatusFilter(filter: StatusFilter) {
    _statusFilter.value = filter
  }

  fun setHistoryFilter(filter: HistoryFilter) {
    _historyFilter.value = filter
  }

  fun setHistoryDeviceFilter(deviceId: Long?) {
    _historyDeviceFilterId.value = deviceId
  }

  // Device Editor
  fun openAddDevice() {
    _editingDevice.value = null
    _showDeviceEditor.value = true
  }

  fun openEditDevice(device: DeviceEntity) {
    _editingDevice.value = device
    _showDeviceEditor.value = true
  }

  fun dismissDeviceEditor() {
    _showDeviceEditor.value = false
    _editingDevice.value = null
  }

  fun saveDevice(device: DeviceEntity) {
    viewModelScope.launch {
      val id = repository.saveDevice(device)
      dismissDeviceEditor()
      emitMessage(
        if (device.id == 0L) "دستگاه «${device.name.trim()}» اضافه شد"
        else "تغییرات «${device.name.trim()}» ذخیره شد"
      )
      if (device.id == 0L && _selectedBatchDeviceIds.value.isEmpty()) {
        _selectedBatchDeviceIds.value = setOf(id)
      }
    }
  }

  fun deleteDevice(device: DeviceEntity) {
    viewModelScope.launch {
      repository.deleteDevice(device)
      if (_selectedDeviceId.value == device.id) {
        _selectedDeviceId.value = null
      }
      emitMessage("دستگاه «${device.name}» حذف شد")
    }
  }

  // Reply Logging
  fun openAddReply(deviceId: Long? = null) {
    _replyTargetDeviceId.value = deviceId
    _showAddReplySheet.value = true
  }

  fun dismissAddReply() {
    _showAddReplySheet.value = false
    _replyTargetDeviceId.value = null
  }

  fun previewParseReply(replyText: String, device: DeviceEntity?): ReplyParseResult {
    val currentSettings = repository.settings.value
    return ReplyParser.parse(
      replyText = replyText,
      customOnKeywords = device?.onKeywords.orEmpty(),
      customOffKeywords = device?.offKeywords.orEmpty(),
      globalOnKeywords = currentSettings.defaultOnKeywords,
      globalOffKeywords = currentSettings.defaultOffKeywords,
    )
  }

  fun saveDeviceReply(device: DeviceEntity, replyText: String, overrideStatus: PowerStatus?) {
    viewModelScope.launch {
      val result = repository.recordDeviceReply(device, replyText, overrideStatus)
      dismissAddReply()
      val msg =
        when (result.status) {
          PowerStatus.ON -> "وضعیت «${device.name}» به‌روزرسانی شد: برق وصل ✅"
          PowerStatus.OFF -> "وضعیت «${device.name}» به‌روزرسانی شد: برق قطع ⚠️"
          PowerStatus.UNKNOWN -> "پاسخ «${device.name}» ثبت شد (وضعیت نامشخص)"
        }
      emitMessage(msg)
    }
  }

  fun updateManualStatus(device: DeviceEntity, status: PowerStatus) {
    viewModelScope.launch {
      repository.setManualStatus(device, status)
      emitMessage("وضعیت «${device.name}» به «${status.shortLabelFa}» تغییر کرد")
    }
  }

  // SMS & Call Intents (zero-permission compliant)
  fun sendCommandToDevice(device: DeviceEntity, commandOverride: String? = null) {
    val command = (commandOverride ?: device.statusCommand).trim().ifEmpty { repository.settings.value.defaultCommand }
    val launched = SmsIntentHelper.openSmsApp(getApplication(), listOf(device.phoneNumber), command)
    if (launched) {
      viewModelScope.launch { repository.recordCommandSent(device, command) }
      emitMessage("برنامه پیامک برای «${device.name}» باز شد")
    } else {
      emitMessage("برنامه پیامک در دستگاه یافت نشد")
    }
  }

  fun dialDevice(device: DeviceEntity) {
    val launched = SmsIntentHelper.openDialer(getApplication(), device.phoneNumber)
    if (!launched) {
      emitMessage("برنامه تماس در دستگاه یافت نشد")
    }
  }

  // Batch Sending
  fun toggleBatchDevice(deviceId: Long) {
    val current = _selectedBatchDeviceIds.value
    _selectedBatchDeviceIds.value = if (deviceId in current) current - deviceId else current + deviceId
  }

  fun selectAllBatchDevices(devices: List<DeviceEntity>) {
    _selectedBatchDeviceIds.value = devices.map { it.id }.toSet()
  }

  fun clearBatchSelection() {
    _selectedBatchDeviceIds.value = emptySet()
    _sentBatchDeviceIds.value = emptySet()
  }

  fun setBatchCommandText(command: String) {
    _batchCommandText.value = command
  }

  fun sendBatchToSingle(device: DeviceEntity) {
    val command = _batchCommandText.value.trim().ifEmpty { repository.settings.value.defaultCommand }
    val launched = SmsIntentHelper.openSmsApp(getApplication(), listOf(device.phoneNumber), command)
    if (launched) {
      _sentBatchDeviceIds.value = _sentBatchDeviceIds.value + device.id
      viewModelScope.launch { repository.recordCommandSent(device, command) }
      emitMessage("پیامک برای «${device.name}» آماده ارسال شد")
    } else {
      emitMessage("برنامه پیامک در دستگاه یافت نشد")
    }
  }

  fun sendBatchGroupDraft(devices: List<DeviceEntity>) {
    val targets = devices.filter { it.id in _selectedBatchDeviceIds.value }
    if (targets.isEmpty()) {
      emitMessage("لطفاً حداقل یک دستگاه را انتخاب کنید")
      return
    }
    val command = _batchCommandText.value.trim().ifEmpty { repository.settings.value.defaultCommand }
    val launched = SmsIntentHelper.openSmsApp(getApplication(), targets.map { it.phoneNumber }, command)
    if (launched) {
      _sentBatchDeviceIds.value = _sentBatchDeviceIds.value + targets.map { it.id }
      viewModelScope.launch {
        targets.forEach { repository.recordCommandSent(it, command) }
      }
      emitMessage("پیش‌نویس پیامک گروهی برای ${targets.size} شماره باز شد")
    } else {
      emitMessage("برنامه پیامک در دستگاه یافت نشد")
    }
  }

  fun resetBatchQueue() {
    _sentBatchDeviceIds.value = emptySet()
    emitMessage("صف ارسال بازنشانی شد")
  }

  fun deleteLog(logId: Long) {
    viewModelScope.launch {
      repository.deleteLog(logId)
      emitMessage("گزارش حذف شد")
    }
  }

  fun clearAllLogs() {
    viewModelScope.launch {
      repository.clearAllLogs()
      emitMessage("تاریخچه پاک شد")
    }
  }

  // Settings
  fun openSettings() {
    _showSettingsDialog.value = true
  }

  fun dismissSettings() {
    _showSettingsDialog.value = false
  }

  fun saveSettings(newSettings: AppSettings) {
    repository.updateSettings(newSettings)
    if (_batchCommandText.value.isBlank()) {
      _batchCommandText.value = newSettings.defaultCommand
    }
    dismissSettings()
    emitMessage("تنظیمات ذخیره شد")
  }

  fun setThemeMode(mode: ThemeMode) {
    repository.updateSettings(repository.settings.value.copy(themeMode = mode))
  }

  fun notifyMessage(text: String) {
    emitMessage(text)
  }

  private fun emitMessage(text: String) {
    _messages.tryEmit(text)
  }

  private data class NavFilterSlice(
    val activeTab: MainTab,
    val selectedDeviceId: Long?,
    val searchQuery: String,
    val statusFilter: StatusFilter,
    val historyFilter: HistoryFilter,
  )

  private data class ModalSlice(
    val showDeviceEditor: Boolean,
    val editingDevice: DeviceEntity?,
    val showAddReplySheet: Boolean,
    val replyTargetDeviceId: Long?,
    val showSettingsDialog: Boolean,
  )

  private data class BatchModalSlice(
    val historyDeviceFilterId: Long?,
    val selectedBatchDeviceIds: Set<Long>,
    val sentBatchDeviceIds: Set<Long>,
    val batchCommandText: String,
    val modals: ModalSlice,
  )
}
