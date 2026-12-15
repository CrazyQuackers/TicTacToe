package com.example.tictactoe.game

sealed interface GameResult {
    data class InProgress(val next: Player) : GameResult
    data class Win(val winner: Player) : GameResult
    data object Draw : GameResult
}
