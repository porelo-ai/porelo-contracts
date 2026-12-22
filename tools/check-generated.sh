#!/usr/bin/env bash
# Holds generated/ to a fresh generation: check-generated.sh <folder of the generators>, the folder generate.sh takes.
# Generates into a copy that starts with the files written by hand alone, so one nothing makes any more is told too.
set -euo pipefail
generators=$(cd "$1" && pwd)
cd "$(dirname "$0")/.."
root=$PWD
[ -d node_modules ] || {
    echo "check-generated: there is no node_modules; 'npm ci --ignore-scripts' makes it" >&2
    exit 1
}
work=$(mktemp -d)
trap 'rm -r -- "$work"' EXIT

cp -r spec templates tools generate.sh package.json tspconfig.yaml "$work/"
ln -s "$root/node_modules" "$work/node_modules"
mkdir -p "$work/generated/dart"
cp -r generated/dart/porelo_contracts_wire "$work/generated/dart/"
for package in daemon planner; do
    folder=generated/dart/porelo_contracts_$package
    mkdir "$work/$folder"
    for hand in pubspec.yaml pubspec.lock README.md LICENSE analysis_options.yaml test; do
        cp -r "$folder/$hand" "$work/$folder/"
    done
done

bash "$work/generate.sh" "$generators"
bash "$work/tools/generate-dart.sh" "$work/generated/openapi/3.1" "$work/generated/dart"

# .dart_tool is what 'dart pub get' leaves beside a package.
status=0
found=$(LC_ALL=C diff -rq --exclude=.dart_tool generated "$work/generated") || status=$?
case $status in
0) echo "generated/ is what its source makes" ;;
1)
    echo "check-generated: generated/ is not what its source makes:" >&2
    # diff's own words, with the copy's folder named for what it is.
    printf '%s\n' "${found//"$work/generated"/a fresh generation}" >&2
    exit 1
    ;;
*) exit "$status" ;;
esac
