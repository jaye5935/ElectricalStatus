package com.example.data

import java.util.Locale

/**
 * Offline bilingual (Persian + English) SMS reply parser that identifies
 * whether a GSM power monitoring device reports power ON or OFF.
 *
 * Longer multi-word phrases are evaluated first so specific phrases such as
 * "power off", "no power", or "برق قطع" always take precedence over shorter
 * generic words like "power" or "on".
 */
object ReplyParser {

  private val commonOffPhrases =
    listOf(
      "برق قطع است",
      "برق قطع شد",
      "برق قطع",
      "قطع برق",
      "فاقد برق",
      "بدون برق",
      "برق ندارد",
      "برق رفت",
      "خاموش است",
      "خاموش شد",
      "power failed",
      "power failure",
      "power cut",
      "power off",
      "power lost",
      "no power",
      "mains off",
      "main off",
      "ac off",
      "ac fail",
      "ac lost",
      "pwr off",
      "pwr:off",
      "power:off",
      "power=off",
      "power:0",
      "power=0",
      "status:off",
      "status=off",
    )

  private val commonOnPhrases =
    listOf(
      "برق وصل است",
      "برق وصل شد",
      "برق وصل",
      "وصل برق",
      "برق دارد",
      "برق آمد",
      "برق اومد",
      "روشن است",
      "روشن شد",
      "power restored",
      "power back",
      "power normal",
      "power on",
      "power ok",
      "mains on",
      "main on",
      "ac on",
      "ac ok",
      "ac restored",
      "pwr on",
      "pwr:on",
      "power:on",
      "power=on",
      "power:1",
      "power=1",
      "status:on",
      "status=on",
    )

  fun normalizeText(input: String): String {
    return normalizeDigitsToEnglish(input)
      .lowercase(Locale.ROOT)
      .replace('ي', 'ی')
      .replace('ك', 'ک')
      .replace('ة', 'ه')
      .replace('\u200c', ' ') // ZWNJ to space for tolerant matching
      .replace(Regex("[\\s]+"), " ")
      .trim()
  }

  fun splitKeywords(raw: String): List<String> {
    return raw
      .split(',', '،', ';', '؛', '\n')
      .map { normalizeText(it) }
      .filter { it.isNotEmpty() }
      .distinct()
  }

  fun parse(
    replyText: String,
    customOnKeywords: String = "",
    customOffKeywords: String = "",
    globalOnKeywords: String = DeviceEntity.DEFAULT_ON_KEYWORDS,
    globalOffKeywords: String = DeviceEntity.DEFAULT_OFF_KEYWORDS,
  ): ReplyParseResult {
    val normalized = normalizeText(replyText)
    if (normalized.isEmpty()) return ReplyParseResult(PowerStatus.UNKNOWN)

    // Build weighted candidates: (normalizedKeyword, status, priorityBoost)
    val candidates = mutableListOf<KeywordCandidate>()

    splitKeywords(customOffKeywords).forEach {
      candidates.add(KeywordCandidate(it, PowerStatus.OFF, priority = 3))
    }
    splitKeywords(customOnKeywords).forEach {
      candidates.add(KeywordCandidate(it, PowerStatus.ON, priority = 3))
    }
    splitKeywords(globalOffKeywords).forEach {
      candidates.add(KeywordCandidate(it, PowerStatus.OFF, priority = 2))
    }
    splitKeywords(globalOnKeywords).forEach {
      candidates.add(KeywordCandidate(it, PowerStatus.ON, priority = 2))
    }
    commonOffPhrases.forEach {
      candidates.add(KeywordCandidate(normalizeText(it), PowerStatus.OFF, priority = 1))
    }
    commonOnPhrases.forEach {
      candidates.add(KeywordCandidate(normalizeText(it), PowerStatus.ON, priority = 1))
    }

    // Deduplicate by keyword while keeping highest priority; evaluate longest phrases first
    val ordered =
      candidates
        .groupBy { it.keyword }
        .mapValues { (_, list) -> list.maxBy { it.priority } }
        .values
        .sortedWith(compareByDescending<KeywordCandidate> { it.keyword.length }.thenByDescending { it.priority })

    // Strict check for exact single-digit or exact short response ("0" / "1")
    if (normalized == "1") return ReplyParseResult(PowerStatus.ON, "1")
    if (normalized == "0") return ReplyParseResult(PowerStatus.OFF, "0")

    for (candidate in ordered) {
      if (matchesKeyword(normalized, candidate.keyword)) {
        return ReplyParseResult(candidate.status, candidate.keyword)
      }
    }

    return ReplyParseResult(PowerStatus.UNKNOWN)
  }

  private fun matchesKeyword(text: String, keyword: String): Boolean {
    if (keyword.isEmpty()) return false
    val isAsciiWord = keyword.all { it.isLetterOrDigit() && it.code < 128 }
    return if (isAsciiWord && keyword.length <= 3) {
      // Avoid matching "on" inside "phone" or "ok" inside "look"
      val regex = Regex("(^|[^a-z0-9])${Regex.escape(keyword)}([^a-z0-9]|$)")
      regex.containsMatchIn(text)
    } else {
      text.contains(keyword)
    }
  }

  /**
   * Attempts to match a pasted SMS snippet to one of the registered devices
   * if the snippet contains a device's phone number.
   */
  fun findMatchingDeviceByText(text: String, devices: List<DeviceEntity>): DeviceEntity? {
    val digitsOnlyText = normalizeDigitsToEnglish(text)
    val phoneRegex = Regex("(\\+?\\d[\\d\\s\\-]{6,15}\\d)")
    val extractedTails =
      phoneRegex.findAll(digitsOnlyText).map { comparablePhoneTail(it.value) }.filter { it.length >= 7 }.toList()
    if (extractedTails.isEmpty()) return null

    return devices.firstOrNull { device ->
      val deviceTail = comparablePhoneTail(device.phoneNumber)
      deviceTail.length >= 7 && extractedTails.any { it == deviceTail }
    }
  }

  private data class KeywordCandidate(
    val keyword: String,
    val status: PowerStatus,
    val priority: Int,
  )
}
