package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.GradeCalculatorLogic
import com.example.data.GradeInsights
import com.example.data.MentionTier
import com.example.ui.SubjectCardUiState
import com.example.ui.theme.CyanTertiary
import com.example.ui.theme.CyanTertiaryContainer
import com.example.ui.theme.DarkCyanTertiaryContainer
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
private val ResultActionShape = RoundedCornerShape(14.dp)
private val PassThresholdDashEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)

@Composable
fun mentionAccentColor(tier: MentionTier): Color =
  when (tier) {
    MentionTier.WAITING -> MaterialTheme.colorScheme.onSurfaceVariant
    MentionTier.EXCELLENCE -> MentionExcellenceColor
    MentionTier.VERY_GOOD -> MentionVeryGoodColor
    MentionTier.GOOD -> MentionGoodColor
    MentionTier.FAIR -> CyanTertiary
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
    MentionTier.FAIR -> if (isDark) DarkCyanTertiaryContainer else CyanTertiaryContainer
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

  val enteredScale = remember { Animatable(1f) }
  LaunchedEffect(enteredCount) {
    enteredScale.animateTo(1.12f, animationSpec = tween(110))
    enteredScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium))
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
          modifier =
            Modifier.graphicsLayer {
              scaleX = enteredScale.value
              scaleY = enteredScale.value
            },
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
            val targetBarColor = if (sub.isPassing) colorScheme.secondary else colorScheme.error
            val barColor by
              animateColorAsState(
                targetValue = targetBarColor,
                animationSpec = tween(260),
                label = "chart_color_${sub.definition.id}",
              )
            val animatedWidth by
              animateFloatAsState(
                targetValue = sub.progressFraction,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                label = "chart_bar_${sub.definition.id}",
              )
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
                if (animatedWidth > 0f) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxWidth(animatedWidth)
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
  finalAverage: Double,
  formattedFinalAverage: String,
  mentionTier: MentionTier,
  gradeInsights: GradeInsights,
  hasAnyInput: Boolean,
  isDark: Boolean,
  onSaveSnapshot: () -> Unit,
  onExportPng: () -> Unit,
  onExportPdf: () -> Unit,
  onCopyResult: () -> Unit,
  onShareResult: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current
  val rawAccentColor = mentionAccentColor(mentionTier)
  val accentColor by
    animateColorAsState(
      targetValue = rawAccentColor,
      animationSpec = tween(320),
      label = "result_accent_color",
    )
  val tintBg = mentionContainerTint(mentionTier, isDark)
  val headerTint by
    animateColorAsState(
      targetValue =
        if (hasAnyInput) {
          tintBg.copy(alpha = if (isDark) 0.42f else 0.88f)
        } else {
          colorScheme.surface
        },
      animationSpec = tween(320),
      label = "result_header_tint",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (hasAnyInput) rawAccentColor.copy(alpha = 0.55f) else colorScheme.outline,
      animationSpec = tween(320),
      label = "result_border_color",
    )

  val animatedProgressState =
    animateFloatAsState(
      targetValue = gradeInsights.ratioFloat,
      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
      label = "gauge_sweep",
    )

  val animatedAverage =
    animateFloatAsState(
      targetValue = if (hasAnyInput) finalAverage.toFloat() else 0f,
      animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
      label = "final_avg_roll",
    )
  val displayedAverage =
    if (hasAnyInput) {
      GradeCalculatorLogic.formatScore(animatedAverage.value.toDouble())
    } else {
      formattedFinalAverage
    }

  val isPassingOrAbove =
    hasAnyInput && mentionTier != MentionTier.FAIL && mentionTier != MentionTier.WAITING
  val sparkleProgress = remember { Animatable(0f) }
  LaunchedEffect(mentionTier, isPassingOrAbove) {
    if (mentionTier == MentionTier.EXCELLENCE || isPassingOrAbove) {
      sparkleProgress.snapTo(0f)
      sparkleProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
      )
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
            val glowCenter = Offset(size.width * 0.5f, size.height * 0.25f)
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
                drawArc(
                  color = trackColor,
                  startAngle = -90f,
                  sweepAngle = 360f,
                  useCenter = false,
                  topLeft = arcTopLeft,
                  size = arcSize,
                  style = trackStroke,
                )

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

                  drawArc(
                    color = accentColor.copy(alpha = 0.20f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = haloStroke,
                  )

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

                  val tipRadians = ((-90f + sweep) * PI / 180.0)
                  val tipOffset =
                    Offset(
                      x = center.x + (radius * cos(tipRadians)).toFloat(),
                      y = center.y + (radius * sin(tipRadians)).toFloat(),
                    )
                  drawCircle(color = accentColor, radius = 7.5.dp.toPx(), center = tipOffset)
                  drawCircle(color = surfaceDotInner, radius = 3.5.dp.toPx(), center = tipOffset)
                }

                val sp = sparkleProgress.value
                if (sp > 0f && sp < 1f) {
                  val alpha = (1f - sp).coerceIn(0f, 1f)
                  val isExcellence = mentionTier == MentionTier.EXCELLENCE
                  val sparkleCount = if (isExcellence) 12 else 8
                  for (i in 0 until sparkleCount) {
                    val angle = (i * (360f / sparkleCount) + sp * 18f) * (PI / 180.0)
                    val dist = radius + 6.dp.toPx() + (sp * 11.dp.toPx())
                    val pos =
                      Offset(
                        x = center.x + (dist * cos(angle)).toFloat(),
                        y = center.y + (dist * sin(angle)).toFloat(),
                      )
                    val starSize = (if (isExcellence) 5.5.dp else 4.dp).toPx() * (1f - sp * 0.35f)
                    val starColor =
                      when (i % 3) {
                        0 -> HeaderBadgeAmber
                        1 -> accentColor
                        else -> MentionGoodColor
                      }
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
              text = displayedAverage,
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

          gradeInsights.rescueDeltaHint?.let { rescue ->
            Surface(
              shape = ResultActionShape,
              color = colorScheme.errorContainer.copy(alpha = 0.7f),
              border = BorderStroke(1.dp, colorScheme.error.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = rescue,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.error,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              )
            }
          }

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

            if (gradeInsights.topBoostSubjects.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = stringResource(R.string.insights_boost_title),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.primary,
                  )
                }
                gradeInsights.topBoostSubjects.forEach { boost ->
                  Surface(
                    shape = ResultActionShape,
                    color = colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "${boost.subjectName} (×${boost.coeff})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp),
                      )
                      Text(
                        text = boost.gainPerTwoPointsText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.secondary,
                      )
                    }
                  }
                }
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
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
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

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.7f))
      Spacer(modifier = Modifier.height(12.dp))

      // Built-in Integrated Result Actions Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IntegratedResultAction(
          icon = Icons.Rounded.BookmarkAdd,
          label = stringResource(R.string.result_save_short),
          tint = colorScheme.primary,
          bgColor = colorScheme.primaryContainer,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSaveSnapshot()
          },
          testTag = "result_save_button",
          modifier = Modifier.weight(1f),
        )
        IntegratedResultAction(
          icon = Icons.Rounded.Image,
          label = stringResource(R.string.result_png_short),
          tint = colorScheme.secondary,
          bgColor = colorScheme.secondaryContainer,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onExportPng()
          },
          testTag = "result_png_button",
          modifier = Modifier.weight(1f),
        )
        IntegratedResultAction(
          icon = Icons.Rounded.PictureAsPdf,
          label = stringResource(R.string.result_pdf_short),
          tint = colorScheme.tertiary,
          bgColor = colorScheme.tertiaryContainer,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onExportPdf()
          },
          testTag = "result_pdf_button",
          modifier = Modifier.weight(1f),
        )
        IntegratedResultAction(
          icon = Icons.Rounded.ContentCopy,
          label = stringResource(R.string.result_copy_short),
          tint = colorScheme.onSurface,
          bgColor = colorScheme.surfaceVariant,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCopyResult()
          },
          testTag = "copy_button",
          modifier = Modifier.weight(1f),
        )
        IntegratedResultAction(
          icon = Icons.Rounded.Share,
          label = stringResource(R.string.result_share_short),
          tint = colorScheme.onSurface,
          bgColor = colorScheme.surfaceVariant,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onShareResult()
          },
          testTag = "share_button",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun IntegratedResultAction(
  icon: ImageVector,
  label: String,
  tint: Color,
  bgColor: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.93f else 1f,
      animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
      label = "result_action_scale",
    )

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = ResultActionShape,
    color = bgColor,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .minimumInteractiveComponentSize()
        .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(17.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = tint,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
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
  icon: ImageVector,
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
