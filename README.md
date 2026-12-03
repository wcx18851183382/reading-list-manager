# Reading List Manager

A command-line application written in Kotlin for managing a personal reading list with persistent storage.

## Features

- **Book Management**: Add, list, remove, update, move and search books
- **Category System**: Organize books with hierarchical categories; remove a category and move its books back to the default category
- **Reading Progress**: Track status (TO_READ, READING, COMPLETED); filter the book list by status
- **Rating System**: Rate books 1-5 stars
- **Notes**: Add personal notes to books
- **Persistent Storage**: JSON-based storage with atomic writes and backup
- **Data Integrity**: Automatic backup and recovery from corruption
- **Search**: Find books by title or author

## Architecture

- **Domain Layer**: Core business logic with Book, Category, ReadingList
- **Persistence Layer**: Repository pattern with file-based storage
- **Service Layer**: Business logic coordination
- **CLI Layer**: Command-line interface using Clikt
- **Testing**: 130 unit tests with JUnit 5 + Kotest

## Prerequisites

- JDK 17 or higher
- Git

## Build Instructions

```bash
# Clone the repository
git clone https://github.com/wcx18851183382/reading-list-manager.git
cd reading-list-manager

# Build the project (Gradle wrapper is included)
./gradlew clean build

# On Windows
gradlew.bat clean build
```

## Running the Application

```bash
# Using Gradle (recommended during development)
./gradlew run --args="<command>"

# Or use the shadow JAR (located under the build output directory, libs/)
java -jar <build-output-dir>/libs/reading-list-manager.jar <command>
```

## Usage Examples

### Book Management

```bash
# Add a book
reading-list book add "Clean Code" "Robert Martin" 9780132350884 --category Programming

# List all books
reading-list book list

# Update book status
reading-list book update 9780132350884 --status READING

# Rate a book
reading-list book update 9780132350884 --rating 5

# Add or update notes for a book
reading-list book update 9780132350884 --notes "Re-read chapter two"

# Search books by title or author
reading-list book search "martin"

# Remove a book
reading-list book remove 9780132350884
```

### Category Management

```bash
# Add a category
reading-list category add "Fiction" --description "Fiction books"

# Add a subcategory
reading-list category add "SciFi" --parent "Fiction"

# List categories
reading-list category list
```

### Statistics

```bash
# View reading statistics
reading-list stats
```

## Project Structure

```
reading-list-manager/
├── src/
│   ├── main/kotlin/com/nuist/setu/readinglist/
│   │   ├── domain/           # Core domain models
│   │   ├── persistence/      # Data storage layer
│   │   ├── service/          # Business logic
│   │   ├── app/              # CLI application
│   │   └── exception/        # Exception hierarchy
│   └── test/kotlin/          # Test suite (130 tests)
├── config/detekt/            # Static analysis config
├── gradle/wrapper/           # Gradle wrapper
├── build.gradle.kts          # Build configuration
├── settings.gradle.kts       # Project settings
├── BRANCHING.md              # Git workflow documentation
└── README.md                 # This file
```

## Development Workflow

This project uses a branch-per-change workflow: each feature was developed on its own `feature/*` branch, and a later fix was handled on a dedicated `fix/*` branch, before being integrated into `develop`. See [BRANCHING.md](BRANCHING.md) for the branch model.

**Feature branches (merged via pull requests):**
- Domain Model (`feature/domain-model`, PR #2)
- Persistence Layer (`feature/persistence`, PR #3)
- CLI Interface (`feature/cli-interface`, PR #4)
- Book Category Actions (`feature/book-category-actions`, PR #5)

**Fix branches:**
- CLI Error Handling (`fix/cli-error-handling`, PR #6) — search and notes wired into the CLI, validation and persistence failures surfaced as `Result.Failure`, ISBN-keyed book index, trimmed exception hierarchy.
- Update Option Guard (`fix/update-empty-option`, PR #7) — reject `book update` when no update option is supplied; clarify the instruction-coverage quality gate.

Feature and fix changes were integrated into `develop` through pull requests #2 to #7; later documentation-only revisions were committed directly to `develop`.

## Testing

```bash
# Run all tests
./gradlew test

# Run with coverage report
./gradlew test jacocoTestReport

# View coverage report (build output is under ~/rlm-build-output on this machine)
open ~/rlm-build-output/reports/jacoco/test/html/index.html
```

## Static Analysis

```bash
# Run Detekt
./gradlew detekt

# Run Ktlint
./gradlew ktlintCheck

# Auto-fix Ktlint issues
./gradlew ktlintFormat
```

### Suppressions

Two `@Suppress("TooGenericExceptionCaught")` annotations are used in the persistence layer (`FileStorage`, `FileBasedReadingListRepository`). They are intentional: the persistence boundary catches IO and serialization exceptions of varying types, wraps them into a typed `PersistenceException` / `Result.Failure`, and prevents low-level exceptions from leaking into the CLI layer. No other Detekt or Ktlint suppression is used.

## Data Storage

Data is stored in `~/.reading-list/reading-list.json` with:
- Atomic writes using temp-file-then-rename
- Automatic backup to `.backup` file
- Recovery from corrupted files

## Toolchain

- **Language**: Kotlin 2.0.0
- **Build System**: Gradle 9.6.1 (via wrapper)
- **CLI Framework**: Clikt 4.2.0
- **Serialization**: kotlinx.serialization 1.6.0
- **Testing**: JUnit 5.10.0 + Kotest 5.8.0
- **Static Analysis**: Detekt 1.23.4 + Ktlint 11.6.1
- **Coverage**: JaCoCo
- **Distribution**: Shadow plugin for fat JAR

## Third-party Libraries and References

The following open-source libraries and tools are used in this project. Versions are pinned in `build.gradle.kts`; the source links point to the official project repositories or sites.

| Library / Tool | Version | Role | Source |
| --- | --- | --- | --- |
| Kotlin | 2.0.0 | Implementation language | https://kotlinlang.org |
| Gradle | 9.6.1 (wrapper) | Build system | https://gradle.org |
| Clikt | 4.2.0 | CLI argument parsing | https://github.com/ajalt/clikt |
| kotlinx.serialization | 1.6.0 | JSON serialization | https://github.com/Kotlin/kotlinx.serialization |
| JUnit Jupiter | 5.10.0 | Test runner | https://github.com/junit-team/junit5 |
| Kotest | 5.8.0 | Test assertions | https://github.com/kotest/kotest |
| Detekt | 1.23.4 | Kotlin static analysis | https://github.com/detekt/detekt |
| Ktlint | 11.6.1 | Code style check | https://github.com/pinterest/ktlint |
| JaCoCo | bundled | Coverage reporting | https://www.jacoco.org |
| Shadow | 9.3.0 | Fat JAR packaging | https://github.com/GradleUp/shadow |

## Reflection

Using this toolchain changed how the work is done in a few concrete ways:

- **Version control first.** Splitting changes into per-branch commits with conventional commit messages keeps the work organised, instead of handing in one final upload of finished code.
- **Reproducible builds.** The committed Gradle wrapper and pinned dependency versions mean the same build can be reproduced from a clean clone, rather than relying on whatever is installed on one machine.
- **Tests as a safety net.** Writing tests for domain rules, persistence, service logic and CLI parsing lets changes be made with confidence; the JaCoCo report shows which behaviour is actually covered.
- **Automated quality checks.** Detekt and Ktlint catch style and likely defects early, so review time is spent on design rather than formatting.
- **Layers keep concerns separate.** The domain, persistence, service and CLI layers communicate through simple interfaces, which made each part easier to test and reason about.

## Author

Wang Chenxu (202583930022)  
Nanjing University of Information Science & Technology

## License

This project is developed for educational purposes as part of the Software Development Tools course.
