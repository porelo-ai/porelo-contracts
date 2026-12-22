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

void main() {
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
