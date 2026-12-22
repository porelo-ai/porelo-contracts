#!/usr/bin/env bash
# Tests the Dart: generates the sample contracts' libraries, then analyzes and tests every package, one after another.
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd)
sample=$root/tools/test/dart
node --test "$root/tools/test/generate-dart.test.mjs"
node "$root/tools/generate-dart.mjs" "$sample/lib" "$root"/tools/test/openapi/{sample,second}.json
for package in "$root"/generated/dart/porelo_contracts_{wire,daemon,planner} "$sample"; do
    cd "$package"
    dart pub get --enforce-lockfile >/dev/null
    dart analyze --fatal-infos
    dart test
done
