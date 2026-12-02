# My Lovely Gradle

A small, colourful, offline Gradle assistant for developers and AI coding agents. It matches questions against ten curated topics, returns actionable commands and links to official documentation. No LLM, API key, network service or runtime dependencies. It never executes the suggested commands or modifies your projects.

## Quick start

Requires Java 21. Use a GitHub Codespace if you do not have a local development environment.

```sh
# Only needed if the wrapper has not yet been committed:
bash bootstrap-wrapper.sh
./gradlew build
./gradlew installDist
build/install/my-lovely-gradle/bin/my-lovely-gradle --color
```

In the menu, type a number or a question. Enter `topics` to list topics again or `quit` to exit. Windows: use `gradlew.bat` and `build\install\my-lovely-gradle\bin\my-lovely-gradle.bat`.

## For agents and scripts

```sh
build/install/my-lovely-gradle/bin/my-lovely-gradle --plain topics
build/install/my-lovely-gradle/bin/my-lovely-gradle --plain ask "How can I publish a build scan?"
build/install/my-lovely-gradle/bin/my-lovely-gradle --plain ask "How can I use the configuration cache?"
```

Exit code `0`: success; `2`: unknown question or invalid usage. This is a deterministic guide, not a general-purpose chatbot. Ambiguous questions are matched to the most specific known topic; for reliable automation use topic IDs. Use `--plain` to avoid ANSI escapes. No commands are executed on your behalf.

## Testing and quality

```sh
./gradlew clean build
```

JUnit Jupiter behavior-oriented tests cover known questions, unknown input, interactive menu, exit behavior and ANSI/plain output. JaCoCo is configured to fail `check` and `build` below 80% production line coverage. Reports:

- `build/reports/tests/test/index.html`
- `build/reports/jacoco/test/html/index.html`

GitHub Actions runs the same build and uploads test/coverage reports. The wrapper is copied from a pinned official Gradle Build Scan Quickstart revision; commit all four generated wrapper files. The wrapper distribution is checksum-pinned by the upstream properties. Review actions and wrapper updates before changing versions.

## Explore build performance

```sh
./gradlew clean build --scan
./gradlew build --build-cache --scan
./gradlew clean build --build-cache --scan
```

Publishing a Build Scan is optional; review collected information and accept terms only if suitable for your project. Compare task outcomes and build phases. Do not publish sensitive information.

Official docs: https://docs.gradle.org/current/userguide/userguide.html

## License

Apache License 2.0. The official Gradle wrapper retains its upstream notices.
