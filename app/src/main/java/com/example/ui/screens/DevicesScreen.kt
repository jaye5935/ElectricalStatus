package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceEntity
import com.example.data.PowerStatus
import com.example.ui.PowerUiState
import com.example.ui.StatusFilter
import com.example.ui.components.DeviceAvatar
import com.example.ui.components.EmptyDevicesView
import com.example.ui.components.HeroSummaryBanner
import com.example.ui.components.LtrMonoText
import com.example.ui.components.StatusPill
import com.example.ui.components.statusAccentColor
import com.example.ui.components.statusContainerColor
import com.example.util.TimeFormatter

@Composable
fun DevicesScreen(
  state: PowerUiState,
  onSearchChange: (String) -> Unit,
  onFilterChange: (StatusFilter) -> Unit,
  onAddDevice: () -> Unit,
  onOpenDetail: (Long) -> Unit,
  onSendStatusSms: (DeviceEntity) -> Unit,
  onOpenAddReply: (Long) -> Unit,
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
      item(key = "hero_banner") {
        HeroSummaryBanner(stats = state.stats)
      }

      if (state.devices.isNotEmpty()) {
        item(key = "search_bar") {
          OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("جستجو در نام، شماره یا موقعیت دستگاه...") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            trailingIcon = {
              if (state.searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_clear_search),
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("devices_search_input"),
          )
        }

        item(key = "filter_chips") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatusFilter.entries.forEach { filter ->
              val count =
                when (filter) {
                  StatusFilter.ALL -> state.stats.total
                  StatusFilter.ON -> state.stats.onCount
                  StatusFilter.OFF -> state.stats.offCount
                  StatusFilter.UNKNOWN -> state.stats.unknownCount
                }
              val chipAccent =
                when (filter) {
                  StatusFilter.ALL -> MaterialTheme.colorScheme.primary
                  StatusFilter.ON -> statusAccentColor(PowerStatus.ON)
                  StatusFilter.OFF -> statusAccentColor(PowerStatus.OFF)
                  StatusFilter.UNKNOWN -> statusAccentColor(PowerStatus.UNKNOWN)
                }
              val chipContainer =
                when (filter) {
                  StatusFilter.ALL -> MaterialTheme.colorScheme.primaryContainer
                  StatusFilter.ON -> statusContainerColor(PowerStatus.ON)
                  StatusFilter.OFF -> statusContainerColor(PowerStatus.OFF)
                  StatusFilter.UNKNOWN -> statusContainerColor(PowerStatus.UNKNOWN)
                }
              FilterChip(
                selected = state.statusFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text("${filter.labelFa} ($count)") },
                shape = RoundedCornerShape(12.dp),
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = chipContainer,
                    selectedLabelColor = chipAccent,
                  ),
                modifier = Modifier.height(48.dp).testTag("filter_chip_${filter.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (state.devices.isEmpty()) {
        item(key = "empty_devices") {
          Spacer(modifier = Modifier.height(4.dp))
          EmptyDevicesView(onAddFirstDevice = onAddDevice)
        }
      } else if (state.filteredDevices.isEmpty()) {
        item(key = "no_matches") {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "دستگاهی با این فیلتر پیدا نشد",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "عبارت جستجو را تغییر دهید یا فیلتر «همه» را انتخاب کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(items = state.filteredDevices, key = { it.id }) { device ->
          DeviceStatusCard(
            device = device,
            onClick = { onOpenDetail(device.id) },
            onSendStatus = { onSendStatusSms(device) },
            onLogReply = { onOpenAddReply(device.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun DeviceStatusCard(
  device: DeviceEntity,
  onClick: () -> Unit,
  onSendStatus: () -> Unit,
  onLogReply: () -> Unit,
) {
  val status = device.statusEnum
  val accent = statusAccentColor(status)

  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("device_card_${device.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border =
      BorderStroke(
        width = if (status == PowerStatus.OFF) 1.5.dp else 1.dp,
        color =
          if (status == PowerStatus.OFF) accent.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Subtle top status accent strip for OFF/ON clarity
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.5.dp)
            .background(accent.copy(alpha = if (status == PowerStatus.UNKNOWN) 0.45f else 0.9f))
      )

      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DeviceAvatar(category = device.categoryEnum, status = status, sizeDp = 46)

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = device.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.SimCard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              LtrMonoText(text = device.phoneNumber, fontSizeSp = 12)
            }
          }

          StatusPill(status = status, compact = true)
        }

        if (device.location.isNotBlank() || device.lastReplyAt != null || device.lastSentAt != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (device.location.isNotBlank()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f, fill = false),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocationOn,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = device.location,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text =
                  when {
                    device.lastReplyAt != null -> "پاسخ: ${TimeFormatter.formatRelativeFa(device.lastReplyAt)}"
                    device.lastSentAt != null -> "استعلام: ${TimeFormatter.formatRelativeFa(device.lastSentAt)}"
                    else -> "هنوز استعلام نشده"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        AnimatedVisibility(visible = device.lastReplyText.isNotBlank()) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          ) {
            Text(
              text = "آخرین پاسخ: ${device.lastReplyText}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onSendStatus,
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("send_status_btn_${device.id}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("استعلام پیامکی", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }

          OutlinedButton(
            onClick = onLogReply,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f).height(48.dp).testTag("log_reply_btn_${device.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddComment,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("ثبت پاسخ", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }
  }
}
