package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.ui.GradeField
import com.example.ui.SubjectCardUiState
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun SubjectCard(
  item: SubjectCardUiState,
  index: Int,
  cycle: EducationCycle,
  shakeTrigger: Pair<String, GradeField>?,
  shakeSequence: Int,
  onGradeChange: (subjectId: String, field: GradeField, value: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var appeared by remember(item.definition.id, cycle) { mutableStateOf(false) }
  LaunchedEffect(item.definition.id, cycle) {
    delay((index * 28L).coerceAtMost(240L))
    appeared = true
  }

  val enterProgress by
    animateFloatAsState(
      targetValue = if (appeared) 1f else 0f,
      animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
      label = "card_enter_progress",
    )

  val animatedAvg by
    animateFloatAsState(
      targetValue = item.average.toFloat(),
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "subject_avg_anim",
    )
  val animatedTotal by
    animateFloatAsState(
      targetValue = item.totalPoints.toFloat(),
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "subject_total_anim",
    )

  val statusColor by
    animateColorAsState(
      targetValue =
        when {
          item.hasInput && item.isPassing -> MaterialTheme.colorScheme.secondary
          item.hasInput && !item.isPassing -> MaterialTheme.colorScheme.error
          else -> MaterialTheme.colorScheme.outlineVariant
        },
      animationSpec = tween(260),
      label = "subject_status_color",
    )

  val avgBadgeBg by
    animateColorAsState(
      targetValue =
        when {
          item.hasInput && item.isPassing -> MaterialTheme.colorScheme.secondaryContainer
          item.hasInput && !item.isPassing -> MaterialTheme.colorScheme.errorContainer
          else -> MaterialTheme.colorScheme.surfaceVariant
        },
      animationSpec = tween(240),
      label = "avg_badge_bg",
    )
  val avgBadgeText by
    animateColorAsState(
      targetValue =
        when {
          item.hasInput && item.isPassing -> MaterialTheme.colorScheme.secondary
          item.hasInput && !item.isPassing -> MaterialTheme.colorScheme.error
          else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
      animationSpec = tween(240),
      label = "avg_badge_text",
    )

  val progressFraction by
    animateFloatAsState(
      targetValue =
        if (item.hasInput && cycle.maxScore > 0) {
          (item.average / cycle.maxScore).toFloat().coerceIn(0f, 1f)
        } else {
          0f
        },
      animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
      label = "subject_progress",
    )

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          alpha = enterProgress
          translationY = (1f - enterProgress) * 24f
          val s = 0.97f + (0.03f * enterProgress)
          scaleX = s
          scaleY = s
        }
        .animateContentSize()
        .testTag("subject_card_${item.definition.id}"),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (item.hasInput) {
            statusColor.copy(alpha = 0.35f)
          } else {
            MaterialTheme.colorScheme.outline
          },
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
      // Uncluttered Header Row: Accent Indicator + Name + Compact ×Coeff + Live Avg Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).padding(end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .width(4.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(statusColor),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.definition.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            AnimatedVisibility(
              visible = item.hasInput,
              enter = fadeIn(tween(180)),
              exit = fadeOut(tween(140)),
            ) {
              Text(
                text = "${stringResource(R.string.subject_total_label)} ${GradeCalculatorLogic.formatScore(animatedTotal.toDouble())}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(
              text = stringResource(R.string.coeff_short_format, item.definition.coeff),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(avgBadgeBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = GradeCalculatorLogic.formatScore(animatedAvg.toDouble()),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Black,
              color = avgBadgeText,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Clean Borderless-Feel Input Pills
      if (cycle == EducationCycle.PRIMARY) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GradeInputPill(
            label = stringResource(R.string.field_eval_full),
            value = item.input.eval,
            placeholder = "0.00",
            isHighlighted = false,
            isOptional = false,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.EVAL,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.EVAL, it) },
            testTag = "input_${item.definition.id}_eval",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_exam_primary),
            value = item.input.exam,
            placeholder = "0.00",
            isHighlighted = true,
            isOptional = false,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.EXAM,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.EXAM, it) },
            testTag = "input_${item.definition.id}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GradeInputPill(
            label = stringResource(R.string.field_eval_short),
            value = item.input.eval,
            placeholder = "-",
            isHighlighted = false,
            isOptional = false,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.EVAL,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.EVAL, it) },
            testTag = "input_${item.definition.id}_eval",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_test1),
            value = item.input.test1,
            placeholder = "-",
            isHighlighted = false,
            isOptional = false,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.TEST1,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.TEST1, it) },
            testTag = "input_${item.definition.id}_test1",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_test2),
            value = item.input.test2,
            placeholder = stringResource(R.string.field_test2_optional),
            isHighlighted = false,
            isOptional = true,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.TEST2,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.TEST2, it) },
            testTag = "input_${item.definition.id}_test2",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_exam_weighted),
            value = item.input.exam,
            placeholder = "-",
            isHighlighted = true,
            isOptional = false,
            shouldShake =
              shakeTrigger?.first == item.definition.id && shakeTrigger.second == GradeField.EXAM,
            shakeSequence = shakeSequence,
            onValueChange = { onGradeChange(item.definition.id, GradeField.EXAM, it) },
            testTag = "input_${item.definition.id}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Subtle Micro-Progress Bar along bottom edge
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(progressFraction)
              .fillMaxHeight()
              .clip(CircleShape)
              .background(
                brush =
                  Brush.horizontalGradient(
                    colors = listOf(statusColor.copy(alpha = 0.7f), statusColor),
                  ),
              ),
        )
      }
    }
  }
}

@Composable
private fun GradeInputPill(
  label: String,
  value: String,
  placeholder: String,
  isHighlighted: Boolean,
  isOptional: Boolean,
  shouldShake: Boolean,
  shakeSequence: Int,
  onValueChange: (String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(shouldShake, shakeSequence) {
    if (shouldShake && shakeSequence > 0) {
      val amplitudes = listOf(-10f, 10f, -7f, 7f, -3f, 0f)
      for (dx in amplitudes) {
        shakeOffset.animateTo(dx, animationSpec = tween(38))
      }
    }
  }

  val containerColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> MaterialTheme.colorScheme.surface
          isHighlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
          isOptional -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
          else -> MaterialTheme.colorScheme.surfaceVariant
        },
      animationSpec = tween(160),
      label = "input_bg",
    )

  val focusRingColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> MaterialTheme.colorScheme.primary
          isHighlighted -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
          else -> MaterialTheme.colorScheme.outline.copy(alpha = 0f)
        },
      animationSpec = tween(160),
      label = "input_ring",
    )

  Column(
    modifier = modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color =
        if (isHighlighted) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.dp))

    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(46.dp)
          .clip(RoundedCornerShape(13.dp))
          .background(containerColor)
          .border(
            width = if (isFocused) 1.8.dp else 1.dp,
            color = focusRingColor,
            shape = RoundedCornerShape(13.dp),
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle =
          MaterialTheme.typography.titleMedium.copy(
            fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.ExtraBold,
            color =
              if (isHighlighted) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            textAlign = TextAlign.Center,
          ),
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next,
          ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .testTag(testTag),
      )
    }
  }
}
