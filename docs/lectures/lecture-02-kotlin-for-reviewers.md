# Lecture 2: Kotlin for reviewers

## Summary
Most Kotlin in the project will be written by the agent and approved by the student, so the skill is reading Kotlin fast and critically, not typing it. The lecture covers the Kotlin that shows up in every agent diff (val/var, null safety, classes, data classes, properties, sealed types, lambdas, collections, extension functions, scope functions, `object`), then exceptions, errors as values, coroutines and dispatchers, and JSON with kotlinx.serialization. A vague prompt ("parse a JSON list of found items and return the newest") compiles and runs, but it is full of smells. The fix: ask the agent to explain and offer alternatives first, write tests first as the spec, and put Kotlin rules in `CLAUDE.md`. Supports outcomes 2, 5, 6, 7.

## Core principles
- **Review habit #2, for every line of Kotlin:** *What if it is null? What if it throws? Which thread runs it?* (Habit #1 from lecture 1, which still applies: does it build, does it run, can I explain it.)
- **Compiling is not correct.** Kotlin can make bad states unrepresentable (non-null types, `Instant`, sealed results, data classes with `val`). The agent only uses these tools when the prompt, the tests or the rules ask for them.
- **Settle claims with a test, not an argument.** When the agent claims something about behavior, have it write a small unit test and run it.
- **Review the `git diff`, not the agent's description of its changes.** Commit before you prompt, so the diff shows exactly what changed.
- **Never accept the agent's first design by default.** Ask for two designs with trade-offs, then choose.

## Do
- **val by default.** `var` only when the value really changes; every `var` in review is a question: why does it change, and who changes it? Remember that `val` is a read-only *reference*, not a deep constant: a `val` can hold a `MutableList`.
- **Nulls:** use `?:` (default), `?.` (null stays null), early `if (x == null) return` (then smart cast), `x?.let { }`. Make a type non-null if the value can never be missing.
- **Classes:** primary constructor with `val` properties; default and named arguments instead of overloads or builders. Classes are final by default. Prefer an interface to `open`.
- **Models are data classes** with `val`s (equals/hashCode by value, `toString`, `copy` instead of mutation).
- **States are sealed types** (`sealed interface` with `data object` for cases without data and `data class` for cases with data). `when` over them has **no `else`**, so a new case breaks the build wherever it isn't handled.
- **Backing property** for state: `private val _items = mutableListOf<...>()` plus `val items: List<...> get() = _items`. The same pattern comes back as `StateFlow` in lecture 7.
- **Lambdas:** the function type reads like a signature (`(String) -> Boolean`). The trailing lambda goes outside the parentheses. Name the parameter when `it` is unclear. A stored lambda (like Compose `onClick`) runs when it is called, not when it is created.
- **Collections:** pipelines like `filter → sortedBy → take → map` (empty in, empty out). Use `firstOrNull`/`maxByOrNull` and handle the null.
- **Extension functions** to add helpers to types you don't own. They are resolved **statically by the declared type** and can't see private members.
- **Scope functions**, one at a time: `x?.let { }` for null checks, `apply` to configure and return an object, `also` for side effects (logging). Read top to bottom.
- **`object`** only for constants and pure stateless helpers. **`companion object`** for factories and constants on a class.
- **Errors:** catch only the specific exception you can handle (`DateTimeParseException`, `FileNotFoundException`) and do something meaningful with it. When failures have names, return them as values: a **sealed result** (e.g. `Ok / Empty / Malformed`). Kotlin `Result`/`runCatching` is fine for quick wrapping outside coroutines.
- **Coroutines:** every coroutine has an owner scope (structured concurrency). Pass a `CoroutineScope` in, or use `viewModelScope`/`lifecycleScope` (lecture 7). Use `coroutineScope { }` to wait for child coroutines.
- **Dispatchers:** `Main` for UI and taps; `IO` for files, network and database; `Default` for CPU work (parsing, sorting big lists). Use `withContext(Dispatchers.IO) { }` to move blocking work off the caller's thread. Use `async { }` + `awaitAll()` only for real parallel work.
- **Cancellation:** in a coroutine, if you must catch broadly, catch `CancellationException` first and rethrow it.
- **JSON via kotlinx.serialization:** `@Serializable data class`, `@SerialName("snake_case")` for keys, defaults for optional fields (`val place: String? = null`), `Json { ignoreUnknownKeys = true }`, `json.decodeFromString<List<Dto>>(text)`. Add the plugin and library to the version catalog with versions that match the project's Kotlin.
- **Time is `java.time.Instant`**, never a String. (With minSdk 26 or higher, which includes the course's 31, no desugaring is needed.)
- **Tests are the spec:** write the expected behavior as plain-language examples, have the agent write the tests first, and check that **every assert matches your words** before any implementation. New tests should be red before the code exists.
- Make prompts that create code precise: exact names, exact fields, and "nothing else". A vague prompt adds fields, annotations and helpers you didn't ask for.
- Check language claims against kotlinlang.org/docs.

## Don't
- **No `!!`.** It means "crash here if I'm wrong". Handle the null or change the type. Treat `lateinit` with the same suspicion: it crashes if the value is never set.
- No Java-style classes with getters and setters, and no "everything nullable" fields.
- No `var` in a data class. Mutating it after it goes into a set or map breaks lookup, because the hash changes.
- Don't call `open` members from a constructor or initializer. The base class reads them before the subclass sets them.
- No `catch (e: Exception)` that swallows, only logs, or returns `null`. It hides real bugs, and inside a coroutine it swallows cancellation. An empty `catch` is never OK.
- No `runCatching` inside coroutines unless `CancellationException` is rethrown.
- No **`GlobalScope`** (no owner, so nothing cancels it), no **`runBlocking`** in app code, no raw `Thread`.
- Don't assume `suspend` means background. `suspend` alone moves nothing: `Thread.sleep` or `readText()` inside it still blocks the caller.
- No `async { ... }.await()` immediately: that is `withContext` with extra steps. No blocking IO on `Dispatchers.Default`.
- No UI updates from a background thread. On Android, the UI may only change on the main thread.
- No scope-function soup: nested `let`/`run`/`apply` with `it`/`this` changing meaning, `this@label`, or several nested `it`s.
- No `object` holding mutable state (global state: any caller changes it and tests interfere with each other), and never an `object` holding a `Context` (memory leak, lecture 3).
- No expensive work in a custom getter. It runs on every read.
- Don't expose a mutable collection, and don't expose a copy taken once (it goes stale).
- No `.first()`/`.single()` on lists that can be empty.
- Don't store or compare dates as strings. Alphabetical order only matches time order for one exact format.
- No hand-rolled `JSONObject`/`JSONArray` (org.json) or Gson when kotlinx.serialization is set up. org.json is part of Android and fails in local unit tests with "Method not mocked".
- **Don't add the `kotlin-android` plugin on AGP 9.** AGP 9 has Kotlin built in and fails with it. (This adds to lecture 1's Gradle rules.)
- Don't let the agent weaken a test to make it pass, and don't take "it works" as done.

## Kotlin smell checklist (8 checks)
Run these against every diff. Each finding gets a line number.
1. `!!` or `lateinit` used to silence the compiler
2. Java-style classes, getters, setters
3. `catch (e: Exception)` that swallows or only logs
4. `GlobalScope`, `runBlocking` or a raw `Thread`
5. Scope-function soup
6. Dates as strings, or compared as strings
7. Mutable shared state: a `var` or mutable collection in an `object`
8. Hand-rolled JSON (`JSONObject`) when a serializer is set up

## Review checklist (adds to lecture 1's items 1-7)
8. Does `./gradlew test` pass? Open the test report (`app/build/reports/tests/testDebugUnitTest/index.html`) and check that nothing was skipped. Don't just look for "BUILD SUCCESSFUL".
9. For every line of Kotlin: what if it is null, what if it throws, which thread runs it?
10. No `!!`.
11. No swallowed exceptions: every `catch` names what it handles and does something about it.
12. Run the 8-point Kotlin smell checklist on the diff.
13. Are edge cases covered by tests: empty input, missing fields, malformed data, ties?
14. Does each test check what the spec sentence says (not a weakened version)?

## The six decisions a one-line prompt hides
For any "parse/load X and return Y" task, decide these before prompting. Otherwise the agent decides them silently:
1. **Parser:** the configured serializer, or something hand-rolled?
2. **Types:** `Instant` or String dates? An existing model or a new class?
3. **Missing fields:** crash, skip the item, or use a default? (One bad item must not lose the whole list.)
4. **Errors:** null, empty list, exception, or a sealed result?
5. **Threading:** which thread reads the file?
6. **Tests:** which ones exist, and do they cover the bad records in the real data?

## Workflow
**Before prompting:** `git init` / commit, so `git diff` shows exactly what the agent changed. Review that diff after every prompt.

**Use the agent as a tutor before an author:** ask questions about code ("for every `var`, could it be a `val`?", "find every `!!` and `lateinit` and explain what happens if the value is missing") with "Change no files". Then check its answers against the file yourself.

**The fix ladder (for code the agent already wrote, or a new task):**
1. EXPLAIN (ask): "Explain the function you wrote line by line as a code reviewer. List every assumption it makes about the input." The assumptions list is a ready-made test list. Check which ones the real data breaks.
2. ALTERNATIVES (plan mode): "Give me two designs for its error handling, with trade-offs. Do not write code." You choose.
3. TESTS FIRST (edit): "Use design B. Write the tests first and show them to me. Then make them pass. Run `./gradlew test`." Stop and read every assert before you let it implement.
4. RULES CHECK (ask): "List every line you changed that differs from the Kotlin rules in CLAUDE.md." Then read the diff yourself anyway: the agent grading its own homework is not a review.

This adds to lecture 1's PLAN → BUILD → ITERATE → EXPLAIN ladder with explicit alternatives and tests-first steps.

**Try to break it:** add tests with the real data file and unseen cases (missing field, malformed value, a tie, empty input). Tell the agent: "Do not change the code unless a test fails, and tell me if one does." Then: "For each test, point me to the line that handles that case", and open each line yourself. Ties need a decided behavior, documented by a test.

**Show the diff before applying** for refactors and build changes ("Show me the diff before applying it, then run `./gradlew test`").

**Explain without the agent:** pair drill. One partner explains the function line by line with no agent and no notes. The other asks "Why not `!!` here? What if the list is empty? Which thread runs this? What happens to the item with a missing field?" Lines you get stuck on are homework. Use the agent as an examiner: "Quiz me on X: five questions, one at a time. Wait for my answer and tell me if it is right."

**Review log:** every real finding becomes a `REVIEW_LOG.md` entry (format from lecture 1). Write it in your own words; the agent only formats it. "Found by" should name the checklist number. Example:
```
## 2 · Swallowed parse errors
Generated:  catch (e: Exception) { return null } in parseNewest
Why wrong:  a bad file, a missing field and a bug all become "no items"
Found by:   Kotlin smell checklist #3
Fix:        ParseResult with Malformed and Empty, a test for each
Rule:       CLAUDE.md Kotlin rules: errors are values or specific exceptions, never swallowed
```

**Commit at the end** with a message that says what is in it, so the next session starts from a clean, known state.

## Kotlin rules for CLAUDE.md
Each rule is a smell-checklist item turned into an instruction. Keep the rules short, concrete and checkable:
```
## Kotlin rules
- No `!!`. Handle the null or change the type.
- Models are data classes; states are sealed.
- Errors are values or specific exceptions, never swallowed.
- No GlobalScope, runBlocking or raw threads.
- JSON via kotlinx.serialization only.
- Time is java.time.Instant, never a String.
```
When the agent adds rules, it should append them, not rewrite existing ones. Check the diff.

## Quick reference
| Scope fn | Object as | Returns | Use for |
|---|---|---|---|
| `let` | `it` | lambda result | null check: `x?.let { }` |
| `run` | `this` | lambda result | compute with an object |
| `with` | `this` | lambda result | several calls on one object |
| `apply` | `this` | the object | configure, then return it |
| `also` | `it` | the object | side effect: log, check |

| Builder | Use |
|---|---|
| `withContext(d) { }` | switch dispatcher for one block and return its value |
| `async { }` + `awaitAll()` | parallel work that returns values |
| `launch { }` | fire work in an owned scope; no result |

- Main thread draws a frame about every 16 ms (60 Hz). Block it and frames drop; after about 5 s, Android shows "App isn't responding".
- Structured concurrency: cancel the parent and all children are cancelled. The parent waits for its children. A child's error reaches the parent.
- Cancellation is a `CancellationException` thrown at the next suspension point. If you swallow it, the work keeps running.

## When to consult
- Reviewing any agent-written Kotlin (run the three questions and the 8-point smell checklist).
- Writing models, state types, or error/result types.
- Anything involving coroutines, `suspend`, dispatchers, scopes or cancellation.
- Writing `try/catch` or `runCatching`, or parsing JSON, files or dates.
- Adding kotlinx.serialization or other Kotlin build plugins.
- Adding or reviewing the Kotlin rules section of `CLAUDE.md`.
- Before asking the agent to implement anything with edge cases (write the tests first).
