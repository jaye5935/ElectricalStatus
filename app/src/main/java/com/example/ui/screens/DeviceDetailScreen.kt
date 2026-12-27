package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceEntity
import com.example.data.PowerLogEntity
import com.example.data.PowerStatus
import com.example.ui.components.LtrMonoText
import com.example.ui.components.StatusPill
import com.example.ui.components.icon
import com.example.ui.components.statusAccentColor
import com.example.ui.components.statusContainerColor
import com.example.ui.components.statusContentColor
import com.example.util.SmsIntentHelper
import com.example.util.TimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
  device: DeviceEntity,
  logs: List<PowerLogEntity>,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onSendStatus: () -> Unit,
  onDial: () -> Unit,
  onOpenAddReply: () -> Unit,
  onManualStatusChange: (PowerStatus) -> Unit,
  onDeleteLog: (Long) -> Unit,
  onCopied: (String) -> Unit,
) {
  val context = LocalContext.current
  var showDeleteConfirm by remember { mutableStateOf(false) }

  BackHandler(onBack = onBack)

  val status = device.statusEnum
  val accent = statusAccentColor(status)
  val container = statusContainerColor(status)
  val content = statusContentColor(status)

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = device.name,
            maxLines = 1,
            fontWeight = FontWeight.Bold,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        actions = {
          IconButton(onClick = onEdit, modifier = Modifier.testTag("detail_edit_button")) {
            Icon(imageVector = Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
          }
          IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("detail_delete_button")) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.action_delete),
              tint = MaterialTheme.colorScheme.error,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Big Power Status Hero Card
        item(key = "detail_status_card") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = container,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = status.icon(),
                      contentDescription = null,
                      tint = accent,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = "وضعیت فعلی برق",
                      style = MaterialTheme.typography.labelMedium,
                      color = content.copy(alpha = 0.8f),
                    )
                    Text(
                      text = status.labelFa,
                      style = MaterialTheme.typography.headlineSmall,
                      fontWeight = FontWeight.Bold,
                      color = content,
                    )
                  }
                }
                StatusPill(status = status, compact = true)
              }

              if (device.lastReplyText.isNotBlank()) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = "آخرین پیامک پاسخ (${TimeFormatter.formatRelativeFa(device.lastReplyAt)})",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = device.lastReplyText,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = onSendStatus,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1f).height(50.dp).testTag("detail_send_status_button"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("استعلام")
                }
                Button(
                  onClick = onOpenAddReply,
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.surface,
                      contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                  modifier = Modifier.weight(1.2f).height(50.dp).testTag("detail_add_reply_button"),
                ) {
                  Icon(Icons.Rounded.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("ثبت پاسخ دستگاه")
                }
                OutlinedButton(
                  onClick = onDial,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.height(50.dp).testTag("detail_dial_button"),
                ) {
                  Icon(
                    Icons.Rounded.Call,
                    contentDescription = stringResource(R.string.action_dial),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }

        // Quick manual status override
        item(key = "manual_status_row") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "تغییر سریع وضعیت دستی",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(PowerStatus.ON, PowerStatus.OFF, PowerStatus.UNKNOWN).forEach { st ->
                  val selected = device.statusEnum == st
                  val cAccent = statusAccentColor(st)
                  val cBg = statusContainerColor(st)
                  FilterChip(
                    selected = selected,
                    onClick = { if (!selected) onManualStatusChange(st) },
                    label = { Text(st.shortLabelFa) },
                    leadingIcon = {
                      Icon(
                        imageVector =
                          when (st) {
                            PowerStatus.ON -> Icons.Rounded.Bolt
                            PowerStatus.OFF -> Icons.Rounded.PowerOff
                            PowerStatus.UNKNOWN -> Icons.Rounded.HelpOutline
                          },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cBg,
                        selectedLabelColor = cAccent,
                        selectedLeadingIconColor = cAccent,
                      ),
                    modifier = Modifier.weight(1f).height(48.dp),
                  )
                }
              }
            }
          }
        }

        // Device Metadata
        item(key = "device_info_card") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "مشخصات و تنظیمات دستگاه",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.SimCard, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                  Text("شماره سیم‌کارت:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  LtrMonoText(text = device.phoneNumber, fontSizeSp = 14, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                }
                IconButton(
                  onClick = {
                    SmsIntentHelper.copyToClipboard(context, "Phone", device.phoneNumber)
                    onCopied("شماره دستگاه کپی شد")
                  },
                ) {
                  Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.action_copy), modifier = Modifier.size(18.dp))
                }
              }
              if (device.location.isNotBlank()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                  Text("محل نصب: ${device.location}", style = MaterialTheme.typography.bodyMedium)
                }
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("فرمان استعلام:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LtrMonoText(text = device.statusCommand, fontSizeSp = 13, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("کلمات تشخیص برق وصل:", style = MaterialTheme.typography.labelSmall, color = statusAccentColor(PowerStatus.ON))
                Text(device.onKeywords, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("کلمات تشخیص برق قطع:", style = MaterialTheme.typography.labelSmall, color = statusAccentColor(PowerStatus.OFF))
                Text(device.offKeywords, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              if (device.notes.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("یادداشت: ${device.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
              }
            }
          }
        }

        item(key = "device_history_title") {
          Text(
            text = "تاریخچه پیامک‌ها و وضعیت (${logs.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        if (logs.isEmpty()) {
          item(key = "device_empty_logs") {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Text(
                text = "هنوز پاسخی برای این دستگاه ثبت نشده است. با دکمه «ثبت پاسخ دستگاه» اولین پیامک را اضافه کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        } else {
          items(items = logs, key = { it.id }) { log ->
            PowerLogCard(log = log, onDelete = { onDeleteLog(log.id) })
          }
        }
      }
    }
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("حذف دستگاه", fontWeight = FontWeight.Bold) },
      text = {
        Text("آیا مطمئن هستید که می‌خواهید دستگاه «${device.name}» و تمام تاریخچه آن را حذف کنید؟")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteConfirm = false
            onDelete()
          },
        ) {
          Text("حذف", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text(stringResource(R.string.action_cancel))
        }
      },
    )
  }
}
