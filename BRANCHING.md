# Branching Model

## Overview

This project uses a feature-branch workflow. Each feature was developed on a dedicated
`feature/*` branch and then integrated into the integration branch `develop`.

## Branch Structure

### Long-lived Branches

- **`main`**: Production-ready branch. It points to the final `develop` state after all
  features were integrated, tested, and passed static analysis.
- **`develop`**: Integration branch where feature branches are merged before release.

### Feature Branches

- **`feature/domain-model`**: Core domain model, data structures, and result/error types.
- **`feature/persistence`**: File-based JSON storage, repository abstraction, backup and recovery.
- **`feature/cli-interface`**: Service layer and Clikt command-line interface.

Feature branches were created from `develop` and merged back into `develop` with a
`--no-ff` merge commit, so the per-feature integration history is preserved.

## Integration History

```
master (initial project scaffold)
  └─ develop
       ├─ Merge feature/domain-model  (02c2a9e)
       ├─ Merge feature/persistence   (0412c6e)
       └─ Merge feature/cli-interface (90da442)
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
