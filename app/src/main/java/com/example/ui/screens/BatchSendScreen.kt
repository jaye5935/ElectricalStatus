package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceEntity
import com.example.data.PowerStatus
import com.example.data.PresetCommand
import com.example.ui.PowerUiState
import com.example.ui.components.EmptyDevicesView
import com.example.ui.components.LtrMonoText
import com.example.ui.components.StatusPill
import com.example.ui.components.statusAccentColor
import com.example.util.SmsIntentHelper

@Composable
fun BatchSendScreen(
  state: PowerUiState,
  presetCommands: List<PresetCommand>,
  onCommandChange: (String) -> Unit,
  onToggleDevice: (Long) -> Unit,
  onSelectAll: () -> Unit,
  onClearSelection: () -> Unit,
  onSendSingle: (DeviceEntity) -> Unit,
  onSendGroupDraft: () -> Unit,
  onResetQueue: () -> Unit,
  onAddDevice: () -> Unit,
  onCopied: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val selectedDevices = state.devices.filter { it.id in state.selectedBatchDeviceIds }
  val sentCount = selectedDevices.count { it.id in state.sentBatchDeviceIds }
  val nextPending = selectedDevices.firstOrNull { it.id !in state.sentBatchDeviceIds }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (state.devices.isEmpty()) {
        item(key = "empty_batch") {
          EmptyDevicesView(onAddFirstDevice = onAddDevice)
        }
      } else {
        item(key = "command_card") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "متن فرمان پیامکی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )

              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                presetCommands.forEach { preset ->
                  FilterChip(
                    selected = state.batchCommandText.trim().equals(preset.command, ignoreCase = true),
                    onClick = { onCommandChange(preset.command) },
                    label = { Text(preset.title) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  OutlinedTextField(
                    value = state.batchCommandText,
                    onValueChange = onCommandChange,
                    label = {
                      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text("دستور دلخواه")
                      }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("batch_command_input"),
                  )
                }
                IconButton(
                  onClick = {
                    val cmd = state.batchCommandText.trim()
                    if (cmd.isNotEmpty()) {
                      SmsIntentHelper.copyToClipboard(context, "SMS Command", cmd)
                      onCopied("متن فرمان کپی شد")
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "برای حفظ سازگاری با گوگل پلی، برنامه پیامک پیش‌فرض گوشی با متن و شماره‌ها باز می‌شود تا خودتان ارسال را تأیید کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        item(key = "queue_progress_card") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "صف ارسال پیامک (${selectedDevices.size} شماره انتخاب‌شده)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                  if (selectedDevices.isNotEmpty()) {
                    Text(
                      text = "ارسال‌شده: $sentCount از ${selectedDevices.size}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                if (sentCount > 0) {
                  TextButton(onClick = onResetQueue, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_reset_queue))
                  }
                }
              }

              if (selectedDevices.isNotEmpty()) {
                LinearProgressIndicator(
                  progress = { sentCount.toFloat() / selectedDevices.size.toFloat() },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = { nextPending?.let(onSendSingle) },
                  enabled = nextPending != null,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1.2f).height(50.dp).testTag("batch_send_next_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text =
                      if (nextPending != null) "ارسال به بعدی (${nextPending.name})"
                      else if (selectedDevices.isNotEmpty()) "همه ارسال شد ✓"
                      else "ابتدا شماره انتخاب کنید",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                OutlinedButton(
                  onClick = onSendGroupDraft,
                  enabled = selectedDevices.isNotEmpty(),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(0.85f).height(50.dp).testTag("batch_send_group_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text("گروهی", maxLines = 1)
                }
              }
            }
          }
        }

        item(key = "selection_header") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "انتخاب دستگاه‌های مقصد",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              TextButton(onClick = onSelectAll, modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.SelectAll, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_select_all))
              }
              if (selectedDevices.isNotEmpty()) {
                TextButton(onClick = onClearSelection, modifier = Modifier.height(48.dp)) {
                  Text(stringResource(R.string.action_clear_selection))
                }
              }
            }
          }
        }

        items(items = state.devices, key = { it.id }) { device ->
          val isSelected = device.id in state.selectedBatchDeviceIds
          val isSent = device.id in state.sentBatchDeviceIds
          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onToggleDevice(device.id) },
            shape = RoundedCornerShape(18.dp),
            color =
              if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
              else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleDevice(device.id) },
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (isSent) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = "ارسال شد",
                      tint = statusAccentColor(PowerStatus.ON),
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
                LtrMonoText(text = device.phoneNumber, fontSizeSp = 12)
              }
              StatusPill(status = device.statusEnum, showPulse = false, compact = true)
              IconButton(
                onClick = { onSendSingle(device) },
                modifier = Modifier.testTag("batch_single_send_${device.id}"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.action_send_sms),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}
