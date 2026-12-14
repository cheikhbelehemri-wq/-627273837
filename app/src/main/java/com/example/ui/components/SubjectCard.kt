package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.SolidColor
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
import com.example.ui.GradeField
import com.example.ui.SubjectCardUiState
import kotlin.math.roundToInt

private val SubjectCardShape = RoundedCornerShape(22.dp)
private val SubjectBadgeShape = RoundedCornerShape(10.dp)
private val InputPillShape = RoundedCornerShape(13.dp)
private val GradeKeyboardOptions =
  KeyboardOptions(
    keyboardType = KeyboardType.Decimal,
    imeAction = ImeAction.Next,
  )

@Composable
fun SubjectCard(
  item: SubjectCardUiState,
  cycle: EducationCycle,
  shakeField: GradeField?,
  shakeSequence: Int,
  onGradeChange: (subjectId: String, field: GradeField, value: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val statusColor =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondary
      item.hasInput && !item.isPassing -> colorScheme.error
      else -> colorScheme.outlineVariant
    }

  val avgBadgeBg =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondaryContainer
      item.hasInput && !item.isPassing -> colorScheme.errorContainer
      else -> colorScheme.surfaceVariant
    }

  val avgBadgeText =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondary
      item.hasInput && !item.isPassing -> colorScheme.error
      else -> colorScheme.onSurfaceVariant
    }

  val cardBorder =
    remember(item.hasInput, statusColor, colorScheme.outline) {
      BorderStroke(
        width = 1.dp,
        color = if (item.hasInput) statusColor.copy(alpha = 0.35f) else colorScheme.outline,
      )
    }

  val subjectId = item.definition.id
  val onEvalChange = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.EVAL, v) } }
  val onTest1Change = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.TEST1, v) } }
  val onTest2Change = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.TEST2, v) } }
  val onExamChange = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.EXAM, v) } }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("subject_card_$subjectId"),
    shape = SubjectCardShape,
    color = colorScheme.surface,
    border = cardBorder,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
      // Uncluttered Header Row: Accent Indicator + Name + Compact ×Coeff + Preformatted Avg Pill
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
              color = colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (item.hasInput) {
              Text(
                text = "${stringResource(R.string.subject_total_label)} ${item.formattedTotalPoints}",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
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
                .clip(SubjectBadgeShape)
                .background(colorScheme.primaryContainer)
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(
              text = stringResource(R.string.coeff_short_format, item.definition.coeff),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = colorScheme.primary,
            )
          }

          Box(
            modifier =
              Modifier
                .clip(SubjectBadgeShape)
                .background(avgBadgeBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = item.formattedAverage,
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
            shouldShake = shakeField == GradeField.EVAL,
            shakeSequence = shakeSequence,
            onValueChange = onEvalChange,
            testTag = "input_${subjectId}_eval",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_exam_primary),
            value = item.input.exam,
            placeholder = "0.00",
            isHighlighted = true,
            isOptional = false,
            shouldShake = shakeField == GradeField.EXAM,
            shakeSequence = shakeSequence,
            onValueChange = onExamChange,
            testTag = "input_${subjectId}_exam",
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
            shouldShake = shakeField == GradeField.EVAL,
            shakeSequence = shakeSequence,
            onValueChange = onEvalChange,
            testTag = "input_${subjectId}_eval",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_test1),
            value = item.input.test1,
            placeholder = "-",
            isHighlighted = false,
            isOptional = false,
            shouldShake = shakeField == GradeField.TEST1,
            shakeSequence = shakeSequence,
            onValueChange = onTest1Change,
            testTag = "input_${subjectId}_test1",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_test2),
            value = item.input.test2,
            placeholder = stringResource(R.string.field_test2_optional),
            isHighlighted = false,
            isOptional = true,
            shouldShake = shakeField == GradeField.TEST2,
            shakeSequence = shakeSequence,
            onValueChange = onTest2Change,
            testTag = "input_${subjectId}_test2",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            label = stringResource(R.string.field_exam_weighted),
            value = item.input.exam,
            placeholder = "-",
            isHighlighted = true,
            isOptional = false,
            shouldShake = shakeField == GradeField.EXAM,
            shakeSequence = shakeSequence,
            onValueChange = onExamChange,
            testTag = "input_${subjectId}_exam",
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
            .background(colorScheme.surfaceVariant),
      ) {
        if (item.progressFraction > 0f) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(item.progressFraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(statusColor),
          )
        }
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

  val colorScheme = MaterialTheme.colorScheme
  val containerColor =
    when {
      isFocused -> colorScheme.surface
      isHighlighted -> colorScheme.primaryContainer.copy(alpha = 0.6f)
      isOptional -> colorScheme.surfaceVariant.copy(alpha = 0.55f)
      else -> colorScheme.surfaceVariant
    }

  val focusRingColor =
    when {
      isFocused -> colorScheme.primary
      isHighlighted -> colorScheme.primary.copy(alpha = 0.25f)
      else -> colorScheme.outline.copy(alpha = 0f)
    }

  val baseStyle = MaterialTheme.typography.titleMedium
  val textColor = if (isHighlighted) colorScheme.primary else colorScheme.onSurface
  val fieldTextStyle =
    remember(baseStyle, isHighlighted, textColor) {
      baseStyle.copy(
        fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.ExtraBold,
        color = textColor,
        textAlign = TextAlign.Center,
      )
    }
  val cursorBrush = remember(colorScheme.primary) { SolidColor(colorScheme.primary) }

  Column(
    modifier = modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (isHighlighted) colorScheme.primary else colorScheme.onSurfaceVariant,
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
          .clip(InputPillShape)
          .background(containerColor)
          .border(
            width = if (isFocused) 1.8.dp else 1.dp,
            color = focusRingColor,
            shape = InputPillShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium,
          color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = fieldTextStyle,
        keyboardOptions = GradeKeyboardOptions,
        cursorBrush = cursorBrush,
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
