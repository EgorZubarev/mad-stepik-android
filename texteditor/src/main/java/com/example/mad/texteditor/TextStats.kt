package com.example.mad.texteditor

object TextStats {

    private val WORD = Regex("[A-Za-zА-Яа-яЁё_]+")

    fun countWords(text: CharSequence): Int = WORD.findAll(text).count()
}
