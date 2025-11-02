# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**EnvFile Runner** is an IntelliJ Platform plugin that automatically loads environment variables from `.env` files into Run Configurations. It supports the `${VARIABLE_NAME}` syntax for referencing values, making environment management seamless.

**Plugin Details:**
- Plugin ID: `com.github.furkaanasik.envfilerunner`
- Plugin Name: EnvFile Runner
- Package: `com.github.furkaanasik.envfilerunner`
- Target Platform: IntelliJ IDEA Community Edition (IC) 2024.3.6
- Minimum Build: 243
- Language: Kotlin with JVM toolchain 21
- Version: 0.0.1

**Key Features:**
- Parse `.env` files in standard `KEY=VALUE` format
- Replace `${VARIABLE_NAME}` patterns in environment variables
- Persist settings per run configuration
- Hook into IntelliJ's run configuration lifecycle

## Build System

This project uses Gradle (version 9.0.0) with Kotlin DSL. Dependencies are managed through Gradle version catalog in `gradle/libs.versions.toml`.

### Common Commands

**Build and Run:**
```bash
./gradlew buildPlugin              # Build plugin ZIP for distribution
./gradlew runIde                   # Launch IDE with plugin for testing
./gradlew runIdeForUiTests         # Launch IDE for UI test automation
```

**Testing:**
```bash
./gradlew test                     # Run all tests
./gradlew testIdePerformance       # Run performance tests
```

**Code Quality:**
```bash
./gradlew qodana                   # Run Qodana code quality analysis
./gradlew koverXmlReport           # Generate code coverage report
```

**Verification:**
```bash
./gradlew verifyPlugin             # Check binary compatibility with IDEs
./gradlew verifyPluginProjectConfiguration  # Validate project configuration
./gradlew verifyPluginStructure    # Validate plugin.xml and structure
```

**Plugin Utilities:**
```bash
./gradlew buildSearchableOptions   # Build UI component search index
./gradlew printBundledPlugins      # List available bundled plugins
./gradlew prepareSandbox           # Prepare sandbox environment
```

**Publishing (requires environment variables):**
```bash
./gradlew signPlugin               # Sign plugin ZIP (needs CERTIFICATE_CHAIN, PRIVATE_KEY, PRIVATE_KEY_PASSWORD)
./gradlew publishPlugin            # Publish to JetBrains Marketplace (needs PUBLISH_TOKEN)
```

## Project Architecture

### Core Components

**Parser Layer (`src/main/kotlin/.../parser/`):**
- `EnvFileParser`: Parses `.env` files into `Map<String, String>`
  - Supports `KEY=VALUE` format
  - Ignores comments (lines starting with `#`) and empty lines
  - Handles equals signs in values
  - Thread-safe (uses `object` singleton)
- `VariableReplacer`: Replaces `${VAR_NAME}` patterns
  - Uses regex pattern: `\$\{([^}]+)\}`
  - Returns original pattern if variable not found
  - Can replace in single strings or entire maps

**Settings Layer (`src/main/kotlin/.../settings/`):**
- `EnvFileSettings`: Persists configuration using `PersistentStateComponent`
  - Stores settings in `envFileRunner.xml`
  - Maps run configuration ID to `EnvFileConfig` (enabled flag + file path)
  - Application-level service (`Service.Level.APP`)
  - Accessed via `EnvFileSettings.getInstance()`

**Extension Layer (`src/main/kotlin/.../extension/`):**
- `EnvFileRunConfigurationExtension`: Hooks into run lifecycle
  - Extends `RunConfigurationExtension`
  - Key methods:
    - `isApplicableFor()`: Determines if extension applies to config
    - `isEnabledFor()`: Checks if enabled for specific config
    - `updateJavaParameters()`: Called before run - loads .env and replaces variables
    - `readExternal()/writeExternal()`: XML serialization for run config persistence
  - Generates unique config IDs using `${type.id}:${name}` format

**UI Layer (`src/main/kotlin/.../ui/`):**
- `EnvFileConfigurable`: Settings editor for run configurations
  - Extends `SettingsEditor<RunConfigurationBase<*>>`
  - Provides checkbox to enable/disable .env support
  - File picker for selecting .env file
  - Integrates with run configuration dialog

### Configuration Files

**plugin.xml (`src/main/resources/META-INF/plugin.xml`):**
- Declares two extension points:
  - `<runConfigurationExtension>`: Registers `EnvFileRunConfigurationExtension`
  - `<applicationService>`: Registers `EnvFileSettings`
- Dependencies: `com.intellij.modules.platform` and `com.intellij.modules.java`
- Plugin description extracted from README.md between markers during build

**gradle.properties:**
- Plugin metadata: `pluginGroup`, `pluginName`, `pluginVersion`, `pluginRepositoryUrl`
- Platform: IC (Community Edition) 2024.3.6, minimum build 243
- **Important**: `platformBundledPlugins = com.intellij.java` is required for `RunConfigurationExtension` and `JavaParameters` APIs

### Testing

**Unit Tests (`src/test/kotlin/.../parser/`):**
- `EnvFileParserTest`: Tests .env file parsing
  - Simple key-value pairs
  - Comments and empty lines
  - Equals signs in values
  - Whitespace trimming
  - Invalid lines
  - Actual file I/O
- `VariableReplacerTest`: Tests variable replacement
  - Simple and multiple variable replacement
  - Missing variables (keeps original pattern)
  - Complex patterns and special characters
  - Map replacement

**Integration Testing:**
- Use `./gradlew runIde` to launch development IDE
- Test project available in `test-project/` directory
- Create a run configuration, enable .env support, and verify variable replacement

## Development Notes

**Run Configuration Flow:**
1. User opens Run/Debug Configurations dialog
2. `EnvFileConfigurable` UI shows checkbox and file picker
3. Settings saved to `EnvFileSettings` when user clicks Apply
4. When user runs the configuration:
   - `isEnabledFor()` checks if .env support is enabled
   - `updateJavaParameters()` is called before execution
   - .env file is parsed via `EnvFileParser`
   - Environment variables are replaced via `VariableReplacer`
   - Program starts with resolved variables

**Key Implementation Details:**
- Configuration IDs use format `${type.id}:${name}` to uniquely identify run configs
- Settings are persisted globally (application-level), not per-project
- Variable replacement preserves original `${VAR}` if variable not found in .env
- Parser is forgiving: ignores malformed lines, missing files return empty map
- Regex pattern `\$\{([^}]+)\}` captures variable name between `${` and `}`

**Limitations:**
- Only supports single-line values in .env files
- No quote removal (quotes are kept as-is)
- Only works with run configurations that use `JavaParameters`
- No encryption or secure storage of .env values

**Future Enhancements:**
- Add multiline value support
- Quote handling (remove surrounding quotes)
- Support for .env.local, .env.production, etc.
- Variable validation before run
- Import/export .env configurations
