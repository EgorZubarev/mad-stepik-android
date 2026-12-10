package com.example.mad.tictactoe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameAnalyzerTest {

    private fun board(vararg rows: String): List<Cell> {
        require(rows.size == 3 && rows.all { it.length == 3 })
        return rows.joinToString("").map { ch ->
            when (ch) {
                'X' -> Cell.X
                '0' -> Cell.O
                '.' -> Cell.EMPTY
                else -> throw IllegalArgumentException("Unexpected char '$ch'")
            }
        }
    }

    private fun assertState(expected: GameState, vararg rows: String) =
        assertEquals(expected, GameAnalyzer.analyze(board(*rows)))

    @Test
    fun emptyBoardIsInProgress() = assertState(GameState.IN_PROGRESS, "...", "...", "...")

    @Test
    fun oneCrossIsInProgress() = assertState(GameState.IN_PROGRESS, "X..", "...", "...")

    @Test
    fun twoCrossesWithoutZeroAreInvalid() = assertState(GameState.INVALID, "XX.", "...", "...")

    @Test
    fun crossWinsOnBothDiagonals() = assertState(GameState.X_WON, "X0X", "0X0", "X0X")

    @Test
    fun zeroWinsOnFirstColumn() = assertState(GameState.O_WON, "00X", "0X0", "0XX")

    @Test
    fun fullBoardWithoutLineIsDraw() = assertState(GameState.DRAW, "00X", "XX0", "0X0")

    @Test
    fun zeroMayMoveFirst() = assertState(GameState.IN_PROGRESS, "...", ".0.", "...")

    @Test
    fun bothPlayersWithLineAreInvalid() = assertState(GameState.INVALID, "XXX", "000", "...")

    @Test
    fun winnerWithFewerMarksIsInvalid() = assertState(GameState.INVALID, "XXX", "00.", "00.")

    @Test
    fun twoLinesOfOnePlayerAreValid() = assertState(GameState.X_WON, "XXX", "X00", "X00")

    @Test
    fun winOnLastMoveIsNotDraw() = assertState(GameState.O_WON, "0X0", "X0X", "X00")

    @Test(expected = IllegalArgumentException::class)
    fun wrongBoardSizeIsRejected() {
        GameAnalyzer.analyze(List(8) { Cell.EMPTY })
    }

    // все 3^9 расстановок против перебора партий
    @Test
    fun matchesExhaustiveGameSearch() {
        val reachable = HashMap<List<Cell>, GameState>()
        play(MutableList(9) { Cell.EMPTY }, Cell.X, reachable, HashSet())
        val onlyCrossFirst = HashMap<List<Cell>, GameState>()
        play(MutableList(9) { Cell.EMPTY }, Cell.X, onlyCrossFirst, HashSet())
        play(MutableList(9) { Cell.EMPTY }, Cell.O, reachable, HashSet())

        assertEquals(5478, onlyCrossFirst.size)

        val mismatches = mutableListOf<String>()
        val cells = Cell.entries
        for (code in 0 until 19683) {
            var rest = code
            val position = List(9) { cells[rest % 3].also { rest /= 3 } }
            val expected = reachable[position] ?: GameState.INVALID
            val actual = GameAnalyzer.analyze(position)
            if (expected != actual) {
                mismatches += position.joinToString("") { it.symbol.ifEmpty { "." } } +
                    " expected=$expected actual=$actual"
            }
        }
        assertTrue(
            "Mismatches: ${mismatches.size}\n" + mismatches.take(20).joinToString("\n"),
            mismatches.isEmpty()
        )
    }

    private fun play(
        board: MutableList<Cell>,
        toMove: Cell,
        result: MutableMap<List<Cell>, GameState>,
        visited: MutableSet<Pair<List<Cell>, Cell>>
    ) {
        val position = board.toList()
        if (!visited.add(position to toMove)) return

        val winner = referenceWinner(position)
        val state = when {
            winner == Cell.X -> GameState.X_WON
            winner == Cell.O -> GameState.O_WON
            position.none { it == Cell.EMPTY } -> GameState.DRAW
            else -> GameState.IN_PROGRESS
        }
        result[position] = state
        if (state != GameState.IN_PROGRESS) return

        val next = if (toMove == Cell.X) Cell.O else Cell.X
        for (i in 0 until 9) {
            if (board[i] == Cell.EMPTY) {
                board[i] = toMove
                play(board, next, result, visited)
                board[i] = Cell.EMPTY
            }
        }
    }

    private fun referenceWinner(b: List<Cell>): Cell? {
        fun at(row: Int, col: Int) = b[row * 3 + col]
        val lines = mutableListOf<List<Cell>>()
        for (i in 0..2) {
            lines += (0..2).map { at(i, it) }
            lines += (0..2).map { at(it, i) }
        }
        lines += (0..2).map { at(it, it) }
        lines += (0..2).map { at(it, 2 - it) }
        return lines.firstOrNull { line -> line[0] != Cell.EMPTY && line.all { it == line[0] } }?.get(0)
    }
}
