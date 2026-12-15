package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnnualSummary
import com.example.data.EducationCycle
import com.example.data.SavedResultSnapshot

private val AnnualSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val AnnualCardShape = RoundedCornerShape(20.dp)
private val SnapshotRowShape = RoundedCornerShape(16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnualAndHistorySheet(
  cycle: EducationCycle,
  levelName: String,
  annualSummary: AnnualSummary,
  savedSnapshots: List<SavedResultSnapshot>,
  onSaveCurrentSnapshot: () -> Unit,
  onDeleteSnapshot: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme
  val annualAccent =
    when {
      annualSummary.enteredTrimestersCount == 0 -> colorScheme.primary
      annualSummary.isPassing -> colorScheme.secondary
      else -> colorScheme.error
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colorScheme.surface,
    shape = AnnualSheetShape,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "annual_header") {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = stringResource(R.string.annual_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
          )
          Text(
            text = "${cycle.displayName} — $levelName",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.primary,
          )
        }
      }

      item(key = "annual_summary_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("annual_summary_card"),
          shape = AnnualCardShape,
          color = annualAccent.copy(alpha = 0.11f),
          border = BorderStroke(1.2.dp, annualAccent.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.annual_average_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = colorScheme.onSurface,
                )
                Text(
                  text = stringResource(R.string.annual_trimesters_entered_format, annualSummary.enteredTrimestersCount),
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "${annualSummary.formattedAnnualAverage} / ${cycle.maxScore.toInt()}",
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Black,
                  color = annualAccent,
                )
                if (annualSummary.enteredTrimestersCount > 0) {
                  Box(
                    modifier =
                      Modifier
                        .clip(CircleShape)
                        .background(annualAccent.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                  ) {
                    Text(
                      text =
                        stringResource(
                          if (annualSummary.isPassing) R.string.annual_passing_badge else R.string.annual_failing_badge,
                        ),
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = annualAccent,
                    )
                  }
                }
              }
            }

            // Trimester 1-3 Breakdown Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              annualSummary.entries.forEach { entry ->
                val triColor =
                  when {
                    !entry.hasInput -> colorScheme.onSurfaceVariant
                    entry.isPassing -> colorScheme.secondary
                    else -> colorScheme.error
                  }
                Surface(
                  shape = SnapshotRowShape,
                  color = colorScheme.surface,
                  border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.6f)),
                  modifier = Modifier.weight(1f),
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = entry.trimester.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = colorScheme.onSurfaceVariant,
                      maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = if (entry.hasInput) entry.formattedAverage else "--",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Black,
                      color = triColor,
                    )
                  }
                }
              }
            }

            // Mini Trend Line across entered trimesters
            val enteredEntries = annualSummary.entries.filter { it.hasInput }
            if (enteredEntries.size >= 2) {
              val lineColor = annualAccent
              val gridColor = colorScheme.outlineVariant
              Canvas(
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                val passY = size.height * 0.5f
                drawLine(
                  color = gridColor,
                  start = Offset(0f, passY),
                  end = Offset(size.width, passY),
                  strokeWidth = 1.5.dp.toPx(),
                )
                val stepX = size.width / (enteredEntries.size - 1).coerceAtLeast(1)
                val path = Path()
                val points =
                  enteredEntries.mapIndexed { i, item ->
                    Offset(
                      x = i * stepX,
                      y = size.height * (1f - item.ratioFloat),
                    )
                  }
                points.forEachIndexed { idx, pt ->
                  if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                drawPath(
                  path = path,
                  color = lineColor,
                  style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                points.forEach { pt ->
                  drawCircle(color = lineColor, radius = 5.dp.toPx(), center = pt)
                }
              }
            }

            if (annualSummary.trendText.isNotEmpty()) {
              Text(
                text = annualSummary.trendText,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurface,
              )
            }

            if (annualSummary.rescueSummaryText.isNotEmpty()) {
              Surface(
                shape = SnapshotRowShape,
                color = colorScheme.surface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, annualAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = annualSummary.rescueSummaryText,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = annualAccent,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }
      }

      item(key = "history_header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.history_section_title),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onSurface,
          )
          Button(
            onClick = onSaveCurrentSnapshot,
            shape = CircleShape,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("save_snapshot_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.BookmarkAdd,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text = stringResource(R.string.history_save_now),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      if (savedSnapshots.isEmpty()) {
        item(key = "history_empty") {
          Surface(
            shape = SnapshotRowShape,
            color = colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = stringResource(R.string.history_empty),
              style = MaterialTheme.typography.bodyMedium,
              color = colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(savedSnapshots, key = { it.id }) { snap ->
          val snapAccent = if (snap.isPassing) colorScheme.secondary else colorScheme.error
          Surface(
            shape = SnapshotRowShape,
            color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = "${snap.trimesterName} • ${snap.levelName}",
                  style = MaterialTheme.typography.labelLarge,
                  color = colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${snap.mentionLabel} • ${snap.dateLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier
                      .clip(CircleShape)
                      .background(snapAccent.copy(alpha = 0.14f))
                      .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                  Text(
                    text = "${snap.formattedAverage}/${snap.maxScoreInt}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = snapAccent,
                  )
                }
                IconButton(
                  onClick = { onDeleteSnapshot(snap.id) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      item(key = "annual_bottom_space") {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
