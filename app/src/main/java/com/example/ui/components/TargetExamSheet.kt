package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.data.TargetExamPlan
import com.example.data.TargetExamStatus
import kotlin.math.roundToInt

private val SheetCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val CardShape18 = RoundedCornerShape(18.dp)
private val RowCardShape14 = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TargetExamSheet(
  cycle: EducationCycle,
  onComputePlan: (Double) -> TargetExamPlan,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val maxScore = cycle.maxScore.toFloat()
  val defaultTarget = if (cycle == EducationCycle.PRIMARY) 5.0f else 10.0f
  var targetFloat by remember(cycle) { mutableFloatStateOf(defaultTarget) }

  val roundedTarget = remember(targetFloat) { (targetFloat * 4f).roundToInt() / 4.0 }
  val plan = remember(roundedTarget, onComputePlan) { onComputePlan(roundedTarget) }

  val presets =
    remember(cycle) {
      if (cycle == EducationCycle.PRIMARY) {
        listOf(5.0, 6.0, 7.0, 8.0, 9.0)
      } else {
        listOf(10.0, 12.0, 14.0, 16.0, 18.0)
      }
    }

  val colorScheme = MaterialTheme.colorScheme
  val statusColor =
    when (plan.globalStatus) {
      TargetExamStatus.ACHIEVED -> colorScheme.secondary
      TargetExamStatus.NEEDED -> colorScheme.primary
      TargetExamStatus.IMPOSSIBLE -> colorScheme.error
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    shape = SheetCornerShape,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
    ) {
      Text(
        text = stringResource(R.string.target_sheet_title),
        style = MaterialTheme.typography.titleLarge,
        color = colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.target_sheet_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.target_presets_label),
        style = MaterialTheme.typography.labelSmall,
        color = colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.forEach { preset ->
          val isSelected = kotlin.math.abs(roundedTarget - preset) < 0.05
          Surface(
            onClick = { targetFloat = preset.toFloat() },
            shape = CircleShape,
            color = if (isSelected) colorScheme.primary else colorScheme.surfaceVariant,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("target_preset_${preset.toInt()}"),
          ) {
            Text(
              text = "${preset.toInt()}/${cycle.maxScore.toInt()}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Slider(
          value = targetFloat,
          onValueChange = { targetFloat = it },
          valueRange = 0f..maxScore,
          colors =
            SliderDefaults.colors(
              thumbColor = colorScheme.primary,
              activeTrackColor = colorScheme.primary,
            ),
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier =
            Modifier
              .clip(RowCardShape14)
              .background(colorScheme.primaryContainer)
              .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Text(
            text = "${plan.formattedTargetAverage}/${cycle.maxScore.toInt()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = colorScheme.primary,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Global summary card
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("target_global_summary"),
        shape = CardShape18,
        color = statusColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.target_global_needed_label),
              style = MaterialTheme.typography.labelMedium,
              color = colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "${plan.formattedGlobalRequiredExam} / ${cycle.maxScore.toInt()}",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Black,
              color = statusColor,
            )
          }
          Text(
            text = plan.summaryMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = stringResource(R.string.target_subject_breakdown_title),
        style = MaterialTheme.typography.titleMedium,
        color = colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth().height(260.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(plan.subjectNeeds, key = { it.subjectId }) { item ->
          val badgeColor =
            when (item.status) {
              TargetExamStatus.ACHIEVED -> colorScheme.secondary
              TargetExamStatus.NEEDED -> colorScheme.primary
              TargetExamStatus.IMPOSSIBLE -> colorScheme.error
            }
          val badgeText =
            when (item.status) {
              TargetExamStatus.ACHIEVED -> stringResource(R.string.target_status_achieved)
              TargetExamStatus.IMPOSSIBLE ->
                "${stringResource(R.string.target_status_impossible)} (${GradeCalculatorLogic.formatScore(item.requiredExam)})"
              TargetExamStatus.NEEDED ->
                stringResource(R.string.target_status_needed_format, item.formattedRequiredExam)
            }

          Surface(
            shape = RowCardShape14,
            color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = item.subjectName,
                  style = MaterialTheme.typography.labelLarge,
                  color = colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    if (item.existingExamText.isNotBlank()) {
                      "×${item.coeff} • الاختبار المدخل: ${item.existingExamText}"
                    } else {
                      "×${item.coeff} • الاختبار غير مدخل"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                )
              }

              Box(
                modifier =
                  Modifier
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
              ) {
                Text(
                  text = badgeText,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = badgeColor,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
      HorizontalDivider(color = colorScheme.outline.copy(alpha = 0.4f))
    }
  }
}
