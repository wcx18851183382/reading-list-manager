# Reading List Manager

A command-line application written in Kotlin for managing a personal reading list.

## Project Purpose

This application helps users maintain a personal reading list by:
- Adding and managing books
- Tracking reading progress
- Organizing books into categories
- Persisting data between sessions

## Development Status

🚧 **In Development** - This project is being built as part of the Software Development Tools course assignment.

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
# After building
java -jar build/libs/reading-list-manager.jar help
```

## Development Workflow

See [BRANCHING.md](BRANCHING.md) for details on our branching model and pull request workflow.

## Project Structure

```
reading-list-manager/
├── src/
│   ├── main/kotlin/          # Application source code
│   └── test/kotlin/          # Test suite
├── build.gradle.kts          # Build configuration
├── settings.gradle.kts       # Project settings
├── BRANCHING.md              # Branching model documentation
└── README.md                 # This file
```

## Testing

```bash
./gradlew test
```

## Static Analysis

```bash
./gradlew runAnalysis
```

## Toolchain

- **Language**: Kotlin 2.0.0
- **Build System**: Gradle 8.5 (via wrapper)
- **CLI Framework**: Clikt 4.2.0
- **Testing**: JUnit 5 + Kotest
- **Static Analysis**: Detekt + Ktlint
- **Coverage**: JaCoCo

## Author

Wang Chenxu (202583930022)

## License

This project is developed for educational purposes.
