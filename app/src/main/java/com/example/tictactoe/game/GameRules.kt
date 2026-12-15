package com.example.tictactoe.game

// The 8 lines that win: 3 rows, 3 columns, 2 diagonals (board indexes 0..8, row by row).
private val winningLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6),
)

fun emptyBoard(): List<Player?> = List(9) { null }

fun resultOf(board: List<Player?>): GameResult {
    for (line in winningLines) {
        val first = board[line[0]]
        if (first != null && board[line[1]] == first && board[line[2]] == first) {
            return GameResult.Win(first)
        }
    }
    if (board.all { it != null }) {
        return GameResult.Draw
    }
    // X moves first, so equal counts mean it is X's turn.
    val xCount = board.count { it == Player.X }
    val oCount = board.count { it == Player.O }
    val next = if (xCount == oCount) Player.X else Player.O
    return GameResult.InProgress(next)
}

fun play(board: List<Player?>, index: Int): List<Player?> {
    if (index !in board.indices || board[index] != null) {
        return board
    }
    val result = resultOf(board)
    if (result !is GameResult.InProgress) {
        return board
    }
    val newBoard = board.toMutableList()
    newBoard[index] = result.next
    return newBoard
}
