import 'dart:convert';

import 'package:porelo_contracts_sample/sample.dart';
import 'package:porelo_contracts_sample/second.dart' as second;
import 'package:test/test.dart';

/// Every required member, and no other.
Map<String, Object?> least() => {
  'text': 't',
  'flag': true,
  'whole': 1,
  'fraction': 1.5,
  'color': 'red',
  'one': {'name': 'n'},
  'list': ['a'],
  'models': [fault()],
  'deep': {
    'k': [fault()],
  },
  'withNulls': ['a', null],
  'numbers': {'k': 1},
  'free': {
    'k': [1, null],
  },
  'any': null,
  'nullable': null,
  'nullableModel': null,
  'nullableList': null,
};

/// Every member.
Map<String, Object?> most() => {
  ...least(),
  'nullable': 'x',
  'nullableModel': fault(),
  'nullableList': [fault()],
  'optionalText': 'x',
  'optionalFlag': false,
  'optionalWhole': 2,
  'optionalFraction': 2.5,
  'optionalColor': 'dark-blue',
  'optionalModel': fault(),
  'optionalList': <Object?>[],
  'optionalMap': <String, Object?>{},
  'givenText': 'x',
  'givenModel': fault(),
  'givenList': ['x'],
  'givenWhole': 3,
  'faint': 4,
  'faults': [fault()],
  'default': 'x',
  'new': true,
  'for': ['x'],
  'hashCode': 'x',
  'with-hyphen': 'x',
  'self': least(),
};

Map<String, Object?> fault() => {'place': 'p', 'level': 'low'};

Object? sent(Map<String, Object?> document) => jsonDecode(jsonEncode(Every.fromJson(document).toJson()));

Matcher wrongAt(String place) => throwsA(
  isA<BrokenAnswer>()
      .having((error) => error.why, 'why', NoAnswer.notTheContract)
      .having((error) => error.place, 'place', place)
      .having((error) => '$error', 'words', isNot(contains('secret'))),
);

void main() {
  test('a request names the function of each marked member by its name on the wire, and of no other', () {
    expect(Every.functions, {'optionalText': 'core', 'with-hyphen': 'core'});
  });

  test('the known words stand as one list too', () {
    expect(FaultLevel.values, ['low', 'very-high', 'new']);
  });

  test('what is read is written again, no member added and none lost', () {
    expect(sent(least()), least());
    expect(sent(most()), most());
    expect((sent(most())! as Map).keys, most().keys, reason: 'in the contract\'s order');
  });

  test('a member left out and one that is null stay apart where the contract tells them apart', () {
    final absent = Every.fromJson(least());
    expect((absent.givenText, absent.givenModel, absent.givenList), (null, null, null));
    final cleared = {...least(), 'givenText': null, 'givenModel': null, 'givenList': null, 'givenWhole': null};
    final read = Every.fromJson(cleared);
    expect(read.givenText, isNotNull);
    expect(read.givenText!.value, isNull);
    expect(sent(cleared), cleared);
    expect('${read.givenText} ${Every.fromJson(most()).givenText}', 'Given(null) Given(...)');
  });

  test('an optional member is null when left out or null, a list and a map too', () {
    final read = Every.fromJson({...least(), 'optionalText': null, 'optionalList': null});
    expect((read.optionalText, read.optionalList, read.optionalMap, read.faults), (null, null, null, null));
    expect(sent({...least(), 'optionalText': null}), least());
  });

  test('every required member that is missing or null is refused by its name', () {
    for (final name in least().keys) {
      if (name != 'any') expect(() => Every.fromJson(least()..remove(name)), wrongAt(name));
      if (name != 'any' && !name.startsWith('nullable')) {
        expect(() => Every.fromJson({...least(), name: null}), wrongAt(name));
      }
    }
  });

  test('every member of a wrong type is refused by its place', () {
    for (final name in most().keys.where((name) => !const {'any', 'faint', 'faults'}.contains(name))) {
      final wrong = most()[name] is String ? 7 : 'secret';
      expect(() => Every.fromJson({...most(), name: wrong}), wrongAt(name));
    }
    expect(
      () => Every.fromJson({
        ...least(),
        'list': ['a', 7],
      }),
      wrongAt('list[1]'),
    );
    expect(
      () => Every.fromJson({
        ...least(),
        'models': [
          fault(),
          {...fault(), 'level': 7},
        ],
      }),
      wrongAt('models[1].level'),
    );
    expect(
      () => Every.fromJson({
        ...least(),
        'one': {
          'name': 'n',
          'nested': {'count': 'secret'},
        },
      }),
      wrongAt('one.nested.count'),
    );
    expect(
      () => Every.fromJson({
        ...most(),
        'self': {...least(), 'flag': 'secret'},
      }),
      wrongAt('self.flag'),
    );
  });

  test('a fault in a map is named by the map\'s place, never by the sender\'s key', () {
    expect(
      () => Every.fromJson({
        ...least(),
        'numbers': {'secret': 'x'},
      }),
      wrongAt('numbers'),
    );
    expect(
      () => Every.fromJson({
        ...least(),
        'deep': {
          'secret': [
            {'place': 'p'},
          ],
        },
      }),
      wrongAt('deep[0].level'),
    );
  });

  test('a whole number may be written with a point, and is never cut', () {
    expect(Every.fromJson({...least(), 'whole': 90.0}).whole, 90);
    for (final number in [90.5, 1e300, 9223372036854775808.0]) {
      expect(() => Every.fromJson({...least(), 'whole': number}), wrongAt('whole'), reason: '$number');
    }
    expect(Every.fromJson({...least(), 'fraction': 2}).fraction, 2.0);
  });

  test('a word the code does not know stays readable', () {
    final read = Every.fromJson({
      ...least(),
      'color': 'violet',
      'models': [
        {'place': 'p', 'level': 'dire'},
      ],
    });
    expect((read.color, read.models.single.level), ('violet', 'dire'));
    expect(
      (Color.darkBlue, Color.default_, FaultLevel.veryHigh, FaultLevel.new_),
      ('dark-blue', 'default', 'very-high', 'new'),
    );
  });

  test('what may be unreadable is left out alone, the rest is read', () {
    final read = Every.fromJson({
      ...least(),
      'faint': 'x',
      'faults': [
        fault(),
        'x',
        {'place': 7, 'level': 'low'},
        {...fault(), 'place': 'q'},
      ],
    });
    expect(read.faint, isNull);
    expect(read.faults!.map((fault) => fault.place), ['p', 'q']);
    expect(Every.fromJson({...least(), 'faults': 'x'}).faults, isNull);
  });

  test('a null entry stays where the contract allows it, and is refused elsewhere', () {
    expect(Every.fromJson(least()).withNulls, ['a', null]);
    expect(
      () => Every.fromJson({
        ...least(),
        'list': ['a', null],
      }),
      wrongAt('list[1]'),
    );
  });

  test('a model shows the names of its members and no value', () {
    expect('${Fault.fromJson(fault())}', 'Fault(place, level)');
  });

  test('a contract lists its version, calls and errors, those shared included', () {
    expect((SampleContract.name, SampleContract.major, SampleContract.minor), ('Sample', 1, 2));
    expect(
      [for (final call in SampleContract.calls) (call.name, call.target, call.streams)],
      [
        ('Follow', '/Sample/Follow', Streams.asked),
        ('Nothing', '/Sample/Nothing', Streams.once),
        ('Read', '/Sample/Read', Streams.once),
        ('Watch', '/Sample/Watch', Streams.only),
      ],
    );
    expect(
      [for (final error in SampleContract.errors) (error.name, error.status)],
      [('NotFound', 404), ('Refused', 403)],
    );
  });

  test('a model two contracts share is one type', () {
    const Shared shared = second.Shared(name: 'n');
    expect(const second.GetAnswer(shared: shared).shared, same(shared));
  });

  test('a client calls by its contract\'s names and reads the answer, once and as a stream', () async {
    final once = _Transport('application/json', '{"lines":["a"]}');
    expect((await SampleClient(once).follow(const FollowRequest(since: 's'))).lines, ['a']);
    expect((once.sent!.target, utf8.decode(once.sent!.body!)), ('/Sample/Follow', '{"since":"s"}'));
    final stream = _Transport('text/event-stream', 'event: last\ndata: {"lines":["b"]}\n\n');
    expect((await SampleClient(stream).followStream(const FollowRequest()).single).lines, ['b']);
    expect(utf8.decode(stream.sent!.body!), '{}');
  });
}

final class _Transport implements Transport {
  _Transport(this.type, this.body);
  final String type, body;
  WireRequest? sent;

  @override
  Future<WireResponse> send(WireRequest request) async {
    sent = request;
    return WireResponse(200, {'content-type': type}, Stream.value(utf8.encode(body)));
  }
}
