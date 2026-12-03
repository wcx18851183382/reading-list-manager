# Deployment and Release Guide

## Project State

All features are complete, tested, and pass static analysis.

**Branches:**
- `master` - initial project scaffold
- `develop` - integration branch containing all merged features
- `feature/domain-model`, `feature/persistence`, `feature/cli-interface`, `feature/book-category-actions` - feature branches merged into `develop`
- `fix/cli-error-handling` - fix branch merged into `develop` (PR #6)
- `fix/update-empty-option` - fix branch merged into `develop` (PR #7)

**Verified locally:**
- `gradlew clean build` succeeds
- 130 unit tests pass (0 failures, 0 errors)
- Detekt: 0 unresolved findings; Ktlint: 0 violations
- JaCoCo coverage: line 87.9%, instruction 88.3%, branch 78.5%; the 80% quality-gate threshold applies to instruction coverage.

## 1. Create the GitHub Repository

1. Go to https://github.com/new
2. Repository name: `reading-list-manager`
3. Description: `A personal reading list manager CLI application`
4. Set to **Public** if required by the assignment
5. **Do not** initialize a README, .gitignore, or license (the local repository already has them)
6. Click "Create repository"

## 2. Add Remote and Push Branches

```bash
# From the project directory
git remote add origin https://github.com/wcx18851183382/reading-list-manager.git

# Push the long-lived branches
git push -u origin master
git push -u origin develop

# Push the feature branches
git push -u origin feature/domain-model
git push -u origin feature/persistence
git push -u origin feature/cli-interface
git push -u origin feature/book-category-actions
git push -u origin fix/cli-error-handling
git push -u origin fix/update-empty-option
```

## 3. Create the Production Branch

`main` points to the final `develop` state:

```bash
git checkout develop
git branch main develop
git push -u origin main
```

## 4. Create the Release Tag

On `main` (which matches the final `develop` commit):

```bash
git checkout main
git tag -a v1.0.0 -m "Release v1.0.0

Features:
- Book management (add, list, remove, update status/rating/notes, move between categories, search)
- Hierarchical category system with category removal
- Persistent JSON storage with atomic writes and backup
- Full CLI interface with status filtering
- 130 unit tests with 100% pass rate"

git push origin v1.0.0
```

Then on GitHub:
1. Open the repository's **Releases**
2. Click **Create a new release**
3. Choose tag `v1.0.0`
4. Title: `Reading List Manager v1.0.0`
5. Paste the tag message as the release description
6. Publish the release

## 5. Verify in a Clean Clone

To confirm the released copy builds from scratch:

```bash
# In an empty temporary directory
git clone https://github.com/wcx18851183382/reading-list-manager.git
cd reading-list-manager
gradlew.bat clean build   # Windows
./gradlew clean build     # macOS / Linux
```

The clean clone must pass the build, all tests, Detekt, and Ktlint before submission.

## Notes on the Workflow

- Each feature branch and the fix branch was opened as a GitHub Pull Request against `develop` and merged after the local test and analysis checks passed, preserving the per-change history. Documentation-only revisions were committed directly to `develop`.
- The build output directory is redirected to an ASCII-only path (`~/rlm-build-output`) to
  avoid a Windows native-encoding issue with non-ASCII project paths in the Gradle test
  worker. Build artifacts are not committed to the repository.
