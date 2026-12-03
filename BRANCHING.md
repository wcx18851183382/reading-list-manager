# Branching Model

## Overview

This project uses a branch-per-change workflow. Each feature was developed on a dedicated
`feature/*` branch, and a later fix was handled on a `fix/*` branch, before integration into the integration branch `develop`.

## Branch Structure

### Long-lived Branches

- **`main`**: Production-ready branch. It points to the final `develop` state after all
  features were integrated, tested, and passed static analysis.
- **`develop`**: Integration branch where feature branches are merged before release.

### Feature and Fix Branches

- **`feature/domain-model`**: Core domain model, data structures, and result/error types.
- **`feature/persistence`**: File-based JSON storage, repository abstraction, backup and recovery.
- **`feature/cli-interface`**: Service layer and Clikt command-line interface.
- **`feature/book-category-actions`**: Move a book between categories, remove a category, and filter books by reading status.
- **`fix/cli-error-handling`**: Wire search and notes into the CLI, return validation and persistence failures as `Result.Failure`, index books by ISBN, and remove unused exception classes.
- **`fix/update-empty-option`**: Reject `book update` when no update option is supplied; clarify the instruction-coverage quality gate.

Each feature branch and the fix branch was opened as a GitHub Pull Request against `develop`, checked against the local test and analysis results, and merged back into `develop`, so the per-change integration history is preserved. Documentation-only revisions were committed directly to `develop` rather than opened as pull requests.

## Integration History

```
master (initial project scaffold)
  └─ develop
       ├─ Pull Request #2  feature/domain-model
       ├─ Pull Request #3  feature/persistence
       ├─ Pull Request #4  feature/cli-interface
       ├─ Pull Request #5  feature/book-category-actions
       ├─ Pull Request #6  fix/cli-error-handling
       └─ Pull Request #7  fix/update-empty-option
```

## Release Process

1. Ensure `develop` passes `clean build`, all tests, Detekt, and Ktlint.
2. Point `main` at the final `develop` commit.
3. Tag the release on `main`: `git tag -a v1.0.0 -m "Release v1.0.0"`.
4. Push the tag and publish the GitHub Release.

## Commit Message Conventions

We follow conventional commit format:

- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation changes
- `test:` - Adding or updating tests
- `refactor:` - Code refactoring
- `chore:` - Maintenance tasks
- `style:` - Code style changes (formatting, etc.)

Example: `feat: Add book persistence layer`
