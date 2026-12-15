# Tic Tac Toe (Assignment A1)

An Android app where two players play Tic Tac Toe on one device. It's assignment A1 of the course and is done by a pair.
- **What to build:** SPEC.md. Read it before you write code.
- **Who does what, and the A/B contract (model types and function signatures):** docs/TASKS.md. Code against the contract exactly; if it needs to change, stop and ask.
- **How we use git:** docs/GIT_WORKFLOW.md.

## Context
- This assignment uses lectures 1–4 only (see the lecture index below). Don't use anything from later lectures, such as ViewModel, Navigation, dependency injection, Room or Flow, unless the developer asks.
- Grading: the app works as described (60), the code is written the way it was taught in class (25), and SPEC.md, CLAUDE.md and REVIEW_LOG.md (15). Either partner may be asked to explain any line without the agent, and a pair that can't scores at most 50. So keep the code small, plain and explainable.
- Two developers work in parallel. Each runs their own Claude Code session on their own branch. Stay inside the task the developer gives you (see docs/TASKS.md). If a change needs a file the other partner's open task owns, stop and ask.

## Stack
- Kotlin, Jetpack Compose and Material 3, with one module: `app`.
- One Activity, `MainActivity`, which uses `setContent { }` and `enableEdgeToEdge()`.
- Versions live only in `gradle/libs.versions.toml`. Compose comes through the BOM.

## Commands
```
./gradlew assembleDebug
./gradlew test
./gradlew installDebug
```

## App structure
- **Game rules are pure Kotlin.** They go in a `game` package with no Android or Compose imports: the model types and pure functions such as "play a move" and "what is the result". Unit tests go in `app/src/test`.
- **UI is small, stateless composables** (board, cell, turn text, result with Play again). Each one takes values and lambdas and has `@ThemePreviews`.
- **One screen composable owns the game state.** It keeps the state in `rememberSaveable`, passes values down and receives events (`onCellClick`, `onPlayAgain`) up.
- **No ViewModel in A1.**

## Never
- XML layouts, `setContentView`, `findViewById`, View Binding, Fragments, AppCompat, Material 2
- Hard-coded versions, user-facing strings, colours or text sizes
- `package` or `uses-sdk` in the Manifest
- Anything not in SPEC.md: libraries, permissions, an AI opponent, online play, scores, settings, Firebase, Navigation
- Committing, pushing or merging without the developer's explicit approval (see Git rules)

## Kotlin rules (lecture 2)
- No `!!`. Handle the null or change the type.
- Models are data classes or enums. A game result is a sealed type (in progress, X wins, O wins, draw).
- Write the tests for the game rules before the implementation, and show them to the developer first.
- No GlobalScope, runBlocking or raw threads. This app needs no coroutines.

## UI rules (lecture 4)
- Colours, type and shapes come from `MaterialTheme` only. Spacing comes from `MaterialTheme.spacing`, and text has no fixed height.
- Every string goes in resources, in English and Hebrew.
- Use start/end, never left/right.
- Order modifiers as size, then clickable, then padding. Every tap target is at least 48 dp.
- Write small components, each with `@ThemePreviews` (light/dark, Hebrew/RTL, large font).
- Each cell has a content description from resources (for example "Row 1, column 2, X").
- The layout works in portrait and landscape: size the board from the smaller side of the screen.

## State rules (lectures 3–4)
- Before writing any state, say how long it must live.
- The board and whose turn it is must survive rotation and process death. Keep only the board (`List<Player?>`) in `rememberSaveable`; whose turn it is is computed from the board (see the Contract in docs/TASKS.md), never stored separately.
- `rememberSaveable` holds Bundle types only: primitives, String, enums and lists of these. Never save a custom class unless it has a Saver the developer approved.
- Derive the result from the board each time. Don't store it separately.
- No `mutableStateOf` without `remember`.

## Git rules (full process: docs/GIT_WORKFLOW.md)
- **Never commit to `main` or push to `main`.** Work on the current feature branch. If the current branch is `main`, stop and ask which branch to create.
- **Never commit or push until the developer says so in this session.** Before asking:
  1. Run `./gradlew assembleDebug` and `./gradlew test`.
  2. List the changed files with one line each on what changed and why.
  3. Flag anything that isn't in SPEC.md.
  4. Propose a commit message.
- One approval covers one commit or push. Ask again next time.
- Never force push, `reset --hard`, rebase or delete a branch without asking. Never merge a pull request: the other partner reviews and merges.
- Never commit `local.properties`, `google-services.json`, keystores, `build/` or the whole `.idea/` folder.
- Commit messages: a short subject in the imperative ("Add diagonal win check"), plus a body if it isn't obvious.
- Pull request descriptions cover:
  - what changed and which SPEC items it covers
  - how it was tested (commands and emulator checks)
  - where AI helped
  - any REVIEW_LOG entries added

## Done means
- It builds, the tests pass, and the developer ran it on the emulator.
- The acceptance checks in SPEC.md that this change touches pass, including rotation.
- You listed every changed file and flagged anything not in SPEC.md.
- If a mistake of yours was found, the developer has a REVIEW_LOG entry for it and a rule was added below.

## When unsure
Ask. Don't guess.

## Rules from review
<!-- Every REVIEW_LOG entry adds one line here. Append; don't rewrite rules above. -->
- Create a feature branch from local main with `git switch -c <name>` (no origin/...), and check `git status -sb` shows no upstream before the first push. (REVIEW_LOG 1)
- No dynamic colour: colours come only from our schemes in ui/theme/Color.kt. (REVIEW_LOG 2)
- In previews of clickable components, add `Modifier.focusProperties { canFocus = false }` so the first cell does not show a focus tint. Never in the component itself. (REVIEW_LOG 3)
- When testing the app, open it the same way a real user would — through the launcher, Recents, or Android Studio Run. Don't repeatedly use adb shell am start to open the same Activity. Before testing state restoration, make sure there is only one active copy of the screen. (REVIEW_LOG 4)
- Keep the Hebrew strings in both `values-he` and `values-iw` (same content, with a comment in each), and check Hebrew on the emulator, not only in previews. (REVIEW_LOG 5)
- Text inside a size-constrained box (a cell, a button, a chip) must not keep a fixed line height from the theme: set `lineHeight = TextUnit.Unspecified`. Check 200% font on a small phone in landscape before calling a component done. (REVIEW_LOG 6)

---

## Course: Agentic Android Development

This project follows a course on Android app development with an agentic approach. Each lecture has been distilled into a short reference file in `docs/lectures/`. Those notes are the standard for how I work: best practices, workflow, and things to avoid.

### Course overview
Modern Android development with an agentic approach. Topics: Kotlin and Jetpack Compose, MVVM and unidirectional data flow, navigation, local and remote data (Room, DataStore, Firebase), Coroutines and Flow, and device sensors (GPS, compass, gyroscope, accelerometer). Students work with an AI coding agent (Claude Code): they write specs and project rules, use Skills and Subagents, review and verify generated code, and write tests. The emphasis is engineering judgment: the student directs the agent, and fully understands and takes responsibility for every line of code submitted. I should work in a way that supports this: keep changes understandable and reviewable, explain non-obvious decisions, and never pass off code the student can't reason about.

### Learning outcomes
1. Use core Android platform components (Activity, Lifecycle, Intents, permissions, sensors).
2. Proficiency in Kotlin and Jetpack Compose UIs.
3. Design apps with MVVM: ViewModel, StateFlow, Repository pattern.
4. Work with local and remote data: Room, DataStore, Firebase (Auth, Firestore / Realtime Database).
5. Use Coroutines and Flow for async work and data streams.
6. Plan an app with a written spec and project rules, then build it with Claude Code using Skills and Subagents.
7. Review, test, and debug AI-generated code, and be able to explain and modify any of it without the agent.
8. Command the full process from spec to a working, tested app.

### How to use the lecture notes
- Before starting a task, read the lecture files below whose "Read when" trigger matches the task.
- Follow the Do and Don't lists and the workflow checklists in them.
- If a lecture note conflicts with an explicit instruction from the user, the user's instruction wins. Flag the conflict.
- If a lecture note conflicts with a project-specific section of this CLAUDE.md, the project-specific section wins.

### Lecture index

| # | File | Topic | Read when |
|---|------|-------|-----------|
| 1 | `docs/lectures/lecture-01-android-agentic-era.md` | Android in the agentic era: spec-first, CLAUDE.md, plan mode, first review checklist | Starting a project or feature; writing or reviewing CLAUDE.md/SPEC.md; editing Gradle files, the version catalog, the Manifest or MainActivity; reviewing any generated code |
| 2 | `docs/lectures/lecture-02-kotlin-for-reviewers.md` | Kotlin for reviewers: null safety, data classes, sealed types, lambdas, extensions, scope functions, errors as values, coroutines and dispatchers, kotlinx.serialization, Kotlin smell checklist, tests-first fix ladder | Writing or reviewing any Kotlin; models, state or result types; try/catch, JSON, dates; coroutines, `suspend`, scopes or dispatchers; adding Kotlin rules to CLAUDE.md; before implementing anything with edge cases |
| 3 | `docs/lectures/lecture-03-device-lifecycle-permissions.md` | The device: platform stack, sandbox, components, intents, Activity results, lifecycle, rotation and process death, runtime permissions, fused location, sensors, `LifecycleStartEffect`, lifecycle checklist, device matrix, debugging from Logcat | Anything touching the device (sensors, location, camera, permissions, intents, photo picker); editing `MainActivity`, lifecycle callbacks or the Manifest; deciding where to start/stop work in Compose; state that must survive rotation or process death; debugging a crash from Logcat; before calling a screen done |
| 4 | `docs/lectures/lecture-04-compose-ui-basics.md` | Compose UI basics: composables, Column/Row/Box, modifier order, dp vs sp, Material 3 components, theme (colour roles, typography, shapes, spacing CompositionLocal, dark mode), strings/plurals/Hebrew/RTL, mirrored icons, `@ThemePreviews`, tablet max width, intro to `remember`/`rememberSaveable`/keys/`derivedStateOf`, UI checklist, screenshot → component plan → preview ladder, configuration matrix | Building or reviewing any composable or screen; turning a mock/screenshot into UI; editing the theme, tokens, strings, icons or previews; choosing where UI state lives or writing a lazy list; before calling a component or screen done; adding UI or state rules to CLAUDE.md |
