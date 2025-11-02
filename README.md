# EnvFile Runner - IntelliJ Plugin

![Build](https://github.com/furkaanasik/envfile-runner-intellij/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/MARKETPLACE_ID.svg)](https://plugins.jetbrains.com/plugin/MARKETPLACE_ID)

<!-- Plugin description -->
**EnvFile Runner** is an IntelliJ IDEA plugin that automatically loads environment variables from `.env` files into your Run Configurations. It supports the `${VARIABLE_NAME}` syntax for referencing values from your `.env` file, making it easy to manage environment-specific configurations.

## Features

- 🔧 **Seamless Integration**: Adds `.env` file support to all IntelliJ Run Configurations
- 🔄 **Variable Replacement**: Use `${VAR_NAME}` syntax to reference values from your `.env` file
- 💾 **Persistent Settings**: Your `.env` file selections are saved per run configuration
- 📝 **Standard Format**: Supports standard `.env` file format (`KEY=VALUE`)
- 🎯 **Zero Config**: Works out of the box with all run configuration types

## How It Works

1. Enable `.env` file support in your Run Configuration
2. Select your `.env` file
3. Use `${VARIABLE_NAME}` syntax in your environment variables
4. Run your application - variables are automatically replaced!

### Example

**.env file:**
```bash
API_KEY=secret_key_12345
DB_HOST=localhost
DB_PORT=5432
```

**Run Configuration Environment Variables:**
```bash
API_KEY=${API_KEY}
DATABASE_URL=${DB_HOST}:${DB_PORT}
```

**Result at runtime:**
```bash
API_KEY=secret_key_12345
DATABASE_URL=localhost:5432
```
<!-- Plugin description end -->

## Installation

### From JetBrains Marketplace (Coming Soon)

- Using the IDE built-in plugin system:

  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "EnvFile Runner"</kbd> >
  <kbd>Install</kbd>

### Manual Installation

1. Download the [latest release](https://github.com/furkaanasik/envfile-runner-intellij/releases/latest)
2. Install it manually using <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install plugin from disk...</kbd>

### From Source

```bash
./gradlew buildPlugin
# The plugin ZIP will be in build/distributions/
```

## Usage

### Step 1: Create a .env file

Create a `.env` file in your project root:

```bash
# .env
API_KEY=your_api_key_here
DEBUG=true
DB_HOST=localhost
DB_PORT=5432
```

### Step 2: Configure Your Run Configuration

1. Open **Run** > **Edit Configurations...**
2. Select or create a run configuration
3. In the **EnvFile Runner** section:
   - ☑️ Check **Enable .env file**
   - Click **Browse...** and select your `.env` file
4. In the **Environment variables** section, add variables using the `${VAR}` syntax:
   ```
   API_KEY=${API_KEY}
   DEBUG_MODE=${DEBUG}
   DATABASE_URL=${DB_HOST}:${DB_PORT}
   ```
5. Click **Apply** and **OK**

### Step 3: Run Your Application

When you run your application, the plugin will:
1. Load the `.env` file
2. Replace all `${VARIABLE_NAME}` patterns with actual values
3. Start your application with the resolved environment variables

## .env File Format

The plugin supports the standard `.env` file format:

```bash
# Comments start with #
# Empty lines are ignored

# Simple key-value pairs
KEY=value

# Values with special characters
DATABASE_URL=postgresql://localhost:5432/mydb

# Values with equals signs
MATH=2+2=4

# Quotes are preserved
MESSAGE="Hello World"
```

**Important Notes:**
- One variable per line in the format `KEY=VALUE`
- Lines starting with `#` are treated as comments
- Empty lines are ignored
- Whitespace around `=` is trimmed
- Multiline values are not supported

## Examples

See the `test-project/` directory for a complete working example.

## Development

### Building

```bash
# Build the plugin
./gradlew buildPlugin

# Run tests
./gradlew test

# Run in development IDE
./gradlew runIde

# Verify plugin compatibility
./gradlew verifyPlugin
```

## Requirements

- **IntelliJ IDEA**: 2024.1 or higher
- **Java**: JDK 17 or higher

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Support

If you encounter any issues or have feature requests, please [open an issue](https://github.com/furkaanasik/envfile-runner-intellij/issues).

---

**Developed with ❤️ using Claude Code**

Plugin based on the [IntelliJ Platform Plugin Template](https://github.com/JetBrains/intellij-platform-plugin-template).
