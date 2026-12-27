package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Zero-permission system intent launchers for SMS and calls (Google Play
 * Creator Program compliant — never declares SEND_SMS or RECEIVE_SMS).
 */
object SmsIntentHelper {

  fun openSmsApp(context: Context, phoneNumbers: List<String>, messageBody: String): Boolean {
    val cleaned = phoneNumbers.map { it.trim() }.filter { it.isNotEmpty() }
    if (cleaned.isEmpty()) return false
    val separator = if (Build.MANUFACTURER.equals("samsung", ignoreCase = true)) "," else ";"
    val recipientUri = Uri.parse("smsto:${cleaned.joinToString(separator)}")
    val intent =
      Intent(Intent.ACTION_SENDTO, recipientUri).apply {
        putExtra("sms_body", messageBody)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun openDialer(context: Context, phoneNumber: String): Boolean {
    val clean = phoneNumber.trim()
    if (clean.isEmpty()) return false
    val intent =
      Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun copyToClipboard(context: Context, label: String, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  fun readFromClipboard(context: Context): String {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return ""
    val clip = manager.primaryClip ?: return ""
    if (clip.itemCount == 0) return ""
    return clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
  }
}

object TimeFormatter {
  private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
  private val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.US)

  fun formatRelativeFa(timestamp: Long?): String {
    if (timestamp == null) return "ثبت نشده"
    val diffMs = System.currentTimeMillis() - timestamp
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
      diffMs < 60_000L -> "همین الان"
      minutes < 60L -> "$minutes دقیقه پیش"
      hours < 24L -> "$hours ساعت پیش"
      days == 1L -> "دیروز • ${timeFormat.format(Date(timestamp))}"
      days < 7L -> "$days روز پیش"
      else -> "${dateFormat.format(Date(timestamp))} • ${timeFormat.format(Date(timestamp))}"
    }
  }

  fun formatExact(timestamp: Long): String {
    val d = Date(timestamp)
    return "${dateFormat.format(d)} - ${timeFormat.format(d)}"
  }

  fun formatTimeOnly(timestamp: Long): String {
    return timeFormat.format(Date(timestamp))
  }
}
