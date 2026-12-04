package com.example.chordgenerator.chord
import com.example.chordgenerator.enums.AddTone
import com.example.chordgenerator.enums.Extension
import com.example.chordgenerator.enums.Notes
import com.example.chordgenerator.enums.Quality
import com.example.chordgenerator.enums.SeventhFlavor
import com.example.chordgenerator.enums.Suspension
import kotlin.random.Random

/**
 *
 * A class that generates a valid Chord
 *
 * @property random: the number of generated chords before returning to the first one
 *
 * @constructor creates a Chord Generator
 */
class ChordGenerator(
    private val random: Random = Random.Default,
) {
    /**
     * @param allowSuspensions: Sets whether the suspensions are allowed in the Chord or not
     * @param allowExtensions: Sets Whether the extensions are allowed in the Chord or not
     * @param allowAddTones: Sets whether the added tones are allowed in the Chord or not
     * @param allowedRoots: Sets the root notes we want the chord to have
     * @param allowedQualities: Sets the qualities (major, minor) we want the chord to have
     *
     * @return a Chord almost randomly chosen
     * (almost because the Chord has to follow some rules)
     */
    fun generate(
        allowSuspensions: Boolean = true,
        allowExtensions: Boolean = true,
        allowAddTones: Boolean = true,
        allowedRoots: List<Notes> = Notes.entries,
        allowedQualities: List<Quality> = Quality.entries,
    ): Chord {
        require(allowedRoots.isNotEmpty()) { "allowedRoots must not be empty." }
        require(allowedQualities.isNotEmpty()) { "allowedQualities must not be empty." }

        val rootNote = allowedRoots.random(random)
        val quality = allowedQualities.random(random)

        val extension = pickExtension(allowExtensions)
        val seventhFlavor = pickSeventhFlavor(extension)
        val suspension = pickSuspension(allowSuspensions, quality, extension)
        val addTones = pickAddTones(allowAddTones, suspension, extension)

        return Chord(
            rootNote = rootNote,
            quality = quality,
            suspension = suspension,
            seventhFlavor = seventhFlavor,
            extension = extension,
            addTones = addTones,
        )
    }

    private fun pickExtension(allowExtensions: Boolean): Extension? {
        if (!allowExtensions || !random.nextBoolean()) return null
        return Extension.entries.random(random)
    }

    private fun pickSeventhFlavor(extension: Extension?): SeventhFlavor? {
        if (extension == null) return null
        return SeventhFlavor.entries.random(random)
    }

    private fun pickSuspension(
        allowSuspensions: Boolean,
        quality: Quality,
        extension: Extension?,
    ): Suspension? {
        if (!allowSuspensions || quality == Quality.Minor || !random.nextBoolean()) return null

        val validSuspensions =
            Suspension.entries.filter { candidate ->
                val allowedForExtension =
                    extension == null ||
                        (
                            extension != Extension.Eleven &&
                                extension != Extension.Thirteen &&
                                !(candidate == Suspension.Two && extension == Extension.Nine)
                        )
                allowedForExtension
            }

        return validSuspensions.randomOrNull(random)
    }

    private fun pickAddTones(
        allowAddTones: Boolean,
        suspension: Suspension?,
        extension: Extension?,
    ): Set<AddTone> {
        if (!allowAddTones || !random.nextBoolean()) return emptySet()

        val validCandidates =
            AddTone.entries.filter { candidate ->
                isAddToneValid(candidate, suspension, extension)
            }

        val chosen = mutableSetOf<AddTone>()
        for (candidate in validCandidates.shuffled(random)) {
            if (!random.nextBoolean()) continue
            val conflictsWithTwoAndNine =
                (candidate == AddTone.Two && chosen.contains(AddTone.Nine)) ||
                    (candidate == AddTone.Nine && chosen.contains(AddTone.Two))
            if (!conflictsWithTwoAndNine) {
                chosen.add(candidate)
            }
        }

        return chosen
    }

    private fun isAddToneValid(
        candidate: AddTone,
        suspension: Suspension?,
        extension: Extension?,
    ): Boolean {
        val blockedBySuspension =
            (suspension == Suspension.Two && (candidate == AddTone.Two || candidate == AddTone.Nine)) ||
                (suspension == Suspension.Four && candidate == AddTone.Eleven)
        if (blockedBySuspension) return false

        val blockedByExtensionImplication =
            when {
                candidate == AddTone.Two -> extension != null && extension != Extension.Seven
                extension != null -> candidate.number <= extension.number
                else -> false
            }
        if (blockedByExtensionImplication) return false

        val blockedByExtensionPreference =
            when (extension) {
                Extension.Seven -> candidate == AddTone.Nine
                Extension.Nine -> candidate != AddTone.Thirteen
                Extension.Eleven -> true
                else -> false
            }
        return !blockedByExtensionPreference
    }
}
