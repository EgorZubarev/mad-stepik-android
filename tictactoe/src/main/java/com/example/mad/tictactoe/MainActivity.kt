package com.example.mad.tictactoe

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinners: List<Spinner>
    private lateinit var statusView: TextView

    private val selectionListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            updateStatus()
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {
            updateStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusView = findViewById(R.id.status)
        spinners = SPINNER_IDS.map { findViewById(it) }

        val symbols = Cell.entries.map { it.symbol }
        spinners.forEach { spinner ->
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, symbols)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
            spinner.onItemSelectedListener = selectionListener
        }

        updateStatus()
    }

    private fun readBoard(): List<Cell> =
        spinners.map { spinner ->
            val symbol = spinner.selectedItem as? String ?: Cell.EMPTY.symbol
            Cell.fromSymbol(symbol)
        }

    private fun updateStatus() {
        statusView.text = when (GameAnalyzer.analyze(readBoard())) {
            GameState.IN_PROGRESS -> ""
            GameState.X_WON -> getString(R.string.status_x_won)
            GameState.O_WON -> getString(R.string.status_o_won)
            GameState.DRAW -> getString(R.string.status_draw)
            GameState.INVALID -> getString(R.string.status_invalid)
        }
    }

    companion object {
        val SPINNER_IDS = listOf(
            R.id.spinner11, R.id.spinner12, R.id.spinner13,
            R.id.spinner21, R.id.spinner22, R.id.spinner23,
            R.id.spinner31, R.id.spinner32, R.id.spinner33
        )
    }
}
