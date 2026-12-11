package com.example.tictactoe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.tictactoe.R
import com.example.tictactoe.game.Player
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

// The end of a game: "X wins" / "O wins" / "Draw" and the Play again button.
// `winner` is null for a draw.
@Composable
fun ResultPanel(
    winner: Player?,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m),
    ) {
        Text(
            text = if (winner == null) {
                stringResource(R.string.result_draw)
            } else {
                stringResource(R.string.result_win, playerLabel(winner))
            },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onPlayAgain) {
            Text(text = stringResource(R.string.play_again))
        }
    }
}

@ThemePreviews
@Composable
private fun ResultPanelXWinsPreview() {
    TicTacToeTheme {
        Surface {
            ResultPanel(
                winner = Player.X,
                onPlayAgain = {},
                // canFocus = false: the preview gives the button keyboard focus, which tints it.
                modifier = Modifier
                    .padding(MaterialTheme.spacing.l)
                    .focusProperties { canFocus = false },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ResultPanelOWinsPreview() {
    TicTacToeTheme {
        Surface {
            ResultPanel(
                winner = Player.O,
                onPlayAgain = {},
                modifier = Modifier
                    .padding(MaterialTheme.spacing.l)
                    .focusProperties { canFocus = false },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun ResultPanelDrawPreview() {
    TicTacToeTheme {
        Surface {
            ResultPanel(
                winner = null,
                onPlayAgain = {},
                modifier = Modifier
                    .padding(MaterialTheme.spacing.l)
                    .focusProperties { canFocus = false },
            )
        }
    }
}
