#!/usr/bin/env bash
# Generates one jar's Java from the 3.1 files: generate-java.sh <generator jar> <formatter jar> <openapi folder> <jar name> <out folder>
set -euo pipefail
generator=$1 formatter=$2 openapi=$3 jar=$4 out=$5
tools=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -r -- "$work"' EXIT
node "$tools/prepare-java.mjs" "$openapi" "$jar" "$work/in"
running=()
for names in "$work"/in/*.names; do
    package=$(basename "$names" .names)
    java -jar "$generator" generate -g java -i "$work/in/$package.json" -o "$work/$package" -t "$tools/../templates/java" \
        --model-package "$package" --global-property models,modelDocs=false,modelTests=false \
        --additional-properties hideGenerationTimestamp=true >"$work/$package.log" 2>&1 &
    running+=("$!:$package")
done
for each in "${running[@]}"; do
    wait "${each%%:*}" || {
        cat "$work/${each#*:}.log" >&2
        exit 1
    }
    node "$tools/place-java.mjs" "$work/in" "${each#*:}" "$work/${each#*:}"
done
exports=()
for package in api code file parser tree util; do
    exports+=(--add-exports "jdk.compiler/com.sun.tools.javac.$package=ALL-UNNAMED")
done
# place-java.mjs sorts the imports as the rest of the repository has them; the formatter's own order is another.
find "$work/in/java" -name '*.java' -print0 | xargs -0 java "${exports[@]}" -jar "$formatter" --aosp --skip-sorting-imports --replace
mkdir -p "$out"
cp -r "$work/in/java/." "$out/"
