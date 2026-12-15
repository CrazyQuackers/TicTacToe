package com.example.tictactoe.game

// The board is a square grid with GRID_SIZE rows and GRID_SIZE columns, stored row by row.
private const val GRID_SIZE = 3

fun emptyBoard(): List<Player?> = List(GRID_SIZE * GRID_SIZE) { null }

fun resultOf(board: List<Player?>): GameResult {
    val winner = winnerOf(board)
    if (winner != null) {
        return GameResult.Win(winner)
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

// The list index of the cell in this row and column (both start at 0).
private fun cellIndex(row: Int, column: Int): Int = row * GRID_SIZE + column

// The player who owns every one of these cells, or null if nobody does.
private fun lineOwner(board: List<Player?>, cells: List<Int>): Player? {
    val first = board[cells.first()]
    return if (first != null && cells.all { board[it] == first }) first else null
}

// Checks every row, every column and both diagonals.
private fun winnerOf(board: List<Player?>): Player? {
    val positions = 0 until GRID_SIZE
    val rows = positions.map { row -> positions.map { column -> cellIndex(row, column) } }
    val columns = positions.map { column -> positions.map { row -> cellIndex(row, column) } }
    val diagonalFromTopStart = positions.map { cellIndex(it, it) }
    val diagonalFromTopEnd = positions.map { cellIndex(it, GRID_SIZE - 1 - it) }

    val lines = rows + columns + listOf(diagonalFromTopStart, diagonalFromTopEnd)
    return lines.firstNotNullOfOrNull { line -> lineOwner(board, line) }
}
