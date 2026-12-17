#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/test-deps
get() { if [[ ! -s "$2" ]]; then curl --fail --location --silent --show-error "$1" --output "$2.tmp"; mv "$2.tmp" "$2"; fi; }
base=https://repo.maven.apache.org/maven2
get "$base/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar" build/test-deps/ecj.jar
get "$base/com/google/zxing/core/3.5.3/core-3.5.3.jar" build/test-deps/zxing.jar
get "$base/org/json/json/20240303/json-20240303.jar" build/test-deps/json.jar
export ECJ_JAR="$PWD/build/test-deps/ecj.jar" ZXING_JAR="$PWD/build/test-deps/zxing.jar" JSON_JAR="$PWD/build/test-deps/json.jar"
exec ./test.sh "${1:-all}"
