package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicLevel
import com.example.data.AnnualSummary
import com.example.data.BonusGradePair
import com.example.data.CurriculumRepository
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.data.GradeInsights
import com.example.data.GradePreferencesRepository
import com.example.data.MentionTier
import com.example.data.OfficialExamMode
import com.example.data.OfficialExamSummary
import com.example.data.PersistedCalculatorData
import com.example.data.PrimaryCalculationMode
import com.example.data.ProjectAndReadingBonus
import com.example.data.ReportExporter
import com.example.data.SavedResultSnapshot
import com.example.data.SubjectDefinition
import com.example.data.SubjectGradeInput
import com.example.data.SubjectPerformanceSummary
import com.example.data.TargetExamPlan
import com.example.data.Trimester
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class GradeField {
  EVAL,
  TEST1,
  TEST2,
  TP_OR_ORAL,
  EXAM,
}

@Immutable
data class OptionalToggleItem(
  val id: String,
  val label: String,
  val isActive: Boolean,
)

@Immutable
data class SubjectCardUiState(
  val definition: SubjectDefinition,
  val input: SubjectGradeInput,
  val average: Double,
  val totalPoints: Double,
  val effectiveCoeff: Int,
  val usesDivisor5: Boolean,
  val formattedAverage: String,
  val formattedTotalPoints: String,
  val progressFraction: Float,
  val isPassing: Boolean,
  val hasInput: Boolean,
)

@Immutable
data class CalculatorUiState(
  val isLoaded: Boolean = false,
  val darkThemeOverride: Boolean? = null,
  val currentCycle: EducationCycle = EducationCycle.SECONDARY,
  val currentTrimester: Trimester = Trimester.T1,
  val autoAdvanceEnabled: Boolean = true,
  val primaryMode: PrimaryCalculationMode = PrimaryCalculationMode.EXAMS_ONLY,
  val tpOralEnabled: Boolean = true,
  val projectsBonusEnabled: Boolean = true,
  val projectsBonus: ProjectAndReadingBonus = ProjectAndReadingBonus(),
  val currentLevel: AcademicLevel =
    CurriculumRepository.getLevel(EducationCycle.SECONDARY, "1as_science"),
  val availableLevels: List<AcademicLevel> =
    CurriculumRepository.getLevels(EducationCycle.SECONDARY),
  val optionalToggles: List<OptionalToggleItem> = emptyList(),
  val inactiveOptionals: List<OptionalToggleItem> = emptyList(),
  val activeOptionalsCount: Int = 0,
  val activeSubjects: List<SubjectCardUiState> = emptyList(),
  val enteredSubjects: List<SubjectCardUiState> = emptyList(),
  val totalCoeff: Int = 0,
  val totalPoints: Double = 0.0,
  val finalAverage: Double = 0.0,
  val formattedTotalPoints: String = "0.00",
  val formattedFinalAverage: String = "0.00",
  val maxScoreInt: Int = 20,
  val enteredSubjectsCount: Int = 0,
  val hasAnyInput: Boolean = false,
  val mentionTier: MentionTier = MentionTier.WAITING,
  val gradeInsights: GradeInsights = GradeInsights(),
  val annualSummary: AnnualSummary = AnnualSummary(),
  val savedSnapshots: List<SavedResultSnapshot> = emptyList(),
  val officialExamSummary: OfficialExamSummary = OfficialExamSummary(),
  val bacStreams: List<AcademicLevel> = CurriculumRepository.getBacLevels(),
)

sealed interface CalculatorEvent {
  data class ShowToast(val message: String) : CalculatorEvent
  data class MaxScoreExceeded(
    val subjectId: String,
    val field: GradeField,
    val maxScore: Int,
  ) : CalculatorEvent

  data class CopyText(val text: String) : CalculatorEvent
  data class ShareText(val text: String) : CalculatorEvent
  data class ShareFile(
    val uri: Uri,
    val mimeType: String,
    val chooserTitle: String,
  ) : CalculatorEvent
}

class GradeCalculatorViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = GradePreferencesRepository(application.applicationContext)

  private var persisted = PersistedCalculatorData()
  private var hasLoaded = false
  private var saveGradesJob: Job? = null
  private var saveBonusJob: Job? = null
  private var saveExamJob: Job? = null
  private val _uiState = MutableStateFlow(computeState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<CalculatorEvent>(extraBufferCapacity = 16)
  val events: SharedFlow<CalculatorEvent> = _events.asSharedFlow()

  init {
    viewModelScope.launch {
      persisted = repository.dataFlow.first()
      hasLoaded = true
      _uiState.value = computeState()
    }
  }

  private fun legacyScopeKey(cycle: EducationCycle, levelId: String): String =
    "${cycle.key}_$levelId"

  private fun trimesterScopeKey(
    cycle: EducationCycle,
    levelId: String,
    trimester: Trimester,
  ): String = "${cycle.key}_${levelId}_${trimester.key}"

  private fun gradesFor(
    cycle: EducationCycle,
    levelId: String,
    trimester: Trimester,
  ): Map<String, SubjectGradeInput> {
    val tKey = trimesterScopeKey(cycle, levelId, trimester)
    return persisted.savedGrades[tKey]
      ?: if (trimester == Trimester.T1) {
        persisted.savedGrades[legacyScopeKey(cycle, levelId)].orEmpty()
      } else {
        emptyMap()
      }
  }

  private fun bonusGradesFor(
    cycle: EducationCycle,
    levelId: String,
    trimester: Trimester,
  ): BonusGradePair {
    if (cycle == EducationCycle.PRIMARY) return BonusGradePair()
    return persisted.savedBonusGrades[trimesterScopeKey(cycle, levelId, trimester)] ?: BonusGradePair()
  }

  private fun optionalsFor(
    cycle: EducationCycle,
    levelId: String,
  ): Map<String, Boolean> {
    val tKey = trimesterScopeKey(cycle, levelId, Trimester.T1)
    return persisted.optionalStates[legacyScopeKey(cycle, levelId)]
      ?: persisted.optionalStates[tKey]
      ?: emptyMap()
  }

  private fun currentLevelIdFor(cycle: EducationCycle): String =
    persisted.selectedLevels[cycle] ?: CurriculumRepository.defaultLevelId(cycle)

  private fun isSubjectActiveForCycle(
    cycle: EducationCycle,
    primaryMode: PrimaryCalculationMode,
    sub: SubjectDefinition,
    levelOptionals: Map<String, Boolean>,
  ): Boolean {
    if (cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY && sub.isAwakening) {
      return false
    }
    return if (!sub.isOptional) true else (levelOptionals[sub.id] ?: sub.defaultActive)
  }

  private fun buildSubjectCard(
    cycle: EducationCycle,
    primaryMode: PrimaryCalculationMode,
    tpOralEnabled: Boolean,
    sub: SubjectDefinition,
    input: SubjectGradeInput,
  ): SubjectCardUiState {
    val calc =
      GradeCalculatorLogic.calculateSubject(
        cycle = cycle,
        coeff = sub.coeff,
        input = input,
        primaryMode = primaryMode,
        supportsTpOral = sub.extraEvalLabel != null,
        tpOralEnabled = tpOralEnabled,
      )
    val progress =
      if (calc.hasInput && cycle.maxScore > 0.0) {
        (calc.average / cycle.maxScore).toFloat().coerceIn(0f, 1f)
      } else {
        0f
      }
    return SubjectCardUiState(
      definition = sub,
      input = input,
      average = calc.average,
      totalPoints = calc.totalPoints,
      effectiveCoeff = calc.effectiveCoeff,
      usesDivisor5 = calc.usesDivisor5,
      formattedAverage = GradeCalculatorLogic.formatScore(calc.average),
      formattedTotalPoints = GradeCalculatorLogic.formatScore(calc.totalPoints),
      progressFraction = progress,
      isPassing = calc.isPassing,
      hasInput = calc.hasInput,
    )
  }

  private fun computeAnnualSummaryFor(
    cycle: EducationCycle,
    primaryMode: PrimaryCalculationMode,
    tpOralEnabled: Boolean,
    projectsBonusEnabled: Boolean,
    level: AcademicLevel,
    levelOptionals: Map<String, Boolean>,
    currentTrimester: Trimester,
    currentFinalAvg: Double,
    currentHasAnyInput: Boolean,
  ): AnnualSummary {
    val activeDefs =
      level.subjects.filter { sub ->
        isSubjectActiveForCycle(cycle, primaryMode, sub, levelOptionals)
      }

    val results =
      Trimester.entries.associateWith { tri ->
        if (tri == currentTrimester) {
          currentFinalAvg to currentHasAnyInput
        } else {
          val triGrades = gradesFor(cycle, level.id, tri)
          val bonusPair = bonusGradesFor(cycle, level.id, tri)
          val bonus =
            GradeCalculatorLogic.calculateProjectsAndReadingBonus(
              enabled = cycle != EducationCycle.PRIMARY && projectsBonusEnabled,
              projectText = bonusPair.project,
              readingText = bonusPair.reading,
            )
          var totalCoeff = 0
          var grandTotal = bonus.totalBonusPoints
          var any = false
          for (sub in activeDefs) {
            val input = triGrades[sub.id]
            val calc =
              GradeCalculatorLogic.calculateSubject(
                cycle = cycle,
                coeff = sub.coeff,
                input = input ?: SubjectGradeInput(),
                primaryMode = primaryMode,
                supportsTpOral = sub.extraEvalLabel != null,
                tpOralEnabled = tpOralEnabled,
              )
            totalCoeff += calc.effectiveCoeff
            if (calc.hasInput) {
              any = true
              grandTotal += calc.totalPoints
            }
          }
          val avg = if (totalCoeff > 0) grandTotal / totalCoeff else 0.0
          avg to any
        }
      }
    return GradeCalculatorLogic.calculateAnnualSummary(cycle, results)
  }

  private fun computeOfficialExamSummary(): OfficialExamSummary {
    val mode = persisted.officialExamMode
    val level =
      if (mode == OfficialExamMode.BEM) {
        CurriculumRepository.getBemLevel()
      } else {
        CurriculumRepository.getBacLevel(persisted.selectedBacStreamId)
      }
    val scope = if (mode == OfficialExamMode.BEM) "bem" else "bac_${level.id}"
    return GradeCalculatorLogic.calculateOfficialExam(
      mode = mode,
      level = level,
      optionalStates = persisted.officialExamOptionals[scope].orEmpty(),
      grades = persisted.officialExamGrades[scope].orEmpty(),
      weightedSubjectId = persisted.officialWeightedSubjectIds[scope].orEmpty(),
    )
  }

  private fun buildSummaryState(
    isLoaded: Boolean,
    darkThemeOverride: Boolean?,
    cycle: EducationCycle,
    trimester: Trimester,
    autoAdvanceEnabled: Boolean,
    primaryMode: PrimaryCalculationMode,
    tpOralEnabled: Boolean,
    projectsBonusEnabled: Boolean,
    projectsBonus: ProjectAndReadingBonus,
    level: AcademicLevel,
    availableLevels: List<AcademicLevel>,
    optionalToggles: List<OptionalToggleItem>,
    inactiveOptionals: List<OptionalToggleItem>,
    activeOptionalsCount: Int,
    levelOptionals: Map<String, Boolean>,
    subjectCards: List<SubjectCardUiState>,
  ): CalculatorUiState {
    var totalCoeff = 0
    var grandTotal =
      if (cycle != EducationCycle.PRIMARY && projectsBonusEnabled) {
        projectsBonus.totalBonusPoints
      } else {
        0.0
      }
    var hasAnyInput = false
    val enteredSubjects = ArrayList<SubjectCardUiState>(subjectCards.size)
    val perfSummaries = ArrayList<SubjectPerformanceSummary>(subjectCards.size)

    for (card in subjectCards) {
      totalCoeff += card.effectiveCoeff
      grandTotal += card.totalPoints
      if (card.hasInput) {
        hasAnyInput = true
        enteredSubjects.add(card)
      }
      perfSummaries.add(
        SubjectPerformanceSummary(
          id = card.definition.id,
          name = card.definition.name,
          coeff = card.effectiveCoeff,
          average = card.average,
          formattedAverage = card.formattedAverage,
          isPassing = card.isPassing,
          hasInput = card.hasInput,
        ),
      )
    }

    val enteredCount = enteredSubjects.size
    val finalAvg = if (totalCoeff > 0) grandTotal / totalCoeff else 0.0
    val mention = GradeCalculatorLogic.determineMention(finalAvg, cycle.maxScore, hasAnyInput, cycle)
    val insights =
      GradeCalculatorLogic.buildGradeInsights(
        cycle = cycle,
        finalAverage = finalAvg,
        mentionTier = mention,
        subjects = perfSummaries,
        totalCoeff = totalCoeff,
        totalPoints = grandTotal,
        enteredCount = enteredCount,
        hasAnyInput = hasAnyInput,
      )
    val annualSummary =
      computeAnnualSummaryFor(
        cycle = cycle,
        primaryMode = primaryMode,
        tpOralEnabled = tpOralEnabled,
        projectsBonusEnabled = projectsBonusEnabled,
        level = level,
        levelOptionals = levelOptionals,
        currentTrimester = trimester,
        currentFinalAvg = finalAvg,
        currentHasAnyInput = hasAnyInput,
      )

    return CalculatorUiState(
      isLoaded = isLoaded,
      darkThemeOverride = darkThemeOverride,
      currentCycle = cycle,
      currentTrimester = trimester,
      autoAdvanceEnabled = autoAdvanceEnabled,
      primaryMode = primaryMode,
      tpOralEnabled = tpOralEnabled,
      projectsBonusEnabled = projectsBonusEnabled,
      projectsBonus = projectsBonus,
      currentLevel = level,
      availableLevels = availableLevels,
      optionalToggles = optionalToggles,
      inactiveOptionals = inactiveOptionals,
      activeOptionalsCount = activeOptionalsCount,
      activeSubjects = subjectCards,
      enteredSubjects = enteredSubjects,
      totalCoeff = totalCoeff,
      totalPoints = grandTotal,
      finalAverage = finalAvg,
      formattedTotalPoints = GradeCalculatorLogic.formatScore(grandTotal),
      formattedFinalAverage = GradeCalculatorLogic.formatScore(finalAvg),
      maxScoreInt = cycle.maxScore.toInt(),
      enteredSubjectsCount = enteredCount,
      hasAnyInput = hasAnyInput,
      mentionTier = mention,
      gradeInsights = insights,
      annualSummary = annualSummary,
      savedSnapshots = persisted.savedSnapshots,
      officialExamSummary = computeOfficialExamSummary(),
      bacStreams = CurriculumRepository.getBacLevels(),
    )
  }

  private fun computeState(isLoaded: Boolean = hasLoaded): CalculatorUiState {
    val cycle = persisted.selectedCycle
    val trimester = persisted.selectedTrimester
    val primaryMode = persisted.primaryCalculationMode
    val tpOralEnabled = persisted.tpOralEnabled
    val projectsBonusEnabled = persisted.projectsBonusEnabled
    val levels = CurriculumRepository.getLevels(cycle)
    val level = CurriculumRepository.getLevel(cycle, currentLevelIdFor(cycle))

    val levelOptionals = optionalsFor(cycle, level.id)
    val levelGrades = gradesFor(cycle, level.id, trimester)
    val bonusPair = bonusGradesFor(cycle, level.id, trimester)
    val projectsBonus =
      GradeCalculatorLogic.calculateProjectsAndReadingBonus(
        enabled = cycle != EducationCycle.PRIMARY && projectsBonusEnabled,
        projectText = bonusPair.project,
        readingText = bonusPair.reading,
      )

    val optionalToggles = ArrayList<OptionalToggleItem>()
    val inactiveOptionals = ArrayList<OptionalToggleItem>()
    var activeOptionalsCount = 0
    val activeCards = ArrayList<SubjectCardUiState>(level.subjects.size)

    for (sub in level.subjects) {
      val hiddenByAwakening =
        cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY && sub.isAwakening
      val active = if (hiddenByAwakening) false else if (!sub.isOptional) true else (levelOptionals[sub.id] ?: sub.defaultActive)

      if (sub.isOptional && !hiddenByAwakening) {
        if (active) activeOptionalsCount++
        val toggleItem =
          OptionalToggleItem(
            id = sub.id,
            label = sub.shortOptionalName,
            isActive = active,
          )
        optionalToggles.add(toggleItem)
        if (!active) inactiveOptionals.add(toggleItem)
      }
      if (active) {
        val input = levelGrades[sub.id] ?: SubjectGradeInput()
        activeCards.add(buildSubjectCard(cycle, primaryMode, tpOralEnabled, sub, input))
      }
    }

    return buildSummaryState(
      isLoaded = isLoaded,
      darkThemeOverride = persisted.darkThemeOverride,
      cycle = cycle,
      trimester = trimester,
      autoAdvanceEnabled = persisted.autoAdvanceEnabled,
      primaryMode = primaryMode,
      tpOralEnabled = tpOralEnabled,
      projectsBonusEnabled = projectsBonusEnabled,
      projectsBonus = projectsBonus,
      level = level,
      availableLevels = levels,
      optionalToggles = optionalToggles,
      inactiveOptionals = inactiveOptionals,
      activeOptionalsCount = activeOptionalsCount,
      levelOptionals = levelOptionals,
      subjectCards = activeCards,
    )
  }

  fun toggleTheme(currentlyDark: Boolean) {
    val nextDark = !currentlyDark
    persisted = persisted.copy(darkThemeOverride = nextDark)
    _uiState.value = _uiState.value.copy(darkThemeOverride = nextDark)
    viewModelScope.launch { repository.saveDarkTheme(nextDark) }
  }

  fun toggleAutoAdvance() {
    val next = !persisted.autoAdvanceEnabled
    persisted = persisted.copy(autoAdvanceEnabled = next)
    _uiState.value = _uiState.value.copy(autoAdvanceEnabled = next)
    _events.tryEmit(
      CalculatorEvent.ShowToast(
        if (next) "تم تفعيل الانتقال السريع بين الحقول" else "تم إيقاف الانتقال السريع",
      ),
    )
    viewModelScope.launch { repository.saveAutoAdvance(next) }
  }

  fun setPrimaryMode(mode: PrimaryCalculationMode) {
    if (persisted.primaryCalculationMode == mode) return
    persisted = persisted.copy(primaryCalculationMode = mode)
    _uiState.value = computeState()
    viewModelScope.launch { repository.savePrimaryMode(mode) }
  }

  fun toggleTpOralEnabled() {
    val next = !persisted.tpOralEnabled
    persisted = persisted.copy(tpOralEnabled = next)
    _uiState.value = computeState()
    _events.tryEmit(
      CalculatorEvent.ShowToast(
        if (next) "تم تفعيل خانة الأعمال التطبيقية والشفوي (÷5)" else "تم إخفاء خانة الأعمال التطبيقية (÷4)",
      ),
    )
    viewModelScope.launch { repository.saveTpOralEnabled(next) }
  }

  fun toggleProjectsBonusEnabled() {
    val next = !persisted.projectsBonusEnabled
    persisted = persisted.copy(projectsBonusEnabled = next)
    _uiState.value = computeState()
    _events.tryEmit(
      CalculatorEvent.ShowToast(
        if (next) "تم تفعيل تثمين المشاريع والمطالعة" else "تم إيقاف احتساب نقاط المشاريع والمطالعة",
      ),
    )
    viewModelScope.launch { repository.saveProjectsBonusEnabled(next) }
  }

  fun selectCycle(cycle: EducationCycle) {
    if (persisted.selectedCycle == cycle) return
    val targetLevel = currentLevelIdFor(cycle)
    val updatedLevels = persisted.selectedLevels.toMutableMap().apply { put(cycle, targetLevel) }
    persisted = persisted.copy(selectedCycle = cycle, selectedLevels = updatedLevels)
    _uiState.value = computeState()
    viewModelScope.launch {
      repository.saveSelection(cycle, persisted.selectedTrimester, updatedLevels)
    }
  }

  fun selectTrimester(trimester: Trimester) {
    if (persisted.selectedTrimester == trimester) return
    persisted = persisted.copy(selectedTrimester = trimester)
    _uiState.value = computeState()
    viewModelScope.launch {
      repository.saveSelection(persisted.selectedCycle, trimester, persisted.selectedLevels)
    }
  }

  fun selectLevel(levelId: String) {
    val cycle = persisted.selectedCycle
    if (currentLevelIdFor(cycle) == levelId) return
    val updatedLevels = persisted.selectedLevels.toMutableMap().apply { put(cycle, levelId) }
    persisted = persisted.copy(selectedLevels = updatedLevels)
    _uiState.value = computeState()
    viewModelScope.launch {
      repository.saveSelection(cycle, persisted.selectedTrimester, updatedLevels)
    }
  }

  fun toggleOptionalSubject(subjectId: String) {
    val cycle = persisted.selectedCycle
    val level = CurriculumRepository.getLevel(cycle, currentLevelIdFor(cycle))
    val subDef = level.subjects.firstOrNull { it.id == subjectId } ?: return
    val key = legacyScopeKey(cycle, level.id)

    val currentMap = optionalsFor(cycle, level.id).toMutableMap()
    val currentActive = currentMap[subjectId] ?: subDef.defaultActive
    currentMap[subjectId] = !currentActive

    val updatedAll = persisted.optionalStates.toMutableMap().apply { put(key, currentMap) }
    persisted = persisted.copy(optionalStates = updatedAll)
    _uiState.value = computeState()
    viewModelScope.launch { repository.saveOptionalStates(updatedAll) }
  }

  fun updateProjectGrade(rawValue: String) {
    updateBonusGrade(isProject = true, rawValue = rawValue)
  }

  fun updateReadingGrade(rawValue: String) {
    updateBonusGrade(isProject = false, rawValue = rawValue)
  }

  private fun updateBonusGrade(isProject: Boolean, rawValue: String) {
    val cycle = persisted.selectedCycle
    if (cycle == EducationCycle.PRIMARY) return
    val trimester = persisted.selectedTrimester
    val levelId = currentLevelIdFor(cycle)
    val key = trimesterScopeKey(cycle, levelId, trimester)

    val normalized = GradeCalculatorLogic.normalizeAndClamp(rawValue, 20.0)
    if (normalized.wasClamped) {
      _events.tryEmit(CalculatorEvent.ShowToast("أقصى علامة للمشاريع والمطالعة هي 20"))
    }
    val oldPair = persisted.savedBonusGrades[key] ?: BonusGradePair()
    val updatedPair =
      if (isProject) oldPair.copy(project = normalized.text) else oldPair.copy(reading = normalized.text)
    if (updatedPair == oldPair) return

    val updatedMap =
      persisted.savedBonusGrades.toMutableMap().apply {
        if (updatedPair.hasAnyValue) put(key, updatedPair) else remove(key)
      }
    persisted = persisted.copy(savedBonusGrades = updatedMap)
    _uiState.value = computeState()

    saveBonusJob?.cancel()
    saveBonusJob =
      viewModelScope.launch {
        delay(350)
        repository.saveBonusGrades(updatedMap)
      }
  }

  fun updateGrade(subjectId: String, field: GradeField, rawValue: String) {
    val currentState = _uiState.value
    val cycle = persisted.selectedCycle
    val trimester = persisted.selectedTrimester
    val levelId = currentLevelIdFor(cycle)
    val key = trimesterScopeKey(cycle, levelId, trimester)

    val normalized = GradeCalculatorLogic.normalizeAndClamp(rawValue, cycle.maxScore)
    if (normalized.wasClamped) {
      _events.tryEmit(
        CalculatorEvent.MaxScoreExceeded(
          subjectId = subjectId,
          field = field,
          maxScore = cycle.maxScore.toInt(),
        ),
      )
    }

    val currentLevelGrades = gradesFor(cycle, levelId, trimester)
    val oldInput = currentLevelGrades[subjectId] ?: SubjectGradeInput()
    val oldFieldVal =
      when (field) {
        GradeField.EVAL -> oldInput.eval
        GradeField.TEST1 -> oldInput.test1
        GradeField.TEST2 -> oldInput.test2
        GradeField.TP_OR_ORAL -> oldInput.tpOrOral
        GradeField.EXAM -> oldInput.exam
      }
    if (normalized.text == oldFieldVal) return

    val updatedInput =
      when (field) {
        GradeField.EVAL -> oldInput.copy(eval = normalized.text)
        GradeField.TEST1 -> oldInput.copy(test1 = normalized.text)
        GradeField.TEST2 -> oldInput.copy(test2 = normalized.text)
        GradeField.TP_OR_ORAL -> oldInput.copy(tpOrOral = normalized.text)
        GradeField.EXAM -> oldInput.copy(exam = normalized.text)
      }

    val nextLevelGrades = currentLevelGrades.toMutableMap()
    if (updatedInput.hasAnyValue) {
      nextLevelGrades[subjectId] = updatedInput
    } else {
      nextLevelGrades.remove(subjectId)
    }

    val updatedAllGrades = persisted.savedGrades.toMutableMap().apply { put(key, nextLevelGrades) }
    persisted = persisted.copy(savedGrades = updatedAllGrades)

    val targetIdx = currentState.activeSubjects.indexOfFirst { it.definition.id == subjectId }
    if (
      targetIdx != -1 &&
      currentState.currentCycle == cycle &&
      currentState.currentTrimester == trimester &&
      currentState.currentLevel.id == levelId
    ) {
      val updatedCard =
        buildSubjectCard(
          cycle = cycle,
          primaryMode = currentState.primaryMode,
          tpOralEnabled = currentState.tpOralEnabled,
          sub = currentState.activeSubjects[targetIdx].definition,
          input = updatedInput,
        )
      val nextCards =
        currentState.activeSubjects.toMutableList().apply { set(targetIdx, updatedCard) }
      _uiState.value =
        buildSummaryState(
          isLoaded = currentState.isLoaded,
          darkThemeOverride = currentState.darkThemeOverride,
          cycle = currentState.currentCycle,
          trimester = currentState.currentTrimester,
          autoAdvanceEnabled = currentState.autoAdvanceEnabled,
          primaryMode = currentState.primaryMode,
          tpOralEnabled = currentState.tpOralEnabled,
          projectsBonusEnabled = currentState.projectsBonusEnabled,
          projectsBonus = currentState.projectsBonus,
          level = currentState.currentLevel,
          availableLevels = currentState.availableLevels,
          optionalToggles = currentState.optionalToggles,
          inactiveOptionals = currentState.inactiveOptionals,
          activeOptionalsCount = currentState.activeOptionalsCount,
          levelOptionals = optionalsFor(cycle, levelId),
          subjectCards = nextCards,
        )
    } else {
      _uiState.value = computeState()
    }

    saveGradesJob?.cancel()
    saveGradesJob =
      viewModelScope.launch {
        delay(350)
        repository.saveGrades(updatedAllGrades)
      }
  }

  fun nudgeSubjectExam(subjectId: String, delta: Double) {
    val currentState = _uiState.value
    val card = currentState.activeSubjects.firstOrNull { it.definition.id == subjectId } ?: return
    val currentVal = card.input.exam.toDoubleOrNull() ?: 0.0
    val nextVal = (currentVal + delta).coerceIn(0.0, currentState.currentCycle.maxScore)
    val formatted =
      if (nextVal % 1.0 == 0.0) nextVal.toInt().toString() else GradeCalculatorLogic.formatScore(nextVal)
    updateGrade(subjectId, GradeField.EXAM, formatted)
  }

  fun fillDemoData() {
    val state = _uiState.value
    val cycle = state.currentCycle
    val key = trimesterScopeKey(cycle, state.currentLevel.id, state.currentTrimester)

    val demoMap = buildMap {
      state.activeSubjects.forEach { card ->
        put(
          card.definition.id,
          GradeCalculatorLogic.generateDemoInput(
            cycle = cycle,
            supportsTpOral = card.definition.extraEvalLabel != null,
            tpOralEnabled = state.tpOralEnabled,
          ),
        )
      }
    }

    val updatedAllGrades = persisted.savedGrades.toMutableMap().apply { put(key, demoMap) }
    val updatedBonus =
      if (cycle != EducationCycle.PRIMARY && state.projectsBonusEnabled) {
        persisted.savedBonusGrades.toMutableMap().apply {
          put(key, BonusGradePair(project = "14", reading = "13"))
        }
      } else {
        persisted.savedBonusGrades
      }
    persisted = persisted.copy(savedGrades = updatedAllGrades, savedBonusGrades = updatedBonus)
    _uiState.value = computeState()
    _events.tryEmit(CalculatorEvent.ShowToast("تم إدخال نقاط تجريبية للمعاينة"))
    viewModelScope.launch {
      repository.saveGrades(updatedAllGrades)
      repository.saveBonusGrades(updatedBonus)
    }
  }

  fun resetAll() {
    val state = _uiState.value
    val key = trimesterScopeKey(state.currentCycle, state.currentLevel.id, state.currentTrimester)
    val updatedAllGrades =
      persisted.savedGrades.toMutableMap().apply {
        remove(key)
        if (state.currentTrimester == Trimester.T1) {
          remove(legacyScopeKey(state.currentCycle, state.currentLevel.id))
        }
      }
    val updatedBonus = persisted.savedBonusGrades.toMutableMap().apply { remove(key) }
    persisted = persisted.copy(savedGrades = updatedAllGrades, savedBonusGrades = updatedBonus)
    _uiState.value = computeState()
    _events.tryEmit(CalculatorEvent.ShowToast("تم مسح جميع نقاط ${state.currentTrimester.displayName}"))
    viewModelScope.launch {
      repository.saveGrades(updatedAllGrades)
      repository.saveBonusGrades(updatedBonus)
    }
  }

  fun computeTargetExamPlan(targetAverage: Double): TargetExamPlan {
    val state = _uiState.value
    val inputs =
      state.activeSubjects.map { card ->
        GradeCalculatorLogic.TargetExamSubjectInput(
          definition = card.definition,
          input = card.input,
        )
      }
    return GradeCalculatorLogic.calculateTargetExamPlan(
      cycle = state.currentCycle,
      targetAverage = targetAverage,
      subjects = inputs,
      primaryMode = state.primaryMode,
      tpOralEnabled = state.tpOralEnabled,
      bonusPoints = state.projectsBonus.totalBonusPoints,
    )
  }

  fun saveCurrentSnapshot() {
    val state = _uiState.value
    if (!state.hasAnyInput) {
      _events.tryEmit(CalculatorEvent.ShowToast("أدخل بعض النقاط أولاً قبل حفظ النتيجة في السجل"))
      return
    }
    val now = System.currentTimeMillis()
    val dateLabel = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(now))
    val snapshot =
      SavedResultSnapshot(
        id = "snap_$now",
        timestampMillis = now,
        dateLabel = dateLabel,
        cycleKey = state.currentCycle.key,
        cycleName = state.currentCycle.shortName,
        levelId = state.currentLevel.id,
        levelName = state.currentLevel.name,
        trimesterKey = state.currentTrimester.key,
        trimesterName = state.currentTrimester.displayName,
        finalAverage = state.finalAverage,
        formattedAverage = state.formattedFinalAverage,
        maxScoreInt = state.maxScoreInt,
        mentionLabel = state.mentionTier.stickyText,
        isPassing = state.finalAverage >= state.currentCycle.passScore,
        totalCoeff = state.totalCoeff,
      )
    val updated = (listOf(snapshot) + persisted.savedSnapshots).take(30)
    persisted = persisted.copy(savedSnapshots = updated)
    _uiState.value = _uiState.value.copy(savedSnapshots = updated)
    _events.tryEmit(CalculatorEvent.ShowToast("تم حفظ النتيجة في السجل بنجاح"))
    viewModelScope.launch { repository.saveSnapshots(updated) }
  }

  fun deleteSnapshot(snapshotId: String) {
    val updated = persisted.savedSnapshots.filterNot { it.id == snapshotId }
    persisted = persisted.copy(savedSnapshots = updated)
    _uiState.value = _uiState.value.copy(savedSnapshots = updated)
    viewModelScope.launch { repository.saveSnapshots(updated) }
  }

  // Official Exam Simulator (BEM & BAC + Weighted University Average)
  private fun currentExamScope(): String =
    if (persisted.officialExamMode == OfficialExamMode.BEM) {
      "bem"
    } else {
      "bac_${CurriculumRepository.getBacLevel(persisted.selectedBacStreamId).id}"
    }

  private fun scheduleOfficialExamSave() {
    saveExamJob?.cancel()
    saveExamJob =
      viewModelScope.launch {
        delay(350)
        repository.saveOfficialExamData(
          mode = persisted.officialExamMode,
          bacStreamId = persisted.selectedBacStreamId,
          optionals = persisted.officialExamOptionals,
          grades = persisted.officialExamGrades,
          weightedIds = persisted.officialWeightedSubjectIds,
        )
      }
  }

  fun selectOfficialExamMode(mode: OfficialExamMode) {
    if (persisted.officialExamMode == mode) return
    persisted = persisted.copy(officialExamMode = mode)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun selectBacStream(streamId: String) {
    if (persisted.selectedBacStreamId == streamId) return
    persisted = persisted.copy(selectedBacStreamId = streamId)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun toggleOfficialExamOptional(subjectId: String) {
    val scope = currentExamScope()
    val level =
      if (persisted.officialExamMode == OfficialExamMode.BEM) {
        CurriculumRepository.getBemLevel()
      } else {
        CurriculumRepository.getBacLevel(persisted.selectedBacStreamId)
      }
    val subDef = level.subjects.firstOrNull { it.id == subjectId } ?: return
    val current = persisted.officialExamOptionals[scope].orEmpty().toMutableMap()
    current[subjectId] = !(current[subjectId] ?: subDef.defaultActive)
    val updatedAll = persisted.officialExamOptionals.toMutableMap().apply { put(scope, current) }
    persisted = persisted.copy(officialExamOptionals = updatedAll)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun updateOfficialExamGrade(subjectId: String, rawValue: String) {
    val normalized = GradeCalculatorLogic.normalizeAndClamp(rawValue, 20.0)
    if (normalized.wasClamped) {
      _events.tryEmit(CalculatorEvent.ShowToast("أقصى علامة في الامتحان الرسمي هي 20"))
    }
    val scope = currentExamScope()
    val currentGrades = persisted.officialExamGrades[scope].orEmpty()
    if ((currentGrades[subjectId].orEmpty()) == normalized.text) return

    val updatedScope = currentGrades.toMutableMap().apply {
      if (normalized.text.isEmpty()) remove(subjectId) else put(subjectId, normalized.text)
    }
    val updatedAll = persisted.officialExamGrades.toMutableMap().apply { put(scope, updatedScope) }
    persisted = persisted.copy(officialExamGrades = updatedAll)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun selectWeightedSubject(subjectId: String) {
    val scope = currentExamScope()
    val updatedWeighted =
      persisted.officialWeightedSubjectIds.toMutableMap().apply { put(scope, subjectId) }
    persisted = persisted.copy(officialWeightedSubjectIds = updatedWeighted)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun fillDemoOfficialExam() {
    val summary = _uiState.value.officialExamSummary
    val scope = currentExamScope()
    val demo =
      summary.activeSubjects.associate { item ->
        val random = (100..185).random() / 10.0
        item.definition.id to GradeCalculatorLogic.formatScore(random)
      }
    val updatedAll = persisted.officialExamGrades.toMutableMap().apply { put(scope, demo) }
    persisted = persisted.copy(officialExamGrades = updatedAll)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun resetOfficialExam() {
    val scope = currentExamScope()
    val updatedAll = persisted.officialExamGrades.toMutableMap().apply { remove(scope) }
    persisted = persisted.copy(officialExamGrades = updatedAll)
    _uiState.value = _uiState.value.copy(officialExamSummary = computeOfficialExamSummary())
    scheduleOfficialExamSave()
  }

  fun buildResultSummaryText(): String {
    val state = _uiState.value
    return buildString {
      append("📊 نتيجة ${state.currentTrimester.displayName} (${state.currentCycle.displayName} - ${state.currentLevel.name}):\n")
      append("✅ المعدل: ${state.formattedFinalAverage} / ${state.maxScoreInt} (${state.mentionTier.stickyText})\n")
      append("📌 المجموع: ${state.formattedTotalPoints} (مجموع المعاملات: ${state.totalCoeff})")
      if (state.currentCycle != EducationCycle.PRIMARY && state.projectsBonus.totalBonusPoints > 0.0) {
        append("\n✨ تثمين المشاريع والمطالعة: +${state.projectsBonus.formattedTotalBonus}")
      }
    }
  }

  fun copyResult() {
    _events.tryEmit(CalculatorEvent.CopyText(buildResultSummaryText()))
  }

  fun shareResult() {
    _events.tryEmit(CalculatorEvent.ShareText(buildResultSummaryText()))
  }

  fun exportReportPng() {
    val state = _uiState.value
    val appContext = getApplication<Application>()
    viewModelScope.launch {
      runCatching { ReportExporter.exportReportAsPng(appContext, state) }
        .onSuccess { uri ->
          _events.tryEmit(
            CalculatorEvent.ShareFile(
              uri = uri,
              mimeType = "image/png",
              chooserTitle = "مشاركة بطاقة النقاط",
            ),
          )
        }
        .onFailure {
          _events.tryEmit(CalculatorEvent.ShowToast("تعذر إنشاء صورة بطاقة النقاط"))
        }
    }
  }

  fun exportReportPdf() {
    val state = _uiState.value
    val appContext = getApplication<Application>()
    viewModelScope.launch {
      runCatching { ReportExporter.exportReportAsPdf(appContext, state) }
        .onSuccess { uri ->
          _events.tryEmit(
            CalculatorEvent.ShareFile(
              uri = uri,
              mimeType = "application/pdf",
              chooserTitle = "مشاركة كشف النقاط PDF",
            ),
          )
        }
        .onFailure {
          _events.tryEmit(CalculatorEvent.ShowToast("تعذر إنشاء ملف PDF"))
        }
    }
  }
}
