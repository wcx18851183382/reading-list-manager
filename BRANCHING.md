# Branching Model

## Overview

This project follows a feature-branch workflow with pull requests for code review and integration.

## Branch Structure

### Main Branches

- **`main`**: The production-ready branch. All code on `main` has passed review, testing, and analysis.
- **`develop`**: The integration branch where features are merged before going to `main`.

### Supporting Branches

- **`feature/*`**: Feature branches for developing new functionality
  - Created from: `develop`
  - Merged back to: `develop` via pull request
  - Naming convention: `feature/short-description` (e.g., `feature/domain-model`, `feature/persistence`)

## Workflow

1. **Create a feature branch** from `develop`:
   ```bash
   git checkout develop
   git pull origin develop
   git checkout -b feature/new-feature
   ```

2. **Develop and commit** your changes:
   ```bash
   git add .
   git commit -m "feat: Add new feature"
   ```

3. **Push to remote** and **create a pull request**:
   ```bash
   git push -u origin feature/new-feature
   ```
   Then create a PR on GitHub from `feature/new-feature` to `develop`.

4. **Code review**: The PR must be reviewed and approved before merging.

5. **Merge**: Once approved and all checks pass, merge the PR into `develop`.

6. **Delete the feature branch** after merging (optional but recommended).

## Pull Request Requirements

- Clear title and description
- All tests must pass
- Static analysis must pass with no unresolved findings
- At least one approval required

## Release Process

When ready to release:

1. Merge `develop` into `main` via pull request
2. Tag the release on `main`: `git tag -a v1.0.0 -m "Release v1.0.0"`
3. Push the tag: `git push origin v1.0.0`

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
