#!/usr/bin/env bash
# Generates the Dart libraries from the 3.1 files: generate-dart.sh <openapi folder> <out folder>
# <openapi folder> holds <contract>.json for each contract of tools/contracts.json; <out folder> is generated/dart, whose
# packages' pubspec.yaml and analysis_options.yaml are written by hand and say how the code is laid out.
set -euo pipefail
openapi=$(cd "$1" && pwd) out=$(cd "$2" && pwd)
tools=$(cd "$(dirname "$0")" && pwd)

# The layout of the code is the formatter's, so another Dart may write other files.
pinned=3.13.0
found=$(dart --version 2>&1) || {
    echo "generate-dart: dart does not run: $found" >&2
    exit 1
}
[[ $found == "Dart SDK version: $pinned "* ]] || {
    echo "generate-dart: Dart $pinned is wanted, not: $found" >&2
    exit 1
}

for package in daemon planner; do
    names=$(node -p 'JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"))[process.argv[2]].contracts.join("\n")' \
        "$tools/contracts.json" "$package")
    files=()
    while read -r name; do
        files+=("$openapi/$name.json")
    done <<<"$names"
    folder=$out/porelo_contracts_$package
    node "$tools/generate-dart.mjs" "$folder/lib" "${files[@]}"
    # Told the language's version, the formatter needs no `pub get`, so nothing is fetched here.
    (cd "$folder" && dart format --language-version=3.13 lib >/dev/null)
done
