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

## Contract (fill in at task 0.3)
```
// e.g.
// enum class Player { X, O }
// board: List<Player?> of size 9, index = row * 3 + col   (or a 9-char String)
// sealed interface GameResult { InProgress(next: Player), Win(winner: Player), Draw }
// fun play(board, index): new board, or the same board if the move is illegal
// fun resultOf(board): GameResult
```
