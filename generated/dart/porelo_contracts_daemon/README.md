# Porelo contracts: the daemon

The daemon's contracts for Dart, a library for each: `package:porelo_contracts_daemon/task_control.dart` holds the
models, the client and the calls and errors of `TaskControl`. `common.dart` holds the models several contracts share,
and each library exports those it uses, and `porelo_contracts_wire`.

`lib/` is generated from `spec/` by `tools/generate-dart.sh` and is never edited by hand; `test/` and the rest are.
