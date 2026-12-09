#!/bin/sh
set -e

VERSION=1.25.2
JAR=.cache/google-java-format-$VERSION-all-deps.jar

if [ ! -f "$JAR" ]; then
  mkdir -p .cache
  curl -fsSL -o "$JAR" \
    "https://github.com/google/google-java-format/releases/download/v$VERSION/google-java-format-$VERSION-all-deps.jar"
fi

java -jar "$JAR" --replace "$@"
