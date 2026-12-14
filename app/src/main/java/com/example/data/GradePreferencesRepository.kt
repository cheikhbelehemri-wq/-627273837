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
import org.json.JSONObject

private val Context.gradeDataStore: DataStore<Preferences> by preferencesDataStore(name = "dz_grades_prefs")

data class PersistedCalculatorData(
  val darkThemeOverride: Boolean? = null,
  val selectedCycle: EducationCycle = EducationCycle.SECONDARY,
  val selectedLevels: Map<EducationCycle, String> = emptyMap(),
  val optionalStates: Map<String, Map<String, Boolean>> = emptyMap(),
  val savedGrades: Map<String, Map<String, SubjectGradeInput>> = emptyMap(),
)

class GradePreferencesRepository(private val context: Context) {

  private object Keys {
    val DARK_THEME_SET = booleanPreferencesKey("dark_theme_set")
    val DARK_THEME_VALUE = booleanPreferencesKey("dark_theme_value")
    val SELECTED_CYCLE = stringPreferencesKey("selected_cycle")
    val SELECTED_LEVELS_JSON = stringPreferencesKey("selected_levels_json")
    val OPTIONAL_STATES_JSON = stringPreferencesKey("optional_states_json")
    val SAVED_GRADES_JSON = stringPreferencesKey("saved_grades_json")
  }

  val dataFlow: Flow<PersistedCalculatorData> =
    context.gradeDataStore.data.map { prefs ->
      val darkOverride =
        if (prefs[Keys.DARK_THEME_SET] == true) prefs[Keys.DARK_THEME_VALUE] ?: false else null
      val cycle = EducationCycle.fromKey(prefs[Keys.SELECTED_CYCLE])
      val selectedLevels = parseSelectedLevels(prefs[Keys.SELECTED_LEVELS_JSON])
      val optionalStates = parseOptionalStates(prefs[Keys.OPTIONAL_STATES_JSON])
      val savedGrades = parseSavedGrades(prefs[Keys.SAVED_GRADES_JSON])

      PersistedCalculatorData(
        darkThemeOverride = darkOverride,
        selectedCycle = cycle,
        selectedLevels = selectedLevels,
        optionalStates = optionalStates,
        savedGrades = savedGrades,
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

  suspend fun saveSelection(cycle: EducationCycle, selectedLevels: Map<EducationCycle, String>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        prefs[Keys.SELECTED_CYCLE] = cycle.key
        val json = JSONObject()
        selectedLevels.forEach { (c, lvl) -> json.put(c.key, lvl) }
        prefs[Keys.SELECTED_LEVELS_JSON] = json.toString()
      }
    }
  }

  suspend fun saveOptionalStates(optionalStates: Map<String, Map<String, Boolean>>) {
    withContext(Dispatchers.IO) {
      context.gradeDataStore.edit { prefs ->
        val root = JSONObject()
        optionalStates.forEach { (levelKey, subjectsMap) ->
          val child = JSONObject()
          subjectsMap.forEach { (subId, active) -> child.put(subId, active) }
          root.put(levelKey, child)
        }
        prefs[Keys.OPTIONAL_STATES_JSON] = root.toString()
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
}
