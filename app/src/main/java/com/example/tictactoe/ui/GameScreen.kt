package com.example.tictactoe.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalConfiguration
import com.example.tictactoe.game.GameResult
import com.example.tictactoe.game.Player
import com.example.tictactoe.game.emptyBoard
import com.example.tictactoe.game.play
import com.example.tictactoe.game.resultOf
import com.example.tictactoe.ui.components.Board
import com.example.tictactoe.ui.components.ResultPanel
import com.example.tictactoe.ui.components.TurnText
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.ContentMaxWidth
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

// The only screen. It owns the game state: the board.
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    // Lives through rotation and process death (rememberSaveable); only Play again resets it.
    // A list of enums and nulls is a Bundle type, so no Saver is needed.
    var board by rememberSaveable { mutableStateOf(emptyBoard()) }

    GameContent(
        board = board,
        onCellClick = { index -> board = play(board, index) },
        onPlayAgain = { board = emptyBoard() },
        modifier = modifier,
    )
}

// Stateless: shows a board and reports taps. The result is worked out from the board, never stored.
@Composable
fun GameContent(
    board: List<Player?>,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = resultOf(board)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // The status (turn text, or result + button) is measured first and always fits.
    // The board gets weight(1f, fill = false): the space left over, as the biggest square that fits.
    if (isLandscape) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.l),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xl, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Board(
                board = board,
                onCellClick = onCellClick,
                modifier = Modifier.weight(1f, fill = false),
            )
            GameStatus(result = result, onPlayAgain = onPlayAgain)
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(MaterialTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xl, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GameStatus(result = result, onPlayAgain = onPlayAgain)
            Board(
                board = board,
                onCellClick = onCellClick,
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .weight(1f, fill = false),
            )
        }
    }
}

// "X's turn" while the game runs; the result and Play again once it is over.
@Composable
private fun GameStatus(
    result: GameResult,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (result) {
        is GameResult.InProgress -> TurnText(player = result.next, modifier = modifier)
        is GameResult.Win -> ResultPanel(winner = result.winner, onPlayAgain = onPlayAgain, modifier = modifier)
        GameResult.Draw -> ResultPanel(winner = null, onPlayAgain = onPlayAgain, modifier = modifier)
    }
}

// X has played 3 times and O twice, so it is O's turn.
private val inProgressBoard: List<Player?> = listOf(
    Player.X, Player.O, Player.X,
    null, Player.X, Player.O,
    null, null, null,
)

// X has the top row.
private val xWinsBoard: List<Player?> = listOf(
    Player.X, Player.X, Player.X,
    Player.O, Player.O, null,
    null, null, null,
)

// Full board, no line.
private val drawBoard: List<Player?> = listOf(
    Player.X, Player.O, Player.X,
    Player.X, Player.O, Player.O,
    Player.O, Player.X, Player.X,
)

@ThemePreviews
@Composable
private fun GameContentInProgressPreview() {
    TicTacToeTheme {
        Surface {
            GameContent(
                board = inProgressBoard,
                onCellClick = {},
                onPlayAgain = {},
                // canFocus = false: the preview gives the first cell keyboard focus, which tints it darker.
                modifier = Modifier.focusProperties { canFocus = false },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun GameContentXWinsPreview() {
    TicTacToeTheme {
        Surface {
            GameContent(
                board = xWinsBoard,
                onCellClick = {},
                onPlayAgain = {},
                modifier = Modifier.focusProperties { canFocus = false },
            )
        }
    }
}

@ThemePreviews
@Composable
private fun GameContentDrawPreview() {
    TicTacToeTheme {
        Surface {
            GameContent(
                board = drawBoard,
                onCellClick = {},
                onPlayAgain = {},
                modifier = Modifier.focusProperties { canFocus = false },
            )
        }
    }
}
