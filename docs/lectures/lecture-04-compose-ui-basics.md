# Lecture 4: Compose UI basics (composables, layouts, modifiers, Material 3, theming, previews, state)

## Summary
A screen is a function of data. The lecture covers how to read a composable (the tree, Column/Row/Box, arrangement vs alignment, modifier order, dp vs sp), the Material 3 theme (colour roles, typography, shapes, a spacing scale as a CompositionLocal), string resources with plurals and Hebrew/RTL, icons that mirror, multipreviews, and max width on tablets. A screenshot-only prompt ("build it to look like these mocks") produces UI that is right in **exactly one configuration** (light, English, 100% font, one phone): hex colours sampled from the PNG, `fontSize = 16.sp`, fixed heights on text, literal strings, `left`, non-mirroring arrows, padding before clickable, Material 2 components, no previews. The fix: give the agent **the design, not the picture** (design tokens + spec with per-configuration acceptance checks), UI rules in `CLAUDE.md`, a component plan from the screenshot, one component at a time reviewed through `@ThemePreviews`, then a literal audit and a configuration matrix on the emulator. A state act adds `remember` / `rememberSaveable` / keys / `derivedStateOf` and six state bugs that no screenshot shows. Supports outcomes 2, 6, 7, 8.

## Core principles
- **Review habit #4, for every screen:** *Where does this value come from (theme, tokens, resources, or typed in)? Which configurations did I check (dark, Hebrew, 200% font, small phone, tablet)? Where can it be tapped (modifier order, 48 dp)?* (Adds to habit #3 from lecture 3.)
- **A screen never decides a colour, a size or a word.** The theme and the resources do; the screen reads them. That is what lets one screen survive every configuration.
- **The mock is one screenshot; the tokens file is the design.** A screenshot prompt gets pixels. Send the tokens, the spec and the rules.
- **Layout bugs are invisible in a screenshot; colour bugs are not.** Modifier order and click areas are layout questions (composition → layout → drawing), so agents get colours right from a picture and tap areas wrong.
- **State bugs are invisible in a screenshot too.** They show up only when you tap, type, rotate or scroll. Ask of every value: *who must still see it, and after what?*
- **Same model, different result** (again). The fixed run differs only by design tokens, rules, a checked component plan, and previews you looked at.

## Do
### Composables
- **Four rules of a composable:** emits UI and returns `Unit`, named like a noun (`ItemCard`); may run many times, so keep it fast; **no side effects in the body** (effects go in effect APIs, lecture 3); data in as parameters, events out as lambdas, **`modifier: Modifier = Modifier` as the first optional parameter**.
- **Declarative:** describe the screen from state. When state changes, the function runs again (recomposition) and the same line reads the new value. No `setText`.
- **Hide with an `if`**, not a visibility flag: the node just isn't in the tree.
- **Layouts:** `Column` (top to bottom), `Row` (start to end), `Box` (stacked). **Arrangement along the main axis, Alignment across it** (Row: `horizontalArrangement` + `verticalAlignment`; Column swaps them). Use `Arrangement.spacedBy(...)` for gaps, not `Spacer`s between every child. `Modifier.weight(1f)` lets a text column take the remaining width so a long title wraps instead of pushing siblings off.
- **Modifier order is behaviour, read outside in:** size → clickable → inner padding. Background before padding colours the padding; after it doesn't. Both are fine if deliberate.
- **For a tappable card use `Card(onClick = ...)`**, not `Modifier.clickable` on the card: correct ripple shape and a button role for TalkBack.
- **dp for layout, padding and icons; sp for text only** (sp scales with the user's font size). Let text wrap: `maxLines` + `TextOverflow.Ellipsis`, or `heightIn(min = ...)` for a minimum.
- **Material 3 components only, from `androidx.compose.material3`:** `Card`, `Surface`, `Button`/`FilledTonalButton`/`OutlinedButton`/`IconButton`, `AssistChip`/`FilterChip`, `OutlinedTextField`, `ListItem`, `Switch`, `NavigationBar`, `FloatingActionButton`, `TopAppBar`.
- **Read a screenshot as components before code**: name each part, its Material 3 composable, and what already exists (reuse it).

### Theme and tokens
- **Components ask for roles, not colours:** `MaterialTheme.colorScheme.*` (about 30 roles, each container with its `on…` partner), `MaterialTheme.typography.*` (15 styles: `titleMedium`, `bodyMedium`, `labelMedium`, …), `MaterialTheme.shapes.*` (small/medium/large).
- **Define both a light and a dark scheme** (`lightColorScheme`/`darkColorScheme`) with **every** role from the tokens, including the surface containers (`surfaceContainer…Highest`) and `outlineVariant`; otherwise cards fall back to Material's default lavender. Pick by `isSystemInDarkTheme()`.
- **Turn dynamic colour off for a branded app.** Note: with `minSdk ≥ 31` the template's dynamic branch always wins, so its fallback colours are dead code and your brand colours never show until you turn it off.
- **A spacing scale via a CompositionLocal**, the way `MaterialTheme` itself works: `@Immutable data class Spacing(xs 4, s 8, m 12, l 16, xl 24, xxl 32)`, `val LocalSpacing = staticCompositionLocalOf { Spacing() }`, a `MaterialTheme.spacing` getter (`@Composable @ReadOnlyComposable`), provided in the app theme with `CompositionLocalProvider`. Screens write `MaterialTheme.spacing.l`, never `16.dp`. Keep other shared sizes (e.g. `ContentMaxWidth = 600.dp`) next to it in `ui/theme/`.
- **Hex colours live only in `ui/theme/Color.kt`.**

### Strings, Hebrew, RTL
- **Every user-facing string in `res/values/strings.xml`**, read with `stringResource(...)` (or `context.getString(...)` outside a composable). Name keys by feature (`report_attach_photo`). (Refines lecture 1's strings rule.)
- **Placeholders, never concatenation:** `"Found at %1$s"`. Word order differs per language.
- **Counts use `<plurals>` + `pluralStringResource(id, count, count)`.** Hebrew has extra forms (e.g. `two`).
- **`res/values-he/strings.xml`** with every key and the same placeholders and array lengths. Ask the agent to list translations it was unsure of, and have a Hebrew speaker read them.
- **Per-app language:** `androidResources { generateLocaleConfig = true }` in `app/build.gradle.kts` plus `res/resources.properties` (`unqualifiedResLocale=en-US`). Lets you test Hebrew without switching the phone.
- **Not translated:** log tags, URIs, and anything the user typed (titles stay as written).
- **`start`/`end` everywhere**; `Row` and `padding(start/end)` mirror by themselves in RTL.
- **Directional icons mirror:** `android:autoMirrored="true"` on the vector (chevrons, back arrows). Non-directional icons (pin, clock) don't.

### Icons and accessibility
- **Vector drawables in `res/drawable`**, tinted by the theme, instead of pulling in the extended icons library.
- **Decorative icon next to text that says the same thing: `contentDescription = null`.** A meaningful icon on its own: a string resource, never `"icon"` / `"arrow"`.
- **Icon sizes from tokens** (e.g. 20 dp next to text, 24 dp alone). **Touch targets ≥ 48 dp** (`IconButton` gives it).
- **No arrow/click on something that does nothing yet.** An arrow promises a destination.

### Previews
- **One multipreview annotation, `@ThemePreviews`**, stacking six `@Preview`s: Light, Dark (`uiMode = UI_MODE_NIGHT_YES`), Hebrew (`locale = "he"`), Font 200% (`fontScale = 2f`), Small phone (`widthDp = 320`), Tablet (`device = "spec:width=1280dp,height=800dp,dpi=240"`).
- **Every preview wraps in the app theme and a `Surface`**, otherwise you're previewing default colours. Preview functions are `private`.
- **Preview with sample data, including the longest case.** The short one never breaks anything.
- **A component without `@ThemePreviews` is not done.**

### Tablets
- **The screen decides the width, not the component:** content `widthIn(max = 600.dp)` centred (e.g. a `Box(TopCenter)` around the column). Components stay flexible. Window size classes: compact < 600, medium 600–840, expanded ≥ 840 dp. Two-pane layouts come with navigation (lecture 6).
- **A screen with variable content scrolls** (`verticalScroll` or a lazy list), or at 200% the bottom becomes unreachable.

### State (intro; lecture 5 goes deeper)
- **Pick by lifetime:**

| Where it lives | Recompose | Leave screen | Rotate | Process death |
|---|---|---|---|---|
| plain `val` | not state | – | – | – |
| `mutableStateOf` without `remember` | ✗ | ✗ | ✗ | ✗ |
| `remember { mutableStateOf(..) }` | ✓ | ✗ | ✗ | ✗ |
| `rememberSaveable { .. }` | ✓ | ✗ | ✓ | ✓ |
| ViewModel (lecture 7) | ✓ | ✓ | ✓ | ✗ |
| Room / DataStore (lecture 8) | ✓ | ✓ | ✓ | ✓ |

- **Typed, picked, scrolled to, opened → `rememberSaveable`.**
- **`rememberSaveable` holds Bundle types only** (primitives, String, enums, Parcelable, Serializable). **Save the id, look the item up again.** Saving a non-Parcelable object crashes on rotation/Home with `IllegalArgumentException: … cannot be saved using the current SaveableStateRegistry`. (Refines lecture 3's "`rememberSaveable` for state that survives rotation".)
- **`remember` is a cache: key every input** (`remember(items, query) { … }`). For cheap work, skip the cache and compute directly.
- **`derivedStateOf` turns fast-changing state into a slow answer** (scroll index → show-button Boolean), wrapped in `remember`. Not for every computed value.
- **Every lazy list passes `key = { it.id }`**, so remembered row state follows the item when the list reorders or filters.
- **Put filtering/formatting in pure functions with unit tests** (e.g. `List<Item>.matching(query, filter)`, `initials(name)`); the composable only calls them.
- **Lazy list extras:** `stickyHeader` needs its own background; `Modifier.animateItem()` on keyed items; `AnimatedVisibility` for a scroll-to-top FAB.
- **Without navigation yet:** keep the selected tab / open item id in `rememberSaveable`, close a detail screen with `BackHandler`. A details screen is a composable, not a second Activity (lecture 3).

## Don't
- **No `Color(0x…)`, `Color.White` etc. outside `ui/theme/`.** Dark mode turns them into pale blocks or a white screen at night.
- **No `fontSize = …sp`** in screens: use typography roles.
- **No fixed `height`/`width` on anything holding text** (`Modifier.height(24.dp)` on a `Text` clips at 200%).
- **No invented dp gaps** (`13.dp`, `10.dp`) or `RoundedCornerShape(...)` in a screen.
- **No string literals on screen, no sentences built in Kotlin** (`"$count items"` gives "1 items" and never translates), no `item.status.name` as display text.
- **No `left`/`right`:** no `absolutePadding`, `Alignment.Left`, non-mirrored arrows (`Icons.Default.KeyboardArrowRight`; use `AutoMirrored` or `autoMirrored` vectors).
- **No padding before clickable** on a tappable element (dead edge, wrong ripple).
- **No `androidx.compose.material` (Material 2)** imports: e.g. `BottomNavigation` instead of `NavigationBar` compiles and ignores the theme.
- **No `findViewById` / View Binding / XML layouts** in an answer: wrong toolkit; don't fix it, re-ask and point at `CLAUDE.md`.
- **No mock data typed into screens** ("Noa Levi", "12"): make a model + sample data, so it can be tested and replaced.
- **No one giant screen function.** Small components, reused (don't write a second card when one exists).
- **No unneeded `@OptIn(ExperimentalMaterial3Api::class)`** on APIs that are now stable (e.g. `Card(onClick)`).
- **No `contentDescription` that repeats a label or the parent button** (TalkBack reads it twice).
- **No `.clickable {}` with an empty lambda**: a touch target that does nothing.
- **No `mutableStateOf` without `remember`; no `remember` for user input; no un-keyed `remember` over changing inputs; no `rememberSaveable` of whole objects; no `items(...)` without a key.**
- **Don't read fast state (e.g. `firstVisibleItemIndex`) directly in the composable** to compute a rarely-changing value; it recomposes on every row.
- **Don't trust a preview or screenshot for state or tap areas.** Tap, type, rotate and scroll.

## UI checklist (8 checks)
Run these against every diff that touches UI. Each finding gets a file and line.
1. Colours only from `MaterialTheme`
2. Spacing and sizes from tokens; no fixed height on text
3. Every string in resources, with its Hebrew
4. Material 3 imports only
5. Modifier order: size, clickable, then padding
6. `start`/`end`, and arrows that mirror
7. Touch targets at least 48 dp
8. Every component has `@ThemePreviews`

## Review checklist (adds to lectures 1–3, items 1–19)
20. Run the 8-point UI checklist on the diff.
21. Every screen checked in dark, Hebrew and 200% font (previews **and** the emulator), plus a small phone and a tablet.
22. No literal colour, size or string outside the theme and resources. Allowed: token sizes of things (icon 20/24 dp, avatar), `ContentMaxWidth`, colours in `Color.kt`, log tags, URIs, user data. Run your own `grep -rn "Color(0x" app/src`.
23. For every piece of state: how long must it live, and does the API match (`remember` / `rememberSaveable` with ids / keys / `derivedStateOf`)? Tap, type, rotate and scroll to prove it.
24. Every lazy list has `key = { it.id }`.

## The six decisions a screenshot prompt hides
Decide these in the spec and rules before prompting:
1. **Colours:** pixels from the PNG, or theme roles?
2. **Sizes:** measured from the mock, or the spacing scale?
3. **Words:** typed in, or resources with Hebrew?
4. **Components:** one big screen, or small reusable ones?
5. **Configurations:** only the mock's phone, or dark/Hebrew/200%/small/tablet?
6. **Navigation:** a working bar, or a picture of one?

## Workflow
**Before prompting:** commit; for experiments use a throwaway branch (lecture 3).

**Set up the design once:**
1. Design tokens file (colours for light and dark, spacing scale, shapes, type roles, icon sizes, 48 dp targets, max content width) → `ui/theme/` (Color, Theme, Spacing, Shape).
2. `@ThemePreviews` annotation in `ui/preview/`.
3. Strings + `values-he` + per-app language.

**Spec with per-configuration acceptance checks.** Example shape:
```
### Look and feel
- Item card: label, title (2 lines, then …), place, time, arrow. One touch target.
- Brand colours in light and dark. No dynamic colour.
- English and Hebrew; what people typed stays as typed.
Acceptance
1. Light and dark: readable; no colour outside ui/theme/.
2. Hebrew: all app text Hebrew, mirrored, arrow pointing left.
3. Font 200%: nothing cut; long title → 2 lines + …
4. 320 dp and tablet: nothing cut; content ≤ 600 dp wide.
5. Targets ≥ 48 dp; meaningful icons described.
6. Plurals: "1 item", "2 items", and Hebrew forms.
```

**Preview ladder for a screen from a mock** (extends earlier ladders):
1. RULES CHECK (ask, after `/clear`): "Read CLAUDE.md and ui/theme/. List what a screen may use for colour, type, shape and spacing, and three things it may never write. Change no files." A vague answer means the rules aren't loaded.
2. PLAN (plan mode): "Break the mock into components. For each: name and file, parameters, theme tokens, string keys, and whether an existing component covers it. Then the build order. Don't write code." Push back on a duplicate card, data typed into the screen, the bottom bar inside a screen, missing Hebrew. Pure logic (e.g. initials) gets a function and a test.
3. ONE COMPONENT (edit): "Build the first component with `@ThemePreviews`. Stop after this component."
4. LOOK (you): open its six previews against the mock and the acceptance checks; hardest at Font 200% and Hebrew. Fix in one prompt before the next component. Slower per step, faster than fixing the same mistake twelve times.
5. REST OF THE PLAN: one component at a time, `./gradlew test` after each.
6. LITERAL AUDIT (ask): "Show me every literal colour, dimension and string in `git diff HEAD`, with file and line, and whether the UI rules allow it. Change no files." The list is a map, not a proof: open two lines and grep yourself.

**State ladder:** before code, plan mode: "Plan X: for each piece of state, say how long it must live and which API keeps it. Don't write code." Review the table (query/filter → `rememberSaveable`; derived list → `remember(keys)` or a pure function; show/hide from scroll → `derivedStateOf`; rows → `key`). Reject `rememberSaveable` of objects and a ViewModel before lecture 7.

**Ask-mode probes** (end with "Change no files"): "List every colour, size, string and direction written into this file and what each does in dark mode, Hebrew and at 200%." "Predict which area ripples and which is coloured for each modifier chain." "Which composable breaks at font 200%, and why, in dp and sp?" "Draw the composable tree as an indented list, marking layouts vs nodes that draw." "For each state line, what does the user see, and does a tap, typing, rotation or scrolling break it?"

**Configuration matrix on the emulator** (after the previews pass):
- Dark + 200% font: `adb shell cmd uimode night yes && adb shell settings put system font_scale 2.0`. The Activity recreates (lecture 3); saveable state must survive. Undo: `night no`, `font_scale 1.0`.
- Hebrew for this app only: `adb shell cmd locale set-app-locales <package> --locales he`. Undo with `--locales en-US`.
- Walk every tab and screen in light/dark × English/Hebrew × 100%/200%, then reset the emulator.
- **Layout Inspector** (Tools › Layout Inspector): read node bounds in dp; a card is one clickable node, bar items ≥ 48 dp; 3D view shows the tree by depth. (Lecture 1 listed it for lecture 5; it's in use from here.)
- Interactive preview mode: tap edges to check click areas.

**Score both runs:** check the screenshot-only run and the tokens + rules + plan run against the 8 UI checks, opening the preview that proves each. If the fixed run isn't 8/8, it's a review log finding and a rule that needs sharper wording.

**Review log example:**
```
## N · Colours copied from the screenshot
Generated:  Color(0xFFDDE4E4), Color.White in the card and profile
Why wrong:  light-mode pixels: dark mode shows pale cards and a white screen
Found by:   UI checklist #1, then the Dark preview
Fix:        colorScheme roles from the theme
Rule:       CLAUDE.md, UI rules: colours from MaterialTheme only
```

**Explain without the agent:** pair drill. Read a component's modifier chain aloud from the outside in; say why `Card(onClick)` and not `.clickable`; predict what changes if padding moves before the click. Partner asks: "Where does this colour come from? What happens in Hebrew? At 200%?"

## UI and state rules for CLAUDE.md
Append (don't rewrite existing rules), then `/clear`:
```
## UI rules
- Colours, type and shapes from MaterialTheme only.
- Spacing from MaterialTheme.spacing; no fixed height on text.
- Every string in resources, with Hebrew; counts use plurals.
- Material 3 only; no XML layouts, no View Binding.
- start/end; directional icons autoMirrored.
- Size, clickable, then padding; targets ≥ 48 dp.
- Small components, each with @ThemePreviews.
- Vector icons; content descriptions from resources, null when decorative.

## State rules
- Say how long each value must live.
- Typed, picked, scrolled, opened: rememberSaveable.
- rememberSaveable holds ids, never items.
- remember(key): every input is a key.
- derivedStateOf: fast state to a slow answer.
- Lazy lists: key = { it.id }.
- No mutableStateOf without remember.
```

## Quick reference
- **Three phases of a frame:** composition (what to show; runs your functions) → layout (measure, place; modifiers like padding/size) → drawing (pixels). A state read only inside `drawBehind` redraws without recomposing. Recomposition, skipping and stability: lecture 5.
- **Lazy lists compose only what's visible.** A `LazyColumn` can't sit inside a `verticalScroll`.
- **Configuration-specific resources:** `res/values` (default), `res/values-he` (Hebrew), `res/values-night` (dark). In Compose only values need variants, not layouts.
- **Golden rules of mobile UI:** keep it simple (one job per screen), speak the user's language, be consistent (tokens, shared components), give feedback (ripple on every tap, a message for empty states), clear exits (Back always works, the bar shows where you are). Small screen, one thumb, half the user's attention.

| View widget | Compose (Material 3) |
|---|---|
| `TextView` | `Text` |
| `EditText` | `TextField`, `OutlinedTextField` |
| `AutoCompleteTextView` | `ExposedDropdownMenuBox` |
| `Button`, `ImageButton` | `Button`, `IconButton` |
| `ToggleButton`, `CheckBox` | `Switch`, `Checkbox` |
| `RadioGroup` + `RadioButton` | `RadioButton`s in a `Column` |
| `ImageView` | `Image`, `Icon` (`AsyncImage`, lecture 8) |
| `LinearLayout`, `FrameLayout` | `Column`/`Row`, `Box` |
| `setOnClickListener` | `onClick = { … }` |
| `findViewById`, View Binding | nothing: wrong toolkit |

| Unit | Use |
|---|---|
| dp | layout, padding, icons; same physical size everywhere |
| sp | text only; scales with the user's font size |
| px, in, mm, pt | never |

## When to consult
- Building or reviewing any composable, screen or component.
- Turning a mock or screenshot into UI.
- Editing the theme, colours, typography, shapes, spacing tokens, or dynamic colour.
- Adding or editing user-facing strings, plurals, Hebrew/RTL, icons, or content descriptions.
- Writing previews, or before calling a component or screen done (`@ThemePreviews` + configuration matrix).
- Choosing `remember` vs `rememberSaveable` vs `derivedStateOf`, or writing a lazy list.
- Reviewing a diff with `Color(0x`, `.sp`, `.dp`, `height(`, `clickable`, `absolutePadding`, `androidx.compose.material.` imports, or string literals.
- Adding UI or state rules to `CLAUDE.md`.
