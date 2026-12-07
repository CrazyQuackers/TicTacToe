# Lecture 1: Android in the agentic era

## Summary
The student directs a coding agent (Claude Code) and owns every line it produces. The lecture covers the layers of a modern Android app, the build and run loop, how an agent works, and why the agent needs a written spec (`SPEC.md`) and project rules (`CLAUDE.md`). A one-sentence prompt gets plausible but wrong defaults: close the gaps in writing first. Supports outcomes 6, 7, 8.

## Core principles
- **Direct the AI, own your code.** The student decides what gets built, writes the spec, and sets the rules. Anything shipped must be explainable without the agent.
- **Context decides quality.** The agent only knows the prompt, the files it reads, and `CLAUDE.md`. Whatever is missing, it guesses fluently and plausibly.
- **Plausible is not right.** Every unspecified decision gets filled with the most common default, often old Android code. The fix is closing the gaps in writing, not clever prompt tricks.
- **A green build does not mean the app does what was wanted.** The agent can be confidently wrong at every step of its loop.

## Do
- Stack for this course: **Kotlin + Jetpack Compose + Material 3**, one `app` module unless told otherwise.
- Put every version in `gradle/libs.versions.toml` and reference it as `libs.something`. Use current stable versions, with the Compose BOM via `implementation(platform(libs.bom))`.
- Put all user-facing text in `strings.xml` (`stringResource(...)`), never hard-coded. This is also what makes Hebrew/RTL translation possible later.
- Use `ComponentActivity` with `setContent { ... }` and `enableEdgeToEdge()`. The UI is Kotlin; there is no `main()`, Android calls `onCreate`.
- Keep the Manifest minimal and justified: every permission needs a reason. `MAIN` + `LAUNCHER` intent filter, and `android:exported="true"` on an Activity with an intent filter.
- Work **spec first**: `SPEC.md` (goal, users, numbered testable must-haves, explicit **out of scope**, "done when") before any code.
- Use **plan mode** (Shift+Tab cycles permission modes): the agent reads and proposes, edits nothing. Review the plan like code, push back, then approve.
- Build in **small steps**, one requirement at a time, with a build after each.
- Verify with the three Gradle commands: `./gradlew assembleDebug`, `./gradlew installDebug`, `./gradlew test`.
- Ask for a tour of unfamiliar code, then **check 3 of its claims against the files** yourself.
- Be willing to delete wrong work rather than patch it. Wrong work is cheap with an agent.
- Verify agent claims about APIs against developer.android.com and code.claude.com/docs.

## Don't
- Don't use **XML layouts, `setContentView`, `findViewById`, view binding, Fragments, AppCompat, or Material 2** in a Compose project. These are the signs the agent ignored the stack.
- Don't hard-code version numbers in module build files. No `implementation("group:artifact:1.2.3")`.
- Don't add `package` or `uses-sdk` to the Manifest. Namespace and SDK levels live in `build.gradle.kts`. Old-trained agents still add them.
- Don't add anything outside the spec: no unrequested libraries, permissions, Firebase, login, maps, backend. Firebase also needs `google-services.json`, which must never be committed.
- Don't put UI, data and logic in one Activity.
- Don't show success without doing the work (e.g. a "Item added!" toast that saves nothing). This is invisible in a screenshot and only caught by reading code or testing behavior.
- Don't use legacy build setup (kapt plugin, old `compileSdk`/`targetSdk`).
- Don't let the agent guess. Where unsure, ask.
- Don't accept code you can't explain.

## Phone-specific review questions
Generated code tends to forget these. Later lectures teach the fixes (L = lecture number).
- Small screen and thumb targets: no desktop-sized layouts or tiny touch targets (L4).
- Loading, empty and offline states, not only the happy path (L8).
- State must survive rotation and process death (L3, L5).
- Permissions asked at the moment of need, not all at launch (L3).
- No listeners or polling that never stop (L3, L9).

## Review checklist (first version, grows every lecture)
1. Does it build? (`./gradlew assembleDebug`; a red build means nothing else counts yet.)
2. Does it run? Cold start on the emulator from a clean install: tap everything, rotate, press Home and come back.
3. Is it Compose? No XML layouts, no Fragments.
4. Are versions in the catalog, current, and none hard-coded?
5. Is it in scope: nothing not asked for?
6. Can I explain every line without the agent?
7. Does the diff do what the spec says?

## Workflow
**Prompt ladder for a new feature or app:**
1. PLAN (plan mode): "Read SPEC.md and CLAUDE.md. Propose a plan. Do not write code yet." Read it, push back (cut scope, fix order, ask what it assumed), then approve.
2. BUILD: implement requirement 1 only, then run `./gradlew assembleDebug`.
3. ITERATE: next requirements, build again, fix errors.
4. EXPLAIN: "List every file you changed and why. Flag anything that is not in SPEC.md." Then still verify the answer.

**Agent loop:** read, plan, edit, run, observe, repeat. Build output is feedback, so the agent can repair its own mistakes. The human stays in the loop.

**Four stages and what they become with an agent:**
- Define: `SPEC.md`, read before any code.
- Design: plan mode; the agent proposes, you push back.
- Develop: one requirement at a time, built and run.
- Maintain: every caught mistake becomes a `CLAUDE.md` rule.

**Review log loop:** every real finding becomes an entry in `REVIEW_LOG.md`, then a rule in `CLAUDE.md` so it doesn't repeat.
```
## N · Short title
Generated: what the agent produced
Why wrong: why it violates our stack/rules
Found by: which review question caught it
Fix: what was changed
Rule: the one line added to CLAUDE.md
```
Course asks for at least 4 entries in assignment 1 and at least 15 per team in the final project.

**Explain-without-the-agent drill:** open a file, explain each line aloud, mark lines you can't explain, ask the agent only about those lines ("Explain X line by line, as a code reviewer would. Then quiz me."), restate in your own words, check one claim in the official docs.

## What goes in a good CLAUDE.md
- Lives at the repo root, committed to git, loaded at the start of every session.
- Short and specific beats long and generic. Edit it constantly.
- Sections: what the app is (and "read SPEC.md before writing code"), stack and versions, build/test commands, **Never** list, **Done means**, **When unsure: ask, do not guess**.
- `/init` drafts one from the code. Treat it as a first draft and rewrite it.
- Every mistake caught in review becomes a new rule.

Reference shape (Lost & Found v0):
```
# Colman Lost & Found
Android app. The spec is SPEC.md. Read it before you write code.
## Stack
Kotlin 2.x, Jetpack Compose, Material 3. One module: app.
Versions only in libs.versions.toml.
## Commands
./gradlew assembleDebug
./gradlew test
## Never
- XML layouts, Fragments, AppCompat
- Material 2 components
- hard-coded versions or strings
- anything not in SPEC.md: libraries, permissions, Firebase
## Done means
- it builds and you ran it
- you listed every file you changed
## When unsure
Ask. Do not guess.
```

## What a good SPEC.md looks like
- One-sentence goal, one-line users, 3 or so **numbered, testable** must-haves, an explicit **Out of scope** line, and "Done when: it builds, runs, and you can explain it."
- No technology in the spec. That belongs in `CLAUDE.md`.
- Out of scope matters: it stops the login nobody asked for.

## Android basics worth remembering
- Layers: your app (Kotlin) → Jetpack Compose → Jetpack libraries (Lifecycle, Navigation, Room) → Android framework (Activity, Manifest, permissions) → ART on Linux. Review the top four. The framework layer is where agents get things subtly wrong.
- Build pipeline: Kotlin → bytecode → DEX (D8/R8) → APK/AAB → ART.
- Project files: `libs.versions.toml` (versions), `settings.gradle.kts` (modules), `app/build.gradle.kts` (SDKs, dependencies), `AndroidManifest.xml` (app identity, components, permissions), `MainActivity.kt` (entry point), `strings.xml` (user text).
- Android Studio windows used: Project (Android view), Device Manager, Running Devices, Build (read Gradle errors in full), Logcat (L3), Layout Inspector (L5). Claude Code runs in a terminal beside Studio.
- Scaffolding is Studio's job (the Empty Activity template already builds); features are the agent's job.

## Rules the student and I should follow
- AI use is fully allowed. Verify everything (build, run, test), cite where AI helped (in pull requests and the AI declaration form), and be able to explain any line without the agent.
- Assignment walkthroughs and the final defense ask for explanations without the agent.
- The final project is graded on the app and on the agent setup around it (spec, rules, skills, review process).

## When to consult
- Starting a new project or app: spec-first, rules file, plan mode.
- Writing or reviewing a `CLAUDE.md` or `SPEC.md`.
- Adding dependencies, editing Gradle files or the version catalog.
- Editing `AndroidManifest.xml` or `MainActivity`.
- Reviewing any generated code (use the review checklist).
- Whenever tempted to add something not in the spec.
