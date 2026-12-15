package com.example.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EducationCycle
import com.example.data.PrimaryCalculationMode
import com.example.data.Trimester
import com.example.ui.components.AnnualAndHistorySheet
import com.example.ui.components.DeveloperContactCard
import com.example.ui.components.ExemptRestoreStrip
import com.example.ui.components.FinalResultCard
import com.example.ui.components.FocusEntrySheet
import com.example.ui.components.FormulaAndOptionalCard
import com.example.ui.components.HeaderSection
import com.example.ui.components.OfficialExamSheet
import com.example.ui.components.ProjectsBonusCard
import com.example.ui.components.StickyLiveResultBar
import com.example.ui.components.SubjectCard
import com.example.ui.components.SubjectPerformanceChartCard
import com.example.ui.components.SubjectsSectionHeader
import com.example.ui.components.TargetExamSheet
import androidx.core.view.WindowCompat
import com.example.ui.components.TotalsSummaryCard
import kotlin.math.abs
import kotlinx.coroutines.launch

private const val DEVELOPER_INSTAGRAM_URL =
  "https://www.instagram.com/xei5h?cnvx=MXdoeGVuYXBicndqNA=="

private val SnackbarShape = RoundedCornerShape(16.dp)
private val MaxContentWidth = 960.dp

@Immutable
private data class SubjectRowUi(
  val key: String,
  val items: List<SubjectCardUiState>,
)

@OptIn(ExperimentalLayoutApi::class)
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

  var showTargetSheet by remember { mutableStateOf(false) }
  var showExamSheet by remember { mutableStateOf(false) }
  var showAnnualSheet by remember { mutableStateOf(false) }
  var showFocusSheet by remember { mutableStateOf(false) }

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
        is CalculatorEvent.ShareFile -> {
          val shared =
            runCatching {
              val intent =
                Intent(Intent.ACTION_SEND).apply {
                  type = event.mimeType
                  putExtra(Intent.EXTRA_STREAM, event.uri)
                  addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
              context.startActivity(Intent.createChooser(intent, event.chooserTitle))
            }.isSuccess
          if (!shared) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
              message = context.getString(R.string.toast_share_file_error),
              duration = SnackbarDuration.Short,
            )
          }
        }
      }
    }
  }

  val isResultVisible by remember {
    derivedStateOf {
      listState.layoutInfo.visibleItemsInfo.any { it.key == "final_result_card" }
    }
  }
  val isHeaderScrolledOut by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
  }
  val isImeVisible = WindowInsets.isImeVisible
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
          !isDark && isHeaderScrolledOut
      }
    }
  }

  val onToggleTheme = remember(viewModel, isDark) { { viewModel.toggleTheme(isDark) } }
  val onSelectCycle = remember(viewModel) { viewModel::selectCycle }
  val onSelectTrimester = remember(viewModel) { viewModel::selectTrimester }
  val onSelectLevel = remember(viewModel) { viewModel::selectLevel }
  val onSetPrimaryMode = remember(viewModel) { viewModel::setPrimaryMode }
  val onToggleTpOral = remember(viewModel) { viewModel::toggleTpOralEnabled }
  val onToggleProjectsBonus = remember(viewModel) { viewModel::toggleProjectsBonusEnabled }
  val onToggleOptional = remember(viewModel) { viewModel::toggleOptionalSubject }
  val onToggleAutoAdvance = remember(viewModel) { viewModel::toggleAutoAdvance }
  val onFillDemo = remember(viewModel) { viewModel::fillDemoData }
  val onResetAll = remember(viewModel) { viewModel::resetAll }
  val onCopyResult = remember(viewModel) { viewModel::copyResult }
  val onShareResult = remember(viewModel) { viewModel::shareResult }
  val onGradeChange = remember(viewModel) { viewModel::updateGrade }
  val onProjectChange = remember(viewModel) { viewModel::updateProjectGrade }
  val onReadingChange = remember(viewModel) { viewModel::updateReadingGrade }

  val onScrollToResult =
    remember(listState, coroutineScope) {
      {
        coroutineScope.launch {
          val targetIdx =
            listState.layoutInfo.totalItemsCount.let { total ->
              if (total >= 4) total - 4 else 0
            }
          listState.animateScrollToItem(targetIdx)
        }
        Unit
      }
    }

  val onOpenInstagram =
    remember(context, coroutineScope, snackbarHostState) {
      {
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
        Unit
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
            .padding(
              bottom = if (!isResultVisible && !isImeVisible) 78.dp else 12.dp,
              start = 16.dp,
              end = 16.dp,
            ),
      ) { data ->
        Snackbar(
          shape = SnackbarShape,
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
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      val density = LocalDensity.current
      val topSafePx = WindowInsets.statusBars.getTop(density) + with(density) { 14.dp.roundToPx() }
      val bottomSafePx = with(density) { 14.dp.roundToPx() }
      val isWide = maxWidth >= 640.dp
      val scopePrefix = "${uiState.currentCycle.key}_${uiState.currentLevel.id}_${uiState.currentTrimester.key}"
      val subjectIds = remember(uiState.activeSubjects) { uiState.activeSubjects.map { it.definition.id } }
      val lastSubjectId = subjectIds.lastOrNull()
      val hasExemptStrip = uiState.inactiveOptionals.isNotEmpty()
      val headerItemsBeforeSubjects = 3 + if (hasExemptStrip) 1 else 0

      val focusRequesters =
        remember(scopePrefix, subjectIds) {
          subjectIds.associateWith { Array(5) { FocusRequester() } }
        }

      val subjectRows =
        remember(uiState.activeSubjects, isWide, scopePrefix) {
          if (isWide) {
            uiState.activeSubjects.chunked(2).map { pair ->
              SubjectRowUi(
                key = "${scopePrefix}_${pair.joinToString("_") { it.definition.id }}",
                items = pair,
              )
            }
          } else {
            uiState.activeSubjects.map { card ->
              SubjectRowUi(
                key = "${scopePrefix}_${card.definition.id}",
                items = listOf(card),
              )
            }
          }
        }

      val onNextField =
        remember(
          uiState.currentCycle,
          uiState.primaryMode,
          uiState.tpOralEnabled,
          uiState.activeSubjects,
          subjectIds,
          subjectRows,
          headerItemsBeforeSubjects,
          topSafePx,
          bottomSafePx,
          focusRequesters,
          listState,
          coroutineScope,
        ) {
          { subjectId: String, field: GradeField ->
            val cardDef = uiState.activeSubjects.firstOrNull { it.definition.id == subjectId }?.definition
            val fieldsOrder =
              when {
                uiState.currentCycle == EducationCycle.PRIMARY &&
                  uiState.primaryMode == PrimaryCalculationMode.EXAMS_ONLY ->
                  listOf(GradeField.EXAM)
                uiState.currentCycle == EducationCycle.PRIMARY ->
                  listOf(GradeField.EVAL, GradeField.EXAM)
                cardDef?.extraEvalLabel != null && uiState.tpOralEnabled ->
                  listOf(
                    GradeField.EVAL,
                    GradeField.TEST1,
                    GradeField.TEST2,
                    GradeField.TP_OR_ORAL,
                    GradeField.EXAM,
                  )
                else -> listOf(GradeField.EVAL, GradeField.TEST1, GradeField.TEST2, GradeField.EXAM)
              }
            val currentFieldIdx = fieldsOrder.indexOf(field)
            if (currentFieldIdx in 0 until fieldsOrder.lastIndex) {
              val nextField = fieldsOrder[currentFieldIdx + 1]
              val targetIdx =
                when (nextField) {
                  GradeField.EVAL -> 0
                  GradeField.TEST1 -> 1
                  GradeField.TEST2 -> 2
                  GradeField.TP_OR_ORAL -> 3
                  GradeField.EXAM -> 4
                }
              val currentRowIdx =
                subjectRows.indexOfFirst { row -> row.items.any { it.definition.id == subjectId } }
              val requester = focusRequesters[subjectId]?.get(targetIdx)
              if (requester != null) {
                coroutineScope.launch {
                  if (currentRowIdx >= 0) {
                    scrollCardComfortably(
                      listState = listState,
                      lazyItemIndex = headerItemsBeforeSubjects + currentRowIdx,
                      topSafePx = topSafePx,
                      bottomSafePx = bottomSafePx,
                      onlyIfClipped = true,
                    )
                  }
                  runCatching { requester.requestFocus() }
                }
              }
            } else {
              val currentSubIdx = subjectIds.indexOf(subjectId)
              if (currentSubIdx in 0 until subjectIds.lastIndex) {
                val nextSubId = subjectIds[currentSubIdx + 1]
                val nextSubDef = uiState.activeSubjects[currentSubIdx + 1].definition
                val firstFieldIdx =
                  if (uiState.currentCycle == EducationCycle.PRIMARY &&
                    uiState.primaryMode == PrimaryCalculationMode.EXAMS_ONLY
                  ) {
                    4
                  } else {
                    0
                  }
                val nextRequester = focusRequesters[nextSubId]?.get(firstFieldIdx)
                val currentRowIdx =
                  subjectRows.indexOfFirst { row -> row.items.any { it.definition.id == subjectId } }
                val targetRowIdx =
                  subjectRows.indexOfFirst { row -> row.items.any { it.definition.id == nextSubDef.id } }
                if (nextRequester != null) {
                  coroutineScope.launch {
                    if (targetRowIdx >= 0) {
                      scrollCardComfortably(
                        listState = listState,
                        lazyItemIndex = headerItemsBeforeSubjects + targetRowIdx,
                        topSafePx = topSafePx,
                        bottomSafePx = bottomSafePx,
                        onlyIfClipped = targetRowIdx == currentRowIdx,
                      )
                    }
                    runCatching { nextRequester.requestFocus() }
                  }
                }
              }
            }
            Unit
          }
        }

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(bottom = if (!isResultVisible && !isImeVisible) 98.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        item(key = "header", contentType = "header") {
          HeaderSection(
            isDark = isDark,
            currentCycle = uiState.currentCycle,
            currentTrimester = uiState.currentTrimester,
            currentLevel = uiState.currentLevel,
            availableLevels = uiState.availableLevels,
            onToggleTheme = onToggleTheme,
            onSelectCycle = onSelectCycle,
            onSelectTrimester = onSelectTrimester,
            onSelectLevel = onSelectLevel,
            onOpenTargetExam = { showTargetSheet = true },
            onOpenOfficialExam = { showExamSheet = true },
            onOpenAnnualHistory = { showAnnualSheet = true },
          )
        }

        item(key = "formula_card", contentType = "formula_card") {
          val isFirstYearT1Notice =
            uiState.currentCycle == EducationCycle.PRIMARY &&
              uiState.currentLevel.id == "1ap_2ap" &&
              uiState.currentTrimester == Trimester.T1
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            FormulaAndOptionalCard(
              cycle = uiState.currentCycle,
              maxScoreInt = uiState.maxScoreInt,
              primaryMode = uiState.primaryMode,
              tpOralEnabled = uiState.tpOralEnabled,
              projectsBonusEnabled = uiState.projectsBonusEnabled,
              isFirstYearT1Notice = isFirstYearT1Notice,
              optionalToggles = uiState.optionalToggles,
              activeOptionalsCount = uiState.activeOptionalsCount,
              onSetPrimaryMode = onSetPrimaryMode,
              onToggleTpOral = onToggleTpOral,
              onToggleProjectsBonus = onToggleProjectsBonus,
              onToggleOptional = onToggleOptional,
              modifier = Modifier.widthIn(max = MaxContentWidth),
            )
          }
        }

        item(key = "subjects_header", contentType = "subjects_header") {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 10.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            SubjectsSectionHeader(
              autoAdvanceEnabled = uiState.autoAdvanceEnabled,
              onToggleAutoAdvance = onToggleAutoAdvance,
              onOpenFocusMode = { showFocusSheet = true },
              onFillDemo = onFillDemo,
              onResetAll = onResetAll,
              modifier = Modifier.widthIn(max = MaxContentWidth),
            )
          }
        }

        if (hasExemptStrip) {
          item(key = "exempt_restore_strip", contentType = "exempt_restore_strip") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              ExemptRestoreStrip(
                inactiveOptionals = uiState.inactiveOptionals,
                onRestoreOptional = onToggleOptional,
                modifier = Modifier.widthIn(max = MaxContentWidth),
              )
            }
          }
        }

        items(
          items = subjectRows,
          key = { it.key },
          contentType = { "subject_row" },
        ) { row ->
          if (row.items.size == 1 && !isWide) {
            val cardItem = row.items[0]
            val subId = cardItem.definition.id
            val isShakeTarget = shakeTarget?.first == subId
            val reqs = focusRequesters[subId] ?: Array(5) { FocusRequester() }
            SubjectCard(
              item = cardItem,
              cycle = uiState.currentCycle,
              primaryMode = uiState.primaryMode,
              tpOralEnabled = uiState.tpOralEnabled,
              shakeField = if (isShakeTarget) shakeTarget?.second else null,
              shakeSequence = if (isShakeTarget) shakeSequence else 0,
              autoAdvanceEnabled = uiState.autoAdvanceEnabled,
              isLastCard = subId == lastSubjectId,
              evalFocusRequester = reqs[0],
              test1FocusRequester = reqs[1],
              test2FocusRequester = reqs[2],
              tpFocusRequester = reqs[3],
              examFocusRequester = reqs[4],
              onNextField = onNextField,
              onGradeChange = onGradeChange,
              onExemptSubject = if (cardItem.definition.isOptional) onToggleOptional else null,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .widthIn(max = MaxContentWidth)
                  .padding(horizontal = 16.dp)
                  .padding(bottom = 11.dp),
            )
          } else {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .widthIn(max = MaxContentWidth)
                  .padding(horizontal = 16.dp)
                  .padding(bottom = 11.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              row.items.forEach { cardItem ->
                val subId = cardItem.definition.id
                val isShakeTarget = shakeTarget?.first == subId
                val reqs = focusRequesters[subId] ?: Array(5) { FocusRequester() }
                SubjectCard(
                  item = cardItem,
                  cycle = uiState.currentCycle,
                  primaryMode = uiState.primaryMode,
                  tpOralEnabled = uiState.tpOralEnabled,
                  shakeField = if (isShakeTarget) shakeTarget?.second else null,
                  shakeSequence = if (isShakeTarget) shakeSequence else 0,
                  autoAdvanceEnabled = uiState.autoAdvanceEnabled,
                  isLastCard = subId == lastSubjectId,
                  evalFocusRequester = reqs[0],
                  test1FocusRequester = reqs[1],
                  test2FocusRequester = reqs[2],
                  tpFocusRequester = reqs[3],
                  examFocusRequester = reqs[4],
                  onNextField = onNextField,
                  onGradeChange = onGradeChange,
                  onExemptSubject = if (cardItem.definition.isOptional) onToggleOptional else null,
                  modifier = Modifier.weight(1f),
                )
              }
              if (isWide && row.items.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        if (uiState.currentCycle != EducationCycle.PRIMARY && uiState.projectsBonusEnabled) {
          item(key = "projects_bonus_card", contentType = "projects_bonus_card") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 11.dp),
              contentAlignment = Alignment.Center,
            ) {
              ProjectsBonusCard(
                bonus = uiState.projectsBonus,
                onProjectChange = onProjectChange,
                onReadingChange = onReadingChange,
                modifier = Modifier.widthIn(max = MaxContentWidth),
              )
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
              formattedTotalPoints = uiState.formattedTotalPoints,
              enteredCount = uiState.enteredSubjectsCount,
              totalSubjectsCount = uiState.activeSubjects.size,
              modifier = Modifier.widthIn(max = MaxContentWidth),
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
              maxScoreInt = uiState.maxScoreInt,
              finalAverage = uiState.finalAverage,
              formattedFinalAverage = uiState.formattedFinalAverage,
              mentionTier = uiState.mentionTier,
              gradeInsights = uiState.gradeInsights,
              hasAnyInput = uiState.hasAnyInput,
              isDark = isDark,
              onSaveSnapshot = viewModel::saveCurrentSnapshot,
              onExportPng = viewModel::exportReportPng,
              onExportPdf = viewModel::exportReportPdf,
              onCopyResult = onCopyResult,
              onShareResult = onShareResult,
              modifier = Modifier.widthIn(max = MaxContentWidth),
            )
          }
        }

        item(key = "performance_chart", contentType = "performance_chart") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            SubjectPerformanceChartCard(
              enteredSubjects = uiState.enteredSubjects,
              hasAnyInput = uiState.hasAnyInput,
              modifier = Modifier.widthIn(max = MaxContentWidth),
            )
          }
        }

        item(key = "developer_contact", contentType = "developer_contact") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp),
            contentAlignment = Alignment.Center,
          ) {
            DeveloperContactCard(
              onOpenInstagram = onOpenInstagram,
              modifier = Modifier.widthIn(max = MaxContentWidth),
            )
          }
        }

        item(key = "footer", contentType = "footer") {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .widthIn(max = MaxContentWidth)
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

      AnimatedVisibility(
        visible = isHeaderScrolledOut,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter),
      ) {
        Spacer(
          modifier =
            Modifier
              .fillMaxWidth()
              .windowInsetsTopHeight(WindowInsets.statusBars)
              .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f)),
        )
      }

      AnimatedVisibility(
        visible = !isResultVisible && !isImeVisible,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = Modifier.align(Alignment.BottomCenter),
      ) {
        StickyLiveResultBar(
          finalAverage = uiState.finalAverage,
          formattedFinalAverage = uiState.formattedFinalAverage,
          ratioFloat = uiState.gradeInsights.ratioFloat,
          percentageText = uiState.gradeInsights.percentageText,
          maxScoreInt = uiState.maxScoreInt,
          mentionTier = uiState.mentionTier,
          hasAnyInput = uiState.hasAnyInput,
          onClick = onScrollToResult,
        )
      }
    }
  }

  if (showTargetSheet) {
    TargetExamSheet(
      cycle = uiState.currentCycle,
      onComputePlan = viewModel::computeTargetExamPlan,
      onDismiss = { showTargetSheet = false },
    )
  }

  if (showExamSheet) {
    OfficialExamSheet(
      summary = uiState.officialExamSummary,
      bacStreams = uiState.bacStreams,
      onSelectMode = viewModel::selectOfficialExamMode,
      onSelectBacStream = viewModel::selectBacStream,
      onToggleOptional = viewModel::toggleOfficialExamOptional,
      onGradeChange = viewModel::updateOfficialExamGrade,
      onSelectWeightedSubject = viewModel::selectWeightedSubject,
      onFillDemo = viewModel::fillDemoOfficialExam,
      onReset = viewModel::resetOfficialExam,
      onDismiss = { showExamSheet = false },
    )
  }

  if (showAnnualSheet) {
    AnnualAndHistorySheet(
      cycle = uiState.currentCycle,
      levelName = uiState.currentLevel.name,
      annualSummary = uiState.annualSummary,
      savedSnapshots = uiState.savedSnapshots,
      onSaveCurrentSnapshot = viewModel::saveCurrentSnapshot,
      onDeleteSnapshot = viewModel::deleteSnapshot,
      onDismiss = { showAnnualSheet = false },
    )
  }

  if (showFocusSheet) {
    FocusEntrySheet(
      cycle = uiState.currentCycle,
      primaryMode = uiState.primaryMode,
      tpOralEnabled = uiState.tpOralEnabled,
      subjects = uiState.activeSubjects,
      formattedOverallAverage = uiState.formattedFinalAverage,
      maxScoreInt = uiState.maxScoreInt,
      onGradeChange = onGradeChange,
      onNudgeExam = viewModel::nudgeSubjectExam,
      onDismiss = { showFocusSheet = false },
    )
  }
}

private suspend fun scrollCardComfortably(
  listState: LazyListState,
  lazyItemIndex: Int,
  topSafePx: Int,
  bottomSafePx: Int,
  onlyIfClipped: Boolean,
) {
  suspend fun centerItemIfNeeded(allowWhenVisible: Boolean) {
    val info = listState.layoutInfo
    val itemInfo = info.visibleItemsInfo.firstOrNull { it.index == lazyItemIndex } ?: return
    val vpStart = info.viewportStartOffset + topSafePx
    val vpEnd = info.viewportEndOffset - bottomSafePx
    val vpHeight = vpEnd - vpStart
    if (vpHeight <= 0) return

    val fullyInside = itemInfo.offset >= vpStart && (itemInfo.offset + itemInfo.size) <= vpEnd
    if (onlyIfClipped && fullyInside) return
    if (!allowWhenVisible && fullyInside) return

    val targetOffset =
      if (itemInfo.size <= vpHeight) {
        vpStart + (vpHeight - itemInfo.size) / 2
      } else {
        vpStart
      }
    val delta = (itemInfo.offset - targetOffset).toFloat()
    if (abs(delta) > 8f) {
      listState.animateScrollBy(delta)
    }
  }

  val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == lazyItemIndex }
  if (!visible) {
    listState.animateScrollToItem(lazyItemIndex)
    centerItemIfNeeded(allowWhenVisible = true)
  } else {
    centerItemIfNeeded(allowWhenVisible = !onlyIfClipped)
  }
}
