#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
# Copy the official, pinned Gradle Quickstart wrapper (including its checksum).
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
git init -q "$tmp"
git -C "$tmp" fetch --depth 1 https://github.com/gradle/gradle-build-scan-quickstart.git 23910b3662d17ba42b8f1e43b15cf415172462f4
git -C "$tmp" checkout --quiet FETCH_HEAD
mkdir -p gradle/wrapper
cp "$tmp/gradlew" "$tmp/gradlew.bat" .
cp "$tmp/gradle/wrapper/gradle-wrapper.jar" "$tmp/gradle/wrapper/gradle-wrapper.properties" gradle/wrapper/
chmod +x gradlew
printf 'Gradle wrapper installed. Run ./gradlew build\n'
