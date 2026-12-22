# Porelo Contracts Planner

This published library, `porelo-contracts-planner`, holds the records of the planner's contract. It holds no client and
no server interface: the planner's paths and errors are those of resources, which the HTTP library's calls do not cover.

- It must never depend on `porelo-contracts-http`; it needs `porelo-contracts-base` alone.
- **The Java code is not in this folder**: it is generated and lies in
  [generated/java/planner](../generated/java/planner), made from [spec/planner](../spec/planner/README.md). It is never
  edited.
- By hand are only the tests, in [src/test/java](src/test/java).
