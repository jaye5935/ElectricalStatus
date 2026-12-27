package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PowerStatus(val labelFa: String, val shortLabelFa: String) {
  ON("برق وصل است", "وصل"),
  OFF("برق قطع است", "قطع"),
  UNKNOWN("نامشخص / در انتظار", "نامشخص");

  companion object {
    fun fromName(value: String): PowerStatus =
      entries.firstOrNull { it.name == value } ?: UNKNOWN
  }
}

enum class DeviceCategory(val labelFa: String) {
  PANEL("تابلو برق"),
  HOME("خانه"),
  GARDEN("باغ / ویلا"),
  WORKSHOP("کارگاه"),
  WELL("چاه / پمپ آب"),
  COLD_STORAGE("سردخانه"),
  OFFICE("دفتر / مغازه"),
  OTHER("سایر");

  companion object {
    fun fromName(value: String): DeviceCategory =
      entries.firstOrNull { it.name == value } ?: PANEL
  }
}

enum class LogType(val labelFa: String) {
  COMMAND_SENT("ارسال فرمان"),
  DEVICE_REPLY("پاسخ دستگاه"),
  MANUAL_UPDATE("تغییر دستی");

  companion object {
    fun fromName(value: String): LogType =
      entries.firstOrNull { it.name == value } ?: DEVICE_REPLY
  }
}

enum class ThemeMode(val labelFa: String) {
  SYSTEM("مطابق سیستم"),
  LIGHT("روشن"),
  DARK("تیره");

  companion object {
    fun fromName(value: String): ThemeMode =
      entries.firstOrNull { it.name == value } ?: SYSTEM
  }
}

@Entity(tableName = "devices")
data class DeviceEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val phoneNumber: String,
  val location: String = "",
  val category: String = DeviceCategory.PANEL.name,
  val statusCommand: String = "STATUS",
  val onKeywords: String = DEFAULT_ON_KEYWORDS,
  val offKeywords: String = DEFAULT_OFF_KEYWORDS,
  val notes: String = "",
  val powerStatus: String = PowerStatus.UNKNOWN.name,
  val lastReplyText: String = "",
  val lastReplyAt: Long? = null,
  val lastSentAt: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val statusEnum: PowerStatus
    get() = PowerStatus.fromName(powerStatus)

  val categoryEnum: DeviceCategory
    get() = DeviceCategory.fromName(category)

  val normalizedPhone: String
    get() = normalizePhoneNumber(phoneNumber)

  companion object {
    const val DEFAULT_ON_KEYWORDS =
      "برق وصل, وصل شد, وصل است, وصل, روشن, برق دارد, دارد, power on, power ok, ac on, main on, ok, on"
    const val DEFAULT_OFF_KEYWORDS =
      "برق قطع, قطع شد, قطع است, قطع, خاموش, برق ندارد, ندارد, power off, power cut, no power, ac off, power fail, fail, off"
  }
}

@Entity(
  tableName = "power_logs",
  foreignKeys = [
    ForeignKey(
      entity = DeviceEntity::class,
      parentColumns = ["id"],
      childColumns = ["deviceId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["deviceId"]), Index(value = ["timestamp"])],
)
data class PowerLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val deviceId: Long,
  val deviceNameSnapshot: String,
  val phoneSnapshot: String,
  val logType: String,
  val messageText: String,
  val detectedStatus: String,
  val wasManuallyOverridden: Boolean = false,
  val matchedKeyword: String = "",
  val timestamp: Long = System.currentTimeMillis(),
) {
  val typeEnum: LogType
    get() = LogType.fromName(logType)

  val statusEnum: PowerStatus
    get() = PowerStatus.fromName(detectedStatus)
}

data class ReplyParseResult(
  val status: PowerStatus,
  val matchedKeyword: String = "",
)

data class AppSettings(
  val defaultCommand: String = "STATUS",
  val defaultOnKeywords: String = DeviceEntity.DEFAULT_ON_KEYWORDS,
  val defaultOffKeywords: String = DeviceEntity.DEFAULT_OFF_KEYWORDS,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

data class PresetCommand(
  val title: String,
  val command: String,
  val description: String,
)

fun normalizeDigitsToEnglish(input: String): String {
  val sb = StringBuilder(input.length)
  for (ch in input) {
    val mapped =
      when (ch) {
        in '۰'..'۹' -> ('0' + (ch - '۰'))
        in '٠'..'٩' -> ('0' + (ch - '٠'))
        else -> ch
      }
    sb.append(mapped)
  }
  return sb.toString()
}

fun normalizePhoneNumber(raw: String): String {
  val english = normalizeDigitsToEnglish(raw)
  val hasLeadingPlus = english.trim().startsWith("+")
  val digits = english.filter { it.isDigit() }
  if (digits.isEmpty()) return ""
  return if (hasLeadingPlus) "+$digits" else digits
}

fun comparablePhoneTail(raw: String): String {
  val digits = normalizeDigitsToEnglish(raw).filter { it.isDigit() }
  return if (digits.length > 10) digits.takeLast(10) else digits
}
