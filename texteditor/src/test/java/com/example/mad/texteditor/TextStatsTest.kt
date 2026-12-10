package com.example.mad.texteditor

import org.junit.Assert.assertEquals
import org.junit.Test

class TextStatsTest {

    private fun assertWords(expected: Int, text: String) =
        assertEquals("Text: \"$text\"", expected, TextStats.countWords(text))

    @Test
    fun courseExamples() {
        assertWords(2, "Hello World!!!")
        assertWords(5, "Hello World!!! Hello cruel World!!!")
        assertWords(1, "Hello!!!")
        assertWords(6, "Hello?World,fsda,qwer&reqw*fdsa!!!")
    }

    @Test
    fun emptyAndSeparatorsOnly() {
        assertWords(0, "")
        assertWords(0, "   \n\t ")
        assertWords(0, ",.!?;:-()")
    }

    @Test
    fun digitsAreSeparators() {
        assertWords(0, "2024 42")
        assertWords(2, "abc123def")
    }

    @Test
    fun underscoreIsPartOfWord() = assertWords(1, "snake_case_name")

    @Test
    fun russianWordsIncludingYo() {
        assertWords(12, "Не сразу Москва строилась, но строилась быстро. Всё будет очень хорошо, правда?")
        assertWords(1, "ёжик")
        assertWords(1, "ЁЛКА")
        assertWords(3, "ещё одна берёза")
        assertWords(1, "ЗЕЛЁНЫЙ")
    }

    @Test
    fun mixedAlphabetsAndLines() {
        assertWords(3, "Kotlin и Android")
        assertWords(3, "one\ntwo\tthree")
    }
}
