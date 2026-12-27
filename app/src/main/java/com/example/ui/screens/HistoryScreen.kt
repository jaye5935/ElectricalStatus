package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LogType
import com.example.data.PowerLogEntity
import com.example.ui.HistoryFilter
import com.example.ui.PowerUiState
import com.example.ui.components.LtrMonoText
import com.example.ui.components.StatusPill
import com.example.ui.components.icon
import com.example.ui.components.statusAccentColor
import com.example.ui.components.statusContainerColor
import com.example.util.TimeFormatter

@Composable
fun HistoryScreen(
  state: PowerUiState,
  onFilterChange: (HistoryFilter) -> Unit,
  onDeviceFilterChange: (Long?) -> Unit,
  onAddReplyClick: () -> Unit,
  onDeleteLog: (Long) -> Unit,
  onClearAllLogs: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Prominent quick-add device reply banner
      item(key = "add_reply_cta_card") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "پاسخ جدید از دستگاه دریافت کرده‌اید؟",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "متن پیامک دستگاه را وارد یا از حافظه جایگذاری کنید تا وصل یا قطع بودن برق به‌صورت خودکار تشخیص داده و ثبت شود.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
              onClick = onAddReplyClick,
              enabled = state.devices.isNotEmpty(),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("history_add_reply_button"),
            ) {
              Icon(Icons.Rounded.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = if (state.devices.isNotEmpty()) "افزودن پاسخ دستگاه" else "ابتدا یک دستگاه ثبت کنید",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      if (state.logs.isNotEmpty()) {
        item(key = "history_filters") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            HistoryFilter.entries.forEach { filter ->
              FilterChip(
                selected = state.historyFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(filter.labelFa) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
              )
            }
          }
        }

        if (state.devices.size > 1) {
          item(key = "history_device_filters") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FilterChip(
                selected = state.historyDeviceFilterId == null,
                onClick = { onDeviceFilterChange(null) },
                label = { Text("همه دستگاه‌ها") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
              )
              state.devices.forEach { device ->
                FilterChip(
                  selected = state.historyDeviceFilterId == device.id,
                  onClick = {
                    onDeviceFilterChange(if (state.historyDeviceFilterId == device.id) null else device.id)
                  },
                  label = { Text(device.name, maxLines = 1) },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.height(48.dp),
                )
              }
            }
          }
        }

        item(key = "history_header_row") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "گزارش‌ها (${state.filteredLogs.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = onClearAllLogs, modifier = Modifier.height(48.dp)) {
              Text("پاک کردن همه", color = MaterialTheme.colorScheme.error)
            }
          }
        }
      }

      if (state.filteredLogs.isEmpty()) {
        item(key = "empty_history") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp),
              )
              Text(
                text = stringResource(R.string.empty_history_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.empty_history_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(items = state.filteredLogs, key = { it.id }) { log ->
          PowerLogCard(log = log, onDelete = { onDeleteLog(log.id) })
        }
      }
    }
  }
}

@Composable
fun PowerLogCard(
  log: PowerLogEntity,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSent = log.typeEnum == LogType.COMMAND_SENT
  val iconVec =
    when (log.typeEnum) {
      LogType.COMMAND_SENT -> Icons.AutoMirrored.Rounded.Send
      LogType.DEVICE_REPLY -> log.statusEnum.icon()
      LogType.MANUAL_UPDATE -> Icons.Rounded.EditNote
    }
  val iconTint =
    if (isSent) MaterialTheme.colorScheme.primary else statusAccentColor(log.statusEnum)
  val iconBg =
    if (isSent) MaterialTheme.colorScheme.primaryContainer
    else statusContainerColor(log.statusEnum)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = iconVec, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = log.deviceNameSnapshot,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${log.typeEnum.labelFa} • ${TimeFormatter.formatExact(log.timestamp)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (!isSent) {
            StatusPill(status = log.statusEnum, showPulse = false, compact = true)
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = log.messageText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LtrMonoText(text = log.phoneSnapshot, fontSizeSp = 11)
          if (log.matchedKeyword.isNotEmpty()) {
            Text(
              text = "• کلیدواژه: «${log.matchedKeyword}»",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          } else if (log.wasManuallyOverridden) {
            Text(
              text = "• ثبت دستی",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = stringResource(R.string.action_delete),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
