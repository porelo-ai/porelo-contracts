# Adapter

What an adapter is: Porelo asks it first and then calls only what it named. Every adapter serves it beside its other
contracts.

**Served by** every adapter. **Called by** `porelod`, the command line, the planner.

For example, `POST /Adapter/Describe` with

```json
{}
```

is answered with

```json
{
  "adapter": "example",
  "services": [
    {
      "name": "build",
      "contract": "Build",
      "version": "4.0",
      "functions": [
        "read-status"
      ],
      "credentialKinds": [
        "token"
      ]
    }
  ]
}
```

## What it does

- **`Describe`** answers the adapter's name, each service with its contract, version, functions and kinds of credential,
  and the facts of its forge.

## What to know

- **Name only what you serve.** A function that is not named is never called.
- **An adapter is refused before any call** if it lacks a mandatory function, or names a contract, a major or a function
  Porelo does not know.
- **An older minor of the same major is accepted**; a newer one than Porelo's is not.
- **It answers `describe` on the command line too.**
- **What only the forge's adapter knows stands here**: the pages for keys, the ref of a pull request, the user name git
  sends with a token, and the name to show. A caller that misses one says so and never fills in that of another forge.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/adapter/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/adapter.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/adapter.yaml).
