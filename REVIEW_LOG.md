# Review log

Things the agent got wrong, how we noticed, and how we fixed them.
The brief requires **at least 3** entries; aim for 4 or more.

Rules for this file:
- Write each entry in your own words when you find the mistake, not at the end. The agent may only format it.
- "Found by" names the check that caught it: a review checklist number from `docs/lectures/`, a test, an acceptance check in SPEC.md, or a partner's PR review.
- Every entry ends with a rule that was added to CLAUDE.md, so the mistake doesn't happen again.
- Put your initials in the title so it's clear who found it.

Template:

```
## N · Short title (initials)
Generated: what the agent produced (file and line or a short snippet)
Why wrong: which spec item, rule or lecture practice it breaks
Found by: the check, test or review that caught it
Fix: what we changed
Rule: the line added to CLAUDE.md
```

---

<!-- Entries go below this line, numbered in order. -->

## 1 · New branch tracked main (O.K.)
Generated: git checkout -b feature/theme origin/main, so feature/theme tracked origin/main
Why wrong: a plain `git push` could go to main; CLAUDE.md Git rules: never push to main
Found by: git status -sb after creating the branch showed "feature/theme...origin/main"
Fix: git branch --unset-upstream; first push with git push -u origin feature/theme
Rule: Create a feature branch from local main with `git switch -c <name>` (no origin/...), and check `git status -sb` shows no upstream before the first push.

## 2 · Dynamic colour hid our theme (O.K.)
Generated: Theme.kt: dynamicColor = true with an SDK_INT >= S branch
Why wrong: minSdk is 31, so the branch is always true; our colour schemes were dead code and X/O would get wallpaper colours
Found by: lecture 4 theme checklist - turn dynamic colour off for a branded app
Fix: removed dynamicColor and the branch; the theme picks LightColorScheme or DarkColorScheme only
Rule: No dynamic colour: colours come only from our schemes in ui/theme/Color.kt.

## 3 · Preview showed a focus tint on the first cell (O.K.)
Generated: CellPreview with three clickable cells and nothing to stop focus
Why wrong: the preview gave the first cell keyboard focus, so it looked darker than the others and the preview seemed to show a colour bug (lecture 4: do not trust a preview, and every component needs a clean @ThemePreviews)
Found by: looking at the Cell previews in Android Studio, including interactive mode
Fix: Modifier.focusProperties { canFocus = false } on the cells in the previews only; the real Cell keeps its focus indication
Rule: In previews of clickable components, add `Modifier.focusProperties { canFocus = false }` so the first cell does not show a focus tint. Never in the component itself.

## 4 · Test launches stacked copies of the screen (S.M)
Generated: While testing the app, Claude opened the MainActivity multiple times using adb shell am start.
Why it was wrong: Each command opened another copy of the screen instead of reusing the existing one. We ended up with 4 MainActivity instances stacked on top of each other. When pressing Back or reopening the app, an older empty screen sometimes appeared, making it look like the game had lost its saved state. The actual rememberSaveable implementation was working correctly.
Found by: During the SPEC 8 test (Home → kill app → reopen from Recents), the board appeared empty. We checked dumpsys activity activities and found 4 Activity instances in the same task.
Fix: We force-stopped the app, opened it once from the launcher, and repeated the test. This time the board was restored correctly.
Rule: When testing the app, open it the same way a real user would — through the launcher, Recents, or Android Studio Run. Don't repeatedly use adb shell am start to open the same Activity. Before testing state restoration, make sure there is only one active copy of the screen.