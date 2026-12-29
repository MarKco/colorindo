package it.marcozanetti.colorindo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import it.marcozanetti.colorindo.data.SettingsRepository
import it.marcozanetti.colorindo.model.ColorUtils
import it.marcozanetti.colorindo.model.Harmony
import it.marcozanetti.colorindo.model.UiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    private val _state = MutableStateFlow<UiState?>(null)

    /** null until the saved state is loaded. */
    val state: StateFlow<UiState?> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = repository.load(UiState.random())
            @OptIn(FlowPreview::class)
            _state.filterNotNull().debounce(SAVE_DEBOUNCE_MS).collect { repository.save(it) }
        }
    }

    /** Persists right now (called when the app goes to background). */
    fun flush() {
        _state.value?.let { s -> viewModelScope.launch { repository.save(s) } }
    }

    private fun edit(block: UiState.() -> UiState) = _state.update { it?.block() }

    fun changeText(text: String) = edit { copy(text = text) }
    fun changeBackgroundColor(color: Int) = edit { copy(backgroundColor = color) }
    fun changeTextColor(color: Int) = edit { copy(textColor = color) }
    fun setSelectedFontIndex(index: Int) = edit { copy(fontIndex = index) }
    fun setIsUppercase(value: Boolean) = edit { copy(isUppercase = value) }
    fun setHarmony(value: Harmony) = edit { copy(harmony = value) }
    fun setGradient(value: Boolean) = edit { copy(useGradient = value) }
    fun setShadow(value: Boolean) = edit { copy(shadow = value) }
    fun setOutline(value: Boolean) = edit { copy(outline = value) }
    fun setTilt(value: Boolean) = edit { copy(tilt = value) }

    /** New background. With a harmony the text color follows it; with RANDOM it stays, and the text has to be readable on the new one. */
    fun randomizeBackground() = edit {
        val next = copy(backgroundColor = ColorUtils.randomColor())
        if (harmony == Harmony.RANDOM) withReadableBackground() else next.copy(textColor = harmonicText(next))
    }

    fun randomizeTextColor() = edit { copy(textColor = harmonicText(this)) }

    private fun harmonicText(s: UiState) =
        ColorUtils.harmonicColor(s.backgroundColor, s.harmony, against = s.backgrounds)

    /** Starts over; gives back what was there, for [restore]. */
    fun resetAll(): UiState? = _state.getAndUpdate { UiState.reset() }

    fun restore(previous: UiState) {
        _state.value = previous
    }

    private companion object {
        const val SAVE_DEBOUNCE_MS = 200L
    }
}
