# Porelo contracts: the planner

The planner's contract for Dart: `package:porelo_contracts_planner/planner.dart` holds its models, its client and its
calls, and exports `porelo_contracts_wire`. The two event streams have no method: their reader opens them itself and reads
their events with the models here.

`lib/` is generated from `spec/` by `tools/generate-dart.sh` and is never edited by hand; `test/` and the rest are.
