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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.BarChart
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
import com.example.R
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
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
  totalPoints: Double,
  enteredCount: Int,
  totalSubjectsCount: Int,
  modifier: Modifier = Modifier,
) {
  val coeffScale = remember { Animatable(1f) }
  LaunchedEffect(totalCoeff) {
    coeffScale.animateTo(1.16f, animationSpec = tween(130))
    coeffScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
  }

  val animatedPoints by
    animateFloatAsState(
      targetValue = totalPoints.toFloat(),
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "total_points_anim",
    )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = totalCoeff.toString(),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.primary,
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
        color = MaterialTheme.colorScheme.outline,
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = stringResource(R.string.label_total_points),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = GradeCalculatorLogic.formatScore(animatedPoints.toDouble()),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("total_points_value"),
        )
      }

      VerticalDivider(
        modifier = Modifier.height(32.dp),
        color = MaterialTheme.colorScheme.outline,
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = stringResource(R.string.label_entered_subjects),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "$enteredCount / $totalSubjectsCount",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Black,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
fun SubjectPerformanceChartCard(
  subjects: List<SubjectCardUiState>,
  cycle: EducationCycle,
  hasAnyInput: Boolean,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = hasAnyInput && subjects.isNotEmpty(),
    enter = fadeIn(tween(260)) + expandVertically(),
    exit = fadeOut(tween(180)) + shrinkVertically(),
  ) {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.BarChart,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = stringResource(R.string.performance_chart_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val enteredSubjects = subjects.filter { it.hasInput }
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
          enteredSubjects.forEach { sub ->
            val ratio = (sub.average / cycle.maxScore).toFloat().coerceIn(0f, 1f)
            val animatedRatio by
              animateFloatAsState(
                targetValue = ratio,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
                label = "chart_bar_${sub.definition.id}",
              )
            val barColor =
              if (sub.isPassing) {
                MaterialTheme.colorScheme.secondary
              } else {
                MaterialTheme.colorScheme.error
              }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = sub.definition.name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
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
                    .background(MaterialTheme.colorScheme.surfaceVariant),
              ) {
                // Passing 50% marker line + animated bar
                val trackOutline = MaterialTheme.colorScheme.outlineVariant
                Canvas(modifier = Modifier.matchParentSize()) {
                  val passX = size.width * 0.5f
                  drawLine(
                    color = trackOutline,
                    start = Offset(passX, 0f),
                    end = Offset(passX, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
                  )
                }
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth(animatedRatio)
                      .fillMaxHeight()
                      .clip(CircleShape)
                      .background(
                        brush =
                          Brush.horizontalGradient(
                            colors = listOf(barColor.copy(alpha = 0.72f), barColor),
                          ),
                      ),
                )
              }

              Text(
                text = GradeCalculatorLogic.formatScore(sub.average),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = barColor,
                textAlign = TextAlign.End,
                modifier = Modifier.width(42.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun FinalResultCard(
  cycle: EducationCycle,
  levelName: String,
  finalAverage: Double,
  mentionTier: MentionTier,
  hasAnyInput: Boolean,
  isDark: Boolean,
  modifier: Modifier = Modifier,
) {
  val animatedAccent = mentionAccentColor(mentionTier)
  val targetBg = mentionContainerTint(mentionTier, isDark)
  val animatedBg =
    if (hasAnyInput) {
      targetBg.copy(alpha = if (isDark) 0.42f else 0.88f)
    } else {
      MaterialTheme.colorScheme.surface
    }
  val borderColor =
    if (hasAnyInput) animatedAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline

  val animatedAvg by
    animateFloatAsState(
      targetValue = finalAverage.toFloat(),
      animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
      label = "final_avg_counter",
    )

  val ratio =
    if (hasAnyInput && cycle.maxScore > 0) {
      (finalAverage / cycle.maxScore).toFloat().coerceIn(0f, 1f)
    } else {
      0f
    }
  val animatedProgress by
    animateFloatAsState(
      targetValue = ratio,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "gauge_sweep",
    )

  // Sparkle burst animation when achieving Excellence
  val sparkleProgress = remember { Animatable(0f) }
  LaunchedEffect(mentionTier) {
    if (mentionTier == MentionTier.EXCELLENCE) {
      sparkleProgress.snapTo(0f)
      sparkleProgress.animateTo(1f, animationSpec = tween(820, easing = FastOutSlowInEasing))
    } else {
      sparkleProgress.snapTo(0f)
    }
  }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("final_result_card"),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, borderColor),
    shadowElevation = 2.dp,
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(
            brush =
              Brush.verticalGradient(
                colors = listOf(animatedBg, MaterialTheme.colorScheme.surface),
              ),
          ),
    ) {
      // Ambient radial glow behind gauge
      Canvas(modifier = Modifier.matchParentSize()) {
        if (hasAnyInput) {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(animatedAccent.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.width * 0.48f,
              ),
            radius = size.width * 0.48f,
            center = Offset(size.width * 0.5f, size.height * 0.45f),
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer)
              .padding(horizontal = 14.dp, vertical = 5.dp),
        ) {
          Text(
            text = "${cycle.displayName} — $levelName",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // High-Craft Gradient Radial Arc Gauge + Indicator Tip + Sparkle Burst
        Box(
          modifier = Modifier.size(182.dp),
          contentAlignment = Alignment.Center,
        ) {
          val trackColor = MaterialTheme.colorScheme.surfaceVariant
          val secondaryArcColor = MaterialTheme.colorScheme.primary
          val surfaceDotInner = MaterialTheme.colorScheme.surface

          Canvas(modifier = Modifier.size(174.dp)) {
            val strokeWidth = 14.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Subtle track ring
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            if (animatedProgress > 0f) {
              val sweep = 360f * animatedProgress

              // Soft outer halo glow
              drawArc(
                color = animatedAccent.copy(alpha = 0.22f),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round),
              )

              // Multi-stop gradient arc rotated to start at top (-90 deg)
              rotate(degrees = -90f, pivot = center) {
                drawArc(
                  brush =
                    Brush.sweepGradient(
                      colors =
                        listOf(
                          secondaryArcColor,
                          animatedAccent,
                          animatedAccent,
                        ),
                      center = center,
                    ),
                  startAngle = 0f,
                  sweepAngle = sweep,
                  useCenter = false,
                  style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
              }

              // Glowing tip indicator dot riding the end of the arc
              val tipRadians = ((-90f + sweep) * PI / 180.0)
              val tipOffset =
                Offset(
                  x = center.x + (radius * cos(tipRadians)).toFloat(),
                  y = center.y + (radius * sin(tipRadians)).toFloat(),
                )
              drawCircle(
                color = animatedAccent,
                radius = 8.dp.toPx(),
                center = tipOffset,
              )
              drawCircle(
                color = surfaceDotInner,
                radius = 4.dp.toPx(),
                center = tipOffset,
              )
            }

            // Celebration sparkle burst for Excellence
            val sp = sparkleProgress.value
            if (sp > 0f && sp < 1f) {
              val alpha = (1f - sp).coerceIn(0f, 1f)
              val sparkleCount = 8
              for (i in 0 until sparkleCount) {
                val angle = (i * (360f / sparkleCount)) * (PI / 180.0)
                val dist = radius + 12.dp.toPx() + (sp * 20.dp.toPx())
                val pos =
                  Offset(
                    x = center.x + (dist * cos(angle)).toFloat(),
                    y = center.y + (dist * sin(angle)).toFloat(),
                  )
                val starSize = (5.dp.toPx() * (1f - sp * 0.4f))
                val color = if (i % 2 == 0) HeaderBadgeAmber else animatedAccent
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
                drawPath(starPath, color = color.copy(alpha = alpha))
              }
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.result_scale_format, cycle.maxScore.toInt()),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = GradeCalculatorLogic.formatScore(animatedAvg.toDouble()),
              style = MaterialTheme.typography.displayLarge,
              fontWeight = FontWeight.Black,
              color = if (hasAnyInput) animatedAccent else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("final_average_text"),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = stringResource(R.string.result_card_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedContent(
          targetState = mentionTier,
          transitionSpec = {
            (fadeIn(tween(240)) + slideInVertically { it / 4 })
              .togetherWith(fadeOut(tween(150)) + slideOutVertically { -it / 4 })
          },
          label = "mention_text_anim",
        ) { tier ->
          Text(
            text = tier.fullText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (tier == MentionTier.WAITING) FontWeight.Medium else FontWeight.Bold,
            color =
              if (tier == MentionTier.WAITING) {
                MaterialTheme.colorScheme.onSurfaceVariant
              } else {
                animatedAccent
              },
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("mention_text"),
          )
        }
      }
    }
  }
}

@Composable
fun StickyLiveResultBar(
  finalAverage: Double,
  maxScore: Int,
  mentionTier: MentionTier,
  hasAnyInput: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accentColor =
    if (hasAnyInput) mentionAccentColor(mentionTier) else MaterialTheme.colorScheme.primary

  val animatedAvg by
    animateFloatAsState(
      targetValue = finalAverage.toFloat(),
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "sticky_avg_anim",
    )

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("sticky_result_bar"),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    shadowElevation = 12.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 960.dp)
            .align(Alignment.CenterHorizontally)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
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
                .size(11.dp)
                .clip(CircleShape)
                .background(
                  if (hasAnyInput) accentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                ),
          )
          Column {
            Text(
              text = stringResource(R.string.sticky_live_label),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = mentionTier.stickyText,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = if (hasAnyInput) accentColor else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          modifier =
            Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(accentColor)
              .padding(horizontal = 15.dp, vertical = 7.dp),
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = GradeCalculatorLogic.formatScore(animatedAvg.toDouble()),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = Color.White,
            modifier = Modifier.testTag("sticky_average_text"),
          )
          Text(
            text = "/$maxScore",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(bottom = 2.dp),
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
  val instagramBrush = remember {
    Brush.linearGradient(
      colors =
        listOf(
          Color(0xFFF58529),
          Color(0xFFDD2A7B),
          Color(0xFF8134AF),
          Color(0xFF515BD4),
        ),
    )
  }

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
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
              .clip(RoundedCornerShape(14.dp))
              .background(brush = instagramBrush),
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
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.developer_contact_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        modifier =
          Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(brush = instagramBrush)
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
