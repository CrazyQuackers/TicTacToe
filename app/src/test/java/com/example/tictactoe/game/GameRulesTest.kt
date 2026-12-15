package com.example.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Test

// Short names so each board below reads like the real 3x3 grid.
private val X = Player.X
private val O = Player.O
private val e: Player? = null

class GameRulesTest {

    // --- New game ---

    @Test
    fun emptyBoard_hasNineEmptyCells() {
        assertEquals(List(9) { null }, emptyBoard())
    }

    @Test
    fun emptyBoard_isXsTurn() {
        assertEquals(GameResult.InProgress(X), resultOf(emptyBoard()))
    }

    // --- Playing and turns ---

    @Test
    fun play_placesXOnTheChosenCellFirst() {
        val board = play(emptyBoard(), 4)
        val expected = listOf(
            e, e, e,
            e, X, e,
            e, e, e,
        )
        assertEquals(expected, board)
    }

    @Test
    fun turnsAlternate_XThenOThenX() {
        val afterX = play(emptyBoard(), 0)
        assertEquals(GameResult.InProgress(O), resultOf(afterX))

        val afterO = play(afterX, 1)
        assertEquals(O, afterO[1])
        assertEquals(GameResult.InProgress(X), resultOf(afterO))

        val afterX2 = play(afterO, 2)
        assertEquals(X, afterX2[2])
        assertEquals(GameResult.InProgress(O), resultOf(afterX2))
    }

    // --- Wins: all 8 lines ---

    @Test
    fun win_topRow() {
        val board = listOf(
            X, X, X,
            O, O, e,
            e, e, e,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_middleRow() {
        val board = listOf(
            O, O, e,
            X, X, X,
            e, e, e,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_bottomRow() {
        val board = listOf(
            O, O, e,
            e, e, e,
            X, X, X,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_leftColumn() {
        val board = listOf(
            X, O, e,
            X, O, e,
            X, e, e,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_middleColumn() {
        val board = listOf(
            O, X, e,
            O, X, e,
            e, X, e,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_rightColumn() {
        val board = listOf(
            O, e, X,
            O, e, X,
            e, e, X,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_diagonalTopStartToBottomEnd() {
        val board = listOf(
            X, O, e,
            O, X, e,
            e, e, X,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_diagonalTopEndToBottomStart() {
        val board = listOf(
            O, O, X,
            e, X, e,
            X, e, e,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    @Test
    fun win_OCanWin() {
        val board = listOf(
            X, X, O,
            e, X, O,
            e, e, O,
        )
        assertEquals(GameResult.Win(O), resultOf(board))
    }

    // --- Draw ---

    @Test
    fun draw_fullBoardWithNoLine() {
        val board = listOf(
            X, O, X,
            X, O, O,
            O, X, X,
        )
        assertEquals(GameResult.Draw, resultOf(board))
    }

    @Test
    fun win_onTheLastMoveIsAWinNotADraw() {
        val board = listOf(
            X, O, X,
            O, X, O,
            O, X, X,
        )
        assertEquals(GameResult.Win(X), resultOf(board))
    }

    // --- Illegal moves return the same board ---

    @Test
    fun play_onFilledCell_changesNothing() {
        val board = listOf(
            X, e, e,
            e, e, e,
            e, e, e,
        )
        assertEquals(board, play(board, 0))
        assertEquals(GameResult.InProgress(O), resultOf(play(board, 0)))
    }

    @Test
    fun play_afterAWin_changesNothing() {
        val board = listOf(
            X, X, X,
            O, O, e,
            e, e, e,
        )
        assertEquals(board, play(board, 5))
    }

    @Test
    fun play_afterADraw_changesNothing() {
        val board = listOf(
            X, O, X,
            X, O, O,
            O, X, X,
        )
        for (index in 0..8) {
            assertEquals(board, play(board, index))
        }
    }

    @Test
    fun play_indexOutsideTheBoard_changesNothing() {
        val board = emptyBoard()
        assertEquals(board, play(board, -1))
        assertEquals(board, play(board, 9))
    }
}
