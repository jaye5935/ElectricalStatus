package com.example

import com.example.data.DeviceEntity
import com.example.data.PowerStatus
import com.example.data.ReplyParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ReplyParserTest {

  @Test
  fun detectsPersianOnMessages() {
    assertEquals(PowerStatus.ON, ReplyParser.parse("برق وصل است").status)
    assertEquals(PowerStatus.ON, ReplyParser.parse("دستگاه روشن شد - برق دارد").status)
    assertEquals(PowerStatus.ON, ReplyParser.parse("وضعیت: وصل").status)
  }

  @Test
  fun detectsPersianOffMessages() {
    assertEquals(PowerStatus.OFF, ReplyParser.parse("برق قطع است").status)
    assertEquals(PowerStatus.OFF, ReplyParser.parse("هشدار: برق ندارد").status)
    assertEquals(PowerStatus.OFF, ReplyParser.parse("دستگاه خاموش").status)
  }

  @Test
  fun prioritizesLongerSpecificOffPhraseOverOnWord() {
    assertEquals(PowerStatus.OFF, ReplyParser.parse("POWER OFF").status)
    assertEquals(PowerStatus.OFF, ReplyParser.parse("NO POWER ON LINE 1").status)
    assertEquals(PowerStatus.ON, ReplyParser.parse("POWER ON").status)
    assertEquals(PowerStatus.ON, ReplyParser.parse("AC OK").status)
  }

  @Test
  fun avoidsFalseMatchesInsideEnglishWords() {
    assertEquals(PowerStatus.UNKNOWN, ReplyParser.parse("Please check your phone book").status)
  }

  @Test
  fun handlesCustomKeywordsAndNumericResponses() {
    assertEquals(PowerStatus.ON, ReplyParser.parse("1").status)
    assertEquals(PowerStatus.OFF, ReplyParser.parse("0").status)
    assertEquals(
      PowerStatus.ON,
      ReplyParser.parse("R1=ACTIVE", customOnKeywords = "active", customOffKeywords = "down").status,
    )
    assertEquals(
      PowerStatus.OFF,
      ReplyParser.parse("R1=DOWN", customOnKeywords = "active", customOffKeywords = "down").status,
    )
  }

  @Test
  fun matchesDeviceByPhoneInText() {
    val dev = DeviceEntity(id = 7, name = "باغ", phoneNumber = "09123456789")
    val matched = ReplyParser.findMatchingDeviceByText("از +989123456789: برق قطع شد", listOf(dev))
    assertEquals(7L, matched?.id)
  }
}
