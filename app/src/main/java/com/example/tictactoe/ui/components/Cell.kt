package com.example.tictactoe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.example.tictactoe.R
import com.example.tictactoe.game.Player
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.ContentMaxWidth
import com.example.tictactoe.ui.theme.MinTouchTarget
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

// One square of the board. Stateless: it shows `player` and reports taps.
// It is always tappable; ignoring a filled cell is play()'s job (see the contract).
@Composable
fun Cell(
    player: Player?,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val row = index / 3 + 1
    val col = index % 3 + 1
    val mark = if (player == null) stringResource(R.string.cell_empty) else playerLabel(player)
    val description = stringResource(R.string.cell_description, row, col, mark)

    // Surface(onClick) gives the ripple, the button role and the click area in one.
    Surface(
        onClick = onClick,
        modifier = modifier
            .sizeIn(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .semantics { contentDescription = description },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Box(
            modifier = Modifier.padding(MaterialTheme.spacing.m),
            contentAlignment = Alignment.Center,
        ) {
            if (player != null) {
                Text(
                    text = playerLabel(player),
                    // No fixed line height: displayLarge's 64sp line box would stay big while the mark shrinks.
                    style = MaterialTheme.typography.displayLarge.copy(lineHeight = TextUnit.Unspecified),
                    fontWeight = FontWeight.Bold,
                    color = playerColor(player),
                    // The mark grows or shrinks to fill the cell, so it never clips at 200% font.
                    autoSize = TextAutoSize.StepBased(),
                    maxLines = 1,
                    // The cell's description already says the mark; don't read it twice.
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun CellPreview() {
    TicTacToeTheme {
        Surface {
            // Three equal square cells sharing the width, like one row of the board.
            Row(
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .padding(MaterialTheme.spacing.l),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
            ) {
                // canFocus = false: the preview gives the first cell keyboard focus, which tints it darker.
                val square = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .focusProperties { canFocus = false }
                Cell(player = null, index = 0, onClick = {}, modifier = square)
                Cell(player = Player.X, index = 1, onClick = {}, modifier = square)
                Cell(player = Player.O, index = 2, onClick = {}, modifier = square)
            }
        }
    }
}
