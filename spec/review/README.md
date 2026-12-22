# Review

The source of the contract `Review`: a pull request's review, with its facts, its conversation and its merge. It carries
the review documents that `review-profile-<n>.schema.json` beside it describe: a pull request's conversation and what is
written to it, in the form SARIF gives findings. The profiles are JSON Schema written by hand, since TypeSpec cannot say
what they hold; each number is a profile of its own.

- **More about it**: [Review](../../doc/contracts/review.md).
- **Made from it**: [OpenAPI 3.2](../../generated/openapi/3.2/review.yaml),
  [OpenAPI 3.1](../../generated/openapi/3.1/review.yaml),
  [Java](../../generated/java/adapter/org/fuin/porelo/contracts/adapter/review).
