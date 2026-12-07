# Lecture 3: The device (Activity, lifecycle, intents, permissions, sensors)

## Summary
On a phone the app is a guest. The system decides when it starts, stops and is killed, and whether it may use location or sensors. The lecture covers the platform stack, the sandbox, the four components, intents, Activity results in Compose, the Activity lifecycle, rotation, process death and the main thread. Then runtime permissions, fused location and sensors. A one-line prompt ("show my GPS location and compass heading") produces code that runs but registers and never unregisters, asks for FINE + BACKGROUND as the screen opens, ignores denial, and crashes on deny. The fix is a spec with on-device acceptance checks, lifecycle rules in `CLAUDE.md`, a plan marked on the lifecycle, docs-cited claims, and a device matrix (rotate, Home, deny, kill) proved in Logcat. Supports outcomes 1, 6, 7, 8.

## Core principles
- **Review habit #3, for everything that touches the device:** *When does it start, and when does it stop? What if the user says no? What does it hold on to?* (Adds to habit #2 from lecture 2: null, throws, which thread.)
- **The prompt said start; nobody said stop.** Agents write the first half of every pair (register, request, launch). The stop has to be required by the spec, the rules or the review.
- **The system drives the lifecycle.** You never call lifecycle callbacks; you react. After `onStop` the process may be killed with no further callback, so never rely on `onDestroy`.
- **Ask for the least you need, and give back what you take.** Least permission, least sampling rate, one-shot over continuous updates, and every listener unregistered in the matching place.
- **A unit test cannot press Home.** Lifecycle behaviour is proved on the device, with Logcat.
- **Same model, different result.** The fixed run wasn't written by a smarter agent. The difference was the spec, the rules, and a plan you checked.

## Do
- **One Activity** (`MainActivity`); screens are composables inside it (navigation is lecture 6). The task's back stack still exists when you leave the app (e.g. Maps on top, Back returns).
- **Implicit intents to leave the app on purpose**, with no permission: `ACTION_VIEW` + `geo:` URI for Maps, `ACTION_DIAL` + `tel:` for the dialer, `Intent.createChooser(ACTION_SEND)` to share. Wrap `startActivity` in `try/catch (e: ActivityNotFoundException)` and show a message.
- **Activity results via a contract + remembered launcher:** `rememberLauncherForActivityResult(...)`, launched from a tap. For photos use `PickVisualMedia` (system photo picker): it returns a `content://` URI, needs **no storage permission**, and `null` means the user cancelled, which is not an error.
- **Start in `onStart`, stop in the mirror callback (`onStop`).** The visible lifetime (`onStart`–`onStop`) fits sensors, location and anything shown on screen. Use `onResume`–`onPause` only for exclusive things like the camera.
- **In Compose, pair start and stop with `LifecycleStartEffect { ...; onStopOrDispose { ... } }`.** It runs on `ON_START` and cleans up on `ON_STOP` or when the composable leaves. Requires `androidx.lifecycle:lifecycle-runtime-compose` 2.7.0+, declared in the version catalog (don't rely on it arriving transitively).
- **State that must survive rotation and process death:** `rememberSaveable` (works for `Parcelable` values like `Uri`), or a ViewModel (lecture 7, rotation only). A plain `remember` resets on rotation.
- **Permissions: declare in the Manifest *and* request at runtime** for dangerous permissions (location, camera, microphone). Use `rememberLauncherForActivityResult(RequestPermission())`, launched **from a tap**, not when the screen opens.
- **Handle every permission answer:** granted → do it; denied → explain why in your own words + "Try again"; denied twice → "Open settings" (app details page); the rest of the app still works. Track `askedBefore` yourself, because `shouldShowRequestPermissionRationale` is `false` both before the first request and after permanent denial. Re-check `checkSelfPermission` in `onStart` (the user may change it in Settings).
- **Location: `ACCESS_COARSE_LOCATION`** (about 3 km²) unless the spec says why fine is needed. Code must work with approximate anyway: since Android 12, asking for FINE also requires COARSE and the user can pick approximate.
- **One-shot location:** fused `getCurrentLocation(PRIORITY_BALANCED_POWER_ACCURACY, token)` with a `CancellationTokenSource`, cancelled in `onStop`/`onStopOrDispose`. A `null` result is normal (e.g. fresh emulator), not a crash. Use `requestLocationUpdates` only if the spec needs tracking, and always pair it with `removeLocationUpdates`.
- **Sensors:** handle `getDefaultSensor(...)` returning `null` ("No compass on this phone"). Use `SENSOR_DELAY_UI` or slower. Unregister **the same listener object** you registered. For a compass use `TYPE_ROTATION_VECTOR` + `getRotationMatrixFromVector` + `getOrientation`.
- **Log every register/unregister** with a fixed tag (the course uses `LF-Device`, and `LF-Lifecycle` for callbacks) so start/stop pairs can be proved in Logcat.
- **Sensor reads wrapped in `suspendCancellableCoroutine`:** check the sensor for null first, and add `cont.invokeOnCancellation { unregisterListener(listener) }`. Guard against resuming twice.
- **Use the platform to reach other apps' data** (picker, intent, content provider). Each app is its own Linux user with a private folder; you can't read another app's files.
- **Format numbers for URIs with `Locale.ROOT`.** A default-locale `String.format` writes a comma decimal separator on e.g. German phones and breaks `geo:` URIs. Test it under `Locale.GERMANY`.
- **Check versions on the release notes page** (e.g. Play services `play-services-location`, AndroidX lifecycle), never trust a version number in an agent answer. Add libraries through the version catalog only (lecture 1).
- Bookmark and check lifecycle claims against developer.android.com's Activity lifecycle page.

## Don't
- **No listener without its unregister.** Not in the composable body (it registers again on every recomposition), not in a `LaunchedEffect` with no cleanup, not only in `remember { }`.
- **Don't use `DisposableEffect` for sensors or location.** `onDispose` does not run on Home: the Activity stops but the composition stays, so the sensor keeps running.
- **Never keep an `Activity`, `Context` or `View` in an `object`, companion object or static field** (leak: it lives as long as the process). This is the leak lecture 2 pointed to.
- **Don't start anything in `onCreate` that only `onDestroy` stops.** Home doesn't destroy the Activity, and process death skips `onDestroy`.
- **No `SENSOR_DELAY_FASTEST`/`GAME`** for UI like a compass needle: hundreds of main-thread events a second.
- **No `TYPE_ORIENTATION`** (deprecated) and no `values[0]` of a rotation vector read as an angle.
- **No `ACCESS_FINE_LOCATION` or `ACCESS_BACKGROUND_LOCATION` without a spec reason.** Background needs a Settings trip and Play review; nothing in this course needs it.
- **Don't request a permission from `LaunchedEffect(Unit)`** on screen open, and don't leave the result lambda empty (`{ }`): denied then looks like allowed.
- **Don't call a protected API right after `launch(...)`.** `launch` doesn't wait for the answer; on deny it throws `SecurityException`. Don't silence the warning with `@SuppressLint("MissingPermission")`.
- **Don't assume a Manifest declaration is enough** for a dangerous permission (`SecurityException` since Android 6).
- **No `onRequestPermissionsResult`, `startActivityForResult`/`onActivityResult`, or `ACTION_GET_CONTENT`** for photos in a Compose app. Use the Activity Result contracts.
- **No storage permission (`READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`) for the photo picker.**
- **No `ACTION_CALL` / `CALL_PHONE`** when `ACTION_DIAL` works.
- **Don't gate intents on `resolveActivity(...) != null`.** It returns null on Android 11+ without `<queries>`, which hides the button even when Maps exists. Don't "fix" that with `<queries>` or `QUERY_ALL_PACKAGES`; use try/catch.
- **No second Activity for a details screen** (old pattern; a review finding in this course).
- **Don't forget `super.onX()`** in lifecycle overrides (`SuperNotCalledException`), and don't add unrequested `LifecycleObserver` classes.
- **No blocking work on the main thread:** every lifecycle callback, click and (by default) sensor event runs there. 16 ms per frame; 5 s without handling input → ANR. Disk and network go through `withContext(Dispatchers.IO)` (lecture 2).
- **Don't paste a crash and say "fix it".** You get a symptom patch (try/catch, a local permission check) and the design problem stays.

## Lifecycle checklist (6 checks)
Run these against every diff that touches the device. Each finding gets a line number.
1. Every register/request/start has its unregister/remove/cancel, in the matching callback (`onStop` / `onStopOrDispose`)
2. No Activity, Context or View in an `object`, companion object or static field
3. Each permission request has a rationale and a path for denied and denied-for-good
4. Coarse location, unless the spec says fine
5. Current APIs only: no `onRequestPermissionsResult`, no `TYPE_ORIENTATION`, no deprecated `LocationManager` patterns, nothing marked deprecated
6. Nothing slow on the main thread

## Review checklist (adds to lectures 1–2, items 1–14)
15. Run the 6-point lifecycle checklist on the diff.
16. Every listener has its unregister, **proved in Logcat** (a "registered" line is followed by "unregistered" after Home, rotation and Back).
17. Every permission has a denial path: deny and deny twice don't crash, and the rest of the app still works.
18. The device matrix passes (below), including rotation and process death. (Refines lecture 1's item 2 "rotate, press Home and come back" into a full matrix.)
19. Is any permission or library added that the spec doesn't justify (e.g. storage for the picker, FINE, BACKGROUND, `CALL_PHONE`, the whole Play services bundle)?

## The six decisions a device prompt hides
For "show my location / sensor X", decide these in the spec before prompting:
1. **Permission:** coarse, fine, or background?
2. **When to ask:** on screen open, or on a tap?
3. **Denied:** crash, nothing, or a way back (rationale, Settings)?
4. **Location API:** one reading, or updates (and how often)?
5. **Where it starts:** body, `LaunchedEffect`, `DisposableEffect`, `onStart`?
6. **Where it stops:** anywhere? On Home?

## Workflow
**Before prompting:** commit, so `git diff` shows exactly what the agent changed (lecture 2). For experiments, use a throwaway branch (`git switch -c bad-run`) so main stays clean.

**Spec first, with on-device acceptance checks.** Example shape for a location + compass feature:
```
### Where
- "Use my location" fills in the place once, approximate.
- "Open in Maps" opens the place; no maps app → a message.
- A heading card while the screen is visible.
Acceptance
1. Allow: the place shows in a few seconds.
2. Deny: why we ask, "Try again". No crash.
3. Deny again: "Open settings". The rest works.
4. Rotate or Home while loading: nothing left running.
5. Home: the compass stops. Back: it starts again.
6. No sensor: "No compass on this phone".
```

**Prompt ladder for device features** (extends lecture 1's PLAN → BUILD → ITERATE → EXPLAIN and lecture 2's tests-first ladder):
1. PLAN (plan mode): "Plan X from SPEC.md. Mark on the Activity lifecycle where each listener is registered and unregistered, and what happens on deny, deny twice, rotate and Home. No code yet." Check the plan on the lifecycle: saveable state at create, register/request at start, nothing at resume, unregister/cancel at stop. Push back on `DisposableEffect`, `requestLocationUpdates` or FINE by quoting the `CLAUDE.md` rule.
2. EDIT: "Implement the plan. Unit-test the pure logic (permission step, azimuth/cardinal maths, geo string), log registered/unregistered for each listener, run `./gradlew test`."
3. CITE (ask): "For every Android API you used, give the developer.android.com page and say whether it is deprecated. Change no files." **Open at least two links.** A 404, an unrelated page or a missed deprecation is a review log finding.
4. MAP (ask): "For rotate, Home, deny, deny twice and process death, tell me what happens and the line that handles each. Change no files." Open every line; the answer is a map, not a proof.

**Ask-mode probes** (end with "Change no files"): "List every `registerListener` call with its rate and the line that unregisters it." "Which callbacks start and stop X, and what does it cost after Home?" "What happens to the listener if the coroutine is cancelled before the first reading, and when there is no sensor?"

**Debug from Logcat:** ask "Give me your hypothesis and how to confirm it in Logcat. Do not fix anything." Read the trace: exception and message at the top, then skip framework frames to the **first frame in your own package**. Filters: `package:mine level:error` for crashes, `tag:<your tag>` for your logs. Confirm, then decide the fix yourself.

**Device matrix** (run on every screen from now on, with Logcat filtered to your tags):
- Launch: `onCreate restored=false, onStart, onResume`.
- Rotate: `onPause, onStop, onDestroy, onCreate restored=true, onStart, onResume`. Saveable state stays.
- Home and back: `onPause, onStop`, then `onRestart, onStart, onResume`. Sensors unregister on Home.
- Back on the root launcher Activity: `onPause, onStop`, **no `onDestroy`** (Android 12+: the task moves to the back). Many agents and old slides still say Back destroys it.
- Process death: Home, then `adb shell am kill <package>`, reopen from Recents. No `onDestroy` logged; `onCreate restored=true`, saveable state restored.
- Deny, deny twice, then allow in Settings and return: correct screen each time, no crash, permission re-checked in `onStart`.
- Revoke: `adb shell pm revoke <package> <permission>` kills the process; reopen and check state.
- Sensor holders: `adb shell dumpsys sensorservice | grep -A3 <package>` lists a connection while the screen shows, none after Home.
- Emulator: Extended controls → Location (set a point or play a route) and Virtual sensors (rotate the device). Use a Google Play image (fused location needs Play services). A real phone is for accuracy and battery, not logic.

**Score both runs:** compare a no-spec run and a spec + rules + plan run against the 6 checks. If the fixed run isn't 6/6, that's a finding and a rule that needs sharper wording.

**Review log:** every finding becomes a `REVIEW_LOG.md` entry (format from lecture 1), written in your own words. Example:
```
## 1 · Compass listener never unregistered
Generated:  registerListener in remember { }, SENSOR_DELAY_FASTEST
Why wrong:  nothing unregisters: after Home it samples all night
Found by:   lifecycle checklist #1, then Logcat after Home
Fix:        LifecycleStartEffect + onStopOrDispose, SENSOR_DELAY_UI
Rule:       CLAUDE.md, Lifecycle rules: every register has its unregister
```

**Explain without the agent:** pair drill. Point at `onStopOrDispose` and say what breaks without it (the sensor runs after Home until the process dies; Logcat shows "registered" with no "unregistered"). Explain the `CancellationTokenSource`. Partner asks "What if I press Home? Deny twice? Which callback stops it?"

## Lifecycle rules for CLAUDE.md
Append (don't rewrite existing rules), then `/clear` so the next conversation loads them:
```
## Lifecycle rules
- Every register has its unregister: LifecycleStartEffect / onStopOrDispose.
- Never keep an Activity, Context or View in an object.
- Least permission: coarse before fine; a rationale and denied screens.
- One-shot getCurrentLocation unless SPEC.md needs updates.
- Sensors at SENSOR_DELAY_UI or slower; log (un)registered with a fixed tag.
- Current APIs only; name the developer.android.com page for each.
- Nothing slow on the main thread.
```

## Quick reference
- **Stack:** your app → Jetpack (Compose, Activity, Lifecycle; packed into your APK, you choose versions) → framework (ActivityManager, SensorManager, location; on the phone) → ART + native libs → HAL + Linux kernel. Your code lives only in the top layer; everything below can say no.
- **Four components, all declared in the Manifest, created by the system:** Activity (screen host), Service (mostly replaced by WorkManager, lecture 9), BroadcastReceiver (system events), ContentProvider (shares data; the picker's `content://` URIs). Since Android 12 every component with an intent filter must set `android:exported`.
- **Intents:** explicit names the class (inside your app); implicit names action + data and the system matches intent filters. The launcher queries implicitly for `MAIN` + `LAUNCHER`, then starts the Activity with an explicit intent.
- **Lifetimes:** entire `onCreate`–`onDestroy`; visible `onStart`–`onStop`; foreground `onResume`–`onPause` (a dialog or split screen pauses but keeps visible). `onRestart` precedes `onStart` when a stopped Activity returns.
- **Configuration changes** (rotation, dark mode, language, font size) destroy and recreate the Activity.
- **Process death:** a stopped app can be killed for memory at any time, with no callback. On return: new process, new Activity, saved state only; every singleton starts from zero.

| Permission kind | Granted | Examples |
|---|---|---|
| Normal | At install | `INTERNET`, `VIBRATE` |
| Dangerous | Runtime dialog, can be denied | Location, camera, microphone |
| Special | Settings screen | Exact alarms, all-files access, draw over apps |

| Effect | Starts | Stops | Stops on Home? |
|---|---|---|---|
| Composable body | every recomposition | never | No |
| `LaunchedEffect` | enters composition | coroutine cancelled on leave; a listener it registered stays | No |
| `DisposableEffect` | enters composition | `onDispose` on leave/key change | **No** |
| `LifecycleStartEffect` | `ON_START` | `onStopOrDispose` on `ON_STOP` or leave | **Yes** |

| Sensor family | Examples |
|---|---|
| Motion | Accelerometer, gyroscope, step counter |
| Position | Magnetometer, rotation vector, proximity |
| Environment | Light, pressure, temperature |

Most sensors need no permission; location and body sensors do.

## When to consult
- Anything touching the device: sensors, location, camera, permissions, intents, the photo picker.
- Editing `MainActivity`, lifecycle callbacks, or the Manifest (permissions, components, `exported`).
- Choosing where to start and stop work in Compose (`LaunchedEffect` vs `DisposableEffect` vs `LifecycleStartEffect`).
- State that must survive rotation or process death.
- Reviewing a diff with `registerListener`, `requestLocationUpdates`, `rememberLauncherForActivityResult`, `startActivity`, or an `object` holding references.
- Debugging a crash from Logcat (especially `SecurityException`, `ActivityNotFoundException`, ANR).
- Before calling a screen done: run the device matrix.
- Adding lifecycle rules to `CLAUDE.md`.
