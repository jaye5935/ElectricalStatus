package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppSettings
import com.example.data.DeviceCategory
import com.example.data.DeviceEntity
import com.example.data.PowerStatus
import com.example.data.ReplyParseResult
import com.example.data.ReplyParser
import com.example.data.ThemeMode
import com.example.data.normalizePhoneNumber
import com.example.ui.theme.PowerTheme
import com.example.util.SmsIntentHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DeviceEditorSheet(
  initialDevice: DeviceEntity?,
  defaultCommand: String,
  defaultOnKeywords: String,
  defaultOffKeywords: String,
  onDismiss: () -> Unit,
  onSave: (DeviceEntity) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember(initialDevice) { mutableStateOf(initialDevice?.name.orEmpty()) }
  var phone by remember(initialDevice) { mutableStateOf(initialDevice?.phoneNumber.orEmpty()) }
  var location by remember(initialDevice) { mutableStateOf(initialDevice?.location.orEmpty()) }
  var category by remember(initialDevice) {
    mutableStateOf(initialDevice?.categoryEnum ?: DeviceCategory.PANEL)
  }
  var statusCommand by remember(initialDevice) {
    mutableStateOf(initialDevice?.statusCommand ?: defaultCommand)
  }
  var onKeywords by remember(initialDevice) {
    mutableStateOf(initialDevice?.onKeywords ?: defaultOnKeywords)
  }
  var offKeywords by remember(initialDevice) {
    mutableStateOf(initialDevice?.offKeywords ?: defaultOffKeywords)
  }
  var notes by remember(initialDevice) { mutableStateOf(initialDevice?.notes.orEmpty()) }
  var showAdvanced by remember { mutableStateOf(initialDevice != null) }
  var errorText by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (initialDevice == null) "افزودن دستگاه جدید" else "ویرایش دستگاه",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel))
        }
      }

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it
          errorText = null
        },
        label = { Text("نام دستگاه (مثلاً: تابلو برق باغ)") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("device_name_input"),
      )

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            errorText = null
          },
          label = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text("شماره سیم‌کارت دستگاه (مثلاً 0912...)")
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("device_phone_input"),
        )
      }

      OutlinedTextField(
        value = location,
        onValueChange = { location = it },
        label = { Text("موقعیت / آدرس (اختیاری)") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("device_location_input"),
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "نوع محل نصب",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DeviceCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.labelFa) },
              leadingIcon = {
                Icon(imageVector = cat.icon(), contentDescription = null, modifier = Modifier.size(18.dp))
              },
              shape = RoundedCornerShape(12.dp),
            )
          }
        }
      }

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        OutlinedTextField(
          value = statusCommand,
          onValueChange = { statusCommand = it },
          label = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text("متن پیامک استعلام وضعیت")
            }
          },
          supportingText = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text("مثال: STATUS یا *1# یا وضعیت برق")
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("device_command_input"),
        )
      }

      Surface(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { showAdvanced = !showAdvanced },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "کلمات تشخیص خودکار وصل / قطع",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Icon(
            imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
          )
        }
      }

      AnimatedVisibility(visible = showAdvanced) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = onKeywords,
            onValueChange = { onKeywords = it },
            label = { Text("کلمات نشانه برق وصل (با کاما جدا کنید)") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = offKeywords,
            onValueChange = { offKeywords = it },
            label = { Text("کلمات نشانه برق قطع (با کاما جدا کنید)") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("توضیحات تکمیلی (اختیاری)") },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      if (errorText != null) {
        Text(
          text = errorText.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(50.dp),
        ) {
          Text(stringResource(R.string.action_cancel))
        }
        Button(
          onClick = {
            val cleanPhone = normalizePhoneNumber(phone)
            when {
              name.trim().isEmpty() -> errorText = "لطفاً نام دستگاه را وارد کنید."
              cleanPhone.filter { it.isDigit() }.length < 7 ->
                errorText = "لطفاً یک شماره سیم‌کارت معتبر وارد کنید."
              else -> {
                val entity =
                  (initialDevice ?: DeviceEntity(name = name, phoneNumber = cleanPhone)).copy(
                    name = name.trim(),
                    phoneNumber = cleanPhone,
                    location = location.trim(),
                    category = category.name,
                    statusCommand = statusCommand.trim().ifEmpty { defaultCommand },
                    onKeywords = onKeywords.trim().ifEmpty { defaultOnKeywords },
                    offKeywords = offKeywords.trim().ifEmpty { defaultOffKeywords },
                    notes = notes.trim(),
                  )
                onSave(entity)
              }
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.4f).height(50.dp).testTag("save_device_button"),
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(R.string.action_save))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReplySheet(
  devices: List<DeviceEntity>,
  initialDeviceId: Long?,
  previewParse: (String, DeviceEntity?) -> ReplyParseResult,
  onDismiss: () -> Unit,
  onSaveReply: (DeviceEntity, String, PowerStatus?) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedDevice by remember(devices, initialDeviceId) {
    mutableStateOf(devices.firstOrNull { it.id == initialDeviceId } ?: devices.firstOrNull())
  }
  var dropdownExpanded by remember { mutableStateOf(false) }
  var replyText by remember { mutableStateOf("") }
  var manualOverride by remember { mutableStateOf<PowerStatus?>(null) }
  var autoMatchedHint by remember { mutableStateOf<String?>(null) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val parseResult by remember(replyText, selectedDevice) {
    derivedStateOf { previewParse(replyText, selectedDevice) }
  }
  val effectiveStatus = manualOverride ?: parseResult.status

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "ثبت پاسخ پیامکی دستگاه",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "پیامک دریافتی از دستگاه را وارد یا جایگذاری کنید",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel))
        }
      }

      if (devices.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "ابتدا حداقل یک دستگاه ثبت کنید تا بتوانید پاسخ آن را اضافه کنید.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        ExposedDropdownMenuBox(
          expanded = dropdownExpanded,
          onExpandedChange = { dropdownExpanded = it },
        ) {
          OutlinedTextField(
            value =
              selectedDevice?.let { "${it.name}  (${it.phoneNumber})" } ?: "انتخاب دستگاه",
            onValueChange = {},
            readOnly = true,
            label = { Text("انتخاب دستگاه") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
          )
          ExposedDropdownMenu(
            expanded = dropdownExpanded,
            onDismissRequest = { dropdownExpanded = false },
          ) {
            devices.forEach { device ->
              DropdownMenuItem(
                text = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(device.name, fontWeight = FontWeight.SemiBold)
                    LtrMonoText(device.phoneNumber, fontSizeSp = 12)
                  }
                },
                onClick = {
                  selectedDevice = device
                  autoMatchedHint = null
                  dropdownExpanded = false
                },
              )
            }
          }
        }

        if (autoMatchedHint != null) {
          Text(
            text = autoMatchedHint.orEmpty(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        OutlinedTextField(
          value = replyText,
          onValueChange = {
            replyText = it
            validationError = null
            val matched = ReplyParser.findMatchingDeviceByText(it, devices)
            if (matched != null && matched.id != selectedDevice?.id) {
              selectedDevice = matched
              autoMatchedHint = "دستگاه «${matched.name}» از روی شماره داخل متن تشخیص داده شد."
            }
          },
          label = { Text("متن پیامک دریافت‌شده از دستگاه") },
          placeholder = { Text("مثال: برق وصل است / POWER OFF / OK") },
          minLines = 3,
          maxLines = 6,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("reply_text_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              val clip = SmsIntentHelper.readFromClipboard(context)
              if (clip.isNotBlank()) {
                replyText = clip
                validationError = null
                val matched = ReplyParser.findMatchingDeviceByText(clip, devices)
                if (matched != null) {
                  selectedDevice = matched
                  autoMatchedHint = "دستگاه «${matched.name}» از روی شماره داخل متن انتخاب شد."
                }
              }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("paste_reply_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentPaste,
              contentDescription = stringResource(R.string.cd_paste_clipboard),
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("جایگذاری از حافظه")
          }
          if (replyText.isNotBlank()) {
            TextButton(
              onClick = {
                replyText = ""
                manualOverride = null
                autoMatchedHint = null
              },
              modifier = Modifier.height(48.dp),
            ) {
              Text("پاک کردن")
            }
          }
        }

        // Live Detection Preview Card
        AnimatedVisibility(visible = replyText.isNotBlank() || manualOverride != null) {
          val accent = statusAccentColor(effectiveStatus)
          val container = statusContainerColor(effectiveStatus)
          val content = statusContentColor(effectiveStatus)
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = container,
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = effectiveStatus.icon(),
                  contentDescription = null,
                  tint = accent,
                  modifier = Modifier.size(26.dp),
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = if (manualOverride != null) "انتخاب دستی شما" else "تشخیص خودکار وضعیت",
                    style = MaterialTheme.typography.labelSmall,
                    color = content.copy(alpha = 0.85f),
                  )
                }
                Text(
                  text = effectiveStatus.labelFa,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = content,
                )
                if (manualOverride == null && parseResult.matchedKeyword.isNotEmpty()) {
                  Text(
                    text = "کلمه کلیدی شناسایی‌شده: «${parseResult.matchedKeyword}»",
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.85f),
                  )
                } else if (effectiveStatus == PowerStatus.UNKNOWN) {
                  Text(
                    text = "کلمه کلیدی معتبری پیدا نشد؛ می‌توانید وضعیت را دستی انتخاب کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = content.copy(alpha = 0.85f),
                  )
                }
              }
            }
          }
        }

        // Manual override chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "تعیین یا اصلاح دستی وضعیت (اختیاری)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(PowerStatus.ON, PowerStatus.OFF, PowerStatus.UNKNOWN).forEach { st ->
              val isSelected = manualOverride == st
              val accent = statusAccentColor(st)
              val container = statusContainerColor(st)
              FilterChip(
                selected = isSelected,
                onClick = { manualOverride = if (isSelected) null else st },
                label = { Text(st.shortLabelFa, maxLines = 1) },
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
                    selectedContainerColor = container,
                    selectedLabelColor = accent,
                    selectedLeadingIconColor = accent,
                  ),
                modifier = Modifier.weight(1f).height(48.dp),
              )
            }
          }
        }

        if (validationError != null) {
          Text(
            text = validationError.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp),
          ) {
            Text(stringResource(R.string.action_cancel))
          }
          Button(
            onClick = {
              val device = selectedDevice
              val trimmed = replyText.trim()
              when {
                device == null -> validationError = "لطفاً یک دستگاه انتخاب کنید."
                trimmed.isEmpty() && manualOverride == null ->
                  validationError = "متن پاسخ دستگاه را وارد یا وضعیت را انتخاب کنید."
                else -> {
                  val finalMsg =
                    trimmed.ifEmpty {
                      "ثبت دستی وضعیت: ${manualOverride?.labelFa ?: PowerStatus.UNKNOWN.labelFa}"
                    }
                  onSaveReply(device, finalMsg, manualOverride)
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor =
                  when (effectiveStatus) {
                    PowerStatus.ON -> PowerTheme.statusColors.on
                    PowerStatus.OFF -> PowerTheme.statusColors.off
                    PowerStatus.UNKNOWN -> MaterialTheme.colorScheme.primary
                  }
              ),
            modifier = Modifier.weight(1.4f).height(50.dp).testTag("save_reply_button"),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("ثبت و به‌روزرسانی")
          }
        }
      }
    }
  }
}

@Composable
fun SettingsDialog(
  settings: AppSettings,
  onDismiss: () -> Unit,
  onSave: (AppSettings) -> Unit,
) {
  var defaultCommand by remember(settings) { mutableStateOf(settings.defaultCommand) }
  var onKeywords by remember(settings) { mutableStateOf(settings.defaultOnKeywords) }
  var offKeywords by remember(settings) { mutableStateOf(settings.defaultOffKeywords) }
  var themeMode by remember(settings) { mutableStateOf(settings.themeMode) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.92f),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "تنظیمات برنامه",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel))
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("ظاهر برنامه", style = MaterialTheme.typography.labelLarge)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEach { mode ->
              FilterChip(
                selected = themeMode == mode,
                onClick = { themeMode = mode },
                label = { Text(mode.labelFa, maxLines = 1) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          OutlinedTextField(
            value = defaultCommand,
            onValueChange = { defaultCommand = it },
            label = {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text("فرمان پیش‌فرض استعلام")
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedTextField(
          value = onKeywords,
          onValueChange = { onKeywords = it },
          label = { Text("کلمات پیش‌فرض برق وصل") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = offKeywords,
          onValueChange = { offKeywords = it },
          label = { Text("کلمات پیش‌فرض برق قطع") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Rounded.Shield,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.offline_notice_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.offline_notice_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(stringResource(R.string.action_cancel))
          }
          Button(
            onClick = {
              onSave(
                AppSettings(
                  defaultCommand = defaultCommand.trim().ifEmpty { "STATUS" },
                  defaultOnKeywords = onKeywords.trim().ifEmpty { DeviceEntity.DEFAULT_ON_KEYWORDS },
                  defaultOffKeywords = offKeywords.trim().ifEmpty { DeviceEntity.DEFAULT_OFF_KEYWORDS },
                  themeMode = themeMode,
                )
              )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1.3f).height(48.dp).testTag("save_settings_button"),
          ) {
            Text(stringResource(R.string.action_save))
          }
        }
      }
    }
  }
}
