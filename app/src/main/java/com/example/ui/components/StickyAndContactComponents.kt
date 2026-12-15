package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GradeCalculatorLogic
import com.example.data.MentionTier

private val StickySummaryShape = RoundedCornerShape(22.dp)
private val ContactIconShape = RoundedCornerShape(14.dp)
private val ContactBadgeShape = RoundedCornerShape(12.dp)
private val InstagramGradientBrush =
  Brush.linearGradient(
    colors =
      listOf(
        Color(0xFFF58529),
        Color(0xFFDD2A7B),
        Color(0xFF8134AF),
        Color(0xFF515BD4),
      ),
  )

@Composable
fun StickyLiveResultBar(
  finalAverage: Double,
  formattedFinalAverage: String,
  ratioFloat: Float,
  percentageText: String,
  maxScoreInt: Int,
  mentionTier: MentionTier,
  hasAnyInput: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val accentColor = if (hasAnyInput) mentionAccentColor(mentionTier) else colorScheme.primary
  val trackColor = colorScheme.surfaceVariant
  val dialBgColor = colorScheme.surface

  val animatedProgressState =
    animateFloatAsState(
      targetValue = ratioFloat,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "sticky_gauge_sweep",
    )
  val animatedAverage =
    animateFloatAsState(
      targetValue = if (hasAnyInput) finalAverage.toFloat() else 0f,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "sticky_avg_roll",
    )
  val displayedAverage =
    if (hasAnyInput) {
      GradeCalculatorLogic.formatScore(animatedAverage.value.toDouble())
    } else {
      formattedFinalAverage
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("sticky_result_bar"),
    color = colorScheme.surface.copy(alpha = 0.97f),
    shadowElevation = 10.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(color = colorScheme.outline)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 960.dp)
            .align(Alignment.CenterHorizontally)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(
                  if (hasAnyInput) accentColor else colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                ),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.sticky_live_scale_format, maxScoreInt),
              style = MaterialTheme.typography.labelSmall,
              color = colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (hasAnyInput) {
                  "${mentionTier.stickyText} • $percentageText"
                } else {
                  mentionTier.stickyText
                },
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = if (hasAnyInput) accentColor else colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Box(
          modifier =
            Modifier
              .size(56.dp)
              .drawWithCache {
                val strokeWidth = 4.5.dp.toPx()
                val safeInset = 3.dp.toPx()
                val diameter = (size.minDimension - safeInset * 2f).coerceAtLeast(1f)
                val radius = diameter / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val arcTopLeft = Offset(center.x - radius, center.y - radius)
                val arcSize = Size(diameter, diameter)
                val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                onDrawBehind {
                  drawCircle(color = dialBgColor, radius = radius - strokeWidth * 0.45f, center = center)
                  drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = stroke,
                  )
                  val progress = animatedProgressState.value
                  if (progress > 0f) {
                    drawArc(
                      color = accentColor,
                      startAngle = -90f,
                      sweepAngle = 360f * progress,
                      useCenter = false,
                      topLeft = arcTopLeft,
                      size = arcSize,
                      style = stroke,
                    )
                  }
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = displayedAverage,
            fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            color = if (hasAnyInput) accentColor else colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 4.dp).testTag("sticky_average_text"),
          )
        }
      }
    }
  }
}

@Composable
fun DeveloperContactCard(
  onOpenInstagram: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val colorScheme = MaterialTheme.colorScheme

  Surface(
    onClick = {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onOpenInstagram()
    },
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("instagram_contact_button"),
    shape = StickySummaryShape,
    color = colorScheme.surface,
    border = BorderStroke(1.dp, colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f).padding(end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(44.dp)
              .clip(ContactIconShape)
              .background(brush = InstagramGradientBrush),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.size(22.dp)) {
            val stroke = 2.dp.toPx()
            drawRoundRect(
              color = Color.White,
              topLeft = Offset(stroke * 0.5f, stroke * 0.5f),
              size = Size(size.width - stroke, size.height - stroke),
              cornerRadius = CornerRadius(size.width * 0.28f, size.width * 0.28f),
              style = Stroke(width = stroke),
            )
            drawCircle(
              color = Color.White,
              radius = size.minDimension * 0.23f,
              style = Stroke(width = stroke),
            )
            drawCircle(
              color = Color.White,
              radius = stroke * 0.65f,
              center = Offset(size.width * 0.74f, size.height * 0.26f),
            )
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.developer_contact_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.developer_contact_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        modifier =
          Modifier
            .clip(ContactBadgeShape)
            .background(brush = InstagramGradientBrush)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = stringResource(R.string.developer_instagram_handle),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
          contentDescription = stringResource(R.string.cd_instagram_contact),
          tint = Color.White,
          modifier = Modifier.size(15.dp),
        )
      }
    }
  }
}
