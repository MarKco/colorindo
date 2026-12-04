package it.marcozanetti.colorindo.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import it.marcozanetti.colorindo.model.Harmony
import it.marcozanetti.colorindo.model.UiState
import kotlinx.coroutines.flow.first

private const val LEGACY_PREFS = "ColorindoSharedPrefs"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "colorindo_settings",
    // Imports the values saved by older versions (same key names) on first launch.
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, LEGACY_PREFS)) },
)

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.dataStore

    /** Saved state; missing values come from [fallback]. */
    suspend fun load(fallback: UiState): UiState {
        val p = store.data.first()
        return UiState(
            text = p[TEXT] ?: fallback.text,
            backgroundColor = p[BACKGROUND] ?: fallback.backgroundColor,
            textColor = p[TEXT_COLOR] ?: fallback.textColor,
            fontIndex = p[FONT] ?: fallback.fontIndex,
            isUppercase = p[UPPERCASE] ?: fallback.isUppercase,
            harmony = p[HARMONY]?.let { runCatching { Harmony.valueOf(it) }.getOrNull() } ?: fallback.harmony,
            useGradient = p[GRADIENT] ?: fallback.useGradient,
            shadow = p[SHADOW] ?: fallback.shadow,
            outline = p[OUTLINE] ?: fallback.outline,
            tilt = p[TILT] ?: fallback.tilt,
        )
    }

    suspend fun save(state: UiState) {
        store.edit {
            it[TEXT] = state.text
            it[BACKGROUND] = state.backgroundColor
            it[TEXT_COLOR] = state.textColor
            it[FONT] = state.fontIndex
            it[UPPERCASE] = state.isUppercase
            it[HARMONY] = state.harmony.name
            it[GRADIENT] = state.useGradient
            it[SHADOW] = state.shadow
            it[OUTLINE] = state.outline
            it[TILT] = state.tilt
        }
    }

    private companion object {
        // First five names match the legacy SharedPreferences keys.
        val TEXT = stringPreferencesKey("textToDisplay")
        val BACKGROUND = intPreferencesKey("backgroundColor")
        val TEXT_COLOR = intPreferencesKey("textColor")
        val FONT = intPreferencesKey("fontIndex")
        val UPPERCASE = booleanPreferencesKey("isUppercase")
        val HARMONY = stringPreferencesKey("harmony")
        val GRADIENT = booleanPreferencesKey("useGradient")
        val SHADOW = booleanPreferencesKey("shadow")
        val OUTLINE = booleanPreferencesKey("outline")
        val TILT = booleanPreferencesKey("tilt")
    }
}
