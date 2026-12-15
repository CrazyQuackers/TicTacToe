package com.example.tictactoe.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.tictactoe.R
import com.example.tictactoe.game.Player

// The one place that turns a Player into text and a colour.
@Composable
fun playerLabel(player: Player): String = when (player) {
    Player.X -> stringResource(R.string.player_x)
    Player.O -> stringResource(R.string.player_o)
}

// X is the tertiary role (red), O is the primary role (blue). See ui/theme/Color.kt.
@Composable
fun playerColor(player: Player): Color = when (player) {
    Player.X -> MaterialTheme.colorScheme.tertiary
    Player.O -> MaterialTheme.colorScheme.primary
}
