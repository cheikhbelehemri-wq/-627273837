package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Context.gradeDataStore: DataStore<Preferences> by preferencesDataStore(name = "dz_grades_prefs")

data class BonusGradePair(
  val project: String = "",
  val reading: String = "",
) {
  val hasAnyValue: Boolean
    get() = project.isNotBlank() || reading.isNotBlank()
}

data class PersistedCalculatorData(
  val darkThemeOverride: Boolean? = null,
  val selectedCycle: EducationCycle = EducationCycle.SECONDARY,
  val selectedTrimester: Trimester = Trimester.T1,
  val autoAdvanceEnabled: Boolean = true,
  val primaryCalculationMode: PrimaryCalculationMode = PrimaryCalculationMode.EXAMS_ONLY,
  val tpOralEnabled: Boolean = true,
  val projectsBonusEnabled: Boolean = true,
  val savedBonusGrades: Map<String, BonusGradePair> = emptyMap(),
  val selectedLevels: Map<EducationCycle, String> = emptyMap(),
  val optionalStates: Map<String, Map<String, Boolean>> = emptyMap(),
  val savedGrades: Map<String, Map<String, SubjectGradeInput>> = emptyMap(),
  val savedSnapshots: List<SavedResultSnapshot> = emptyList(),
  val officialExamMode: OfficialExamMode = OfficialExamMode.BAC,
  val selectedBacStreamId: String = "3as_science",
  val officialExamOptionals: Map<String, Map<String, Boolean>> = emptyMap(),
  val officialExamGrades: Map<String, Map<String, String>> = emptyMap(),
  val officialWeightedSubjectIds: Map<String, String> = emptyMap(),
)

class GradePreferencesRepository(private val context: Context) {

  private object Keys {
    val DARK_THEME_SET = booleanPreferencesKey("dark_theme_set")
    val DARK_THEME_VALUE = booleanPreferencesKey("dark_theme_value")
    val SELECTED_CYCLE = stringPreferencesKey("selected_cycle")
    val SELECTED_TRIMESTER = stringPreferencesKey("selected_trimester")
    val AUTO_ADVANCE_ENABLED = booleanPreferencesKey("auto_advance_enabled")
    val PRIMARY_CALC_MODE = stringPreferencesKey("primary_calc_mode")
    val TP_ORAL_ENABLED = booleanPreferencesKey("tp_oral_enabled")
    val PROJECTS_BONUS_ENABLED = booleanPreferencesKey("projects_bonus_enabled")
    val SAVED_BONUS_GRADES_JSON = stringPreferencesKey("saved_bonus_grades_json")
    val SELECTED_LEVELS_JSON = stringPreferencesKey("selected_levels_json")
    val OPTIONAL_STATES_JSON = stringPreferencesKey("optional_states_json")
    val SAVED_GRADES_JSON = stringPreferencesKey("saved_grades_json")
    val SAVED_SNAPSHOTS_JSON = stringPreferencesKey("saved_snapshots_json")
    val OFFICIAL_EXAM_MODE = stringPreferencesKey("official_exam_mode")
    val OFFICIAL_BAC_STREAM = stringPreferencesKey("official_bac_stream")
    val OFFICIAL_OPTIONALS_JSON = stringPreferencesKey("official_optionals_json")
    val OFFICIAL_GRADES_JSON = stringPreferencesKey("official_grades_json")
    val OFFICIAL_WEIGHTED_JSON = stringPreferencesKey("official_weighted_json")
  }

  val dataFlow: Flow<PersistedCalculatorData> =
    context.gradeDataStore.data.map { prefs ->
      val darkOverride =
        if (prefs[Keys.DARK_THEME_SET] == true) prefs[Keys.DARK_THEME_VALUE] ?: false else null
      val cycle = EducationCycle.fromKey(prefs[Keys.SELECTED_CYCLE])
      val trimester = Trimester.fromKey(prefs[Keys.SELECTED_TRIMESTER])
      val autoAdvance = prefs[Keys.AUTO_ADVANCE_ENABLED] ?: true
      val primaryMode = PrimaryCalculationMode.fromKey(prefs[Keys.PRIMARY_CALC_MODE])
      val tpOralEnabled = prefs[Keys.TP_ORAL_ENABLED] ?: true
      val projectsBonusEnabled = prefs[Keys.PROJECTS_BONUS_ENABLED] ?: true
      val savedBonusGrades = parseBonusGrades(prefs[Keys.SAVED_BONUS_GRADES_JSON])
      val selectedLevels = parseSelectedLevels(prefs[Keys.SELECTED_LEVELS_JSON])
      val optionalStates = parseOptionalStates(prefs[Keys.OPTIONAL_STATES_JSON])
      val savedGrades = parseSavedGrades(prefs[Keys.SAVED_GRADES_JSON])
      val snapshots = parseSnapshots(prefs[Keys.SAVED_SNAPSHOTS_JSON])
      val examMode = OfficialExamMode.fromKey(prefs[Keys.OFFICIAL_EXAM_MODE])
      val bacStream = prefs[Keys.OFFICIAL_BAC_STREAM] ?: "3as_science"
      val examOptionals = parseOptionalStates(prefs[Keys.OFFICIAL_OPTIONALS_JSON])
      val examGrades = parseNestedStringMap(prefs[Keys.OFFICIAL_GRADES_JSON])
      val examWeighted = parseFlatStringMap(prefs[Keys.OFFICIAL_WEIGHTED_JSON])

      PersistedCalculatorData(
        darkThemeOverride = darkOverride,
        selectedCycle = cycle,
        selectedTrimester = trimester,
        autoAdvanceEnabled = autoAdvance,
        primaryCalculationMode = primaryMode,
        tpOralEnabled = tpOralEnabled,
        projectsBonusEnabled = projectsBonusEnabled,
        savedBonusGrades = savedBonusGrades,
        selectedLevels = selectedLevels,
        optionalStates = optionalStates,
        savedGrades = savedGrades,
        savedSnapshots = snapshots,
        officialExamMode = examMode,
        selectedBacStreamId = bacStream,
        officialExamOptionals = examOptionals,
        officialExamGrades = examGrades,
        officialWeightedSubjectIds = examWeighted,
      )
    }

  suspend fun saveDarkTheme(isDark: Boolean) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.DARK_THEME_SET] = true
        prefs[Keys.DARK_THEME_VALUE] = isDark
      }
    }
  }

  suspend fun saveAutoAdvance(enabled: Boolean) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.AUTO_ADVANCE_ENABLED] = enabled
      }
    }
  }

  suspend fun savePrimaryMode(mode: PrimaryCalculationMode) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.PRIMARY_CALC_MODE] = mode.key
      }
    }
  }

  suspend fun saveTpOralEnabled(enabled: Boolean) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.TP_ORAL_ENABLED] = enabled
      }
    }
  }

  suspend fun saveProjectsBonusEnabled(enabled: Boolean) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.PROJECTS_BONUS_ENABLED] = enabled
      }
    }
  }

  suspend fun saveBonusGrades(bonusGrades: Map<String, BonusGradePair>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        val root = JSONObject()
        bonusGrades.forEach { (scopeKey, pair) ->
          if (pair.hasAnyValue) {
            val item = JSONObject()
            item.put("project", pair.project)
            item.put("reading", pair.reading)
            root.put(scopeKey, item)
          }
        }
        prefs[Keys.SAVED_BONUS_GRADES_JSON] = root.toString()
      }
    }
  }

  suspend fun saveSelection(
    cycle: EducationCycle,
    trimester: Trimester,
    selectedLevels: Map<EducationCycle, String>,
  ) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.SELECTED_CYCLE] = cycle.key
        prefs[Keys.SELECTED_TRIMESTER] = trimester.key
        val json = JSONObject()
        selectedLevels.forEach { (c, lvl) -> json.put(c.key, lvl) }
        prefs[Keys.SELECTED_LEVELS_JSON] = json.toString()
      }
    }
  }

  suspend fun saveOptionalStates(optionalStates: Map<String, Map<String, Boolean>>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.OPTIONAL_STATES_JSON] = serializeNestedBoolMap(optionalStates)
      }
    }
  }

  suspend fun saveGrades(savedGrades: Map<String, Map<String, SubjectGradeInput>>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        val root = JSONObject()
        savedGrades.forEach { (scopeKey, subjectsMap) ->
          val levelJson = JSONObject()
          subjectsMap.forEach { (subId, input) ->
            if (input.hasAnyValue) {
              val item = JSONObject()
              item.put("eval", input.eval)
              item.put("test1", input.test1)
              item.put("test2", input.test2)
              item.put("tp", input.tpOrOral)
              item.put("exam", input.exam)
              levelJson.put(subId, item)
            }
          }
          root.put(scopeKey, levelJson)
        }
        prefs[Keys.SAVED_GRADES_JSON] = root.toString()
      }
    }
  }

  suspend fun saveSnapshots(snapshots: List<SavedResultSnapshot>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        val array = JSONArray()
        snapshots.forEach { snap ->
          val item =
            JSONObject().apply {
              put("id", snap.id)
              put("ts", snap.timestampMillis)
              put("date", snap.dateLabel)
              put("cycleKey", snap.cycleKey)
              put("cycleName", snap.cycleName)
              put("levelId", snap.levelId)
              put("levelName", snap.levelName)
              put("triKey", snap.trimesterKey)
              put("triName", snap.trimesterName)
              put("avg", snap.finalAverage)
              put("fmtAvg", snap.formattedAverage)
              put("max", snap.maxScoreInt)
              put("mention", snap.mentionLabel)
              put("pass", snap.isPassing)
              put("coeff", snap.totalCoeff)
            }
          array.put(item)
        }
        prefs[Keys.SAVED_SNAPSHOTS_JSON] = array.toString()
      }
    }
  }

  suspend fun saveOfficialExamData(
    mode: OfficialExamMode,
    bacStreamId: String,
    optionals: Map<String, Map<String, Boolean>>,
    grades: Map<String, Map<String, String>>,
    weightedIds: Map<String, String>,
  ) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.OFFICIAL_EXAM_MODE] = mode.key
        prefs[Keys.OFFICIAL_BAC_STREAM] = bacStreamId
        prefs[Keys.OFFICIAL_OPTIONALS_JSON] = serializeNestedBoolMap(optionals)
        prefs[Keys.OFFICIAL_GRADES_JSON] = serializeNestedStringMap(grades)
        prefs[Keys.OFFICIAL_WEIGHTED_JSON] = JSONObject(weightedIds).toString()
      }
    }
  }

  private fun serializeNestedBoolMap(map: Map<String, Map<String, Boolean>>): String {
    val root = JSONObject()
    map.forEach { (k, inner) ->
      val child = JSONObject()
      inner.forEach { (subId, active) -> child.put(subId, active) }
      root.put(k, child)
    }
    return root.toString()
  }

  private fun serializeNestedStringMap(map: Map<String, Map<String, String>>): String {
    val root = JSONObject()
    map.forEach { (k, inner) ->
      val child = JSONObject()
      inner.forEach { (subId, v) ->
        if (v.isNotEmpty()) child.put(subId, v)
      }
      root.put(k, child)
    }
    return root.toString()
  }

  private fun parseBonusGrades(raw: String?): Map<String, BonusGradePair> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val scopeKey = keys.next()
          val item = root.optJSONObject(scopeKey) ?: continue
          put(
            scopeKey,
            BonusGradePair(
              project = item.optString("project", ""),
              reading = item.optString("reading", ""),
            ),
          )
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseSelectedLevels(raw: String?): Map<EducationCycle, String> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val json = JSONObject(raw)
      buildMap {
        EducationCycle.entries.forEach { cycle ->
          val levelId = json.optString(cycle.key, "")
          if (levelId.isNotEmpty()) put(cycle, levelId)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseOptionalStates(raw: String?): Map<String, Map<String, Boolean>> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val levelKey = keys.next()
          val child = root.optJSONObject(levelKey) ?: continue
          val map = buildMap {
            val subKeys = child.keys()
            while (subKeys.hasNext()) {
              val subId = subKeys.next()
              put(subId, child.optBoolean(subId, true))
            }
          }
          put(levelKey, map)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseNestedStringMap(raw: String?): Map<String, Map<String, String>> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val scopeKey = keys.next()
          val child = root.optJSONObject(scopeKey) ?: continue
          val map = buildMap {
            val subKeys = child.keys()
            while (subKeys.hasNext()) {
              val subId = subKeys.next()
              val v = child.optString(subId, "")
              if (v.isNotEmpty()) put(subId, v)
            }
          }
          put(scopeKey, map)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseFlatStringMap(raw: String?): Map<String, String> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val v = root.optString(k, "")
          if (v.isNotEmpty()) put(k, v)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseSavedGrades(raw: String?): Map<String, Map<String, SubjectGradeInput>> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val root = JSONObject(raw)
      buildMap {
        val keys = root.keys()
        while (keys.hasNext()) {
          val scopeKey = keys.next()
          val levelJson = root.optJSONObject(scopeKey) ?: continue
          val map = buildMap {
            val subKeys = levelJson.keys()
            while (subKeys.hasNext()) {
              val subId = subKeys.next()
              val item = levelJson.optJSONObject(subId) ?: continue
              put(
                subId,
                SubjectGradeInput(
                  eval = item.optString("eval", ""),
                  test1 = item.optString("test1", ""),
                  test2 = item.optString("test2", ""),
                  tpOrOral = item.optString("tp", ""),
                  exam = item.optString("exam", ""),
                ),
              )
            }
          }
          put(scopeKey, map)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun parseSnapshots(raw: String?): List<SavedResultSnapshot> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val item = array.optJSONObject(i) ?: continue
          add(
            SavedResultSnapshot(
              id = item.optString("id"),
              timestampMillis = item.optLong("ts"),
              dateLabel = item.optString("date"),
              cycleKey = item.optString("cycleKey"),
              cycleName = item.optString("cycleName"),
              levelId = item.optString("levelId"),
              levelName = item.optString("levelName"),
              trimesterKey = item.optString("triKey"),
              trimesterName = item.optString("triName"),
              finalAverage = item.optDouble("avg"),
              formattedAverage = item.optString("fmtAvg"),
              maxScoreInt = item.optInt("max", 20),
              mentionLabel = item.optString("mention"),
              isPassing = item.optBoolean("pass"),
              totalCoeff = item.optInt("coeff"),
            ),
          )
        }
      }
    }.getOrDefault(emptyList())
  }
}
