#!/usr/bin/env bash
# Makes generated/openapi, generated/json-schema and generated/java from spec/: generate.sh <folder of the generators>
# The folder holds the two jars tools/generators.sha256 names; node_modules comes from `npm ci`.
set -euo pipefail
generators=$(cd "$1" && pwd)
cd "$(dirname "$0")"
(cd "$generators" && sha256sum --check --quiet "$OLDPWD/tools/generators.sha256")
generator=$generators/openapi-generator-cli-7.27.0.jar
formatter=$generators/google-java-format-1.36.0-all-deps.jar
work=$(mktemp -d)
trap 'rm -r -- "$work"' EXIT

list() { node -p 'const c = JSON.parse(require("fs").readFileSync("tools/contracts.json", "utf8")); '"$1"; }

# Runs what stands in its arguments in the background and keeps its output until it failed.
running=()
start() {
    local name=$1
    shift
    "$@" >"$work/$name.log" 2>&1 &
    running+=("$!:$name")
}
finish() {
    local each failed=0
    for each in "${running[@]}"; do
        wait "${each%%:*}" || {
            echo "generate: ${each#*:} failed" >&2
            cat "$work/${each#*:}.log" >&2
            failed=1
        }
    done
    running=()
    return "$failed"
}

compile() { npx --no-install tsp compile "spec/$1/main.tsp" --config tspconfig.yaml --output-dir "$work/$1"; }
schemas() {
    npx --no-install tsp compile "spec/$1/main.tsp" --config "$PWD/tools/tspconfig-json-schema.yaml" \
        --output-dir "$work/schema-$1"
}

contracts=$(list 'Object.values(c).flatMap((jar) => jar.contracts).join("\n")')
count=0
for contract in $contracts; do
    start "compile-$contract" compile "$contract"
    count=$((count + 1))
    # A compiler takes about half a gigabyte.
    [ $((count % 8)) -ne 0 ] || finish
done
finish
for contract in $(list 'Object.values(c).flatMap((jar) => jar.schemas ?? []).join("\n")'); do
    start "schema-$contract" schemas "$contract"
done
finish

mkdir -p "$work/openapi/3.1" "$work/openapi/3.2" "$work/json-schema"
for contract in $contracts; do
    for format in yaml json; do
        cp "$work/$contract/@typespec/openapi3/3.1.0/openapi.$format" "$work/openapi/3.1/$contract.$format"
    done
    cp "$work/$contract/@typespec/openapi3/3.2.0/openapi.yaml" "$work/openapi/3.2/$contract.yaml"
done
for folder in "$work"/schema-*/; do
    name=$(basename "$folder")
    cp -r "$folder/@typespec/json-schema" "$work/json-schema/${name#schema-}"
done
node tools/join-daemon.mjs "$work/openapi/3.1" "$work/openapi/daemon.json" "$work/openapi/daemon-task.json"

for jar in $(list 'Object.keys(c).join("\n")'); do
    start "java-$jar" bash tools/generate-java.sh "$generator" "$formatter" "$work/openapi/3.1" "$jar" "$work/java/$jar"
done
finish

mkdir -p generated
for made in openapi json-schema java; do
    # Everything here is made above, so a contract taken out leaves no file behind.
    [ ! -e "generated/$made" ] || rm -r "generated/$made"
    cp -r "$work/$made" "generated/$made"
done
