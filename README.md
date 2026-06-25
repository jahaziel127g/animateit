# Pulgin

A Minecraft Paper plugin for version 1.21.11.

## Setup

1. Install Java 21 or later
2. Clone this repository
3. Run `./gradlew build` to compile the plugin

## Development

The plugin JAR will be located in `build/libs/` after building.

To test the plugin:
1. Download Paper 1.21.11 from https://papermc.io/downloads/all
2. Start the Paper server
3. Place the plugin JAR in the `plugins/` folder
4. Restart the server

## Project Structure

- `src/main/java/com/example/pulgin/` - Java source files
- `src/main/resources/paper-plugin.yml` - Plugin descriptor
- `build.gradle.kts` - Build configuration

## Commands

- `/gradlew build` - Build the plugin
- `/gradlew clean` - Clean build artifacts
