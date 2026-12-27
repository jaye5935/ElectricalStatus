package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeviceCategory
import com.example.data.PowerStatus
import com.example.ui.DashboardStats
import com.example.ui.theme.HeroDeepEnd
import com.example.ui.theme.HeroDeepStart
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PowerTheme
import com.example.ui.theme.StatusOffDark
import com.example.ui.theme.StatusOnDark
import com.example.ui.theme.StatusUnknownDark

fun DeviceCategory.icon(): ImageVector =
  when (this) {
    DeviceCategory.PANEL -> Icons.Rounded.ElectricalServices
    DeviceCategory.HOME -> Icons.Rounded.Home
    DeviceCategory.GARDEN -> Icons.Rounded.Park
    DeviceCategory.WORKSHOP -> Icons.Rounded.Factory
    DeviceCategory.WELL -> Icons.Rounded.WaterDrop
    DeviceCategory.COLD_STORAGE -> Icons.Rounded.AcUnit
    DeviceCategory.OFFICE -> Icons.Rounded.Business
    DeviceCategory.OTHER -> Icons.Rounded.Router
  }

fun PowerStatus.icon(): ImageVector =
  when (this) {
    PowerStatus.ON -> Icons.Rounded.Bolt
    PowerStatus.OFF -> Icons.Rounded.PowerOff
    PowerStatus.UNKNOWN -> Icons.Rounded.HelpOutline
  }

@Composable
fun statusAccentColor(status: PowerStatus): Color {
  val colors = PowerTheme.statusColors
  return when (status) {
    PowerStatus.ON -> colors.on
    PowerStatus.OFF -> colors.off
    PowerStatus.UNKNOWN -> colors.unknown
  }
}

@Composable
fun statusContainerColor(status: PowerStatus): Color {
  val colors = PowerTheme.statusColors
  return when (status) {
    PowerStatus.ON -> colors.onContainer
    PowerStatus.OFF -> colors.offContainer
    PowerStatus.UNKNOWN -> colors.unknownContainer
  }
}

@Composable
fun statusContentColor(status: PowerStatus): Color {
  val colors = PowerTheme.statusColors
  return when (status) {
    PowerStatus.ON -> colors.onContent
    PowerStatus.OFF -> colors.offContent
    PowerStatus.UNKNOWN -> colors.unknownContent
  }
}

@Composable
fun StatusPill(
  status: PowerStatus,
  modifier: Modifier = Modifier,
  showPulse: Boolean = true,
  compact: Boolean = false,
) {
  val accent = statusAccentColor(status)
  val container = statusContainerColor(status)
  val content = statusContentColor(status)

  val shouldAnimate = showPulse && status != PowerStatus.UNKNOWN
  val pulseAlpha =
    if (shouldAnimate) {
      val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
      val animated by
        infiniteTransition.animateFloat(
          initialValue = 1f,
          targetValue = 0.35f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = if (status == PowerStatus.OFF) 750 else 1200, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "pulse_alpha",
        )
      animated
    } else {
      1f
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = container,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
  ) {
    Row(
      modifier =
        Modifier.padding(
          horizontal = if (compact) 8.dp else 11.dp,
          vertical = if (compact) 4.dp else 6.dp,
        ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(if (compact) 7.dp else 8.dp)
            .alpha(pulseAlpha)
            .clip(CircleShape)
            .background(accent)
      )
      Text(
        text = if (compact) status.shortLabelFa else status.labelFa,
        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = content,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun LtrMonoText(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  fontSizeSp: Int = 13,
  fontWeight: FontWeight = FontWeight.Medium,
  maxLines: Int = 1,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Text(
      text = text,
      modifier = modifier,
      color = color,
      fontFamily = JetBrainsMonoFontFamily,
      fontSize = fontSizeSp.sp,
      fontWeight = fontWeight,
      maxLines = maxLines,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun DeviceAvatar(
  category: DeviceCategory,
  status: PowerStatus,
  modifier: Modifier = Modifier,
  sizeDp: Int = 46,
) {
  val accent = statusAccentColor(status)
  val container = statusContainerColor(status)
  Box(
    modifier =
      modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(container),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = category.icon(),
      contentDescription = stringResource(R.string.cd_device_icon),
      tint = accent,
      modifier = Modifier.size((sizeDp * 0.52f).dp),
    )
  }
}

@Composable
fun HeroSummaryBanner(
  stats: DashboardStats,
  modifier: Modifier = Modifier,
) {
  val previewPainter =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_hero_grid_1798388828992)
    } else {
      null
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    tonalElevation = 4.dp,
    shadowElevation = 2.dp,
    color = HeroDeepStart,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(174.dp),
    ) {
      AsyncImage(
        model = R.drawable.img_hero_grid_1798388828992,
        contentDescription = stringResource(R.string.cd_hero_banner),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(0.62f),
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    HeroDeepStart.copy(alpha = 0.25f),
                    HeroDeepStart.copy(alpha = 0.78f),
                    HeroDeepEnd.copy(alpha = 0.92f),
                  )
              )
            )
      )
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "وضعیت لحظه‌ای برق دستگاه‌ها",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (stats.total == 0) "آماده ثبت دستگاه جدید • آفلاین"
                else "مجموع ${stats.total} دستگاه سیم‌کارتی ثبت‌شده",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.74f),
            )
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(StatusOnDark)
              )
              Text(
                text = "آفلاین",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HeroStatTile(
            label = "برق وصل",
            count = stats.onCount,
            accent = StatusOnDark,
            modifier = Modifier.weight(1f),
          )
          HeroStatTile(
            label = "برق قطع",
            count = stats.offCount,
            accent = StatusOffDark,
            modifier = Modifier.weight(1f),
          )
          HeroStatTile(
            label = "نامشخص",
            count = stats.unknownCount,
            accent = StatusUnknownDark,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun HeroStatTile(
  label: String,
  count: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = Color.White.copy(alpha = 0.09f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(7.dp)
              .clip(CircleShape)
              .background(accent)
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.85f),
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
    }
  }
}

@Composable
fun EmptyDevicesView(
  onAddFirstDevice: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val previewPainter =
    if (LocalInspectionMode.current) {
      painterResource(R.drawable.img_empty_devices_1798388829498)
    } else {
      null
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AsyncImage(
        model = R.drawable.img_empty_devices_1798388829498,
        contentDescription = stringResource(R.string.cd_empty_illustration),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .fillMaxWidth(0.72f)
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(18.dp)),
      )
      Text(
        text = stringResource(R.string.empty_devices_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.empty_devices_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onAddFirstDevice,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.testTag("empty_add_device_button").height(50.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.empty_devices_cta),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
