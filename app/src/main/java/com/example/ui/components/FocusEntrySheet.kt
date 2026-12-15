package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationCycle
import com.example.data.PrimaryCalculationMode
import com.example.ui.GradeField
import com.example.ui.SubjectCardUiState

private val FocusSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val FocusCardShape = RoundedCornerShape(22.dp)
private val FocusFieldShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FocusEntrySheet(
  cycle: EducationCycle,
  primaryMode: PrimaryCalculationMode,
  tpOralEnabled: Boolean,
  subjects: List<SubjectCardUiState>,
  formattedOverallAverage: String,
  maxScoreInt: Int,
  onGradeChange: (subjectId: String, field: GradeField, value: String) -> Unit,
  onNudgeExam: (subjectId: String, delta: Double) -> Unit,
  onDismiss: () -> Unit,
) {
  if (subjects.isEmpty()) {
    onDismiss()
    return
  }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val haptics = LocalHapticFeedback.current
  val colorScheme = MaterialTheme.colorScheme
  var currentIndex by remember(subjects.size) { mutableIntStateOf(0) }
  val safeIndex = currentIndex.coerceIn(0, subjects.lastIndex)
  val item = subjects[safeIndex]
  val subId = item.definition.id

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    shape = FocusSheetShape,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.focus_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
          )
          Text(
            text = "${safeIndex + 1} / ${subjects.size}",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }

        Surface(
          shape = CircleShape,
          color = colorScheme.primaryContainer,
        ) {
          Text(
            text = "$formattedOverallAverage / $maxScoreInt",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      AnimatedContent(
        targetState = item,
        contentKey = { it.definition.id },
        transitionSpec = { fadeIn().togetherWith(fadeOut()) },
        label = "focus_subject_card",
      ) { activeItem ->
        val statusColor =
          when {
            activeItem.hasInput && activeItem.isPassing -> colorScheme.secondary
            activeItem.hasInput && !activeItem.isPassing -> colorScheme.error
            else -> colorScheme.primary
          }

        Surface(
          shape = FocusCardShape,
          color = colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth().testTag("focus_active_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(statusColor.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = subjectIconFor(activeItem.definition.id),
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = activeItem.definition.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (!(cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY)) {
                    Text(
                      text = stringResource(R.string.coeff_badge_format, activeItem.effectiveCoeff),
                      style = MaterialTheme.typography.labelSmall,
                      color = colorScheme.primary,
                    )
                  }
                }
              }

              Box(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                Text(
                  text = activeItem.formattedAverage,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                  color = statusColor,
                )
              }
            }

            if (cycle == EducationCycle.PRIMARY) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                if (primaryMode == PrimaryCalculationMode.CLASSIC_WITH_EVAL) {
                  FocusGradeField(
                    label = stringResource(R.string.field_eval_full),
                    value = activeItem.input.eval,
                    isHighlighted = false,
                    onValueChange = { onGradeChange(activeItem.definition.id, GradeField.EVAL, it) },
                    modifier = Modifier.weight(1f),
                  )
                }
                FocusGradeField(
                  label = stringResource(R.string.field_exam_primary),
                  value = activeItem.input.exam,
                  isHighlighted = true,
                  onValueChange = { onGradeChange(activeItem.definition.id, GradeField.EXAM, it) },
                  modifier = Modifier.weight(1f),
                )
              }
            } else {
              val showTp = activeItem.definition.extraEvalLabel != null && tpOralEnabled
              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 3,
              ) {
                FocusGradeField(
                  label = stringResource(R.string.field_eval_short),
                  value = activeItem.input.eval,
                  isHighlighted = false,
                  onValueChange = { onGradeChange(activeItem.definition.id, GradeField.EVAL, it) },
                  modifier = Modifier.weight(1f),
                )
                FocusGradeField(
                  label = stringResource(R.string.field_test1),
                  value = activeItem.input.test1,
                  isHighlighted = false,
                  onValueChange = { onGradeChange(activeItem.definition.id, GradeField.TEST1, it) },
                  modifier = Modifier.weight(1f),
                )
                FocusGradeField(
                  label = stringResource(R.string.field_test2),
                  value = activeItem.input.test2,
                  isHighlighted = false,
                  onValueChange = { onGradeChange(activeItem.definition.id, GradeField.TEST2, it) },
                  modifier = Modifier.weight(1f),
                )
                if (showTp) {
                  FocusGradeField(
                    label = activeItem.definition.extraEvalLabel ?: "TP",
                    value = activeItem.input.tpOrOral,
                    isHighlighted = false,
                    onValueChange = { onGradeChange(activeItem.definition.id, GradeField.TP_OR_ORAL, it) },
                    modifier = Modifier.weight(1f),
                  )
                }
                FocusGradeField(
                  label = stringResource(R.string.field_exam_weighted),
                  value = activeItem.input.exam,
                  isHighlighted = true,
                  onValueChange = { onGradeChange(activeItem.definition.id, GradeField.EXAM, it) },
                  modifier = Modifier.weight(1f),
                )
              }
            }

            // Fast exam nudge chips
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf(-0.25 to "-0.25", 0.25 to "+0.25", 0.5 to "+0.50", 1.0 to "+1.0").forEach { (delta, label) ->
                Surface(
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNudgeExam(subId, delta)
                  },
                  shape = CircleShape,
                  color =
                    if (delta < 0) colorScheme.errorContainer.copy(alpha = 0.65f) else colorScheme.primaryContainer,
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
                ) {
                  Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.ExtraBold,
                      color = if (delta < 0) colorScheme.error else colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (safeIndex > 0) currentIndex = safeIndex - 1
          },
          enabled = safeIndex > 0,
          shape = CircleShape,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("focus_prev_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(4.dp))
          Text(
            text = stringResource(R.string.focus_prev_subject),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Button(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (safeIndex < subjects.lastIndex) {
              currentIndex = safeIndex + 1
            } else {
              onDismiss()
            }
          },
          shape = CircleShape,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("focus_next_btn"),
        ) {
          Text(
            text =
              if (safeIndex < subjects.lastIndex) {
                stringResource(R.string.focus_next_subject)
              } else {
                stringResource(R.string.result_save_short)
              },
            style = MaterialTheme.typography.labelLarge,
          )
          if (safeIndex < subjects.lastIndex) {
            Spacer(modifier = Modifier.size(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FocusGradeField(
  label: String,
  value: String,
  isHighlighted: Boolean,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val colorScheme = MaterialTheme.colorScheme
  val baseStyle = MaterialTheme.typography.titleMedium
  val textStyle =
    remember(baseStyle, isHighlighted, colorScheme.primary, colorScheme.onSurface) {
      baseStyle.copy(
        fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.ExtraBold,
        color = if (isHighlighted) colorScheme.primary else colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
    }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (isHighlighted) colorScheme.primary else colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(48.dp)
          .clip(FocusFieldShape)
          .background(
            when {
              isFocused -> colorScheme.surface
              isHighlighted -> colorScheme.primaryContainer
              else -> colorScheme.surface
            },
          )
          .border(
            width = if (isFocused) 1.8.dp else 1.dp,
            color = if (isFocused || isHighlighted) colorScheme.primary else colorScheme.outline,
            shape = FocusFieldShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (value.isEmpty()) {
        Text(
          text = "-",
          style = MaterialTheme.typography.bodyMedium,
          color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        cursorBrush = SolidColor(colorScheme.primary),
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .onFocusChanged { isFocused = it.isFocused },
      )
    }
  }
}
