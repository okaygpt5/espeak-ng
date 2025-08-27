#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
LIB_DIR="$SCRIPT_DIR/lib"
mkdir -p "$LIB_DIR"

if [ ! -f "$LIB_DIR/picocli.jar" ]; then
  curl -L -o "$LIB_DIR/picocli.jar" https://repo1.maven.org/maven2/info/picocli/picocli/4.7.5/picocli-4.7.5.jar
fi
if [ ! -f "$LIB_DIR/json.jar" ]; then
  curl -L -o "$LIB_DIR/json.jar" https://repo1.maven.org/maven2/org/json/json/20231013/json-20231013.jar
fi

cd "$REPO_ROOT"
javac -cp "$LIB_DIR/picocli.jar:$LIB_DIR/json.jar" examples/java/*.java
if ! command -v espeak-ng >/dev/null 2>&1; then
  echo "espeak-ng binary not found; attempting installation" >&2
  if command -v apt-get >/dev/null 2>&1; then
    apt-get update >/dev/null 2>&1 && apt-get install -y espeak-ng >/dev/null 2>&1 || true
  fi
fi

if ! command -v espeak-ng >/dev/null 2>&1; then
  echo "Error: espeak-ng is required but was not found. Please install it and re-run." >&2
  exit 1
fi

java -cp ".:$LIB_DIR/picocli.jar:$LIB_DIR/json.jar" examples.java.EspeakCli "$@"
