# Tic Tac Toe

An Android app where two people play Tic Tac Toe on one phone, passing it back and forth. Assignment A1 of the course *Agentic Android Development*.

## Demo video

[Screen recording (1–3 minutes)](https://drive.google.com/file/d/1EZiArGThku6HO1KhiKvvMIQb56bX5aaC/view?usp=sharing)

It shows gameplay, Play again, rotation mid-game, dark mode, Hebrew, and 200% font size.
Please note that the recording was done in the Android Studio emulator and thus the performance is relatively slow.

## How to play
- X always moves first, then the turn alternates.
- Tap an empty cell to place your mark. Tapping a filled cell does nothing.
- The game ends with three in a row or a full board. The screen then shows "X wins", "O wins" or "Draw", and a **Play again** button that starts a new game with X to move.
- The game survives rotation and being killed in the background (reopen it from Recents).
- English and Hebrew (right-to-left), light and dark mode.

## Requirements
- Android Studio (a recent version that supports AGP 9.5)
- The JDK bundled with Android Studio (Gradle uses it automatically)
- An emulator or phone running Android 12 (API 31) or newer

## How to run
1. Clone the repo and open the folder in Android Studio. Let Gradle sync finish.
2. Pick an emulator or a connected phone in the device list.
3. Press **Run** (the green triangle).

Or from a terminal in the project folder (use `gradlew.bat` instead of `./gradlew` on Windows Command Prompt):
```
./gradlew assembleDebug     # build
./gradlew test              # run the unit tests
./gradlew installDebug      # install on the running emulator or connected phone
```
Then open **TicTacToe** from the launcher.

## Project layout
- `app/src/main/java/com/example/tictactoe/game/` – the game rules: pure Kotlin, no Android imports.
- `app/src/main/java/com/example/tictactoe/ui/` – the game screen, which owns the state, and the small stateless components in `ui/components/`.
- `app/src/main/java/com/example/tictactoe/ui/theme/` – colours, typography and spacing.
- `app/src/test/` – unit tests for the game rules.

## Project documents
- [SPEC.md](SPEC.md) – what the app must do and the acceptance checks.
- [CLAUDE.md](CLAUDE.md) – the rules the AI agent follows in this project.
- [REVIEW_LOG.md](REVIEW_LOG.md) – mistakes found in review and the rules they led to.
- [docs/TASKS.md](docs/TASKS.md) and [docs/GIT_WORKFLOW.md](docs/GIT_WORKFLOW.md) – the task split and how we use git.
