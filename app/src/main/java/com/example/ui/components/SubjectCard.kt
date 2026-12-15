package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.data.PrimaryCalculationMode
import com.example.ui.GradeField
import com.example.ui.SubjectCardUiState
import kotlin.math.roundToInt

private val SubjectCardShape = RoundedCornerShape(22.dp)
private val SubjectBadgeShape = RoundedCornerShape(10.dp)
private val InputPillShape = RoundedCornerShape(13.dp)
private val NextKeyboardOptions =
  KeyboardOptions(
    keyboardType = KeyboardType.Decimal,
    imeAction = ImeAction.Next,
  )
private val DoneKeyboardOptions =
  KeyboardOptions(
    keyboardType = KeyboardType.Decimal,
    imeAction = ImeAction.Done,
  )

fun subjectIconFor(subjectId: String): ImageVector =
  when (subjectId) {
    "arabic" -> Icons.AutoMirrored.Rounded.MenuBook
    "math" -> Icons.Rounded.Calculate
    "french", "english", "lang3" -> Icons.Rounded.Translate
    "amazigh" -> Icons.Rounded.Language
    "science" -> Icons.Rounded.Biotech
    "physics" -> Icons.Rounded.Science
    "tech" -> Icons.Rounded.Engineering
    "info" -> Icons.Rounded.Computer
    "histgeo" -> Icons.Rounded.Public
    "islamic" -> Icons.Rounded.Mosque
    "civic" -> Icons.Rounded.AccountBalance
    "philosophy" -> Icons.Rounded.Psychology
    "accounting" -> Icons.Rounded.AccountBalance
    "economy" -> Icons.AutoMirrored.Rounded.TrendingUp
    "law" -> Icons.Rounded.Gavel
    "arts_major" -> Icons.Rounded.TheaterComedy
    "art" -> Icons.Rounded.Brush
    "sport" -> Icons.AutoMirrored.Rounded.DirectionsRun
    else -> Icons.AutoMirrored.Rounded.MenuBook
  }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectCard(
  item: SubjectCardUiState,
  cycle: EducationCycle,
  primaryMode: PrimaryCalculationMode,
  tpOralEnabled: Boolean,
  shakeField: GradeField?,
  shakeSequence: Int,
  autoAdvanceEnabled: Boolean,
  isLastCard: Boolean,
  evalFocusRequester: FocusRequester,
  test1FocusRequester: FocusRequester,
  test2FocusRequester: FocusRequester,
  tpFocusRequester: FocusRequester,
  examFocusRequester: FocusRequester,
  onNextField: (subjectId: String, field: GradeField) -> Unit,
  onGradeChange: (subjectId: String, field: GradeField, value: String) -> Unit,
  onExemptSubject: ((subjectId: String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current
  val statusColor =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondary
      item.hasInput && !item.isPassing -> colorScheme.error
      else -> colorScheme.outlineVariant
    }
  val iconTint =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondary
      item.hasInput && !item.isPassing -> colorScheme.error
      else -> colorScheme.primary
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

  val animatedProgress by
    animateFloatAsState(
      targetValue = item.progressFraction,
      animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
      label = "subject_progress",
    )

  val subjectId = item.definition.id
  val onEvalChange = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.EVAL, v) } }
  val onTest1Change = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.TEST1, v) } }
  val onTest2Change = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.TEST2, v) } }
  val onTpChange = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.TP_OR_ORAL, v) } }
  val onExamChange = remember(subjectId, onGradeChange) { { v: String -> onGradeChange(subjectId, GradeField.EXAM, v) } }

  val onEvalNext = remember(subjectId, onNextField) { { onNextField(subjectId, GradeField.EVAL) } }
  val onTest1Next = remember(subjectId, onNextField) { { onNextField(subjectId, GradeField.TEST1) } }
  val onTest2Next = remember(subjectId, onNextField) { { onNextField(subjectId, GradeField.TEST2) } }
  val onTpNext = remember(subjectId, onNextField) { { onNextField(subjectId, GradeField.TP_OR_ORAL) } }
  val onExamNext = remember(subjectId, onNextField) { { onNextField(subjectId, GradeField.EXAM) } }

  val isPrimaryExamsOnly = cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY
  val showTpField = cycle != EducationCycle.PRIMARY && item.definition.extraEvalLabel != null && tpOralEnabled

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
                .size(34.dp)
                .clip(SubjectBadgeShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = subjectIconFor(subjectId),
              contentDescription = null,
              tint = iconTint,
              modifier = Modifier.size(18.dp),
            )
          }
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
                text =
                  if (isPrimaryExamsOnly) {
                    "${stringResource(R.string.subject_avg_label)} ${item.formattedAverage}"
                  } else {
                    "${stringResource(R.string.subject_total_label)} ${item.formattedTotalPoints}"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          if (item.definition.isOptional && onExemptSubject != null) {
            Surface(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onExemptSubject(subjectId)
              },
              shape = CircleShape,
              color = colorScheme.surfaceVariant.copy(alpha = 0.8f),
              border = BorderStroke(1.dp, colorScheme.outline),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("exempt_btn_$subjectId"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = null,
                  tint = colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = stringResource(R.string.btn_exempt_subject),
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          if (!isPrimaryExamsOnly) {
            Box(
              modifier =
                Modifier
                  .clip(SubjectBadgeShape)
                  .background(colorScheme.primaryContainer)
                  .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = stringResource(R.string.coeff_short_format, item.effectiveCoeff),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.primary,
              )
            }
          }

          if (cycle != EducationCycle.PRIMARY) {
            Box(
              modifier =
                Modifier
                  .clip(SubjectBadgeShape)
                  .background(
                    if (item.usesDivisor5) colorScheme.tertiaryContainer else colorScheme.surfaceVariant,
                  )
                  .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
              Text(
                text = if (item.usesDivisor5) "÷5" else "÷4",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (item.usesDivisor5) colorScheme.tertiary else colorScheme.onSurfaceVariant,
              )
            }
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

      if (cycle == EducationCycle.PRIMARY) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (primaryMode == PrimaryCalculationMode.CLASSIC_WITH_EVAL) {
            GradeInputPill(
              label = stringResource(R.string.field_eval_full),
              value = item.input.eval,
              placeholder = "0.00",
              isHighlighted = false,
              isOptional = false,
              shouldShake = shakeField == GradeField.EVAL,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              focusRequester = evalFocusRequester,
              onNext = onEvalNext,
              onValueChange = onEvalChange,
              testTag = "input_${subjectId}_eval",
              modifier = Modifier.weight(1f),
            )
          }
          GradeInputPill(
            label = stringResource(R.string.field_exam_primary),
            value = item.input.exam,
            placeholder = "0.00",
            isHighlighted = true,
            isOptional = false,
            shouldShake = shakeField == GradeField.EXAM,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled && !isLastCard,
            focusRequester = examFocusRequester,
            onNext = onExamNext,
            onValueChange = onExamChange,
            testTag = "input_${subjectId}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      } else if (showTpField) {
        // 5 inputs arranged cleanly in 2 rows (3 + 2) so labels & digits remain large and readable
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
              useNextAction = autoAdvanceEnabled,
              focusRequester = evalFocusRequester,
              onNext = onEvalNext,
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
              useNextAction = autoAdvanceEnabled,
              focusRequester = test1FocusRequester,
              onNext = onTest1Next,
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
              useNextAction = autoAdvanceEnabled,
              focusRequester = test2FocusRequester,
              onNext = onTest2Next,
              onValueChange = onTest2Change,
              testTag = "input_${subjectId}_test2",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GradeInputPill(
              label = item.definition.extraEvalLabel,
              value = item.input.tpOrOral,
              placeholder = stringResource(R.string.field_test2_optional),
              isHighlighted = false,
              isOptional = true,
              shouldShake = shakeField == GradeField.TP_OR_ORAL,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              focusRequester = tpFocusRequester,
              onNext = onTpNext,
              onValueChange = onTpChange,
              testTag = "input_${subjectId}_tp",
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
              useNextAction = autoAdvanceEnabled && !isLastCard,
              focusRequester = examFocusRequester,
              onNext = onExamNext,
              onValueChange = onExamChange,
              testTag = "input_${subjectId}_exam",
              modifier = Modifier.weight(1f),
            )
          }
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
            useNextAction = autoAdvanceEnabled,
            focusRequester = evalFocusRequester,
            onNext = onEvalNext,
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
            useNextAction = autoAdvanceEnabled,
            focusRequester = test1FocusRequester,
            onNext = onTest1Next,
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
            useNextAction = autoAdvanceEnabled,
            focusRequester = test2FocusRequester,
            onNext = onTest2Next,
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
            useNextAction = autoAdvanceEnabled && !isLastCard,
            focusRequester = examFocusRequester,
            onNext = onExamNext,
            onValueChange = onExamChange,
            testTag = "input_${subjectId}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(CircleShape)
            .background(colorScheme.surfaceVariant),
      ) {
        if (animatedProgress > 0f) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(animatedProgress)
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
  useNextAction: Boolean,
  focusRequester: FocusRequester,
  onNext: () -> Unit,
  onValueChange: (String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val shakeOffset = remember { Animatable(0f) }
  val focusManager = LocalFocusManager.current
  val pillScale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.025f else 1f,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
      label = "pill_focus_scale",
    )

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
      isHighlighted -> colorScheme.primaryContainer.copy(alpha = 0.72f)
      isOptional -> colorScheme.surfaceVariant.copy(alpha = 0.55f)
      else -> colorScheme.surfaceVariant
    }

  val focusRingColor =
    when {
      isFocused -> colorScheme.primary
      isHighlighted -> colorScheme.primary.copy(alpha = 0.42f)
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
  val keyboardActions =
    remember(useNextAction, onNext, focusManager) {
      KeyboardActions(
        onNext = { onNext() },
        onDone = { focusManager.clearFocus() },
      )
    }

  Column(
    modifier =
      modifier
        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        .graphicsLayer {
          scaleX = pillScale
          scaleY = pillScale
        },
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.Medium,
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
        keyboardOptions = if (useNextAction) NextKeyboardOptions else DoneKeyboardOptions,
        keyboardActions = keyboardActions,
        cursorBrush = cursorBrush,
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .testTag(testTag),
      )
    }
  }
}
