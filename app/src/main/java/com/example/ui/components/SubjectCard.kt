package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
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

@Composable
fun SubjectCard(
  item: SubjectCardUiState,
  cycle: EducationCycle,
  primaryMode: PrimaryCalculationMode,
  tpOralEnabled: Boolean,
  activeField: GradeField?,
  keepAliveField: GradeField?,
  shakeField: GradeField?,
  shakeSequence: Int,
  autoAdvanceEnabled: Boolean,
  isLastCard: Boolean,
  onActivateField: (subjectId: String, field: GradeField) -> Unit,
  onDeactivateField: (subjectId: String, field: GradeField) -> Unit,
  onNextField: (subjectId: String, field: GradeField) -> Unit,
  onGradeChange: (subjectId: String, field: GradeField, value: String) -> Unit,
  onExemptSubject: ((subjectId: String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current
  val subjectId = item.definition.id
  val isCardActive = activeField != null

  val targetStatusColor =
    when {
      item.hasInput && item.isPassing -> colorScheme.secondary
      item.hasInput && !item.isPassing -> colorScheme.error
      else -> colorScheme.outlineVariant
    }
  val statusColor by
    animateColorAsState(
      targetValue = targetStatusColor,
      animationSpec = tween(220),
      label = "subject_status_color",
    )

  val iconTint by
    animateColorAsState(
      targetValue =
        when {
          isCardActive -> colorScheme.primary
          item.hasInput && item.isPassing -> colorScheme.secondary
          item.hasInput && !item.isPassing -> colorScheme.error
          else -> colorScheme.primary
        },
      animationSpec = tween(220),
      label = "subject_icon_tint",
    )

  val avgBadgeBg by
    animateColorAsState(
      targetValue =
        when {
          item.hasInput && item.isPassing -> colorScheme.secondaryContainer
          item.hasInput && !item.isPassing -> colorScheme.errorContainer
          else -> colorScheme.surfaceVariant
        },
      animationSpec = tween(220),
      label = "subject_avg_bg",
    )

  val avgBadgeText by
    animateColorAsState(
      targetValue =
        when {
          item.hasInput && item.isPassing -> colorScheme.secondary
          item.hasInput && !item.isPassing -> colorScheme.error
          else -> colorScheme.onSurfaceVariant
        },
      animationSpec = tween(220),
      label = "subject_avg_text",
    )

  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          isCardActive -> colorScheme.primary
          item.hasInput -> targetStatusColor.copy(alpha = 0.4f)
          else -> colorScheme.outline
        },
      animationSpec = tween(200),
      label = "subject_card_border",
    )

  val borderWidth by
    animateDpAsState(
      targetValue = if (isCardActive) 1.7.dp else 1.dp,
      animationSpec = tween(180),
      label = "subject_border_width",
    )

  val isPrimaryExamsOnly =
    cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY
  val showTpField =
    cycle != EducationCycle.PRIMARY && item.definition.extraEvalLabel != null && tpOralEnabled

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("subject_card_$subjectId"),
    shape = SubjectCardShape,
    color = colorScheme.surface,
    shadowElevation = if (isCardActive) 4.dp else 0.dp,
    border = BorderStroke(width = borderWidth, color = borderColor),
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

          AnimatedAverageBadge(
            formattedAverage = item.formattedAverage,
            hasInput = item.hasInput,
            isCardActive = isCardActive,
            badgeBg = avgBadgeBg,
            badgeText = avgBadgeText,
          )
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
              subjectId = subjectId,
              field = GradeField.EVAL,
              label = stringResource(R.string.field_eval_full),
              value = item.input.eval,
              placeholder = "0.00",
              isHighlighted = false,
              isOptional = false,
              isActive = activeField == GradeField.EVAL,
              isKeepAlive = keepAliveField == GradeField.EVAL,
              shouldShake = shakeField == GradeField.EVAL,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
              testTag = "input_${subjectId}_eval",
              modifier = Modifier.weight(1f),
            )
          }
          GradeInputPill(
            subjectId = subjectId,
            field = GradeField.EXAM,
            label = stringResource(R.string.field_exam_primary),
            value = item.input.exam,
            placeholder = "0.00",
            isHighlighted = true,
            isOptional = false,
            isActive = activeField == GradeField.EXAM,
            isKeepAlive = keepAliveField == GradeField.EXAM,
            shouldShake = shakeField == GradeField.EXAM,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled && !isLastCard,
            onActivate = onActivateField,
            onDeactivate = onDeactivateField,
            onNext = onNextField,
            onValueChange = onGradeChange,
            testTag = "input_${subjectId}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      } else if (showTpField) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GradeInputPill(
              subjectId = subjectId,
              field = GradeField.EVAL,
              label = stringResource(R.string.field_eval_short),
              value = item.input.eval,
              placeholder = "-",
              isHighlighted = false,
              isOptional = false,
              isActive = activeField == GradeField.EVAL,
              isKeepAlive = keepAliveField == GradeField.EVAL,
              shouldShake = shakeField == GradeField.EVAL,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
              testTag = "input_${subjectId}_eval",
              modifier = Modifier.weight(1f),
            )
            GradeInputPill(
              subjectId = subjectId,
              field = GradeField.TEST1,
              label = stringResource(R.string.field_test1),
              value = item.input.test1,
              placeholder = "-",
              isHighlighted = false,
              isOptional = false,
              isActive = activeField == GradeField.TEST1,
              isKeepAlive = keepAliveField == GradeField.TEST1,
              shouldShake = shakeField == GradeField.TEST1,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
              testTag = "input_${subjectId}_test1",
              modifier = Modifier.weight(1f),
            )
            GradeInputPill(
              subjectId = subjectId,
              field = GradeField.TEST2,
              label = stringResource(R.string.field_test2),
              value = item.input.test2,
              placeholder = stringResource(R.string.field_test2_optional),
              isHighlighted = false,
              isOptional = true,
              isActive = activeField == GradeField.TEST2,
              isKeepAlive = keepAliveField == GradeField.TEST2,
              shouldShake = shakeField == GradeField.TEST2,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
              testTag = "input_${subjectId}_test2",
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GradeInputPill(
              subjectId = subjectId,
              field = GradeField.TP_OR_ORAL,
              label = item.definition.extraEvalLabel,
              value = item.input.tpOrOral,
              placeholder = stringResource(R.string.field_test2_optional),
              isHighlighted = false,
              isOptional = true,
              isActive = activeField == GradeField.TP_OR_ORAL,
              isKeepAlive = keepAliveField == GradeField.TP_OR_ORAL,
              shouldShake = shakeField == GradeField.TP_OR_ORAL,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
              testTag = "input_${subjectId}_tp",
              modifier = Modifier.weight(1f),
            )
            GradeInputPill(
              subjectId = subjectId,
              field = GradeField.EXAM,
              label = stringResource(R.string.field_exam_weighted),
              value = item.input.exam,
              placeholder = "-",
              isHighlighted = true,
              isOptional = false,
              isActive = activeField == GradeField.EXAM,
              isKeepAlive = keepAliveField == GradeField.EXAM,
              shouldShake = shakeField == GradeField.EXAM,
              shakeSequence = shakeSequence,
              useNextAction = autoAdvanceEnabled && !isLastCard,
              onActivate = onActivateField,
              onDeactivate = onDeactivateField,
              onNext = onNextField,
              onValueChange = onGradeChange,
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
            subjectId = subjectId,
            field = GradeField.EVAL,
            label = stringResource(R.string.field_eval_short),
            value = item.input.eval,
            placeholder = "-",
            isHighlighted = false,
            isOptional = false,
            isActive = activeField == GradeField.EVAL,
            isKeepAlive = keepAliveField == GradeField.EVAL,
            shouldShake = shakeField == GradeField.EVAL,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled,
            onActivate = onActivateField,
            onDeactivate = onDeactivateField,
            onNext = onNextField,
            onValueChange = onGradeChange,
            testTag = "input_${subjectId}_eval",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            subjectId = subjectId,
            field = GradeField.TEST1,
            label = stringResource(R.string.field_test1),
            value = item.input.test1,
            placeholder = "-",
            isHighlighted = false,
            isOptional = false,
            isActive = activeField == GradeField.TEST1,
            isKeepAlive = keepAliveField == GradeField.TEST1,
            shouldShake = shakeField == GradeField.TEST1,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled,
            onActivate = onActivateField,
            onDeactivate = onDeactivateField,
            onNext = onNextField,
            onValueChange = onGradeChange,
            testTag = "input_${subjectId}_test1",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            subjectId = subjectId,
            field = GradeField.TEST2,
            label = stringResource(R.string.field_test2),
            value = item.input.test2,
            placeholder = stringResource(R.string.field_test2_optional),
            isHighlighted = false,
            isOptional = true,
            isActive = activeField == GradeField.TEST2,
            isKeepAlive = keepAliveField == GradeField.TEST2,
            shouldShake = shakeField == GradeField.TEST2,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled,
            onActivate = onActivateField,
            onDeactivate = onDeactivateField,
            onNext = onNextField,
            onValueChange = onGradeChange,
            testTag = "input_${subjectId}_test2",
            modifier = Modifier.weight(1f),
          )
          GradeInputPill(
            subjectId = subjectId,
            field = GradeField.EXAM,
            label = stringResource(R.string.field_exam_weighted),
            value = item.input.exam,
            placeholder = "-",
            isHighlighted = true,
            isOptional = false,
            isActive = activeField == GradeField.EXAM,
            isKeepAlive = keepAliveField == GradeField.EXAM,
            shouldShake = shakeField == GradeField.EXAM,
            shakeSequence = shakeSequence,
            useNextAction = autoAdvanceEnabled && !isLastCard,
            onActivate = onActivateField,
            onDeactivate = onDeactivateField,
            onNext = onNextField,
            onValueChange = onGradeChange,
            testTag = "input_${subjectId}_exam",
            modifier = Modifier.weight(1f),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      val trackColor = colorScheme.surfaceVariant
      val progressTarget = item.progressFraction
      val animatedProgress by
        animateFloatAsState(
          targetValue = progressTarget,
          animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
          label = "subject_progress",
        )

      Spacer(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .drawBehind {
              val radius = CornerRadius(size.height / 2f, size.height / 2f)
              drawRoundRect(
                color = trackColor,
                size = size,
                cornerRadius = radius,
              )
              if (animatedProgress > 0f) {
                drawRoundRect(
                  color = statusColor,
                  size = Size(width = size.width * animatedProgress, height = size.height),
                  cornerRadius = radius,
                )
              }
            },
      )
    }
  }
}

@Composable
private fun AnimatedAverageBadge(
  formattedAverage: String,
  hasInput: Boolean,
  isCardActive: Boolean,
  badgeBg: androidx.compose.ui.graphics.Color,
  badgeText: androidx.compose.ui.graphics.Color,
) {
  if (isCardActive && hasInput) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(formattedAverage) {
      popScale.animateTo(1.12f, animationSpec = tween(90))
      popScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium))
    }
    Box(
      modifier =
        Modifier
          .graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
          }
          .clip(SubjectBadgeShape)
          .background(badgeBg)
          .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Text(
        text = formattedAverage,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Black,
        color = badgeText,
      )
    }
  } else {
    Box(
      modifier =
        Modifier
          .clip(SubjectBadgeShape)
          .background(badgeBg)
          .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Text(
        text = formattedAverage,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Black,
        color = badgeText,
      )
    }
  }
}

@Composable
private fun GradeInputPill(
  subjectId: String,
  field: GradeField,
  label: String,
  value: String,
  placeholder: String,
  isHighlighted: Boolean,
  isOptional: Boolean,
  isActive: Boolean,
  isKeepAlive: Boolean,
  shouldShake: Boolean,
  shakeSequence: Int,
  useNextAction: Boolean,
  onActivate: (String, GradeField) -> Unit,
  onDeactivate: (String, GradeField) -> Unit,
  onNext: (String, GradeField) -> Unit,
  onValueChange: (String, GradeField, String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val mountEditor = isActive || isKeepAlive || (shouldShake && shakeSequence > 0)
  if (mountEditor) {
    ActiveGradeInputPill(
      subjectId = subjectId,
      field = field,
      label = label,
      value = value,
      placeholder = placeholder,
      isHighlighted = isHighlighted,
      isOptional = isOptional,
      isActive = isActive,
      shouldShake = shouldShake,
      shakeSequence = shakeSequence,
      useNextAction = useNextAction,
      onDeactivate = onDeactivate,
      onNext = onNext,
      onValueChange = onValueChange,
      testTag = testTag,
      modifier = modifier,
    )
  } else {
    PassiveGradeInputPill(
      subjectId = subjectId,
      field = field,
      label = label,
      value = value,
      placeholder = placeholder,
      isHighlighted = isHighlighted,
      isOptional = isOptional,
      onActivate = onActivate,
      testTag = testTag,
      modifier = modifier,
    )
  }
}

@Composable
private fun PassiveGradeInputPill(
  subjectId: String,
  field: GradeField,
  label: String,
  value: String,
  placeholder: String,
  isHighlighted: Boolean,
  isOptional: Boolean,
  onActivate: (String, GradeField) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colorScheme = MaterialTheme.colorScheme
  val containerColor =
    when {
      isHighlighted -> colorScheme.primaryContainer.copy(alpha = 0.72f)
      isOptional -> colorScheme.surfaceVariant.copy(alpha = 0.55f)
      else -> colorScheme.surfaceVariant
    }
  val textColor =
    when {
      value.isEmpty() -> colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
      isHighlighted -> colorScheme.primary
      else -> colorScheme.onSurface
    }
  val pillTextStyle =
    when {
      value.isEmpty() -> MaterialTheme.typography.bodyMedium
      isHighlighted ->
        MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
      else ->
        MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
    }

  Column(
    modifier = modifier,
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
          .then(
            if (isHighlighted) {
              Modifier.border(
                width = 1.dp,
                color = colorScheme.primary.copy(alpha = 0.42f),
                shape = InputPillShape,
              )
            } else {
              Modifier
            },
          )
          .clickable { onActivate(subjectId, field) }
          .testTag(testTag),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = if (value.isEmpty()) placeholder else value,
        style = pillTextStyle,
        color = textColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }
  }
}

@Composable
private fun ActiveGradeInputPill(
  subjectId: String,
  field: GradeField,
  label: String,
  value: String,
  placeholder: String,
  isHighlighted: Boolean,
  isOptional: Boolean,
  isActive: Boolean,
  shouldShake: Boolean,
  shakeSequence: Int,
  useNextAction: Boolean,
  onDeactivate: (String, GradeField) -> Unit,
  onNext: (String, GradeField) -> Unit,
  onValueChange: (String, GradeField, String) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  var isFocused by remember { mutableStateOf(false) }
  var wasFocused by remember { mutableStateOf(false) }
  val shakeOffset = remember { Animatable(0f) }
  val focusManager = LocalFocusManager.current

  val pillScale by
    animateFloatAsState(
      targetValue = if (isFocused || isActive) 1.03f else 1f,
      animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
      label = "pill_focus_scale",
    )

  LaunchedEffect(isActive) {
    if (isActive) {
      runCatching { focusRequester.requestFocus() }
    }
  }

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
      isFocused || isActive -> colorScheme.surface
      isHighlighted -> colorScheme.primaryContainer.copy(alpha = 0.72f)
      isOptional -> colorScheme.surfaceVariant.copy(alpha = 0.55f)
      else -> colorScheme.surfaceVariant
    }

  val focusRingColor =
    when {
      isFocused || isActive -> colorScheme.primary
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
    remember(subjectId, field, onNext, onDeactivate, focusManager) {
      KeyboardActions(
        onNext = { onNext(subjectId, field) },
        onDone = {
          focusManager.clearFocus()
          onDeactivate(subjectId, field)
        },
      )
    }

  var selection by remember { mutableStateOf(TextRange(value.length)) }
  var composition by remember { mutableStateOf<TextRange?>(null) }
  val textFieldValue =
    TextFieldValue(
      text = value,
      selection =
        TextRange(
          selection.start.coerceIn(0, value.length),
          selection.end.coerceIn(0, value.length),
        ),
      composition = composition,
    )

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
      fontWeight = if (isHighlighted || isActive) FontWeight.ExtraBold else FontWeight.Medium,
      color = if (isHighlighted || isActive) colorScheme.primary else colorScheme.onSurfaceVariant,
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
            width = if (isFocused || isActive) 1.9.dp else 1.dp,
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
        value = textFieldValue,
        onValueChange = { updated ->
          selection = updated.selection
          composition = updated.composition
          if (updated.text != value) {
            onValueChange(subjectId, field, updated.text)
          }
        },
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
            .onFocusChanged { focusState ->
              isFocused = focusState.isFocused
              if (focusState.isFocused) {
                wasFocused = true
              } else if (wasFocused && isActive) {
                wasFocused = false
                onDeactivate(subjectId, field)
              }
            }
            .testTag(testTag),
      )
    }
  }
}
