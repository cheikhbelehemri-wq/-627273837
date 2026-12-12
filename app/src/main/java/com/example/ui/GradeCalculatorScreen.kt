package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DeveloperContactCard
import com.example.ui.components.FinalResultCard
import com.example.ui.components.FormulaAndOptionalCard
import com.example.ui.components.HeaderSection
import com.example.ui.components.QuickActionsRow
import com.example.ui.components.StickyLiveResultBar
import com.example.ui.components.SubjectCard
import com.example.ui.components.SubjectPerformanceChartCard
import com.example.ui.components.TotalsSummaryCard
import kotlinx.coroutines.launch

private const val DEVELOPER_INSTAGRAM_URL =
  "https://www.instagram.com/xei5h?cnvx=MXdoeGVuYXBicndqNA=="

@Composable
fun GradeCalculatorScreen(
  uiState: CalculatorUiState,
  isDark: Boolean,
  viewModel: GradeCalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  var shakeTarget by remember { mutableStateOf<Pair<String, GradeField>?>(null) }
  var shakeSequence by remember { mutableIntStateOf(0) }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        is CalculatorEvent.ShowToast -> {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = event.message,
            duration = SnackbarDuration.Short,
          )
        }
        is CalculatorEvent.MaxScoreExceeded -> {
          shakeTarget = event.subjectId to event.field
          shakeSequence += 1
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.toast_max_score_format, event.maxScore),
            duration = SnackbarDuration.Short,
          )
        }
        is CalculatorEvent.CopyText -> {
          clipboardManager.setText(AnnotatedString(event.text))
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = context.getString(R.string.toast_copied),
            duration = SnackbarDuration.Short,
          )
        }
        is CalculatorEvent.ShareText -> {
          val intent =
            Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_TEXT, event.text)
            }
          context.startActivity(Intent.createChooser(intent, context.getString(R.string.btn_share_result)))
        }
      }
    }
  }

  val isResultVisible by remember {
    derivedStateOf {
      listState.layoutInfo.visibleItemsInfo.any { it.key == "final_result_card" }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier =
          Modifier
            .navigationBarsPadding()
            .imePadding()
            .padding(bottom = if (!isResultVisible) 76.dp else 12.dp, start = 16.dp, end = 16.dp),
      ) { data ->
        Snackbar(
          shape = RoundedCornerShape(16.dp),
          containerColor = MaterialTheme.colorScheme.onSurface,
          contentColor = MaterialTheme.colorScheme.surface,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = data.visuals.message,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    },
    bottomBar = {
      AnimatedVisibility(
        visible = !isResultVisible,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
      ) {
        StickyLiveResultBar(
          finalAverage = uiState.finalAverage,
          maxScore = uiState.currentCycle.maxScore.toInt(),
          mentionTier = uiState.mentionTier,
          hasAnyInput = uiState.hasAnyInput,
          onClick = {
            coroutineScope.launch {
              val targetIdx =
                listState.layoutInfo.totalItemsCount.let { total ->
                  if (total >= 4) total - 4 else 0
                }
              listState.animateScrollToItem(targetIdx)
            }
          },
        )
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
    ) {
      val isWide = maxWidth >= 640.dp
      val subjectRows =
        remember(uiState.activeSubjects, isWide) {
          if (isWide) uiState.activeSubjects.chunked(2) else uiState.activeSubjects.map { listOf(it) }
        }

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        item(key = "header", contentType = "header") {
          HeaderSection(
            isDark = isDark,
            currentCycle = uiState.currentCycle,
            currentLevel = uiState.currentLevel,
            availableLevels = uiState.availableLevels,
            onToggleTheme = { viewModel.toggleTheme(isDark) },
            onSelectCycle = viewModel::selectCycle,
            onSelectLevel = viewModel::selectLevel,
          )
        }

        item(key = "formula_card", contentType = "formula_card") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp),
            contentAlignment = Alignment.Center,
          ) {
            FormulaAndOptionalCard(
              cycle = uiState.currentCycle,
              optionalToggles = uiState.optionalToggles,
              onToggleOptional = viewModel::toggleOptionalSubject,
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        item(key = "quick_actions", contentType = "quick_actions") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            QuickActionsRow(
              onFillDemo = viewModel::fillDemoData,
              onResetAll = viewModel::resetAll,
              onCopyResult = viewModel::copyResult,
              onShareResult = viewModel::shareResult,
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        itemsIndexed(
          items = subjectRows,
          key = { _, row -> row.joinToString("_") { "${uiState.currentCycle.key}_${uiState.currentLevel.id}_${it.definition.id}" } },
          contentType = { _, _ -> "subject_row" },
        ) { rowIndex, rowItems ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            rowItems.forEachIndexed { colIndex, cardItem ->
              val flatIndex = if (isWide) rowIndex * 2 + colIndex else rowIndex
              SubjectCard(
                item = cardItem,
                index = flatIndex,
                cycle = uiState.currentCycle,
                shakeTrigger = shakeTarget,
                shakeSequence = shakeSequence,
                onGradeChange = viewModel::updateGrade,
                modifier = Modifier.weight(1f),
              )
            }
            if (isWide && rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }

        item(key = "totals_summary", contentType = "totals_summary") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            TotalsSummaryCard(
              totalCoeff = uiState.totalCoeff,
              totalPoints = uiState.totalPoints,
              enteredCount = uiState.enteredSubjectsCount,
              totalSubjectsCount = uiState.activeSubjects.size,
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        item(key = "final_result_card", contentType = "final_result_card") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            FinalResultCard(
              cycle = uiState.currentCycle,
              levelName = uiState.currentLevel.name,
              finalAverage = uiState.finalAverage,
              mentionTier = uiState.mentionTier,
              hasAnyInput = uiState.hasAnyInput,
              isDark = isDark,
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        item(key = "performance_chart", contentType = "performance_chart") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            SubjectPerformanceChartCard(
              subjects = uiState.activeSubjects,
              cycle = uiState.currentCycle,
              hasAnyInput = uiState.hasAnyInput,
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        item(key = "developer_contact", contentType = "developer_contact") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp),
            contentAlignment = Alignment.Center,
          ) {
            DeveloperContactCard(
              onOpenInstagram = {
                val opened =
                  runCatching {
                    val intent =
                      Intent(Intent.ACTION_VIEW, Uri.parse(DEVELOPER_INSTAGRAM_URL)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                      }
                    context.startActivity(intent)
                  }.isSuccess
                if (!opened) {
                  coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                      message = context.getString(R.string.toast_open_link_error),
                      duration = SnackbarDuration.Short,
                    )
                  }
                }
              },
              modifier = Modifier.widthIn(max = 960.dp),
            )
          }
        }

        item(key = "footer", contentType = "footer") {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 12.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.footer_note),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}
