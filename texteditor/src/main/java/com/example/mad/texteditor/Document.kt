package com.example.mad.texteditor

class Document(savedText: String = "") {

    var savedText: String = savedText
        private set

    fun save(text: String) {
        savedText = text
    }

    fun isSaved(currentText: String): Boolean = currentText == savedText
}
