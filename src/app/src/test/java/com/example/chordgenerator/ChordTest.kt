package com.example.chordgenerator

import com.example.chordgenerator.chord.Chord
import com.example.chordgenerator.enums.AddTone
import com.example.chordgenerator.enums.Extension
import com.example.chordgenerator.enums.Notes
import com.example.chordgenerator.enums.Quality
import com.example.chordgenerator.enums.SeventhFlavor
import com.example.chordgenerator.enums.Suspension
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ChordTest {
    @Test
    fun `a Chord is a valid triad`() {
        assertEquals("G", Chord(rootNote = Notes.G, quality = Quality.Major).toString())
        assertEquals("E♭", Chord(rootNote = Notes.E_FLAT, quality = Quality.Major).toString())
        assertEquals("F#m", Chord(rootNote = Notes.F_SHARP, quality = Quality.Minor).toString())
    }

    private fun assertInvalidChordWithSpecificMessage(
        rootNote: Notes = Notes.C,
        quality: Quality = Quality.Major,
        suspension: Suspension? = null,
        seventhFlavor: SeventhFlavor? = null,
        extension: Extension? = null,
        addTones: Set<AddTone> = emptySet<AddTone>(),
        message: String? = null,
    ) {
        val exception =
            assertThrows(IllegalArgumentException::class.java) {
                Chord(
                    rootNote = rootNote,
                    quality = quality,
                    suspension = suspension,
                    seventhFlavor = seventhFlavor,
                    extension = extension,
                    addTones = addTones,
                )
            }
        // assertEquals(message, exception.message)
    }

    val testNotes = listOf(Notes.C, Notes.E_FLAT, Notes.A_SHARP)

    @Test
    fun `a Chord has a basic valid suspension`() {
        assertEquals(
            "Csus2",
            Chord(
                rootNote = Notes.C,
                quality = Quality.Major,
                suspension = Suspension.Two,
            ).toString(),
        )
        assertEquals(
            "D#sus4",
            Chord(
                rootNote = Notes.D_SHARP,
                quality = Quality.Major,
                suspension = Suspension.Four,
            ).toString(),
        )
    }

    @Test
    fun `a minor Chord must not have a suspension`() {
        for (root in testNotes) {
            for (suspension in Suspension.entries) {
                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = Quality.Minor,
                    suspension = suspension,
                    message = "Invalid Suspension: A minor chord must not have a suspension.",
                )
            }
        }
    }

    @Test
    fun `a Chord must not have Sus2 and Extension9 at the same time`() {
        // A chord must not have Suspension.Two and Extension.Nine at the same time.
        for (root in testNotes) {
            assertInvalidChordWithSpecificMessage(
                rootNote = root,
                quality = Quality.Major,
                suspension = Suspension.Two,
                extension = Extension.Nine,
                message = "Invalid Suspension: Suspension.Two and Extension.Nine is redundant.",
            )
        }
    }

    @Test
    fun `a Chord must not have any suspension if the extension is Eleven or Thirteen`() {
        val extensionElevenThirteen = listOf(Extension.Eleven, Extension.Thirteen)
        for (extension in extensionElevenThirteen) {
            for (suspension in Suspension.entries) {
                for (root in testNotes) {
                    for (seventhFlavor in SeventhFlavor.entries) {
                        assertInvalidChordWithSpecificMessage(
                            rootNote = root,
                            quality = Quality.Major,
                            suspension = suspension,
                            extension = extension,
                            seventhFlavor = seventhFlavor,
                            message =
                                "Invalid Suspension: Suspension added to Extension.Eleven or " +
                                    "Extension.Thirteen is redundant",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `a Chord has a valid 7th flavor and a valid extension`() {
        // Basic tests
        assertEquals(
            "B7",
            Chord(
                rootNote = Notes.B,
                quality = Quality.Major,
                seventhFlavor = SeventhFlavor.MinorOrDominant,
                extension = Extension.Seven,
            ).toString(),
        )
        assertEquals(
            "G#m9",
            Chord(
                rootNote = Notes.G_SHARP,
                quality = Quality.Minor,
                seventhFlavor = SeventhFlavor.MinorOrDominant,
                extension = Extension.Nine,
            ).toString(),
        )
        assertEquals(
            "CM11",
            Chord(
                rootNote = Notes.C,
                quality = Quality.Major,
                seventhFlavor = SeventhFlavor.Major,
                extension = Extension.Eleven,
            ).toString(),
        )
        assertEquals(
            "D♭mM13",
            Chord(
                rootNote = Notes.D_FLAT,
                quality = Quality.Minor,
                seventhFlavor = SeventhFlavor.Major,
                extension = Extension.Thirteen,
            ).toString(),
        )
        assertEquals(
            "DM7sus4",
            Chord(
                rootNote = Notes.D,
                quality = Quality.Major,
                suspension = Suspension.Four,
                seventhFlavor = SeventhFlavor.Major,
                extension = Extension.Seven,
            ).toString(),
        )
    }

    @Test
    fun `a Chord has basic valid add tones`() {
        // Basic tests
        assertEquals(
            "Cadd2",
            Chord(
                rootNote = Notes.C,
                quality = Quality.Major,
                addTones = setOf<AddTone>(AddTone.Two),
            ).toString(),
        )
        assertEquals(
            "F#madd9",
            Chord(
                rootNote = Notes.F_SHARP,
                quality = Quality.Minor,
                addTones = setOf<AddTone>(AddTone.Nine),
            ).toString(),
        )
        assertEquals(
            "A#M7add11add13",
            Chord(
                rootNote = Notes.A_SHARP,
                quality = Quality.Major,
                seventhFlavor = SeventhFlavor.Major,
                extension = Extension.Seven,
                addTones = setOf<AddTone>(AddTone.Eleven, AddTone.Thirteen),
            ).toString(),
        )
    }

    @Test
    fun `a Chord shall not have Add2 and Add9 at the same time`() {
        for (root in testNotes) {
            for (quality in Quality.entries) {
                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = quality,
                    addTones = setOf(AddTone.Two, AddTone.Nine),
                    message = "Invalid AddTone(s): AddTone.Two plus AddTone.Nine is redundant.",
                )
            }
        }
    }

    @Test
    fun `a Chord shall not have Sus2 and Add2 or Add9 at the same time`() {
        val addTonesTwoNine = listOf(AddTone.Two, AddTone.Nine)
        for (addTone in addTonesTwoNine) {
            for (root in testNotes) {
                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = Quality.Major,
                    suspension = Suspension.Two,
                    addTones = setOf(addTone),
                    message = "Invalid AddTones(s): Suspension.Two and AddTone.Two or AddTone.Nine is redundant.",
                )
            }
        }
    }

    fun `a Chord shall not have Sus4 and Add11 at the same time`() {
        for (root in testNotes) {
            assertInvalidChordWithSpecificMessage(
                rootNote = root,
                quality = Quality.Major,
                suspension = Suspension.Four,
                addTones = setOf(AddTone.Eleven),
                message = "Invalid AddTone(s): Suspension.Four and AddTone.Eleven is redundant.",
            )
        }
    }

    @Test
    fun `an AddTone can be redundant if already implied by the Extension`() {
        // For AddTone.X and Extension.Y, if X <= Y, it is redundant.
        // Example: AddTone.Nine and Extension.Nine or Extension.Eleven.
        // Note:
        // AddTone.Two and Extension.Seven is the only exception to this rule.
        // This is the reason why I wrote this `if` statement.
        for (root in testNotes) {
            for (quality in Quality.entries) {
                for (extension in Extension.entries) {
                    for (addTone in AddTone.entries) {
                        if ((extension.number >= addTone.number) &&
                            extension.number > 7 &&
                            addTone.number > 2
                        ) {
                            assertInvalidChordWithSpecificMessage(
                                rootNote = root,
                                quality = quality,
                                extension = extension,
                                addTones = setOf(addTone),
                                message = "Invalid AddTone(s): AddTone is implied by the Extension.",
                            )
                        }
                    }
                }
            }
        }
    }

    fun `an Extension can be preffered to several AddTones`() {
        // Example: Extension.Eleven is preferred to setOf(AddTone.Nine, AddTone.Eleven)
        val message = "Invalid AddTone(s): Extension is preferred to AddTone."
        val addTonesNine = setOf(AddTone.Nine)
        val addTonesNineEleven = setOf(AddTone.Nine, AddTone.Eleven)
        val addTonesNineElevenThirteen = setOf(AddTone.Nine, AddTone.Eleven, AddTone.Thirteen)
        for (root in testNotes) {
            for (quality in Quality.entries) {
                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = quality,
                    extension = Extension.Seven,
                    addTones = addTonesNine,
                    message = message,
                )

                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = quality,
                    extension = Extension.Nine,
                    addTones = addTonesNineEleven,
                    message = message,
                )

                assertInvalidChordWithSpecificMessage(
                    rootNote = root,
                    quality = quality,
                    extension = Extension.Eleven,
                    addTones = addTonesNineElevenThirteen,
                    message = message,
                )
            }
        }
    }
}
