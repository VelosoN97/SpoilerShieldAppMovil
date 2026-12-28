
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
}
