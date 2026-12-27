package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PowerRepository(
  private val deviceDao: DeviceDao,
  private val logDao: PowerLogDao,
  context: Context,
) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(loadSettings())
  val settings: StateFlow<AppSettings> = _settings.asStateFlow()

  val allDevices: Flow<List<DeviceEntity>> = deviceDao.observeAllDevices()
  val allLogs: Flow<List<PowerLogEntity>> = logDao.observeAllLogs()

  fun observeDevice(id: Long): Flow<DeviceEntity?> = deviceDao.observeDeviceById(id)

  fun observeLogsForDevice(deviceId: Long): Flow<List<PowerLogEntity>> =
    logDao.observeLogsForDevice(deviceId)

  suspend fun saveDevice(device: DeviceEntity): Long {
    val cleanPhone = normalizePhoneNumber(device.phoneNumber)
    val sanitized = device.copy(name = device.name.trim(), phoneNumber = cleanPhone, location = device.location.trim())
    return if (sanitized.id == 0L) {
      deviceDao.insertDevice(sanitized)
    } else {
      deviceDao.updateDevice(sanitized)
      sanitized.id
    }
  }

  suspend fun deleteDevice(device: DeviceEntity) {
    deviceDao.deleteDevice(device)
  }

  suspend fun recordCommandSent(device: DeviceEntity, commandText: String) {
    val now = System.currentTimeMillis()
    deviceDao.markCommandSent(device.id, now)
    logDao.insertLog(
      PowerLogEntity(
        deviceId = device.id,
        deviceNameSnapshot = device.name,
        phoneSnapshot = device.phoneNumber,
        logType = LogType.COMMAND_SENT.name,
        messageText = commandText.trim(),
        detectedStatus = device.powerStatus,
        wasManuallyOverridden = false,
        timestamp = now,
      )
    )
  }

  suspend fun recordDeviceReply(
    device: DeviceEntity,
    replyText: String,
    overrideStatus: PowerStatus? = null,
  ): ReplyParseResult {
    val currentSettings = _settings.value
    val parsed =
      ReplyParser.parse(
        replyText = replyText,
        customOnKeywords = device.onKeywords,
        customOffKeywords = device.offKeywords,
        globalOnKeywords = currentSettings.defaultOnKeywords,
        globalOffKeywords = currentSettings.defaultOffKeywords,
      )
    val finalStatus = overrideStatus ?: parsed.status
    val now = System.currentTimeMillis()
    val wasManual = overrideStatus != null && overrideStatus != parsed.status

    deviceDao.updateDeviceStatusFromReply(
      deviceId = device.id,
      status = finalStatus.name,
      replyText = replyText.trim(),
      timestamp = now,
    )
    logDao.insertLog(
      PowerLogEntity(
        deviceId = device.id,
        deviceNameSnapshot = device.name,
        phoneSnapshot = device.phoneNumber,
        logType = LogType.DEVICE_REPLY.name,
        messageText = replyText.trim(),
        detectedStatus = finalStatus.name,
        wasManuallyOverridden = wasManual,
        matchedKeyword = if (wasManual) "" else parsed.matchedKeyword,
        timestamp = now,
      )
    )
    return parsed.copy(status = finalStatus)
  }

  suspend fun setManualStatus(device: DeviceEntity, newStatus: PowerStatus, note: String = "") {
    val now = System.currentTimeMillis()
    val summary =
      note.trim().ifEmpty {
        when (newStatus) {
          PowerStatus.ON -> "تغییر وضعیت دستی به: برق وصل"
          PowerStatus.OFF -> "تغییر وضعیت دستی به: برق قطع"
          PowerStatus.UNKNOWN -> "بازنشانی وضعیت به: نامشخص"
        }
      }
    deviceDao.updateDeviceStatusFromReply(
      deviceId = device.id,
      status = newStatus.name,
      replyText = summary,
      timestamp = now,
    )
    logDao.insertLog(
      PowerLogEntity(
        deviceId = device.id,
        deviceNameSnapshot = device.name,
        phoneSnapshot = device.phoneNumber,
        logType = LogType.MANUAL_UPDATE.name,
        messageText = summary,
        detectedStatus = newStatus.name,
        wasManuallyOverridden = true,
        timestamp = now,
      )
    )
  }

  suspend fun deleteLog(logId: Long) {
    logDao.deleteLogById(logId)
  }

  suspend fun clearAllLogs() {
    logDao.clearAllLogs()
  }

  fun updateSettings(newSettings: AppSettings) {
    prefs
      .edit()
      .putString(KEY_DEFAULT_COMMAND, newSettings.defaultCommand.trim().ifEmpty { "STATUS" })
      .putString(KEY_ON_KEYWORDS, newSettings.defaultOnKeywords.trim())
      .putString(KEY_OFF_KEYWORDS, newSettings.defaultOffKeywords.trim())
      .putString(KEY_THEME_MODE, newSettings.themeMode.name)
      .apply()
    _settings.value = loadSettings()
  }

  private fun loadSettings(): AppSettings {
    return AppSettings(
      defaultCommand = prefs.getString(KEY_DEFAULT_COMMAND, "STATUS") ?: "STATUS",
      defaultOnKeywords =
        prefs.getString(KEY_ON_KEYWORDS, DeviceEntity.DEFAULT_ON_KEYWORDS)
          ?: DeviceEntity.DEFAULT_ON_KEYWORDS,
      defaultOffKeywords =
        prefs.getString(KEY_OFF_KEYWORDS, DeviceEntity.DEFAULT_OFF_KEYWORDS)
          ?: DeviceEntity.DEFAULT_OFF_KEYWORDS,
      themeMode = ThemeMode.fromName(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name),
    )
  }

  companion object {
    private const val PREFS_NAME = "power_monitor_prefs"
    private const val KEY_DEFAULT_COMMAND = "default_command"
    private const val KEY_ON_KEYWORDS = "default_on_keywords"
    private const val KEY_OFF_KEYWORDS = "default_off_keywords"
    private const val KEY_THEME_MODE = "theme_mode"
  }
}
