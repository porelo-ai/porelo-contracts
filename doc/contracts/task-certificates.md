# TaskCertificates

The certificates that prove which task wrote something, for a person who issues them and for a service that has to know
its caller.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskCertificates/VerifySignature` with

```json
{
  "service": "planner",
  "project": "shop",
  "bytes": "<the signed request, base64>",
  "signature": "<the SSH signature, base64>"
}
```

is answered with

```json
{"principal": "task:shop:fix-login", "project": "shop", "task": "fix-login"}
```

## What it does

- **`Certify`** answers a start that waits for its certificate.
- **`KeyStock`**, **`CertifyStock`**, **`StockLeft`** and **`EndStock`** keep certified keys ready, for tasks that start
  while nobody is there.
- **`SignFor`** signs a task's request to a service, and **`VerifySignature`** tells that service whose task it was.

## What to know

- **Porelo does not issue a certificate itself**: it makes the key, and the person's own program certifies it.
- **`SignFor` works only on a task's own socket**, and only for a service the project file names as signed.
- **A stock belongs to one project and one purpose**, a text you choose; Porelo reads nothing from it.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-certificates/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-certificates.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-certificates.yaml).
