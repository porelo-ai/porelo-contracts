# Review

A pull request and the conversation on it, whatever forge it is on. The adapter reads and writes; it judges nothing.

**Served by** porelo-adapters. **Called by** `porelod`, the command line, the gate, the planner.

For example, `POST /Review/Merge` with

```json
{
  "api": "https://git.example.org/",
  "token": "<token>",
  "url": "https://git.example.org/shop/web/pulls/7",
  "head": "0123456789abcdef0123456789abcdef01234567"
}
```

is answered with

```json
{"mergeCommit": "89abcdef0123456789abcdef0123456789abcdef"}
```

## What it does

- **`PullRequest`** answers the facts of one, **`PullRequestOf`** finds the open one of a branch, and **`PullRequests`**
  lists them. Each answers the number beside the address.
- **`Comments`** reads the whole conversation, page by page.
- **`OpenPullRequest`**, **`Post`** and **`Resolve`** take part in it.
- **`Approve`**, **`Merge`** and **`Close`** finish it.
- **`Fork`**, **`Account`** and **`SignIn`** prepare the way.

## What to know

- **`Approve` and `Merge` name the commit they are meant for.** If the pull request has moved on, the answer is
  `HeadMoved` and nothing is done.
- **`WriteOutcomeUnknown` means it may have happened.** Read before you write again.
- **A conversation is a document of its own form**, the [review profile](../using.md#you-use-another-language), not that
  of a forge. A thread whose lines changed since it was written is marked `porelo/outdated`, with the commit it was
  written against.
- **The token goes only to the instance `api` names**; an address at another host is refused before any request.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/review/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/review.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/review.yaml).
