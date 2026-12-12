package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import com.example.data.AcademicLevel
import com.example.data.CurriculumRepository
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.data.GradePreferencesRepository
import com.example.data.MentionTier
import com.example.data.PersistedCalculatorData
import com.example.data.SubjectDefinition
import com.example.data.SubjectGradeInput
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
  val isPassing: Boolean,
  val hasInput: Boolean,
)

@Immutable
data class CalculatorUiState(
  val isLoaded: Boolean = false,
  val darkThemeOverride: Boolean? = null,
  val currentCycle: EducationCycle = EducationCycle.SECONDARY,
  val currentLevel: AcademicLevel =
    CurriculumRepository.getLevel(EducationCycle.SECONDARY, "1as_science"),
  val availableLevels: List<AcademicLevel> =
    CurriculumRepository.getLevels(EducationCycle.SECONDARY),
  val optionalToggles: List<OptionalToggleItem> = emptyList(),
  val activeSubjects: List<SubjectCardUiState> = emptyList(),
  val totalCoeff: Int = 0,
  val totalPoints: Double = 0.0,
  val finalAverage: Double = 0.0,
  val enteredSubjectsCount: Int = 0,
  val hasAnyInput: Boolean = false,
  val mentionTier: MentionTier = MentionTier.WAITING,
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
}

class GradeCalculatorViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = GradePreferencesRepository(application.applicationContext)

  private var persisted = PersistedCalculatorData()
  private var hasLoaded = false
  private var saveGradesJob: Job? = null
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

  private fun scopeKey(cycle: EducationCycle, levelId: String): String = "${cycle.key}_$levelId"

  private fun currentLevelIdFor(cycle: EducationCycle): String =
    persisted.selectedLevels[cycle] ?: CurriculumRepository.defaultLevelId(cycle)

  private fun computeState(isLoaded: Boolean = hasLoaded): CalculatorUiState {
    val cycle = persisted.selectedCycle
    val levels = CurriculumRepository.getLevels(cycle)
    val level = CurriculumRepository.getLevel(cycle, currentLevelIdFor(cycle))
    val key = scopeKey(cycle, level.id)

    val levelOptionals = persisted.optionalStates[key].orEmpty()
    val levelGrades = persisted.savedGrades[key].orEmpty()

    val optionalToggles =
      level.subjects
        .filter { it.isOptional }
        .map { sub ->
          val active = levelOptionals[sub.id] ?: sub.defaultActive
          OptionalToggleItem(
            id = sub.id,
            label = sub.shortOptionalName,
            isActive = active,
          )
        }

    val activeSubjectDefs =
      level.subjects.filter { sub ->
        if (!sub.isOptional) true else (levelOptionals[sub.id] ?: sub.defaultActive)
      }

    var totalCoeff = 0
    var grandTotal = 0.0
    var hasAnyInput = false
    var enteredCount = 0

    val subjectCards =
      activeSubjectDefs.map { sub ->
        totalCoeff += sub.coeff
        val input = levelGrades[sub.id] ?: SubjectGradeInput()
        val calc = GradeCalculatorLogic.calculateSubject(cycle, sub.coeff, input)
        if (calc.hasInput) {
          hasAnyInput = true
          enteredCount += 1
        }
        grandTotal += calc.totalPoints
        SubjectCardUiState(
          definition = sub,
          input = input,
          average = calc.average,
          totalPoints = calc.totalPoints,
          isPassing = calc.isPassing,
          hasInput = calc.hasInput,
        )
      }

    val finalAvg = if (totalCoeff > 0) grandTotal / totalCoeff else 0.0
    val mention = GradeCalculatorLogic.determineMention(finalAvg, cycle.maxScore, hasAnyInput)

    return CalculatorUiState(
      isLoaded = isLoaded,
      darkThemeOverride = persisted.darkThemeOverride,
      currentCycle = cycle,
      currentLevel = level,
      availableLevels = levels,
      optionalToggles = optionalToggles,
      activeSubjects = subjectCards,
      totalCoeff = totalCoeff,
      totalPoints = grandTotal,
      finalAverage = finalAvg,
      enteredSubjectsCount = enteredCount,
      hasAnyInput = hasAnyInput,
      mentionTier = mention,
    )
  }

  fun toggleTheme(currentlyDark: Boolean) {
    val nextDark = !currentlyDark
    persisted = persisted.copy(darkThemeOverride = nextDark)
    _uiState.value = computeState()
    viewModelScope.launch { repository.saveDarkTheme(nextDark) }
  }

  fun selectCycle(cycle: EducationCycle) {
    if (persisted.selectedCycle == cycle) return
    val targetLevel = currentLevelIdFor(cycle)
    val updatedLevels = persisted.selectedLevels.toMutableMap().apply { put(cycle, targetLevel) }
    persisted = persisted.copy(selectedCycle = cycle, selectedLevels = updatedLevels)
    _uiState.value = computeState()
    viewModelScope.launch { repository.saveSelection(cycle, updatedLevels) }
  }

  fun selectLevel(levelId: String) {
    val cycle = persisted.selectedCycle
    if (currentLevelIdFor(cycle) == levelId) return
    val updatedLevels = persisted.selectedLevels.toMutableMap().apply { put(cycle, levelId) }
    persisted = persisted.copy(selectedLevels = updatedLevels)
    _uiState.value = computeState()
    viewModelScope.launch { repository.saveSelection(cycle, updatedLevels) }
  }

  fun toggleOptionalSubject(subjectId: String) {
    val cycle = persisted.selectedCycle
    val level = CurriculumRepository.getLevel(cycle, currentLevelIdFor(cycle))
    val subDef = level.subjects.firstOrNull { it.id == subjectId } ?: return
    val key = scopeKey(cycle, level.id)

    val currentMap = persisted.optionalStates[key].orEmpty().toMutableMap()
    val currentActive = currentMap[subjectId] ?: subDef.defaultActive
    currentMap[subjectId] = !currentActive

    val updatedAll = persisted.optionalStates.toMutableMap().apply { put(key, currentMap) }
    persisted = persisted.copy(optionalStates = updatedAll)
    _uiState.value = computeState()
    viewModelScope.launch { repository.saveOptionalStates(updatedAll) }
  }

  fun updateGrade(subjectId: String, field: GradeField, rawValue: String) {
    val cycle = persisted.selectedCycle
    val levelId = currentLevelIdFor(cycle)
    val key = scopeKey(cycle, levelId)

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

    val currentLevelGrades = persisted.savedGrades[key].orEmpty().toMutableMap()
    val oldInput = currentLevelGrades[subjectId] ?: SubjectGradeInput()
    val updatedInput =
      when (field) {
        GradeField.EVAL -> oldInput.copy(eval = normalized.text)
        GradeField.TEST1 -> oldInput.copy(test1 = normalized.text)
        GradeField.TEST2 -> oldInput.copy(test2 = normalized.text)
        GradeField.EXAM -> oldInput.copy(exam = normalized.text)
      }

    if (updatedInput.hasAnyValue) {
      currentLevelGrades[subjectId] = updatedInput
    } else {
      currentLevelGrades.remove(subjectId)
    }

    val updatedAllGrades = persisted.savedGrades.toMutableMap().apply { put(key, currentLevelGrades) }
    persisted = persisted.copy(savedGrades = updatedAllGrades)
    _uiState.value = computeState()
    saveGradesJob?.cancel()
    saveGradesJob =
      viewModelScope.launch {
        delay(300)
        repository.saveGrades(updatedAllGrades)
      }
  }

  fun fillDemoData() {
    val state = _uiState.value
    val cycle = state.currentCycle
    val key = scopeKey(cycle, state.currentLevel.id)

    val demoMap = buildMap {
      state.activeSubjects.forEach { card ->
        put(card.definition.id, GradeCalculatorLogic.generateDemoInput(cycle))
      }
    }

    val updatedAllGrades = persisted.savedGrades.toMutableMap().apply { put(key, demoMap) }
    persisted = persisted.copy(savedGrades = updatedAllGrades)
    _uiState.value = computeState()
    _events.tryEmit(CalculatorEvent.ShowToast("تم إدخال نقاط تجريبية للمعاينة"))
    viewModelScope.launch { repository.saveGrades(updatedAllGrades) }
  }

  fun resetAll() {
    val state = _uiState.value
    val key = scopeKey(state.currentCycle, state.currentLevel.id)
    val updatedAllGrades = persisted.savedGrades.toMutableMap().apply { remove(key) }
    persisted = persisted.copy(savedGrades = updatedAllGrades)
    _uiState.value = computeState()
    _events.tryEmit(CalculatorEvent.ShowToast("تم مسح جميع النقاط"))
    viewModelScope.launch { repository.saveGrades(updatedAllGrades) }
  }

  fun buildResultSummaryText(): String {
    val state = _uiState.value
    val maxScoreText = state.currentCycle.maxScore.toInt()
    val avgText = GradeCalculatorLogic.formatScore(state.finalAverage)
    val totalText = GradeCalculatorLogic.formatScore(state.totalPoints)
    return buildString {
      append("📊 نتيجة المعدل الفصلي (${state.currentCycle.displayName} - ${state.currentLevel.name}):\n")
      append("✅ المعدل: $avgText / $maxScoreText (${state.mentionTier.stickyText})\n")
      append("📌 المجموع: $totalText (مجموع المعاملات: ${state.totalCoeff})")
    }
  }

  fun copyResult() {
    _events.tryEmit(CalculatorEvent.CopyText(buildResultSummaryText()))
  }

  fun shareResult() {
    _events.tryEmit(CalculatorEvent.ShareText(buildResultSummaryText()))
  }
}
