package com.example.mad.texteditor

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editText: EditText
    private lateinit var statsView: TextView
    private lateinit var unsavedChangesView: TextView

    private var document = Document()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editText = findViewById(R.id.editText)
        statsView = findViewById(R.id.stats_view)
        unsavedChangesView = findViewById(R.id.unsaved_changes_view)

        savedInstanceState?.getString(KEY_SAVED_TEXT)?.let { document = Document(it) }

        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = refresh()
        })

        findViewById<Button>(R.id.save_button).setOnClickListener {
            document.save(currentText())
            refresh()
        }
        findViewById<Button>(R.id.load_button).setOnClickListener {
            editText.setText(document.savedText)
            editText.setSelection(editText.length())
        }
        findViewById<Button>(R.id.clear_button).setOnClickListener {
            editText.setText("")
        }

        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SAVED_TEXT, document.savedText)
    }

    private fun currentText(): String = editText.text.toString()

    private fun refresh() {
        val text = currentText()
        statsView.text = TextStats.countWords(text).toString()
        unsavedChangesView.setText(
            if (document.isSaved(text)) R.string.all_changes_saved else R.string.unsaved_changes
        )
    }

    private companion object {
        const val KEY_SAVED_TEXT = "saved_text"
    }
}
