# Task split (suggestion: edit freely)

Two partners: **A** = Shachar (game rules and state) and **B** = Omer (UI and theme).

The split follows the app's structure in CLAUDE.md, so the two of you rarely touch the same files. **Both partners must be able to explain every line**, including the other's code, so the cross-review in every PR is part of the job.

## Phase 0: together (before any code)
| ID | Task | Branch |
|----|------|--------|
| 0.1 | Read SPEC.md and fix anything you disagree with. Commit the docs to `main` (see docs/GIT_WORKFLOW.md). | `main` (one-time) |
| 0.2 | Create the Android Studio project, the GitHub repo and `.gitignore`. Check that it builds on both machines. | `chore/project-setup` |
| 0.3 | **Agree on the contract between A and B:** the model types and function signatures B's UI will call (for example `Player`, the board representation, a `GameResult` sealed type, `play(board, index)`, `resultOf(board)`). Write them down in a few lines at the bottom of this file. A implements them; B codes against them. | in this file |

## Phase 1: in parallel
**Partner A: game rules and state**
| ID | Task | Branch | Owns |
|----|------|--------|------|
| A1 | Model types (player, board, result) as data classes, enums and a sealed type. Unit tests first, covering: a win for each of the 8 lines, a draw, a filled cell, a move after the game is over, and turns alternating. Then the pure functions to make them pass. | `feature/game-rules` | `game/` package, `app/src/test/` |

**Partner B: UI and theme**
| ID | Task | Branch | Owns |
|----|------|--------|------|
| B1 | Theme: colours for X and O from the Material 3 colour roles, a spacing scale (`MaterialTheme.spacing`), and the `@ThemePreviews` annotation (light/dark, Hebrew/RTL, 200% font). | `feature/theme` | `ui/theme/` |
| B2 | Stateless components with previews: cell, board (sized from the smaller side of the screen), turn text, and result with a Play again button. Strings go in English and Hebrew, and every cell has a content description. Use dummy values in the previews until A1 is merged. | `feature/board-ui` | `ui/` components, `res/values*/strings.xml` |

## Phase 2: integration (after A1 and B2 are merged)
| ID | Owner | Task | Branch |
|----|-------|------|--------|
| A2 | A | The game screen: state in `rememberSaveable` (Bundle-safe types only), the result derived from the board, and events wired to the rule functions. Connect it to `MainActivity`. | `feature/game-screen` |
| A3 | A | Device matrix: rotation mid-game and after a win, Home and back, process death (`adb shell am kill`). Fix anything that resets. | `fix/...` if needed |
| B3 | B | Configuration matrix on the emulator: dark mode, Hebrew/RTL, 200% font, portrait and landscape, phone and tablet. Also check 48 dp tap targets. Fix layout issues. | `fix/...` if needed |

## Phase 3: submission
| ID | Owner | Task | Branch |
|----|-------|------|--------|
| S1 | B | `README.md`: how to run it, and a link to the 1–3 minute screen recording (not the video file). | `docs/readme` |
| S2 | A | Record the video: all three results, Play again, rotation mid-game, dark mode and Hebrew. Upload it and send the link to B. | none |
| S3 | both | Final pass: run every SPEC acceptance check on `main`, make sure REVIEW_LOG has at least 3 entries (aim for 4+), and run the explain-without-the-agent drill on each other's files. | `docs/...` if changes |
| S4 | both | Tag `a1`, push the tag, and both fill in the course AI declaration form. | `main` (tag only) |

## Throughout
- **Cross-review:** A reviews and merges B's PRs, and B does the same for A's.
- **REVIEW_LOG:** each of you aims for **at least 2** entries from your own tasks or reviews. That makes 4 or more total, and the brief requires 3.
- **CLAUDE.md:** each REVIEW_LOG entry adds a rule under "Rules from review", in the same PR.

## Contract (agreed at task 0.3 by A and B)
A implements this in the `game` package. B codes the UI against it. Change it only after both partners agree.

```kotlin
// package game — pure Kotlin, no Android or Compose imports
// Files: Player.kt, GameResult.kt, GameRules.kt (top-level functions, no `object`)

// Player.kt
enum class Player { X, O }

// Board: List<Player?> of size 9. null = empty cell.
// Index 0..8, index = row * 3 + col, row by row from the top:
//   0 1 2
//   3 4 5
//   6 7 8
// Row/column for content descriptions (1-based): row = index / 3 + 1, col = index % 3 + 1

// GameResult.kt
sealed interface GameResult {
    data class InProgress(val next: Player) : GameResult  // whose turn it is
    data class Win(val winner: Player) : GameResult       // "X wins" / "O wins"
    data object Draw : GameResult
}

// GameRules.kt
fun emptyBoard(): List<Player?>              // 9 nulls; used for a new game and Play again
fun resultOf(board: List<Player?>): GameResult
fun play(board: List<Player?>, index: Int): List<Player?>
```

Rules of the contract:
- **Whose turn is computed from the board, not stored.** X moves first, so equal counts of X and O → X's turn, otherwise O's. `resultOf` returns it as `InProgress(next)`. The only game state is the board.
- **`play` takes no player.** It works out whose turn it is from the board.
- **An illegal move returns the same board unchanged:** a filled cell, a game that is already over, or an index outside 0..8. No exceptions, no null.
- **No extras** beyond SPEC.md (e.g. no winning-line highlight, no scores).

What B's UI components receive:
| Component | Values | Events |
|-----------|--------|--------|
| Cell | `player: Player?`, `index: Int` | `onClick: () -> Unit` |
| Board | `board: List<Player?>` | `onCellClick: (Int) -> Unit` |
| Turn text | `player: Player` | – |
| Result + Play again | `result: GameResult` (or the winner) | `onPlayAgain: () -> Unit` |

The UI turns `Player` into text with string resources ("X"/"O" in English and Hebrew); the `game` package has no strings.
