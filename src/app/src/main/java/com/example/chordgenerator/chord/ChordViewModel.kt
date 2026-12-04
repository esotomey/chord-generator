package com.example.chordgenerator.chord

import androidx.lifecycle.ViewModel
import com.example.chordgenerator.logger.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChordUiState(
    val chord: Chord? = null,
    val allowSuspensions: Boolean = true,
    val allowExtensions: Boolean = true,
    val allowAddTones: Boolean = true,
    val errorMessage: String? = null,
)

class ChordViewModel(
    private val generator: ChordGenerator,
    private val logger: Logger,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChordUiState())
    val uiState: StateFlow<ChordUiState> = _uiState.asStateFlow()

    init {
        generateChord()
    }

    fun generateChord() {
        val current = _uiState.value
        logger.debug("ChordViewModel", "Current _uiState.value: $current")
        try {
            val generated =
                generator.generate(
                    allowSuspensions = current.allowSuspensions,
                    allowExtensions = current.allowExtensions,
                    allowAddTones = current.allowAddTones,
                )
            logger.debug("ChordViewModel", "Generated chord: $generated")
            _uiState.update { state ->
                state.copy(
                    chord = generated,
                    errorMessage = null,
                )
            }
            logger.debug("ChordViewModel", "Updated uiState: $_uiState.value")
        } catch (e: IllegalArgumentException) {
            _uiState.update { state ->
                state.copy(errorMessage = e.message)
            }
            logger.warn("ChordViewModel", "Generation of chord resulted in an error.", e)
        }
    }

    fun setAllowSuspensions(enabled: Boolean) {
        _uiState.update { it.copy(allowSuspensions = enabled) }
        logger.debug("ChordViewModel", "Suspensions allowed: $enabled")
    }

    fun setAllowExtensions(enabled: Boolean) {
        _uiState.update { it.copy(allowExtensions = enabled) }
        logger.debug("ChordViewModel", "Extensions allowed: $enabled")
    }

    fun setAllowAddTones(enabled: Boolean) {
        _uiState.update { it.copy(allowAddTones = enabled) }
        logger.debug("ChordViewModel", "AddTones allowed: $enabled")
    }
}
