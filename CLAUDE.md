# Project rules

## Commits

Commit after each feature or fix is done, so separate pieces of work stay in separate commits.

- One feature or fix per commit, with a message saying what changed.
- Build and run the tests first: `./gradlew testDebugUnitTest assembleDebug`. If something fails or was not run, say so.
- Stage only the files that belong to that feature, not everything with `git add -A`.
- Do not push unless asked.
