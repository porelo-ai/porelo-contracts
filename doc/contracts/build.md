# Build

Where a branch points, and what the build of a commit did, read from a forge or a build server.

**Served by** porelo-adapters. **Called by** `porelod`, the command line, the gate, the planner.

For example, `POST /Build/Head` with

```json
{
  "upstream": "https://git.example.org/shop/web.git",
  "api": "https://git.example.org/",
  "token": "<token>",
  "branch": "main"
}
```

is answered with

```json
{"commit": "0123456789abcdef0123456789abcdef01234567"}
```

## What it does

- **`Head`** answers the commit of a branch.
- **`Build`** answers the verdict of a commit's build and its jobs, with the logs of those that failed, unless `logs`
  says otherwise.

## What to know

- **An empty `commit` means there is no such branch.**
- **Logs are the function `read-log`**, which an adapter may leave out. Ask with `logs: "none"` for the status alone.
- **While a build runs**, the runs are named and the jobs are empty until one has failed or all are done.

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/build/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/build.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/build.yaml).
