# Changing a contract

A contract is changed in its source, which is written in [TypeSpec](https://typespec.io), and everything else follows
from it. Who serves and who calls it agrees first; [the contracts](contracts.md) name them.

## The steps

1. Change `spec/<contract>/main.tsp`. How a call, an error, a stream or a member is written is in
   [spec/README.md](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/README.md).
2. Raise the version in its `@info`, as [below](#which-number-rises), and in [contracts.md](contracts.md). A change to
   what a caller has to know goes into the contract's page.
3. Generate: `bash generate.sh <generators>`, then `bash tools/generate-dart.sh generated/openapi/3.1 generated/dart`.
4. Make the new version's baseline: `node tools/check-versions.mjs --write`.
5. Run the checks below, and commit the source, what was generated and the baseline together.

## What it needs

| Tool | Where it is pinned |
|---|---|
| Node | `tools/pins/node-linux-x64` |
| TypeSpec | `package-lock.json`; `npm ci --ignore-scripts` installs it |
| Dart | `tools/pins/dart-linux-x64` |
| openapi-generator, google-java-format | `tools/pins/`, and their digests again in `tools/generators.sha256`, which `generate.sh` checks |
| JDK 25 | porelo-machines, as for the build itself |

`<generators>` is a folder with the two jars under the names their addresses end with. Each file under `tools/pins/` is
one line, `<url> <sha256>`. TypeSpec, Dart and both jars decide how a generated file looks, so a pin is moved together
with a fresh generation.

## Which number rises

`tools/check-versions.mjs` compares each contract's 3.1 file with its baselines, `baselines/<contract>/<version>.json`,
the same file at an earlier version. Which side writes a schema it tells by whether a call's request or its answer
reaches it.

| Change | In a request | In an answer |
|---|---|---|
| A call, member, type, error, stream or function removed or renamed | major | major |
| A path, method, status, type, `x-porelo-stream` or a function's mandatory mark changed | major | major |
| Members of a model change their order | major | major |
| A new optional member | minor | minor |
| A new required member | major | minor |
| A member made required | major | minor |
| A member made optional | minor | major |
| `null` newly allowed | minor | major |
| `null` no longer allowed | major | minor |
| A word added to a closed list | minor | major |
| A text given an open list of words | minor | minor |
| A word added to an open list | minor | minor |
| A word removed from a list | major | minor |
| A bound made wider, such as a greater `maxLength` | minor | major |
| A bound made tighter | major | minor |
| A new call, type, error or optional function | minor | minor |
| A function named at a member that had none | minor | minor |
| The function named at a member changed or taken away | major | major |
| A new mandatory function | major | major |
| `x-mcp-access` or `x-needs-right` named at a call that had none | minor | minor |
| `x-mcp-access` or `x-needs-right` changed or taken away | major | major |
| `x-porelo-task` put on a call that had none | major | major |
| `x-porelo-task` taken off a call | minor | minor |
| Another reason in a call's `x-porelo-task` | neither | neither |
| Descriptions, summaries, tags, examples and `x-mcp` | neither | neither |
| Anything else | major | major |

- **What both sides write** takes the stricter of the two columns. Every document of `Transport`, `Filter` and `Setup` counts as
  such, since no call says who writes it.
- **What no call of another contract reaches** is an event of a stream, so an answer.
- **A new mandatory function is a break**, since a server of the same major that lacks it is no longer used.
- **What the check has no rule for asks for a major**, so a new mark never passes unseen.

It also refuses:

- a contract without a baseline, and a version without one of its own;
- a version lower than its highest baseline;
- baselines whose contract is gone: a contract is taken out together with its folder under `baselines/`.

Each baseline is compared with the next of its major too, so one written for a break does not hide it. A finding is one
line:

```
review: PullRequestAnswer.mergeCommit: the member is removed: the major must rise
```

## The checks

The Build runs these before Maven, in a job that holds no secret:

| Check | What it refuses |
|---|---|
| `node tools/check-versions.mjs` | A change the contract's version does not carry |
| `bash tools/check-generated.sh <generators>` | A file under `generated/` that differs from a fresh generation, is missing, or is one nothing makes |
| `node --test tools/test/*.test.mjs` | A fault in the tools |
| `bash tools/test/dart.sh` | A fault in the Dart packages |

## What is written by hand

Everything a contract says is generated. By hand is only what that stands on: Json and the types of `base/`, the HTTP
library, its stand-in, and `generated/dart/porelo_contracts_wire`. In the other two Dart packages `lib/` is generated;
`pubspec.yaml`, `pubspec.lock`, `README.md`, `LICENSE`, `analysis_options.yaml` and `test/` are by hand, and the check
of the generated files leaves them out.
