import 'dart:async';
import 'dart:convert';

import 'package:porelo_contracts_wire/wire.dart';
import 'package:test/test.dart';

import 'fake_transport.dart';

int read(Object? document, String place) => Members.of(document, place).required('n', Members.whole);

Future<int> call(Transport transport) => Caller(transport).once('Sample', 'Get', const {'a': 1}, read);

Matcher broken(NoAnswer why, {int? status, String? place}) => isA<BrokenAnswer>()
    .having((error) => error.why, 'why', why)
    .having((error) => error.status, 'status', status)
    .having((error) => error.place, 'place', place)
    .having((error) => '$error', 'words', isNot(contains('secret')));

const traceId = '0af7651916cd43dd8448eb211c80319c', spanId = 'b7ad6b7169203331';
const parent = '00-$traceId-$spanId-01';

/// Sends each call on with a trace, as a program that opens a span does.
final class TracingTransport implements Transport {
  TracingTransport(this.next, this.traceparent, this.tracestate);
  final Transport next;
  final String traceparent;
  final String? tracestate;

  @override
  Future<WireResponse> send(WireRequest request) => next.send(request.traced(traceparent, tracestate));
}

void main() {
  group('a trace', () {
    test('is sent with a contract\'s call, which stays the same beside it', () async {
      final plain = FakeTransport.text(200, '{"n":4}'), traced = FakeTransport.text(200, '{"n":4}');
      await call(plain);
      await call(TracingTransport(traced, parent, 'a=1,b=2 c'));
      final before = plain.sent.single, sent = traced.sent.single;
      expect(sent.headers, {...before.headers, 'traceparent': parent, 'tracestate': 'a=1,b=2 c'});
      expect((sent.method, sent.target, sent.contract, sent.call), ('POST', '/Sample/Get', 'Sample', 'Get'));
      expect(sent.body, before.body);
      expect(sent.streaming, isFalse);
    });

    test('is sent with a stream\'s call, whose caller can still leave', () async {
      final transport = FakeTransport((_) => Completer<WireResponse>().future);
      final reading = Caller(TracingTransport(transport, parent, null)).stream('Sample', 'Follow', const {}, read);
      final subscription = reading.listen(null);
      await pumpEventQueue();
      await subscription.cancel();
      final sent = transport.sent.single;
      expect(sent.headers['traceparent'], parent);
      expect(sent.streaming, isTrue);
      await sent.left.timeout(const Duration(seconds: 1));
    });

    test('is sent with a call of the planner, beside its own headers', () async {
      final transport = FakeTransport.text(200, '{"n":4}');
      final planner = PlannerCaller(TracingTransport(transport, parent, 'a=1'), 'Planner');
      await planner.tagged('a', 'GET', '/', read, seen: '"a"');
      expect(transport.sent.single.headers, {
        'accept': 'application/json, application/problem+json',
        'if-none-match': '"a"',
        'traceparent': parent,
        'tracestate': 'a=1',
      });
    });

    test('given again without a state keeps none of the one before', () async {
      final transport = FakeTransport.text(200, '{"n":4}');
      await call(TracingTransport(TracingTransport(transport, parent, null), parent, 'a=1'));
      expect(transport.sent.single.headers.keys, isNot(contains('tracestate')));
    });

    final longest = 'a=${'x' * 510}';
    test('takes a state of 512 characters', () async {
      final transport = FakeTransport.text(200, '{"n":4}');
      await call(TracingTransport(transport, parent, longest));
      expect(transport.sent.single.headers['tracestate'], longest);
    });

    for (final (name, traceparent, tracestate) in [
      ('no hexadecimal', '00-${'g' * 32}-$spanId-01', null),
      ('cut short', '00-$traceId', null),
      ('too long', '$parent-01', null),
      ('a line end after it', '$parent\n', null),
      ('a trace id of zeros', '00-${'0' * 32}-$spanId-01', null),
      ('a span id of zeros', '00-$traceId-${'0' * 16}-01', null),
      ('an empty state', parent, ''),
      ('a state too long', parent, '${longest}x'),
      ('a state with a control character', parent, 'a=1,\tb=2'),
      ('a state past ASCII', parent, 'a=ü'),
    ]) {
      test('with $name is refused before anything is sent', () async {
        final transport = FakeTransport.text(200, '{"n":4}');
        await expectLater(
          call(TracingTransport(transport, traceparent, tracestate)),
          throwsA(isArgumentError.having((error) => '$error', 'words', isNot(contains('a=')))),
        );
        expect(transport.sent, isEmpty);
      });
    }
  });

  test('an error says nothing the sender put into its parameters', () {
    final refusal = PlannerRefusal('Failed', 500, const {'s3cret': 's3cret'}, detail: 's3cret');

    expect(ContractError('Failed', 500, const {'s3cret': 's3cret'}).toString(), 'ContractError(Failed 500)');
    expect(refusal.toString(), 'PlannerRefusal(Failed 500)');
  });

  group('a call', () {
    test('is a POST of its request on its contract\'s path', () async {
      final transport = FakeTransport.text(200, '{"n":4}');
      expect(await call(transport), 4);
      final sent = transport.sent.single;
      expect((sent.method, sent.target, sent.contract, sent.call), ('POST', '/Sample/Get', 'Sample', 'Get'));
      expect(utf8.decode(sent.body!), '{"a":1}');
      expect(sent.headers, {'accept': 'application/json', 'content-type': 'application/json'});
    });

    test('gives an error by a name this code does not know', () {
      final error = isA<ContractError>()
          .having((error) => error.name, 'name', 'NewlyNamed')
          .having((error) => error.status, 'status', 409)
          .having((error) => error.parameters, 'parameters', {'task': 'secret'})
          .having((error) => '$error', 'words', 'ContractError(NewlyNamed 409)');
      expect(call(FakeTransport.text(409, '{"error":"NewlyNamed","parameters":{"task":"secret"}}')), throwsA(error));
    });

    test('answered with a body that is no JSON says so without its text', () {
      expect(call(FakeTransport.text(200, 'secret')), throwsA(broken(NoAnswer.notJson)));
      expect(call(FakeTransport.text(200, '')), throwsA(broken(NoAnswer.notJson)));
    });

    test('answered with a status that is no success and no error of the contract tells the status alone', () {
      for (final body in ['secret', '', '{"error":"secret words","parameters":{}}', '{"error":"Secret"}', '[]']) {
        expect(call(FakeTransport.text(502, body)), throwsA(broken(NoAnswer.notAnError, status: 502)), reason: body);
      }
    });

    test('answered with a member of a wrong type names its place', () {
      expect(call(FakeTransport.text(200, '{"n":"secret"}')), throwsA(broken(NoAnswer.notTheContract, place: 'n')));
      expect(call(FakeTransport.text(200, '["secret"]')), throwsA(broken(NoAnswer.notTheContract, place: '')));
    });

    test('whose transport fails throws that error unchanged', () {
      final failure = StateError('unreachable');
      expect(call(FakeTransport((_) => Future.error(failure))), throwsA(same(failure)));
      expect(
        call(FakeTransport((_) async => WireResponse(200, const {}, Stream.error(failure)))),
        throwsA(same(failure)),
      );
    });
  });

  group('a call of the planner', () {
    PlannerCaller planner(Transport transport) => PlannerCaller(transport, 'Planner');
    const problem = 'application/problem+json';

    test('without a body sends none and no content type', () async {
      final transport = FakeTransport.text(200, '{"n":4}');
      expect(await planner(transport).json('getOne', 'GET', '/one', read), 4);
      final sent = transport.sent.single;
      expect(sent.body, isNull);
      expect(sent.headers.keys, ['accept']);
      expect((sent.method, sent.target, sent.call), ('GET', '/one', 'getOne'));
    });

    test('escapes each name in its path and each value in its query', () {
      expect(
        PlannerCaller.target(
          ['projects', 'a/b', 'issues', 'porelo#12'],
          {
            'state': ['In work', 'a&b'],
            'after': null,
            'limit': 5,
          },
        ),
        '/projects/a%2Fb/issues/porelo%2312?state=In%20work&state=a%26b&limit=5',
      );
    });

    test('never reaches another path by a name of dots or none', () {
      for (final name in ['', '.', '..']) {
        expect(() => PlannerCaller.target(['projects', name]), throwsArgumentError, reason: '"$name"');
      }
    });

    test('refused gives the refusal\'s name, words, parameters and wait', () {
      const body =
          '{"type":"urn:porelo-planner:BoardLoading","title":"t","status":503,"detail":"It reads.","parameters":{"read":3}}';
      expect(
        planner(FakeTransport.text(503, body, type: problem, headers: {'retry-after': '2'}))
            .json('a', 'GET', '/', read),
        throwsA(
          isA<PlannerRefusal>()
              .having((error) => error.name, 'name', 'BoardLoading')
              .having((error) => error.status, 'status', 503)
              .having((error) => error.detail, 'detail', 'It reads.')
              .having((error) => error.parameters, 'parameters', {'read': 3})
              .having((error) => error.retryAfter, 'retryAfter', 2)
              .having((error) => '$error', 'words', 'PlannerRefusal(BoardLoading 503)'),
        ),
      );
    });

    test('answered 401 without a body tells the status', () {
      final transport = FakeTransport((_) async => const WireResponse(401, {}, Stream.empty()));
      expect(planner(transport).json('a', 'GET', '/', read), throwsA(broken(NoAnswer.notAnError, status: 401)));
    });

    test('takes no JSON of another type or another\'s problem for a refusal', () {
      const body = '{"type":"urn:porelo-planner:Busy","detail":"secret"}';
      const other = '{"type":"about:blank","detail":"secret"}';
      expect(
        planner(FakeTransport.text(503, body)).nothing('a', 'POST', '/'),
        throwsA(broken(NoAnswer.notAnError, status: 503)),
      );
      expect(
        planner(FakeTransport.text(503, other, type: problem)).nothing('a', 'POST', '/'),
        throwsA(broken(NoAnswer.notAnError, status: 503)),
      );
    });

    test('that answers nothing takes 204 alone', () async {
      await planner(FakeTransport.text(204, '')).nothing('a', 'DELETE', '/');
      expect(
        planner(FakeTransport.text(200, '{}')).nothing('a', 'DELETE', '/'),
        throwsA(broken(NoAnswer.notTheContract)),
      );
    });

    test('that answers bytes gives them as they came', () async {
      final transport = FakeTransport((_) async => WireResponse(200, const {}, Stream.value(const [0, 255, 10])));
      expect(await planner(transport).bytes('getRun', 'GET', '/run'), [0, 255, 10]);
    });

    test('with a tag tells an unchanged answer from a new one', () async {
      final fresh = FakeTransport.text(200, '{"n":4}', headers: {'etag': '"b"'});
      final now = await planner(fresh).tagged('a', 'GET', '/', read, seen: '"a"');
      expect((now.tag, now.value), ('"b"', 4));
      expect(fresh.sent.single.headers['if-none-match'], '"a"');
      final same = FakeTransport((_) async => const WireResponse(304, {'etag': '"a"'}, Stream.empty()));
      final held = await planner(same).tagged('a', 'GET', '/', read, seen: '"a"');
      expect((held.tag, held.value), ('"a"', null));
      expect(planner(same).tagged('a', 'GET', '/', read), throwsA(broken(NoAnswer.notAnError, status: 304)));
    });
  });
}
