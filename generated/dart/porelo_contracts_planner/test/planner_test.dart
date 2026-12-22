import 'dart:convert';

import 'package:porelo_contracts_planner/planner.dart';
import 'package:test/test.dart';

void main() {
  test('every call has a method and a path of its own, and only the two event streams stream', () {
    final targets = {for (final call in PlannerContract.calls) '${call.method} ${call.target}'};
    expect(targets, hasLength(PlannerContract.calls.length));
    expect([
      for (final call in PlannerContract.calls)
        if (call.streams != Streams.once) call.name,
    ], unorderedEquals(['getEvents', 'getPlansEvents']));
  });

  test('a story is read by its id, its number sign escaped', () async {
    final transport = _Transport(200, '{}');
    await expectLater(PlannerClient(transport).getStory('porelo', 'porelo#12'), throwsA(isA<BrokenAnswer>()));
    final sent = transport.sent!;
    expect((sent.method, sent.target, sent.call), ('GET', '/projects/porelo/stories/porelo%2312', 'getStory'));
    expect((sent.body, sent.headers['content-type']), (null, null));
  });

  test('a page of stories names its filters in the query', () async {
    final transport = _Transport(200, '{"revision":"r1","stories":[],"next":null}');
    await PlannerClient(transport).listStories('porelo', limit: 5, state: ['In work', 'Backlog']);
    expect(transport.sent!.target, '/projects/porelo/stories?limit=5&state=In%20work&state=Backlog');
  });

  test('the list of projects is read as rows, and as unchanged by its tag', () async {
    final fresh = _Transport(200, '[{"name":"porelo","state":"newState"}]', headers: {'etag': '"a"'});
    final answer = await PlannerClient(fresh).getProjects();
    expect((answer.tag, answer.value!.single.name, answer.value!.single.state), ('"a"', 'porelo', 'newState'));
    final held = await PlannerClient(_Transport(304, '')).getProjects(ifNoneMatch: '"a"');
    expect(held.value, isNull);
  });

  test('a save is dropped without a body, and its refusal carries the planner\'s words', () async {
    final dropped = _Transport(204, '');
    await PlannerClient(dropped).dropSave('porelo', 's1');
    expect((dropped.sent!.method, dropped.sent!.body), ('DELETE', null));
    const refusal =
        '{"type":"urn:porelo-planner:NoSuchProject","title":"t","status":404,"detail":"No such project.",'
        '"parameters":{"project":"x"}}';
    expect(
      PlannerClient(_Transport(404, refusal, type: 'application/problem+json')).dropSave('x', 's1'),
      throwsA(
        isA<PlannerRefusal>()
            .having((error) => error.name, 'name', 'NoSuchProject')
            .having((error) => error.detail, 'detail', 'No such project.'),
      ),
    );
  });

  test('work is stopped without a request where the caller gives none', () async {
    final transport = _Transport(200, '{}');
    await expectLater(PlannerClient(transport).stopStoryWork('p', 's', null), throwsA(isA<BrokenAnswer>()));
    expect((transport.sent!.body, transport.sent!.headers['content-type']), (null, null));
  });

  test('a story is made in either of its two forms, each sent as its own', () async {
    final forms = <CreateStoryRequest>[StoryRequest.fromJson(_idea), StoryFromIssuesRequest.fromJson(_fromIssues)];
    for (final (at, form) in forms.indexed) {
      final transport = _Transport(201, '{}');
      await expectLater(PlannerClient(transport).createStory('p', form), throwsA(isA<BrokenAnswer>()));
      expect(jsonDecode(utf8.decode(transport.sent!.body!)), [_idea, _fromIssues][at]);
    }
  });

  test('an issue\'s text request keeps a plan left out apart from one cleared', () {
    final cleared = IssueTextRequest.fromJson(_text({'plan': null}));
    expect(cleared.plan, isNotNull);
    expect(cleared.toJson(), containsPair('plan', null));
    expect(IssueTextRequest.fromJson(_text({})).toJson(), isNot(contains('plan')));
  });
}

const _story = {'title': 't', 'gain': 'g', 'test': 'w', 'priority': 'High'};

const _idea = {
  'idea': {
    'story': _story,
    'issues': [
      {'repository': 'porelo', 'title': 't', 'mustBeTrue': 'm', 'worker': 'AGENT'},
    ],
  },
  'seen': <String, Object?>{},
};

const _fromIssues = {
  'story': _story,
  'existing': ['porelo#1'],
  'seen': {'porelo#1': 'v'},
};

Map<String, Object?> _text(Map<String, Object?> more) => {'seen': <String, Object?>{}, ...more};

final class _Transport implements Transport {
  _Transport(this.status, this.body, {this.type = 'application/json', this.headers = const {}});
  final int status;
  final String body, type;
  final Map<String, String> headers;
  WireRequest? sent;

  @override
  Future<WireResponse> send(WireRequest request) async {
    sent = request;
    return WireResponse(status, {'content-type': type, ...headers}, Stream.value(utf8.encode(body)));
  }
}
