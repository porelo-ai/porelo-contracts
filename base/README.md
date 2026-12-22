# Porelo Contracts Base

This published library, `porelo-contracts-base`, holds Json and the few types every generated record stands on, such as
`Given`, which tells a member left out from one that is `null`. It knows no contract and nothing of HTTP.

- It must never depend on another module here, nor on any library but JSpecify: every program that uses a contract
  brings it along.
- It is written by hand, and the generated code calls it, so a change here is made together with `templates/java`.
