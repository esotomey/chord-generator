package com.example.chordgenerator.chord

import androidx.lifecycle.ViewModel
import com.example.chordgenerator.logger.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 *
 * A Chord State for the UI
 *
 * This class allows to create a single immutable
 * snapshot of what the screen needs.
 *
 * @property chord: the Chord to display
 * @property allowSuspensions: whether suspensions are allowed in the Chord
 * @property allowExtensions: whether extensions are allowed in the Chord
 * @property allowAddTones: whether addTones are allowed in the Chord
 *
 *  @constructor creates an empty chord state
 */
data class ChordUiState(
    val chord: Chord? = null,
    val allowSuspensions: Boolean = true,
    val allowExtensions: Boolean = true,
    val allowAddTones: Boolean = true,
    val errorMessage: String? = null,
)

/**
 * A class that generates and modifies the Chord and all
 * that is required for the user to manage on the screen.
 *
 * @property generator: the automatic Chord generator
 * @property logger
 */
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
        val tag: String = "ChordViewModel"
        logger.verbose(tag, "current = _uiState.value")
        val current = _uiState.value
        logger.debug(tag, "Current _uiState.value: $current")
        try {
            logger.verbose(tag, "Construction: 'generated' value")
            val generated =
                generator.generate(
                    allowSuspensions = current.allowSuspensions,
                    allowExtensions = current.allowExtensions,
                    allowAddTones = current.allowAddTones,
                )
            logger.debug(tag, "Generated chord: $generated")
            logger.verbose(tag, "_uiState update")
            _uiState.update { state ->
                state.copy(
                    chord = generated,
                    errorMessage = null,
                )
            }
            logger.debug(tag, "Updated uiState: $_uiState.value")
        } catch (e: IllegalArgumentException) {
            _uiState.update { state ->
                state.copy(errorMessage = e.message)
            }
            logger.warn(tag, "Generation of chord resulted in an error.", e)
        }
    }

    fun setAllowSuspensions(enabled: Boolean) {
        val tag: String = "ChordViewModel"
        logger.verbose(tag, "_uiState update")
        _uiState.update { it.copy(allowSuspensions = enabled) }
        logger.debug(tag, "Suspensions allowed: $enabled")
    }

    fun setAllowExtensions(enabled: Boolean) {
        val tag: String = "ChordViewModel"
        logger.verbose(tag, "_uiState update")
        _uiState.update { it.copy(allowExtensions = enabled) }
        logger.debug(tag, "Extensions allowed: $enabled")
    }

    fun setAllowAddTones(enabled: Boolean) {
        val tag: String = "ChordViewModel"
        logger.verbose(tag, "_uiState update")
        _uiState.update { it.copy(allowAddTones = enabled) }
        logger.debug(tag, "AddTones allowed: $enabled")
    }
}
