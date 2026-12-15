package com.example.tictactoe.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.tictactoe.R
import com.example.tictactoe.game.Player
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

// "X's turn" while the game is running. The sentence comes from a string with a placeholder.
@Composable
fun TurnText(
    player: Player,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.turn, playerLabel(player)),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@ThemePreviews
@Composable
private fun TurnTextPreview() {
    TicTacToeTheme {
        Surface {
            TurnText(
                player = Player.X,
                modifier = Modifier.padding(MaterialTheme.spacing.l),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun TurnTextOPreview() {
    TicTacToeTheme {
        Surface {
            TurnText(
                player = Player.O,
                modifier = Modifier.padding(MaterialTheme.spacing.l),
            )
        }
    }
}
