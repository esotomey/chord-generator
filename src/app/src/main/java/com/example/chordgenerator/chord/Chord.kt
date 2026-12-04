package com.example.chordgenerator.chord

import com.example.chordgenerator.enums.AddTone
import com.example.chordgenerator.enums.Extension
import com.example.chordgenerator.enums.Notes
import com.example.chordgenerator.enums.Quality
import com.example.chordgenerator.enums.SeventhFlavor
import com.example.chordgenerator.enums.Suspension
import kotlin.collections.all

/**
 * A class for creating Chords
 * A class that creates a valid musical Chord, according to some rules.
 * @property rootNote: the root note of the Chord
 * @property quality: whether the Chord is Major or Minor
 * @property suspension: whether the Chord is suspended
 * @property seventhFlavor: if there is an extension, sets if it
 *      is major or minor.
 * @property extension: sets the extension of the Chord
 * @property addTones: lists the possible tones added to the Chord
 * @constructor creates a triad (major or minor chord with no suspension
 * no extension, and no added tone.)
 */

data class Chord(
    val rootNote: Notes,
    val quality: Quality,
    val suspension: Suspension? = null,
    val seventhFlavor: SeventhFlavor? = null,
    val extension: Extension? = null,
    val addTones: Set<AddTone> = emptySet(),
) {
    init {
        validateSuspensionWithQuality()
        validateSuspensionWithExtensions()
        validateAddTonesWithSuspensions()
        validateAddTonesWithExtensions()
    }

    private fun validateSuspensionWithQuality() {
        // A minor chord must not have a suspension.
        if (suspension != null) {
            require(quality != Quality.Minor) {
                "Invalid Suspension: A minor chord must not have a suspension."
            }
        }
    }

    private fun validateSuspensionWithExtensions() {
        // A chord must not have any suspension if the extension is Eleven or Thirteen.
        if (suspension != null) {
            require(!listOf(Extension.Eleven, Extension.Thirteen).contains(extension)) {
                "Invalid Suspension: Suspension added to Extension.Eleven or " +
                    "Extension.Thirteen is redundant"
            }
        }

        // A chord must not have Suspension.Two and Extension.Nine at the same time.
        if (suspension == Suspension.Two) {
            require(extension != Extension.Nine) {
                "Invalid Suspension: Suspension.Two and Extension.Nine is redundant."
            }
        }
    }

    private fun validateAddTonesWithSuspensions() {
        // AddTone.Two plus AddTone.Nine is redundant.
        if (addTones.isNotEmpty()) {
            require(!addTones.containsAll(setOf(AddTone.Two, AddTone.Nine))) {
                "Invalid AddTone(s): AddTone.Two plus AddTone.Nine is redundant."
            }
        }

        // Suspension.Two plus AddTone.Two or AddTone.Nine is redundant
        // and
        // Suspension.Four and AddTone.Eleven is redundant
        if (suspension == Suspension.Two) {
            require(!(addTones.contains(AddTone.Two) || addTones.contains(AddTone.Nine))) {
                "Invalid AddTones(s): Suspension.Two and AddTone.Two or AddTone.Nine is redundant."
            }
        }

        if (suspension == Suspension.Four) {
            require(!addTones.contains(AddTone.Eleven)) {
                "Invalid AddTone(s): Suspension.Four and AddTone.Eleven is redundant."
            }
        }
    }

    private fun validateAddTonesWithExtensions() {
        // An AddTone can be redundant if already implied by the Extension.
        val messageRedundancyImplied = "Invalid AddTone(s): AddTone is implied by the Extension."
        if (addTones.contains(AddTone.Two)) {
            require(extension?.number == Extension.Seven.number || extension == null) { messageRedundancyImplied }
        } else if (extension != null) {
            require(addTones.all { it.number > extension.number }) {
                messageRedundancyImplied
            }
        }

        // An Extension can be preferred to several AddTones.
        val messageExtensionOverAddTone = "Invalid AddTone(s): Extension is preferred to AddTone."
        if (extension?.number == Extension.Seven.number) {
            require(!addTones.contains(AddTone.Nine)) { messageExtensionOverAddTone }
        } else if (extension?.number == Extension.Nine.number) {
            require(addTones.all { it.number == Extension.Thirteen.number }) { messageExtensionOverAddTone }
        } else if (extension?.number == Extension.Eleven.number) {
            require(addTones.isEmpty()) { messageExtensionOverAddTone }
        }
    }

    override fun toString(): String {
        var result = StringBuilder()
        result.append(rootNote.string)
        result.append(quality.string)
        result.append(seventhFlavor?.string ?: "")
        result.append(extension?.number ?: "")
        result.append(suspension?.string ?: "")

        val addTonesIterator = addTones.iterator()
        while (addTonesIterator.hasNext()) {
            result.append("add" + addTonesIterator.next().number)
        }

        return result.toString()
    }
}
