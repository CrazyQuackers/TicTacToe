# Git workflow

The rules:
- **`main` always builds.** Nobody commits to `main` directly. The one-time setup below is the only exception.
- **One task = one branch = one pull request**, merged by the other partner after review.
- **The agent never commits, pushes or merges on its own.** It asks, and the developer approves each commit and each push after reading the diff.

## Branch names
`<type>/<short-name>`, lowercase with dashes:
- `feature/...` for a SPEC item (`feature/game-rules`, `feature/board-ui`)
- `fix/...` for a bug
- `docs/...` for SPEC, README, REVIEW_LOG or CLAUDE.md-only changes
- `chore/...` for project setup or Gradle

The branches for each task are listed in docs/TASKS.md.

## One-time setup (one partner, together on a call)
1. Create a **private** GitHub repo. Invite your partner and the lecturer.
2. In this folder, commit the docs first, because the brief says SPEC.md comes before any code:
   ```
   git init -b main
   git add SPEC.md CLAUDE.md REVIEW_LOG.md docs/
   git commit -m "Add spec, project rules, review log and task split"
   git remote add origin <repo-url>
   git push -u origin main
   ```
3. Create the Android Studio project (Empty Activity, Kotlin, Compose) in this same folder. Then put the scaffold on its own branch and open a PR:
   ```
   git switch -c chore/project-setup
   ```
   Before committing, check that `.gitignore` covers `local.properties`, `build/`, `.gradle/` and `.idea/` workspace files.
4. If your GitHub plan allows it (GitHub Pro is free with the Student Pack), protect `main`: require a pull request and one approval before merging.
5. The other partner clones the repo, opens it in Android Studio, and runs `./gradlew assembleDebug` to check it builds.

## Every task
```
git switch main
git pull                              # start from the latest main
git switch -c feature/<name>          # new branch for this task
```
1. **Work with Claude.** Use plan mode first ("Read SPEC.md, CLAUDE.md and docs/TASKS.md. Plan task <id>. Don't write code yet."). Then build one small step at a time.
2. **Review before every commit.**
   - Read `git diff` yourself.
   - Run `./gradlew assembleDebug` and `./gradlew test`, then run the app.
   - Every line in the diff should be one you can explain. If not, ask the agent about that line or delete it.
3. **Commit.** When you're happy, tell Claude "commit this" (or commit yourself). Commit small and often on your branch.
4. **Push and open a PR.**
   ```
   git push -u origin feature/<name>
   gh pr create --base main          # or open the PR on GitHub
   ```
   Fill in the PR description as listed in CLAUDE.md's Git rules, and assign your partner as reviewer.
5. **The partner reviews.**
   - Read the whole diff and pull the branch to run it.
   - Go through the review checklists in `docs/lectures/` and the affected acceptance checks in SPEC.md.
   - Ask the author to explain one or two lines without the agent.
   - Request changes or approve. Real findings go into REVIEW_LOG.md.
6. **The reviewer merges** with a squash merge and deletes the branch on GitHub.
7. Both partners:
   ```
   git switch main
   git pull
   git branch -d feature/<name>       # author only, after the merge
   ```

## When main moved while you're on a branch
```
git switch main
git pull
git switch feature/<name>
git merge main
```
Use merge, not rebase, so you never need a force push. If there are conflicts, resolve them yourself. You may ask Claude to explain both sides, but read the result before you commit it. Then build and test again.

## Avoiding conflicts
- Each task in docs/TASKS.md owns specific files. Touch another task's files only after agreeing on it with your partner.
- Both partners may add lines to `strings.xml`, `REVIEW_LOG.md` and CLAUDE.md's "Rules from review". Add at the end and keep PRs short-lived. Conflicts there are easy to resolve.
- Merge small PRs often. Don't sit on a big branch for a week.

## Submitting
After the last PR is merged and both partners have run the final acceptance checks on `main`:
```
git switch main
git pull
git tag a1
git push origin a1
```
Check on GitHub that the tag is on the right commit and that no secrets or `local.properties` were ever committed.
