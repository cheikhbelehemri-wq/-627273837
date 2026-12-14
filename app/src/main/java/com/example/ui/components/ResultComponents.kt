package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.EducationCycle
import com.example.data.GradeInsights
import com.example.data.MentionTier
import com.example.ui.SubjectCardUiState
import com.example.ui.theme.HeaderBadgeAmber
import com.example.ui.theme.MentionExcellenceBgDark
import com.example.ui.theme.MentionExcellenceBgLight
import com.example.ui.theme.MentionExcellenceColor
import com.example.ui.theme.MentionFailBgDark
import com.example.ui.theme.MentionFailBgLight
import com.example.ui.theme.MentionFailColor
import com.example.ui.theme.MentionGoodBgDark
import com.example.ui.theme.MentionGoodBgLight
import com.example.ui.theme.MentionGoodColor
import com.example.ui.theme.MentionPassBgDark
import com.example.ui.theme.MentionPassBgLight
import com.example.ui.theme.MentionPassColor
import com.example.ui.theme.MentionVeryGoodBgDark
import com.example.ui.theme.MentionVeryGoodBgLight
import com.example.ui.theme.MentionVeryGoodColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SummaryCardShape = RoundedCornerShape(22.dp)
private val ChartCardShape = RoundedCornerShape(24.dp)
private val ResultCardShape = RoundedCornerShape(28.dp)
private val InsightsPanelShape = RoundedCornerShape(18.dp)
private val IconContainerShape = RoundedCornerShape(10.dp)
private val ContactIconShape = RoundedCornerShape(14.dp)
private val ContactBadgeShape = RoundedCornerShape(12.dp)
private val PassThresholdDashEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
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
private fun mentionAccentColor(tier: MentionTier): Color =
  when (tier) {
    MentionTier.WAITING -> MaterialTheme.colorScheme.onSurfaceVariant
    MentionTier.EXCELLENCE -> MentionExcellenceColor
    MentionTier.VERY_GOOD -> MentionVeryGoodColor
    MentionTier.GOOD -> MentionGoodColor
    MentionTier.PASS -> MentionPassColor
    MentionTier.FAIL -> MentionFailColor
  }

@Composable
private fun mentionContainerTint(tier: MentionTier, isDark: Boolean): Color =
  when (tier) {
    MentionTier.WAITING -> MaterialTheme.colorScheme.surface
    MentionTier.EXCELLENCE -> if (isDark) MentionExcellenceBgDark else MentionExcellenceBgLight
    MentionTier.VERY_GOOD -> if (isDark) MentionVeryGoodBgDark else MentionVeryGoodBgLight
    MentionTier.GOOD -> if (isDark) MentionGoodBgDark else MentionGoodBgLight
    MentionTier.PASS -> if (isDark) MentionPassBgDark else MentionPassBgLight
    MentionTier.FAIL -> if (isDark) MentionFailBgDark else MentionFailBgLight
  }

@Composable
fun TotalsSummaryCard(
  totalCoeff: Int,
  formattedTotalPoints: String,
  enteredCount: Int,
  totalSubjectsCount: Int,
  modifier: Modifier = Modifier,
) {
  val coeffScale = remember { Animatable(1f) }
  LaunchedEffect(totalCoeff) {
    coeffScale.animateTo(1.14f, animationSpec = tween(120))
    coeffScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
  }

  val colorScheme = MaterialTheme.colorScheme
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = SummaryCardShape,
    color = colorScheme.surface,
    border = BorderStroke(1.dp, colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 12.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = stringResource(R.string.label_total_coeff),
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = totalCoeff.toString(),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = colorScheme.primary,
          modifier =
            Modifier
              .graphicsLayer {
                scaleX = coeffScale.value
                scaleY = coeffScale.value
              }
              .testTag("total_coeff_value"),
        )
      }

      VerticalDivider(
        modifier = Modifier.height(32.dp),
        color = colorScheme.outline,
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = stringResource(R.string.label_total_points),
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = formattedTotalPoints,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = colorScheme.onSurface,
          modifier = Modifier.testTag("total_points_value"),
        )
      }

      VerticalDivider(
        modifier = Modifier.height(32.dp),
        color = colorScheme.outline,
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = stringResource(R.string.label_entered_subjects),
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "$enteredCount / $totalSubjectsCount",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
fun SubjectPerformanceChartCard(
  enteredSubjects: List<SubjectCardUiState>,
  hasAnyInput: Boolean,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  AnimatedVisibility(
    visible = hasAnyInput && enteredSubjects.isNotEmpty(),
    enter = fadeIn(tween(220)) + expandVertically(),
    exit = fadeOut(tween(160)) + shrinkVertically(),
  ) {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = ChartCardShape,
      color = colorScheme.surface,
      border = BorderStroke(1.dp, colorScheme.outline),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(32.dp)
                .clip(IconContainerShape)
                .background(colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = stringResource(R.string.performance_chart_title),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val trackOutline = colorScheme.outlineVariant
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
          enteredSubjects.forEach { sub ->
            val barColor = if (sub.isPassing) colorScheme.secondary else colorScheme.error
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = sub.definition.name,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(108.dp),
              )

              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant)
                    .drawBehind {
                      val passX = size.width * 0.5f
                      drawLine(
                        color = trackOutline,
                        start = Offset(passX, 0f),
                        end = Offset(passX, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PassThresholdDashEffect,
                      )
                    },
              ) {
                if (sub.progressFraction > 0f) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth(sub.progressFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barColor),
                  )
                }
              }

              Text(
                text = sub.formattedAverage,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = barColor,
                textAlign = TextAlign.End,
                modifier = Modifier.width(44.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FinalResultCard(
  cycle: EducationCycle,
  levelName: String,
  maxScoreInt: Int,
  formattedFinalAverage: String,
  mentionTier: MentionTier,
  gradeInsights: GradeInsights,
  hasAnyInput: Boolean,
  isDark: Boolean,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val accentColor = mentionAccentColor(mentionTier)
  val tintBg = mentionContainerTint(mentionTier, isDark)
  val headerTint =
    if (hasAnyInput) {
      tintBg.copy(alpha = if (isDark) 0.42f else 0.88f)
    } else {
      colorScheme.surface
    }
  val borderColor =
    if (hasAnyInput) accentColor.copy(alpha = 0.55f) else colorScheme.outline

  // Draw-phase-only animation state: avoids recomposing Text/Column while gauge sweeps
  val animatedProgressState =
    animateFloatAsState(
      targetValue = gradeInsights.ratioFloat,
      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
      label = "gauge_sweep",
    )

  // One-shot sparkle burst animation when achieving Excellence
  val sparkleProgress = remember { Animatable(0f) }
  LaunchedEffect(mentionTier) {
    if (mentionTier == MentionTier.EXCELLENCE) {
      sparkleProgress.snapTo(0f)
      sparkleProgress.animateTo(1f, animationSpec = tween(760, easing = FastOutSlowInEasing))
    } else {
      sparkleProgress.snapTo(0f)
    }
  }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("final_result_card"),
    shape = ResultCardShape,
    color = colorScheme.surface,
    border = BorderStroke(1.5.dp, borderColor),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .drawWithCache {
            val bgBrush = Brush.verticalGradient(colors = listOf(headerTint, colorScheme.surface))
            val glowCenter = Offset(size.width * 0.5f, size.height * 0.28f)
            val glowRadius = (size.width * 0.45f).coerceAtLeast(1f)
            val glowBrush =
              Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.14f), Color.Transparent),
                center = glowCenter,
                radius = glowRadius,
              )
            onDrawBehind {
              drawRect(brush = bgBrush)
              if (hasAnyInput) {
                drawCircle(brush = glowBrush, radius = glowRadius, center = glowCenter)
              }
            }
          }
          .padding(horizontal = 20.dp, vertical = 22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier
            .clip(CircleShape)
            .background(colorScheme.primaryContainer)
            .padding(horizontal = 14.dp, vertical = 5.dp),
      ) {
        Text(
          text = "${cycle.displayName} — $levelName",
          style = MaterialTheme.typography.labelSmall,
          color = colorScheme.onPrimaryContainer,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Redesigned Circular Average Gauge: zero clipping, inner dial face, 50% pass tick, centered typography
      val trackColor = colorScheme.surfaceVariant
      val primaryArcColor = colorScheme.primary
      val surfaceDotInner = colorScheme.surface
      val passTickColor = colorScheme.outlineVariant

      Box(
        modifier =
          Modifier
            .size(204.dp)
            .drawWithCache {
              val strokeWidth = 13.dp.toPx()
              val safeInset = 18.dp.toPx()
              val diameter = (size.minDimension - safeInset * 2f).coerceAtLeast(1f)
              val radius = diameter / 2f
              val center = Offset(size.width / 2f, size.height / 2f)
              val arcTopLeft = Offset(center.x - radius, center.y - radius)
              val arcSize = Size(diameter, diameter)
              val trackStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
              val haloStroke = Stroke(width = strokeWidth + 7.dp.toPx(), cap = StrokeCap.Round)
              val arcGradient =
                Brush.sweepGradient(
                  colors = listOf(primaryArcColor, accentColor, accentColor),
                  center = center,
                )
              val tickInner = Offset(center.x, center.y + radius - strokeWidth * 0.65f)
              val tickOuter = Offset(center.x, center.y + radius + strokeWidth * 0.65f)

              onDrawBehind {
                // Background track ring
                drawArc(
                  color = trackColor,
                  startAngle = -90f,
                  sweepAngle = 360f,
                  useCenter = false,
                  topLeft = arcTopLeft,
                  size = arcSize,
                  style = trackStroke,
                )

                // Subtle 50% passing threshold tick at the bottom (180 deg from top)
                drawLine(
                  color = passTickColor,
                  start = tickInner,
                  end = tickOuter,
                  strokeWidth = 2.dp.toPx(),
                  cap = StrokeCap.Round,
                )

                val progress = animatedProgressState.value
                if (progress > 0f) {
                  val sweep = 360f * progress

                  // Soft outer halo glow within safe inset bounds
                  drawArc(
                    color = accentColor.copy(alpha = 0.20f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = haloStroke,
                  )

                  // Multi-stop gradient arc starting cleanly at 12 o'clock (-90 deg)
                  rotate(degrees = -90f, pivot = center) {
                    drawArc(
                      brush = arcGradient,
                      startAngle = 0f,
                      sweepAngle = sweep,
                      useCenter = false,
                      topLeft = arcTopLeft,
                      size = arcSize,
                      style = trackStroke,
                    )
                  }

                  // Glowing tip indicator riding the arc endpoint
                  val tipRadians = ((-90f + sweep) * PI / 180.0)
                  val tipOffset =
                    Offset(
                      x = center.x + (radius * cos(tipRadians)).toFloat(),
                      y = center.y + (radius * sin(tipRadians)).toFloat(),
                    )
                  drawCircle(
                    color = accentColor,
                    radius = 7.5.dp.toPx(),
                    center = tipOffset,
                  )
                  drawCircle(
                    color = surfaceDotInner,
                    radius = 3.5.dp.toPx(),
                    center = tipOffset,
                  )
                }

                // Celebration sparkle burst inside safe outer margin
                val sp = sparkleProgress.value
                if (sp > 0f && sp < 1f) {
                  val alpha = (1f - sp).coerceIn(0f, 1f)
                  val sparkleCount = 8
                  for (i in 0 until sparkleCount) {
                    val angle = (i * (360f / sparkleCount)) * (PI / 180.0)
                    val dist = radius + 8.dp.toPx() + (sp * 9.dp.toPx())
                    val pos =
                      Offset(
                        x = center.x + (dist * cos(angle)).toFloat(),
                        y = center.y + (dist * sin(angle)).toFloat(),
                      )
                    val starSize = 4.5.dp.toPx() * (1f - sp * 0.4f)
                    val starColor = if (i % 2 == 0) HeaderBadgeAmber else accentColor
                    val starPath =
                      Path().apply {
                        moveTo(pos.x, pos.y - starSize)
                        lineTo(pos.x + starSize * 0.35f, pos.y - starSize * 0.35f)
                        lineTo(pos.x + starSize, pos.y)
                        lineTo(pos.x + starSize * 0.35f, pos.y + starSize * 0.35f)
                        lineTo(pos.x, pos.y + starSize)
                        lineTo(pos.x - starSize * 0.35f, pos.y + starSize * 0.35f)
                        lineTo(pos.x - starSize, pos.y)
                        lineTo(pos.x - starSize * 0.35f, pos.y - starSize * 0.35f)
                        close()
                      }
                    drawPath(starPath, color = starColor.copy(alpha = alpha))
                  }
                }
              }
            },
        contentAlignment = Alignment.Center,
      ) {
        // Dedicated inner circular dial face for balanced centering and crisp contrast
        Box(
          modifier =
            Modifier
              .size(136.dp)
              .clip(CircleShape)
              .background(colorScheme.surface.copy(alpha = 0.94f))
              .border(1.dp, colorScheme.outline.copy(alpha = 0.65f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = stringResource(R.string.result_scale_format, maxScoreInt),
              style = MaterialTheme.typography.labelSmall,
              color = colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = formattedFinalAverage,
              fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 34.sp,
              lineHeight = 38.sp,
              letterSpacing = (-0.5).sp,
              color = if (hasAnyInput) accentColor else colorScheme.onSurface,
              maxLines = 1,
              softWrap = false,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("final_average_text"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
              modifier =
                Modifier
                  .clip(CircleShape)
                  .background(
                    if (hasAnyInput) accentColor.copy(alpha = 0.14f) else colorScheme.surfaceVariant,
                  )
                  .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
              Text(
                text = gradeInsights.percentageText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (hasAnyInput) accentColor else colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.result_card_title),
        style = MaterialTheme.typography.titleLarge,
        color = colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(6.dp))

      AnimatedContent(
        targetState = mentionTier,
        transitionSpec = {
          (fadeIn(tween(220)) + slideInVertically { it / 4 })
            .togetherWith(fadeOut(tween(140)) + slideOutVertically { -it / 4 })
        },
        label = "mention_text_anim",
      ) { tier ->
        Text(
          text = tier.fullText,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = if (tier == MentionTier.WAITING) FontWeight.Medium else FontWeight.Bold,
          color = if (tier == MentionTier.WAITING) colorScheme.onSurfaceVariant else accentColor,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("mention_text"),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Expanded & Detailed Grade Remarks Panel
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("grade_insights_panel"),
        shape = InsightsPanelShape,
        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = if (hasAnyInput) accentColor else colorScheme.primary,
              modifier = Modifier.size(17.dp),
            )
            Text(
              text = stringResource(R.string.insights_section_title),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = colorScheme.onSurface,
            )
          }

          Text(
            text = gradeInsights.summaryHeadline,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (hasAnyInput) accentColor else colorScheme.onSurface,
          )

          Text(
            text = gradeInsights.milestoneHint,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
          )

          if (hasAnyInput) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              InsightCountChip(
                text = stringResource(R.string.insights_passing_count_format, gradeInsights.passingSubjectsCount),
                bgColor = colorScheme.secondaryContainer,
                textColor = colorScheme.secondary,
              )
              if (gradeInsights.failingSubjectsCount > 0) {
                InsightCountChip(
                  text = stringResource(R.string.insights_failing_count_format, gradeInsights.failingSubjectsCount),
                  bgColor = colorScheme.errorContainer,
                  textColor = colorScheme.error,
                )
              }
              if (gradeInsights.missingSubjectsCount > 0) {
                InsightCountChip(
                  text = stringResource(R.string.insights_missing_count_format, gradeInsights.missingSubjectsCount),
                  bgColor = colorScheme.surface,
                  textColor = colorScheme.onSurfaceVariant,
                )
              }
            }

            gradeInsights.weakSubjectsHint?.let { weak ->
              InsightDetailRow(
                icon = Icons.Rounded.ErrorOutline,
                tint = colorScheme.error,
                label = stringResource(R.string.insights_weak_subjects_label),
                value = weak,
              )
            }

            gradeInsights.strongestSubjectHint?.let { best ->
              InsightDetailRow(
                icon = Icons.Rounded.TrendingUp,
                tint = colorScheme.secondary,
                label = stringResource(R.string.insights_strongest_subject_label),
                value = best,
              )
            }

            gradeInsights.missingSubjectsHint?.let { missing ->
              Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Info,
                  contentDescription = null,
                  tint = colorScheme.primary,
                  modifier = Modifier.padding(top = 2.dp).size(15.dp),
                )
                Text(
                  text = missing,
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InsightCountChip(
  text: String,
  bgColor: Color,
  textColor: Color,
) {
  Box(
    modifier =
      Modifier
        .clip(CircleShape)
        .background(bgColor)
        .padding(horizontal = 10.dp, vertical = 4.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.ExtraBold,
      color = textColor,
      maxLines = 1,
    )
  }
}

@Composable
private fun InsightDetailRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  label: String,
  value: String,
) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.padding(top = 2.dp).size(15.dp),
    )
    Text(
      text = "$label $value",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun StickyLiveResultBar(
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

  // Draw-phase-only progress animation for the bottom mini circular gauge
  val animatedProgressState =
    animateFloatAsState(
      targetValue = ratioFloat,
      animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      label = "sticky_gauge_sweep",
    )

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

        // Balanced Circular Mini-Gauge with centered score and zero clipping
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
            text = formattedFinalAverage,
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
    shape = SummaryCardShape,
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
