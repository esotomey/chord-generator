package com.example.chordgenerator

import com.example.chordgenerator.chord.ChordGenerator
import com.example.chordgenerator.enums.Notes
import com.example.chordgenerator.enums.Quality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ChordGeneratorTest {
    @Test
    fun `generated chords satisfy constraints across many iterations`() {
        val generator = ChordGenerator(Random(seed = 42))

        repeat(500) {
            val chord = generator.generate()
            assertTrue(chord.toString().isNotEmpty())
        }
    }

    @Test
    fun `disabled options are never generated`() {
        val generator = ChordGenerator(Random(seed = 123))

        repeat(200) {
            val chord =
                generator.generate(
                    allowSuspensions = false,
                    allowExtensions = false,
                    allowAddTones = false,
                )
            assertNull(chord.suspension)
            assertNull(chord.extension)
            assertNull(chord.seventhFlavor)
            assertTrue(chord.addTones.isEmpty())
        }
    }

    @Test
    fun `restricted roots and qualities are respected`() {
        val generator = ChordGenerator(Random(seed = 99))
        val allowedRoots = listOf(Notes.C, Notes.G)
        val allowedQualities = listOf(Quality.Minor)

        repeat(100) {
            val chord =
                generator.generate(
                    allowedRoots = allowedRoots,
                    allowedQualities = allowedQualities,
                )
            assertTrue(chord.rootNote in allowedRoots)
            assertTrue(chord.quality in allowedQualities)
        }
    }

    @Test
    fun `seeded generators produce identical sequences`() {
        val first = ChordGenerator(Random(seed = 7))
        val second = ChordGenerator(Random(seed = 7))

        val firstSequence = List(20) { first.generate() }
        val secondSequence = List(20) { second.generate() }

        assertEquals(firstSequence, secondSequence)
    }

    @Test
    fun `empty allowed pools throw IllegalArgumentException`() {
        val generator = ChordGenerator(Random(seed = 1))

        assertThrows(IllegalArgumentException::class.java) {
            generator.generate(allowedRoots = emptyList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            generator.generate(allowedQualities = emptyList())
        }
    }
}
