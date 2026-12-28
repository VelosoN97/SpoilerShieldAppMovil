
package com.spoilershield.app.detection

import org.junit.Assert.assertEquals
import org.junit.Test

class SpoilerDetectorTest {

    private val protectedMedia = listOf(
        SpoilerMatch(
            title = "Avengers Endgame",
            mediaType = "MOVIE"
        )
    )

    // 1. Detectar spoiler positivo en inglés.
    @Test
    fun detectsPositiveSpoilerInEnglish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark dies"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }

    // 2. Ignorar negación en inglés.
    @Test
    fun ignoresNegationInEnglish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark does not die"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(0, result.size)
    }

    // 3. Ignorar "nobody dies".
    @Test
    fun ignoresNobodyDiesInEnglish() {
        val blocks = listOf(
            "Avengers Endgame nobody dies"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(0, result.size)
    }

    // 4. Detectar spoiler positivo en español.
    @Test
    fun detectsPositiveSpoilerInSpanish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark muere"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }

    // 5. Ignorar negación en español.
    @Test
    fun ignoresNegationInSpanish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark no muere"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(0, result.size)
    }

    // 6. No mezclar título e indicador de bloques distintos.
    @Test
    fun doesNotMixTitleAndSpoilerAcrossBlocks() {
        val blocks = listOf(
            "Avengers Endgame is a Marvel movie",
            "Another movie has a shocking twist"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(0, result.size)
    }

    // 7. Detectar "is killed".
    @Test
    fun detectsKilledInEnglish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark is killed"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }

    // 8. Detectar "does not survive".
    @Test
    fun detectsDoesNotSurviveInEnglish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark does not survive"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }

    // 9. Detectar "never survives".
    @Test
    fun detectsNeverSurvivesInEnglish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark never survives"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }

    // 10. Detectar "no sobrevive".
    @Test
    fun detectsNoSobreviveInSpanish() {
        val blocks = listOf(
            "Avengers Endgame Tony Stark no sobrevive"
        )

        val result = SpoilerDetector.detect(
            recognizedBlocks = blocks,
            protectedTitles = protectedMedia
        )

        assertEquals(1, result.size)
    }
}
