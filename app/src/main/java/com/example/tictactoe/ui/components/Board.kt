package com.example.tictactoe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import com.example.tictactoe.game.Player
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.ContentMaxWidth
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

// The 3x3 grid. `board` has 9 entries, row by row from the top (index = row * 3 + col).
// aspectRatio(1f) makes it the biggest square that fits the space the screen gives it,
// so it is sized by the smaller side: the width in portrait, the height in landscape.
@Composable
fun Board(
    board: List<Player?>,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.aspectRatio(1f),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
            ) {
                for (col in 0..2) {
                    val index = row * 3 + col
                    Cell(
                        player = board[index],
                        index = index,
                        onClick = { onCellClick(index) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

// A game in progress: X has played 3 times and O twice, so it is O's turn. Nobody has won.
private val sampleBoard: List<Player?> = listOf(
    Player.X, Player.O, Player.X,
    null, Player.X, Player.O,
    Player.O, null, null,
)

@ThemePreviews
@Composable
private fun BoardPreview() {
    TicTacToeTheme {
        Surface {
            Board(
                board = sampleBoard,
                onCellClick = {},
                // canFocus = false: the preview gives the first cell keyboard focus, which tints it darker.
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .padding(MaterialTheme.spacing.l)
                    .focusProperties { canFocus = false },
            )
        }
    }
}
