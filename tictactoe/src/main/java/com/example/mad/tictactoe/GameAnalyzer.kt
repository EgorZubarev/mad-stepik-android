package com.example.mad.tictactoe

import kotlin.math.abs

enum class Cell(val symbol: String) {
    EMPTY(""),
    O("0"),
    X("X");

    companion object {
        fun fromSymbol(symbol: String): Cell =
            entries.firstOrNull { it.symbol == symbol }
                ?: throw IllegalArgumentException("Unknown symbol: '$symbol'")
    }
}

enum class GameState {
    IN_PROGRESS,
    X_WON,
    O_WON,
    DRAW,
    INVALID
}

object GameAnalyzer {

    val LINES: List<IntArray> = listOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )

    fun analyze(board: List<Cell>): GameState {
        require(board.size == 9) { "Board must contain 9 cells, got ${board.size}" }

        val xCount = board.count { it == Cell.X }
        val oCount = board.count { it == Cell.O }

        if (abs(xCount - oCount) > 1) return GameState.INVALID

        val xWins = hasLine(board, Cell.X)
        val oWins = hasLine(board, Cell.O)

        return when {
            xWins && oWins -> GameState.INVALID
            // победитель ходил последним
            xWins -> if (xCount >= oCount) GameState.X_WON else GameState.INVALID
            oWins -> if (oCount >= xCount) GameState.O_WON else GameState.INVALID
            xCount + oCount == 9 -> GameState.DRAW
            else -> GameState.IN_PROGRESS
        }
    }

    fun hasLine(board: List<Cell>, player: Cell): Boolean =
        LINES.any { line -> line.all { board[it] == player } }
}
