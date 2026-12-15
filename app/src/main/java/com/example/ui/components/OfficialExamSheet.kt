package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AcademicLevel
import com.example.data.OfficialExamMode
import com.example.data.OfficialExamSummary

private val ExamSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val ExamCardShape = RoundedCornerShape(18.dp)
private val ExamRowShape = RoundedCornerShape(14.dp)
private val ExamInputShape = RoundedCornerShape(11.dp)
private val ExamNextKeyboard =
  KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
private val ExamDoneKeyboard =
  KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OfficialExamSheet(
  summary: OfficialExamSummary,
  bacStreams: List<AcademicLevel>,
  onSelectMode: (OfficialExamMode) -> Unit,
  onSelectBacStream: (String) -> Unit,
  onToggleOptional: (String) -> Unit,
  onGradeChange: (String, String) -> Unit,
  onSelectWeightedSubject: (String) -> Unit,
  onFillDemo: () -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme
  val focusManager = LocalFocusManager.current
  val requesters =
    remember(summary.mode, summary.streamId, summary.activeSubjects.size) {
      List(summary.activeSubjects.size) { FocusRequester() }
    }

  val accentColor =
    when {
      !summary.hasAnyInput -> colorScheme.primary
      summary.isPassing -> colorScheme.secondary
      else -> colorScheme.error
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    shape = ExamSheetShape,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item(key = "exam_header") {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = stringResource(R.string.exam_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(10.dp))

          // Mode Selector: BEM vs BAC
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OfficialExamMode.entries.forEach { mode ->
              val selected = mode == summary.mode
              Surface(
                onClick = { onSelectMode(mode) },
                shape = ExamRowShape,
                color = if (selected) colorScheme.primary else colorScheme.surfaceVariant,
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("exam_mode_${mode.key}"),
              ) {
                Box(
                  modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = mode.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          if (summary.mode == OfficialExamMode.BAC) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              bacStreams.forEach { stream ->
                val isSelected = stream.id == summary.streamId
                val shortTitle = stream.name.substringAfter("— ").ifBlank { stream.name }
                Surface(
                  onClick = { onSelectBacStream(stream.id) },
                  shape = CircleShape,
                  color =
                    if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                  border =
                    if (isSelected) BorderStroke(1.dp, colorScheme.primary) else null,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text(
                    text = shortTitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          if (summary.optionalToggles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              summary.optionalToggles.forEach { sub ->
                val active = summary.optionalStates[sub.id] ?: sub.defaultActive
                Surface(
                  onClick = { onToggleOptional(sub.id) },
                  shape = CircleShape,
                  color = if (active) colorScheme.secondary else colorScheme.surfaceVariant,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text(
                    text = "${if (active) "✓" else "+"} ${sub.shortOptionalName}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (active) colorScheme.onSecondary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Quick Fill & Reset Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onFillDemo,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Text(text = stringResource(R.string.btn_demo_grades), style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(
              onClick = onReset,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Text(text = stringResource(R.string.btn_reset_all), style = MaterialTheme.typography.labelSmall)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Result Banner
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("official_exam_result_card"),
            shape = ExamCardShape,
            color = accentColor.copy(alpha = 0.12f),
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "${summary.formattedAverage} / 20",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = accentColor,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = summary.mentionLabel,
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "المجموع: ${summary.formattedTotalPoints} • المعاملات: ${summary.totalCoeff}",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
              )
            }
          }

          // BAC Weighted University Average Section
          if (summary.mode == OfficialExamMode.BAC) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("bac_weighted_card"),
              shape = ExamCardShape,
              color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
              border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.7f)),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = stringResource(R.string.exam_weighted_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.primary,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "${summary.formattedWeightedAverage} / 20",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = colorScheme.primary,
                  )
                }
                Text(
                  text = stringResource(R.string.exam_weighted_formula),
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                )
                Text(
                  text = stringResource(R.string.exam_weighted_subject_label),
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurface,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  summary.activeSubjects.take(6).forEach { item ->
                    val chosen = item.definition.id == summary.weightedSubjectId
                    Surface(
                      onClick = { onSelectWeightedSubject(item.definition.id) },
                      shape = CircleShape,
                      color = if (chosen) colorScheme.primary else colorScheme.surface,
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Text(
                        text = item.definition.name,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (chosen) colorScheme.onPrimary else colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      itemsIndexed(
        items = summary.activeSubjects,
        key = { _, item -> item.definition.id },
      ) { idx, item ->
        val isLast = idx == summary.activeSubjects.lastIndex
        val cursorBrush = remember(colorScheme.primary) { SolidColor(colorScheme.primary) }
        val textStyle =
          remember(colorScheme.onSurface) {
            androidx.compose.ui.text.TextStyle(
              fontWeight = FontWeight.ExtraBold,
              color = colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
          }

        Surface(
          shape = ExamRowShape,
          color = colorScheme.surfaceVariant.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = item.definition.name,
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "×${item.definition.coeff} • المجموع: ${item.formattedPoints}",
                style = MaterialTheme.typography.labelSmall,
                color =
                  when {
                    !item.hasInput -> colorScheme.onSurfaceVariant
                    item.isPassing -> colorScheme.secondary
                    else -> colorScheme.error
                  },
              )
            }

            Box(
              modifier =
                Modifier
                  .width(86.dp)
                  .height(44.dp)
                  .clip(ExamInputShape)
                  .background(colorScheme.surface)
                  .border(1.dp, colorScheme.outline, ExamInputShape),
              contentAlignment = Alignment.Center,
            ) {
              if (item.gradeText.isEmpty()) {
                Text(
                  text = "/20",
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
              }
              BasicTextField(
                value = item.gradeText,
                onValueChange = { onGradeChange(item.definition.id, it) },
                singleLine = true,
                textStyle = textStyle,
                keyboardOptions = if (isLast) ExamDoneKeyboard else ExamNextKeyboard,
                keyboardActions =
                  KeyboardActions(
                    onNext = {
                      if (!isLast) requesters.getOrNull(idx + 1)?.requestFocus()
                    },
                    onDone = { focusManager.clearFocus() },
                  ),
                cursorBrush = cursorBrush,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .focusRequester(requesters[idx])
                    .testTag("exam_input_${item.definition.id}"),
              )
            }
          }
        }
      }

      item(key = "exam_bottom_space") {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
