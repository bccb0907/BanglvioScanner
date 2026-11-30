#!/bin/sh
set -e

APP_HOME=$(cd "$(dirname "$0")" && pwd)
GRADLE_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ ! -f "$GRADLE_JAR" ]; then
  mkdir -p "$APP_HOME/gradle/wrapper"
  curl -fsSL "https://raw.githubusercontent.com/gradle/gradle/v8.2.0/gradle/wrapper/gradle-wrapper.jar" -o "$GRADLE_JAR"
fi

exec java -Xmx2048m -jar "$GRADLE_JAR" "$@"
