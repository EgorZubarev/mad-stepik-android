package com.example.mad.texteditor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentTest {

    @Test
    fun newDocumentHasEmptySavedText() {
        val document = Document()
        assertEquals("", document.savedText)
        assertTrue(document.isSaved(""))
        assertFalse(document.isSaved("text"))
    }

    @Test
    fun saveReplacesSavedText() {
        val document = Document()
        document.save("first")
        document.save("second")
        assertEquals("second", document.savedText)
        assertTrue(document.isSaved("second"))
        assertFalse(document.isSaved("first"))
    }

    @Test
    fun returningToSavedTextCountsAsSaved() {
        val document = Document("Hello")
        assertFalse(document.isSaved("Hello!"))
        assertTrue(document.isSaved("Hello"))
    }
}
