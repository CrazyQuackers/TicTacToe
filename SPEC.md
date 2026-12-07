# SPEC: Tic Tac Toe

**Goal:** Two people play Tic Tac Toe against each other on one Android phone.

**Users:** Two players sitting together, passing one phone back and forth.

## Must-haves
1. The screen shows a 3×3 board. Tapping an empty cell places the current player's mark there.
2. Player **X** always moves first. Then the turn alternates between X and O.
3. The screen always shows whose turn it is while the game is running.
4. Tapping a cell that's already filled does nothing. The turn doesn't change.
5. The game ends when a player has three in a row (a row, column or diagonal). It also ends when all 9 cells are filled with no winner. After that, the board accepts no more moves.
6. When the game ends, the screen shows the result: "X wins", "O wins" or "Draw". It also shows a **Play again** button.
7. **Play again** clears the board and starts a new game with X to move.
8. Rotating the phone mid-game keeps the board, the turn and the result. The same holds if the app is killed in the background and reopened from Recents.
9. In both portrait and landscape, the whole board, the turn or result text, and the button are visible and usable.

## Acceptance checks (on the emulator)
- Play a game X wins, a game O wins and a draw. Check that each shows the right result and Play again works.
- Win in a row, a column and both diagonals.
- Tap a filled cell, and tap the board after the game ends: nothing changes.
- Rotate mid-game and after the game ends: nothing resets.
- Mid-game: press Home, kill the app, then reopen it from Recents. The game is still there.
- Dark mode, Hebrew (right-to-left) and 200% font size: everything is readable and usable, and every cell is easy to tap.

## Out of scope
Playing against the computer, online or two-device play, player names, a score across games, timers, sounds, settings, login and saving games after the app is closed by the user.

## Done when
It builds, every must-have and acceptance check passes on the emulator, and both of us can explain every line without the agent.
