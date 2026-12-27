# Machine

The machine itself: whether it can run a task, what is installed, and which limits hold.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Machine/Checkout` with

```json
{"path": "/home/user/shop"}
```

is answered with

```json
{
  "path": "/home/user/shop",
  "branch": "main",
  "origin": "https://git.example.org/shop/web.git",
  "central": "https://git.example.org/shop/web.git"
}
```

## What it does

- **`Doctor`** checks everything a task needs and says what is missing.
- **`Installation`** says what of Porelo is installed.
- **`Limits`** and **`AccountSettings`** answer the settings of the account.
- **`Folder`** and **`Checkout`** let a person pick a folder of this machine.
- **`Tighten`** closes files of Porelo that others could read.

## What to know

- **Paths are those of the daemon's machine**, which need not be yours.
- **Pass `line` of `Limits` on** as `--limits` to a Porelo program you start, and apply the factors to your own time
  limits.
- **`central` of `Checkout` is where an online task's work from there would go**: the address the checkout's own files
  configure, else its `origin`, and `""` when there is neither.
- **`Installation` names each feature this Porelo knows once**, in a fixed order. Pass over a name you do not know.
- **`Tighten` takes `dryRun`**, which only shows what it would change.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/machine/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/machine.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/machine.yaml).
