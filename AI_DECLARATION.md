# AI declaration (Assignment A1: tic-tac-toe)

**Partners:** Shachar (A: game rules and state) and Omer (B: UI and theme).
**Tool:** Claude Code, one session per task, each on their own branch.

## How we used AI
- **Spec first.** We wrote SPEC.md, CLAUDE.md and the task split in `docs/TASKS.md` ourselves. Claude Code worked from them and from the lecture notes in `docs/lectures/`.
- **Tests before code.** For the game rules the tests were written and shown to us first. The implementation came after.
- **Small branches and pull requests.** Every change went through a feature branch and a PR. The partner who did not write the change reviewed and merged it. Claude never committed, pushed or merged without our approval.

## Where AI helped

| Area | Partner | What Claude Code did | What we did |
|------|---------|----------------------|-------------|
| Game rules (`game/`, unit tests) | A | Drafted the tests, then the model types and the pure functions `emptyBoard`, `resultOf` and `play`. | Agreed the contract, reviewed the tests and code. |
| Game screen (`rememberSaveable`, `MainActivity`) | A | Wrote the screen composable that keeps only the board in `rememberSaveable` and derives the turn and the result. | Tested rotation and process death on the emulator. |
| Theme and `@ThemePreviews` | B | Wrote the color schemes, the spacing scale and the preview annotation. | Chose the colors and checked the previews. |
| Components (cell, board, turn text, result with Play again) | B | Wrote the stateless composables and the English and Hebrew strings. | Reviewed the code and checked the UI and the content descriptions. |
| Configuration matrix and fixes | B | Proposed fixes for the Hebrew strings and the clipped marks. | Ran dark mode, Hebrew/RTL, 200% font, landscape and tablet on the emulator. |
| README | B | Formatted the text. | Wrote the run steps and added the video link. |
| Git workflow | both | Ran the git commands. | Approved each commit, push and tag. |

## Mistakes the AI made (see `REVIEW_LOG.md`)
1. A new branch was created from `origin/main`, so it tracked `main` and a plain push could have gone there.
2. The theme used dynamic color, so our own color schemes were never used.
3. A preview showed a focus tint on the first cell and looked like a color bug.
4. During testing, Claude opened `MainActivity` several times with `adb shell am start`. The stacked copies made it look as if the saved state was lost.
5. The Hebrew strings in `values-he` were ignored on the emulator, which also needs `values-iw`.
6. The mark in a small cell was cut off at 200% font because of the theme's fixed line height.

Each mistake has a rule in the "Rules from review" section of `CLAUDE.md`.

## What we checked ourselves
- `./gradlew assembleDebug` and `./gradlew test` pass.
- We ran every acceptance check from SPEC.md on the emulator: three results, all winning lines, filled-cell and after-game taps, rotation, Home/kill/Recents, dark mode, Hebrew and 200% font.
- We each went through the other's files and explained them without the agent.

## Not AI
- The spec, the rules in `CLAUDE.md` and the decisions in review.
- Recording and uploading the demo video.
