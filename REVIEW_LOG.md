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

## 4 · Test launches stacked copies of the screen (S.M.)
Generated: While testing the app, Claude opened the MainActivity multiple times using adb shell am start.
Why wrong: Each command opened another copy of the screen instead of reusing the existing one. We ended up with 4 MainActivity instances stacked on top of each other. When pressing Back or reopening the app, an older empty screen sometimes appeared, making it look like the game had lost its saved state. The actual rememberSaveable implementation was working correctly.
Found by: During the SPEC 8 test (Home → kill app → reopen from Recents), the board appeared empty. We checked dumpsys activity activities and found 4 Activity instances in the same task.
Fix: We force-stopped the app, opened it once from the launcher, and repeated the test. This time the board was restored correctly.
Rule: When testing the app, open it the same way a real user would — through the launcher, Recents, or Android Studio Run. Don't repeatedly use adb shell am start to open the same Activity. Before testing state restoration, make sure there is only one active copy of the screen.

## 5 · Hebrew strings ignored on the emulator (O.K.)
Generated: Hebrew strings only in res/values-he/strings.xml
Why wrong: SPEC 6 and the UI rules need every string in English and Hebrew. On the emulator (Android 17 preview) the layout went right-to-left but all the text stayed English, because the Hebrew strings were not picked up. "iw" is the old code for Hebrew; Android and Java kept it after ISO changed it to "he", and the platform and Google libraries still use values-iw.
Found by: SPEC acceptance check (Hebrew, dark mode, 200% font) on the emulator. The Hebrew previews in Android Studio looked fine, so previews alone did not show it.
Fix: added res/values-iw/strings.xml with the same strings and kept values-he; a comment in both files says to edit them together. A test with a throwaway French folder worked, and a values-iw copy made Hebrew work, so the problem was the folder name and not the app code.
Rule: Keep the Hebrew strings in both values-he and values-iw (same content), and check Hebrew on the emulator, not only in previews.

## 6 · Marks cut off in small cells at 200% font (O.K.)
Generated: Cell.kt: Text with style = MaterialTheme.typography.displayLarge and autoSize = TextAutoSize.StepBased()
Why wrong: displayLarge has a fixed line height (64sp, about 128sp at 200% font). Auto-size shrinks the letter but not the line box, so in a cell about 88 dp tall the line box was taller than the cell and only a sliver of the X or O was visible. This breaks SPEC 9 and the UI rule that text has no fixed height.
Found by: configuration matrix on a small phone in landscape at 200% font (lecture 4 UI checklist); the default phone and the tablet did not show it.
Fix: style = displayLarge.copy(lineHeight = TextUnit.Unspecified) in Cell.kt, then checked the same screen again on the emulator.
Rule: Text inside a size-constrained box (a cell, a button, a chip) must not keep a fixed line height from the theme; set lineHeight = TextUnit.Unspecified. Check 200% font on a small phone in landscape before calling a component done.
