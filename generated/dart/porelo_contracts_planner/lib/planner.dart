/// The contract Planner 9.0.
///
/// Serves a project's planning board - its workflow, stories and issues kept in a tracker or in a local directory - to
/// the person's programs on the same computer. The planner listens on no port, only on two Unix sockets in
/// porelo-planner of the account's runtime directory (XDG_RUNTIME_DIR, else /run/user/<uid>), the folder of mode 0700
/// and each socket of mode 0600, so only the account reaches them; the caller is fixed by the socket a call came
/// through, never by a header. planner.sock is the person's: every operation is served there, with no token and no
/// signature, and every call over it is the person's. tasks.sock is the tasks': it serves GET /run without a signature
/// and, with a task's signature, the operations marked `x-mcp: true` whose path names a project, but those marked
/// `x-porelo-task` too, and GET /openapi; a call there without a valid signature answers 401, one of any other
/// operation 403 NotForAgents, as said below, and a call over either socket answers 401 with an empty body when its
/// body is larger than 1056672 bytes, the longest title and text a request takes with their JSON; a call may take
/// fewer, as it says, and attachFile alone takes more, a file of at most 25000000 bytes, a larger one answered 413
/// AttachmentTooLarge. Every call sends `Host: localhost`, the one value taken. A Porelo task calls in the task form:
/// `Porelo-Task-Signature: porelo-service-planner-task-request-1;t=<time>;n=<nonce>;s=<sshsig>`: the UTC time in
/// seconds in decimal, no leading zero, at most 60 s off the planner's clock; 16 random bytes as nonce, each taken
/// once; and an OpenSSH signature (SSHSIG) in the namespace porelo-service-planner, made with the task's key and
/// carrying its certificate. Nonce and signature are base64url without padding, in their one canonical form. It signs
/// the ASCII label porelo-service-planner-task-request-1 and one zero byte, then each of these fields as its length in
/// four bytes, big endian, and its bytes - the method, the raw request target as sent (the path and, when there is one,
/// `?` and the raw query), the Host header (localhost), the Content-Type header (empty when absent), the SHA-256 of the
/// body as sent (of no bytes when absent), the time as in the header and the nonce - and last the run field: the
/// SHA-256 of the 32 bytes GET /run answers on tasks.sock, new at each start of the planner, which binds the signature
/// to this run, so a signature made for an earlier run answers 401 NotCertified and its signer asks GET /run again. A
/// request with two such headers, with an Authorization header, with a Host other than localhost, or with a malformed
/// or late signature answers 401 with an empty body. The signature's key is an OpenSSH user certificate whose one
/// principal is `task:<project>:<task>`; that project must be the one in the path, and for GET /openapi, which names
/// none, it is the project judged for. A signature without such a certificate, with not exactly one such principal, or
/// of another project than the path's answers 401 NotCertified before Porelo is asked. porelod then judges the
/// signature for that project over its socket (VerifySignature, service planner): the certificate issued by a key that
/// certifies the project's tasks, the organization's for its project or in a project of no organization that of the
/// person's own identity card, and valid now. A signature Porelo refuses answers 401 NotCertified with Porelo's reason,
/// and so does one Porelo cannot judge, because porelod does not answer, saying so; the window's calls go on either
/// way. A task may call only the operations marked `x-mcp: true` whose path names a project, and GET /openapi; any
/// other operation answers 403 NotForAgents before its body is read, GET /plans among them, which names no project to
/// hold a task's certificate to and would read every project's plans. An operation marked `x-porelo-task` with `false`
/// and the reason is not for a task either, though its `x-mcp` is true for an agent that calls for the person over
/// planner.sock: a task's call of it answers 403 NotForAgents before its body is read, and porelo-mcp offers it to no
/// task. Of the operations a task may call, it is served those its grant and the project's file allow: each says in
/// `x-mcp-access` whether it is `read`, which writes nothing to the tracker or to a plan, though it may have the
/// planner read the tracker anew, or `write`; the planner names the operation and its access to Porelo with each call,
/// and one Porelo does not allow answers 403 OperationNotGranted. The planner itself answers so to a task whose role
/// holds the right `plan`, for every `write` that does not need that right, and to a deputy the person switched off,
/// for every `write` but answerNeedsYou and reportTask, which answer it NotThisPlan (404). GET /openapi is no operation
/// in this sense and open to every certified task. While Porelo verifies four task calls, a further one answers 503
/// VerifierBusy at once, with `Retry-After: 1`, and asks no porelod. A task never puts an issue or a story into a
/// closed state of the workflow, nor into a state behind a reading state: one later in the workflow's order than the
/// first reading state, the state of a work rule whose role reads, such as Reading. Judged is each state the call
/// names, the destination and those passed on the way, wherever the item stands, for a new issue as for one that
/// stands; while the project's work rules are not read, every state a task names is refused. Such an item answers 403
/// PersonOnly before it is judged - in moveIssues and applyBoardChange as that item's refusal alone, the batch's other
/// items going on, in createIssue as the call's answer. One task may do more, the person's assistant, which
/// startAssistant starts: it puts an issue or a story that stands into a closed state other than the workflow's first,
/// which rejects it, and one that stands or a new issue into an open state behind a reading state, while the work rules
/// are read. Never into the first closed state, which completes the work, so in a workflow of one closed state it
/// closes nothing; and it makes no new issue in a closed state. The planner knows it by the exact key it started it
/// under in that project, while Porelo's list of tasks names it: an assistant that ended or was replaced, a task of a
/// like name or key, a plan's assistant and a task the list does not name are bound as every other, and while the list
/// cannot be read such a call answers TasksUnreadable. That is judged when the call is taken: a save queued then is
/// written also after the task ended. Its move has the effects of the person's own, so work of a released plan that
/// waited for the item may start; it answers no reading and approves no push. What a task's call writes names its
/// caller `task:<project>:<task>`: the save's line in the planner's log, and in a tracker's store one comment per write
/// on each issue or story it changed, made as soon as that write stands, opening with `<!-- porelo:caller -->` and
/// naming the caller and what changed, a move from the state the item stood in right before it (a move into that same
/// state is named nowhere); a comment the task writes itself opens with its task's name and holds no `<!--`. A call
/// that fails on a fault the planner answers by no other name answers 500 with the problem
/// `urn:porelo-planner:Unexpected` and fixed words, the same for every such fault; the planner's log names the cause.
library;

import 'dart:typed_data';

import 'package:porelo_contracts_wire/wire.dart';

export 'package:porelo_contracts_wire/wire.dart';

/// The contract's name, version, calls.
abstract final class PlannerContract {
  static const name = 'Planner';
  static const major = 9, minor = 0;

  static const calls = [
    ContractCall('getHealth', '/health', method: 'GET'),
    ContractCall('getLogLevel', '/log/level', method: 'GET'),
    ContractCall('putLogLevel', '/log/level', method: 'PUT'),
    ContractCall('holdMockSave', '/mock/projects/{project}/held'),
    ContractCall('offerMockReviewer', '/mock/projects/{project}/reviewer'),
    ContractCall('resetMock', '/mock/reset'),
    ContractCall('getDescription', '/openapi', method: 'GET'),
    ContractCall('listPlans', '/plans', method: 'GET'),
    ContractCall('getPlansEvents', '/plans/events', method: 'GET', streams: Streams.only),
    ContractCall('getProjects', '/projects', method: 'GET'),
    ContractCall('makeAnalysis', '/projects/{project}/analyses'),
    ContractCall('getAnalysis', '/projects/{project}/analyses/{analysis}', method: 'GET'),
    ContractCall('acceptAnalysis', '/projects/{project}/analyses/{analysis}/accept'),
    ContractCall('acceptAllAnalysisPoints', '/projects/{project}/analyses/{analysis}/accept-all'),
    ContractCall('analyzeAgain', '/projects/{project}/analyses/{analysis}/again'),
    ContractCall('answerAnalysisPoint', '/projects/{project}/analyses/{analysis}/answer'),
    ContractCall('endAnalysis', '/projects/{project}/analyses/{analysis}/end'),
    ContractCall('extendAnalysis', '/projects/{project}/analyses/{analysis}/extend'),
    ContractCall('answerAnalysisQuestions', '/projects/{project}/analyses/{analysis}/questions'),
    ContractCall('startAnalysis', '/projects/{project}/analyses/{analysis}/start'),
    ContractCall('getAssistantStart', '/projects/{project}/assistant', method: 'GET'),
    ContractCall('startAssistant', '/projects/{project}/assistant'),
    ContractCall('listBreaches', '/projects/{project}/breaches', method: 'GET'),
    ContractCall('applyBoardChange', '/projects/{project}/changes'),
    ContractCall('saveCorrection', '/projects/{project}/corrections'),
    ContractCall('previewCorrection', '/projects/{project}/corrections/preview'),
    ContractCall('getEvents', '/projects/{project}/events', method: 'GET', streams: Streams.only),
    ContractCall('setFieldsOfMany', '/projects/{project}/fields', method: 'PUT'),
    ContractCall('listIssues', '/projects/{project}/issues', method: 'GET'),
    ContractCall('createIssue', '/projects/{project}/issues'),
    ContractCall('getIssue', '/projects/{project}/issues/{issue}', method: 'GET'),
    ContractCall('setBlockedBy', '/projects/{project}/issues/{issue}/blockedBy', method: 'PUT'),
    ContractCall('comment', '/projects/{project}/issues/{issue}/comments'),
    ContractCall('setIssueFields', '/projects/{project}/issues/{issue}/fields', method: 'PUT'),
    ContractCall('getIssueParts', '/projects/{project}/issues/{issue}/parts', method: 'GET'),
    ContractCall('chooseReading', '/projects/{project}/issues/{issue}/reading'),
    ContractCall('setIssueText', '/projects/{project}/issues/{issue}/text', method: 'PUT'),
    ContractCall('getIssueWork', '/projects/{project}/issues/{issue}/work', method: 'GET'),
    ContractCall('setWorker', '/projects/{project}/issues/{issue}/worker', method: 'PUT'),
    ContractCall('addUnlistedIssue', '/projects/{project}/items'),
    ContractCall('attachFile', '/projects/{project}/items/{item}/attachments'),
    ContractCall('fetchAttachment', '/projects/{project}/items/{item}/attachments/{attachment}', method: 'GET'),
    ContractCall('removeAttachment', '/projects/{project}/items/{item}/attachments/{attachment}', method: 'DELETE'),
    ContractCall('refreshItem', '/projects/{project}/items/{item}/refresh'),
    ContractCall('saveMoves', '/projects/{project}/moves'),
    ContractCall('previewMoves', '/projects/{project}/moves/preview'),
    ContractCall('getOutline', '/projects/{project}/outline', method: 'GET'),
    ContractCall('planCandidates', '/projects/{project}/plan-candidates', method: 'GET'),
    ContractCall('getProjectPlans', '/projects/{project}/plans', method: 'GET'),
    ContractCall('createDraft', '/projects/{project}/plans'),
    ContractCall('getPlan', '/projects/{project}/plans/{plan}', method: 'GET'),
    ContractCall('switchDeputy', '/projects/{project}/plans/{plan}/deputy', method: 'PUT'),
    ContractCall('getDraft', '/projects/{project}/plans/{plan}/draft', method: 'GET'),
    ContractCall('putDraft', '/projects/{project}/plans/{plan}/draft', method: 'PUT'),
    ContractCall('deleteDraft', '/projects/{project}/plans/{plan}/draft', method: 'DELETE'),
    ContractCall('endPlan', '/projects/{project}/plans/{plan}/end'),
    ContractCall('getPlanEvents', '/projects/{project}/plans/{plan}/events', method: 'GET'),
    ContractCall('changePlanInputs', '/projects/{project}/plans/{plan}/inputs'),
    ContractCall('setPlanInputs', '/projects/{project}/plans/{plan}/inputs', method: 'PATCH'),
    ContractCall('answerNeedsYou', '/projects/{project}/plans/{plan}/issues/{issue}/needs-you'),
    ContractCall('renamePlan', '/projects/{project}/plans/{plan}/name', method: 'PUT'),
    ContractCall('previewPlan', '/projects/{project}/plans/{plan}/preview'),
    ContractCall('releasePlan', '/projects/{project}/plans/{plan}/release'),
    ContractCall('getPlanReport', '/projects/{project}/plans/{plan}/report', method: 'GET'),
    ContractCall('markPlanRead', '/projects/{project}/plans/{plan}/report/read', method: 'PUT'),
    ContractCall('splitStory', '/projects/{project}/plans/{plan}/stories/{story}/split'),
    ContractCall('reportTask', '/projects/{project}/plans/{plan}/tasks/{task}/report'),
    ContractCall('getVariants', '/projects/{project}/plans/{plan}/variants', method: 'GET'),
    ContractCall('putVariant', '/projects/{project}/plans/{plan}/variants', method: 'PUT'),
    ContractCall('removeVariant', '/projects/{project}/plans/{plan}/variants', method: 'DELETE'),
    ContractCall('takeVariant', '/projects/{project}/plans/{plan}/variants/take'),
    ContractCall('getPlanWatch', '/projects/{project}/plans/{plan}/watch', method: 'GET'),
    ContractCall('getPlanWork', '/projects/{project}/plans/{plan}/work', method: 'GET'),
    ContractCall('queryTracker', '/projects/{project}/query'),
    ContractCall('queryPlans', '/projects/{project}/query/plans'),
    ContractCall('refreshProject', '/projects/{project}/refresh'),
    ContractCall('listHeldSaves', '/projects/{project}/saves', method: 'GET'),
    ContractCall('getSave', '/projects/{project}/saves/{save}', method: 'GET'),
    ContractCall('dropSave', '/projects/{project}/saves/{save}', method: 'DELETE'),
    ContractCall('resendSave', '/projects/{project}/saves/{save}/resend'),
    ContractCall('searchItems', '/projects/{project}/search', method: 'GET'),
    ContractCall('moveIssues', '/projects/{project}/states'),
    ContractCall('listStories', '/projects/{project}/stories', method: 'GET'),
    ContractCall('createStory', '/projects/{project}/stories'),
    ContractCall('listFinishedStories', '/projects/{project}/stories/finished', method: 'GET'),
    ContractCall('getStory', '/projects/{project}/stories/{story}', method: 'GET'),
    ContractCall('listStoryIssues', '/projects/{project}/stories/{story}/issues', method: 'GET'),
    ContractCall('setStoryIssues', '/projects/{project}/stories/{story}/issues', method: 'PUT'),
    ContractCall('setPriority', '/projects/{project}/stories/{story}/priority', method: 'PUT'),
    ContractCall('proposeStoryWork', '/projects/{project}/stories/{story}/proposal'),
    ContractCall('setStoryText', '/projects/{project}/stories/{story}/text', method: 'PUT'),
    ContractCall('getStoryWork', '/projects/{project}/stories/{story}/work', method: 'GET'),
    ContractCall('orderStoryWork', '/projects/{project}/stories/{story}/work'),
    ContractCall('resaveWork', '/projects/{project}/stories/{story}/work/resave'),
    ContractCall('stopStoryWork', '/projects/{project}/stories/{story}/work/stop'),
    ContractCall('taskEvent', '/projects/{project}/tasks/{task}/events'),
    ContractCall('setItemsDirectory', '/projects/{project}/tracker/items', method: 'PUT'),
    ContractCall('getProjectWork', '/projects/{project}/work', method: 'GET'),
    ContractCall('movesOverWork', '/projects/{project}/work/moves'),
    ContractCall('getWorkRules', '/projects/{project}/work/rules', method: 'GET'),
    ContractCall('getWorkflow', '/projects/{project}/workflow', method: 'GET'),
    ContractCall('getRun', '/run', method: 'GET'),
  ];
}

/// Calls Planner. A refusal is thrown as a [PlannerRefusal], an answer that is none of the contract's as a
/// [BrokenAnswer], and what the transport throws unchanged.
final class PlannerClient {
  PlannerClient(Transport transport) : _caller = PlannerCaller(transport, PlannerContract.name);
  final PlannerCaller _caller;

  /// Answers UP while the planner serves calls, with the planner's version, the commit it was built from, whether
  /// porelod answers the planner, from the state of its connection, and where its log lies.
  Future<Health> getHealth() => _caller.json('getHealth', 'GET', '/health', Health.fromJson);

  /// Answers the level of the planner's own log in force. Where the log lies is the health answer's `log` field.
  Future<Level> getLogLevel() => _caller.json('getLogLevel', 'GET', '/log/level', Level.fromJson);

  /// Sets the level of the planner's own log at once and keeps it, so it holds from the next start too. The planner's
  /// log takes only its own lines; a library's stay out of it at every level.
  Future<Level> putLogLevel(Level request) =>
      _caller.json('putLogLevel', 'PUT', '/log/level', Level.fromJson, body: request.toJson());

  /// Only in the mock mode (`porelo-planner --mock`), for the window's tests: gives the project one held save of the
  /// window's own, which `GET /projects/{project}/saves` then carries: it would change the priority of an issue of the
  /// mock board, and was tried three times, the last held with the forge's answer and its request id. A resend writes
  /// it as written whole and a drop removes it, each writing nothing to the mock board; a reset forgets it. Outside the
  /// mock mode a POST here answers 404, as for a path that does not exist.
  Future<void> holdMockSave(String project, {bool? review}) => _caller.nothing(
    'holdMockSave',
    'POST',
    PlannerCaller.target(['mock', 'projects', project, 'held'], {'review': review}),
  );

  /// Only in the mock mode (`porelo-planner --mock`), for the window's tests: gives the project a run whose pushed work
  /// waits at its author's gate push, with a reviewer offered there, as the planner's own flow makes it on the mock
  /// board as first served. The project's work then holds that run alone, in place of any run it held, and its `starts`
  /// the reviewer, by its role's name and parts and with the gate push as its place; the mock board itself is left as
  /// it is, and a reset forgets the run. Outside the mock mode a POST here answers 404, as for a path that does not
  /// exist.
  Future<void> offerMockReviewer(String project) =>
      _caller.nothing('offerMockReviewer', 'POST', PlannerCaller.target(['mock', 'projects', project, 'reviewer']));

  /// Only in the mock mode (`porelo-planner --mock`), for the window's tests: forgets every project the mock board was
  /// opened for, with the moves saved into its own copy of the mock board, so a project asked for again is served the
  /// mock board at `mock@1` and each test starts alike. Outside the mock mode a POST here answers 404, as for a path
  /// that does not exist.
  Future<void> resetMock() => _caller.nothing('resetMock', 'POST', '/mock/reset');

  /// Answers this description as JSON, converted from the YAML the planner was built with when it was built, member for
  /// member: every operation with its `x-mcp` marker, `true` for an operation an agent may call as a tool, or a string
  /// opening with `false` and the reason it is not offered to agents. A build whose description holds an operation
  /// without one marker fails. A task reads it in the task form too; its signature is judged for the project its
  /// certificate's principal names, as there is none in the path.
  Future<Map<String, Object?>> getDescription() => _caller.json('getDescription', 'GET', '/openapi', Members.object);

  /// Answers every plan of every project the planner plans on this computer, running, drafted or ended, each as a
  /// summary: its project, id, name, state and revision, its stories with their titles, how many issues its scope holds
  /// and how many of them are built (in review or later), its bounds, when it started and, for an ended plan, when it
  /// ended and why. For a plan that is not a draft it names the share of its time used, from its start to now or to
  /// when it ended, and the tokens its tasks used, its assistants' and deputies' among them, replaced ones included,
  /// cache reads included: the sum of Porelo's task records of every offer of the plan's runs, matched by the plan each
  /// run belongs to, and of every assistant and deputy whose key names the plan; absent, never 0, where a record holds
  /// no whole totals, where a task of the plan ran and no record names it, where Porelo does not answer, where a story
  /// of the plan was run again in another plan, or where the work record no longer holds a run of the plan. `needsYou`
  /// counts the items of getProjectWork's needsYou whose issue the plan's scope holds; an analysis is none of them,
  /// also that of a draft. A draft names the checks that stand before its release, each as a code and its words.
  /// Titles, the built count and a draft's checks come from the board the project's store holds and are absent while it
  /// holds none; the read never waits for a board or a writer. The plans are ordered by project name, then in the order
  /// they started or were drafted, the oldest first; several plans of one project, two running among them, stand side
  /// by side. A deleted draft is left out. A project whose plans' files cannot be read answers WorkRecordUnavailable
  /// (503) for the whole list. The mock mode answers five plans of its two open projects, its times counted from the
  /// read. Without the Matrix homeserver it answers PlansNeedHomeserver (403), naming no project, and while the
  /// installation cannot be read InstallationUnreadable (503), before anything is read; the mock mode answers as it
  /// always did. It is offered to the person's MCP and never to a task: a task's call answers NotForAgents (403) before
  /// its signature is judged, as its path names no project to hold the task's certificate to.
  Future<PlansList> listPlans() => _caller.json('listPlans', 'GET', '/plans', PlansList.fromJson);

  /// Answers every project Porelo lists for the person on this computer, in Porelo's order. The planner plans a project
  /// of this computer on its own, with no window: it opens it and follows it. A project planned here answers its state,
  /// `open`, `opening` while it is read or tried again, `unreadable` when its repository cannot be read as a project's,
  /// or `vaultLocked` while its open waits for the person's vault, and, once open, its open analyses in `analyses` and
  /// its `needsYou` count of the items that ask the person, analyses among them, and of its held saves, the length of
  /// getProjectWork's needsYou and plansOverBound, one for each of its planStocks with `needsYou`, plus the number of
  /// lines listHeldSaves answers, read from the work record, the last look at what to start and the outbox with no
  /// board read. A project another host carries answers `elsewhere` and `host`, the name Porelo's list gives that host,
  /// and no count. A project whose host Porelo has not said yet answers `unknown` and no count and is not planned until
  /// it has. A project this computer carries that Porelo lists without a repository, whatever its name, answers
  /// `noRepository` and no count: it needs a repository, so it is not planned, opened or tried again until Porelo names
  /// one. Until Porelo first answers the planner answers ProjectsNotAnswered (503), so that a person with no project is
  /// told from a list not read yet; once it has, a later silence of Porelo keeps the last list, and nothing is closed.
  /// The answer carries an `ETag` of its rows; a request whose `If-None-Match` names it answers 304 with no body. The
  /// mock mode lists three projects of its own: one open, one elsewhere, one unknown.
  Future<Tagged<List<ProjectRow>>> getProjects({String? ifNoneMatch}) =>
      _caller.tagged('getProjects', 'GET', '/projects', Members.listOf(ProjectRow.fromJson), seen: ifNoneMatch);

  /// Makes an analysis of the stories `stories` names, at the versions `seen` names for the stories and issues the
  /// person saw; a story or issue whose version changed since is refused as AnalysisChanged (409) naming each in
  /// `parameters.reasons`, and nothing is made. The analysis has one agent for each lane, the repositories one owner of
  /// the work rules' key `plan.owners` works (a repository no owner names is a lane of its own), and one for each
  /// whole-set reviewer the work rules' key `analysis.reviewers` names, which reads every repository of the stories. No
  /// task works in the project's own repository, where its settings live: an issue there gets no lane of its own where
  /// a reviewer reads it, and a lane that holds it reads every repository. Making it starts no agent and writes nothing
  /// on the board: it answers the analysis's id, its chat `analysis-<id>`, its agents and its release, the values the
  /// person's key stock for the analysis `planner/analysis/<id>` is released with before its start: `tasksWanted`, one
  /// unused key for each agent; `releaseRepositories`, the repositories the lanes work, each with the unused keys
  /// wanted there; and `wholeProject`, true where a whole-set reviewer, a lane of more than one repository or one
  /// holding the project's own repository reads all repositories. Without the Matrix homeserver, which carries the
  /// analysis's chat, it answers AnalysisNeedsChat (403), and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read. A story the board does not hold is NoStory (404). The
  /// mock mode keeps no analysis and answers AnalysisNeedsChat (403).
  Future<AnalysisMade> makeAnalysis(String project, AnalysisRequest request) => _caller.json(
    'makeAnalysis',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses']),
    AnalysisMade.fromJson,
    body: request.toJson(),
  );

  /// Answers the analysis the path names as it stands: its stories, its chat, its revision, its state (MADE before its
  /// agents start, RUNNING, STOPPED once a bound stopped its agents, ACCEPTED, ENDED), its end time, its usage bound in
  /// tokens, its usage counted from its agents' task records at the last poll that could read every agent's, and which
  /// bound stopped it; each agent with its task (machine, project, name), its live state, how many results it gave, the
  /// revision of its newest one, the faults of a refused newer result and what the planner found at its result file;
  /// each point of the agents' newest results (an issue's analysis, a finding across issues, a proposal) with its agent
  /// and task and the person's answer; each question to the person and each question between agents with both agents'
  /// tasks; the changes the person's accepted proposals made, each with its revision; what still holds the acceptance;
  /// what accepting it would write over (`changed`); the open issues no agent of it was given (`notAnalyzed`); whether
  /// the person can end it (`endable`); how it stands for the person (`standing`), and while it is being accepted at
  /// which step that is (`accepting`). An agent's newest result is read while its task runs, at the planner's polling
  /// of the analyses. The analysis's own release is answered as making it answered it, its `tasksWanted` one for each
  /// agent that a start, an Extend or Analyze again would start now, never counting the tasks started before. Answers
  /// NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers
  /// AnalysisNeedsChat (403), a task's tool call as well, and while the installation cannot be read
  /// InstallationUnreadable (503). The mock mode keeps no analysis and answers AnalysisNeedsChat (403).
  Future<Analysis> getAnalysis(String project, String analysis) => _caller.json(
    'getAnalysis',
    'GET',
    PlannerCaller.target(['projects', project, 'analyses', analysis]),
    Analysis.fromJson,
  );

  /// Accepts the analysis together with every point the person has not decided, which `undecided` names by its key; a
  /// point rejected stays rejected, whatever the accept takes along. Refused as AnalysisRefused (409) with the code
  /// NOT_ACCEPTABLE, naming each reason in `parameters.reasons`, while anything Analysis's `waiting` names holds it: an
  /// agent without a finished result to the current revision, a newest result that was refused, an open issue without
  /// an analysis that an agent was given, a blocking finding, or an open question to the person or between agents.
  /// Refused the same way, the reason naming how many, where a point is undecided that `undecided` does not name, or a
  /// key in it is no undecided point any more, so that a yes counts exactly the points the person was shown; read the
  /// analysis again and ask anew. Refused the same way too, one reason for each, where the board, read at the accept,
  /// holds a value Analysis's `changed` names or would name now and the request's `changed` does not name its key:
  /// nothing is written over that the person was not shown. Each issue's analysis as accepted is written into the
  /// issue's sections Plan, To be checked and, where the analysis gave one, Acceptance, with its size and estimate,
  /// each accepted proposal is applied, and each answered question is written as one line under the Operator decisions
  /// of each issue it names: the question, the choice taken and the person's words. Where the agent said which entry of
  /// the issue's Open questions its question settles, that entry goes, only while it still stands there word for word,
  /// and its words join the line where they differ from the question's; every other entry stays as it is, and a section
  /// left empty goes. All of that is first judged together, before anything is written, over the board as it would then
  /// be, with blockers taken out before blockers are added, and each text by the rules the board judges a text by:
  /// where a point cannot be applied, such as for a dated line or a circle of blockers, the accept is refused the same
  /// way, with one reason for each such point, naming its issue and why, with nothing written and no point accepted;
  /// the person may reject that point and accept again. Then all of it is written as one save. Where the tracker
  /// refuses the write of an issue, the points of the others stand, the reasons name the issue, the tracker's refusal
  /// and the issues written already, no issue moves, the agents run on and the analysis stays open; the next accept
  /// writes only what is missing and makes no new issue twice, also after a restart of the planner, which cuts an
  /// accept off the same way. While it is being accepted, getAnalysis and the event `analysis` answer the analysis as
  /// it stood before, but with `standing` RUNNING, `endable` false and `accepting` saying at which step it is; a second
  /// accept, an answer, a block of answers, accept-all, again and extend are refused with NOT_ACCEPTABLE, whose reason
  /// says that the analysis is being accepted. An end that comes meanwhile by a change of its draft's stories or the
  /// stop of its run is not refused but kept, and applied after the accept; endAnalysis is refused with NOT_ENDABLE; a
  /// result an agent hands in meanwhile is kept too, and applied where the accept failed. After the save the runs whose
  /// working state asked for the analysis move their issues on, as one group of moves to the rule's done state, each
  /// issue only while it still stands in that working state and its analysis was accepted: one somebody moved since
  /// stays where it is, its analysis written all the same, and one whose analysis the person rejected stays in the
  /// working state. An issue `notAnalyzed` names keeps its state too, also at the acceptance of a plan's draft. Moves
  /// that fail or are cut off by a stop leave the accept answered and the issues where they stand, and are tried again
  /// on the planner's next poll of the analyses and when the project is opened, an issue standing in the done state
  /// already being only recorded. Then every agent's task is stopped and the analysis's key stock ends; where Porelo
  /// does not answer for the stock, the accept stands and the planner's next polls end it. Answers the analysis.
  /// Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers
  /// AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503).
  Future<Analysis> acceptAnalysis(String project, String analysis, AnalysisAcceptRequest request) => _caller.json(
    'acceptAnalysis',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'accept']),
    Analysis.fromJson,
    body: request.toJson(),
  );

  /// Accepts every point of the analysis not yet accepted or rejected, of the issues and across issues; while the
  /// analysis is being accepted it is refused as AnalysisRefused (409) with the code NOT_ACCEPTABLE. The points are
  /// judged together before anything is written, over the board as it would then be, with blockers taken out before
  /// blockers are added: where one cannot be applied the call is refused with NOT_ACCEPTABLE, one line in
  /// `parameters.reasons` for each such point with its issue and why, and nothing is written or accepted. The changes
  /// are then written as one save and form one new revision, told to every running agent as one notice. Where the
  /// tracker refuses the write of an issue, the points of the others stand and are kept as accepted, the refusal is
  /// answered, and accepting again writes only what is missing and makes no new issue twice. Answers the analysis.
  /// Answers NoAnalysis (404) for an analysis the project does not hold, AnalysisRefused (409) for one accepted or
  /// ended. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read
  /// InstallationUnreadable (503).
  Future<Analysis> acceptAllAnalysisPoints(String project, String analysis) => _caller.json(
    'acceptAllAnalysisPoints',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'accept-all']),
    Analysis.fromJson,
  );

  /// Starts every agent of the analysis anew at its current revision, in the same chat, with the agents, hours, tokens
  /// per issue and comment the Start of the story's work chose, else with the work rules' bounds read anew, and stops
  /// the tasks they replace once the new ones started; the person's answers stay and are handed to the new agents in
  /// their file answers.md. While the analysis's stock holds fewer keys left than the agents it answers
  /// AnalysisKeysNotReleased (409), its `parameters.release.tasksWanted` the unused keys the stock is to hold for them,
  /// those it holds already included, one for each agent, and starts nothing. An analysis not started, accepted or
  /// ended is AnalysisRefused (409), and one being accepted is too, with the code NOT_ACCEPTABLE. Answers the new
  /// tasks. Answers NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it
  /// answers AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503). A Porelo
  /// that refuses the start of an agent is AnalysisStartRefused (409) with Porelo's refusal in `parameters.refusal`:
  /// the planner tries to stop each agent this call had started, one it cannot stop goes on, and the analysis stands as
  /// before. A Porelo that cannot be reached is PoreloUnreachable (503).
  Future<AnalysisStarted> analyzeAgain(String project, String analysis) => _caller.json(
    'analyzeAgain',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'again']),
    AnalysisStarted.fromJson,
  );

  /// The person's answer to the point `point` names, as getAnalysis keys it: ACCEPT applies a proposal through the
  /// board's writes (a new issue filed, a size, an estimate, a blocker added or removed) and forms a new revision of
  /// the analysis that every running agent is told of in its inbox, a notice whose first line is `Revision <n> of the
  /// analysis, from the planner:`; an issue's analysis or a finding accepted changes nothing on the board until the
  /// analysis is accepted. REJECT takes `reason`. DISCUSS puts the point's words into its agent's inbox and leaves it
  /// open, also a question to the person `point` names; it is refused while a bound stopped the agents. A point
  /// answered already is AnalysisRefused (409), except that a blocking finding accepted may still be rejected, which
  /// lifts it, and an issue's analysis accepted may still be rejected, so that the rest can be accepted without it.
  /// While the analysis is being accepted, every answer is AnalysisRefused (409) with the code NOT_ACCEPTABLE. A point
  /// the analysis does not hold is AnalysisRefused (409) with the code UNKNOWN_POINT. Answers the analysis. Answers
  /// NoAnalysis (404) for an analysis the project does not hold; a write on the board answers as the board's writes do.
  /// Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read
  /// InstallationUnreadable (503).
  Future<Analysis> answerAnalysisPoint(String project, String analysis, AnalysisAnswerRequest request) => _caller.json(
    'answerAnalysisPoint',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'answer']),
    Analysis.fromJson,
    body: request.toJson(),
  );

  /// Ends the analysis the path names without accepting it, for one neither the run of a story nor the draft of a plan
  /// has, whether it is not started, running, stopped or ready; it takes no body. Every agent's task is stopped and the
  /// analysis's key stock ends; where Porelo does not answer for one of them, the end stands and the planner's next
  /// polls stop what is left. No issue is written or moved; a proposal the person accepted before stays on the board.
  /// The analysis answers as ENDED from then on, without `standing`, takes no more answers, and is no open analysis of
  /// the project and no need of the person any more. An end that comes while its agents are being started is kept and
  /// applied after it: the answer then still names the state before, and the event `analysis` tells the end. One that
  /// is not `endable` is AnalysisRefused (409) with the code NOT_ENDABLE and nothing changes: one of a run, which the
  /// stop of the story's work ends, one of a plan's draft, which ends with its draft, one being accepted, and one
  /// accepted or ended already. Answers the analysis. Answers NoAnalysis (404) for an analysis the project does not
  /// hold. Without the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read
  /// InstallationUnreadable (503).
  Future<Analysis> endAnalysis(String project, String analysis) => _caller.json(
    'endAnalysis',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'end']),
    Analysis.fromJson,
  );

  /// Extends the analysis a bound stopped: it runs `hours` from now (1 to 168) with a usage bound of `tokensPerIssue`
  /// times its issues, counted from its usage now, and every agent starts again at the current revision in the same
  /// chat with the person's answers. Hours or tokens out of range are refused as AnalysisRefused (409) with the code
  /// BOUNDS, and so is an Extend while the usage so far cannot be read. While the analysis's stock holds fewer keys
  /// left than the agents it answers AnalysisKeysNotReleased (409), its `parameters.release.tasksWanted` the unused
  /// keys the stock is to hold for them, those it holds already included, one for each agent, and starts nothing. An
  /// analysis no bound stopped is AnalysisRefused (409) with the code NOT_STOPPED, and one being accepted with
  /// NOT_ACCEPTABLE. Answers the new tasks. Answers NoAnalysis (404) for an analysis the project does not hold. Without
  /// the Matrix homeserver it answers AnalysisNeedsChat (403), and while the installation cannot be read
  /// InstallationUnreadable (503). A Porelo that refuses the start of an agent is AnalysisStartRefused (409) with
  /// Porelo's refusal in `parameters.refusal`: the planner tries to stop each agent this call had started, one it
  /// cannot stop goes on, and the analysis stands as before. A Porelo that cannot be reached is PoreloUnreachable
  /// (503).
  Future<AnalysisStarted> extendAnalysis(String project, String analysis, AnalysisExtendRequest request) =>
      _caller.json(
        'extendAnalysis',
        'POST',
        PlannerCaller.target(['projects', project, 'analyses', analysis, 'extend']),
        AnalysisStarted.fromJson,
        body: request.toJson(),
      );

  /// The person's answers to one block of the agents' questions, each a choice the question offers, the person's own
  /// words, or both; each answer goes into the asking agent's inbox, and a question left out of the block stays open. A
  /// question answered already is left out: its answer stands, what the block says to it is dropped, and
  /// `answeredAlready` names it; a block whose questions were all answered already changes nothing and answers them all
  /// there. A question named twice is AnalysisRefused (409) with the code ANSWERED, a question the analysis does not
  /// hold UNKNOWN_POINT, a choice it does not offer UNKNOWN_CHOICE; none of them changes anything. The person's words
  /// are written into the question's issues at the acceptance, so a line of them that carries a date refuses the whole
  /// block as TextDated (422), the first such line named: `item` is the question's key, `part` is `answer`, `line`
  /// counts from 1 in the words sent, and `text` is the line as sent. While the analysis is being accepted, the block
  /// is AnalysisRefused (409) with the code NOT_ACCEPTABLE. Answers the analysis with the questions left out. Answers
  /// NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers
  /// AnalysisNeedsChat (403), and while the installation cannot be read InstallationUnreadable (503).
  Future<AnalysisAnswered> answerAnalysisQuestions(String project, String analysis, AnalysisQuestionsRequest request) =>
      _caller.json(
        'answerAnalysisQuestions',
        'POST',
        PlannerCaller.target(['projects', project, 'analyses', analysis, 'questions']),
        AnalysisAnswered.fromJson,
        body: request.toJson(),
      );

  /// Starts each agent of the analysis the path names as a Porelo task in the person's account, in the analysis's chat,
  /// its attended session started at once, detached, with its prompt as its first turn and no run limit, each drawing a
  /// key of the analysis's own stock `planner/analysis/<id>`; a lane reads its one repository, a whole-set reviewer or
  /// a lane of more than one repository all repositories, read only. The analysis then runs until its end time, the
  /// hours the Start of the story's work chose, else the work rules' key `analysis.hours` from now (1 hour where they
  /// name none in 1 to 168), or until its agents' usage reaches its bound, the tokens per issue that Start chose, else
  /// `analysis.tokensPerIssue` (40,000,000 where they name none above 0), times the issues of its stories, or cannot be
  /// read at three polls in a row; each of these stops every agent's task. While the stock holds fewer keys left than
  /// the agents to start it answers AnalysisKeysNotReleased (409) with the release in `parameters`, and starts nothing.
  /// An analysis already started, accepted or ended is AnalysisRefused (409). Answers the analysis's tasks. Answers
  /// NoAnalysis (404) for an analysis the project does not hold. Without the Matrix homeserver it answers
  /// AnalysisNeedsChat (403) and starts no task, and while the installation cannot be read InstallationUnreadable
  /// (503). A Porelo that refuses the start of an agent is AnalysisStartRefused (409) with Porelo's refusal in
  /// `parameters.refusal`: the planner tries to stop each agent this call had started, one it cannot stop goes on, and
  /// the analysis stands as before. A Porelo that cannot be reached is PoreloUnreachable (503). The mock mode answers
  /// AnalysisNeedsChat (403).
  Future<AnalysisStarted> startAnalysis(String project, String analysis) => _caller.json(
    'startAnalysis',
    'POST',
    PlannerCaller.target(['projects', project, 'analyses', analysis, 'start']),
    AnalysisStarted.fromJson,
  );

  /// Answers what the project's `project.yml` still lacks for the person's assistant, so a window shows the lines
  /// before the person writes a word, in `last` what became of the newest offer of one, and in `preAnalysisWords` the
  /// words the project gives for a story's pre-analysis. startAssistant checks the lines again. Reads the project's
  /// file and Porelo's answer to it, and records, starts and writes nothing. Where either cannot be read it answers
  /// ViewUnavailable with the view `assistant`, never an empty list.
  Future<AssistantStart> getAssistantStart(String project) => _caller.json(
    'getAssistantStart',
    'GET',
    PlannerCaller.target(['projects', project, 'assistant']),
    AssistantStart.fromJson,
  );

  /// Records and starts the person's assistant: one task that talks with the person in its terminal, reads the board
  /// and changes it for them. It is another task than a plan's assistant, and holds none of the rights of one. Its kind
  /// is assistant, with no role, no repository, no issues and no `rights`, mode AGENT, and as agent and model the
  /// person's choice, else the first agent and model of the first sound work rule whose names are 1 to 128 UTF-16 code
  /// units; it names no result file. It is started with every repository of the project read only. The planner gives it
  /// these operations as its tools and no other, whatever the work rules say: getOutline, searchItems, listIssues,
  /// getIssueParts, getStory and getWorkflow to read, applyBoardChange, createStory, setStoryText, moveIssues and
  /// comment to write. The project's file has to release them: where it does not, the call is refused as
  /// ProjectFileLacks with the lines it lacks, before anything is recorded. What the assistant alone may do with them
  /// is said at the head of this contract; that it asks the person before it moves, closes or comments is its brief's,
  /// and the planner cannot check it. The planner starts the task itself through Porelo's Start, with the offer as
  /// callerKey, again by itself only while it waits, and answers what became of it in `start` (see StartedTask; a
  /// locked vault, held starts, no certified key, an agent not signed in and one Porelo does not offer are named
  /// there). With `story`, a story without issues, or only with issues closed as not planned, the assistant is for that
  /// story's pre-analysis: the planner first moves the story into the state that carries `preAnalysis`, and only then
  /// records and starts; where the move is refused, no assistant starts and no offer is recorded. A start Porelo
  /// refuses at once moves the story back in the same call; one that waits leaves it in the pre-analysis, and the story
  /// names the start in its `preAnalysis`. The changes stream announces the new board as it does after any save.
  /// Without `story` the call saves and announces nothing itself. No task events are taken for its offer. The JSON body
  /// is at most 65536 bytes; the words are 1 to 4000 characters and not blank, else InvalidSettings. NoAssistant
  /// (reason) when no sound work rule offers an agent or the brief would exceed 65536 UTF-8 bytes.
  /// WorkRecordUnavailable(project,reason) when the offer cannot be recorded; ViewUnavailable(view,reason) with the
  /// view `assistant` when the project's file or Porelo's answer to it cannot be read. A line of the words that carries
  /// a date is refused (TextDated), and one naming who asked for it until the body carries `confirm: true`
  /// (TextNeedsConfirm); neither records an offer.
  Future<AssistantStarted> startAssistant(String project, AssistantRequest request) => _caller.json(
    'startAssistant',
    'POST',
    PlannerCaller.target(['projects', project, 'assistant']),
    AssistantStarted.fromJson,
    body: request.toJson(),
  );

  /// Answers the breaches of the stories' rules as the board the planner holds computes them, the board's `rules`
  /// grouped: each with its rule, the story it concerns (null for a breach of an issue's own) and the issues it names,
  /// for an issue's own breach that issue first, in the board's order. The issues in no story are one breach. An empty
  /// list means the board breaks none. While the planner reads the board whole and holds none to answer from, it
  /// answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<Breaches> listBreaches(String project) =>
      _caller.json('listBreaches', 'GET', PlannerCaller.target(['projects', project, 'breaches']), Breaches.fromJson);

  /// Applies a board change in one call: new issues, each named by a key of the caller's, and changes of existing
  /// issues. Every item is judged by the rules the window's own calls keep (createIssue, setIssueText, setIssueFields,
  /// setWorker, setBlockedBy, setStoryIssues and moveIssues) against the board as it stands, before anything is
  /// written; then the new issues are made with their blockers. What an issue holds already is not written. The
  /// existing issues are read once before they are written, then each is written once, text, fields, worker and
  /// blockers together, and each story they join or raise once after them; the states follow. An issue changed since
  /// the board was read and before that read is refused with ItemChanged. GitHub has no conditional write: a size,
  /// estimate, priority, worker, blocker or story link that somebody else changes after that read is written over
  /// without an ItemChanged when the issue's write starts within 10 s of the read; an issue begun later is read again
  /// and refused. A text is read right before it is written. A blocker or story is named by an existing id or by a key
  /// of the same body, resolved to the id made for it. A key is never an id of the board and an issue is changed once
  /// in a body, else the whole body is refused (EditNotAllowed). Before anything is written every item is judged on
  /// what needs no write, by the rules of the calls named: each text part, each blocker (not the issue itself, an issue
  /// of the board or a new issue, none twice, none leading back through the board's blockers and the body's own), a
  /// story that is a story of the board, and a state of the workflow; the refusal is the one the call alone would give.
  /// An item refused never stops the others; an item whose blocker or story is a key of a refused item, one listed
  /// after it included, is refused naming that key (KeyRefused, item and key), and a key naming no item of the body is
  /// refused naming it (NoSuchKey, item and key). A refusal or failure of the store for one item never ends the call:
  /// the item is REFUSED with it, and once the store cannot be reached or is busy the items after it are refused with
  /// the same, untried. The call's time is 90 s times the planner's services limit factor from the call's start: no
  /// item starts once the call's time is spent, and an item started finishes all its steps; each item not started is
  /// REFUSED with CallTimeSpent (503, item, empty for a new issue; "Not started: the call's time was spent; send it
  /// again."), and the caller sends those items again. An item whose later step is refused after an earlier step of it
  /// was written is REFUSED as PartlySaved, `issues` naming it and the detail the steps that stand and the refusal of
  /// the next. The answer names every item once, new issues first in the order sent, each with its key, its id when it
  /// stands and SAVED, UNCHANGED or REFUSED with the refusal; SAVED is told by whether a step of the item wrote. A new
  /// open issue made above its story's priority, before review, raises the story in the same save, and the new issue's
  /// item names it in `raised`. Each item's title and parts are checked before anything is written, a new issue's
  /// whole, an existing issue's against the parts it holds: an item with a line that carries a date is REFUSED with
  /// TextDated, and one with a line naming who asked for it with TextNeedsConfirm unless the body carries `confirm:
  /// true`. A task's item, new or changed, that names a closed state of the workflow or a state behind a reading state
  /// (one later in the workflow's order than the first reading state, the state of a work rule whose role reads), as
  /// its state or one it passes, is REFUSED with PersonOnly (403, item and to) before it is judged, wherever the item
  /// stands, and so is any that names a state while the project's work rules are not read; the others go on. The
  /// person's assistant alone may name an open state behind a reading state and, for an existing issue, a closed state
  /// after the first, as the head of this contract says. The JSON body is at most 1056672 bytes. The changes stream
  /// announces the new board as it does after any save.
  Future<BatchSaved> applyBoardChange(String project, BoardChange request) => _caller.json(
    'applyBoardChange',
    'POST',
    PlannerCaller.target(['projects', project, 'changes']),
    BatchSaved.fromJson,
    body: request.toJson(),
  );

  /// Saves the correction its preview showed, once the person in the window or an agent through its tool confirmed it,
  /// as a move is saved, under the person's own account. In its turn among the saves, before anything is written, the
  /// correction is checked again on the board as it stands: each of the preview's targets must stand at the version
  /// `seen` holds for it (ItemChanged; BasisIncomplete for one `seen` lacks), the warning must still stand on the item,
  /// no other warning may hold the item back (CorrectionRefused), and the preview, computed again, must answer the
  /// digest sent (PreviewChanged). A stale, changed or repeated confirm so writes nothing. Only the warning corrected
  /// is lifted, only for this write; any other warning holds the item as before. A correction never writes a state: a
  /// Priority writes the story's priority alone, touches no issue and so neither waits on nor stops a run. A Labels
  /// makes exactly the calls its preview listed on the repository's forge, with the person's own login there and in the
  /// preview's order, and no commit; it has no targets, so `seen` is exactly `{}`, since a repository has no item
  /// version, and any other is refused (MoveNotAllowed, "A repository's correction sends its versions seen as {}.").
  /// The repository's labels are read anew from its forge, as for the preview; its warning must still stand, so a
  /// second run, once the warning is gone, writes nothing (CorrectionRefused), and the calls computed again from them
  /// must answer the digest sent, so labels changed since the preview write nothing (PreviewChanged). A call the forge
  /// refuses stops the calls after it and is refused as a call that cannot be saved (MoveNotAllowed), named by the
  /// forge's status alone, never its words; the calls made before it stay made, and the repository's labels are read
  /// again at the next Refresh.
  Future<CorrectionSaved> saveCorrection(String project, CorrectionConfirm request) => _caller.json(
    'saveCorrection',
    'POST',
    PlannerCaller.target(['projects', project, 'corrections']),
    CorrectionSaved.fromJson,
    body: request.toJson(),
  );

  /// Checks the correction a warning's `correction` offers, other than a Move, against the board as the planner reads
  /// it, with what the person picked among its `choices`, and answers what it would write, its targets with their
  /// versions and the digest the save sends back; the request carries no revision and no versions. A Priority of a
  /// story and the Labels of a repository are the kinds carried out here; any other is answered NotOffered, and so is a
  /// Labels by a store that holds no repository's labels. Nothing is written or pushed. The digest covers the project's
  /// repository and branch, the item or the repository corrected, every target with its version, the warning's kind,
  /// what the item holds now (`from`), the choice and every call, never the board's revision. A repository's labels are
  /// read anew from its forge, to their last page as every read of them, before its calls are computed, so no call
  /// names a label someone deleted or created since they were last read; a read the forge refuses, or of more labels
  /// than the planner reads, is refused as a call that cannot be saved (MoveNotAllowed), named by the forge's status
  /// alone, and a read the forge does not answer, or refuses for the login, as the store's refusals answer it. A Move
  /// is previewed and saved through /moves/preview and /moves, as any move of the issue. The correction is confirmed by
  /// the person in the window or by an agent through its tool, which then sends the preview's targets back as `seen`
  /// with its digest; a Move warning's correction stays with moveIssues for an agent, and its preview here answers
  /// NotOffered.
  Future<CorrectionPreview> previewCorrection(String project, CorrectionRequest request) => _caller.json(
    'previewCorrection',
    'POST',
    PlannerCaller.target(['projects', project, 'corrections', 'preview']),
    CorrectionPreview.fromJson,
    body: request.toJson(),
  );

  /// Sets the priority, size or story of many issues and the priority of stories, judged against the board as it stands
  /// by the rules setIssueFields, setStoryIssues and setPriority keep; a member left out stays as it is. What the rules
  /// allow is written as one command group, one command per write (an issue's fields, a story's issue list, a story's
  /// priority), each checked against the version of its items the board held when judged. A group refused as changed
  /// before any of its commands stood is judged again once on the board as it then stands; a second such refusal
  /// answers ItemChanged and writes nothing. A store refusal after some commands of the group stood answers PartlySaved
  /// (502), `issues` naming the items that stand and the detail what was saved and what was not; a refusal before any
  /// stood answers as that refusal alone. A story never stands below its open issues as the call leaves them: an issue
  /// given a priority above its story's, or joining a story of a lower priority, raises that story in the same group,
  /// and the issue's result names the stories raised in `raised`; a story that cannot be set refuses the issue instead.
  /// A story given a priority below the highest of its open issues as the call leaves them is refused (MoveNotAllowed,
  /// naming the issue), while a call that lowers the issues and their story together is saved. An issue given a story
  /// leaves its old story and joins the new one, as setStoryIssues moves it; work at it goes on. The answer names every
  /// item once, issues first, in the order sent: SAVED, UNCHANGED or REFUSED with the refusal; an item refused never
  /// stops the others, and no running work refuses the whole call. The JSON body is at most 65536 bytes. The changes
  /// stream announces the new board as it does after any save.
  Future<BatchSaved> setFieldsOfMany(String project, ManyFields request) => _caller.json(
    'setFieldsOfMany',
    'PUT',
    PlannerCaller.target(['projects', project, 'fields']),
    BatchSaved.fromJson,
    body: request.toJson(),
  );

  /// Answers the board's issues that no story names and that are not sub-issues, at any depth, of an issue a story
  /// names. An issue in a state the workflow does not have is listed too, with its warning, after those in the
  /// workflow's states. Issues follow the board's order of states, then the order in which the store supplies the
  /// board's issues. The story query parameter is required and accepts only none; a missing or other value is refused
  /// before any board or work record is read (InvalidName). State and repository filter each issue's own fields; values
  /// within a filter are alternatives and different filters must all match. Follow next until null with the same
  /// filters. The revision identifies store content. Pages contain at most 60,000 JSON characters including their
  /// envelope, except an indivisible larger issue, which is answered alone. While the planner reads the board whole and
  /// holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask
  /// again after those seconds.
  Future<IssueList> listIssues(
    String project, {
    int? limit,
    String? after,
    List<String>? state,
    List<String>? repository,
    required String story,
  }) => _caller.json(
    'listIssues',
    'GET',
    PlannerCaller.target(
      ['projects', project, 'issues'],
      {'limit': limit, 'after': after, 'state': state, 'repository': repository, 'story': story},
    ),
    IssueList.fromJson,
  );

  /// Writes a new issue into the named repository of the project, saved as a move is saved; the story it is hung into,
  /// when one is named, is its one target, checked against the version `seen` holds for it, and `seen` is otherwise not
  /// checked. On every store, a state the workflow lacks is refused with StateNotAllowed (422) before anything is
  /// created, and is never repeated. For a tracker's store, the requested state and fields are written in the create's
  /// single save, with one revision, and the state is checked as a move is before anything is created: a closed state
  /// is refused with StateNotAllowed (422), and other move checks answer 422 with the move's refusal, never
  /// PartlySaved; the item parameter is empty because no issue exists yet. A store without creation in a state keeps
  /// the create followed by a move, whose failure is PartlySaved. The JSON body is at most 1056672 bytes. A composed
  /// body longer than the tracker takes is refused, never cut. The new issue's topic labels (the seven topics and the
  /// platforms windows and macos), when named, are set as an edit sets them: on GitHub a label the issue read back does
  /// not carry is refused (LabelsNotKept, naming the repository and the new issue, which stands without it). A new open
  /// issue made above its story's priority, before review, raises the story in the same save to the highest priority of
  /// its open issues, and the answer names it in `raised`; a story that cannot be set refuses the create instead
  /// (MoveNotAllowed). A task's new issue in a closed state of the workflow, in a state behind a reading state or in
  /// any state named while the project's work rules are not read is refused with PersonOnly (403) before anything else
  /// is judged; the person's assistant alone may make one in an open state behind a reading state, while the work rules
  /// are read. The changes stream announces the new board as it does after any save.
  Future<IssueAdded> createIssue(String project, NewIssueRequest request) => _caller.json(
    'createIssue',
    'POST',
    PlannerCaller.target(['projects', project, 'issues']),
    IssueAdded.fromJson,
    body: request.toJson(),
  );

  /// Answers one issue with its text, its sub-issues and its What must be true paragraph when it has one. An id two
  /// issues share answers NoSuchIssue, since no one issue is meant. While the planner reads the board whole and holds
  /// none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again
  /// after those seconds.
  Future<IssueReply> getIssue(String project, String issue) => _caller.json(
    'getIssue',
    'GET',
    PlannerCaller.target(['projects', project, 'issues', issue]),
    IssueReply.fromJson,
  );

  /// Writes the issue's whole list of blockers, checked against the version `seen` holds for the issue; whether the
  /// list leads back to the issue is judged on the blockers as they stand at the write: a blocker taken out no longer
  /// blocks it, one added does. Each blocker is named once, is one of the board's issues and is not the issue itself; a
  /// list that would make an issue wait on itself through its blockers, or that adds or takes out a blocker a warning
  /// holds back, is refused (EditNotAllowed) before anything is written. A list equal to the issue's saves nothing and
  /// answers the current revision. The JSON body is at most 1056672 bytes. The changes stream announces the new board
  /// as it does after any save.
  Future<EditSaved> setBlockedBy(String project, String issue, BlockedByRequest request) => _caller.json(
    'setBlockedBy',
    'PUT',
    PlannerCaller.target(['projects', project, 'issues', issue, 'blockedBy']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Writes one comment of the person's text on the issue, with the person's own access. The board shows no comment, so
  /// the call carries no versions, the board is not read again and the changes stream announces nothing. A comment
  /// opening with the planner's own marker `<!-- porelo:` is refused, since the planner reads its own records from such
  /// comments. The JSON body is at most 1056672 bytes. A comment the tracker took without answering is answered
  /// PartlySaved, so it is not written twice. A comment a task writes opens with the line `task:<project>:<task>`
  /// naming it, and an empty line, before its text; a task's text holding `<!--` anywhere is refused as EditNotAllowed,
  /// so it neither carries a line that reads as the planner's own record nor hides words from the person reading the
  /// tracker.
  Future<void> comment(String project, String issue, CommentRequest request) => _caller.nothing(
    'comment',
    'POST',
    PlannerCaller.target(['projects', project, 'issues', issue, 'comments']),
    body: request.toJson(),
  );

  /// Writes the members the body names, checked against the version `seen` holds for the issue: a member left out stays
  /// as it is, and null clears a size, an estimate or a rank; a priority is never cleared, and a body naming no field
  /// is refused. A priority above the priority of the issue's story, while the issue is open and before review, raises
  /// the story to it in the same save, and the answer's versions include the story; a story the planner cannot set,
  /// such as one the board holds back, refuses the issue's priority instead (MoveNotAllowed). Values equal to the
  /// issue's save nothing and answer the current revision. The JSON body is at most 65536 bytes. The changes stream
  /// announces the new board as it does after any save. Work at the issue refuses nothing.
  Future<EditSaved> setIssueFields(String project, String issue, IssueFieldsRequest request) => _caller.json(
    'setIssueFields',
    'PUT',
    PlannerCaller.target(['projects', project, 'issues', issue, 'fields']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Answers one issue of the board the planner holds with its fields and its text split into the parts setIssueText
  /// writes, each by the same name; a part the text does not hold is absent. Its own sections are answered by heading
  /// in sections, and its loose leading paragraphs as exact target texts in paragraphs. A text whose sections cannot be
  /// told apart for certain answers parts, sections and paragraphs as null and the whole text in `text`, with the first
  /// thing to repair in `fault`. An id two issues share answers NoSuchIssue. While the planner reads the board whole
  /// and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header:
  /// ask again after those seconds.
  Future<IssueParts> getIssueParts(String project, String issue) => _caller.json(
    'getIssueParts',
    'GET',
    PlannerCaller.target(['projects', project, 'issues', issue, 'parts']),
    IssueParts.fromJson,
  );

  /// Checks the story's run, stopped status, exact completed round and the versions `seen` holds for its targets: the
  /// issue and every deferred issue of the story it reconciles, so a window sends the versions of the story's issues.
  /// The choice clears the stop before an offer leaves. REVIEW_ANYWAY retains findings and saves the rule's done state.
  /// ONE_MORE_ROUND offers a rework with the saved blocking findings, whose work is read next, in the Reworking rule's
  /// first mode and model; where no readable finding blocks, or no rule takes the issue to a rework, it offers a reader
  /// of the same work, in the Reading rule's first mode and model. It grants one more reading only at the limit. REWORK
  /// offers rework with the saved blocking findings and the operator's words, which it requires only when no saved
  /// finding blocks, in the given mode, agent and model or else the Reworking rule's first ones. A reading stopped as
  /// INVALID_FINDINGS, whose findings could not be read, or by a reader that ended FAILED or BLOCKED, takes
  /// ONE_MORE_ROUND, a new reader of the same build, and REVIEW_ANYWAY; it refuses REWORK as ReworkNeedsFindings, since
  /// nothing guides it. It keeps no findings, as no other stopped reading does, so it is known by that once a failed
  /// choice has renamed its reason NEXT_STEP_UNAVAILABLE. Neither counts a reading. Stopped or halted runs refuse
  /// choices, and so does an issue that joined another story whose run goes on with it (WorkNotAllowed). The body is at
  /// most 65536 bytes.
  Future<ReadingReply> chooseReading(String project, String issue, ReadingRequest request) => _caller.json(
    'chooseReading',
    'POST',
    PlannerCaller.target(['projects', project, 'issues', issue, 'reading']),
    ReadingReply.fromJson,
    body: request.toJson(),
  );

  /// Writes the issue's title and the named parts of its text the body names, every other byte of the text as it was:
  /// what it covers, Why this size, What must be true, Plan, Acceptance, Open questions, To be checked and Findings. A
  /// member left out stays as it is; null removes the part with its lead or heading, except what the issue covers and
  /// What must be true, whose null is refused, and the title, which is never removed. Also needs, Attachments (changed
  /// through attachFile and removeAttachment), the fields and the stage comments are not written by this call; a member
  /// of sections that names one of those two headings is refused. The member sections writes or removes sections under
  /// the person's own second-level headings; an optional as renames an existing heading in place. A reserved or
  /// repeated source heading or an existing rename destination is refused. The member paragraphs rewrites or removes
  /// loose paragraphs above the first section, excluding covers and named leads, by an exact unique match with their
  /// original text from getIssueParts. All paragraph targets and renames are checked against the body read before any
  /// replacement. An unknown member or a body naming nothing is refused (EditNotAllowed). The member labels sets the
  /// item's topic labels (TopicLabels, the seven topics and the platforms windows and macos): a label outside them that
  /// the item carries stays, and a name outside them is refused (LabelNotAllowed) before anything is written. On GitHub
  /// the item is read back after the write, since GitHub drops labels without an error for an account that may not set
  /// them; labels it carries other than every label sent - the topic labels asked and those of the person's own it
  /// carried - are refused (LabelsNotKept, naming the repository and the item), never answered as saved, while what
  /// else the edit wrote stands and the changes stream announces it. GitHub matches a label's name in any case, so a
  /// label it carries as Tests is the topic label tests: it counts as carried, is taken off when left out, and is never
  /// sent beside tests. A topic label the repository lacks is created by GitHub for the write in its own grey without a
  /// description and stays so: the next Refresh shows it as differing in the repository's warning, whose Labels
  /// correction sets it right. A text and labels equal to the item's save nothing and answer the current revision. The
  /// edit is checked against the version `seen` holds for the item, and on GitHub the item is read again right before
  /// the write and the edit refused (ItemChanged, naming the item) when a person changed it since; GitHub takes no
  /// condition on an issue's update, so a change made in the one round trip between that read and the write is
  /// overwritten, and stays in GitHub's own history of the item. A part whose text holds a line Markdown reads as a
  /// heading of the first or second level, a lead of another leading part, a blank line in a leading part, a code
  /// block, an HTML comment, a pre or a details block left open, or a text that would grow the body past what the
  /// tracker takes, is refused (EditNotAllowed) before anything is written; so is a body whose sections cannot be told
  /// apart for certain, with the first thing to repair. The JSON body is at most 1056672 bytes. The changes stream
  /// announces the new board as it does after any save.
  Future<EditSaved> setIssueText(String project, String issue, IssueTextRequest request) => _caller.json(
    'setIssueText',
    'PUT',
    PlannerCaller.target(['projects', project, 'issues', issue, 'text']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Answers what the planner's runs know of one issue: its reading rounds and findings, whether a task works it and
  /// whether it asks the person. An issue no run ever worked answers its record with nothing in it. An id the board
  /// does not hold, or that two issues share, answers NoSuchIssue. While the planner reads the board whole and holds
  /// none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again
  /// after those seconds.
  Future<IssueWorkReply> getIssueWork(String project, String issue) => _caller.json(
    'getIssueWork',
    'GET',
    PlannerCaller.target(['projects', project, 'issues', issue, 'work']),
    IssueWorkReply.fromJson,
  );

  /// Writes the issue's worker into its head, checked against the version `seen` holds for the issue, saved as a move
  /// is saved, under the person's own account. A worker equal to the issue's is saved as nothing. A sub-issue takes its
  /// parent's worker and is refused one of its own. Whether work goes on at the issue refuses nothing: the planner
  /// reads the change and has the run ask the person. An issue a person works is refused an agent while it or one of
  /// its sub-issues stands in a working state, which no task entered.
  Future<WorkerSaved> setWorker(String project, String issue, WorkerRequest request) => _caller.json(
    'setWorker',
    'PUT',
    PlannerCaller.target(['projects', project, 'issues', issue, 'worker']),
    WorkerSaved.fromJson,
    body: request.toJson(),
  );

  /// Adds one open issue the board offers among its unlisted issues to the project, checked against the unlisted
  /// issue's own version `seen` holds for it, in one save: an issue enters the workflow's first state with Worker
  /// Manual, Priority Medium and the rank after the last issue of that priority; a story, an issue of the tracker's
  /// issue type Story in the project's own repository, gets Priority Medium and its rank and no state, so its state
  /// follows its issues. A store that adds no issue made outside the project answers NotOffered for any issue, before
  /// the issue is looked for; the Git store and the mock mode answer so. An issue the board does not offer, one on the
  /// board or outside its workflow among them, or one the tracker no longer holds, answers NotUnlisted, and the window
  /// reads the board again. On GitHub the issue is read again right before the write: one a person added to the
  /// project, closed or moved since the board was read is refused (ItemChanged, naming the issue), and one the board
  /// would show only as a warned issue no work starts on once added - a story outside the project's own repository, an
  /// issue under a story or an issue that is no item of the project, that is archived, or that the board does not place
  /// otherwise, an issue under a sub-issue or under an issue of another repository, an issue blocked by a story or by
  /// an item the board does not place, a story that blocks an item of the project - is refused (EditNotAllowed, field
  /// issue, naming the warning and what to repair), each before anything is written. A refusal never repeats the
  /// tracker's title or text. A failure after GitHub added the issue is PartlySaved, and the issue then stands outside
  /// the workflow until its state is moved. The JSON body is at most 65536 bytes. The changes stream announces the new
  /// board as it does after any save.
  Future<EditSaved> addUnlistedIssue(String project, ListIssueRequest request) => _caller.json(
    'addUnlistedIssue',
    'POST',
    PlannerCaller.target(['projects', project, 'items']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Attaches a file to an issue or a story: the planner uploads it to the tracker with the person's own access and
  /// adds one entry to the section Attachments of the item's text, made at the text's end when it is missing. An image
  /// is one line, `![name](address)`. Any other file is an entry of two parts: a list line with its name and size,
  /// then, after an empty line and indented by two spaces, `[name](address)` alone in a paragraph, since a tracker may
  /// give out a file only where its page shows the link alone. An entry a person wrote on one line, the link beside its
  /// size, is read too. The body is the file's bytes alone, and Content-Length is required. The board's `attachments`
  /// names the types taken, each with its largest size, and no file is larger than 25000000 bytes. A refusal given
  /// before the body was read (401, 403, 404, 411, 413 or 415) carries `Connection: close` and the planner closes the
  /// connection after it, so a caller reads the answer even when its sending breaks. `version` is compared before
  /// anything is uploaded (ItemChanged), and again when the entry is written. When the entry cannot be saved after the
  /// upload, the refusal names the address in `uploaded`: the file then stands at the tracker and no text links it. The
  /// entry is never put off by the planner itself, so a Busy of this call carries no `until`. Two cases are no refusal:
  /// when the tracker's answer to the write is lost and the text read again does not show the entry, the save is held
  /// for the person, as any text save is; and when the planner is stopped between taking the save and writing it, the
  /// caller gets no answer and the next start may still write the entry. An item the board does not hold, a story too,
  /// answers NoSuchIssue. The call takes no `requestKey`: one sent again after a lost answer may attach the file twice,
  /// so the caller reads the item first. The changes stream announces the new board as it does after any save.
  Future<AttachmentSaved> attachFile(
    String project,
    String item,
    Uint8List file, {
    required String name,
    String? type,
    required String version,
  }) => _caller.json(
    'attachFile',
    'POST',
    PlannerCaller.target(
      ['projects', project, 'items', item, 'attachments'],
      {'name': name, 'type': type, 'version': version},
    ),
    AttachmentSaved.fromJson,
    file: file,
  );

  /// Answers one attached file as its bytes, read from the tracker with the person's own access. Only an attachment the
  /// item holds is fetched, never an address a caller names. The answer always carries Content-Length, and its
  /// Content-Type is the file's own, or application/octet-stream when the tracker names none. A file larger than the
  /// board's `attachments` allow, `image` for an image and `file` for any other, is not answered (AttachmentTooLarge).
  Future<WireResponse> fetchAttachment(String project, String item, String attachment) => _caller.file(
    'fetchAttachment',
    'GET',
    PlannerCaller.target(['projects', project, 'items', item, 'attachments', attachment]),
  );

  /// Takes an attachment's entry, with every line of it, out of the section Attachments of an issue's or a story's
  /// text, and the heading with its last entry. The file itself stays at the tracker, as `fileStays` says; the board's
  /// `attachments` may hold a `removalNote` to show the person before the call. A link elsewhere in the text is not
  /// taken out (AttachmentInText). The changes stream announces the new board as it does after any save.
  Future<AttachmentRemoved> removeAttachment(
    String project,
    String item,
    String attachment, {
    required String version,
  }) => _caller.json(
    'removeAttachment',
    'DELETE',
    PlannerCaller.target(['projects', project, 'items', item, 'attachments', attachment], {'version': version}),
    AttachmentRemoved.fromJson,
  );

  /// Reads one issue, or one story with its issues, from the tracker before it answers, so a change made there by hand
  /// shows without a read of the whole project. The item is laid onto the board held and answered as getIssue or
  /// getStory answers it, with the board's revision; every stream of the project is told the board, also when an item
  /// found gone answers NoSuchIssue. It waits for the tracker: a few seconds for one item, and a whole read when no
  /// board is held yet or the project's files changed, within the time an agent's POST waits. An item the board does
  /// not hold, or the tracker no longer holds, answers NoSuchIssue; a project kept in a local directory, and the mock
  /// mode, answer NotOffered, since refreshProject reads them whole.
  Future<ItemRefreshed> refreshItem(String project, String item) => _caller.json(
    'refreshItem',
    'POST',
    PlannerCaller.target(['projects', project, 'items', item, 'refresh']),
    ItemRefreshed.fromJson,
  );

  /// Checks a batch of moves against the board as it stands, takes it into the project's queue and answers it queued;
  /// nothing waits for the tracker. A story moved to an open state takes no issue along; one moved to a closed state
  /// after the workflow's first, which rejects it whatever its name, takes its open issues and sub-issues that the
  /// board places with it; one moved to the completed state, the workflow's first closed one, is refused
  /// (MoveNotAllowed) unless each of its issues stands in Review, the state the last work leads to, or closed after the
  /// batch, and takes its issues and sub-issues that stood in Review on the board before the batch, and only those no
  /// earlier story move of the batch took, to the completed state with it; a working state is entered only by work,
  /// except by an issue a person works (worker MANUAL), which a person moves into and through the working states by
  /// hand, and by an issue an agent works; a story enters one only by its work. The body carries the digest of the
  /// batch's preview: before the batch is queued, the preview is computed again, and a batch whose preview answers
  /// another digest is refused (PreviewChanged), so a confirmation counts only for the batch and the repository the
  /// person was shown. The digest is judged against the board as previewed when no save of this window is pending, and
  /// otherwise against the board the window's pending saves leave, their moves laid on it. No move is refused for a
  /// task at work on its item and none stops one: a window asks movesOverWork first, shows the person what works there,
  /// and stops it by stopStoryWork before it sends the batch. A task still at work on an issue the batch moves, or for
  /// a story it moves, makes its run ask the person about the issue the task works on once the move is written. A
  /// move's `reason` is not part of the digest; on a store that keeps reasons (the workflow's `reasons`) it is written
  /// as a comment, after the item is closed, on the story whose shown state the move makes its closed state and on each
  /// issue the move closes, and once only, so the same move sent again after a save that failed in its comments writes
  /// what is missing. A queued save is written later, in the order the project's saves were taken, whether a window is
  /// open or not; a restart resumes it. It is judged once more on one read of what its rules need, and written in one
  /// call. Each move is judged on the version `seen` holds for its item or, for an item an earlier pending save of the
  /// same window writes, on the version that save left, so a person's own moves never refuse one another; a change by
  /// anyone else at the parts a move writes or its rule read refuses that item alone, and nothing of it is written,
  /// while a change elsewhere on the item is kept and the move saved beside it. A move on an item that did not stand,
  /// or one whose rule reads beyond its own item, is not sent. A move of an item a pending save writes is taken and
  /// queued behind that save, never refused for it. The board's `pendingSaves` carries the save while it is queued or
  /// being written; once written it leaves them, and refused or held it moves to `GET /projects/{project}/saves` with
  /// its own reason - the places of a conflict, the store's refusal or failure, or not sent behind another - for the
  /// person to send again or drop. The changes stream announces the board when the save is queued, starts and ends. A
  /// move whose call failed after it may have written counts as saved when the board read after it shows it, and is
  /// held otherwise.
  Future<SaveQueued> saveMoves(String project, Moves request) => _caller.json(
    'saveMoves',
    'POST',
    PlannerCaller.target(['projects', project, 'moves']),
    SaveQueued.fromJson,
    body: request.toJson(),
  );

  /// Checks a batch of moves as saving it would, against the board as the planner reads it, and answers what it would
  /// write and the warnings a person confirms before it is saved: every issue it moves with its repository, old and new
  /// state, every story it moves, its warnings, and its targets - every issue and story the batch changes, those a
  /// story's move carries along among them - each with its version. Nothing is stopped, written or pushed. The request
  /// carries no revision and no versions. The digest answered covers the project's repository and branch, the batch,
  /// every target with its version, each from and to state and the warnings, never the board's revision; the save sends
  /// it back, and the targets in its `seen`. What works on the items is no part of the preview: movesOverWork answers
  /// it. A refusal the save would answer for the batch itself, such as a working state, an unknown item or an open
  /// story moved to another open state, is answered here too. A planner that does not know this operation answers 404,
  /// and the window then moves nothing.
  Future<MovePreview> previewMoves(String project, MovesPreviewRequest request) => _caller.json(
    'previewMoves',
    'POST',
    PlannerCaller.target(['projects', project, 'moves', 'preview']),
    MovePreview.fromJson,
    body: request.toJson(),
  );

  /// Answers the board the planner holds in short, without reading the store anew: each story with its id, title, state
  /// and priority and each of its issues with its id, state, size and priority, in the board's order, the sub-issues
  /// below them following as the board lists them, then the issues no story names that are not sub-issues of an issue a
  /// story names. What it says of an item equals what the board says of it at the same revision. State and priority
  /// select each story's own fields and each loose issue's own fields; repository selects a story when any of its
  /// issues is of that repository, and a loose issue by its own repository. All of a selected story's issues are
  /// included. Values within a filter are alternatives; different filters must all match. Follow next until null with
  /// the same filters. A story is never split. Pages contain at most 60,000 JSON characters including their envelope,
  /// except an indivisible larger item, which is answered alone. While the planner reads the board whole and holds none
  /// to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after
  /// those seconds.
  Future<Outline> getOutline(
    String project, {
    int? limit,
    String? after,
    List<String>? state,
    List<String>? repository,
    List<String>? priority,
  }) => _caller.json(
    'getOutline',
    'GET',
    PlannerCaller.target(
      ['projects', project, 'outline'],
      {'limit': limit, 'after': after, 'state': state, 'repository': repository, 'priority': priority},
    ),
    Outline.fromJson,
  );

  /// Answers of each issue of the board the planner holds whether a draft can release it, and if not, why, by the rules
  /// getDraft checks a draft's issues by, so the person picks what can be planned. With `text` it answers only the
  /// issues in which every part of it is found, as a part of a word and without regard to case, anywhere in the story's
  /// id and title and the issue's id, title and text together, unlike searchItems, which finds whole words in one item;
  /// without it every issue of the board. The text is split at blanks; one of blanks alone is refused as InvalidName
  /// (400). The answer is one, in no pages. Nothing is read from the store anew and nothing is written. Without the
  /// Matrix homeserver it answers PlansNeedHomeserver (403), and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read. While the planner reads the board whole and holds none
  /// to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after
  /// those seconds.
  Future<PlanCandidates> planCandidates(String project, {String? text}) => _caller.json(
    'planCandidates',
    'GET',
    PlannerCaller.target(['projects', project, 'plan-candidates'], {'text': text}),
    PlanCandidates.fromJson,
  );

  /// Lists every plan of the project, running, ended or still a draft, in the order they started or, for a draft, were
  /// drafted, the oldest first: each with its id, its name where the person gave one, its state, when it started and,
  /// for an ended plan, when it ended; a deleted draft is left out. A plan starts from the release of its draft and a
  /// Start on a story enters none, so several plans of one project may run at once; a plan is read, ended, renamed,
  /// previewed and given inputs under `/projects/{project}/plans/{plan}`. A project that never had a plan answers an
  /// empty list. A read never waits for a writer. The mock mode lists its fixed plan. Without the Matrix homeserver it
  /// answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read; the mock mode answers as it always did.
  Future<PlanList> getProjectPlans(String project) =>
      _caller.json('getProjectPlans', 'GET', PlannerCaller.target(['projects', project, 'plans']), PlanList.fromJson);

  /// Makes a draft of a new plan from the issues the person chose, sub-issues included, of one story, several or none,
  /// and answers it under the id the planner made for it, as a plan's id is always made; the draft is then read,
  /// changed, deleted and released under `/projects/{project}/plans/{plan}`. A draft is a plan of its own in state
  /// DRAFT, kept in that plan's log across a restart, so a project holds several drafts beside its running plans. Its
  /// bounds are the work rules' `plan`, else the planner's defaults, as a plan started by a run takes them. The change
  /// is one DRAFT_CHANGED event of the person's; nothing runs, nothing is written on the board, and no store or tracker
  /// is asked beside the board as last read, on which the answer names the draft's open checks and places its plan as
  /// getDraft does. Where the work rules name a working state whose rule asks for an analysis or an estimate, the
  /// draft's stories are analyzed whole: the change makes an analysis of them in the analysis module, starting nothing,
  /// whose chat is the draft's `plan-<plan id>` and whose agents set the plan's order themselves; the person starts it
  /// from the analysis's page. A change of the draft's stories ends the analysis it had, its agents stopped, and makes
  /// a new one over the new stories, also after the old one was accepted; a draft of issues of no story alone has no
  /// analysis. An analysis that could not be made refuses nothing: the draft stands with the open check
  /// ANALYSIS_NOT_MADE, and the person's next read of it and its release try again. A draft whose id gives no chat name
  /// Porelo takes is refused as InvalidSettings (400), writing nothing. An issue named twice, an id of no form, or more
  /// than 500 issues are refused as InvalidSettings (400). Without the Matrix homeserver it answers PlansNeedHomeserver
  /// (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is
  /// read. The mock mode keeps no draft and answers NoPlan (404).
  Future<PlanDraft> createDraft(String project, PlanDraftCreateRequest request) => _caller.json(
    'createDraft',
    'POST',
    PlannerCaller.target(['projects', project, 'plans']),
    PlanDraft.fromJson,
    body: request.toJson(),
  );

  /// Answers the plan the path names, running or ended, as getProjectPlans lists it. It names the plan's id, state and
  /// revision, its bounds (an end and a usage in tokens, from the work rules' `plan` or else the planner's defaults of
  /// 12 hours and 600,000,000 tokens, cache reads included), the reasons it is held, and for each story of its scope
  /// the baseline frozen when the story joined, the end its estimates give, the end with every issue at its 80th
  /// percentile where that is measured, and the milestones reached. Ends use throughput measured in earlier ordinary
  /// plans of the current duration model; calibration names the frozen factor and sample counts. Each story or issue of
  /// no story also names its first planned end, first reached review time and offBy in minutes, positive when late,
  /// null while unknown. With `placements=true` it also names each group's placement, its lane, kind, order and reason,
  /// whether it starts now, and its forecast start and end where it has a time, for a running plan the work that is
  /// done in `done`, and the agents responsible in the plan in `agents`; a reader ignores a placement kind it does not
  /// know. A plan starts from the release of its draft, and a Start on a story enters no plan and joins none. It ends
  /// when the person ends it (ENDED_BY_PERSON), once the board shows every issue of its scope in review or later or
  /// closed (ENDED_REVIEWED), or at its end time (ENDED_TIME); its running tasks go on, nothing more of it starts, and
  /// it never runs again. A read never waits for a recompute: it answers the plan as last computed. The plan names no
  /// person and no account: a maker is a kind, and a task is named by its role and its offer. A plan id of no form
  /// answers InvalidName (400), and one the project does not hold NoPlan (404). The mock mode answers a fixed plan of
  /// agent lanes, its times counted from the read, under the id `mock-plan`. Without the Matrix homeserver it answers
  /// PlansNeedHomeserver (403), a task's tool call as well, and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read; the mock mode answers as it always did.
  Future<Plan> getPlan(String project, String plan, {bool? placements}) => _caller.json(
    'getPlan',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan], {'placements': placements}),
    Plan.fromJson,
  );

  /// Switches the deputy of the plan the path names on or off, while the plan runs, also while it is held. The plan
  /// goes on either way and never waits for its deputy. Switched on, a deputy starts by itself once it can, and until
  /// then `deputy` of the plan says why it does not run. Switched off, its key names no task of the plan from that
  /// write on, so each later answer and report of it, and its read of the plan's work and watch, is refused as
  /// NotThisPlan (404), and each other write of it, on the board too, as OperationNotGranted (403); none of them
  /// changes anything. What was taken before stands, and its task is stopped; until it is gone, the other reads its
  /// grant allows go on. The switch keeps its value while the work rules name no role of a deputy, when none runs, and
  /// holds again once they name one. The change is one DEPUTY_SWITCHED_ON or DEPUTY_SWITCHED_OFF event of the person's
  /// in the plan's log, its subject the plan's id and its change empty. The value the plan has already changes nothing
  /// and writes no event, so a call whose answer was lost may be sent again. Answers the plan, without its placements.
  /// Answers NoPlan (404) for a plan the project does not hold, a draft or one that no longer runs, judged first, and
  /// InvalidSettings (400) for either value where the work rules name no role of a deputy. Without the Matrix
  /// homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read.
  Future<Plan> switchDeputy(String project, String plan, PlanDeputyRequest request) => _caller.json(
    'switchDeputy',
    'PUT',
    PlannerCaller.target(['projects', project, 'plans', plan, 'deputy']),
    Plan.fromJson,
    body: request.toJson(),
  );

  /// Answers the draft the path names: its id, its name where the person gave one, its revision, its issues in the
  /// person's order, each with its story or none, and each open check on the board as last read: a project whose board
  /// has no text field Plan, which a released plan marks its issues in (NO_PLAN_FIELD, once, on the draft's first
  /// issue, with no way to settle it in the draft: the person adds the text field Plan to the project's board, and a
  /// project kept in a local directory keeps no plans), an issue the board does not hold (NOT_ON_BOARD), one its story
  /// does not hold (NOT_IN_STORY), one outside the backlog state (NOT_IN_BACKLOG), one without an estimate
  /// (NO_ESTIMATE), one waiting on an issue not done that neither the draft nor a running plan holds and that stands in
  /// no working state of the workflow (DEPENDENCY_OUTSIDE, settled by taking that issue in or leaving the checked one
  /// out; a blocker in a working state, worked here or by the planner of another computer, is waited for in the plan),
  /// one whose field Plan, its parent's or an open sub-issue's names another plan of any computer, or holds a text that
  /// is no plan's mark (HELD_BY_PLAN), and one whose story, or which as an issue of no story, another running plan of
  /// this planner holds, by its run or by its scope before its runs are ordered, until that plan ends (STORY_HELD),
  /// and, last, where the work rules ask for an analysis and the draft holds a story, a draft whose analysis is not
  /// accepted (ANALYSIS_NOT_ACCEPTED, once, on the draft's first issue, naming the analysis, settled in the analysis by
  /// its acceptance and not in the draft), or for which none could be made (ANALYSIS_NOT_MADE, once, on the draft's
  /// first issue, with the reason where one is kept), each with what it names and how the person settles it.
  /// `draftAnalysis` names the draft's analysis. Where the work rules ask for one, the draft holds a story and none
  /// stands, the person's read tries once more to make it, starting nothing; a task's read makes none and answers the
  /// check as it stands. Its agents set the plan's order as revisions of the draft by the planner: a move of an issue
  /// to a place in the order, and a blocker between two of its issues, which the draft keeps and its plan is placed by;
  /// the board is not written. Each such revision is one DRAFT_CHANGED event of the planner's whose reason names the
  /// agent. A story whose other issue a task of no plan, or of an ended plan, works is held by none: its issue starts
  /// in the plan beside that work. It also answers the plan a release now would start, placed as a running plan is,
  /// each open issue counted as ready to start: an open check stops no placement, and placing it writes nothing, no
  /// event, no mark on the board and no order; a read writes nothing on the board. A draft is the person's choice in
  /// the making: nothing of it runs, and it is not to be acted on, by a task least of all, until the person releases
  /// it. Answers NoPlan (404) for a plan the project does not hold, one that is no draft, and a deleted draft. Without
  /// the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the installation
  /// cannot be read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers
  /// NoPlan (404).
  Future<PlanDraft> getDraft(String project, String plan, {bool? placements}) => _caller.json(
    'getDraft',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'draft'], {'placements': placements}),
    PlanDraft.fromJson,
  );

  /// Sets the issues of the draft the path names as the person chose them, each with its story or none, in the person's
  /// order, and the work mode chosen for each story and issue of no story, which its release orders it in. `seen` names
  /// the draft's revision the person saw; another revision is refused as PlanChanged (409), judged before the modes.
  /// The change is one DRAFT_CHANGED event of the person's, which sets the draft's bounds anew from the work rules and
  /// keeps a choice only for a run its issues still name; a run the request names no mode for takes the plan's default,
  /// which follows the work rules. Nothing runs and nothing is written on the board. Answers the draft with its open
  /// checks and its plan placed, as getDraft does. The blockers the analysis's agents set between the draft's issues
  /// stay where both issues stay in it. Where the work rules name a working state whose rule asks for an analysis or an
  /// estimate, the draft's stories are analyzed whole: the change makes an analysis of them in the analysis module,
  /// starting nothing, whose chat is the draft's `plan-<plan id>` and whose agents set the plan's order themselves,
  /// keeping the draft's modes; the person starts it from the analysis's page. A change of the draft's stories ends the
  /// analysis it had, its agents stopped, and makes a new one over the new stories, also after the old one was
  /// accepted; a draft of issues of no story alone has no analysis. An analysis that could not be made refuses nothing:
  /// the draft stands with the open check ANALYSIS_NOT_MADE, and the person's next read of it and its release try
  /// again. A draft whose id gives no chat name Porelo takes is refused as InvalidSettings (400), writing nothing. An
  /// issue named twice, an id of no form, or more than 500 issues, and a mode for a run the issues do not name, named
  /// twice, or one its work rule does not offer are refused as InvalidSettings (400). Answers NoPlan (404) for a plan
  /// the project does not hold, one that is no draft, and a deleted draft; a new draft is made by createDraft. Without
  /// the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be
  /// read InstallationUnreadable (503), before its request is read. The mock mode keeps no draft and answers NoPlan
  /// (404).
  Future<PlanDraft> putDraft(String project, String plan, PlanDraftRequest request) => _caller.json(
    'putDraft',
    'PUT',
    PlannerCaller.target(['projects', project, 'plans', plan, 'draft']),
    PlanDraft.fromJson,
    body: request.toJson(),
  );

  /// Deletes the draft the path names, at the revision `seen` names; another revision is refused as PlanChanged (409).
  /// The draft ends as one PLAN_ENDED event of the person's with the reason DRAFT_DELETED before it ever ran; its log
  /// is kept, and no plan path answers it after: getProjectPlans and listPlans leave it out, and every other path
  /// answers NoPlan (404). Nothing is written on the board. Answers NoPlan (404) for a plan the project does not hold,
  /// one that is no draft, and a draft already deleted. Without the Matrix homeserver it answers PlansNeedHomeserver
  /// (403) to the person, and while the installation cannot be read InstallationUnreadable (503), before its request is
  /// read. The mock mode keeps no draft and answers NoPlan (404).
  Future<void> deleteDraft(String project, String plan, {required int seen}) => _caller.nothing(
    'deleteDraft',
    'DELETE',
    PlannerCaller.target(['projects', project, 'plans', plan, 'draft'], {'seen': seen}),
  );

  /// Ends the plan the path names while it runs, as the person decides: the plan's state becomes ENDED with the reason
  /// that the person ended it. Tasks that run go on; groups not started stay not started and join a later plan only by
  /// the person. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409).
  /// Answers the plan as it then stands. Answers NoPlan (404) for a plan the project does not hold or one that no
  /// longer runs; the project's other plans stay as they are. Without the Matrix homeserver it answers
  /// PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503),
  /// before its request is read; the mock mode answers as it always did.
  Future<Plan> endPlan(String project, String plan, PlanEndRequest request) => _caller.json(
    'endPlan',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'end']),
    Plan.fromJson,
    body: request.toJson(),
  );

  /// Answers the events of the plan the path names from a revision on, in revision order: each change of the plan with
  /// its time, maker, reason with code and text, the rule or right where one applies, its subject and what changed. A
  /// page holds whole events, at least one, its JSON under 60,000 characters; `next` is the revision to pass as `since`
  /// for the following page, absent on the last page, and pages followed by `next` skip no event. A revision the
  /// planner no longer keeps answers RevisionGone (410) with the oldest kept revision in `parameters.oldest`, never an
  /// empty page; so does a later page whose `since` was dropped after the page before it. An item of the plan's scope
  /// moved by a save of the planner while the plan runs is an event ISSUE_MOVED with its story, `from` and `to`, made
  /// by the person (reason MOVED), by a task named by its role and its offer (MOVED), or, for a run's own save, by the
  /// planner as one event of the save (SAVED). A save by the person or a task is named in `save` by its id and in
  /// `number` by its place among the project's ended saves; its moves are read from the kept saves in the order they
  /// ended and written once each, also when the planner stops right after the save. A story's move that follows from
  /// such a save names its `save` alone. A move a read of the tracker finds that no save of the planner made is made by
  /// OUTSIDE (MOVED_OUTSIDE), as is a move whose save is kept no more. A task whose offer the planner's record does not
  /// hold is named by the label its call was certified under in `task`, without a `role`. A deputy's write on the board
  /// that names no reason code is refused as ReasonMissing (400); answerNeedsYou, changePlanInputs and splitStory take
  /// their reason in words. Events name ids of runs, offers and saves only, nothing bound to an account. A `since` that
  /// is not one whole number from 1 on answers InvalidName (400), and a plan the project does not hold NoPlan (404).
  /// Without the Matrix homeserver it answers PlansNeedHomeserver (403), a task's tool call as well, and while the
  /// installation cannot be read InstallationUnreadable (503), before its request is read; the mock mode answers as it
  /// always did.
  Future<PlanEvents> getPlanEvents(String project, String plan, {required int since}) => _caller.json(
    'getPlanEvents',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'events'], {'since': since}),
    PlanEvents.fromJson,
  );

  /// Changes one input of the plan the path names in place of the person, while it runs: what is left of an issue, a
  /// blocker that counts in this plan alone, the sub-agents of a lane or the WIP limit. It moves no issue, sets no
  /// order, end, usage or scope, and writes nothing on the tracker. The change is one INPUT_CHANGED event with its
  /// maker and reason; the groups are then placed anew. `seen` is refused as PlanChanged only where an input, the scope
  /// or the plan's state changed after it; placements and the events of tasks do not count. A `seen` the plan no longer
  /// keeps the events from is refused so too, one above the plan's revision as InvalidInput. The same call of the same
  /// task, its body the same, counts once: sent again it is judged by nothing anew, and answers the revision of the
  /// first with the placements as they stand now. After a lost answer read the plan's events from the revision in
  /// `seen`, or send the same call again. Sub-agents and the WIP limit go at most as high as the person set them; where
  /// the person set no WIP limit, any may be set. A value the person sets makes the assistant's go. Only a task calls
  /// it: over planner.sock it answers 404 with an empty body, since the person sets inputs with setPlanInputs. The task
  /// needs the right `plan` and has to belong to the plan.
  Future<PlanPlacements> changePlanInputs(String project, String plan, PlanInputChangeRequest request) => _caller.json(
    'changePlanInputs',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'inputs']),
    PlanPlacements.fromJson,
    body: request.toJson(),
  );

  /// Sets the inputs the person chooses of the plan the path names, while it runs: the order of its issues, sub-agents
  /// per lane, the WIP limit, the end, the usage bound in tokens in total and per model, and per story how many issues
  /// and minutes the assistant may add; a member left out stays as it is. `seen` names the plan's revision the person
  /// saw; another revision is refused as PlanChanged (409). An issue of the order the plan does not hold or that is
  /// named twice, or sub-agents above 4 for a lane, are refused as InvalidInput (400), and an end other than the plan's
  /// and more than 168 hours after now as InvalidSettings (400), also for a plan the project does not hold. The change
  /// is one INPUT_CHANGED event of the person's; the groups are then placed anew, each change of a placement or of a
  /// story's forecast ends one PLACED event of the planner's that names the INPUT_CHANGED event's revision in
  /// `movedBy`. Nothing is written on the board: the order is the plan's own, and the board's priorities stay. Answers
  /// the placements the inputs give, at the plan's revision after them. Answers NoPlan (404) for a plan the project
  /// does not hold or one that no longer runs. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to
  /// the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read;
  /// the mock mode answers as it always did.
  Future<PlanPlacements> setPlanInputs(String project, String plan, PlanInputsRequest request) => _caller.json(
    'setPlanInputs',
    'PATCH',
    PlannerCaller.target(['projects', project, 'plans', plan, 'inputs']),
    PlanPlacements.fromJson,
    body: request.toJson(),
  );

  /// Answers an item of the plan's own issue in place of the person. `seen` names the versions getPlanWork gave; an
  /// item that moved since is refused as ItemMoved, and nothing is written. The answer is one event of the plan, with
  /// its maker and reason; it starts nothing by itself, the plan places the issue's work anew. The same answer of the
  /// same caller on the same versions counts once and answers the revision of the first. From a task, RETRY_START,
  /// OFFER_REWORK and RETURN_TO_WORKING are each taken as often for an issue in the plan as the work rules allow
  /// (`deputy.retries`), then the item is the person's alone. LEAVE leaves the item to the person, and it goes on
  /// asking. A plan over a usage bound of its own takes LEAVE alone; every other answer is refused as PlanNotRunning
  /// with the state HELD. A task needs the right `decide` and has to belong to the plan; the person's call is judged
  /// for neither.
  Future<NeedAnswered> answerNeedsYou(String project, String plan, String issue, NeedAnswerRequest request) =>
      _caller.json(
        'answerNeedsYou',
        'POST',
        PlannerCaller.target(['projects', project, 'plans', plan, 'issues', issue, 'needs-you']),
        NeedAnswered.fromJson,
        body: request.toJson(),
      );

  /// Gives the plan the path names, while it runs, the name the person chose. `seen` names the plan's revision the
  /// person saw; another revision is refused as PlanChanged (409), and the person reads the plan again. A name that is
  /// empty, only blanks, longer than 120 code points, or holds a control character, a line or paragraph separator or an
  /// unpaired surrogate is refused as InvalidInput (400). The change is one PLAN_RENAMED event of the person's in the
  /// plan's log, its change naming the new name in `name`; it places nothing anew, writes nothing on the board and
  /// reaches no store or tracker. Answers the plan, without its placements, at its revision after the rename. Answers
  /// NoPlan (404) for a plan the project does not hold or one that no longer runs. Without the Matrix homeserver it
  /// answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable
  /// (503), before its request is read; the mock mode answers as it always did.
  Future<Plan> renamePlan(String project, String plan, PlanRenameRequest request) => _caller.json(
    'renamePlan',
    'PUT',
    PlannerCaller.target(['projects', project, 'plans', plan, 'name']),
    Plan.fromJson,
    body: request.toJson(),
  );

  /// Computes the plan the path names, while it runs, as given inputs would place it, and with `story` as a further
  /// story of the board joined, without saving anything: no event, no revision and no change of the board; the plan
  /// reads the same before and after. The inputs are those setPlanInputs takes, without `seen`, a member left out
  /// standing as it is; setPlanInputs stays the person's, in the window. `seen` names the plan's revision the caller
  /// saw. Answers the revision the preview was computed at, each story's ends and milestones, the critical path as the
  /// groups whose placement is `critical` in the order they end, and each group placed both in the plan and in the
  /// preview whose lane, start or end differs, with where it stands and where it would stand; with `placements=true`
  /// also every placement, as setPlanInputs with the same inputs would answer them. A revision other than `seen` is
  /// refused as PlanChanged (409): read the plan again and preview anew, never retry the same call. A story the board
  /// does not hold, an issue of the order that neither the plan nor the further story holds, one named twice, or
  /// sub-agents above 4 for a lane are refused as InvalidInput (400), a further story's id of no form as InvalidName
  /// (400), a body of another shape, or an end other than the plan's and more than 168 hours after now, as
  /// InvalidSettings (400). Answers NoPlan (404) for a plan the project does not hold or one that no longer runs. The
  /// mock mode answers its fixed plan, nothing moved. Without the Matrix homeserver it answers PlansNeedHomeserver
  /// (403), a task's tool call as well, and while the installation cannot be read InstallationUnreadable (503), before
  /// its request is read; the mock mode answers as it always did.
  Future<PlanPreview> previewPlan(String project, String plan, PlanPreviewRequest request, {bool? placements}) =>
      _caller.json(
        'previewPlan',
        'POST',
        PlannerCaller.target(['projects', project, 'plans', plan, 'preview'], {'placements': placements}),
        PlanPreview.fromJson,
        body: request.toJson(),
      );

  /// Releases the draft the path names, at the revision `seen` names, with the `end` and `tokens` the person read,
  /// which the plan keeps in place of the work rules' values, while none of its checks is open: one PLAN_STARTED event
  /// of the person's with the reason RELEASED starts it as a running plan of its own beside the project's other plans,
  /// under its own id, with exactly the draft's issues and its name; with `deputy` true, one DEPUTY_SWITCHED_ON event
  /// of the person's right after it, in the same write, switches its deputy on, which starts by itself once it can, and
  /// the plan does not wait for it; it never joins another plan, nor does a later run of its stories join one. Then
  /// each story of it is ordered into it by itself, toward the state its backlog leads to, in the mode the draft chose
  /// for it, else in the mode UNATTENDED where its work rule offers it, else in the rule's first mode, with the story's
  /// chosen issues alone; each order is one event RUN_ORDERED of the plan written with its run, and its offers start as
  /// every offer does, an attended one when the person presses it. An issue whose open blockers all go into one task of
  /// its own story and repository goes into that task too, whose `issues` are in the order of their blockers and whose
  /// `prompt` says which comes after which. Any other issue of the plan that only a blocker or a wait not done holds
  /// back refuses nothing: it waits in its story's run, which is made with no offer where all its issues wait, and the
  /// planner offers it there by itself once each blocker stands in review or closed. A story refused at its order is
  /// named in the answer with its refusal, written as one event RUN_ORDERED with the reason ORDER_REFUSED, and the
  /// others run. A story's issue a person works is left out of its order and stays in the plan, and the story's other
  /// issues start; a story a person works whole is refused. An issue of no story is ordered the same way, as a story of
  /// that one issue under the issue's own id, so its order's `run` is the issue; one whose id cannot stand as a
  /// story's, as a local directory's issue id cannot, is held by the plan and named as IssueOfNoStory. After a stop of
  /// the planner between the release and an order, the planner's next opening of the project orders each story the
  /// release left, once. A revision other than `seen` is refused as PlanChanged (409); an end not later than now or
  /// more than 168 hours after now, or tokens outside 1,000,000 to 100,000,000,000, or a mode the draft chose that its
  /// work rule no longer offers, or `deputy` true where the work rules name no role of a deputy, as InvalidSettings
  /// (400) before anything is written, a wrong end also for a plan the project does not hold; a draft with an open
  /// check as DraftNotReady (409) naming each check in `parameters.checks`, and a draft of no issue as DraftEmpty
  /// (409); none of them changes anything, but that the release may have made the draft's missing analysis. A draft
  /// whose only open check is ANALYSIS_NOT_ACCEPTED is refused as DraftAnalysisNotAccepted (409) naming the analysis in
  /// `parameters.analysis`, and that one check in `parameters.checks` as DraftNotReady names its checks; with other
  /// checks open it is DraftNotReady naming that check among them. Where the work rules ask for an analysis, the draft
  /// holds a story and none stands, the release first tries once more to make it; the one made has then to be accepted,
  /// and where none could be made, the check is ANALYSIS_NOT_MADE with the reason, refused the same way as
  /// ANALYSIS_NOT_ACCEPTED, the detail saying why. The blockers the draft's analysis set between its issues are written
  /// to the board, each issue's blockers on the board and the draft's together, after the marks and before the plan
  /// starts; a refused write is refused as a mark is and releases nothing. A release refused at that write, also
  /// part-way, or after it takes the blockers it added off each issue again, beside clearing its marks: each issue's
  /// blockers stand as before, and one the person added meanwhile stays, unless the release added the same one, which
  /// is taken off. Where it is not known yet what a write became, they are taken off once that is settled, also after a
  /// restart of the planner. STORY_HELD is judged once more where the plan's start is recorded, so of two releases over
  /// one story only the first starts; the other is refused as DraftNotReady and any mark it wrote is cleared again. A
  /// story's order refused because another running plan holds it is named with PlanRunning, its `story` and that
  /// `plan`. Before the PLAN_STARTED event, the draft's mark `<host id>/<plan id>` is written in the text field Plan of
  /// each of its issues that lacks it, checked against the board the draft was judged on; the plan starts only once
  /// every one of its issues holds it, so no other planner drafts or starts them, and the plan starts only an issue
  /// whose field still names it. A mark that cannot be written leaves the draft a draft, and any mark it wrote is
  /// cleared again: DraftNotReady (409) naming each check when an issue changed on the tracker since that read in a way
  /// that opens a check, such as another planner's mark set first, which is HELD_BY_PLAN naming that plan; ItemChanged
  /// (409) when an issue changed on the tracker since that read and no check is open; MoveNotAllowed (422) naming the
  /// issue when its field names another plan or holds another text, or naming the field Plan when the project's board
  /// has none, or the project is kept in a local directory, which keeps no such field; PartlySaved (502) when a part of
  /// the marks stands and the rest may stand or is held for the owner account; Busy (503) when the project stayed busy;
  /// Unreachable (504) when the tracker did not answer. Read the draft again and release anew. A release refused after
  /// its marks were written still tells the project's windows of the board it changed. Answers NoPlan (404) for a plan
  /// the project does not hold, one that is no draft, and a deleted draft. While the Matrix homeserver is being removed
  /// from this computer, as Porelo answers it when asked for this release, it answers HomeserverBeingRemoved (409): the
  /// draft stays a draft, no issue is marked and no order is made. Without the homeserver it answers
  /// PlansNeedHomeserver (403) to the person, and while the installation cannot be read InstallationUnreadable (503),
  /// changing nothing. The mock mode keeps no draft and answers NoPlan (404).
  Future<PlanReleased> releasePlan(String project, String plan, PlanReleaseRequest request) => _caller.json(
    'releasePlan',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'release']),
    PlanReleased.fromJson,
    body: request.toJson(),
  );

  /// Answers what happened under the plan the path names, running or ended, from a revision on: its events in the
  /// groups a person reads them in, each with its maker, reason and rule, and on the last page the usage and each
  /// story's ends. Without `since` the person's call starts after the revision they marked as read, or at the plan's
  /// start while they marked none, and a task's call at the plan's start. Reading never moves the mark. A page holds
  /// whole entries, at least one where any is left, its JSON under 60,000 characters. A revision the planner no longer
  /// keeps answers RevisionGone (410) with the oldest kept revision in `parameters.oldest`, also without `since` when
  /// the revision it would start at is kept no more. Answers NoPlan (404) for a draft and for a plan the project does
  /// not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person, and while the
  /// installation cannot be read InstallationUnreadable (503), before its request is read.
  Future<PlanReport> getPlanReport(String project, String plan, {int? since}) => _caller.json(
    'getPlanReport',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'report'], {'since': since}),
    PlanReport.fromJson,
  );

  /// Marks the report of the plan the path names, running or ended, as read up to a revision. Each plan has one mark,
  /// which only moves forward: a lower revision answers the mark as it stands, and one above the plan's own is refused
  /// as InvalidInput (400). It is no event, and the plan's revision stays. Answers NoPlan (404) for a draft and for a
  /// plan the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person,
  /// and while the installation cannot be read InstallationUnreadable (503), before its request is read.
  Future<PlanReadMark> markPlanRead(String project, String plan, PlanReadRequest request) => _caller.json(
    'markPlanRead',
    'PUT',
    PlannerCaller.target(['projects', project, 'plans', plan, 'report', 'read']),
    PlanReadMark.fromJson,
    body: request.toJson(),
  );

  /// Splits a story of the plan the path names, while it runs, into new issues. Each is made in the story with its
  /// estimate, stands in the workflow's Backlog state and joins this plan and no other; its tasks draw on the keys the
  /// plan's stock has left. The new issues count against the bound the person set for the story in this plan, in issues
  /// and minutes, by what the tracker took; a split past it, or of a story without a bound, is refused as BoundReached
  /// before anything is made. What createIssue would refuse of one issue, such as a repository the project does not
  /// have or a text that names who asked for it, is that issue's refusal in the answer, and the others stand; priority,
  /// worker and labels are what createIssue gives an issue sent without them. `seen` is judged as changePlanInputs
  /// judges it, and the same call of the same task, its body the same, makes no second issue, is judged by nothing anew
  /// and answers what became of the first. One split of a plan is open at a time: another one is refused as Busy until
  /// it is known of each issue of the first whether it stands. After a lost answer send the same call again. Only a
  /// task calls it: over planner.sock it answers 404 with an empty body. The task needs the right `plan` and has to
  /// belong to the plan.
  Future<PlanSplit> splitStory(String project, String plan, String story, PlanSplitRequest request) => _caller.json(
    'splitStory',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'stories', story, 'split']),
    PlanSplit.fromJson,
    body: request.toJson(),
  );

  /// Reports a task of the plan that stalls or breaks a rule. STALLED and ROUNDS_EXCEEDED have to stand in the plan's
  /// watch at this moment. The task is stopped through Porelo and its issues ask the person with STOPPED_ON_REPORT;
  /// once the plan's stops of the hour are used up, the task works on, and while Porelo has not confirmed the stop or
  /// holds it, the stop is pending or held; its issues ask the person all the same, and the answer is PERSON_ASKED.
  /// `seen` is the task's mark of getPlanWatch; one that moved since is refused as ItemMoved. The same report of the
  /// same caller on the same mark counts once. Only a task calls it: over planner.sock it answers 404 with an empty
  /// body, since the person stops a task in the window. The task needs the right `decide` and has to belong to the
  /// plan.
  Future<TaskReported> reportTask(String project, String plan, String task, TaskReportRequest request) => _caller.json(
    'reportTask',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'tasks', task, 'report']),
    TaskReported.fromJson,
    body: request.toJson(),
  );

  /// Answers the variants the person kept of the plan the path names, ordered by name, each with its inputs, the
  /// estimates and the calibration it was computed with and the ends it gave then. A variant is no plan: nothing of it
  /// runs, is placed or reaches the board. What a variant gives now is previewPlan with its `inputs`. A plan that ended
  /// has none, since they are dropped with it, and answers an empty list. Answers NoPlan (404) for a draft and for a
  /// plan the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person,
  /// and while the installation cannot be read InstallationUnreadable (503), before its request is read.
  Future<PlanVariants> getVariants(String project, String plan, {String? after}) => _caller.json(
    'getVariants',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'variants'], {'after': after}),
    PlanVariants.fromJson,
  );

  /// Keeps inputs of the plan the path names, while it runs, as a variant under the name given, computed as previewPlan
  /// computes them. A plan keeps at most 10 variants, each of at most 64 KiB. The same name and inputs at an unchanged
  /// plan answer the variant as kept; another content under a kept name replaces it. It is no event, and the plan's
  /// revision stays. `seen` names the plan's revision the person saw; another revision is refused as PlanChanged (409).
  /// Inputs are refused as setPlanInputs refuses them, and a name as renamePlan does. An eleventh name is refused as
  /// VariantLimit (409), a variant over 64 KiB as VariantTooLarge (400), each with the limit in `parameters.most`.
  /// Answers NoPlan (404) for a plan that does not run or that the project does not hold. Without the Matrix homeserver
  /// it answers PlansNeedHomeserver (403) to the person, and while the installation cannot be read
  /// InstallationUnreadable (503), before its request is read.
  Future<PlanVariant> putVariant(String project, String plan, PlanVariantRequest request) => _caller.json(
    'putVariant',
    'PUT',
    PlannerCaller.target(['projects', project, 'plans', plan, 'variants']),
    PlanVariant.fromJson,
    body: request.toJson(),
  );

  /// Removes the variant `name` names from the plan the path names, while it runs. It is no event, and the plan's
  /// revision stays. Answers NoVariant (404) for a name the plan does not hold, and NoPlan (404) for a plan that does
  /// not run or that the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to
  /// the person, and while the installation cannot be read InstallationUnreadable (503), before its request is read.
  Future<void> removeVariant(String project, String plan, {required String name}) => _caller.nothing(
    'removeVariant',
    'DELETE',
    PlannerCaller.target(['projects', project, 'plans', plan, 'variants'], {'name': name}),
  );

  /// Makes the inputs of the variant `name` names those of the plan the path names, while it runs, as setPlanInputs
  /// would set them: one INPUT_CHANGED event of the person's, its change naming the variant in `variant`, and the
  /// groups placed anew. An issue the plan no longer holds is left out of the order; one the variant does not name
  /// keeps its place after the named ones. The variant stays. Refused as InvalidInput (400) are a name against the
  /// rules, a variant whose end differs from the plan's and is not after now, since taking it would end the plan, and a
  /// change too large for one event of the plan's log; a variant whose end differs from the plan's and is more than 168
  /// hours after now is refused as InvalidSettings (400). `seen` names the plan's revision the person saw; another
  /// revision is refused as PlanChanged (409). Answers the placements the inputs give, at the plan's revision after
  /// them. Answers NoVariant (404) for a name the plan does not hold, and NoPlan (404) for a plan that does not run or
  /// that the project does not hold. Without the Matrix homeserver it answers PlansNeedHomeserver (403) to the person,
  /// and while the installation cannot be read InstallationUnreadable (503), before its request is read.
  Future<PlanPlacements> takeVariant(String project, String plan, PlanVariantTakeRequest request) => _caller.json(
    'takeVariant',
    'POST',
    PlannerCaller.target(['projects', project, 'plans', plan, 'variants', 'take']),
    PlanPlacements.fromJson,
    body: request.toJson(),
  );

  /// Answers what the watch of the plan the path names sees now: its tasks at work, each with the last sign of its
  /// work, and the findings that passed their bound. It is computed at each call and changes nothing. An ended plan
  /// answers empty lists. Every task of the plan may read it, and no task of another; the person's call is not judged
  /// for that.
  Future<PlanWatch> getPlanWatch(String project, String plan) => _caller.json(
    'getPlanWatch',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'watch']),
    PlanWatch.fromJson,
  );

  /// Answers the running work of the plan the path names: its runs, as getProjectWork gives them, and the items of its
  /// own issues that ask the person, each with the versions an answer sends back and the answers the plan's deputy may
  /// give now. An item asking with START_REFUSED carries the cause in `startRefusal`. An ended plan answers empty
  /// lists. A task needs the right `decide` and has to belong to the plan; the person's call is judged for neither.
  Future<PlanRunningWork> getPlanWork(String project, String plan) => _caller.json(
    'getPlanWork',
    'GET',
    PlannerCaller.target(['projects', project, 'plans', plan, 'work']),
    PlanRunningWork.fromJson,
  );

  /// Answers a question in the planner's own small language over views the planner computes from the board alone -
  /// issues, stories, blockers and breaches: `SELECT column, ... FROM view [WHERE condition] [ORDER BY column
  /// [ASC|DESC], ...]`. `SHOW VIEWS` and `SHOW COLUMNS FROM view` list the views and the columns with their types.
  /// Conditions take `=`, `<>`, `!=`, `<`, `<=`, `>`, `>=`, `[NOT] IN (...)`, `[NOT] BETWEEN a AND b`, `IS [NOT] NULL`
  /// and `[NOT] LIKE 'x%'` or `'%x'`, joined by `AND`, `OR`, `NOT` and parentheses; a comparison with a missing value
  /// is unknown and keeps the row out. There is no join, subquery, function, grouping, limit or write. The text is read
  /// at most 4000 characters; a refusal names the position and what was expected there. Rows come as arrays in the
  /// order of `columns`. A page ends at the last whole row under 60,000 JSON characters including its envelope, one row
  /// larger than that alone; follow `next` by sending the same `text` with it as `after` until it is null. A cursor is
  /// tied to the board's revision and is answered PageChanged once it moved. A view of queryPlans is refused
  /// UnknownView. A body that is no JSON object of a non-empty `text` and at most an `after`, or holds another member,
  /// is refused InvalidSettings. While the planner reads the board whole and holds none to answer from, it answers
  /// BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<QueryAnswer> queryTracker(String project, QueryRequest request) => _caller.json(
    'queryTracker',
    'POST',
    PlannerCaller.target(['projects', project, 'query']),
    QueryAnswer.fromJson,
    body: request.toJson(),
  );

  /// Answers a question in the language of queryTracker, with the same limits, pages and refusals, over views the
  /// planner computes from its plans, its runs and the board: runs, runIssues, offers, plan, placements, planEvents and
  /// durations. `SHOW VIEWS` lists these views alone, and a view of queryTracker is refused UnknownView. A cursor is
  /// tied to the board's revision and the work record's generation and is answered PageChanged once either moved. The
  /// views show the caller what the caller may see, decided before the text runs. The view durations reads the minutes
  /// the board's finished issues hold in their Minutes field, never Porelo's records, so it answers also once the
  /// computer that ran the tasks is gone; it answers no rows in the mock mode. While the planner reads the board whole
  /// and holds none to answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header:
  /// ask again after those seconds.
  Future<PlanQueryAnswer> queryPlans(String project, QueryRequest request) => _caller.json(
    'queryPlans',
    'POST',
    PlannerCaller.target(['projects', project, 'query', 'plans']),
    PlanQueryAnswer.fromJson,
    body: request.toJson(),
  );

  /// Reads the project at once instead of waiting for the next poll. For a project kept in a local directory, the
  /// directory is read and a new revision reaches every stream of the project before this call answers. For a project a
  /// tracker keeps through an adapter, it answers at once, before its first board too, and the read's board follows on
  /// the stream, with `load` events while the read runs and a failed `load` when it fails; the warnings of its
  /// repositories' labels follow once the labels are read.
  Future<Refreshed> refreshProject(String project) => _caller.json(
    'refreshProject',
    'POST',
    PlannerCaller.target(['projects', project, 'refresh']),
    Refreshed.fromJson,
  );

  /// Every save the project's outbox keeps refused or held for the person, the groups written to this project's
  /// repository and branch first, in the order they were taken, then those kept from another source; empty when nothing
  /// is held, and on a store whose saves go through no outbox. An agent's save refused is not among them: `GET
  /// /projects/{project}/saves/{save}` tells its caller. A group stays here until it is resent and written whole, or
  /// dropped. A window's group also leaves on its own, dropped by the planner as it tells a board read after the
  /// group's newest try, when every change its commands not yet written make is a state, worker, priority, size or
  /// estimate that board already holds, or an issue's state the issue has passed in the workflow's order after it
  /// changed since the group was judged, so a move back the person saved is never taken as passed; a group folded into
  /// a line leaves only with every group of its line. A group its maker settles, one kept from another source, and one
  /// with a comment, a reason, a new item, a text or any other change still open never leave on their own. The lines
  /// are told against the board the planner holds, as the changes stream's frames are, and the stream tells each change
  /// of the list as event `saves`. Before the planner holds a board of the project, the read answers BoardLoading (503)
  /// and starts no read of the board.
  Future<HeldSaveList> listHeldSaves(String project) =>
      _caller.json('listHeldSaves', 'GET', PlannerCaller.target(['projects', project, 'saves']), HeldSaveList.fromJson);

  /// Answers a save's state by the save id a queued move's answer named, or by the `requestKey` its caller gave it; an
  /// id wins over a key of the same form: QUEUED while it waits in the project's queue, SAVING while it is being
  /// written or a part of it is written and the rest waits for the tracker, SAVED with the revision it left once it is
  /// written whole, or HELD with the reason once it was refused or held. With HELD, `ending` says what comes next.
  /// After REFUSED nothing of what was refused was written, and of an agent's save no person is asked: its caller reads
  /// the board, corrects the save and sends what is missing anew, with a new `requestKey`. UNKNOWN may have been
  /// written and HELD waits for a person: its caller sends neither again. HELD without `ending` is a save stopped on
  /// its call that stands or may stand in part: its caller reads the board first. It is how an agent, which cannot
  /// follow the changes stream, learns how its queued moves ended. A written save is kept to be read, the newest 1000
  /// of the project. For a save it does not hold the answer says which it is: NeverTaken (404), it surely never came
  /// and may be sent; NoLongerKept (410), it was taken and has left; SaveNotTold (404), the planner cannot tell which.
  /// After the last two the board is read before anything is sent again.
  Future<SaveState> getSave(String project, String save) =>
      _caller.json('getSave', 'GET', PlannerCaller.target(['projects', project, 'saves', save]), SaveState.fromJson);

  /// Removes a group of `GET /projects/{project}/saves` from the outbox, one its maker settles and one kept from
  /// another source among them, writing nothing to the store; what its commands wrote before they were held stays
  /// written. The planner's log names the group's id and its commands' targets. Beside this call only the planner
  /// itself removes a held group, a window's whose every change the board already holds, as `GET
  /// /projects/{project}/saves` says; a save it removed so is answered as NoSuchSave. A group that is not refused or
  /// held, because it runs or another window resent it, is refused as SaveNotHeld. Of a line of folded saves, every
  /// group of the line is dropped.
  Future<void> dropSave(String project, String save) =>
      _caller.nothing('dropSave', 'DELETE', PlannerCaller.target(['projects', project, 'saves', save]));

  /// Sends a group of `GET /projects/{project}/saves` that is `resendable` again; a text refused as not savable for its
  /// own words is refused again as `NotSavable` and stays held to be dropped. A window's save turns back to queued and
  /// runs again, judged on the versions it was judged on when first sent, never on the board as it stands now; its
  /// commands already written are not written again. It is answered as a move: the revision once the group is written,
  /// and the group then leaves `GET /projects/{project}/saves`; refused again, it stays there with the new reason, and
  /// the refusal is answered. While a save in flight writes one of the group's items, the resend waits until that save
  /// ends and then sends the group; when that save still flies after the wait, the group stays held and the resend is
  /// answered as Busy. Takes no body. A group that is not refused or held, because it runs or another window resent it,
  /// is refused as SaveNotHeld; a group its maker settles (`settledByMaker`) as SaveSettledByMaker; a group kept from
  /// another repository or branch as SaveFromElsewhere, naming that source, since it was never judged against this one.
  /// Of a line of folded saves, named by any of its `saves`, the newest group is sent, once; once it is written, the
  /// others of the line are dropped, since they would write the same. A save the planner dropped on its own because the
  /// board already holds what it would write is answered as NoSuchSave; a resend that takes the group first is left to
  /// run, and the planner does not drop it beside it. A held state change with `movesBack` would set its issue back to
  /// an earlier state.
  Future<EditSaved> resendSave(String project, String save) => _caller.json(
    'resendSave',
    'POST',
    PlannerCaller.target(['projects', project, 'saves', save, 'resend']),
    EditSaved.fromJson,
  );

  /// Answers the stories and issues of the board the planner holds whose title or text holds every word given, matched
  /// without regard to case as a whole word, each with its id, kind, title, state and where the words were found:
  /// `title`, or the name of the text part as setIssueText names it, or `text` for a story's text and a text whose
  /// parts cannot be told apart. Stories come first, then issues, each in the board's order; at most 200 are answered
  /// per page and more says whether next is non-null. Follow next until null with the same words to reach every match.
  /// Pages contain at most 60,000 JSON characters including their envelope, except an indivisible larger match, which
  /// is answered alone. Nothing is read from the store anew. While the planner reads the board whole and holds none to
  /// answer from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after
  /// those seconds.
  Future<SearchAnswer> searchItems(String project, {int? limit, String? after, required List<String> words}) =>
      _caller.json(
        'searchItems',
        'GET',
        PlannerCaller.target(['projects', project, 'search'], {'limit': limit, 'after': after, 'words': words}),
        SearchAnswer.fromJson,
      );

  /// Moves many issues and stories to their states in one call, by the rules saveMoves keeps: a story enters a working
  /// state only by its work, and is otherwise moved only to close it, through a waiting state's box (a State's `box`)
  /// from a state before it in the workflow, carrying its issues standing there, or to reopen it into the workflow's
  /// first state, unless no issue is left to it (none, or only issues closed as not planned): such a story moves to any
  /// open state before the pre-analysis, written as its own state, carrying none. It is moved into the pre-analysis by
  /// startAssistant alone, and to no state after it before it has an issue (MoveNotAllowed); a workflow without a
  /// pre-analysis moves it to any open state before the first measured one. A story closed as not planned closes its
  /// open issues with it; a reopened story moves none of its issues. The completed state, the workflow's first closed
  /// one, is the person's to set, in the window: a move of an issue or a story into it is refused (MoveNotAllowed). A
  /// task's move that names a closed state or a state behind a reading state (one later in the workflow's order than
  /// the first reading state, the state of a work rule whose role reads), as its destination or a state it passes, and
  /// any it sends while the project's work rules are not read, are each refused as that item's PersonOnly (403) before
  /// it is judged, wherever the item stands; the batch's other moves go on. The person's assistant alone may name an
  /// open state behind a reading state and a closed state after the first, as the head of this contract says. The
  /// planner previews the batch on the board as it stands and judges it by the rules at once, nothing waiting for the
  /// tracker: it answers each move the rules refuse with its refusal, and queues the rest as one save, which is written
  /// later in the order the project's saves were taken, as saveMoves' saves are; a move of an issue a task works on is
  /// queued like any other and stops no task: once it is written, the run asks the person about that issue. The moves
  /// are queued, not saved: the answer names every issue sent once, in the order sent: QUEUED when its move is queued,
  /// UNCHANGED when it stood there already, or REFUSED with the refusal as the call alone would have answered it;
  /// `save` names the queued save, and is absent when nothing was queued. getSave with that save id tells whether the
  /// moves were saved, with the revision, or held, and why. A queued save is judged on the board the preview read; a
  /// change by anyone else since at the parts a move writes or its rule read refuses that item alone when the save is
  /// written, and each move not saved then stays in `GET /projects/{project}/saves` with its own reason. An agent's and
  /// a window's save of the same item are written in the order taken. The JSON body is at most 65536 bytes. The changes
  /// stream announces the board when the save is queued, starts and ends.
  Future<MovesQueued> moveIssues(String project, StateMoves request) => _caller.json(
    'moveIssues',
    'POST',
    PlannerCaller.target(['projects', project, 'states']),
    MovesQueued.fromJson,
    body: request.toJson(),
  );

  /// Answers a page of the project's stories with all their issues, without descriptions. State and priority select the
  /// story's own fields; repository selects a story when any of its issues is of that repository. Values within a
  /// filter are alternatives; different filters must all match. Follow next until null, keeping the same filters. Each
  /// page is read from the board current then: a cursor stays valid when the board's revision moved between pages, so a
  /// story that moved meanwhile may be skipped or answered twice. The window takes its board from the changes stream
  /// and pages nothing here. The revision identifies store content. Pages contain at most 60,000 JSON characters
  /// including their envelope, except an indivisible item larger than that bound, which is answered alone. While the
  /// planner reads the board whole and holds none to answer from, it answers BoardLoading (503) with the read's
  /// progress and a Retry-After header: ask again after those seconds.
  Future<StoryList> listStories(
    String project, {
    int? limit,
    String? after,
    List<String>? state,
    List<String>? repository,
    List<String>? priority,
  }) => _caller.json(
    'listStories',
    'GET',
    PlannerCaller.target(
      ['projects', project, 'stories'],
      {'limit': limit, 'after': after, 'state': state, 'repository': repository, 'priority': priority},
    ),
    StoryList.fromJson,
  );

  /// Makes a story in the project's own repository in one of two ways, told apart by the body's members. A StoryRequest
  /// saves an idea a person, or an agent acting for them, wrote: one story in the workflow's first state and an issue
  /// in that state in each repository the idea names, or the story alone when it names none, in one save; it changes no
  /// item that stands, so its `seen` may be empty and is not checked. The idea is checked against the idea format
  /// before anything is saved, and a malformed idea makes nothing (IdeaRefused). A save that stops after a part of it
  /// stands answers PartlySaved, naming the repositories that hold their part. A StoryFromIssuesRequest makes a story
  /// over issues that stand on the board: each must be an open issue of the workflow and no sub-issue of another issue,
  /// and is refused otherwise, each refused id named in the IdeaRefused answer; a story priority below the highest
  /// priority of those open issues is refused the same way, as a fault on `story.priority` naming the issue. An issue
  /// another story holds leaves that story in the same save, as setStoryIssues moves it, and the story it leaves stays,
  /// if need be without issues, while an issue another story holds only under Also needs in its body is refused, since
  /// this call never changes that body; work at the issue refuses nothing, as setStoryIssues says. The issues become
  /// the story's issues in the order named and keep their own fields, and the story's state follows theirs. Every issue
  /// named is a target: it is checked against the version `seen` holds for it, read again from the tracker where the
  /// store keeps one, before anything is written; an issue changed since is ItemChanged, one without a version
  /// BasisIncomplete, and one hung under another parent there is IssueInStory, with nothing made. The story's body ends
  /// in a hidden HTML comment marking the request, a digest of its title, gain, test and the issues named. A save that
  /// stops after the story was made answers PartlySaved; after reading the board again, the same story and issues sent
  /// with the versions the new board shows, the story the earlier attempt made among them, finish it: the story
  /// carrying that request's mark, made by the same person within a day and holding no issue but those named, is taken,
  /// never made twice, an issue it already holds is not linked again, and it keeps the priority it holds. A story a
  /// person made, or one another request made, is never taken. A store that makes no story from issues that stand
  /// answers NotOffered before the body is checked. The JSON body is at most 1056672 bytes. The changes stream
  /// announces the new board as it does after any save.
  Future<StoryAdded> createStory(String project, CreateStoryRequest request) => _caller.json(
    'createStory',
    'POST',
    PlannerCaller.target(['projects', project, 'stories']),
    StoryAdded.fromJson,
    body: request.toJson(),
  );

  /// Answers the project's stories currently closed as completed, ordered by closedAt ascending and then id. The after
  /// day is excluded in UTC: only close times on or after the next day's midnight are included. A reopened story or one
  /// closed as not planned is excluded, even if it was completed before. The selection uses one snapshot of the store's
  /// last refresh; refreshProject reads it anew. Archived GitHub stories are included, although the ordinary board
  /// hides them. Local directory and Git stores expose no close times and answer NotOffered, even for an empty board.
  /// Any store whose completed stories have unknown close times also answers NotOffered instead of an incomplete list.
  /// A link is null when the store knows none.
  Future<List<FinishedStory>> listFinishedStories(String project, {required String after}) => _caller.json(
    'listFinishedStories',
    'GET',
    PlannerCaller.target(['projects', project, 'stories', 'finished'], {'after': after}),
    Members.listOf(FinishedStory.fromJson),
  );

  /// Answers one story with its issues and its description. An id two stories share answers NoSuchStory, since no one
  /// story is meant. The id of an issue answers NoSuchStory, whatever works it; `getStoryWork` answers a run of an
  /// issue of no story, and `getIssue` the issue. While the planner reads the board whole and holds none to answer
  /// from, it answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those
  /// seconds.
  Future<StoryReply> getStory(String project, String story) => _caller.json(
    'getStory',
    'GET',
    PlannerCaller.target(['projects', project, 'stories', story]),
    StoryReply.fromJson,
  );

  /// Answers exactly the issues of one story. While the planner reads the board whole and holds none to answer from, it
  /// answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<IssueList> listStoryIssues(String project, String story) => _caller.json(
    'listStoryIssues',
    'GET',
    PlannerCaller.target(['projects', project, 'stories', story, 'issues']),
    IssueList.fromJson,
  );

  /// Writes the story's whole issue list, in its order, checked against the versions `seen` holds for the story and for
  /// every issue hung in or taken out, whose parent changes: an issue taken out is no longer the story's, an issue hung
  /// in becomes the story's, and the order is the one sent. Each issue is named once and is one of the board's; an
  /// issue that is a sub-issue of another issue is refused (EditNotAllowed). An issue hung in that another story holds
  /// moves: it leaves that story's list and joins this one in the same save, all or none, both stories checked against
  /// the versions `seen` holds for them; on GitHub the sub-issue moves from one parent to the other, and the story it
  /// leaves stays, if need be without issues. An issue another story holds only under Also needs in its body is
  /// refused, since this call never changes that body. A list is refused (EditNotAllowed) for a story the board shows
  /// only in part, since a list written whole would drop the issue not shown, and a list that hangs in or takes out an
  /// issue a warning holds back; one kept in the list may be reordered. Work at an issue refuses nothing: it may be
  /// taken out or hung into another story all the same. On GitHub an issue becomes the story's sub-issue, and one the
  /// story's body names under Also needs keeps its place after the sub-issues and is not taken out by this call. An
  /// issue hung in that has a higher priority than the story's raises the story to it in the same save, while the issue
  /// is open and before review; a story the planner cannot set refuses the call (MoveNotAllowed). A list equal to the
  /// story's saves nothing and answers the current revision. The JSON body is at most 1056672 bytes. The changes stream
  /// announces the new board as it does after any save.
  Future<EditSaved> setStoryIssues(String project, String story, StoryIssuesRequest request) => _caller.json(
    'setStoryIssues',
    'PUT',
    PlannerCaller.target(['projects', project, 'stories', story, 'issues']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Writes the story's priority into its head, checked against the version `seen` holds for the story, saved as a move
  /// is saved, under the person's own account. A priority equal to the story's is saved as nothing and answers the
  /// current revision. The priority may change while a task of the story's work is started. A story never stands below
  /// its open issues (those not closed and not in review or later, with the issues under them): a priority below the
  /// highest of their priorities is refused (MoveNotAllowed, naming the issue), and one above it is saved.
  Future<PrioritySaved> setPriority(String project, String story, PriorityRequest request) => _caller.json(
    'setPriority',
    'PUT',
    PlannerCaller.target(['projects', project, 'stories', story, 'priority']),
    PrioritySaved.fromJson,
    body: request.toJson(),
  );

  /// Computes a proposal from one board and its sound work rule. The first mode and ordered model entry are the
  /// defaults. Only open issues and open sub-issues in their parent's repository participate. A sub-issue is built by
  /// the task that builds its issue; reading belongs to the later run. For a state whose rule's `result` is ANALYSIS or
  /// ESTIMATE it names in `analysis` the agents, hours and tokens per issue of the analysis a Start would make, and
  /// makes none. Starts nothing and changes neither state nor revision. The JSON body is at most 65536 bytes. An
  /// unknown target state is InvalidSettings.
  Future<StoryWorkProposal> proposeStoryWork(String project, String story, StoryWorkProposalRequest request) =>
      _caller.json(
        'proposeStoryWork',
        'POST',
        PlannerCaller.target(['projects', project, 'stories', story, 'proposal']),
        StoryWorkProposal.fromJson,
        body: request.toJson(),
      );

  /// Writes the story's title and its parts, the first paragraph saying what it covers, What must be true, What a user
  /// gains, The test, Plan, Acceptance, Open questions and To be checked, and the sections under a heading of the
  /// person's own, every other byte of its text as it was. A member left out stays as it is; null removes the part with
  /// its lead or heading, and the title, what the story covers and What must be true are never removed. What the story
  /// covers stands first and What must be true of one paragraph after it, before What a user gains and The test; What
  /// must be true of several paragraphs stands as the section What must be true above every other section, after The
  /// test, and the form not written is taken out. The member sections names each section of the person's own by its
  /// heading: a text replaces it, null removes it with its heading, and a heading the story lacks is added after its
  /// last line, in the order named. An optional as renames an existing section's heading in place; its new heading must
  /// not already stand in the body, conflict with another entry or be a part's heading, Also needs or Attachments. Also
  /// needs (the story's issues, set through its issues), Attachments (changed through attachFile and removeAttachment),
  /// the other headings of a part and the fields are not written by this call; a member naming them, or a section whose
  /// heading is one of a part's, is refused (EditNotAllowed), and a body naming nothing is refused. A heading that
  /// stands twice in the story is refused when a section names it, with its lines, and nothing is written. The member
  /// labels sets the item's topic labels (TopicLabels, the seven topics and the platforms windows and macos): a label
  /// outside them that the item carries stays, and a name outside them is refused (LabelNotAllowed) before anything is
  /// written. On GitHub the item is read back after the write, since GitHub drops labels without an error for an
  /// account that may not set them; labels it carries other than every label sent - the topic labels asked and those of
  /// the person's own it carried - are refused (LabelsNotKept, naming the repository and the item), never answered as
  /// saved, while what else the edit wrote stands and the changes stream announces it. GitHub matches a label's name in
  /// any case, so a label it carries as Tests is the topic label tests: it counts as carried, is taken off when left
  /// out, and is never sent beside tests. A topic label the repository lacks is created by GitHub for the write in its
  /// own grey without a description and stays so: the next Refresh shows it as differing in the repository's warning,
  /// whose Labels correction sets it right. A text and labels equal to the item's save nothing and answer the current
  /// revision. The edit is checked against the version `seen` holds for the item, and on GitHub the item is read again
  /// right before the write and the edit refused (ItemChanged, naming the item) when a person changed it since; GitHub
  /// takes no condition on an issue's update, so a change made in the one round trip between that read and the write is
  /// overwritten, and stays in GitHub's own history of the item. A part whose text holds a line Markdown reads as a
  /// heading of the first or second level, a lead of another leading part, a blank line in a leading part, a code
  /// block, an HTML comment, a pre or a details block left open, or a text that would grow the body past what the
  /// tracker takes, is refused (EditNotAllowed) before anything is written; so is a body whose sections cannot be told
  /// apart for certain, with the first thing to repair. The JSON body is at most 1056672 bytes. The changes stream
  /// announces the new board as it does after any save.
  Future<EditSaved> setStoryText(String project, String story, StoryTextRequest request) => _caller.json(
    'setStoryText',
    'PUT',
    PlannerCaller.target(['projects', project, 'stories', story, 'text']),
    EditSaved.fromJson,
    body: request.toJson(),
  );

  /// Returns null when no run is recorded; working states never recreate a lost record. The id of an issue of no story
  /// whose run a released plan works answers that run. A story may run in a plan beside its run of no plan or of an
  /// ended plan; it answers the run that runs, with work offered or at work, of two that run the run of no plan, and of
  /// runs none of which runs the newest. While the planner reads the board whole and holds none to answer from, it
  /// answers BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<StoryWorkReply> getStoryWork(String project, String story) => _caller.json(
    'getStoryWork',
    'GET',
    PlannerCaller.target(['projects', project, 'stories', story, 'work']),
    StoryWorkReply.fromJson,
  );

  /// Persists the offers and starts them through Porelo's Start, answering each start in `starts`. Recomputes the
  /// proposal and validates the window's choices against it. Checks the story against the version `seen` holds for it
  /// before recorded active work. Omitted repositories and limits take the proposal's defaults; an omitted comment is
  /// empty. Every repository and assignment must occur exactly once. Immutable proposal fields must match, KEEP retains
  /// the proposed agent and model, CHANGE selects an agent the rule offers for the issues' risk with any model that is
  /// a plain name (the rule's model is only the proposal), and DROP leaves the brief to the main task. The main task's
  /// agent and model are taken the same way. CHANGE and DROP need a nonblank comment. OTHER may only be dropped. No
  /// prompt comes from the body. Expands order placeholders once per task, with repository text delimited by longer
  /// backtick fences. Refuses any brief over 4000 characters or task prompt over 65536 UTF-8 bytes. The JSON body is at
  /// most 65536 bytes. Persists scoped opaque offers before answering, and moves nothing but for a Start that makes an
  /// analysis. While the story's run holds offers not started yet, a Start must name that run in `replaces` and then
  /// replaces those offers; without `replaces` it is refused with the conflict RunChanged, so a replayed Start never
  /// gets a second set of offers to launch. `replaces` naming any other run than the one standing, or a run where none
  /// stands, is refused the same way. A `passOver` answers one issue's reason with a new run in place of the old one:
  /// it names the run, the issue and its reason (NEXT_STEP_UNAVAILABLE, SAVE_REFUSED, STOPPED, FAILED or
  /// STOPPED_ON_REPORT) as the person saw them, and is refused with RunChanged when the run, or that issue's reason,
  /// changed meanwhile, or when another issue of the run needs attention for another reason. BLOCKED is never passed
  /// over, since a blocked task said it cannot go on unless something changes. A `passOver` of any reason is refused
  /// with WorkNotAllowed while the last ended task of an issue the run raised reports commits unpushed, which only that
  /// task can push, and one of FAILED while the failure stopped a reading, which only a reading choice answers. A
  /// halted run takes a Start only with a `passOver` of its SAVE_REFUSED, recorded stopped and replaced in one step. A
  /// Start without `passOver` over a run any of whose issues holds a reason, a stopped run's STOPPED included, is
  /// refused with RunChanged whatever `replaces` names. The run named in `replaces` or `passOver` is checked against
  /// the one standing before anything else about it. Work at work, readings waiting for a choice, and lost working
  /// records refuse work; every added field is optional. An issue the run of another story began before it joined this
  /// one, and goes on with, is left out and named in the proposal's `held`; the story's other issues start, and a start
  /// that names it, or that finds no other issue, is refused with WorkNotAllowed and the same words. A rework rule's
  /// start of issues standing outside the readings that name it, such as in Review, needs `findings`, and without them
  /// is refused with the conflict ReworkNeedsFindings naming the first such issue; `findings` on any other start is
  /// refused as InvalidSettings. The start is first judged as its order judges it, its chosen `repositories` among
  /// them, writing nothing; then the findings are written as the Findings section of each such issue its tasks take,
  /// one write per issue, one bullet a nonblank line, replacing what stood there as a reading's findings do; then the
  /// order is judged again under the run's lock and recorded, and its tasks' orders carry the findings. A write is
  /// refused as a text edit of the issue is: ItemChanged (409), EditNotAllowed or TextDated (422), its store refusing
  /// the save (502) or busy (503). Findings already written stay on their issues when a later write or the order is
  /// then refused; an issue whose state moved between the writes and the order is refused as ItemChanged, as a version
  /// `seen` no longer holds. A Start on a story whose run a running plan holds is refused with the conflict PlanRunning
  /// naming the `story` and the `plan` until that plan ends, unless it names that run in `replaces` or `passOver`: it
  /// neither replaces nor joins the plan's run. An order drops the story's runs of ended plans that hold no task
  /// started, no Start sent and no save in flight. A Start into a working state whose rule's `result` is ANALYSIS or
  /// ESTIMATE starts no task: it makes an analysis of the story, as makeAnalysis does, at the versions `seen` holds,
  /// with the agents, hours and tokens per issue the proposal names or `analysis` chooses, and answers its id in
  /// `analysis`. `comment` stands in the first turn of each of its agents, and analyzeAgain keeps it and the choices.
  /// The Start moves the issues it orders to the working state and keeps for each the state it had. Moves the tracker
  /// refuses undo the Start: the analysis and the run are ended, the issues moved already go back, each unless somebody
  /// moved it since, a move back that fails being tried again on the planner's next poll of the analyses, and the
  /// refusal is answered. The issues wait there, asking nobody themselves, until the person accepts the analysis
  /// (acceptAnalysis), which moves each whose analysis was accepted to the rule's done state, or stops the run
  /// (stopStoryWork), which gives them back. That analysis is refused as makeAnalysis refuses it, and nothing is
  /// recorded: AnalysisNeedsChat (403) without the Matrix homeserver, AnalysisChanged (409) naming each story or issue
  /// that changed in `parameters.reasons`, NoStory (404) for a story the board no longer holds.
  Future<StoryWorkOrder> orderStoryWork(String project, String story, StoryWorkRequest request) => _caller.json(
    'orderStoryWork',
    'POST',
    PlannerCaller.target(['projects', project, 'stories', story, 'work']),
    StoryWorkOrder.fromJson,
    body: request.toJson(),
  );

  /// Has the run save the task's end again that the store refused before it wrote, against the board as it stands now;
  /// once only, however often it is sent. The run notes the new save before it sends it, and once the end is saved, or
  /// refused again under the new save, the save named leaves `GET /projects/{project}/saves`. Refused as SaveOfRun when
  /// the run is halted or keeps no such save. `resavable` names the saves this call takes.
  Future<StoryWorkReply> resaveWork(String project, String story, ResaveRequest request) => _caller.json(
    'resaveWork',
    'POST',
    PlannerCaller.target(['projects', project, 'stories', story, 'work', 'resave']),
    StoryWorkReply.fromJson,
    body: request.toJson(),
  );

  /// Takes an empty body, or one naming the run the person saw in `run`; a run named that is not one of the story's, or
  /// a run named where none stands, is refused with the conflict RunChanged. An empty body stops the run getStoryWork
  /// answers for the story. A body that names `tasks` and `offers` too, as movesOverWork answered them, is refused the
  /// same way when the run has other tasks at work or other offers not yet started by now, so nothing is stopped that
  /// the person was not shown. A body with `move`, the batch the run is stopped for, has that batch judged once more
  /// right before the stop, as saveMoves judges it: a batch saveMoves would refuse is refused here with the same
  /// refusal and nothing is stopped. The stop then leaves the issues of the batch where they stand, for the move,
  /// instead of giving them back. Records cancellation of a run at work, ended with reasons or halted, and voids
  /// unstarted offers, retaining states, counts and findings; every reason then reads STOPPED. The planner stops the
  /// run's tasks itself, by the keys of their offers, before it answers, a voided offer's task included; the follow of
  /// the tasks' records then reports STOPPED or a late ENDED. A task that holds work stays, and its issue asks the
  /// person with Porelo's words (STOP_HELD); a stop Porelo did not answer is said the same way on the offer
  /// (`startRefusal` named StopPending) and asked again by the planner after a pause, also after a restart, without a
  /// second call. A task of another container that carries an offer's key is never stopped. The stop of a run that
  /// waits for its story's analysis ends that analysis, its agents stopped and its key stock ended, and moves each
  /// issue back to the state it had before the Start, unless somebody moved it since or the batch in `move` holds it; a
  /// move back that fails leaves the stop answered and is tried again on the planner's next poll of the analyses.
  /// Repeatable; a repeat asks a task that holds work again.
  Future<StoryWorkReply> stopStoryWork(String project, String story, StopRequest? request) => _caller.json(
    'stopStoryWork',
    'POST',
    PlannerCaller.target(['projects', project, 'stories', story, 'work', 'stop']),
    StoryWorkReply.fromJson,
    body: request?.toJson(),
  );

  /// The planner's own follow of the tasks it started takes these events in its own process, not through this
  /// operation, each event once, read from Porelo's records: STARTED when a task's record stands, ENDED or STOPPED when
  /// it names an end, LANDED when the work left the gate. The planner's own start of an offer takes REFUSED the same
  /// way, once per refusal. A window sends none of them; the operation takes the same events from a client that reports
  /// them from outside. Accepts STARTED, ENDED, STOPPED, LANDED or REFUSED against an offer. Only ENDED carries
  /// Porelo's unmapped ended record. STARTED binds task and container once. REFUSED reports that Porelo refused the
  /// Start of the offered task, taken once per refusal; it carries the refusal and no container, since no task started.
  /// The offer stays offered, and a later Start of it is still possible, which clears the refusal; the issues the
  /// planner moved to their working state for the Start are owed back to the states they came from in the same record
  /// write, and given back after it; the issues of the offer ask the person with START_REFUSED, and the refusal's name,
  /// parameters and words stand in `startRefusal` of each. A rework at the place its issue keeps that is refused as
  /// NotTheTasksPush says the place changed instead, as PLACE_CHANGED. Refused as CallerKeyUsed, as an earlier try of
  /// the Start failed and used the offer's key, the offer ends, since no later Start of it is possible; its issues ask
  /// with NEXT_STEP_UNAVAILABLE, and the person's next Start of them has a new key. The planner judges no name: any
  /// well-shaped one stands as given. REFUSED for an offer that ended, or that already stands refused, is a resend,
  /// answered with what stands and recorded once; for an offer Porelo started it is refused as TaskEventConflict.
  /// LANDED reports once where a build's work landed after its ENDED, when that end named no landing; only then is the
  /// build's reader offered. LANDED for an unknown offer, an offer that did not end done, or one that already landed is
  /// refused as TaskEventConflict, so a resend changes nothing. Unknown, void or foreign offers and contradictory
  /// bindings are refused. Identical reports replay their disposition after restart, without saving or counting twice,
  /// and return only still-valid offers. STOPPED of a task whose end is recorded, its work landed or not, with the
  /// task, container and machine of its binding, answers as that end's resend does: with what stands, or with the
  /// refusal kept for that end's save, and never TaskEventConflict; while that end's save, refused before writing on a
  /// run not halted, waits to be sent again, STOPPED is refused as TaskEventConflict and the resent end saves it. The
  /// report is at most 131072 bytes, its answer at most 65536 UTF-8 bytes. Every save refusal halts the run and voids
  /// unstarted work. A late end after cancellation only clears activity. An ENDED of a task whose rule hands back a
  /// result moves none of its issues, whatever its outcome: a saved result moved them already, and without one they
  /// stay with NEXT_STEP_UNAVAILABLE and one line why.
  Future<TaskEventReply> taskEvent(String project, String task, TaskEventRequest request) => _caller.json(
    'taskEvent',
    'POST',
    PlannerCaller.target(['projects', project, 'tasks', task, 'events']),
    TaskEventReply.fromJson,
    body: request.toJson(),
  );

  /// Keeps the directory the planner reads and writes a local project's stories and issues in, for this project, in the
  /// planner's own state on this computer and never in the project's files, and reopens the project's store on it;
  /// `null` goes back to the default directory. The call is checked in this order: the project's name (InvalidName),
  /// the project is known (NoSuchProject), its tracker is `local` (else NotOffered), then the body and the directory
  /// (ItemsDirectoryRefused, 400). The body is one JSON object of at most 8192 bytes with exactly the members
  /// `directory`, a string or an explicit `null`, and `seen`, an object, and no member twice; it has no target, so its
  /// `seen` is not checked against any version. The directory must be an ItemsDirectory that exists, is a directory, is
  /// reached through no symbolic link, neither itself nor any directory above it, and is the account's alone, and it is
  /// checked again at every read and write; it is never made. A directory refused is answered naming it when it is an
  /// ItemsDirectory, and nothing is kept. Choosing the directory in use again keeps nothing anew, reopens nothing and
  /// answers the tracker as it stands. Otherwise the project's store is opened anew on the directory, which ends the
  /// project's changes streams; a window opens its stream again and is answered the board read from the directory now
  /// kept. A write the old store took before the swap ends first; one based on the old store's board that reaches the
  /// store after it is refused as Busy, as a save that lost to another, and the window reads the board again. A choice
  /// that cannot be written to the planner's state directory is refused as SavesUnavailable, and the project stays as
  /// it was. When the directory kept is taken but the project's reads stay refused, as for a default directory outside
  /// the rule an ItemsDirectory follows, the choice is kept and the call answers ItemsDirectoryRefused with 409.
  Future<Tracker> setItemsDirectory(String project, ItemsDirectoryRequest request) => _caller.json(
    'setItemsDirectory',
    'PUT',
    PlannerCaller.target(['projects', project, 'tracker', 'items']),
    Tracker.fromJson,
    body: request.toJson(),
  );

  /// Answers every run of the project that has a task at work, an issue asking the person, an issue that waits for its
  /// story's analysis or an unattended offer waiting for a key, with its tasks, in one answer: a task is named by the
  /// key its offer was started by, with its story, issues, role, state, since when, the time its end was reported,
  /// where it works and its open threads. A task that ended stays named for as long as an item of `needsYou` names an
  /// issue it worked; a task no run of this planner started is never named. `needsYou` holds each open item that asks
  /// the person, an issue with the reason its work gives or an analysis with how it stands, and each run its `run` id,
  /// its `keysWanted` (the offers the planner starts from the run's stock without a press and has not started yet, so
  /// no offer worked with the person, none whose role starts or stops other tasks and none Porelo refused, and in a
  /// plan one for each issue that waits for a blocker; each started task lowers the number and each rework raises it)
  /// and its `keysLeft` (the certified keys left in the run's stock, absent where Porelo did not say and for a run that
  /// is over). A run of a released plan has no stock of its own while the plan runs: it names its `plan`, and
  /// `planStocks` holds each such plan's one stock, which the runs of all its stories and issues draw from, and the
  /// plan's deputy and assistant too. Beside its keys, a stock names what its release has to name:
  /// `releaseRepositories`, each repository of an offer that waits or of an open issue an agent works, with the tasks
  /// that wait for a key there and the keys left that fit it, and `wholeProject`, whether a task reads every
  /// repository; a run of no plan names them on itself, with `issue` where its Start named that one issue alone.
  /// `stories` holds each story's recorded run as getStoryWork answers it and `issues` the work of each issue that has
  /// any as getIssueWork answers it; a story or issue left out has none. Both are read against the board and are absent
  /// while the planner holds none to read them against: absent is not known yet, an empty list none. `plan` and
  /// `installation` are the running plan and what this computer has of what plans need. Two reads with no change
  /// between them are equal. While the planner reads the board whole and holds none to answer from, it answers
  /// BoardLoading (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<ProjectWorkReply> getProjectWork(String project) => _caller.json(
    'getProjectWork',
    'GET',
    PlannerCaller.target(['projects', project, 'work']),
    ProjectWorkReply.fromJson,
  );

  /// Answers each run with a task at work over the batch: one of a story the batch moves or moves an issue of, and one
  /// whose task works an issue the batch moves or carries along. The window shows them to the person, and after one
  /// confirmation stops each by stopStoryWork, naming what was shown, and then saves the batch by saveMoves. An empty
  /// list asks nothing. It is read from the runs as last written and from the board the window sees, its pending saves
  /// laid on it; a batch previewMoves would refuse is refused the same way.
  Future<MovesOverWork> movesOverWork(String project, MovesPreviewRequest request) => _caller.json(
    'movesOverWork',
    'POST',
    PlannerCaller.target(['projects', project, 'work', 'moves']),
    MovesOverWork.fromJson,
    body: request.toJson(),
  );

  /// Answers the project's sound work rules, one for each working state work is started for, and the faults found
  /// reading them. The board reads none of them: getWorkflow names each state's kind from the workflow alone.
  Future<WorkRules> getWorkRules(String project) => _caller.json(
    'getWorkRules',
    'GET',
    PlannerCaller.target(['projects', project, 'work', 'rules']),
    WorkRules.fromJson,
  );

  /// Answers the project's states, phases, the faults found reading its workflow and board, and where its stories and
  /// issues are kept. While the planner reads the board whole and holds none to answer from, it answers BoardLoading
  /// (503) with the read's progress and a Retry-After header: ask again after those seconds.
  Future<Workflow> getWorkflow(String project) =>
      _caller.json('getWorkflow', 'GET', PlannerCaller.target(['projects', project, 'workflow']), Workflow.fromJson);

  /// Answers on tasks.sock alone the 32 random bytes of this start of the planner, not secret and unsigned, whose
  /// SHA-256 closes a task's signature. Only GET on the raw path /run, without a query, is exempt from the task's
  /// signature there; over planner.sock it answers 404.
  Future<Uint8List> getRun() => _caller.bytes('getRun', 'GET', '/run');
}

/// An analysis as it stands.
final class Analysis {
  const Analysis({
    required this.analysis,
    required this.stories,
    required this.chat,
    required this.revision,
    required this.state,
    this.stoppedBy,
    this.end,
    this.hours,
    required this.bound,
    required this.usage,
    required this.release,
    required this.agents,
    required this.points,
    required this.questions,
    required this.between,
    required this.changes,
    required this.waiting,
    this.standing,
    this.accepting,
    this.movesTo,
    required this.endable,
    required this.changed,
    required this.notAnalyzed,
  });

  factory Analysis.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Analysis(
      analysis: members.required('analysis', Members.text),
      stories: members.required('stories', Members.listOf(Members.text)),
      chat: members.required('chat', Members.text),
      revision: members.required('revision', Members.whole),
      state: members.required('state', Members.text),
      stoppedBy: members.optional('stoppedBy', Members.text),
      end: members.optional('end', Members.text),
      hours: members.optional('hours', Members.whole),
      bound: members.required('bound', Members.whole),
      usage: members.required('usage', Members.whole),
      release: members.required('release', AnalysisRelease.fromJson),
      agents: members.required('agents', Members.listOf(AnalysisAgent.fromJson)),
      points: members.required('points', Members.listOf(AnalysisPoint.fromJson)),
      questions: members.required('questions', Members.listOf(AnalysisQuestion.fromJson)),
      between: members.required('between', Members.listOf(AnalysisBetween.fromJson)),
      changes: members.required('changes', Members.listOf(AnalysisChange.fromJson)),
      waiting: members.required('waiting', Members.listOf(Members.text)),
      standing: members.optional('standing', Members.text),
      accepting: members.optional('accepting', AnalysisAccepting.fromJson),
      movesTo: members.optional('movesTo', Members.text),
      endable: members.required('endable', Members.flag),
      changed: members.required('changed', Members.listOf(AnalysisOverwrite.fromJson)),
      notAnalyzed: members.required('notAnalyzed', Members.listOf(Members.text)),
    );
  }

  final String analysis;

  final List<String> stories;

  final String chat;

  /// The analysis's revision, 1 at its start and one more for each change the person accepted.
  final int revision;

  /// MADE before its agents start, RUNNING while they run, STOPPED once a bound stopped them, ACCEPTED once the person
  /// accepted it, and ENDED once the person ended it (endAnalysis), or a change of its draft's stories, or the stop or
  /// the undone Start of the run that made it, its agents stopped; an ended analysis takes no more answers.
  ///
  /// One of [AnalysisState], or a word this code does not know.
  final String state;

  /// Which bound stopped the agents, while the state is STOPPED; absent else. USAGE is a usage read as at or over its
  /// bound, or one that could not be read at three polls in a row; fewer do not stop it for USAGE.
  ///
  /// One of [AnalysisStoppedBy], or a word this code does not know.
  final String? stoppedBy;

  /// When the analysis's time bound stops its agents; absent before its start.
  final String? end;

  /// The time bound in hours the analysis runs under: the hours its Start chose, else the work rules', at its start and
  /// at Analyze again, the hours entered at Extend; absent before its start.
  final int? hours;

  /// The usage bound in tokens, the tokens per issue its Start chose, else the work rules', times its issues; 0 before
  /// its start.
  final int bound;

  /// The tokens its agents' tasks used, cache reads included, summed from Porelo's task records at the last poll that
  /// could read every agent's usage; a poll that cannot leaves it as it was.
  final int usage;

  final AnalysisRelease release;

  final List<AnalysisAgent> agents;

  /// The points of each agent's newest result, with the person's answers.
  final List<AnalysisPoint> points;

  /// The agents' questions to the person, with the person's answers.
  final List<AnalysisQuestion> questions;

  /// The open questions between agents.
  final List<AnalysisBetween> between;

  /// The changes the person's accepted proposals made, each with the revision it formed.
  final List<AnalysisChange> changes;

  /// What still holds the acceptance, one line each, as NOT_ACCEPTABLE names it; empty where it can be accepted: an
  /// agent without a finished result to the current revision, an agent whose newest result was refused, an open issue
  /// without an analysis that an agent was given, a blocking finding, and an open question to the person or between
  /// agents. An agent whose task ended without a finished result is named as such. Neither points the person has not
  /// decided nor what `changed` holds are named here: the acceptance takes both by their keys.
  final List<String> waiting;

  /// How it stands for the person; absent once it is accepted or ended.
  ///
  /// One of [AnalysisStanding], or a word this code does not know.
  final String? standing;

  /// How far its acceptance is, present only while it is being accepted; each step tells it anew by the event
  /// `analysis`.
  final AnalysisAccepting? accepting;

  /// The state its acceptance moves the issues of its stories to, and once it is accepted, the state it moved them to;
  /// an issue acceptAnalysis leaves where it is does not go there. Absent where the acceptance moves no issue, where
  /// its issues go to different states, and once it is ended.
  final String? movesTo;

  /// Whether endAnalysis ends it: true while it is open and neither the run of a story nor the draft of a plan has it,
  /// before its start too; false while it is being accepted, and once it is accepted or ended.
  final bool endable;

  /// What accepting it would write over: each part of an issue it writes, by the issue's analysis or by a proposal for
  /// its size or estimate, where the value on the board now is neither the one the analysis began with, nor the one its
  /// own last save wrote, nor the one it is about to write. A section it does not write is none. A person changed it,
  /// or a program did. Worked out over the board the planner holds; a move, a title or a label is never named. Empty
  /// where nothing differs, and once it is accepted or ended.
  final List<AnalysisOverwrite> changed;

  /// The open issues of its stories, by the board the planner holds now, that nobody analyzes in it: those that are not
  /// part of it, such as one that joined a story later or was left out at the Start, and those in a repository no lane
  /// works, such as the project's own, with no analysis among the agents' newest results or the points the person
  /// decided. A story gone from the board is left out. They get no plan, hold no acceptance and keep their state at it,
  /// also in the analysis of a plan's draft. Empty once it is accepted or ended.
  final List<String> notAnalyzed;

  Map<String, Object?> toJson() => {
    'analysis': analysis,
    'stories': stories,
    'chat': chat,
    'revision': revision,
    'state': state,
    'stoppedBy': ?stoppedBy,
    'end': ?end,
    'hours': ?hours,
    'bound': bound,
    'usage': usage,
    'release': release.toJson(),
    'agents': [for (final e1 in agents) e1.toJson()],
    'points': [for (final e1 in points) e1.toJson()],
    'questions': [for (final e1 in questions) e1.toJson()],
    'between': [for (final e1 in between) e1.toJson()],
    'changes': [for (final e1 in changes) e1.toJson()],
    'waiting': waiting,
    'standing': ?standing,
    'accepting': ?accepting?.toJson(),
    'movesTo': ?movesTo,
    'endable': endable,
    'changed': [for (final e1 in changed) e1.toJson()],
    'notAnalyzed': notAnalyzed,
  };

  @override
  String toString() =>
      'Analysis(analysis, stories, chat, revision, state, stoppedBy, end, hours, bound, usage, release, agents, points, questions, between, changes, waiting, standing, accepting, movesTo, endable, changed, notAnalyzed)';
}

/// What the person said yes to with the acceptance.
final class AnalysisAcceptRequest {
  const AnalysisAcceptRequest({required this.undecided, this.changed});

  factory AnalysisAcceptRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAcceptRequest(
      undecided: members.required('undecided', Members.listOf(Members.text)),
      changed: members.optional('changed', Members.listOf(Members.text)),
    );
  }

  /// The key of each point the person has not decided yet, OPEN or IN_DISCUSSION, as the person was shown them,
  /// blocking findings excepted; empty where none is undecided.
  final List<String> undecided;

  /// The key of each entry of the analysis's `changed` the person was shown and said yes to write over. Left out, none
  /// was shown, as with an empty list: the acceptance is refused where there is one. A key that stands for no
  /// difference any more changes nothing.
  final List<String>? changed;

  Map<String, Object?> toJson() => {'undecided': undecided, 'changed': ?changed};

  @override
  String toString() => 'AnalysisAcceptRequest(undecided, changed)';
}

/// One step of an acceptance, with what it does.
final class AnalysisAcceptStep {
  const AnalysisAcceptStep({required this.step, this.points, this.issues, this.newIssues, this.to});

  factory AnalysisAcceptStep.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAcceptStep(
      step: members.required('step', Members.text),
      points: members.optional('points', Members.whole),
      issues: members.optional('issues', Members.whole),
      newIssues: members.optional('newIssues', Members.whole),
      to: members.optional('to', Members.text),
    );
  }

  /// One of [AnalysisAcceptStepName], or a word this code does not know.
  final String step;

  /// With SAVE, how many points it writes.
  final int? points;

  /// With SAVE, how many issues that stand on the board it writes; with MOVE, how many it moves.
  final int? issues;

  /// With SAVE, how many new issues it makes.
  final int? newIssues;

  /// With MOVE, the state the issues go to.
  final String? to;

  Map<String, Object?> toJson() => {
    'step': step,
    'points': ?points,
    'issues': ?issues,
    'newIssues': ?newIssues,
    'to': ?to,
  };

  @override
  String toString() => 'AnalysisAcceptStep(step, points, issues, newIssues, to)';
}

/// The known words; a later version may add one.
abstract final class AnalysisAcceptStepName {
  static const check = 'CHECK';
  static const save = 'SAVE';
  static const move = 'MOVE';
  static const stop = 'STOP';

  static const values = [check, save, move, stop];
}

/// The steps of an acceptance under way, and the one it is at.
final class AnalysisAccepting {
  const AnalysisAccepting({required this.steps, required this.at});

  factory AnalysisAccepting.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAccepting(
      steps: members.required('steps', Members.listOf(AnalysisAcceptStep.fromJson)),
      at: members.required('at', Members.text),
    );
  }

  /// Each step the acceptance has work for, in order; one without work is left out.
  final List<AnalysisAcceptStep> steps;

  /// The step it is at, one of `steps`: those before it are done.
  ///
  /// One of [AnalysisAcceptStepName], or a word this code does not know.
  final String at;

  Map<String, Object?> toJson() => {
    'steps': [for (final e1 in steps) e1.toJson()],
    'at': at,
  };

  @override
  String toString() => 'AnalysisAccepting(steps, at)';
}

/// One agent of an analysis.
final class AnalysisAgent {
  const AnalysisAgent({
    required this.name,
    required this.kind,
    required this.repositories,
    required this.wholeProject,
    required this.role,
    required this.model,
    this.task,
    required this.live,
    required this.results,
    required this.resultRevision,
    required this.refused,
    this.found,
    this.weaker,
    this.runtime,
    this.lacks,
  });

  factory AnalysisAgent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAgent(
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      repositories: members.required('repositories', Members.listOf(Members.text)),
      wholeProject: members.required('wholeProject', Members.flag),
      role: members.required('role', Members.text),
      model: members.required('model', Members.text),
      task: members.optional('task', AnalysisTask.fromJson),
      live: members.required('live', Members.text),
      results: members.required('results', Members.whole),
      resultRevision: members.required('resultRevision', Members.whole),
      refused: members.required('refused', Members.listOf(Members.text)),
      found: members.optional('found', Members.text),
      weaker: members.optional('weaker', Members.flag),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
    );
  }

  final String name;

  /// LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer.
  ///
  /// One of [AnalysisAgentKind], or a word this code does not know.
  final String kind;

  final List<String> repositories;

  /// Whether its task reads all repositories of the project, read only.
  final bool wholeProject;

  final String role;

  final String model;

  /// Absent before its start. Then `weaker`, `runtime` and `lacks` are absent too and say nothing: an absent `weaker`
  /// reads as true only where the task is there.
  final AnalysisTask? task;

  /// WAITING before its start; RUNNING while it works or answers another agent, also with a result to the current
  /// revision that is not finished; ASKING while it waits for the person; RESULT_GIVEN with a finished result to the
  /// current revision, one that analyzes every issue it was to and leaves no question open; REVISING with its newest
  /// result to an older revision; ENDED once its task was stopped by a bound, by the acceptance or by the end of the
  /// analysis, and before that once its task ended without a finished result to the current revision. An agent whose
  /// task ends by itself after its finished result stays RESULT_GIVEN.
  ///
  /// One of [AnalysisAgentLive], or a word this code does not know.
  final String live;

  /// How many results of it were read.
  final int results;

  /// The revision its newest result is to, 0 before its first.
  final int resultRevision;

  /// The faults of its newest result where that was refused, which its task was told; else empty.
  final List<String> refused;

  /// What Porelo's latest take of its result file found where it found no usable file; absent else.
  ///
  /// One of [AnalysisAgentFound], or a word this code does not know.
  final String? found;

  /// Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner
  /// keeps no rule of its own. Absent, it reads as true.
  final bool? weaker;

  /// The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too.
  /// Absent, it is not known.
  final String? runtime;

  /// The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks
  /// none; absent, nothing is known, which is never read as lacking none.
  final List<String>? lacks;

  Map<String, Object?> toJson() => {
    'name': name,
    'kind': kind,
    'repositories': repositories,
    'wholeProject': wholeProject,
    'role': role,
    'model': model,
    'task': ?task?.toJson(),
    'live': live,
    'results': results,
    'resultRevision': resultRevision,
    'refused': refused,
    'found': ?found,
    'weaker': ?weaker,
    'runtime': ?runtime,
    'lacks': ?lacks,
  };

  @override
  String toString() =>
      'AnalysisAgent(name, kind, repositories, wholeProject, role, model, task, live, results, resultRevision, refused, found, weaker, runtime, lacks)';
}

/// The known words; a later version may add one.
abstract final class AnalysisAgentFound {
  static const missing = 'missing';
  static const tooLarge = 'too-large';
  static const unreadable = 'unreadable';

  static const values = [missing, tooLarge, unreadable];
}

/// The known words; a later version may add one.
abstract final class AnalysisAgentKind {
  static const lane = 'LANE';
  static const reviewer = 'REVIEWER';

  static const values = [lane, reviewer];
}

/// The known words; a later version may add one.
abstract final class AnalysisAgentLive {
  static const waiting = 'WAITING';
  static const running = 'RUNNING';
  static const asking = 'ASKING';
  static const resultGiven = 'RESULT_GIVEN';
  static const revising = 'REVISING';
  static const ended = 'ENDED';

  static const values = [waiting, running, asking, resultGiven, revising, ended];
}

/// The known words; a later version may add one.
abstract final class AnalysisAnswerKind {
  static const accept = 'ACCEPT';
  static const reject = 'REJECT';
  static const discuss = 'DISCUSS';

  static const values = [accept, reject, discuss];
}

/// The person's answer to one point.
final class AnalysisAnswerRequest {
  const AnalysisAnswerRequest({required this.point, required this.answer, this.reason});

  factory AnalysisAnswerRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAnswerRequest(
      point: members.required('point', Members.text),
      answer: members.required('answer', Members.text),
      reason: members.optional('reason', Members.text),
    );
  }

  /// The point's or question's key, as getAnalysis answers it.
  final String point;

  /// One of [AnalysisAnswerKind], or a word this code does not know.
  final String answer;

  /// Why the person rejects it; required with REJECT.
  final String? reason;

  Map<String, Object?> toJson() => {'point': point, 'answer': answer, 'reason': ?reason};

  @override
  String toString() => 'AnalysisAnswerRequest(point, answer, reason)';
}

/// An analysis after a block of the person's answers.
final class AnalysisAnswered {
  const AnalysisAnswered({required this.analysis, required this.answeredAlready});

  factory AnalysisAnswered.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisAnswered(
      analysis: members.required('analysis', Analysis.fromJson),
      answeredAlready: members.required('answeredAlready', Members.listOf(Members.text)),
    );
  }

  final Analysis analysis;

  /// The keys of the block's questions that were answered already, such as on an agent's console, in the order the
  /// block sent them: what the block says to them is dropped, and the answer given before stands. Empty where none was.
  final List<String> answeredAlready;

  Map<String, Object?> toJson() => {'analysis': analysis.toJson(), 'answeredAlready': answeredAlready};

  @override
  String toString() => 'AnalysisAnswered(analysis, answeredAlready)';
}

/// An open question of one agent to another.
final class AnalysisBetween {
  const AnalysisBetween({
    required this.key,
    required this.from,
    this.fromTask,
    required this.to,
    this.toTask,
    required this.text,
  });

  factory AnalysisBetween.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisBetween(
      key: members.required('key', Members.text),
      from: members.required('from', Members.text),
      fromTask: members.optional('fromTask', AnalysisTask.fromJson),
      to: members.required('to', Members.text),
      toTask: members.optional('toTask', AnalysisTask.fromJson),
      text: members.required('text', Members.text),
    );
  }

  final String key;

  final String from;

  final AnalysisTask? fromTask;

  final String to;

  final AnalysisTask? toTask;

  final String text;

  Map<String, Object?> toJson() => {
    'key': key,
    'from': from,
    'fromTask': ?fromTask?.toJson(),
    'to': to,
    'toTask': ?toTask?.toJson(),
    'text': text,
  };

  @override
  String toString() => 'AnalysisBetween(key, from, fromTask, to, toTask, text)';
}

final class AnalysisChange {
  const AnalysisChange({required this.revision, required this.line});

  factory AnalysisChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisChange(
      revision: members.required('revision', Members.whole),
      line: members.required('line', Members.text),
    );
  }

  final int revision;

  final String line;

  Map<String, Object?> toJson() => {'revision': revision, 'line': line};

  @override
  String toString() => 'AnalysisChange(revision, line)';
}

final class AnalysisChoice {
  const AnalysisChoice({required this.id, required this.text, required this.line, required this.recommended});

  factory AnalysisChoice.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisChoice(
      id: members.required('id', Members.text),
      text: members.required('text', Members.text),
      line: members.required('line', Members.text),
      recommended: members.required('recommended', Members.flag),
    );
  }

  final String id;

  final String text;

  final String line;

  final bool recommended;

  Map<String, Object?> toJson() => {'id': id, 'text': text, 'line': line, 'recommended': recommended};

  @override
  String toString() => 'AnalysisChoice(id, text, line, recommended)';
}

/// The new bounds of an analysis a bound stopped.
final class AnalysisExtendRequest {
  const AnalysisExtendRequest({required this.hours, required this.tokensPerIssue});

  factory AnalysisExtendRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisExtendRequest(
      hours: members.required('hours', Members.whole),
      tokensPerIssue: members.required('tokensPerIssue', Members.whole),
    );
  }

  /// Hours from now, 1 to 168; another value is refused as BOUNDS.
  final int hours;

  /// Tokens per issue, above 0; another value is refused as BOUNDS.
  final int tokensPerIssue;

  Map<String, Object?> toJson() => {'hours': hours, 'tokensPerIssue': tokensPerIssue};

  @override
  String toString() => 'AnalysisExtendRequest(hours, tokensPerIssue)';
}

/// An analysis made, before its agents start.
final class AnalysisMade {
  const AnalysisMade({required this.analysis, required this.chat, required this.agents, required this.release});

  factory AnalysisMade.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisMade(
      analysis: members.required('analysis', Members.text),
      chat: members.required('chat', Members.text),
      agents: members.required('agents', Members.listOf(AnalysisAgent.fromJson)),
      release: members.required('release', AnalysisRelease.fromJson),
    );
  }

  final String analysis;

  /// The analysis's chat, `analysis-<id>`, which its agents' tasks start in.
  final String chat;

  final List<AnalysisAgent> agents;

  final AnalysisRelease release;

  Map<String, Object?> toJson() => {
    'analysis': analysis,
    'chat': chat,
    'agents': [for (final e1 in agents) e1.toJson()],
    'release': release.toJson(),
  };

  @override
  String toString() => 'AnalysisMade(analysis, chat, agents, release)';
}

/// An analysis that asks the person, whether a Start, the person or a plan's draft made it.
final class AnalysisNeed {
  const AnalysisNeed({required this.analysis, required this.stories, required this.standing});

  factory AnalysisNeed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisNeed(
      analysis: members.required('analysis', Members.text),
      stories: members.required('stories', Members.listOf(Members.text)),
      standing: members.required('standing', Members.text),
    );
  }

  final String analysis;

  final List<String> stories;

  /// What is wanted: NOT_STARTED, READY, STOPPED or QUESTION. Never RUNNING, which asks nobody.
  ///
  /// One of [AnalysisStanding], or a word this code does not know.
  final String standing;

  Map<String, Object?> toJson() => {'analysis': analysis, 'stories': stories, 'standing': standing};

  @override
  String toString() => 'AnalysisNeed(analysis, stories, standing)';
}

/// One part of an issue that changed on the board since the analysis began, and that accepting it would write over.
final class AnalysisOverwrite {
  const AnalysisOverwrite({required this.key, required this.issue, required this.part, this.now, this.writes});

  factory AnalysisOverwrite.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisOverwrite(
      key: members.required('key', Members.text),
      issue: members.required('issue', Members.text),
      part: members.required('part', Members.text),
      now: members.optional('now', Members.text),
      writes: members.optional('writes', Members.text),
    );
  }

  /// Its key, which an acceptance names. It stands for the issue, the part, and both values as they read, for a section
  /// its whole text: where one of them changes, the key is another, so a yes never counts for a change the person was
  /// not shown.
  final String key;

  final String issue;

  /// Which part: the section Plan, Acceptance or To be checked, the size or the estimate.
  ///
  /// One of [AnalysisOverwritePart], or a word this code does not know.
  final String part;

  /// The value on the board now, for SIZE its word and for ESTIMATE its minutes in digits; absent where the issue has
  /// none. For a section always absent: its text stands in the issue.
  final String? now;

  /// The value the analysis writes, in the same form; for a section always absent: its text stands in the analysis's
  /// point.
  final String? writes;

  Map<String, Object?> toJson() => {'key': key, 'issue': issue, 'part': part, 'now': ?now, 'writes': ?writes};

  @override
  String toString() => 'AnalysisOverwrite(key, issue, part, now, writes)';
}

/// The known words; a later version may add one.
abstract final class AnalysisOverwritePart {
  static const plan = 'PLAN';
  static const acceptance = 'ACCEPTANCE';
  static const toBeChecked = 'TO_BE_CHECKED';
  static const size = 'SIZE';
  static const estimate = 'ESTIMATE';

  static const values = [plan, acceptance, toBeChecked, size, estimate];
}

/// One point of an agent's newest result, by `kind`: ISSUE, an issue's analysis (`issue`, `plan`, `size`, `estimate`,
/// `toCheck`, and `acceptance` where the agent gave one); FINDING, a finding across issues (`findingKind`, `issues`,
/// `text`, `blocks`); PROPOSAL, a proposed change on the board (`proposalKind`, and as it needs `issue`, `story`,
/// `repository`, `title`, `text`, `size`, `estimate`, `blocker`).
final class AnalysisPoint {
  const AnalysisPoint({
    required this.key,
    required this.id,
    required this.agent,
    this.task,
    required this.kind,
    required this.standing,
    this.reason,
    this.revision,
    this.filed,
    this.issue,
    this.issues,
    this.plan,
    this.size,
    this.estimate,
    this.toCheck,
    this.acceptance,
    this.findingKind,
    this.blocks,
    this.text,
    this.proposalKind,
    this.story,
    this.repository,
    this.title,
    this.blocker,
  });

  factory AnalysisPoint.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisPoint(
      key: members.required('key', Members.text),
      id: members.required('id', Members.text),
      agent: members.required('agent', Members.text),
      task: members.optional('task', AnalysisTask.fromJson),
      kind: members.required('kind', Members.text),
      standing: members.required('standing', Members.text),
      reason: members.optional('reason', Members.text),
      revision: members.optional('revision', Members.whole),
      filed: members.optional('filed', Members.text),
      issue: members.optional('issue', Members.text),
      issues: members.optional('issues', Members.listOf(Members.text)),
      plan: members.optional('plan', Members.text),
      size: members.optional('size', Members.text),
      estimate: members.optional('estimate', Members.whole),
      toCheck: members.optional('toCheck', Members.listOf(Members.text)),
      acceptance: members.optional('acceptance', Members.text),
      findingKind: members.optional('findingKind', Members.text),
      blocks: members.optional('blocks', Members.flag),
      text: members.optional('text', Members.text),
      proposalKind: members.optional('proposalKind', Members.text),
      story: members.optional('story', Members.text),
      repository: members.optional('repository', Members.text),
      title: members.optional('title', Members.text),
      blocker: members.optional('blocker', Members.text),
    );
  }

  /// The point's key, which an answer and an acceptance name. It stands for the point as it reads: one a newer result
  /// changed has another key, so an answer or a yes never counts for content the person was not shown; one that stayed
  /// as it was keeps its key.
  final String key;

  /// The point's id in its agent's result.
  final String id;

  final String agent;

  final AnalysisTask? task;

  /// One of [AnalysisPointKind], or a word this code does not know.
  final String kind;

  /// One of [AnalysisPointStanding], or a word this code does not know.
  final String standing;

  /// Why the person rejected it.
  final String? reason;

  /// The revision an accepted proposal formed.
  final int? revision;

  final String? filed;

  final String? issue;

  final List<String>? issues;

  final String? plan;

  /// One of [AnalysisPointSize], or a word this code does not know.
  final String? size;

  /// Minutes.
  final int? estimate;

  final List<String>? toCheck;

  /// An ISSUE point's proposed Acceptance, apart from its plan, written into the issue's Acceptance section at the
  /// analysis's acceptance. Absent where the agent gave none, which is missing, not empty: the issue's Acceptance
  /// section then stays as it is.
  final String? acceptance;

  /// One of [AnalysisPointFindingKind], or a word this code does not know.
  final String? findingKind;

  /// Whether the finding holds the acceptance until it is rejected.
  final bool? blocks;

  final String? text;

  /// One of [AnalysisPointProposalKind], or a word this code does not know.
  final String? proposalKind;

  final String? story;

  final String? repository;

  final String? title;

  final String? blocker;

  Map<String, Object?> toJson() => {
    'key': key,
    'id': id,
    'agent': agent,
    'task': ?task?.toJson(),
    'kind': kind,
    'standing': standing,
    'reason': ?reason,
    'revision': ?revision,
    'filed': ?filed,
    'issue': ?issue,
    'issues': ?issues,
    'plan': ?plan,
    'size': ?size,
    'estimate': ?estimate,
    'toCheck': ?toCheck,
    'acceptance': ?acceptance,
    'findingKind': ?findingKind,
    'blocks': ?blocks,
    'text': ?text,
    'proposalKind': ?proposalKind,
    'story': ?story,
    'repository': ?repository,
    'title': ?title,
    'blocker': ?blocker,
  };

  @override
  String toString() =>
      'AnalysisPoint(key, id, agent, task, kind, standing, reason, revision, filed, issue, issues, plan, size, estimate, toCheck, acceptance, findingKind, blocks, text, proposalKind, story, repository, title, blocker)';
}

/// The known words; a later version may add one.
abstract final class AnalysisPointFindingKind {
  static const contract = 'CONTRACT';
  static const overlap = 'OVERLAP';
  static const scope = 'SCOPE';
  static const time = 'TIME';

  static const values = [contract, overlap, scope, time];
}

/// The known words; a later version may add one.
abstract final class AnalysisPointKind {
  static const issue = 'ISSUE';
  static const finding = 'FINDING';
  static const proposal = 'PROPOSAL';

  static const values = [issue, finding, proposal];
}

/// The known words; a later version may add one.
abstract final class AnalysisPointProposalKind {
  static const newIssue = 'NEW_ISSUE';
  static const size = 'SIZE';
  static const estimate = 'ESTIMATE';
  static const blockerAdded = 'BLOCKER_ADDED';
  static const blockerRemoved = 'BLOCKER_REMOVED';

  static const values = [newIssue, size, estimate, blockerAdded, blockerRemoved];
}

/// The known words; a later version may add one.
abstract final class AnalysisPointSize {
  static const xs = 'XS';
  static const s = 'S';
  static const m = 'M';
  static const l = 'L';
  static const xl = 'XL';

  static const values = [xs, s, m, l, xl];
}

/// The known words; a later version may add one.
abstract final class AnalysisPointStanding {
  static const open = 'OPEN';
  static const inDiscussion = 'IN_DISCUSSION';
  static const accepted = 'ACCEPTED';
  static const rejected = 'REJECTED';

  static const values = [open, inDiscussion, accepted, rejected];
}

/// A refusal of an analysis.
final class AnalysisProblem {
  const AnalysisProblem({
    required this.type,
    required this.title,
    required this.status,
    required this.detail,
    required this.parameters,
  });

  factory AnalysisProblem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisProblem(
      type: members.required('type', Members.text),
      title: members.required('title', Members.text),
      status: members.required('status', Members.whole),
      detail: members.required('detail', Members.text),
      parameters: members.required('parameters', AnalysisProblemParameters.fromJson),
    );
  }

  final String type;

  final String title;

  final int status;

  /// The planner's words for the refusal, never a credential or a local path.
  final String detail;

  final AnalysisProblemParameters parameters;

  Map<String, Object?> toJson() => {
    'type': type,
    'title': title,
    'status': status,
    'detail': detail,
    'parameters': parameters.toJson(),
  };

  @override
  String toString() => 'AnalysisProblem(type, title, status, detail, parameters)';
}

final class AnalysisProblemParameters {
  const AnalysisProblemParameters({
    this.project,
    this.analysis,
    this.story,
    this.code,
    this.reasons,
    this.release,
    this.operation,
    this.role,
    this.server,
    this.entry,
    this.refusal,
  });

  factory AnalysisProblemParameters.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisProblemParameters(
      project: members.optional('project', Members.text),
      analysis: members.optional('analysis', Members.text),
      story: members.optional('story', Members.text),
      code: members.optional('code', Members.text),
      reasons: members.optional('reasons', Members.listOf(Members.text)),
      release: members.optional('release', AnalysisRelease.fromJson),
      operation: members.optional('operation', Members.text),
      role: members.optional('role', Members.text),
      server: members.optional('server', Members.text),
      entry: members.optional('entry', Members.text),
      refusal: members.optional('refusal', TaskRefusal.fromJson),
    );
  }

  final String? project;

  final String? analysis;

  final String? story;

  /// For AnalysisRefused, what was refused.
  ///
  /// One of [AnalysisProblemParametersCode], or a word this code does not know.
  final String? code;

  /// For AnalysisChanged, each story or issue that changed; for NOT_ACCEPTABLE, each reason: what still holds the
  /// acceptance; how many undecided points the request does not name, or names that are undecided no more; each entry
  /// of `changed` the request does not name, with its issue, its part and, for a size or an estimate, both values; each
  /// point that cannot be applied, with its issue and why; each issue the board refused with why, with the issues
  /// written already where a write failed after others stood; or that the analysis is being accepted.
  final List<String>? reasons;

  final AnalysisRelease? release;

  /// The operation an OperationNotGranted refusal names, as this description names it.
  final String? operation;

  /// For ToolNotReleased, the role of the work rules that names the tool.
  final String? role;

  /// For ToolNotReleased, the service or outside MCP server the role names; absent where Porelo could not judge the
  /// role's tools.
  final String? server;

  /// For ToolNotReleased, the entry of the role the project's file does not release, as Porelo's Start names it; absent
  /// where the file does not list the server, and with `server`.
  final String? entry;

  /// Present exactly with AnalysisStartRefused: Porelo's name for the refusal, its parameters and its words.
  final TaskRefusal? refusal;

  Map<String, Object?> toJson() => {
    'project': ?project,
    'analysis': ?analysis,
    'story': ?story,
    'code': ?code,
    'reasons': ?reasons,
    'release': ?release?.toJson(),
    'operation': ?operation,
    'role': ?role,
    'server': ?server,
    'entry': ?entry,
    'refusal': ?refusal?.toJson(),
  };

  @override
  String toString() =>
      'AnalysisProblemParameters(project, analysis, story, code, reasons, release, operation, role, server, entry, refusal)';
}

/// The known words; a later version may add one.
abstract final class AnalysisProblemParametersCode {
  static const unknownPoint = 'UNKNOWN_POINT';
  static const answered = 'ANSWERED';
  static const unknownChoice = 'UNKNOWN_CHOICE';
  static const started = 'STARTED';
  static const notStarted = 'NOT_STARTED';
  static const stopped = 'STOPPED';
  static const notStopped = 'NOT_STOPPED';
  static const bounds = 'BOUNDS';
  static const notAcceptable = 'NOT_ACCEPTABLE';
  static const accepted = 'ACCEPTED';
  static const ended = 'ENDED';
  static const notEndable = 'NOT_ENDABLE';

  static const values = [
    unknownPoint,
    answered,
    unknownChoice,
    started,
    notStarted,
    stopped,
    notStopped,
    bounds,
    notAcceptable,
    accepted,
    ended,
    notEndable,
  ];
}

/// One question of an agent to the person. Once answered, it is written as a decision into each issue it names at the
/// acceptance, whether it carries a finding or not.
final class AnalysisQuestion {
  const AnalysisQuestion({
    required this.key,
    required this.agent,
    this.task,
    required this.text,
    required this.example,
    required this.issues,
    this.finding,
    required this.choices,
    required this.standing,
    this.answer,
  });

  factory AnalysisQuestion.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisQuestion(
      key: members.required('key', Members.text),
      agent: members.required('agent', Members.text),
      task: members.optional('task', AnalysisTask.fromJson),
      text: members.required('text', Members.text),
      example: members.required('example', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      finding: members.optional('finding', Members.text),
      choices: members.required('choices', Members.listOf(AnalysisChoice.fromJson)),
      standing: members.required('standing', Members.text),
      answer: members.optional('answer', AnalysisQuestionAnswer.fromJson),
    );
  }

  /// The question's key, which an answer names. It stands for the question as it reads: one a newer result changed has
  /// another key, so an answer holds only for the question it was given to; one that stayed as it was keeps its key.
  final String key;

  final String agent;

  final AnalysisTask? task;

  final String text;

  final String example;

  final List<String> issues;

  /// The id of the blocking SCOPE finding of the same agent's result the question carries: a part of an issue's
  /// proposed plan that neither the order nor an approved design the story names. The analysis is not accepted while
  /// the question is open, and the person's answer settles the finding. Absent for a question that carries none.
  final String? finding;

  /// The choices offered; empty for a question for a fact, whose answer is the person's words alone.
  final List<AnalysisChoice> choices;

  /// One of [AnalysisQuestionStanding], or a word this code does not know.
  final String standing;

  final AnalysisQuestionAnswer? answer;

  Map<String, Object?> toJson() => {
    'key': key,
    'agent': agent,
    'task': ?task?.toJson(),
    'text': text,
    'example': example,
    'issues': issues,
    'finding': ?finding,
    'choices': [for (final e1 in choices) e1.toJson()],
    'standing': standing,
    'answer': ?answer?.toJson(),
  };

  @override
  String toString() => 'AnalysisQuestion(key, agent, task, text, example, issues, finding, choices, standing, answer)';
}

/// The person's answer to one question, a choice it offers, the person's own words, or both.
final class AnalysisQuestionAnswer {
  const AnalysisQuestionAnswer({required this.question, this.choice, this.words});

  factory AnalysisQuestionAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisQuestionAnswer(
      question: members.required('question', Members.text),
      choice: members.optional('choice', Members.text),
      words: members.optional('words', Members.text),
    );
  }

  /// The question's key.
  final String question;

  /// The id of a choice the question offers; absent for a question that offers none.
  final String? choice;

  /// The person's own words; needed for a question that offers no choice.
  final String? words;

  Map<String, Object?> toJson() => {'question': question, 'choice': ?choice, 'words': ?words};

  @override
  String toString() => 'AnalysisQuestionAnswer(question, choice, words)';
}

/// The known words; a later version may add one.
abstract final class AnalysisQuestionStanding {
  static const open = 'OPEN';
  static const inDiscussion = 'IN_DISCUSSION';
  static const answered = 'ANSWERED';

  static const values = [open, inDiscussion, answered];
}

/// The person's answers to one block of questions.
final class AnalysisQuestionsRequest {
  const AnalysisQuestionsRequest({required this.answers});

  factory AnalysisQuestionsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisQuestionsRequest(
      answers: members.required('answers', Members.listOf(AnalysisQuestionAnswer.fromJson)),
    );
  }

  final List<AnalysisQuestionAnswer> answers;

  Map<String, Object?> toJson() => {
    'answers': [for (final e1 in answers) e1.toJson()],
  };

  @override
  String toString() => 'AnalysisQuestionsRequest(answers)';
}

/// The values the person's key stock for the analysis, `planner/analysis/<id>`, is released with: the planner fills
/// every one, so the person only confirms them.
final class AnalysisRelease {
  const AnalysisRelease({
    required this.stock,
    required this.tasksWanted,
    required this.releaseRepositories,
    required this.wholeProject,
    required this.until,
  });

  factory AnalysisRelease.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisRelease(
      stock: members.required('stock', Members.text),
      tasksWanted: members.required('tasksWanted', Members.whole),
      releaseRepositories: members.required('releaseRepositories', Members.listOf(ReleaseRepository.fromJson)),
      wholeProject: members.required('wholeProject', Members.flag),
      until: members.required('until', Members.text),
    );
  }

  /// The stock's purpose, `planner/analysis/<id>`.
  final String stock;

  /// The unused keys the stock is to hold before the agents start, those it holds already included: one for each agent
  /// the start, Extend or Analyze again starts. Keys already used are not in it; it is the `count` KeyStock takes.
  final int tasksWanted;

  /// The repositories the lanes work, each with the unused keys wanted there, one for each agent that works it, never
  /// counting tasks started before.
  final List<ReleaseRepository> releaseRepositories;

  /// True where a whole-set reviewer, or a lane of more than one repository, reads all repositories of the project.
  final bool wholeProject;

  /// The end the analysis gets, which the release's keys are kept within: before its start, the time asked plus the
  /// hours its Start chose, else the work rules' analysis hours (one hour without rules); for an Extend, the new end it
  /// asks for; once started, the end it runs until. Where it follows the clock, the stream does not send the analysis
  /// again for it alone, so read the analysis anew right before the release.
  final String until;

  Map<String, Object?> toJson() => {
    'stock': stock,
    'tasksWanted': tasksWanted,
    'releaseRepositories': [for (final e1 in releaseRepositories) e1.toJson()],
    'wholeProject': wholeProject,
    'until': until,
  };

  @override
  String toString() => 'AnalysisRelease(stock, tasksWanted, releaseRepositories, wholeProject, until)';
}

/// The stories to analyze, at the versions the person saw.
final class AnalysisRequest {
  const AnalysisRequest({required this.stories, required this.seen});

  factory AnalysisRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisRequest(
      stories: members.required('stories', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final List<String> stories;

  /// The version of each story and issue the person saw, by its id; a story or issue named here whose version changed
  /// since is refused as AnalysisChanged.
  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'stories': stories, 'seen': seen};

  @override
  String toString() => 'AnalysisRequest(stories, seen)';
}

/// The known words; a later version may add one.
abstract final class AnalysisStanding {
  static const running = 'RUNNING';
  static const question = 'QUESTION';
  static const ready = 'READY';
  static const stopped = 'STOPPED';
  static const notStarted = 'NOT_STARTED';

  static const values = [running, question, ready, stopped, notStarted];
}

/// The agents started, each with its task.
final class AnalysisStarted {
  const AnalysisStarted({required this.analysis, required this.agents});

  factory AnalysisStarted.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisStarted(
      analysis: members.required('analysis', Members.text),
      agents: members.required('agents', Members.listOf(AnalysisAgent.fromJson)),
    );
  }

  final String analysis;

  final List<AnalysisAgent> agents;

  Map<String, Object?> toJson() => {
    'analysis': analysis,
    'agents': [for (final e1 in agents) e1.toJson()],
  };

  @override
  String toString() => 'AnalysisStarted(analysis, agents)';
}

/// The known words; a later version may add one.
abstract final class AnalysisState {
  static const made = 'MADE';
  static const running = 'RUNNING';
  static const stopped = 'STOPPED';
  static const accepted = 'ACCEPTED';
  static const ended = 'ENDED';

  static const values = [made, running, stopped, accepted, ended];
}

/// The known words; a later version may add one.
abstract final class AnalysisStoppedBy {
  static const time = 'TIME';
  static const usage = 'USAGE';

  static const values = [time, usage];
}

/// An agent's Porelo task, absent before its start: its machine, its project on Porelo and its name, which together
/// open its terminal.
final class AnalysisTask {
  const AnalysisTask({required this.machine, required this.project, required this.name});

  factory AnalysisTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AnalysisTask(
      machine: members.required('machine', Members.text),
      project: members.required('project', Members.text),
      name: members.required('name', Members.text),
    );
  }

  final String machine;

  final String project;

  final String name;

  Map<String, Object?> toJson() => {'machine': machine, 'project': project, 'name': name};

  @override
  String toString() => 'AnalysisTask(machine, project, name)';
}

final class AssistantRequest {
  const AssistantRequest({
    this.requestKey,
    required this.words,
    this.confirm,
    this.agent,
    this.model,
    this.story,
    this.seen,
  });

  factory AssistantRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AssistantRequest(
      requestKey: members.optional('requestKey', Members.text),
      words: members.required('words', Members.text),
      confirm: members.optional('confirm', Members.flag),
      agent: members.optional('agent', Members.text),
      model: members.optional('model', Members.text),
      story: members.optional('story', Members.text),
      seen: members.optional('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  /// The person's first words to the assistant, an idea or a task, not blank, counted in Unicode code points.
  final String words;

  /// Whether the caller confirms the lines of the words that name who asked for them; without it such a line refuses
  /// the offer (TextNeedsConfirm). A dated line is refused either way (TextDated); a refused offer is not recorded.
  final bool? confirm;

  /// The agent the person chose for the assistant, 1 to 128 UTF-16 code units, not blank, with no control character. It
  /// must be an agent a sound work rule offers, else the request is refused (WorkRefused) before anything is recorded.
  /// `agent` and `model` come together: one without the other is refused (InvalidSettings). With both absent the
  /// planner takes the first sound work rule's agent, model and effort.
  final String? agent;

  /// The model the person chose, with the same bounds as `agent`; any plain name, the rule's own only being the
  /// default.
  final String? model;

  /// The story the assistant is for: an open story without issues, or only with issues closed as not planned, in a
  /// state before the pre-analysis. Absent for an assistant of no story.
  final String? story;

  /// The versions seen; the target is the story. `story` and `seen` come together: one without the other is refused
  /// (InvalidSettings).
  final Map<String, String>? seen;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'words': words,
    'confirm': ?confirm,
    'agent': ?agent,
    'model': ?model,
    'story': ?story,
    'seen': ?seen,
  };

  @override
  String toString() => 'AssistantRequest(requestKey, words, confirm, agent, model, story, seen)';
}

/// What the project's `project.yml` still lacks for the person's assistant.
final class AssistantStart {
  const AssistantStart({required this.projectFileLines, this.last, this.preAnalysisWords});

  factory AssistantStart.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AssistantStart(
      projectFileLines: members.required('projectFileLines', Members.listOf(Members.text)),
      last: members.optional('last', StartedTask.fromJson),
      preAnalysisWords: members.optional('preAnalysisWords', Members.text),
    );
  }

  /// The lines to stand in `project.yml`, in the file's order, so that they can be copied as they are; empty when
  /// nothing is missing. They hold the planner's own entries alone: `signed`, and under `tools` the entry `planner`
  /// with its `access` and its `tools`, the parent keys included. `tools` names every operation the assistant is given,
  /// those that read too, since Porelo grants a tool by name only where the file names it. Each is whole: where a line
  /// of that key stands already, this one replaces it and names again what stands in it. Nothing else of the file is
  /// ever among them, nor a fault found reading it.
  final List<String> projectFileLines;

  /// The newest offer of the person's assistant recorded for this project and what became of it, in any state, whether
  /// its task still runs or not, so that a window opened anew finds it: its `key` is the callerKey of the start in
  /// Porelo's list. Absent where none is recorded.
  final StartedTask? last;

  /// The words the start of a story's pre-analysis is filled in with, as the project's `stories/work.yml` gives them;
  /// `{story}` in them stands for the story's id, and the window replaces it. Absent where the file gives none; the
  /// window then uses its own.
  final String? preAnalysisWords;

  Map<String, Object?> toJson() => {
    'projectFileLines': projectFileLines,
    'last': ?last?.toJson(),
    'preAnalysisWords': ?preAnalysisWords,
  };

  @override
  String toString() => 'AssistantStart(projectFileLines, last, preAnalysisWords)';
}

/// The recorded offer of the person's assistant and what became of its start, as for a story's work.
final class AssistantStarted {
  const AssistantStarted({required this.task, required this.start});

  factory AssistantStarted.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AssistantStarted(
      task: members.required('task', PlanningStartTask.fromJson),
      start: members.required('start', StartedTask.fromJson),
    );
  }

  final PlanningStartTask task;

  final StartedTask start;

  Map<String, Object?> toJson() => {'task': task.toJson(), 'start': start.toJson()};

  @override
  String toString() => 'AssistantStarted(task, start)';
}

/// One file attached to an issue or a story, as its text links it.
final class Attachment {
  const Attachment({
    required this.id,
    required this.name,
    required this.url,
    required this.image,
    required this.contentType,
    required this.size,
    required this.place,
  });

  factory Attachment.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Attachment(
      id: members.required('id', Members.text),
      name: members.required('name', Members.text),
      url: members.required('url', Members.text),
      image: members.required('image', Members.flag),
      contentType: members.nullable('contentType', Members.text),
      size: members.nullable('size', Members.whole),
      place: members.required('place', Members.text),
    );
  }

  final String id;

  /// The link's words, without control characters and marks of the writing direction; the id when nothing else is left.
  final String name;

  /// The file's address at the tracker, as the text holds it.
  final String url;

  /// Whether the text shows it as an image, or its type is one of the board's `images`.
  final bool image;

  /// The media type told from the name's ending, or null when it tells none; fetchAttachment answers the file's own.
  final String? contentType;

  /// The size in bytes as the text names it, so rounded as it is written there, or null when it names none.
  final int? size;

  /// ATTACHMENTS for an entry of the item's section Attachments, of one line or of two parts, TEXT for a link elsewhere
  /// in its text, which removeAttachment does not take out. A caller takes a word it does not know as TEXT.
  ///
  /// One of [AttachmentPlace], or a word this code does not know.
  final String place;

  Map<String, Object?> toJson() => {
    'id': id,
    'name': name,
    'url': url,
    'image': image,
    'contentType': contentType,
    'size': size,
    'place': place,
  };

  @override
  String toString() => 'Attachment(id, name, url, image, contentType, size, place)';
}

/// What a board takes as attachments; every size is in bytes.
final class AttachmentLimits {
  const AttachmentLimits({
    required this.attach,
    required this.image,
    required this.file,
    required this.images,
    this.removalNote,
  });

  factory AttachmentLimits.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AttachmentLimits(
      attach: members.required('attach', Members.mapOf(Members.whole)),
      image: members.required('image', Members.whole),
      file: members.required('file', Members.whole),
      images: members.required('images', Members.listOf(Members.text)),
      removalNote: members.optional('removalNote', Members.text),
    );
  }

  /// Each media type attachFile takes, with the largest file of it.
  final Map<String, int> attach;

  /// The largest image fetchAttachment answers.
  final int image;

  /// The largest file fetchAttachment answers that is no image.
  final int file;

  /// The media types that count as images.
  final List<String> images;

  /// The tracker's own words to show a person before they remove an attachment, plain text such as that the file stays
  /// at the tracker; absent where it has none.
  final String? removalNote;

  Map<String, Object?> toJson() => {
    'attach': attach,
    'image': image,
    'file': file,
    'images': images,
    'removalNote': ?removalNote,
  };

  @override
  String toString() => 'AttachmentLimits(attach, image, file, images, removalNote)';
}

/// The known words; a later version may add one.
abstract final class AttachmentPlace {
  static const attachments = 'ATTACHMENTS';
  static const text = 'TEXT';

  static const values = [attachments, text];
}

/// The answer to a removed attachment: the save, and that the file stays.
final class AttachmentRemoved {
  const AttachmentRemoved({required this.revision, required this.versions, required this.fileStays});

  factory AttachmentRemoved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AttachmentRemoved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
      fileStays: members.required('fileStays', Members.flag),
    );
  }

  final String revision;

  final Map<String, String> versions;

  /// Always true: the file stays at the tracker for whoever has its address and may read it; only the text no longer
  /// links it.
  final bool fileStays;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions, 'fileStays': fileStays};

  @override
  String toString() => 'AttachmentRemoved(revision, versions, fileStays)';
}

/// The answer to an attached file: the save, and the attachment as the item now holds it, its id holding for the
/// version in `versions`.
final class AttachmentSaved {
  const AttachmentSaved({required this.revision, required this.versions, required this.attachment});

  factory AttachmentSaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return AttachmentSaved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
      attachment: members.required('attachment', Attachment.fromJson),
    );
  }

  final String revision;

  final Map<String, String> versions;

  final Attachment attachment;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions, 'attachment': attachment.toJson()};

  @override
  String toString() => 'AttachmentSaved(revision, versions, attachment)';
}

/// What a batch saved and refused, per item, the revision after it and the new versions of what it changed.
final class BatchSaved {
  const BatchSaved({required this.revision, required this.results, required this.versions});

  factory BatchSaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BatchSaved(
      revision: members.required('revision', Members.text),
      results: members.required('results', Members.listOf(ItemResult.fromJson)),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String revision;

  final List<ItemResult> results;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'results': [for (final e1 in results) e1.toJson()],
    'versions': versions,
  };

  @override
  String toString() => 'BatchSaved(revision, results, versions)';
}

/// An issue's whole list of blockers, with the versions seen; its target is the issue. No other member is taken.
final class BlockedByRequest {
  const BlockedByRequest({this.requestKey, required this.blockedBy, required this.seen});

  factory BlockedByRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BlockedByRequest(
      requestKey: members.optional('requestKey', Members.text),
      blockedBy: members.required('blockedBy', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  final List<String> blockedBy;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'blockedBy': blockedBy, 'seen': seen};

  @override
  String toString() => 'BlockedByRequest(requestKey, blockedBy, seen)';
}

/// The whole board at one revision, as an event of the stream carries it - the workflow, the project's repositories,
/// the stories and the issues in no story.
final class Board {
  const Board({
    required this.revision,
    required this.confirmedAt,
    this.lookFailure,
    required this.tracker,
    required this.priorities,
    required this.attachments,
    this.vaultLocked,
    required this.repositories,
    required this.repositoryWarnings,
    required this.states,
    required this.phases,
    required this.faults,
    required this.reasons,
    required this.stories,
    this.unlisted,
    this.rules,
    required this.pendingSaves,
    required this.noStory,
  });

  factory Board.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Board(
      revision: members.required('revision', Members.text),
      confirmedAt: members.nullable('confirmedAt', Members.text),
      lookFailure: members.optional('lookFailure', LookFailure.fromJson),
      tracker: members.required('tracker', Tracker.fromJson),
      priorities: members.required('priorities', Members.listOf(Members.text)),
      attachments: members.nullable('attachments', AttachmentLimits.fromJson),
      vaultLocked: members.optional('vaultLocked', Members.flag),
      repositories: members.required('repositories', Members.listOf(Members.text)),
      repositoryWarnings: members.required('repositoryWarnings', Members.listOf(RepositoryWarning.fromJson)),
      states: members.required('states', Members.listOf(State.fromJson)),
      phases: members.required('phases', Members.listOf(Phase.fromJson)),
      faults: members.required('faults', Members.listOf(Members.text)),
      reasons: members.required('reasons', Members.flag),
      stories: members.required('stories', Members.listOf(Story.fromJson)),
      unlisted: members.optional('unlisted', Members.listOf(UnlistedIssue.fromJson)),
      rules: members.optional('rules', Members.listOf(RuleBreach.fromJson)),
      pendingSaves: members.required('pendingSaves', Members.listOf(PendingSave.fromJson)),
      noStory: members.required('noStory', Members.listOf(Issue.fromJson)),
    );
  }

  final String revision;

  /// When the tracker last confirmed the board, by a whole read or by a look at its changes that answered. Null while
  /// the source has not confirmed the board. A start reads the adapter's WholeBoard view from its cache; the planner
  /// keeps the board in memory. A look that fails keeps the time, and lookFailure says why.
  final String? confirmedAt;

  final LookFailure? lookFailure;

  final Tracker tracker;

  /// The priorities the tracker offers, the highest first; only these can be set. Empty where it has none.
  ///
  /// One of [Priority], or a word this code does not know.
  final List<String> priorities;

  /// What the board takes as attachments, or null where it takes none: a project kept in a local directory, the mock
  /// mode, and a tracker that keeps no files. While it is null attachFile, fetchAttachment and removeAttachment answer
  /// NotOffered. A change of it sends the board whole.
  final AttachmentLimits? attachments;

  /// True while the Porelo-Vault the planner takes the forge token from is locked: the board is the one last read, held
  /// in memory, and a call that needs the tracker answers VaultLocked. Absent otherwise, which means false. The planner
  /// notices an unlock by itself and reads the board again.
  final bool? vaultLocked;

  /// The project's repositories, its own first, the others in the order project.yml names them; a new issue may be
  /// added in each of them, whether or not a story names an issue of it.
  final List<String> repositories;

  /// What the store found wrong in the project's repositories themselves, at most one warning of a kind per repository,
  /// in the order of `repositories`; empty when nothing. A tracker's store compares each repository's labels with the
  /// topic labels at the project's first read and at each Refresh, and one repository's again at the preview and the
  /// confirm of its correction, and keeps what it found between them, so a plain read of the board reads no
  /// repository's labels. Neither the first read nor a Refresh waits for the labels: until they are read the board
  /// carries the warnings last read, and then the board with the new ones follows on the stream. A store that holds no
  /// repository's labels, the Git and the local store, answers it empty.
  final List<RepositoryWarning> repositoryWarnings;

  /// The states in workflow order.
  final List<State> states;

  /// The board's columns in order.
  final List<Phase> phases;

  /// What was found wrong reading the workflow, and each story, issue or reference left out because it could not be
  /// read, in the planner's words. The rest of the board is answered.
  final List<String> faults;

  /// Whether the store keeps a move's `reason` with the item it closes; a window offers the reason only when true and
  /// reads an answer without it as false.
  final bool reasons;

  /// Every story, without its description.
  final List<Story> stories;

  /// The open issues of the project's repositories that are no items of the project, as one made by hand on the tracker
  /// is, in the order of the repositories. None of them is on the board. Empty when there are none; a store without a
  /// tracker answers it empty, and a window reads an answer without it as empty.
  final List<UnlistedIssue>? unlisted;

  /// Every breach of the stories' rules on this board, the stories' in the board's order and then the issues', the same
  /// rules whichever store keeps the project. Unlike `faults`, a breach leaves nothing out, and it is only shown: no
  /// move, preview or save reads it, and none is refused or warned for it. The whole board carries it, and a delta
  /// replaces the list when it changes; a window that reads none shows none.
  final List<RuleBreach>? rules;

  /// Every save of the project's queue not yet ended, oldest first: queued, or being written; empty when none is, and
  /// on a store whose saves go through no outbox. A save written whole leaves the list; one refused or held moves to
  /// `GET /projects/{project}/saves` with its reason.
  final List<PendingSave> pendingSaves;

  /// The issues in no story, directly or through a parent, exactly as listIssues with story=none answers them at this
  /// revision: by workflow state, then the store's priority and rank, including warned rows with duplicate ids.
  final List<Issue> noStory;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'confirmedAt': confirmedAt,
    'lookFailure': ?lookFailure?.toJson(),
    'tracker': tracker.toJson(),
    'priorities': priorities,
    'attachments': attachments?.toJson(),
    'vaultLocked': ?vaultLocked,
    'repositories': repositories,
    'repositoryWarnings': [for (final e1 in repositoryWarnings) e1.toJson()],
    'states': [for (final e1 in states) e1.toJson()],
    'phases': [for (final e1 in phases) e1.toJson()],
    'faults': faults,
    'reasons': reasons,
    'stories': [for (final e1 in stories) e1.toJson()],
    if (unlisted case final v1?) 'unlisted': [for (final e2 in v1) e2.toJson()],
    if (rules case final v1?) 'rules': [for (final e2 in v1) e2.toJson()],
    'pendingSaves': [for (final e1 in pendingSaves) e1.toJson()],
    'noStory': [for (final e1 in noStory) e1.toJson()],
  };

  @override
  String toString() =>
      'Board(revision, confirmedAt, lookFailure, tracker, priorities, attachments, vaultLocked, repositories, repositoryWarnings, states, phases, faults, reasons, stories, unlisted, rules, pendingSaves, noStory)';
}

/// New issues and changes of existing issues, applied in one call.
final class BoardChange {
  const BoardChange({this.requestKey, this.creates, this.updates, this.confirm});

  factory BoardChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BoardChange(
      requestKey: members.optional('requestKey', Members.text),
      creates: members.optional('creates', Members.listOf(NewItem.fromJson)),
      updates: members.optional('updates', Members.listOf(ItemUpdate.fromJson)),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  final List<NewItem>? creates;

  final List<ItemUpdate>? updates;

  /// Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a
  /// line refuses its item (TextNeedsConfirm). A dated line is refused either way (TextDated).
  final bool? confirm;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    if (creates case final v1?) 'creates': [for (final e2 in v1) e2.toJson()],
    if (updates case final v1?) 'updates': [for (final e2 in v1) e2.toJson()],
    'confirm': ?confirm,
  };

  @override
  String toString() => 'BoardChange(requestKey, creates, updates, confirm)';
}

/// The difference from the last Board answer sent on this connection. Apply only when both `after` and `before` match
/// the frame and revision held; otherwise read the whole Board again by reconnecting. The initial Board, and each Board
/// the stream sends whole again, is frame 0. Each sent change increments frame by one. The new revision can equal
/// before when only what stands beside the items changed, such as a failed look. Stories and noStory replace all rows
/// of each id supplied, in occurrence order; removed ids remove every row of that id. A changed group includes every
/// current row of its id, preserving duplicate ids. Order lists give the whole new order, repeating duplicate ids;
/// consume each id's rows in their supplied occurrence order. Without an order list retain the old order. Other absent
/// members retain their old values; present members replace them whole, including empty lists and false.
final class BoardDelta {
  const BoardDelta({
    required this.frame,
    required this.after,
    required this.before,
    required this.revision,
    required this.stories,
    required this.removedStories,
    this.vaultLocked,
    required this.noStory,
    required this.removedIssues,
    this.storyOrder,
    this.noStoryOrder,
    this.states,
    this.phases,
    this.faults,
    this.reasons,
    this.repositories,
    this.repositoryWarnings,
    this.unlisted,
    this.rules,
    this.pendingSaves,
    this.tracker,
    this.priorities,
    this.confirmedAt,
    this.lookFailure,
  });

  factory BoardDelta.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return BoardDelta(
      frame: members.required('frame', Members.whole),
      after: members.required('after', Members.whole),
      before: members.required('before', Members.text),
      revision: members.required('revision', Members.text),
      stories: members.required('stories', Members.listOf(Story.fromJson)),
      removedStories: members.required('removedStories', Members.listOf(Members.text)),
      vaultLocked: members.optional('vaultLocked', Members.flag),
      noStory: members.required('noStory', Members.listOf(Issue.fromJson)),
      removedIssues: members.required('removedIssues', Members.listOf(Members.text)),
      storyOrder: members.optional('storyOrder', Members.listOf(Members.text)),
      noStoryOrder: members.optional('noStoryOrder', Members.listOf(Members.text)),
      states: members.optional('states', Members.listOf(State.fromJson)),
      phases: members.optional('phases', Members.listOf(Phase.fromJson)),
      faults: members.optional('faults', Members.listOf(Members.text)),
      reasons: members.optional('reasons', Members.flag),
      repositories: members.optional('repositories', Members.listOf(Members.text)),
      repositoryWarnings: members.optional('repositoryWarnings', Members.listOf(RepositoryWarning.fromJson)),
      unlisted: members.optional('unlisted', Members.listOf(UnlistedIssue.fromJson)),
      rules: members.optional('rules', Members.listOf(RuleBreach.fromJson)),
      pendingSaves: members.optional('pendingSaves', Members.listOf(PendingSave.fromJson)),
      tracker: members.optional('tracker', Tracker.fromJson),
      priorities: members.optional('priorities', Members.listOf(Members.text)),
      confirmedAt: members.optional('confirmedAt', Members.text),
      lookFailure: members.optional('lookFailure', LookFailure.fromJson),
    );
  }

  final int frame;

  final int after;

  final String before;

  final String revision;

  /// New or changed stories, each whole with its issues; empty when none changed.
  final List<Story> stories;

  final List<String> removedStories;

  /// Present when the vault's state changed since the last answer sent: true once it was found locked, false once the
  /// planner read the board again after an unlock; as `Board.vaultLocked` says.
  final bool? vaultLocked;

  /// New or changed issues in no story; empty when none changed.
  final List<Issue> noStory;

  /// Ids no longer in noStory, including issues that joined a story.
  final List<String> removedIssues;

  final List<String>? storyOrder;

  final List<String>? noStoryOrder;

  final List<State>? states;

  final List<Phase>? phases;

  final List<String>? faults;

  final bool? reasons;

  final List<String>? repositories;

  final List<RepositoryWarning>? repositoryWarnings;

  final List<UnlistedIssue>? unlisted;

  final List<RuleBreach>? rules;

  /// Present when the pending saves changed, the whole list; as `Board.pendingSaves` says.
  final List<PendingSave>? pendingSaves;

  final Tracker? tracker;

  /// The priorities as Board has them, present when they changed since the last answer sent.
  ///
  /// One of [Priority], or a word this code does not know.
  final List<String>? priorities;

  /// Present when the board's confirmedAt changed; as `Board.confirmedAt` says. A later time alone sends no event: the
  /// next change carries it. A board whose confirmedAt or lookFailure went away is sent whole as a board event instead,
  /// since a change cannot clear a member.
  final String? confirmedAt;

  /// Present when the board's lookFailure changed to another; as `Board.lookFailure` says.
  final LookFailure? lookFailure;

  Map<String, Object?> toJson() => {
    'frame': frame,
    'after': after,
    'before': before,
    'revision': revision,
    'stories': [for (final e1 in stories) e1.toJson()],
    'removedStories': removedStories,
    'vaultLocked': ?vaultLocked,
    'noStory': [for (final e1 in noStory) e1.toJson()],
    'removedIssues': removedIssues,
    'storyOrder': ?storyOrder,
    'noStoryOrder': ?noStoryOrder,
    if (states case final v1?) 'states': [for (final e2 in v1) e2.toJson()],
    if (phases case final v1?) 'phases': [for (final e2 in v1) e2.toJson()],
    'faults': ?faults,
    'reasons': ?reasons,
    'repositories': ?repositories,
    if (repositoryWarnings case final v1?) 'repositoryWarnings': [for (final e2 in v1) e2.toJson()],
    if (unlisted case final v1?) 'unlisted': [for (final e2 in v1) e2.toJson()],
    if (rules case final v1?) 'rules': [for (final e2 in v1) e2.toJson()],
    if (pendingSaves case final v1?) 'pendingSaves': [for (final e2 in v1) e2.toJson()],
    'tracker': ?tracker?.toJson(),
    'priorities': ?priorities,
    'confirmedAt': ?confirmedAt,
    'lookFailure': ?lookFailure?.toJson(),
  };

  @override
  String toString() =>
      'BoardDelta(frame, after, before, revision, stories, removedStories, vaultLocked, noStory, removedIssues, storyOrder, noStoryOrder, states, phases, faults, reasons, repositories, repositoryWarnings, unlisted, rules, pendingSaves, tracker, priorities, confirmedAt, lookFailure)';
}

/// One breach of a stories' rule, with the story it concerns and the issues it names.
final class Breach {
  const Breach({required this.rule, required this.story, required this.issues, required this.words});

  factory Breach.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Breach(
      rule: members.required('rule', Members.text),
      story: members.nullable('story', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      words: members.required('words', Members.text),
    );
  }

  /// One of [BreachRule], or a word this code does not know.
  final String rule;

  /// The story the breach concerns, or null for a breach of an issue's own.
  final String? story;

  final List<String> issues;

  final String words;

  Map<String, Object?> toJson() => {'rule': rule, 'story': story, 'issues': issues, 'words': words};

  @override
  String toString() => 'Breach(rule, story, issues, words)';
}

/// The known words; a later version may add one.
abstract final class BreachRule {
  static const issueInNoStory = 'IssueInNoStory';
  static const storyPriorityBelowIssue = 'StoryPriorityBelowIssue';
  static const issueFinishedOverOpenBlocker = 'IssueFinishedOverOpenBlocker';
  static const issueClosedOverOpenSubIssue = 'IssueClosedOverOpenSubIssue';
  static const storyFinishedOverOpenIssue = 'StoryFinishedOverOpenIssue';

  static const values = [
    issueInNoStory,
    storyPriorityBelowIssue,
    issueFinishedOverOpenBlocker,
    issueClosedOverOpenSubIssue,
    storyFinishedOverOpenIssue,
  ];
}

/// The breaches of the stories' rules at a revision.
final class Breaches {
  const Breaches({required this.revision, required this.breaches});

  factory Breaches.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Breaches(
      revision: members.required('revision', Members.text),
      breaches: members.required('breaches', Members.listOf(Breach.fromJson)),
    );
  }

  final String revision;

  final List<Breach> breaches;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'breaches': [for (final e1 in breaches) e1.toJson()],
  };

  @override
  String toString() => 'Breaches(revision, breaches)';
}

/// A target an ItemChanged refusal names, as the store holds it now: exactly one of issue, story and unlisted, with
/// gone false; or gone true and none of them when the store holds no one readable item by that id any more.
final class ChangedItem {
  const ChangedItem({required this.id, required this.gone, this.issue, this.story, this.unlisted});

  factory ChangedItem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ChangedItem(
      id: members.required('id', Members.text),
      gone: members.required('gone', Members.flag),
      issue: members.optional('issue', Issue.fromJson),
      story: members.optional('story', Story.fromJson),
      unlisted: members.optional('unlisted', UnlistedIssue.fromJson),
    );
  }

  final String id;

  final bool gone;

  final Issue? issue;

  final Story? story;

  final UnlistedIssue? unlisted;

  Map<String, Object?> toJson() => {
    'id': id,
    'gone': gone,
    'issue': ?issue?.toJson(),
    'story': ?story?.toJson(),
    'unlisted': ?unlisted?.toJson(),
  };

  @override
  String toString() => 'ChangedItem(id, gone, issue, story, unlisted)';
}

/// The person's choices for the analysis a Start makes, whole.
final class ChosenAnalysis {
  const ChosenAnalysis({required this.agents, required this.hours, required this.tokensPerIssue});

  factory ChosenAnalysis.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ChosenAnalysis(
      agents: members.required('agents', Members.listOf(ChosenAnalysisAgent.fromJson)),
      hours: members.required('hours', Members.whole),
      tokensPerIssue: members.required('tokensPerIssue', Members.whole),
    );
  }

  /// Each agent the proposal names, once, in any order. A name the proposal does not hold, one missing or one named
  /// twice is refused as InvalidSettings.
  final List<ChosenAnalysisAgent> agents;

  /// How many hours the analysis runs at most, from the start of its agents, 1 to 168; another value is refused as
  /// InvalidSettings.
  final int hours;

  /// The usage bound in tokens for each issue, above 0; another value is refused as InvalidSettings.
  final int tokensPerIssue;

  Map<String, Object?> toJson() => {
    'agents': [for (final e1 in agents) e1.toJson()],
    'hours': hours,
    'tokensPerIssue': tokensPerIssue,
  };

  @override
  String toString() => 'ChosenAnalysis(agents, hours, tokensPerIssue)';
}

/// The agent program, model and effort one agent of the analysis works with.
final class ChosenAnalysisAgent {
  const ChosenAnalysisAgent({required this.name, required this.agent, required this.model, this.effort});

  factory ChosenAnalysisAgent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ChosenAnalysisAgent(
      name: members.required('name', Members.text),
      agent: members.required('agent', Members.text),
      model: members.required('model', Members.text),
      effort: members.optional('effort', Members.text),
    );
  }

  /// The agent's name, as the proposal gives it.
  final String name;

  /// An agent program the proposal offers this agent; another is refused as WorkNotAllowed.
  final String agent;

  /// Any model that is a plain name; the one offered is only the proposal.
  final String model;

  /// The effort; left out for none.
  final String? effort;

  Map<String, Object?> toJson() => {'name': name, 'agent': agent, 'model': model, 'effort': ?effort};

  @override
  String toString() => 'ChosenAnalysisAgent(name, agent, model, effort)';
}

/// A comment's text; no other member is taken.
final class CommentRequest {
  const CommentRequest({this.requestKey, required this.text});

  factory CommentRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CommentRequest(
      requestKey: members.optional('requestKey', Members.text),
      text: members.required('text', Members.text),
    );
  }

  final String? requestKey;

  /// The person's text, as they wrote it; not blank, at most 262,144 characters; the tracker may take fewer.
  final String text;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'text': text};

  @override
  String toString() => 'CommentRequest(requestKey, text)';
}

/// The one change that sets a warning right, which the person picks and confirms on the board.
final class Correction {
  const Correction({required this.kind, required this.choices});

  factory Correction.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Correction(
      kind: members.required('kind', Members.text),
      choices: members.required('choices', Members.listOf(Members.text)),
    );
  }

  /// An open name of the change; a window offers a kind it does not know as none. Known kinds are Move - the issue
  /// moved into the state picked, previewed and saved through /moves/preview and /moves as any move of it -, Priority -
  /// the story's priority set to the one picked, previewed and saved through /corrections/preview and /corrections -
  /// and Labels - a repository's labels brought to the topic labels, previewed and saved through /corrections/preview
  /// and /corrections.
  final String kind;

  /// What the person picks from, each a name a request sends back as its `choice`; a state whose name is none such is
  /// not offered. At least one for every kind but a Labels, which offers none and has it empty. For a Move, the states
  /// in the workflow's order: its open states that no work alone enters, so a correction neither closes the item nor
  /// starts work on it. They are what the window offers: a Move is judged as any move by /moves, which may move the
  /// issue into any state of the workflow, a closed one too. For a Priority, the priorities the store can hold, the
  /// highest first, each one of Highest, High, Medium, Low and Lowest.
  final List<String> choices;

  Map<String, Object?> toJson() => {'kind': kind, 'choices': choices};

  @override
  String toString() => 'Correction(kind, choices)';
}

/// A correction the person confirmed, with the digest of its preview and the versions seen, its preview's targets; it
/// names exactly one story, one issue or one repository. A repository's has no targets and sends `seen` as exactly
/// `{}`.
final class CorrectionConfirm {
  const CorrectionConfirm({
    this.requestKey,
    required this.seen,
    this.story,
    this.issue,
    this.repository,
    required this.warning,
    this.choice,
    required this.digest,
  });

  factory CorrectionConfirm.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CorrectionConfirm(
      requestKey: members.optional('requestKey', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      repository: members.optional('repository', Members.text),
      warning: members.required('warning', Members.text),
      choice: members.optional('choice', Members.text),
      digest: members.required('digest', Members.text),
    );
  }

  final String? requestKey;

  final Map<String, String> seen;

  final String? story;

  final String? issue;

  final String? repository;

  final String warning;

  /// What the person picked, as its preview was asked with; left out for a Labels.
  final String? choice;

  final String digest;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'seen': seen,
    'story': ?story,
    'issue': ?issue,
    'repository': ?repository,
    'warning': warning,
    'choice': ?choice,
    'digest': digest,
  };

  @override
  String toString() => 'CorrectionConfirm(requestKey, seen, story, issue, repository, warning, choice, digest)';
}

/// What a correction would write, and the digest its save sends back.
final class CorrectionPreview {
  const CorrectionPreview({
    required this.revision,
    required this.digest,
    required this.targets,
    required this.story,
    required this.issue,
    required this.repository,
    required this.warning,
    required this.from,
    required this.to,
    required this.calls,
  });

  factory CorrectionPreview.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CorrectionPreview(
      revision: members.required('revision', Members.text),
      digest: members.required('digest', Members.text),
      targets: members.required('targets', Members.listOf(Target.fromJson)),
      story: members.nullable('story', Members.text),
      issue: members.nullable('issue', Members.text),
      repository: members.nullable('repository', Members.text),
      warning: members.required('warning', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
      calls: members.required('calls', Members.listOf(LabelCall.fromJson)),
    );
  }

  final String revision;

  final String digest;

  /// Every item the correction changes, each once with the version it stands at. The save sends them back in `seen`.
  /// Empty for a Labels, which changes no item.
  final List<Target> targets;

  /// The story it writes, or null.
  final String? story;

  /// The issue it writes, or null.
  final String? issue;

  /// The repository whose labels it writes, or null.
  final String? repository;

  /// The kind of the warning it sets right.
  final String warning;

  /// What the item holds now of what the correction changes, empty when none is told; a Priority's warning tells none,
  /// so it is empty for one, and so is a Labels', whose calls say what changes.
  final String from;

  /// What it is written with, the choice picked; empty for a Labels, which its calls say.
  final String to;

  /// For a Labels, every call it makes on the repository's forge, in the order it makes them: each default label
  /// deleted, then each missing topic label created, then each differing one updated, each in its list's order; the
  /// repository's own labels are never named. Empty for every other kind.
  final List<LabelCall> calls;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'digest': digest,
    'targets': [for (final e1 in targets) e1.toJson()],
    'story': story,
    'issue': issue,
    'repository': repository,
    'warning': warning,
    'from': from,
    'to': to,
    'calls': [for (final e1 in calls) e1.toJson()],
  };

  @override
  String toString() =>
      'CorrectionPreview(revision, digest, targets, story, issue, repository, warning, from, to, calls)';
}

/// The correction of one warning on one story, issue or repository, with what the person picked, previewed against the
/// board as the planner reads it; it names exactly one story, one issue or one repository and carries no versions.
final class CorrectionRequest {
  const CorrectionRequest({this.story, this.issue, this.repository, required this.warning, this.choice});

  factory CorrectionRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CorrectionRequest(
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      repository: members.optional('repository', Members.text),
      warning: members.required('warning', Members.text),
      choice: members.optional('choice', Members.text),
    );
  }

  final String? story;

  final String? issue;

  final String? repository;

  /// The kind of the warning it sets right.
  final String warning;

  /// What the person picked among the correction's `choices`: a state's name for a Move, a priority for a Priority;
  /// left out for a Labels, which offers none. The planner checks it against the choices it offers and refuses any
  /// other, and a missing one, (CorrectionRefused).
  final String? choice;

  Map<String, Object?> toJson() => {
    'story': ?story,
    'issue': ?issue,
    'repository': ?repository,
    'warning': warning,
    'choice': ?choice,
  };

  @override
  String toString() => 'CorrectionRequest(story, issue, repository, warning, choice)';
}

/// The board's revision and the versions of the corrected targets after the save; a correction never writes a state, so
/// it stops no run.
final class CorrectionSaved {
  const CorrectionSaved({required this.revision, required this.versions});

  factory CorrectionSaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return CorrectionSaved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String revision;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions};

  @override
  String toString() => 'CorrectionSaved(revision, versions)';
}

/// [StoryRequest] or [StoryFromIssuesRequest].
sealed class CreateStoryRequest {
  Map<String, Object?> toJson();
}

/// The known words; a later version may add one.
abstract final class DeputyAnswer {
  static const retryStart = 'RETRY_START';
  static const offerRework = 'OFFER_REWORK';
  static const returnToWorking = 'RETURN_TO_WORKING';
  static const leave = 'LEAVE';

  static const values = [retryStart, offerRework, returnToWorking, leave];
}

/// The known words; a later version may add one.
abstract final class DeputyAnswerWord {
  static const retryStart = 'RETRY_START';
  static const offerRework = 'OFFER_REWORK';
  static const returnToWorking = 'RETURN_TO_WORKING';
  static const leave = 'LEAVE';

  static const values = [retryStart, offerRework, returnToWorking, leave];
}

/// The board's revision after the save and the new versions of what it changed.
final class EditSaved {
  const EditSaved({required this.revision, required this.versions});

  factory EditSaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return EditSaved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String revision;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions};

  @override
  String toString() => 'EditSaved(revision, versions)';
}

final class Finding {
  const Finding({required this.number, required this.severity, this.file, this.line, required this.text});

  factory Finding.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Finding(
      number: members.required('number', Members.whole),
      severity: members.required('severity', Members.text),
      file: members.optional('file', Members.text),
      line: members.optional('line', Members.whole),
      text: members.required('text', Members.text),
    );
  }

  final int number;

  /// One of [FindingSeverity], or a word this code does not know.
  final String severity;

  /// A display-only relative label, without a leading slash or backslash or any parent segment.
  final String? file;

  final int? line;

  final String text;

  Map<String, Object?> toJson() => {'number': number, 'severity': severity, 'file': ?file, 'line': ?line, 'text': text};

  @override
  String toString() => 'Finding(number, severity, file, line, text)';
}

/// The known words; a later version may add one.
abstract final class FindingSeverity {
  static const blocking = 'BLOCKING';
  static const note = 'NOTE';

  static const values = [blocking, note];
}

/// A story currently closed as completed, with the time of that close.
final class FinishedStory {
  const FinishedStory({required this.id, required this.title, required this.link, required this.closedAt});

  factory FinishedStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return FinishedStory(
      id: members.required('id', Members.text),
      title: members.required('title', Members.text),
      link: members.nullable('link', Members.text),
      closedAt: members.required('closedAt', Members.text),
    );
  }

  final String id;

  final String title;

  final String? link;

  final String closedAt;

  Map<String, Object?> toJson() => {'id': id, 'title': title, 'link': link, 'closedAt': closedAt};

  @override
  String toString() => 'FinishedStory(id, title, link, closedAt)';
}

/// A push waiting at Porelo's gate, named by its task's name within the project.
final class GatePush {
  const GatePush({this.repository, required this.name});

  factory GatePush.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return GatePush(
      repository: members.optional('repository', Members.text),
      name: members.required('name', Members.text),
    );
  }

  /// The project's repository; absent for the task's own.
  final String? repository;

  final String name;

  Map<String, Object?> toJson() => {'repository': ?repository, 'name': name};

  @override
  String toString() => 'GatePush(repository, name)';
}

final class GivenFile {
  const GivenFile({required this.name, required this.text});

  factory GivenFile.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return GivenFile(name: members.required('name', Members.text), text: members.required('text', Members.text));
  }

  /// A plain file name made from the id of an issue the task owns, with .md; a character a file name does not take, and
  /// a `.` at the id's end, is written as `-`, such as `web-12.md` for `web#12`. Two ids of one order never give one
  /// name.
  final String name;

  /// The issue's text, at most 65536 UTF-8 bytes.
  final String text;

  Map<String, Object?> toJson() => {'name': name, 'text': text};

  @override
  String toString() => 'GivenFile(name, text)';
}

final class Health {
  const Health({
    required this.status,
    required this.version,
    required this.commit,
    required this.poreloAnswers,
    this.log,
  });

  factory Health.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Health(
      status: members.required('status', Members.text),
      version: members.required('version', Members.text),
      commit: members.nullable('commit', Members.text),
      poreloAnswers: members.required('poreloAnswers', Members.flag),
      log: members.optional('log', Members.text),
    );
  }

  /// One of [HealthStatus], or a word this code does not know.
  final String status;

  /// The planner's package version, as its .deb and .rpm carry it; a snapshot built locally ends in `+local.` and the
  /// minute it was built (UTC, YYYYMMDDHHMM).
  final String version;

  /// The commit the planner was built from; null for a build without a Git checkout.
  final String? commit;

  /// Whether porelod answers the planner now; while it does not, task records, reports and reviews are unread and no
  /// task's call is let through. Always false in the mock mode.
  final bool poreloAnswers;

  /// The planner's log file, an absolute path; absent where it keeps none, as in the mock mode.
  final String? log;

  Map<String, Object?> toJson() => {
    'status': status,
    'version': version,
    'commit': commit,
    'poreloAnswers': poreloAnswers,
    'log': ?log,
  };

  @override
  String toString() => 'Health(status, version, commit, poreloAnswers, log)';
}

/// The known words; a later version may add one.
abstract final class HealthStatus {
  static const up = 'UP';

  static const values = [up];
}

/// The forge's own answer to a call that was refused, word for word: its message and further words joined by a
/// semicolon and a blank, with any token removed and control characters escaped, at most 4096 bytes in UTF-8.
final class HeldAnswer {
  const HeldAnswer({required this.status, required this.text, this.requestId});

  factory HeldAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldAnswer(
      status: members.required('status', Members.whole),
      text: members.required('text', Members.text),
      requestId: members.optional('requestId', Members.text),
    );
  }

  /// The HTTP status the forge answered with; 0 when it answered none.
  final int status;

  /// The forge's words; empty when it gave none.
  final String text;

  /// The id the forge gave the request, for its support; absent when it gave none.
  final String? requestId;

  Map<String, Object?> toJson() => {'status': status, 'text': text, 'requestId': ?requestId};

  @override
  String toString() => 'HeldAnswer(status, text, requestId)';
}

/// One field of one item a held save would change: the value it would write, and the value the tracker held at the
/// planner's last read of the board. `now` and `nowAt` are both absent when the item was never read or the store tells
/// no time of its read, and for a value the board does not hold, such as an item's text; `nowUnset` and `nowAt` tell a
/// value read and empty.
final class HeldChange {
  const HeldChange({
    required this.target,
    required this.field,
    this.now,
    this.nowUnset,
    this.nowAt,
    this.saved,
    this.movesBack,
  });

  factory HeldChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldChange(
      target: members.required('target', Members.text),
      field: members.required('field', Members.text),
      now: members.optional('now', Members.text),
      nowUnset: members.optional('nowUnset', Members.flag),
      nowAt: members.optional('nowAt', Members.text),
      saved: members.optional('saved', Members.text),
      movesBack: members.optional('movesBack', Members.flag),
    );
  }

  /// The issue or story the field belongs to, by its id.
  final String target;

  /// The field by the name its item carries it under on the board (state, worker, priority, size, title, labels,
  /// blockedBy, issues, and plan, an issue's field Plan, which a save clears with no saved value), or for a value the
  /// board does not hold by its own name (reason, estimateMinutes, rank, a text part such as whatMustBeTrue, and
  /// attachment). An attachment is told by its file's name, one change for each file: in saved for a file the save
  /// adds, and in now, with no saved value, for a file it removes; where no board was read, a removal has neither. An
  /// issue's or a story's own section is told as `section:` and its heading. A rename also gives `heading:` and its
  /// original heading, with the new heading in saved. A loose paragraph gives `paragraph:` and its exact original text,
  /// with its replacement in saved or no saved value for a removal.
  final String field;

  /// The value at the planner's last read; a list joined by a comma and a blank. Absent when not known or read empty.
  final String? now;

  /// True when the value was read and empty; absent otherwise.
  final bool? nowUnset;

  /// When the board holding `now` was read, in UTC; present exactly when `now` or `nowUnset` is.
  final String? nowAt;

  /// The value the save would write; a list joined by a comma and a blank. Absent when the save removes or empties the
  /// value.
  final String? saved;

  /// True for an issue's state change when the issue changed since the save was judged and its state at the planner's
  /// last read, `now`, stands later in the workflow's order than `saved`, so that sending the save again would set the
  /// issue back; absent otherwise, and for every other field.
  final bool? movesBack;

  Map<String, Object?> toJson() => {
    'target': target,
    'field': field,
    'now': ?now,
    'nowUnset': ?nowUnset,
    'nowAt': ?nowAt,
    'saved': ?saved,
    'movesBack': ?movesBack,
  };

  @override
  String toString() => 'HeldChange(target, field, now, nowUnset, nowAt, saved, movesBack)';
}

/// One command of a held save, told by its kind, its target and where it stands; what it would change is in its save's
/// `changes`.
final class HeldCommand {
  const HeldCommand({
    required this.id,
    required this.kind,
    required this.target,
    required this.state,
    required this.reason,
    this.ending,
    this.failure,
    required this.subject,
    this.creates,
  });

  factory HeldCommand.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldCommand(
      id: members.required('id', Members.text),
      kind: members.required('kind', Members.text),
      target: members.required('target', Members.text),
      state: members.required('state', Members.text),
      reason: members.required('reason', Members.text),
      ending: members.optional('ending', Members.text),
      failure: members.optional('failure', Members.text),
      subject: members.required('subject', Members.text),
      creates: members.optional('creates', HeldCreate.fromJson),
    );
  }

  /// The command's id, its group's id and its place in the group.
  final String id;

  /// What the command writes: WRITE a move's states, workers, priorities and reasons; SET_FIELDS an issue's fields;
  /// SET_TEXT an item's title and text; SET_BLOCKERS an issue's blockers; SET_STORY_ISSUES a story's issues;
  /// CORRECT_LABELS a repository's labels; COMMENT a comment; CREATE_ISSUE, CREATE_IDEA and CREATE_STORY a new item;
  /// ADD_UNLISTED an issue made outside the project.
  ///
  /// One of [HeldCommandKind], or a word this code does not know.
  final String kind;

  /// The issue or story the command writes, or for CORRECT_LABELS and a new item the repository it writes to, by its
  /// name.
  final String target;

  /// QUEUED waits for the commands before it; DONE is written; REFUSED was refused by the store before it wrote
  /// anything; HELD may stand in part, or waits behind a command that does.
  ///
  /// One of [HeldCommandState], or a word this code does not know.
  final String state;

  /// Why the command is refused or held, as the store's refusal of that name; NotOffered for a failure that is none of
  /// them, NONE for a command queued or done.
  ///
  /// One of [HeldCommandReason], or a word this code does not know.
  final String reason;

  /// How the command itself ended: SAVED for one DONE; UNKNOWN for one that may have been written and is being looked
  /// up; NOT_SENT for one never sent, as behind another; REFUSED or HELD otherwise.
  ///
  /// One of [SaveEnding], or a word this code does not know.
  final String? ending;

  /// The kind of a failure the planner did not foresee, by its class alone, absent for any other reason; its words
  /// stand in the planner's log with the save's id.
  final String? failure;

  /// What the reason is about, cleaned as every refusal's words are: at most 256 characters, no control, format,
  /// private-use, unassigned or separator character and no blank that shows as nothing; empty when the reason names
  /// nothing or its words were not clean.
  final String subject;

  /// What the command makes, present only for a CREATE_ISSUE, CREATE_IDEA or CREATE_STORY not yet written whose titles
  /// are all clean; the kind of item comes from `kind` and its repository from `target`.
  final HeldCreate? creates;

  Map<String, Object?> toJson() => {
    'id': id,
    'kind': kind,
    'target': target,
    'state': state,
    'reason': reason,
    'ending': ?ending,
    'failure': ?failure,
    'subject': subject,
    'creates': ?creates?.toJson(),
  };

  @override
  String toString() => 'HeldCommand(id, kind, target, state, reason, ending, failure, subject, creates)';
}

/// The known words; a later version may add one.
abstract final class HeldCommandKind {
  static const write = 'WRITE';
  static const setFields = 'SET_FIELDS';
  static const setText = 'SET_TEXT';
  static const setBlockers = 'SET_BLOCKERS';
  static const setStoryIssues = 'SET_STORY_ISSUES';
  static const correctLabels = 'CORRECT_LABELS';
  static const comment = 'COMMENT';
  static const createIssue = 'CREATE_ISSUE';
  static const createIdea = 'CREATE_IDEA';
  static const createStory = 'CREATE_STORY';
  static const addUnlisted = 'ADD_UNLISTED';

  static const values = [
    write,
    setFields,
    setText,
    setBlockers,
    setStoryIssues,
    correctLabels,
    comment,
    createIssue,
    createIdea,
    createStory,
    addUnlisted,
  ];
}

/// The known words; a later version may add one.
abstract final class HeldCommandReason {
  static const none = 'NONE';
  static const noSuchStory = 'NoSuchStory';
  static const noSuchIssue = 'NoSuchIssue';
  static const workflowMissing = 'WorkflowMissing';
  static const credentialRefused = 'CredentialRefused';
  static const noForgeAccess = 'NoForgeAccess';
  static const vaultLocked = 'VaultLocked';
  static const unreachable = 'Unreachable';
  static const unreadable = 'Unreadable';
  static const itemsDirectoryRefused = 'ItemsDirectoryRefused';
  static const staleRevision = 'StaleRevision';
  static const changed = 'Changed';
  static const basisIncomplete = 'BasisIncomplete';
  static const notSavable = 'NotSavable';
  static const inStory = 'InStory';
  static const busy = 'Busy';
  static const partlySaved = 'PartlySaved';
  static const labelsNotKept = 'LabelsNotKept';
  static const notOffered = 'NotOffered';

  static const values = [
    none,
    noSuchStory,
    noSuchIssue,
    workflowMissing,
    credentialRefused,
    noForgeAccess,
    vaultLocked,
    unreachable,
    unreadable,
    itemsDirectoryRefused,
    staleRevision,
    changed,
    basisIncomplete,
    notSavable,
    inStory,
    busy,
    partlySaved,
    labelsNotKept,
    notOffered,
  ];
}

/// The known words; a later version may add one.
abstract final class HeldCommandState {
  static const queued = 'QUEUED';
  static const done = 'DONE';
  static const refused = 'REFUSED';
  static const held = 'HELD';

  static const values = [queued, done, refused, held];
}

/// What a held command that makes a new item makes: its title, the titles of the issues made with it, whether the
/// tracker told how its last try ended, and the one item that already stands under its title. Every title is the
/// person's own text, cleaned as a subject is, shown as plain text.
final class HeldCreate {
  const HeldCreate({required this.title, this.issues, required this.outcomeKnown, this.standing});

  factory HeldCreate.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldCreate(
      title: members.required('title', Members.text),
      issues: members.optional('issues', Members.listOf(Members.text)),
      outcomeKnown: members.required('outcomeKnown', Members.flag),
      standing: members.optional('standing', HeldStanding.fromJson),
    );
  }

  /// The new issue's or story's title.
  final String title;

  /// For CREATE_IDEA, the titles of the new issues made with the story, in their order; absent otherwise.
  final List<String>? issues;

  /// False when the command is the one the save's last try held, that try ended without the tracker saying whether it
  /// wrote, and the save is a window's of this source, so the item may already stand; true otherwise, as for a command
  /// still waiting behind it, which was never sent.
  final bool outcomeKnown;

  /// The one item of the board, or open issue of the project's repositories outside it, that has the title in the
  /// target repository, whenever it was made; absent while the outcome is known, when the board holds none or more than
  /// one, or when the board shown is not the target's.
  final HeldStanding? standing;

  Map<String, Object?> toJson() => {
    'title': title,
    'issues': ?issues,
    'outcomeKnown': outcomeKnown,
    'standing': ?standing?.toJson(),
  };

  @override
  String toString() => 'HeldCreate(title, issues, outcomeKnown, standing)';
}

/// One group of a run's work the plan holds back: it is offered by itself once the plan places it to start, with the
/// settings the person chose. An offer whose Start is in flight is never held back, and a started task is never stopped
/// by a placement.
final class HeldGroup {
  const HeldGroup({required this.group, required this.lane, required this.task, this.reason, this.reasonText});

  factory HeldGroup.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldGroup(
      group: members.required('group', Members.text),
      lane: members.required('lane', Members.text),
      task: members.required('task', PlanningStartTask.fromJson),
      reason: members.optional('reason', Members.text),
      reasonText: members.optional('reasonText', Members.text),
    );
  }

  /// The plan's name of the group; the repository for an offer of no group, a reading, a rework or one the person
  /// pressed for, that its plan's usage bound holds back, and for every offer of a plan that cannot be read now.
  final String group;

  /// The lane the group runs in; empty where the plan places no group of it.
  final String lane;

  final PlanningStartTask task;

  /// Why the group waits, by its placement's code, such as LANE_BUSY (another group, or a task Porelo's restart took
  /// and that may come back, works in its lane), PLAN_USAGE_REACHED (a usage bound of its plan is reached, which keeps
  /// a reading, a rework and an offer the person pressed for too) or NOT_PLACED (the plan does not place it yet, or
  /// cannot be read now, which keeps every offer of it); a code not known is shown by its text. Absent where the plan
  /// places the group to start and only the plan's own reasons (`planHeld`) keep it.
  final String? reason;

  /// The reason in words, present with `reason`.
  final String? reasonText;

  Map<String, Object?> toJson() => {
    'group': group,
    'lane': lane,
    'task': task.toJson(),
    'reason': ?reason,
    'reasonText': ?reasonText,
  };

  @override
  String toString() => 'HeldGroup(group, lane, task, reason, reasonText)';
}

/// An open issue of the story no task of the proposal names, since the board holds it back. A warning holds it back
/// from every work; a blocker or a wait not done only from the building work, the one that builds and pushes and takes
/// work from the backlog state, so analysis, estimation and every other work take it.
final class HeldIssue {
  const HeldIssue({required this.issue, required this.reason});

  factory HeldIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldIssue(issue: members.required('issue', Members.text), reason: members.required('reason', Members.text));
  }

  final String issue;

  /// Why, in the words of its warnings, of its id that names two issues, of the blockers it waits on, or of a held
  /// parent above it, named as "it stands under" the parent followed by the parent's own reason.
  final String reason;

  Map<String, Object?> toJson() => {'issue': issue, 'reason': reason};

  @override
  String toString() => 'HeldIssue(issue, reason)';
}

/// How one command of a try over several ended.
final class HeldOutcome {
  const HeldOutcome({required this.command, required this.target, required this.ending});

  factory HeldOutcome.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldOutcome(
      command: members.required('command', Members.text),
      target: members.required('target', Members.text),
      ending: members.required('ending', Members.text),
    );
  }

  /// The command's id, as its save's `commands` names it.
  final String command;

  /// What the command writes, as a command's `target` names it.
  final String target;

  /// One of [SaveEnding], or a word this code does not know.
  final String ending;

  Map<String, Object?> toJson() => {'command': command, 'target': target, 'ending': ending};

  @override
  String toString() => 'HeldOutcome(command, target, ending)';
}

/// One save the outbox keeps for the person, a group of commands not written whole: refused by the store before it
/// wrote, or held after a command that may stand in part. Every group can be dropped; one that is `resendable` can also
/// be resent. Groups each of whose one command not yet written makes exactly one change, to the same field of the same
/// item and the same value, with the same settledByMaker and earlier flags, repository and branch, fold into one line,
/// told by its newest group: its id, reason, changes, commands and flags, with the tries of every group folded. A group
/// with more than one command not yet written, or whose one command makes no change or more than one, stays a line of
/// its own.
final class HeldSave {
  const HeldSave({
    required this.id,
    required this.saves,
    required this.reason,
    this.ending,
    this.matches,
    required this.changes,
    this.answer,
    required this.tries,
    required this.settledByMaker,
    required this.earlier,
    required this.resendable,
    this.repository,
    this.branch,
    required this.commands,
  });

  factory HeldSave.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldSave(
      id: members.required('id', Members.text),
      saves: members.required('saves', Members.listOf(Members.text)),
      reason: members.required('reason', Members.text),
      ending: members.optional('ending', Members.text),
      matches: members.optional('matches', Members.listOf(Members.text)),
      changes: members.required('changes', Members.listOf(HeldChange.fromJson)),
      answer: members.optional('answer', HeldAnswer.fromJson),
      tries: members.required('tries', Members.listOf(HeldTry.fromJson)),
      settledByMaker: members.required('settledByMaker', Members.flag),
      earlier: members.required('earlier', Members.flag),
      resendable: members.required('resendable', Members.flag),
      repository: members.optional('repository', Members.text),
      branch: members.optional('branch', Members.text),
      commands: members.required('commands', Members.listOf(HeldCommand.fromJson)),
    );
  }

  final String id;

  /// Every group folded into the line, oldest first, its `id` last; the one group alone when nothing folds with it.
  final List<String> saves;

  /// Why the save is held, in one plain sentence of the planner's fixed words for the reason of its first command
  /// refused or held, naming what the reason is about where there is something.
  final String reason;

  /// How the save stands: REFUSED when nothing of what is listed was written; UNKNOWN when it may have been written and
  /// the planner reads the board again by itself to tell, so a person need not decide yet; HELD when a person has to
  /// decide. Absent from a planner that does not tell it; `reason` says the same in words.
  ///
  /// One of [SaveEnding], or a word this code does not know.
  final String? ending;

  /// The items on the tracker that read like what the save makes, by their references, where the planner cannot tell
  /// whether one of them is the save's own; absent when it names none.
  final List<String>? matches;

  /// What the save would change, for every command of it not yet written, in their order: one line per field of an
  /// item. Empty when its commands change no field the board names, as a comment, a new item or a repository's labels
  /// do.
  final List<HeldChange> changes;

  /// The forge's answer to the save's last try, as that try keeps it; absent when the last try kept none, as for a
  /// refusal the planner made itself, or when the save has no try.
  final HeldAnswer? answer;

  /// The tries of the save that ended refused or held, oldest first, each kept with its time, how it ended, why and the
  /// forge's answer: at most the newest 100 of each command, at most the newest 1000 in all, the older left out. Empty
  /// for a save kept before its tries were.
  final List<HeldTry> tries;

  /// Whether whoever made the group settles it, so that it is not sent again through this list; `resendable` is then
  /// false.
  final bool settledByMaker;

  /// Whether the group was kept from another repository or branch the project named before; it is never run against
  /// this one, so it can be dropped but not resent.
  final bool earlier;

  /// Whether the group can be sent again by `resendSave`: false for one its maker settles, for one kept from another
  /// source, and for a text the store refused as not savable for its own words, which sent again could never pass. A
  /// window offers Resend only when true.
  final bool resendable;

  /// The clone URL of the repository the group was to be written to; present only when `earlier`.
  final String? repository;

  /// The branch the group was to be written to; present only when `earlier` and that source named a branch.
  final String? branch;

  /// Every command of the group in its order, those already written included, each with its own `state` and `ending`;
  /// what is still to be saved are those not DONE.
  final List<HeldCommand> commands;

  Map<String, Object?> toJson() => {
    'id': id,
    'saves': saves,
    'reason': reason,
    'ending': ?ending,
    'matches': ?matches,
    'changes': [for (final e1 in changes) e1.toJson()],
    'answer': ?answer?.toJson(),
    'tries': [for (final e1 in tries) e1.toJson()],
    'settledByMaker': settledByMaker,
    'earlier': earlier,
    'resendable': resendable,
    'repository': ?repository,
    'branch': ?branch,
    'commands': [for (final e1 in commands) e1.toJson()],
  };

  @override
  String toString() =>
      'HeldSave(id, saves, reason, ending, matches, changes, answer, tries, settledByMaker, earlier, resendable, repository, branch, commands)';
}

/// The saves the project's outbox keeps refused or held for the person, as `GET /projects/{project}/saves` answers
/// them.
final class HeldSaveList {
  const HeldSaveList({required this.saves});

  factory HeldSaveList.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldSaveList(saves: members.required('saves', Members.listOf(HeldSave.fromJson)));
  }

  /// Every held save, in line order; empty when none is held.
  final List<HeldSave> saves;

  Map<String, Object?> toJson() => {
    'saves': [for (final e1 in saves) e1.toJson()],
  };

  @override
  String toString() => 'HeldSaveList(saves)';
}

/// An item that already stands under a held create's title.
final class HeldStanding {
  const HeldStanding({required this.id, required this.title, this.link});

  factory HeldStanding.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldStanding(
      id: members.required('id', Members.text),
      title: members.required('title', Members.text),
      link: members.optional('link', Members.text),
    );
  }

  /// The item's id, as the board names its issues and stories.
  final String id;

  final String title;

  /// The item on the tracker; absent for an item of a store that keeps no link, as a local directory.
  final String? link;

  Map<String, Object?> toJson() => {'id': id, 'title': title, 'link': ?link};

  @override
  String toString() => 'HeldStanding(id, title, link)';
}

/// One try of a held save that ended refused or held.
final class HeldTry {
  const HeldTry({required this.at, required this.result, required this.reason, this.answer, this.outcomes});

  factory HeldTry.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return HeldTry(
      at: members.required('at', Members.text),
      result: members.required('result', Members.text),
      reason: members.required('reason', Members.text),
      answer: members.optional('answer', HeldAnswer.fromJson),
      outcomes: members.optional('outcomes', Members.listOf(HeldOutcome.fromJson)),
    );
  }

  /// When the try ended, in UTC.
  final String at;

  /// REFUSED when the store refused it before it wrote anything; HELD when it may stand in part.
  ///
  /// One of [HeldTryResult], or a word this code does not know.
  final String result;

  /// Why the try ended so, in one plain sentence of the planner's fixed words, as a save's `reason` is.
  final String reason;

  /// The forge's answer to the try; absent when it gave none.
  final HeldAnswer? answer;

  /// How each command of the try ended, for one call over several commands that failed whole; absent for a try of one
  /// command.
  final List<HeldOutcome>? outcomes;

  Map<String, Object?> toJson() => {
    'at': at,
    'result': result,
    'reason': reason,
    'answer': ?answer?.toJson(),
    if (outcomes case final v1?) 'outcomes': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'HeldTry(at, result, reason, answer, outcomes)';
}

/// The known words; a later version may add one.
abstract final class HeldTryResult {
  static const refused = 'REFUSED';
  static const held = 'HELD';

  static const values = [refused, held];
}

/// The idea format, as a new story carries it: one story and an issue in each repository it concerns, each repository
/// named once, or the story alone. One line means no control character or line break (U+0000 to U+001F, U+007F to
/// U+009F, U+2028, U+2029); the spaces around a title, gain or test are dropped, and lengths count code points.
final class Idea {
  const Idea({required this.story, required this.issues});

  factory Idea.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Idea(
      story: members.required('story', IdeaStory.fromJson),
      issues: members.required('issues', Members.listOf(IdeaIssue.fromJson)),
    );
  }

  final IdeaStory story;

  /// The story's new issues, in its order; empty for a story made without an issue, and never left out.
  final List<IdeaIssue> issues;

  Map<String, Object?> toJson() => {
    'story': story.toJson(),
    'issues': [for (final e1 in issues) e1.toJson()],
  };

  @override
  String toString() => 'Idea(story, issues)';
}

/// One issue of the idea, saved in the workflow's first state in its repository.
final class IdeaIssue {
  const IdeaIssue({
    required this.repository,
    required this.title,
    required this.mustBeTrue,
    this.size,
    required this.worker,
  });

  factory IdeaIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IdeaIssue(
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      mustBeTrue: members.required('mustBeTrue', Members.text),
      size: members.optional('size', Members.text),
      worker: members.required('worker', Members.text),
    );
  }

  /// One of the project's repositories, named by no other issue of the idea.
  final String repository;

  /// One line.
  final String title;

  /// The paragraph the issue's file opens with; not blank.
  final String mustBeTrue;

  /// One of [Size], or a word this code does not know.
  final String? size;

  /// Who works the issue, as the person chose it.
  ///
  /// One of [IdeaWorker], or a word this code does not know.
  final String worker;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'title': title,
    'mustBeTrue': mustBeTrue,
    'size': ?size,
    'worker': worker,
  };

  @override
  String toString() => 'IdeaIssue(repository, title, mustBeTrue, size, worker)';
}

/// A new story's title, what a user gains, its test and its priority, saved in the project's own repository; its state
/// is the one the request that carries it gives it: the workflow's first state for an idea, its issues' for a story
/// over issues that stand.
final class IdeaStory {
  const IdeaStory({required this.title, required this.gain, required this.test, required this.priority});

  factory IdeaStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IdeaStory(
      title: members.required('title', Members.text),
      gain: members.required('gain', Members.text),
      test: members.required('test', Members.text),
      priority: members.required('priority', Members.text),
    );
  }

  /// One line.
  final String title;

  /// What a user gains, one line.
  final String gain;

  /// How a person sees it work, one line.
  final String test;

  /// One of [Priority], or a word this code does not know.
  final String priority;

  Map<String, Object?> toJson() => {'title': title, 'gain': gain, 'test': test, 'priority': priority};

  @override
  String toString() => 'IdeaStory(title, gain, test, priority)';
}

/// The known words; a later version may add one.
abstract final class IdeaWorker {
  static const agent = 'Agent';
  static const manual = 'Manual';

  static const values = [agent, manual];
}

/// Whether this computer, the WSL distribution on Windows, has what plans need, as Porelo reads it. READY, the Matrix
/// homeserver is installed: the planner makes plans. HOMESERVER_REMOVING, it is being removed: plans are read and go on
/// until it is gone, and no draft is released. HOMESERVER_MISSING, it is not installed, or not completely: a story's
/// tasks run one after the other with no plan, whatever else is installed. UNREADABLE names why it cannot be read: the
/// planner then makes no plan write and the board still reads and moves. The mock mode answers READY.
final class Installation {
  const Installation({required this.kind, this.reason});

  factory Installation.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Installation(kind: members.required('kind', Members.text), reason: members.optional('reason', Members.text));
  }

  /// One of [InstallationKind], or a word this code does not know.
  final String kind;

  /// Under UNREADABLE, why the installation cannot be read.
  final String? reason;

  Map<String, Object?> toJson() => {'kind': kind, 'reason': ?reason};

  @override
  String toString() => 'Installation(kind, reason)';
}

/// The known words; a later version may add one.
abstract final class InstallationKind {
  static const ready = 'READY';
  static const homeserverRemoving = 'HOMESERVER_REMOVING';
  static const homeserverMissing = 'HOMESERVER_MISSING';
  static const unreadable = 'UNREADABLE';

  static const values = [ready, homeserverRemoving, homeserverMissing, unreadable];
}

/// One issue on the board. Two issues share an id only when each carries the warning IdTwice; neither is then worked,
/// moved or edited, and a read of the issue by that id answers NoSuchIssue.
final class Issue {
  const Issue({
    required this.version,
    required this.id,
    required this.sortKey,
    required this.shortName,
    required this.repository,
    required this.title,
    required this.state,
    required this.stateSince,
    required this.size,
    this.priority,
    required this.labels,
    required this.minutesLeft,
    required this.blockedBy,
    required this.waitsOn,
    required this.parent,
    required this.link,
    required this.worker,
    required this.warnings,
  });

  factory Issue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Issue(
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      sortKey: members.required('sortKey', Members.text),
      shortName: members.required('shortName', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      stateSince: members.nullable('stateSince', Members.text),
      size: members.nullable('size', Members.text),
      priority: members.optional('priority', Members.text),
      labels: members.required('labels', Members.listOf(Members.text)),
      minutesLeft: members.nullable('minutesLeft', Members.fraction),
      blockedBy: members.required('blockedBy', Members.listOf(Members.text)),
      waitsOn: members.required('waitsOn', Members.listOf(Wait.fromJson)),
      parent: members.nullable('parent', Members.text),
      link: members.nullable('link', Members.text),
      worker: members.required('worker', Members.text),
      warnings: members.required('warnings', Members.listOf(ItemWarning.fromJson)),
    );
  }

  final String version;

  final String id;

  final String sortKey;

  final String shortName;

  final String repository;

  final String title;

  /// One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board
  /// shows in a column of its own at its end named after the value.
  final String state;

  /// When the issue entered its state, from its store: the time of the project's Status value on GitHub. Null when its
  /// store cannot tell, as the Git and local stores cannot, never the time it was read, a file's time or a guess.
  final String? stateSince;

  /// The issue's size, or null when it has none.
  final String? size;

  /// The issue's priority, Highest to Lowest; absent when the store holds none, or one outside them, which the issue's
  /// warnings then name.
  final String? priority;

  final List<String> labels;

  /// For an issue left to build, the minutes expected of it less those its work took so far, never below zero; what it
  /// took is its Minutes field as the store holds it. Expected is its estimate; without one, the median minutes of the
  /// finished issues of its size in its repository, from at least five of them; with fewer, that median over every
  /// repository, from at least five; with fewer still, the project's starting figure for the size. Null when it is not
  /// left to build or nothing gives an expectation.
  final double? minutesLeft;

  /// The issues of the board blocking it.
  final List<String> blockedBy;

  /// The issues blocking it that the board does not hold, such as those of a repository outside the project. No
  /// building work is offered for it while any of them, or any of its board blockers, is not done; analysis, estimation
  /// and every other work take it like any other. A board blocker is done once it stands in the review state or in a
  /// closed state, and holds again once it is back in rework; a wait outside the board is done only once its tracker
  /// closed it. Work already started goes on. Empty when there are none.
  final List<Wait> waitsOn;

  /// The issue this one is a sub-issue of, or null.
  final String? parent;

  /// The issue's web page, or null when it has none.
  final String? link;

  /// Who works it. A head that names none is worked by an agent; a sub-issue is worked as its parent is.
  ///
  /// One of [IssueWorker], or a word this code does not know.
  final String worker;

  /// What the store could not read in the issue, which the board shows beside it; empty when nothing. The issue is
  /// never left out for it.
  final List<ItemWarning> warnings;

  Map<String, Object?> toJson() => {
    'version': version,
    'id': id,
    'sortKey': sortKey,
    'shortName': shortName,
    'repository': repository,
    'title': title,
    'state': state,
    'stateSince': stateSince,
    'size': size,
    'priority': ?priority,
    'labels': labels,
    'minutesLeft': minutesLeft,
    'blockedBy': blockedBy,
    'waitsOn': [for (final e1 in waitsOn) e1.toJson()],
    'parent': parent,
    'link': link,
    'worker': worker,
    'warnings': [for (final e1 in warnings) e1.toJson()],
  };

  @override
  String toString() =>
      'Issue(version, id, sortKey, shortName, repository, title, state, stateSince, size, priority, labels, minutesLeft, blockedBy, waitsOn, parent, link, worker, warnings)';
}

/// The new issue's id, the board's revision after the save and the new versions of the issue and its named story.
final class IssueAdded {
  const IssueAdded({required this.id, required this.revision, required this.versions, this.raised});

  factory IssueAdded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueAdded(
      id: members.required('id', Members.text),
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
      raised: members.optional('raised', Members.listOf(Members.text)),
    );
  }

  final String id;

  final String revision;

  final Map<String, String> versions;

  /// The stories raised with the new issue in the same save; absent when none was.
  final List<String>? raised;

  Map<String, Object?> toJson() => {'id': id, 'revision': revision, 'versions': versions, 'raised': ?raised};

  @override
  String toString() => 'IssueAdded(id, revision, versions, raised)';
}

/// A deputy's answer to an issue that asked.
final class IssueAnswered {
  const IssueAnswered({
    required this.answer,
    required this.plan,
    required this.at,
    required this.reason,
    required this.askedFor,
  });

  factory IssueAnswered.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueAnswered(
      answer: members.required('answer', Members.text),
      plan: members.required('plan', Members.text),
      at: members.required('at', Members.text),
      reason: members.required('reason', Members.text),
      askedFor: members.required('askedFor', Members.text),
    );
  }

  /// One of [DeputyAnswerWord], or a word this code does not know.
  final String answer;

  /// The plan whose deputy answered.
  final String plan;

  final String at;

  /// The deputy's own words for why.
  final String reason;

  /// The reason the issue had asked for, one of the values of `attention`.
  final String askedFor;

  Map<String, Object?> toJson() => {'answer': answer, 'plan': plan, 'at': at, 'reason': reason, 'askedFor': askedFor};

  @override
  String toString() => 'IssueAnswered(answer, plan, at, reason, askedFor)';
}

/// One issue with its text and sub-issues.
final class IssueDetail {
  const IssueDetail({
    required this.version,
    required this.id,
    required this.shortName,
    required this.repository,
    required this.title,
    required this.state,
    required this.stateSince,
    required this.size,
    this.priority,
    required this.labels,
    required this.minutesLeft,
    required this.blockedBy,
    required this.waitsOn,
    required this.parent,
    required this.link,
    required this.worker,
    required this.warnings,
    required this.text,
    required this.textFormat,
    required this.subIssues,
    this.whatMustBeTrue,
    required this.attachments,
  });

  factory IssueDetail.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueDetail(
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      shortName: members.required('shortName', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      stateSince: members.nullable('stateSince', Members.text),
      size: members.nullable('size', Members.text),
      priority: members.optional('priority', Members.text),
      labels: members.required('labels', Members.listOf(Members.text)),
      minutesLeft: members.nullable('minutesLeft', Members.fraction),
      blockedBy: members.required('blockedBy', Members.listOf(Members.text)),
      waitsOn: members.required('waitsOn', Members.listOf(Wait.fromJson)),
      parent: members.nullable('parent', Members.text),
      link: members.nullable('link', Members.text),
      worker: members.required('worker', Members.text),
      warnings: members.required('warnings', Members.listOf(ItemWarning.fromJson)),
      text: members.required('text', Members.text),
      textFormat: members.required('textFormat', Members.text),
      subIssues: members.required('subIssues', Members.listOf(Members.text)),
      whatMustBeTrue: members.optional('whatMustBeTrue', Members.text),
      attachments: members.required('attachments', Members.listOf(Attachment.fromJson)),
    );
  }

  final String version;

  final String id;

  final String shortName;

  final String repository;

  final String title;

  /// One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board
  /// shows in a column of its own at its end named after the value.
  final String state;

  /// When the issue entered its state, from its store: the time of the project's Status value on GitHub. Null when its
  /// store cannot tell, as the Git and local stores cannot, never the time it was read, a file's time or a guess.
  final String? stateSince;

  /// The issue's size, or null when it has none.
  final String? size;

  /// The issue's priority, Highest to Lowest; absent when the store holds none, or one outside them, which the issue's
  /// warnings then name.
  final String? priority;

  final List<String> labels;

  /// For an issue left to build, the minutes expected of it less those its work took so far, never below zero; what it
  /// took is its Minutes field as the store holds it. Expected is its estimate; without one, the median minutes of the
  /// finished issues of its size in its repository, from at least five of them; with fewer, that median over every
  /// repository, from at least five; with fewer still, the project's starting figure for the size. Null when it is not
  /// left to build or nothing gives an expectation.
  final double? minutesLeft;

  /// The issues of the board blocking it.
  final List<String> blockedBy;

  /// The issues blocking it that the board does not hold, such as those of a repository outside the project. No
  /// building work is offered for it while any of them, or any of its board blockers, is not done; analysis, estimation
  /// and every other work take it like any other. A board blocker is done once it stands in the review state or in a
  /// closed state, and holds again once it is back in rework; a wait outside the board is done only once its tracker
  /// closed it. Work already started goes on. Empty when there are none.
  final List<Wait> waitsOn;

  /// The issue this one is a sub-issue of, or null.
  final String? parent;

  /// The issue's web page, or null when it has none.
  final String? link;

  /// Who works it. A head that names none is worked by an agent; a sub-issue is worked as its parent is.
  ///
  /// One of [IssueDetailWorker], or a word this code does not know.
  final String worker;

  /// What the store could not read in the issue, which the board shows beside it; empty when nothing. The issue is
  /// never left out for it.
  final List<ItemWarning> warnings;

  /// The issue's text.
  final String text;

  final String textFormat;

  final List<String> subIssues;

  /// The issue's What must be true paragraph; absent when the text has none.
  final String? whatMustBeTrue;

  /// The files attached to the issue, those of its section Attachments first and then those linked elsewhere in its
  /// text, each in the text's order; empty when there are none, and on a board that takes no attachments.
  final List<Attachment> attachments;

  Map<String, Object?> toJson() => {
    'version': version,
    'id': id,
    'shortName': shortName,
    'repository': repository,
    'title': title,
    'state': state,
    'stateSince': stateSince,
    'size': size,
    'priority': ?priority,
    'labels': labels,
    'minutesLeft': minutesLeft,
    'blockedBy': blockedBy,
    'waitsOn': [for (final e1 in waitsOn) e1.toJson()],
    'parent': parent,
    'link': link,
    'worker': worker,
    'warnings': [for (final e1 in warnings) e1.toJson()],
    'text': text,
    'textFormat': textFormat,
    'subIssues': subIssues,
    'whatMustBeTrue': ?whatMustBeTrue,
    'attachments': [for (final e1 in attachments) e1.toJson()],
  };

  @override
  String toString() =>
      'IssueDetail(version, id, shortName, repository, title, state, stateSince, size, priority, labels, minutesLeft, blockedBy, waitsOn, parent, link, worker, warnings, text, textFormat, subIssues, whatMustBeTrue, attachments)';
}

/// The known words; a later version may add one.
abstract final class IssueDetailWorker {
  static const agent = 'AGENT';
  static const manual = 'MANUAL';

  static const values = [agent, manual];
}

/// An issue's fields to set, with the versions seen; its target is the issue. A member left out stays as it is, null
/// clears it where the issue may be without it, and no other member is taken.
final class IssueFieldsRequest {
  const IssueFieldsRequest({
    this.requestKey,
    this.size,
    this.estimateMinutes,
    this.priority,
    this.rank,
    required this.seen,
  });

  factory IssueFieldsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueFieldsRequest(
      requestKey: members.optional('requestKey', Members.text),
      size: members.given('size', Members.text),
      estimateMinutes: members.given('estimateMinutes', Members.whole),
      priority: members.optional('priority', Members.text),
      rank: members.given('rank', Members.whole),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  /// The issue's size, XS to XL; null clears it.
  final Given<String>? size;

  /// The issue's estimate in minutes; null clears it.
  final Given<int>? estimateMinutes;

  /// One of [Priority], or a word this code does not know.
  final String? priority;

  /// The issue's order within its priority, the lowest first; null clears it.
  final Given<int>? rank;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    if (size case final v1?) 'size': v1.value,
    if (estimateMinutes case final v1?) 'estimateMinutes': v1.value,
    'priority': ?priority,
    if (rank case final v1?) 'rank': v1.value,
    'seen': seen,
  };

  @override
  String toString() => 'IssueFieldsRequest(requestKey, size, estimateMinutes, priority, rank, seen)';
}

/// One issue's fields to set; a member left out stays as it is, and at least one is named.
final class IssueFieldsSet {
  const IssueFieldsSet({required this.issue, this.priority, this.size, this.story});

  factory IssueFieldsSet.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueFieldsSet(
      issue: members.required('issue', Members.text),
      priority: members.optional('priority', Members.text),
      size: members.given('size', Members.text),
      story: members.optional('story', Members.text),
    );
  }

  final String issue;

  /// One of [Priority], or a word this code does not know.
  final String? priority;

  final Given<String>? size;

  final String? story;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'priority': ?priority,
    if (size case final v1?) 'size': v1.value,
    'story': ?story,
  };

  @override
  String toString() => 'IssueFieldsSet(issue, priority, size, story)';
}

/// Issues at one revision: a whole story's with next null, or a page of those in no story.
final class IssueList {
  const IssueList({required this.revision, required this.issues, required this.next});

  factory IssueList.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueList(
      revision: members.required('revision', Members.text),
      issues: members.required('issues', Members.listOf(Issue.fromJson)),
      next: members.nullable('next', Members.text),
    );
  }

  final String revision;

  final List<Issue> issues;

  /// The next page cursor, or null when the selection is complete.
  final String? next;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'issues': [for (final e1 in issues) e1.toJson()],
    'next': next,
  };

  @override
  String toString() => 'IssueList(revision, issues, next)';
}

/// One issue with its fields and its text by parts.
final class IssueParts {
  const IssueParts({
    required this.revision,
    required this.version,
    required this.id,
    required this.repository,
    required this.title,
    required this.state,
    required this.size,
    required this.priority,
    required this.worker,
    required this.story,
    required this.blockedBy,
    required this.parts,
    required this.sections,
    required this.paragraphs,
    this.text,
    this.fault,
    required this.attachments,
  });

  factory IssueParts.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueParts(
      revision: members.required('revision', Members.text),
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      size: members.nullable('size', Members.text),
      priority: members.nullable('priority', Members.text),
      worker: members.required('worker', Members.text),
      story: members.nullable('story', Members.text),
      blockedBy: members.required('blockedBy', Members.listOf(Members.text)),
      parts: members.nullable('parts', TextParts.fromJson),
      sections: members.nullable('sections', Members.mapOf(Members.text)),
      paragraphs: members.nullable('paragraphs', Members.listOf(Members.text)),
      text: members.optional('text', Members.text),
      fault: members.optional('fault', Members.text),
      attachments: members.required('attachments', Members.listOf(Attachment.fromJson)),
    );
  }

  final String revision;

  final String version;

  final String id;

  final String repository;

  final String title;

  final String state;

  final String? size;

  final String? priority;

  final String worker;

  /// The story that names the issue, or null when none does.
  final String? story;

  final List<String> blockedBy;

  /// The text's parts, or null when its sections cannot be told apart for certain.
  final TextParts? parts;

  /// Sections under the person's own second-level headings, by heading without the two hashes; no named part, Also
  /// needs or Attachments is included. Only ATX headings (`## Heading`) are listed: a heading underlined with dashes,
  /// or one a text edit cannot name (such as one holding `#`, or over 120 characters), is left out and stays as
  /// written. Null when the text cannot be split unambiguously.
  final Map<String, String>? sections;

  /// The loose paragraphs in body order, above the first heading of the first or second level, without a lead and
  /// excluding covers; text after a first-level heading is not among them. Each is the exact text to name in
  /// setIssueText, keeping the body's own line endings inside it (CRLF in a CRLF body), without its final line ending.
  /// Null when the text cannot be split unambiguously.
  final List<String>? paragraphs;

  /// The whole text, given only when its parts are null.
  final String? text;

  /// The first thing to repair, given only when the parts are null.
  final String? fault;

  /// The files attached to the issue, as getIssue answers them, also when the parts are null.
  final List<Attachment> attachments;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'version': version,
    'id': id,
    'repository': repository,
    'title': title,
    'state': state,
    'size': size,
    'priority': priority,
    'worker': worker,
    'story': story,
    'blockedBy': blockedBy,
    'parts': parts?.toJson(),
    'sections': sections,
    'paragraphs': paragraphs,
    'text': ?text,
    'fault': ?fault,
    'attachments': [for (final e1 in attachments) e1.toJson()],
  };

  @override
  String toString() =>
      'IssueParts(revision, version, id, repository, title, state, size, priority, worker, story, blockedBy, parts, sections, paragraphs, text, fault, attachments)';
}

final class IssueReadingRounds {
  const IssueReadingRounds({required this.issue, required this.rounds});

  factory IssueReadingRounds.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueReadingRounds(
      issue: members.required('issue', Members.text),
      rounds: members.required('rounds', Members.whole),
    );
  }

  final String issue;

  final int rounds;

  Map<String, Object?> toJson() => {'issue': issue, 'rounds': rounds};

  @override
  String toString() => 'IssueReadingRounds(issue, rounds)';
}

/// One issue at one revision.
final class IssueReply {
  const IssueReply({required this.revision, required this.issue});

  factory IssueReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueReply(
      revision: members.required('revision', Members.text),
      issue: members.required('issue', IssueDetail.fromJson),
    );
  }

  final String revision;

  final IssueDetail issue;

  Map<String, Object?> toJson() => {'revision': revision, 'issue': issue.toJson()};

  @override
  String toString() => 'IssueReply(revision, issue)';
}

/// A deputy's report of the task that works an issue.
final class IssueReported {
  const IssueReported({
    required this.finding,
    required this.plan,
    this.measured,
    this.bound,
    this.rule,
    required this.reason,
    required this.outcome,
  });

  factory IssueReported.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueReported(
      finding: members.required('finding', Members.text),
      plan: members.required('plan', Members.text),
      measured: members.optional('measured', Members.whole),
      bound: members.optional('bound', Members.whole),
      rule: members.optional('rule', Members.text),
      reason: members.required('reason', Members.text),
      outcome: members.required('outcome', Members.text),
    );
  }

  /// One of [ReportFindingWord], or a word this code does not know.
  final String finding;

  /// The plan whose deputy reported.
  final String plan;

  /// What the plan's watch had counted, in the unit WatchFinding gives; absent for RULE_BROKEN.
  final int? measured;

  /// The bound it passed or reached, in the same unit; absent for RULE_BROKEN.
  final int? bound;

  /// The work rule's name, for RULE_BROKEN alone.
  final String? rule;

  /// The deputy's own words for why.
  final String reason;

  /// One of [ReportOutcome], or a word this code does not know.
  final String outcome;

  Map<String, Object?> toJson() => {
    'finding': finding,
    'plan': plan,
    'measured': ?measured,
    'bound': ?bound,
    'rule': ?rule,
    'reason': reason,
    'outcome': outcome,
  };

  @override
  String toString() => 'IssueReported(finding, plan, measured, bound, rule, reason, outcome)';
}

/// An issue's title and named parts to write, with the versions seen; its target is the issue. A member left out stays
/// as it is, null removes a part where the issue may be without it, and no other member is taken.
final class IssueTextRequest {
  const IssueTextRequest({
    this.requestKey,
    this.title,
    this.covers,
    this.whyThisSize,
    this.whatMustBeTrue,
    this.plan,
    this.acceptance,
    this.openQuestions,
    this.toBeChecked,
    this.findings,
    this.sections,
    this.paragraphs,
    this.labels,
    required this.seen,
    this.confirm,
  });

  factory IssueTextRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueTextRequest(
      requestKey: members.optional('requestKey', Members.text),
      title: members.optional('title', Members.text),
      covers: members.optional('covers', Members.text),
      whyThisSize: members.given('whyThisSize', Members.text),
      whatMustBeTrue: members.optional('whatMustBeTrue', Members.text),
      plan: members.given('plan', Members.text),
      acceptance: members.given('acceptance', Members.text),
      openQuestions: members.given('openQuestions', Members.text),
      toBeChecked: members.given('toBeChecked', Members.text),
      findings: members.given('findings', Members.text),
      sections: members.optional('sections', Members.listOf(OwnSectionEdit.fromJson)),
      paragraphs: members.optional('paragraphs', Members.listOf(ParagraphEdit.fromJson)),
      labels: members.optional('labels', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  /// One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may
  /// take fewer.
  final String? title;

  /// The first paragraph, which says what the issue covers; one paragraph, never removed.
  final String? covers;

  /// The paragraph after the lead Why this size; one paragraph; null removes it.
  final Given<String>? whyThisSize;

  /// What must be true, never removed: one paragraph is written after the lead What must be true, a text of several
  /// paragraphs as the section What must be true.
  final String? whatMustBeTrue;

  /// The section Plan; null removes it.
  final Given<String>? plan;

  /// The section Acceptance; null removes it.
  final Given<String>? acceptance;

  /// The section Open questions; null removes it.
  final Given<String>? openQuestions;

  /// The section To be checked; null removes it.
  final Given<String>? toBeChecked;

  /// The section Findings; null removes it.
  final Given<String>? findings;

  final List<OwnSectionEdit>? sections;

  /// Loose paragraphs above the first section, with no lead and excluding the first covers paragraph. Each text must
  /// match exactly one original paragraph as read, including its line endings (CRLF in a CRLF body) and spaces; each is
  /// named once. Replacements are applied at their original positions before the named parts.
  final List<ParagraphEdit>? paragraphs;

  /// One of [TopicLabel], or a word this code does not know.
  final List<String>? labels;

  final Map<String, String> seen;

  /// Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a
  /// line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated).
  final bool? confirm;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'title': ?title,
    'covers': ?covers,
    if (whyThisSize case final v1?) 'whyThisSize': v1.value,
    'whatMustBeTrue': ?whatMustBeTrue,
    if (plan case final v1?) 'plan': v1.value,
    if (acceptance case final v1?) 'acceptance': v1.value,
    if (openQuestions case final v1?) 'openQuestions': v1.value,
    if (toBeChecked case final v1?) 'toBeChecked': v1.value,
    if (findings case final v1?) 'findings': v1.value,
    if (sections case final v1?) 'sections': [for (final e2 in v1) e2.toJson()],
    if (paragraphs case final v1?) 'paragraphs': [for (final e2 in v1) e2.toJson()],
    'labels': ?labels,
    'seen': seen,
    'confirm': ?confirm,
  };

  @override
  String toString() =>
      'IssueTextRequest(requestKey, title, covers, whyThisSize, whatMustBeTrue, plan, acceptance, openQuestions, toBeChecked, findings, sections, paragraphs, labels, seen, confirm)';
}

/// What the planner's runs know of one issue. An issue without work is at work in no run, asks nobody, has no reading
/// rounds and no findings, and stands in no working state without a run: every flag false, attention NONE and no other
/// member.
final class IssueWork {
  const IssueWork({
    required this.issue,
    this.rounds,
    this.roundsMost,
    required this.atWork,
    required this.needsYou,
    required this.readingStopped,
    required this.noRunHere,
    required this.attention,
    this.findings,
    this.answered,
    this.reported,
  });

  factory IssueWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueWork(
      issue: members.required('issue', Members.text),
      rounds: members.optional('rounds', Members.whole),
      roundsMost: members.optional('roundsMost', Members.whole),
      atWork: members.required('atWork', Members.flag),
      needsYou: members.required('needsYou', Members.flag),
      readingStopped: members.required('readingStopped', Members.flag),
      noRunHere: members.required('noRunHere', Members.flag),
      attention: members.required('attention', Members.text),
      findings: members.optional('findings', Members.listOf(Finding.fromJson)),
      answered: members.optional('answered', IssueAnswered.fromJson),
      reported: members.optional('reported', IssueReported.fromJson),
    );
  }

  final String issue;

  /// Absent when no reading record is known.
  final int? rounds;

  final int? roundsMost;

  final bool atWork;

  /// Whether the person must act on it: a run of this planner raised it, with the reason in attention. An issue a
  /// person works, or one with no run here, is never raised.
  final bool needsYou;

  final bool readingStopped;

  /// Whether an issue an agent works stands in a working state while no run of this planner works it or a story holding
  /// it now, with a task offered or started, and no run raised it, such as work started elsewhere, set by a commit or
  /// moved by hand beside a run that ended; it is shown, not raised.
  final bool noRunHere;

  /// Why the person must act, the reason the run reported; NONE when needsYou is false. BLOCKING_FINDINGS says a
  /// reading found what blocks the issue in a run of no running plan, or where no rework may follow; in a running plan
  /// the rework follows by itself while readings are left. ROUND_LIMIT says the last reading granted found it.
  /// NOTHING_PUSHED says the task ended and Porelo's gate knows no push of it: its agent made no change, or handed none
  /// in; the issue stays in its state, and the task's answer says why. INVALID_FINDINGS says a reader's findings could
  /// not be read: its reading stops, readingStopped true, for Read again or Review anyway. FAILED and BLOCKED of a
  /// reader stop its reading the same way. PLACE_CHANGED says what was read where the issue's work waits, or another
  /// author's end, named another task or place than the one the run keeps: the kept place stands and nothing moved.
  /// REJECTED_WITHOUT_POINTS says the push where the issue's work waits was rejected with nothing open, so no rework
  /// can say what to change. REVIEW_ROUNDS_USED says points stand open there after as many reworks at that place as the
  /// issue's readings allowed. PLACE_UNREADABLE says what is open there could not be read, wholly or in part; nothing
  /// moved, and it is read again. START_REFUSED says Porelo refused to start the issue's offered task, which stays
  /// offered: the refusal stands under Needs you until a Start of it goes through. NO_CERTIFIED_KEY says the issue's
  /// offered task found no certified key in its plan's stock for one polling period (`planner.poll-interval`, three
  /// minutes unless set; the planner counts it from its first pass that finds none, so it begins again after a
  /// restart): the offer stays offered with no refusal and is asked for again, and the reason is recorded again at a
  /// later pass if a person's move cleared it while no key is drawn. It ends once a start draws a key, Porelo refuses
  /// the offer for another reason, which then stands, or the run stops. A task the person pressed draws from the stock
  /// of its own press, which Certify more for the plan does not fill, so it asks nobody. NOT_RELEASED says the same of
  /// an offered task that found keys left in its stock for one polling period, but none whose release names the task's
  /// repository, or the whole project for a task that reads every repository: it ends as NO_CERTIFIED_KEY does, and the
  /// two replace each other when the cause changes. The person's release of the repository is the way out; an ended
  /// plan asks for neither. RESULT_WAITS says Porelo holds the result of the issue's stage task but the planner cannot
  /// take it for want of access to the forge; the planner takes it when the task hands it in again after access is
  /// given, which clears the reason. A later hand-in refused or found missing replaces it with NEXT_STEP_UNAVAILABLE,
  /// and a stop, a halt or the person's move ends it too. An issue whose working state asks for the story's analysis or
  /// estimate says NONE while it waits for that analysis: the analysis itself asks the person, as `needsYou` of
  /// getProjectWork names it. PLACE_CLOSED says the pull request there was closed unmerged; MERGED_OTHER_HEAD says it
  /// merged, landed or was approved at another head than the one a reviewer reviewed there, or with none reviewed.
  /// Under a reviewer's rule, work merged or landed at the head reviewed, or approved there with nothing open and
  /// nothing held, moves the issue on to its rule's done state, Review; completing it is the person's, and rejecting it
  /// the person's or their assistant's. STOPPED_ON_REPORT says the plan's deputy reported the issue's task, which was
  /// stopped, or works on where the plan's stops of the hour are used up; only the person answers it.
  ///
  /// One of [IssueWorkAttention], or a word this code does not know.
  final String attention;

  final List<Finding>? findings;

  /// The last answer a plan's deputy gave for the issue, kept until the next answer or until the issue asks anew;
  /// absent where no deputy answered.
  final IssueAnswered? answered;

  /// The report of the plan's deputy the issue's task was stopped or named by, while the issue asks the person for it;
  /// absent otherwise.
  final IssueReported? reported;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'rounds': ?rounds,
    'roundsMost': ?roundsMost,
    'atWork': atWork,
    'needsYou': needsYou,
    'readingStopped': readingStopped,
    'noRunHere': noRunHere,
    'attention': attention,
    if (findings case final v1?) 'findings': [for (final e2 in v1) e2.toJson()],
    'answered': ?answered?.toJson(),
    'reported': ?reported?.toJson(),
  };

  @override
  String toString() =>
      'IssueWork(issue, rounds, roundsMost, atWork, needsYou, readingStopped, noRunHere, attention, findings, answered, reported)';
}

/// The known words; a later version may add one.
abstract final class IssueWorkAttention {
  static const none = 'NONE';
  static const blockingFindings = 'BLOCKING_FINDINGS';
  static const roundLimit = 'ROUND_LIMIT';
  static const unpushed = 'UNPUSHED';
  static const nothingPushed = 'NOTHING_PUSHED';
  static const failed = 'FAILED';
  static const blocked = 'BLOCKED';
  static const stopped = 'STOPPED';
  static const invalidFindings = 'INVALID_FINDINGS';
  static const saveRefused = 'SAVE_REFUSED';
  static const nextStepUnavailable = 'NEXT_STEP_UNAVAILABLE';
  static const placeChanged = 'PLACE_CHANGED';
  static const rejectedWithoutPoints = 'REJECTED_WITHOUT_POINTS';
  static const reviewRoundsUsed = 'REVIEW_ROUNDS_USED';
  static const placeUnreadable = 'PLACE_UNREADABLE';
  static const startRefused = 'START_REFUSED';
  static const stopHeld = 'STOP_HELD';
  static const noCertifiedKey = 'NO_CERTIFIED_KEY';
  static const notReleased = 'NOT_RELEASED';
  static const resultWaits = 'RESULT_WAITS';
  static const placeClosed = 'PLACE_CLOSED';
  static const mergedOtherHead = 'MERGED_OTHER_HEAD';
  static const stoppedOnReport = 'STOPPED_ON_REPORT';

  static const values = [
    none,
    blockingFindings,
    roundLimit,
    unpushed,
    nothingPushed,
    failed,
    blocked,
    stopped,
    invalidFindings,
    saveRefused,
    nextStepUnavailable,
    placeChanged,
    rejectedWithoutPoints,
    reviewRoundsUsed,
    placeUnreadable,
    startRefused,
    stopHeld,
    noCertifiedKey,
    notReleased,
    resultWaits,
    placeClosed,
    mergedOtherHead,
    stoppedOnReport,
  ];
}

/// One issue's work at one revision.
final class IssueWorkReply {
  const IssueWorkReply({required this.revision, required this.work});

  factory IssueWorkReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return IssueWorkReply(
      revision: members.required('revision', Members.text),
      work: members.required('work', IssueWork.fromJson),
    );
  }

  final String revision;

  final IssueWork work;

  Map<String, Object?> toJson() => {'revision': revision, 'work': work.toJson()};

  @override
  String toString() => 'IssueWorkReply(revision, work)';
}

/// The known words; a later version may add one.
abstract final class IssueWorker {
  static const agent = 'AGENT';
  static const manual = 'MANUAL';

  static const values = [agent, manual];
}

/// One item read anew at one revision: `story` when the item is a story, with its issues, `issue` when it is an issue;
/// exactly one of the two is present.
final class ItemRefreshed {
  const ItemRefreshed({required this.revision, this.story, this.issue});

  factory ItemRefreshed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemRefreshed(
      revision: members.required('revision', Members.text),
      story: members.optional('story', StoryDetail.fromJson),
      issue: members.optional('issue', IssueDetail.fromJson),
    );
  }

  final String revision;

  final StoryDetail? story;

  final IssueDetail? issue;

  Map<String, Object?> toJson() => {'revision': revision, 'story': ?story?.toJson(), 'issue': ?issue?.toJson()};

  @override
  String toString() => 'ItemRefreshed(revision, story, issue)';
}

/// One item of a batch: SAVED when its change stands, UNCHANGED when it asked for what stood already, REFUSED with the
/// refusal as the call alone would have answered it.
final class ItemResult {
  const ItemResult({
    required this.item,
    this.key,
    required this.outcome,
    this.state,
    this.version,
    this.raised,
    this.refusal,
  });

  factory ItemResult.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemResult(
      item: members.nullable('item', Members.text),
      key: members.optional('key', Members.text),
      outcome: members.required('outcome', Members.text),
      state: members.optional('state', Members.text),
      version: members.optional('version', Members.text),
      raised: members.optional('raised', Members.listOf(Members.text)),
      refusal: members.optional('refusal', TrackerProblem.fromJson),
    );
  }

  /// The item's id; for a new issue, its id when it stands, otherwise null.
  final String? item;

  /// A new issue's key, as sent.
  final String? key;

  /// One of [ItemResultOutcome], or a word this code does not know.
  final String outcome;

  /// A moved issue's state after the batch.
  final String? state;

  /// The item's known version after the batch, for a SAVED or UNCHANGED item the read-back holds as one item; absent
  /// for a REFUSED item or when its new version could not be read.
  final String? version;

  /// For an issue, the stories raised with it in the same save.
  final List<String>? raised;

  final TrackerProblem? refusal;

  Map<String, Object?> toJson() => {
    'item': item,
    'key': ?key,
    'outcome': outcome,
    'state': ?state,
    'version': ?version,
    'raised': ?raised,
    'refusal': ?refusal?.toJson(),
  };

  @override
  String toString() => 'ItemResult(item, key, outcome, state, version, raised, refusal)';
}

/// The known words; a later version may add one.
abstract final class ItemResultOutcome {
  static const saved = 'SAVED';
  static const unchanged = 'UNCHANGED';
  static const refused = 'REFUSED';

  static const values = [saved, unchanged, refused];
}

/// Changes of one existing issue; a member left out stays as it is, a part null is removed as setIssueText removes it,
/// and blockedBy is the whole new list.
final class ItemUpdate {
  const ItemUpdate({
    required this.issue,
    this.title,
    this.parts,
    this.size,
    this.estimateMinutes,
    this.through,
    this.state,
    this.priority,
    this.worker,
    this.story,
    this.blockedBy,
  });

  factory ItemUpdate.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemUpdate(
      issue: members.required('issue', Members.text),
      title: members.optional('title', Members.text),
      parts: members.optional('parts', ItemUpdateParts.fromJson),
      size: members.given('size', Members.text),
      estimateMinutes: members.given('estimateMinutes', Members.whole),
      through: members.optional('through', Members.listOf(Members.text)),
      state: members.optional('state', Members.text),
      priority: members.optional('priority', Members.text),
      worker: members.optional('worker', Members.text),
      story: members.optional('story', Members.text),
      blockedBy: members.optional('blockedBy', Members.listOf(Members.text)),
    );
  }

  final String issue;

  final String? title;

  final ItemUpdateParts? parts;

  final Given<String>? size;

  /// The issue's estimate in minutes, written beside its size as setIssueFields writes it; null clears it. A store that
  /// keeps no estimate refuses the update as setIssueFields does.
  final Given<int>? estimateMinutes;

  /// Taken only beside state: the states the issue passes before its target, in order, each judged and saved as a move
  /// of its own on the board the steps before it leave, so the issue's history shows each stage. A step the rules
  /// refuse refuses the whole move with that step named (its from and to), and no step of it is saved, while the
  /// update's other members written before it stand and answer PartlySaved; a store failure after a step stood answers
  /// the issue PartlySaved, naming the steps that stand. No closed state is passed, none twice, and neither the issue's
  /// own state nor its target. An issue someone else moved since the call read it, into a state passed or the target
  /// too, is answered ItemChanged and not moved.
  final List<String>? through;

  final String? state;

  /// One of [Priority], or a word this code does not know.
  final String? priority;

  /// One of [Worker], or a word this code does not know.
  final String? worker;

  final String? story;

  final List<String>? blockedBy;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'title': ?title,
    'parts': ?parts?.toJson(),
    if (size case final v1?) 'size': v1.value,
    if (estimateMinutes case final v1?) 'estimateMinutes': v1.value,
    'through': ?through,
    'state': ?state,
    'priority': ?priority,
    'worker': ?worker,
    'story': ?story,
    'blockedBy': ?blockedBy,
  };

  @override
  String toString() =>
      'ItemUpdate(issue, title, parts, size, estimateMinutes, through, state, priority, worker, story, blockedBy)';
}

/// An issue's text by its parts, each by the name setIssueText writes it under; a part the text does not hold is
/// absent.
final class ItemUpdateParts {
  const ItemUpdateParts({
    this.covers,
    this.whyThisSize,
    this.whatMustBeTrue,
    this.plan,
    this.acceptance,
    this.openQuestions,
    this.toBeChecked,
    this.findings,
  });

  factory ItemUpdateParts.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemUpdateParts(
      covers: members.optional('covers', Members.text),
      whyThisSize: members.given('whyThisSize', Members.text),
      whatMustBeTrue: members.optional('whatMustBeTrue', Members.text),
      plan: members.given('plan', Members.text),
      acceptance: members.given('acceptance', Members.text),
      openQuestions: members.given('openQuestions', Members.text),
      toBeChecked: members.given('toBeChecked', Members.text),
      findings: members.given('findings', Members.text),
    );
  }

  final String? covers;

  final Given<String>? whyThisSize;

  final String? whatMustBeTrue;

  final Given<String>? plan;

  final Given<String>? acceptance;

  final Given<String>? openQuestions;

  final Given<String>? toBeChecked;

  final Given<String>? findings;

  Map<String, Object?> toJson() => {
    'covers': ?covers,
    if (whyThisSize case final v1?) 'whyThisSize': v1.value,
    'whatMustBeTrue': ?whatMustBeTrue,
    if (plan case final v1?) 'plan': v1.value,
    if (acceptance case final v1?) 'acceptance': v1.value,
    if (openQuestions case final v1?) 'openQuestions': v1.value,
    if (toBeChecked case final v1?) 'toBeChecked': v1.value,
    if (findings case final v1?) 'findings': v1.value,
  };

  @override
  String toString() =>
      'ItemUpdateParts(covers, whyThisSize, whatMustBeTrue, plan, acceptance, openQuestions, toBeChecked, findings)';
}

/// What a store could not read in a story or an issue it still shows. A warning about the item's state, parent,
/// blockers, id, kind, worker or risk, but for ParentArchived and PreAnalysisMissing, holds it back, and every issue
/// under it at any depth: no work starts on them, no edit changes them or adds them to a story or as a blocker or takes
/// them out, and no move names them. A warning about the state alone still lets the item move, since a move into a
/// state of the workflow sets it right, and lets each issue under it move too; so does the correction a store offers
/// for it. ClosedUnderOpenState and ParentArchived hold work alone, on the issue and on every issue under it: an edit
/// and a move may still name them.
final class ItemWarning {
  const ItemWarning({
    required this.kind,
    required this.text,
    required this.holds,
    required this.holdsChange,
    required this.correction,
  });

  factory ItemWarning.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemWarning(
      kind: members.required('kind', Members.text),
      text: members.required('text', Members.text),
      holds: members.required('holds', Members.flag),
      holdsChange: members.required('holdsChange', Members.flag),
      correction: members.nullable('correction', Correction.fromJson),
    );
  }

  /// An open name of what is wrong; a window shows a kind it does not know as any other. Known kinds are
  /// StateOutsideWorkflow, NoState, NoPriority, IdTwice, ParentOutsideProject, ParentArchived, BlockerOutsideProject,
  /// IssueOutsideProject, WrongParent, BodyNotSectioned, StoryOutsideOwnRepository, ParentInOtherRepository,
  /// BlockedByStory, ParentCircle, SubIssueOfSubIssue, PastOnePage, DependsOnUnplaced, UnknownWorker, UnknownRisk,
  /// StoryUnderIssue, AlsoNeedsNotOnBoard, BodyTooLong, UnknownSize, UnknownPriority, UnreadableNumber,
  /// IssueBehindStory, UnknownLabel, ClosedUnderOpenState, OpenUnderClosedState, PreAnalysisMissing.
  /// ClosedUnderOpenState is an issue's that its tracker has closed while its state is an open one of the workflow: it
  /// is shown in that state and no work starts on it. OpenUnderClosedState is an issue's that its tracker has open
  /// while its state is a closed one: it is shown in that state, counts as done and holds nothing back. Either is
  /// repaired by a move of the issue: into another state, which leaves an issue closed under an open state closed
  /// unless that state is a closed one, or into the state it shows, which reopens or closes it on the tracker.
  /// ParentArchived is an issue's whose parent, a story or an issue, is archived on the tracker and so not shown: the
  /// issue is shown without it and no work starts on it, while an edit and a move may still name it. IssueBehindStory
  /// is a story's: its words name each of its issues that stands before the state its issues give it, such as an issue
  /// in Idea in a story being implemented; it holds nothing back. UnknownLabel is a local item's whose file names a
  /// label outside the topic labels, as a hand edit of the file may; the label is shown and kept, and it holds nothing
  /// back. PreAnalysisMissing is a story's with no issue left to it that was set at the tracker itself to a state after
  /// the pre-analysis and before building: it holds neither work nor change back and offers no correction.
  final String kind;

  /// Words saying what is wrong, for a tooltip, shown as plain text. They are fixed but for the places a store names:
  /// where a store sets nothing right itself, they name where the item is kept, so the person sets it right by hand
  /// there.
  final String text;

  /// Whether the planner holds back work on the item for this warning: no work starts on it, nor on any issue under it.
  /// Every warning that holds a move and an edit holds work too; ClosedUnderOpenState and ParentArchived hold work
  /// alone. Since kinds are open, a window tells by this field which warning holds work.
  final bool holds;

  /// Whether the planner holds back the item's moves and edits for this warning: neither an edit nor a move names it,
  /// but for a move out of a state the workflow does not know. A warning that holds work but not change,
  /// ClosedUnderOpenState or ParentArchived, leaves an edit and a move of its issue taken; for ClosedUnderOpenState a
  /// move into the state it shows is the repair. OpenUnderClosedState holds neither. Since kinds are open, a window
  /// tells by this field which warning holds a change.
  final bool holdsChange;

  /// The one change the store offers to set the warning right, or null when it offers none: the store decides it when
  /// it reads the board, and offers none while another warning holds the item back. A tracker's store offers a Move for
  /// an issue's StateOutsideWorkflow, and a Priority for a story's NoPriority and UnknownPriority with the priorities
  /// the board offers in `priorities`; none when that is empty.
  final Correction? correction;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'text': text,
    'holds': holds,
    'holdsChange': holdsChange,
    'correction': correction?.toJson(),
  };

  @override
  String toString() => 'ItemWarning(kind, text, holds, holdsChange, correction)';
}

/// The directory a local project's stories and issues are kept in, with the versions seen; it has no target. No other
/// member is taken, and no member twice.
final class ItemsDirectoryRequest {
  const ItemsDirectoryRequest({required this.directory, required this.seen});

  factory ItemsDirectoryRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ItemsDirectoryRequest(
      directory: members.nullable('directory', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  /// The directory, or an explicit null for the default directory.
  final String? directory;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'directory': directory, 'seen': seen};

  @override
  String toString() => 'ItemsDirectoryRequest(directory, seen)';
}

/// One call a repository's Labels correction makes on its forge: Delete a default label, which also takes it off every
/// issue of the repository that carries it, Create a missing topic label, or Update a topic label's color and
/// description to the topic labels'.
final class LabelCall {
  const LabelCall({required this.action, required this.label, required this.color, required this.description});

  factory LabelCall.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LabelCall(
      action: members.required('action', Members.text),
      label: members.required('label', Members.text),
      color: members.nullable('color', Members.text),
      description: members.nullable('description', Members.text),
    );
  }

  /// One of [LabelCallAction], or a word this code does not know.
  final String action;

  final String label;

  /// The color it is written with, six lower-case hexadecimal digits; null for a Delete.
  final String? color;

  /// The description it is written with, at most 100 characters; null for a Delete.
  final String? description;

  Map<String, Object?> toJson() => {'action': action, 'label': label, 'color': color, 'description': description};

  @override
  String toString() => 'LabelCall(action, label, color, description)';
}

/// The known words; a later version may add one.
abstract final class LabelCallAction {
  static const delete = 'Delete';
  static const create = 'Create';
  static const update = 'Update';

  static const values = [delete, create, update];
}

/// Where a task's work landed, copied unchanged from Porelo's task row; the planner never derives one of these names. A
/// reader's order names the commit and the remote-tracking name, read after `git fetch origin`.
final class Landing {
  const Landing({required this.branch, required this.ref, required this.remote, required this.commit});

  factory Landing.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Landing(
      branch: members.required('branch', Members.text),
      ref: members.required('ref', Members.text),
      remote: members.required('remote', Members.text),
      commit: members.required('commit', Members.text),
    );
  }

  final String branch;

  /// The ref Porelo serves the work under, a RefName starting with refs/.
  final String ref;

  /// The remote-tracking name a reader sees after a plain git fetch, such as origin/landed/t/b.
  final String remote;

  /// The landed commit, 40 or 64 lowercase hex digits.
  final String commit;

  Map<String, Object?> toJson() => {'branch': branch, 'ref': ref, 'remote': remote, 'commit': commit};

  @override
  String toString() => 'Landing(branch, ref, remote, commit)';
}

final class Level {
  const Level({required this.level});

  factory Level.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Level(level: members.required('level', Members.text));
  }

  /// How much the planner's log holds, the least first; INFO when none was set.
  ///
  /// One of [LogLevel], or a word this code does not know.
  final String level;

  Map<String, Object?> toJson() => {'level': level};

  @override
  String toString() => 'Level(level)';
}

/// An issue the board offers among its unlisted issues, by its id, with the versions seen; its target is the unlisted
/// issue, by its own version. No other member is taken. An id of no form is refused (EditNotAllowed, field issue); one
/// the board does not offer answers NotUnlisted.
final class ListIssueRequest {
  const ListIssueRequest({this.requestKey, required this.issue, required this.seen});

  factory ListIssueRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ListIssueRequest(
      requestKey: members.optional('requestKey', Members.text),
      issue: members.required('issue', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  final String issue;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'issue': issue, 'seen': seen};

  @override
  String toString() => 'ListIssueRequest(requestKey, issue, seen)';
}

/// The known words; a later version may add one.
abstract final class LogLevel {
  static const error = 'ERROR';
  static const warn = 'WARN';
  static const info = 'INFO';
  static const debug = 'DEBUG';

  static const values = [error, warn, info, debug];
}

/// Why the planner's last look at the tracker failed. The board stays as confirmedAt says; the planner looks again by
/// itself, for a rate limit not before retryAt. Absent after a look that answered.
final class LookFailure {
  const LookFailure({required this.kind, required this.message, this.retryAt});

  factory LookFailure.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return LookFailure(
      kind: members.required('kind', Members.text),
      message: members.required('message', Members.text),
      retryAt: members.optional('retryAt', Members.text),
    );
  }

  /// RateLimited when the tracker's rate limit is reached, Unreachable when the tracker or the adapter could not be
  /// reached, Refused when the tracker refused the look.
  ///
  /// One of [LookFailureKind], or a word this code does not know.
  final String kind;

  /// What the tracker or the adapter said, with no secret in it.
  final String message;

  /// For a rate limit, the time the planner looks again; absent when the tracker named none.
  final String? retryAt;

  Map<String, Object?> toJson() => {'kind': kind, 'message': message, 'retryAt': ?retryAt};

  @override
  String toString() => 'LookFailure(kind, message, retryAt)';
}

/// The known words; a later version may add one.
abstract final class LookFailureKind {
  static const rateLimited = 'RateLimited';
  static const unreachable = 'Unreachable';
  static const refused = 'Refused';

  static const values = [rateLimited, unreachable, refused];
}

/// Fields of many issues and priorities of stories, set in one save.
final class ManyFields {
  const ManyFields({this.requestKey, this.issues, this.stories});

  factory ManyFields.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ManyFields(
      requestKey: members.optional('requestKey', Members.text),
      issues: members.optional('issues', Members.listOf(IssueFieldsSet.fromJson)),
      stories: members.optional('stories', Members.listOf(StoryPrioritySet.fromJson)),
    );
  }

  final String? requestKey;

  final List<IssueFieldsSet>? issues;

  final List<StoryPrioritySet>? stories;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    if (issues case final v1?) 'issues': [for (final e2 in v1) e2.toJson()],
    if (stories case final v1?) 'stories': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'ManyFields(requestKey, issues, stories)';
}

/// One move, naming exactly one story or one issue. An open story follows its issues: it is moved to close it, or into
/// a waiting state whose State names a `box` from a state before it in the workflow, which carries along each of its
/// issues standing in such a state and is refused (MoveNotAllowed) when one of them is held; with no issue left to it,
/// to its own state before building, carrying none. Its other moves to an open state are refused (MoveNotAllowed). Its
/// move to the workflow's first closed state closes it as completed and closes with it each of its issues in Review; to
/// a later closed state, closes it as not planned and closes with it each of its issues in an open state of the
/// workflow. A closed story is reopened only into the workflow's first state, and alone.
final class Move {
  const Move({this.story, this.issue, required this.to, this.reason});

  factory Move.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Move(
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      to: members.required('to', Members.text),
      reason: members.optional('reason', Members.text),
    );
  }

  final String? story;

  /// An issue of the board. One warned StateOutsideWorkflow moves from the state it stands in into a state of the
  /// workflow, which repairs it, under the same rules as any issue.
  final String? issue;

  /// The state it moves to.
  final String to;

  /// The person's one sentence why the item is closed: what was built, or why not. Taken only on a move into a closed
  /// state and optional there, a blank one counting as none; a story's reason is given to each issue the same move
  /// closes; when the story stands in that state already, the same move sent again, each issue of it standing there too
  /// keeps it, so a comment that failed is written then; an issue's own move in the batch keeps its own reason or none.
  /// It holds at most 280 code points after trimming and no control, format, surrogate, unassigned or private-use
  /// character, no line or paragraph separator, and none of U+115F, U+2800 or U+3164, which show as blank; it is
  /// refused (MoveNotAllowed, whose own `reason` parameter is the planner's words, not this text) on a move into a
  /// state that is not closed, on an issue move whose issue stands in that state already, and on a store that keeps no
  /// reasons, before anything is written.
  final String? reason;

  Map<String, Object?> toJson() => {'story': ?story, 'issue': ?issue, 'to': to, 'reason': ?reason};

  @override
  String toString() => 'Move(story, issue, to, reason)';
}

/// What a batch of moves would write, and what a person confirms before it is saved.
final class MovePreview {
  const MovePreview({
    required this.revision,
    required this.digest,
    required this.targets,
    required this.issues,
    required this.stories,
    required this.warnings,
  });

  factory MovePreview.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovePreview(
      revision: members.required('revision', Members.text),
      digest: members.required('digest', Members.text),
      targets: members.required('targets', Members.listOf(Target.fromJson)),
      issues: members.required('issues', Members.listOf(MovedIssue.fromJson)),
      stories: members.required('stories', Members.listOf(MovedStory.fromJson)),
      warnings: members.required('warnings', Members.listOf(MoveWarning.fromJson)),
    );
  }

  final String revision;

  final String digest;

  /// Every issue and story the batch changes, each once with the version it stands at: those it moves and the issues a
  /// story's move carries along. The save sends them back in `seen`.
  final List<Target> targets;

  /// Every issue the batch moves, each once, in the order the save names them.
  final List<MovedIssue> issues;

  /// Every story the batch moves.
  final List<MovedStory> stories;

  /// What the batch can do harm by; empty when it is saved without asking.
  final List<MoveWarning> warnings;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'digest': digest,
    'targets': [for (final e1 in targets) e1.toJson()],
    'issues': [for (final e1 in issues) e1.toJson()],
    'stories': [for (final e1 in stories) e1.toJson()],
    'warnings': [for (final e1 in warnings) e1.toJson()],
  };

  @override
  String toString() => 'MovePreview(revision, digest, targets, issues, stories, warnings)';
}

/// One issue of an agent's batch: QUEUED when its move is queued, UNCHANGED when it stood there already, REFUSED with
/// the refusal the rules gave when the batch was taken.
final class MoveQueued {
  const MoveQueued({required this.id, required this.state, this.refusal});

  factory MoveQueued.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MoveQueued(
      id: members.required('id', Members.text),
      state: members.required('state', Members.text),
      refusal: members.optional('refusal', TrackerProblem.fromJson),
    );
  }

  final String id;

  /// One of [MoveQueuedState], or a word this code does not know.
  final String state;

  /// Why the move is refused; present exactly when REFUSED.
  final TrackerProblem? refusal;

  Map<String, Object?> toJson() => {'id': id, 'state': state, 'refusal': ?refusal?.toJson()};

  @override
  String toString() => 'MoveQueued(id, state, refusal)';
}

/// The known words; a later version may add one.
abstract final class MoveQueuedState {
  static const queued = 'QUEUED';
  static const unchanged = 'UNCHANGED';
  static const refused = 'REFUSED';

  static const values = [queued, unchanged, refused];
}

/// One harm a batch can do. ISSUES_ALONG - a story's move carries issues along: item is the story, issues each issue a
/// move to the completed state takes, or, for any other move, each issue it carries that stands in a working state or
/// in another repository than the project's own. SKIPS_STATES - a move forward past waiting states: item is the story
/// or issue, from and to its states, skipped the states passed.
final class MoveWarning {
  const MoveWarning({
    required this.kind,
    required this.item,
    required this.from,
    required this.to,
    required this.issues,
    required this.skipped,
  });

  factory MoveWarning.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MoveWarning(
      kind: members.required('kind', Members.text),
      item: members.required('item', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
      issues: members.required('issues', Members.listOf(MovedIssue.fromJson)),
      skipped: members.required('skipped', Members.listOf(Members.text)),
    );
  }

  /// One of [MoveWarningKind], or a word this code does not know.
  final String kind;

  /// The story or issue the warning is about.
  final String item;

  /// The item's state now.
  final String from;

  /// The state the batch moves the item to.
  final String to;

  final List<MovedIssue> issues;

  final List<String> skipped;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'item': item,
    'from': from,
    'to': to,
    'issues': [for (final e1 in issues) e1.toJson()],
    'skipped': skipped,
  };

  @override
  String toString() => 'MoveWarning(kind, item, from, to, issues, skipped)';
}

/// The known words; a later version may add one.
abstract final class MoveWarningKind {
  static const issuesAlong = 'ISSUES_ALONG';
  static const skipsStates = 'SKIPS_STATES';

  static const values = [issuesAlong, skipsStates];
}

/// An issue a batch moves, or one a warning names, with its state now and after the batch.
final class MovedIssue {
  const MovedIssue({required this.id, required this.repository, required this.from, required this.to});

  factory MovedIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovedIssue(
      id: members.required('id', Members.text),
      repository: members.required('repository', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
    );
  }

  final String id;

  final String repository;

  final String from;

  final String to;

  Map<String, Object?> toJson() => {'id': id, 'repository': repository, 'from': from, 'to': to};

  @override
  String toString() => 'MovedIssue(id, repository, from, to)';
}

/// A story a batch moves, with the state it shows now and the one it is moved to.
final class MovedStory {
  const MovedStory({required this.id, required this.from, required this.to});

  factory MovedStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovedStory(
      id: members.required('id', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
    );
  }

  final String id;

  final String from;

  final String to;

  Map<String, Object?> toJson() => {'id': id, 'from': from, 'to': to};

  @override
  String toString() => 'MovedStory(id, from, to)';
}

/// A batch of moves with the versions seen, its preview's targets, and the digest of its preview; a batch that confirms
/// its warnings may leave the digest out, and the planner's preview of the same moves stands for it.
final class Moves {
  const Moves({this.requestKey, required this.seen, required this.moves, this.digest, this.confirm});

  factory Moves.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Moves(
      requestKey: members.optional('requestKey', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
      moves: members.required('moves', Members.listOf(Move.fromJson)),
      digest: members.optional('digest', Members.text),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  final Map<String, String> seen;

  final List<Move> moves;

  final String? digest;

  /// Whether the person confirmed the preview's warnings.
  final bool? confirm;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'seen': seen,
    'moves': [for (final e1 in moves) e1.toJson()],
    'digest': ?digest,
    'confirm': ?confirm,
  };

  @override
  String toString() => 'Moves(requestKey, seen, moves, digest, confirm)';
}

/// What works on the items of a batch of moves.
final class MovesOverWork {
  const MovesOverWork({required this.runs});

  factory MovesOverWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovesOverWork(runs: members.required('runs', Members.listOf(RunAtWork.fromJson)));
  }

  /// Each run with a task at work over the batch, once; empty when none works there.
  final List<RunAtWork> runs;

  Map<String, Object?> toJson() => {
    'runs': [for (final e1 in runs) e1.toJson()],
  };

  @override
  String toString() => 'MovesOverWork(runs)';
}

/// A batch of moves to preview against the board as the planner reads it; it carries no versions.
final class MovesPreviewRequest {
  const MovesPreviewRequest({required this.moves});

  factory MovesPreviewRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovesPreviewRequest(moves: members.required('moves', Members.listOf(Move.fromJson)));
  }

  final List<Move> moves;

  Map<String, Object?> toJson() => {
    'moves': [for (final e1 in moves) e1.toJson()],
  };

  @override
  String toString() => 'MovesPreviewRequest(moves)';
}

/// What an agent's batch of moves queued, left unchanged and refused, every issue sent once, in the order sent, with
/// the id of the save it queued.
final class MovesQueued {
  const MovesQueued({this.save, required this.items});

  factory MovesQueued.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return MovesQueued(
      save: members.optional('save', Members.text),
      items: members.required('items', Members.listOf(MoveQueued.fromJson)),
    );
  }

  /// The queued save, which getSave reads; absent when nothing was queued.
  final String? save;

  final List<MoveQueued> items;

  Map<String, Object?> toJson() => {
    'save': ?save,
    'items': [for (final e1 in items) e1.toJson()],
  };

  @override
  String toString() => 'MovesQueued(save, items)';
}

/// An answer to one item.
final class NeedAnswerRequest {
  const NeedAnswerRequest({required this.answer, required this.reason, required this.seen});

  factory NeedAnswerRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NeedAnswerRequest(
      answer: members.required('answer', Members.text),
      reason: members.required('reason', Members.text),
      seen: members.required('seen', NeedVersions.fromJson),
    );
  }

  /// One of [DeputyAnswer], or a word this code does not know.
  final String answer;

  /// Why, one line of words, kept in the plan's events.
  final String reason;

  final NeedVersions seen;

  Map<String, Object?> toJson() => {'answer': answer, 'reason': reason, 'seen': seen.toJson()};

  @override
  String toString() => 'NeedAnswerRequest(answer, reason, seen)';
}

/// What became of an answer.
final class NeedAnswered {
  const NeedAnswered({required this.issue, required this.answer, required this.revision});

  factory NeedAnswered.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NeedAnswered(
      issue: members.required('issue', Members.text),
      answer: members.required('answer', Members.text),
      revision: members.required('revision', Members.whole),
    );
  }

  final String issue;

  /// One of [DeputyAnswerWord], or a word this code does not know.
  final String answer;

  /// The plan's revision that holds it; the same one for the same answer sent again.
  final int revision;

  Map<String, Object?> toJson() => {'issue': issue, 'answer': answer, 'revision': revision};

  @override
  String toString() => 'NeedAnswered(issue, answer, revision)';
}

/// The versions an answer is checked against, as getPlanWork gave them.
final class NeedVersions {
  const NeedVersions({required this.issue, required this.item});

  factory NeedVersions.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NeedVersions(issue: members.required('issue', Members.text), item: members.required('item', Members.text));
  }

  /// The issue's own version.
  final String issue;

  /// The item's mark.
  final String item;

  Map<String, Object?> toJson() => {'issue': issue, 'item': item};

  @override
  String toString() => 'NeedVersions(issue, item)';
}

/// An idea a person wrote, with the versions seen; its target is the story named, if one is. No other member is taken.
final class NewIssueRequest {
  const NewIssueRequest({
    this.requestKey,
    required this.repository,
    required this.title,
    required this.mustBeTrue,
    this.size,
    this.estimateMinutes,
    this.worker,
    required this.seen,
    this.proposedBy,
    this.priority,
    this.story,
    this.state,
    this.confirm,
    this.labels,
  });

  factory NewIssueRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NewIssueRequest(
      requestKey: members.optional('requestKey', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      mustBeTrue: members.required('mustBeTrue', Members.text),
      size: members.optional('size', Members.text),
      estimateMinutes: members.optional('estimateMinutes', Members.whole),
      worker: members.optional('worker', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
      proposedBy: members.optional('proposedBy', Members.text),
      priority: members.optional('priority', Members.text),
      story: members.optional('story', Members.text),
      state: members.optional('state', Members.text),
      confirm: members.optional('confirm', Members.flag),
      labels: members.optional('labels', Members.listOf(Members.text)),
    );
  }

  final String? requestKey;

  final String repository;

  /// One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may
  /// take fewer.
  final String title;

  /// The paragraph the issue's file opens with.
  final String mustBeTrue;

  /// One of [Size], or a word this code does not know.
  final String? size;

  /// The new issue's estimate in minutes, written with it; none when it is left out. null is read as left out.
  final int? estimateMinutes;

  /// Who works the new issue; AGENT when it is left out.
  ///
  /// One of [Worker], or a word this code does not know.
  final String? worker;

  final Map<String, String> seen;

  /// The name of the caller that proposed the idea, written into the new issue's text under what must be true; left out
  /// when the person did. An empty or malformed name is refused, never taken as none.
  final String? proposedBy;

  /// The new issue's priority; Medium when it is left out.
  ///
  /// One of [Priority], or a word this code does not know.
  final String? priority;

  /// The story the new issue is hung into, last in its list; none when it is left out.
  final String? story;

  /// The requested initial state. Without a state the issue is made in the workflow's first state. Under a story that
  /// stands in the pre-analysis it is made in the first state after it, whatever open state is named; a closed or
  /// unknown state is refused. A tracker's store checks the placement before creating anything and writes it in the
  /// create's single save; closed states are refused. Other stores create in the first state and then move, answering
  /// PartlySaved if that move fails.
  final String? state;

  /// Whether the warnings of the move to state are confirmed, as a batch of moves confirms them, and the lines of the
  /// title and mustBeTrue that name who asked for them; without it such a line refuses the issue (TextNeedsConfirm). A
  /// dated line is refused either way (TextDated).
  final bool? confirm;

  /// The new issue's topic labels; none when left out. On GitHub they are written in the create's single save and the
  /// issue read back, as an edit's labels are.
  ///
  /// One of [TopicLabel], or a word this code does not know.
  final List<String>? labels;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'repository': repository,
    'title': title,
    'mustBeTrue': mustBeTrue,
    'size': ?size,
    'estimateMinutes': ?estimateMinutes,
    'worker': ?worker,
    'seen': seen,
    'proposedBy': ?proposedBy,
    'priority': ?priority,
    'story': ?story,
    'state': ?state,
    'confirm': ?confirm,
    'labels': ?labels,
  };

  @override
  String toString() =>
      'NewIssueRequest(requestKey, repository, title, mustBeTrue, size, estimateMinutes, worker, seen, proposedBy, priority, story, state, confirm, labels)';
}

/// One new issue. Without a state the issue is made in the workflow's first state. Under a story that stands in the
/// pre-analysis it is made in the first state after it, whatever open state is named; a closed or unknown state is
/// refused.
final class NewItem {
  const NewItem({
    required this.key,
    required this.repository,
    required this.title,
    required this.parts,
    this.size,
    this.estimateMinutes,
    this.state,
    this.priority,
    this.worker,
    this.story,
    this.blockedBy,
  });

  factory NewItem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return NewItem(
      key: members.required('key', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      parts: members.required('parts', TextParts.fromJson),
      size: members.optional('size', Members.text),
      estimateMinutes: members.optional('estimateMinutes', Members.whole),
      state: members.optional('state', Members.text),
      priority: members.optional('priority', Members.text),
      worker: members.optional('worker', Members.text),
      story: members.optional('story', Members.text),
      blockedBy: members.optional('blockedBy', Members.listOf(Members.text)),
    );
  }

  final String key;

  final String repository;

  final String title;

  /// The text by parts; whatMustBeTrue is required.
  final TextParts parts;

  /// One of [Size], or a word this code does not know.
  final String? size;

  /// The issue's estimate in minutes, written with its other field values in the save that makes it, within the bounds
  /// setIssueFields takes; one out of bounds refuses the whole change before anything is written. Left out, the issue
  /// has none.
  final int? estimateMinutes;

  final String? state;

  /// One of [Priority], or a word this code does not know.
  final String? priority;

  /// One of [Worker], or a word this code does not know.
  final String? worker;

  final String? story;

  final List<String>? blockedBy;

  Map<String, Object?> toJson() => {
    'key': key,
    'repository': repository,
    'title': title,
    'parts': parts.toJson(),
    'size': ?size,
    'estimateMinutes': ?estimateMinutes,
    'state': ?state,
    'priority': ?priority,
    'worker': ?worker,
    'story': ?story,
    'blockedBy': ?blockedBy,
  };

  @override
  String toString() =>
      'NewItem(key, repository, title, parts, size, estimateMinutes, state, priority, worker, story, blockedBy)';
}

/// An analysis neither accepted nor ended.
final class OpenAnalysis {
  const OpenAnalysis({
    required this.analysis,
    required this.stories,
    required this.standing,
    required this.tasks,
    this.plan,
  });

  factory OpenAnalysis.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OpenAnalysis(
      analysis: members.required('analysis', Members.text),
      stories: members.required('stories', Members.listOf(Members.text)),
      standing: members.required('standing', Members.text),
      tasks: members.required('tasks', Members.listOf(AnalysisTask.fromJson)),
      plan: members.optional('plan', Members.text),
    );
  }

  final String analysis;

  final List<String> stories;

  /// One of [AnalysisStanding], or a word this code does not know.
  final String standing;

  /// The task of each of its agents that has one, by its machine, its project on Porelo and its name; empty before the
  /// start.
  final List<AnalysisTask> tasks;

  /// The id of the draft of a plan the analysis belongs to; absent where it belongs to none.
  final String? plan;

  Map<String, Object?> toJson() => {
    'analysis': analysis,
    'stories': stories,
    'standing': standing,
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'plan': ?plan,
  };

  @override
  String toString() => 'OpenAnalysis(analysis, stories, standing, tasks, plan)';
}

/// The board in short, as getOutline answers it.
final class Outline {
  const Outline({required this.revision, required this.stories, required this.issues, required this.next});

  factory Outline.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Outline(
      revision: members.required('revision', Members.text),
      stories: members.required('stories', Members.listOf(OutlineStory.fromJson)),
      issues: members.required('issues', Members.listOf(OutlineIssue.fromJson)),
      next: members.nullable('next', Members.text),
    );
  }

  final String revision;

  final List<OutlineStory> stories;

  /// The issues no story names that are not sub-issues of an issue a story names.
  final List<OutlineIssue> issues;

  /// The next page cursor, or null when the selection is complete.
  final String? next;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'stories': [for (final e1 in stories) e1.toJson()],
    'issues': [for (final e1 in issues) e1.toJson()],
    'next': next,
  };

  @override
  String toString() => 'Outline(revision, stories, issues, next)';
}

/// One issue in short; size and priority are null where the board shows none.
final class OutlineIssue {
  const OutlineIssue({
    required this.id,
    required this.title,
    required this.state,
    required this.size,
    required this.priority,
  });

  factory OutlineIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OutlineIssue(
      id: members.required('id', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      size: members.nullable('size', Members.text),
      priority: members.nullable('priority', Members.text),
    );
  }

  final String id;

  final String title;

  final String state;

  final String? size;

  final String? priority;

  Map<String, Object?> toJson() => {'id': id, 'title': title, 'state': state, 'size': size, 'priority': priority};

  @override
  String toString() => 'OutlineIssue(id, title, state, size, priority)';
}

/// One story in short.
final class OutlineStory {
  const OutlineStory({
    required this.id,
    required this.title,
    required this.state,
    required this.priority,
    required this.issues,
  });

  factory OutlineStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OutlineStory(
      id: members.required('id', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      priority: members.required('priority', Members.text),
      issues: members.required('issues', Members.listOf(OutlineIssue.fromJson)),
    );
  }

  final String id;

  final String title;

  final String state;

  final String priority;

  final List<OutlineIssue> issues;

  Map<String, Object?> toJson() => {
    'id': id,
    'title': title,
    'state': state,
    'priority': priority,
    'issues': [for (final e1 in issues) e1.toJson()],
  };

  @override
  String toString() => 'OutlineStory(id, title, state, priority, issues)';
}

final class OwnSectionEdit {
  const OwnSectionEdit({required this.heading, this.as, required this.text});

  factory OwnSectionEdit.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return OwnSectionEdit(
      heading: members.required('heading', Members.text),
      as: members.optional('as', Members.text),
      text: members.nullable('text', Members.text),
    );
  }

  /// The heading's text after the two hashes: one line without control characters or #, with no space at either end. It
  /// is none of a part's, nor Also needs, nor Attachments.
  final String heading;

  /// A new heading for this existing section, renamed in place. It must be absent from the body and from the other
  /// section entries, and must not be a part's heading, Also needs or Attachments. Requires a non-null text. Its text
  /// follows the same one-line rules as heading.
  final String? as;

  /// The section's text without its heading, or null to remove the section.
  final String? text;

  Map<String, Object?> toJson() => {'heading': heading, 'as': ?as, 'text': text};

  @override
  String toString() => 'OwnSectionEdit(heading, as, text)';
}

final class ParagraphEdit {
  const ParagraphEdit({required this.text, required this.now});

  factory ParagraphEdit.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ParagraphEdit(text: members.required('text', Members.text), now: members.nullable('now', Members.text));
  }

  /// The whole loose paragraph as getIssueParts gives it, without its final line ending.
  final String text;

  /// One paragraph without a lead or heading, or null to remove it with its separating blank line.
  final String? now;

  Map<String, Object?> toJson() => {'text': text, 'now': now};

  @override
  String toString() => 'ParagraphEdit(text, now)';
}

/// The reason of one issue a Start answers with a new run in place of the run named, as the person saw it.
final class PassOver {
  const PassOver({required this.issue, required this.reason, required this.run});

  factory PassOver.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PassOver(
      issue: members.required('issue', Members.text),
      reason: members.required('reason', Members.text),
      run: members.required('run', Members.text),
    );
  }

  final String issue;

  /// One of [PassOverReason], or a word this code does not know.
  final String reason;

  final String run;

  Map<String, Object?> toJson() => {'issue': issue, 'reason': reason, 'run': run};

  @override
  String toString() => 'PassOver(issue, reason, run)';
}

/// The known words; a later version may add one.
abstract final class PassOverReason {
  static const nextStepUnavailable = 'NEXT_STEP_UNAVAILABLE';
  static const saveRefused = 'SAVE_REFUSED';
  static const stopped = 'STOPPED';
  static const failed = 'FAILED';
  static const stoppedOnReport = 'STOPPED_ON_REPORT';

  static const values = [nextStepUnavailable, saveRefused, stopped, failed, stoppedOnReport];
}

/// A save of the project's queue not yet ended: QUEUED while it waits whole, SAVING while it is being written or a part
/// of it is written and the rest waits, with what it changes, in the lines `GET /projects/{project}/saves` carries,
/// each naming its item as `target`.
final class PendingSave {
  const PendingSave({required this.id, required this.state, required this.changes});

  factory PendingSave.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PendingSave(
      id: members.required('id', Members.text),
      state: members.required('state', Members.text),
      changes: members.required('changes', Members.listOf(HeldChange.fromJson)),
    );
  }

  final String id;

  /// One of [PendingSaveState], or a word this code does not know.
  final String state;

  final List<HeldChange> changes;

  Map<String, Object?> toJson() => {
    'id': id,
    'state': state,
    'changes': [for (final e1 in changes) e1.toJson()],
  };

  @override
  String toString() => 'PendingSave(id, state, changes)';
}

/// The known words; a later version may add one.
abstract final class PendingSaveState {
  static const queued = 'QUEUED';
  static const saving = 'SAVING';

  static const values = [queued, saving];
}

/// One column of the board and its states.
final class Phase {
  const Phase({required this.name, required this.states});

  factory Phase.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Phase(
      name: members.required('name', Members.text),
      states: members.required('states', Members.listOf(Members.text)),
    );
  }

  final String name;

  /// The names of the column's states, in order.
  final List<String> states;

  Map<String, Object?> toJson() => {'name': name, 'states': states};

  @override
  String toString() => 'Phase(name, states)';
}

/// A project's plan as last computed.
final class Plan {
  const Plan({
    required this.id,
    this.name,
    required this.state,
    required this.revision,
    required this.bounds,
    required this.held,
    this.ended,
    required this.stories,
    this.placements,
    this.done,
    this.agents,
    this.lanes,
    this.tokensUsed,
    required this.calibration,
    this.conversation,
    this.deputy,
    this.inputs,
  });

  factory Plan.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Plan(
      id: members.required('id', Members.text),
      name: members.optional('name', Members.text),
      state: members.required('state', Members.text),
      revision: members.required('revision', Members.whole),
      bounds: members.required('bounds', PlanBounds.fromJson),
      held: members.required('held', Members.listOf(PlanReason.fromJson)),
      ended: members.optional('ended', PlanReason.fromJson),
      stories: members.required('stories', Members.listOf(PlanStory.fromJson)),
      placements: members.optional('placements', Members.listOf(PlanPlacement.fromJson)),
      done: members.optional('done', Members.listOf(PlanDone.fromJson)),
      agents: members.optional('agents', Members.listOf(Members.text)),
      lanes: members.optional('lanes', Members.listOf(PlanLane.fromJson)),
      tokensUsed: members.optional('tokensUsed', Members.whole),
      calibration: members.required('calibration', PlanCalibration.fromJson),
      conversation: members.optional('conversation', Members.text),
      deputy: members.optional('deputy', PlanDeputy.fromJson),
      inputs: members.optional('inputs', PlanInputsInForce.fromJson),
    );
  }

  final String id;

  /// The plan's name as the person gave it with renamePlan; absent while it has none, where the window shows `Plan
  /// <id>`.
  final String? name;

  /// One of [PlanState], or a word this code does not know.
  final String state;

  /// The revision of the plan's last event; endPlan and setPlanInputs send it back as `seen`.
  final int revision;

  final PlanBounds bounds;

  /// Why the plan is held, empty while it is not.
  final List<PlanReason> held;

  /// Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended it; ENDED_REVIEWED, every issue of
  /// it stands in review or is closed; ENDED_TIME, its end time passed.
  final PlanReason? ended;

  /// Each story of the plan's scope and each issue of no story it holds, in the plan's order: as the person's last
  /// order has them, those it does not name last; while the person set none, the stories first, then the issues of no
  /// story, each in the order they joined.
  final List<PlanStory> stories;

  /// The groups' placements in order, only when asked for with `placements=true`.
  final List<PlanPlacement>? placements;

  /// The work of a running plan that is done, each as it was built, ordered by start; only when asked for with
  /// `placements=true`, absent for a draft and an ended plan.
  final List<PlanDone>? done;

  /// The agents the plan's work rules made responsible for repositories when it started, for a draft when it was
  /// drafted, each name once, in the order the rules name them. A placement's lane has one of these names, or that of a
  /// repository the rules name no agent for. The list does not change while the plan runs, whether or not an agent has
  /// work in it now, so the window gives each agent a color that stays. Only when asked for with `placements=true`, for
  /// a draft and an ended plan too; absent where the work rules name no agent.
  final List<String>? agents;

  /// Each lane's agent's answer from the plan's last analysis: the most sub-agents that make sense for its work. Absent
  /// before a first analysis.
  final List<PlanLane>? lanes;

  /// The tokens the plan's tasks used, cache reads included, from Porelo's task records, beside the bound in
  /// `bounds.tokens`; absent for a draft and wherever the figure is not known whole, never 0 in its place, and in the
  /// answers of the plan's writes.
  final int? tokensUsed;

  final PlanCalibration calibration;

  /// The name of the plan's chat within its project, `plan-<plan id>`, which the window opens in the person's own
  /// client; in every answer of a plan but a draft's, which has no chat, and that of a plan whose id is too long to
  /// name one. The plan's new tasks are in it, the readers of landed work among them; a reader of work nobody has
  /// reviewed is not, nor is a rework that goes on in an open pull request as a new task.
  final String? conversation;

  /// The plan's deputy: whether the person has it switched on, whether it runs, when it ran and what it did. A plan
  /// never waits for it. Absent where the work rules name no role of a deputy, and where several plans are listed.
  final PlanDeputy? deputy;

  /// What the plan is placed by now beside the board, whoever set it; absent for a draft and an ended plan, and where
  /// several plans are listed.
  final PlanInputsInForce? inputs;

  Map<String, Object?> toJson() => {
    'id': id,
    'name': ?name,
    'state': state,
    'revision': revision,
    'bounds': bounds.toJson(),
    'held': [for (final e1 in held) e1.toJson()],
    'ended': ?ended?.toJson(),
    'stories': [for (final e1 in stories) e1.toJson()],
    if (placements case final v1?) 'placements': [for (final e2 in v1) e2.toJson()],
    if (done case final v1?) 'done': [for (final e2 in v1) e2.toJson()],
    'agents': ?agents,
    if (lanes case final v1?) 'lanes': [for (final e2 in v1) e2.toJson()],
    'tokensUsed': ?tokensUsed,
    'calibration': calibration.toJson(),
    'conversation': ?conversation,
    'deputy': ?deputy?.toJson(),
    'inputs': ?inputs?.toJson(),
  };

  @override
  String toString() =>
      'Plan(id, name, state, revision, bounds, held, ended, stories, placements, done, agents, lanes, tokensUsed, calibration, conversation, deputy, inputs)';
}

/// What the plan promised a story when it joined the running plan, frozen then.
final class PlanBaseline {
  const PlanBaseline({required this.at, required this.end});

  factory PlanBaseline.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanBaseline(at: members.required('at', Members.text), end: members.required('end', Members.text));
  }

  /// When the story joined and its baseline was frozen.
  final String at;

  /// The end the story was planned for when it joined.
  final String end;

  Map<String, Object?> toJson() => {'at': at, 'end': end};

  @override
  String toString() => 'PlanBaseline(at, end)';
}

/// One more blocker of an issue, which counts in this plan alone. The tracker's blockers stay. One the issue already
/// has in this plan or on the tracker changes nothing, and no call takes one away again.
final class PlanBlockerChange {
  const PlanBlockerChange({required this.issue, required this.blockedBy});

  factory PlanBlockerChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanBlockerChange(
      issue: members.required('issue', Members.text),
      blockedBy: members.required('blockedBy', Members.text),
    );
  }

  /// The issue that waits.
  final String issue;

  /// The issue it waits for.
  final String blockedBy;

  Map<String, Object?> toJson() => {'issue': issue, 'blockedBy': blockedBy};

  @override
  String toString() => 'PlanBlockerChange(issue, blockedBy)';
}

/// One usage bound of a plan that is reached, and the tokens used against it.
final class PlanBoundReached {
  const PlanBoundReached({this.model, required this.bound, this.used});

  factory PlanBoundReached.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanBoundReached(
      model: members.optional('model', Members.text),
      bound: members.required('bound', Members.whole),
      used: members.optional('used', Members.whole),
    );
  }

  /// The model the bound is for; absent for the plan's total.
  final String? model;

  /// The bound in tokens, cache reads included.
  final int bound;

  /// The tokens the plan's tasks used, as Porelo's task records gave them at the planner's last look at what to start;
  /// absent where they do not give every token, which counts as reached.
  final int? used;

  Map<String, Object?> toJson() => {'model': ?model, 'bound': bound, 'used': ?used};

  @override
  String toString() => 'PlanBoundReached(model, bound, used)';
}

/// The plan's end and its usage bound in tokens.
final class PlanBounds {
  const PlanBounds({required this.end, required this.tokens, this.perModel, this.storyBounds, this.storyUsed});

  factory PlanBounds.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanBounds(
      end: members.required('end', Members.text),
      tokens: members.required('tokens', Members.whole),
      perModel: members.optional('perModel', Members.mapOf(Members.whole)),
      storyBounds: members.optional('storyBounds', Members.mapOf(PlanStoryBound.fromJson)),
      storyUsed: members.optional('storyUsed', Members.mapOf(PlanStoryUsed.fromJson)),
    );
  }

  /// When the plan ends at the latest.
  final String end;

  /// The usage bound in tokens in total, cache reads included.
  final int tokens;

  /// The usage bound per model, by the model's name, where one is set.
  final Map<String, int>? perModel;

  /// Per story, by its id, how many issues and minutes the assistant may add, where one is set.
  final Map<String, PlanStoryBound>? storyBounds;

  /// Per story, by its id, what the assistant added of its bound in this plan; a story of storyBounds that is absent
  /// here has nothing added. Absent for a draft, and where nothing was added yet.
  final Map<String, PlanStoryUsed>? storyUsed;

  Map<String, Object?> toJson() => {
    'end': end,
    'tokens': tokens,
    'perModel': ?perModel,
    if (storyBounds case final v1?) 'storyBounds': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
    if (storyUsed case final v1?) 'storyUsed': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
  };

  @override
  String toString() => 'PlanBounds(end, tokens, perModel, storyBounds, storyUsed)';
}

/// Throughput frozen at start, or the calibration a draft would use now.
final class PlanCalibration {
  const PlanCalibration({required this.factor, required this.source, required this.stories, required this.plans});

  factory PlanCalibration.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanCalibration(
      factor: members.required('factor', Members.fraction),
      source: members.required('source', Members.text),
      stories: members.required('stories', Members.whole),
      plans: members.required('plans', Members.whole),
    );
  }

  /// The whole-estimate multiplier; 1 before enough measurements exist.
  final double factor;

  /// One of [PlanCalibrationSource], or a word this code does not know.
  final String source;

  /// Finished stories and issues of no story with usable spans.
  final int stories;

  /// Distinct ordinary plans supplying the usable spans.
  final int plans;

  Map<String, Object?> toJson() => {'factor': factor, 'source': source, 'stories': stories, 'plans': plans};

  @override
  String toString() => 'PlanCalibration(factor, source, stories, plans)';
}

/// The known words; a later version may add one.
abstract final class PlanCalibrationSource {
  static const measured = 'MEASURED';
  static const none = 'NONE';

  static const values = [measured, none];
}

/// One issue of the board, judged as a draft that holds it alone would be. It is judged with the first story of the
/// board that lists it; a sub-issue no story lists, with the first that lists the issue it is directly a part of; else
/// with none.
final class PlanCandidate {
  const PlanCandidate({
    required this.issue,
    this.estimate,
    required this.built,
    required this.ready,
    required this.reasons,
  });

  factory PlanCandidate.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanCandidate(
      issue: members.required('issue', Members.text),
      estimate: members.optional('estimate', Members.fraction),
      built: members.required('built', Members.flag),
      ready: members.required('ready', Members.flag),
      reasons: members.required('reasons', Members.listOf(PlanCandidateReason.fromJson)),
    );
  }

  /// The issue's id.
  final String issue;

  /// The issue's estimate in minutes, which need not be whole; absent where it has none.
  final double? estimate;

  /// Whether it stands in review or later, or is closed.
  final bool built;

  /// Whether a draft could release it together with the blockers its `reasons` name: true only where nothing else
  /// stands against it and for each blocker a DEPENDENCY_OUTSIDE names, the blocker or the issue it is a part of is
  /// itself ready, followed through that one's own blockers. A missing field Plan is left out of account; `planField`
  /// says it.
  final bool ready;

  /// What stands against it, in the order of the kinds; empty when nothing does.
  final List<PlanCandidateReason> reasons;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'estimate': ?estimate,
    'built': built,
    'ready': ready,
    'reasons': [for (final e1 in reasons) e1.toJson()],
  };

  @override
  String toString() => 'PlanCandidate(issue, estimate, built, ready, reasons)';
}

/// One thing that stands against an issue: a draft's check, without how it is settled in a draft. NO_PLAN_FIELD,
/// NOT_IN_STORY, ANALYSIS_NOT_ACCEPTED and ANALYSIS_NOT_MADE never come here, since they are said of a draft.
/// NOT_ON_BOARD comes for an id that two issues of the board share: it stands once among the candidates, without an
/// estimate, neither built nor ready.
final class PlanCandidateReason {
  const PlanCandidateReason({required this.kind, this.names});

  factory PlanCandidateReason.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanCandidateReason(
      kind: members.required('kind', Members.text),
      names: members.optional('names', Members.text),
    );
  }

  /// DEPENDENCY_OUTSIDE comes once for each blocker a draft would be refused for. Picking the blocker, or the issue it
  /// is a part of, settles it, so it leaves the issue ready where one of the two is itself ready. Where neither is, the
  /// issue is not ready, and its DEPENDENCY_OUTSIDE stays among the reasons.
  ///
  /// One of [PlanDraftCheckKind], or a word this code does not know.
  final String kind;

  /// What the reason names besides, as `names` of PlanDraftCheck does for its kind; absent where that names nothing.
  final String? names;

  Map<String, Object?> toJson() => {'kind': kind, 'names': ?names};

  @override
  String toString() => 'PlanCandidateReason(kind, names)';
}

/// What a draft could hold of the board, as planCandidates answers it.
final class PlanCandidates {
  const PlanCandidates({required this.revision, required this.planField, required this.candidates});

  factory PlanCandidates.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanCandidates(
      revision: members.required('revision', Members.text),
      planField: members.required('planField', Members.flag),
      candidates: members.required('candidates', Members.listOf(PlanCandidate.fromJson)),
    );
  }

  /// The board's revision the answer was judged on.
  final String revision;

  /// Whether the project's board has the text field Plan, which a released plan marks its issues in. Without it no
  /// draft of the project can be released, whatever `ready` says of an issue; a project kept in a local directory keeps
  /// no plans.
  final bool planField;

  /// The issues of the board, those of no story among them, in the board's order; with `text` only those it finds.
  final List<PlanCandidate> candidates;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'planField': planField,
    'candidates': [for (final e1 in candidates) e1.toJson()],
  };

  @override
  String toString() => 'PlanCandidates(revision, planField, candidates)';
}

/// A plan's deputy, which runs only while the person has it switched on; a draft's says OFF with empty lists.
final class PlanDeputy {
  const PlanDeputy({required this.state, this.why, required this.switches, required this.ran, required this.acts});

  factory PlanDeputy.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDeputy(
      state: members.required('state', Members.text),
      why: members.optional('why', Members.text),
      switches: members.required('switches', Members.listOf(PlanDeputySwitch.fromJson)),
      ran: members.required('ran', Members.listOf(PlanDeputyRun.fromJson)),
      acts: members.required('acts', Members.listOf(PlanDeputyAct.fromJson)),
    );
  }

  /// OFF: switched off, or the plan is a draft or ended, whatever was switched last, so none is started and no answer
  /// or report of one is taken. STARTING: switched on, and its task has not called yet. RUNNING: switched on, and its
  /// task is live. NOT_RUNNING: switched on, and none is live for the reason `why` names, one that fell silent
  /// included; one starts by itself once the reason is gone, and the plan goes on meanwhile. Whatever the state but
  /// RUNNING, the last of `ran` without `until` may be a task that is stopped and not gone yet, which takes no part any
  /// more.
  ///
  /// One of [PlanDeputyState], or a word this code does not know.
  final String state;

  /// Why it does not run, in plain words for the person, never empty, Porelo's own words at its end where Porelo
  /// refused the start; the planner adds no name, no account and no path of its own. Present exactly with NOT_RUNNING.
  final String? why;

  /// Each time the person switched it on or off, in their order; the plan's end is none of them. Of a long history the
  /// oldest entries may be dropped, as of `ran` and `acts`, so `state` alone says what holds now.
  final List<PlanDeputySwitch> switches;

  /// Each time it ran, in their order.
  final List<PlanDeputyRun> ran;

  /// Each answer and each report, in their order; a report of a task with several issues is one act for each.
  final List<PlanDeputyAct> acts;

  Map<String, Object?> toJson() => {
    'state': state,
    'why': ?why,
    'switches': [for (final e1 in switches) e1.toJson()],
    'ran': [for (final e1 in ran) e1.toJson()],
    'acts': [for (final e1 in acts) e1.toJson()],
  };

  @override
  String toString() => 'PlanDeputy(state, why, switches, ran, acts)';
}

/// One act of a plan's deputy: an answer, with `answer` alone, or a report, with `finding` and `outcome`.
final class PlanDeputyAct {
  const PlanDeputyAct({required this.at, required this.issue, this.answer, this.finding, this.outcome});

  factory PlanDeputyAct.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDeputyAct(
      at: members.required('at', Members.text),
      issue: members.required('issue', Members.text),
      answer: members.optional('answer', Members.text),
      finding: members.optional('finding', Members.text),
      outcome: members.optional('outcome', Members.text),
    );
  }

  final String at;

  final String issue;

  /// One of [DeputyAnswerWord], or a word this code does not know.
  final String? answer;

  /// One of [ReportFindingWord], or a word this code does not know.
  final String? finding;

  /// One of [ReportOutcome], or a word this code does not know.
  final String? outcome;

  Map<String, Object?> toJson() => {
    'at': at,
    'issue': issue,
    'answer': ?answer,
    'finding': ?finding,
    'outcome': ?outcome,
  };

  @override
  String toString() => 'PlanDeputyAct(at, issue, answer, finding, outcome)';
}

/// Whether the plan's deputy is to be switched on. It carries no revision, since it sets one value whole and the plan's
/// revision moves on by itself.
final class PlanDeputyRequest {
  const PlanDeputyRequest({required this.on});

  factory PlanDeputyRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDeputyRequest(on: members.required('on', Members.flag));
  }

  /// True switches it on, false off.
  final bool on;

  Map<String, Object?> toJson() => {'on': on};

  @override
  String toString() => 'PlanDeputyRequest(on)';
}

/// One time a plan's deputy ran.
final class PlanDeputyRun {
  const PlanDeputyRun({required this.since, this.until, this.weaker, this.runtime, this.lacks});

  factory PlanDeputyRun.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDeputyRun(
      since: members.required('since', Members.text),
      until: members.optional('until', Members.text),
      weaker: members.optional('weaker', Members.flag),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
    );
  }

  final String since;

  /// Absent while it runs.
  final String? until;

  /// Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner
  /// keeps no rule of its own. Absent, it reads as true.
  final bool? weaker;

  /// The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too.
  /// Absent, it is not known.
  final String? runtime;

  /// The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks
  /// none; absent, nothing is known, which is never read as lacking none.
  final List<String>? lacks;

  Map<String, Object?> toJson() => {
    'since': since,
    'until': ?until,
    'weaker': ?weaker,
    'runtime': ?runtime,
    'lacks': ?lacks,
  };

  @override
  String toString() => 'PlanDeputyRun(since, until, weaker, runtime, lacks)';
}

/// The known words; a later version may add one.
abstract final class PlanDeputyState {
  static const off = 'OFF';
  static const starting = 'STARTING';
  static const running = 'RUNNING';
  static const notRunning = 'NOT_RUNNING';

  static const values = [off, starting, running, notRunning];
}

/// One time the person switched a plan's deputy.
final class PlanDeputySwitch {
  const PlanDeputySwitch({required this.at, required this.on});

  factory PlanDeputySwitch.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDeputySwitch(at: members.required('at', Members.text), on: members.required('on', Members.flag));
  }

  final String at;

  /// True for on, false for off.
  final bool on;

  Map<String, Object?> toJson() => {'at': at, 'on': on};

  @override
  String toString() => 'PlanDeputySwitch(at, on)';
}

/// One issue's work that landed, over the one task of the plan that built or reworked it. An issue built and then
/// reworked has one each. A reading has none, nor has an issue done without a task of this plan.
final class PlanDone {
  const PlanDone({
    required this.group,
    required this.issue,
    this.shortName,
    this.title,
    this.size,
    this.link,
    required this.lane,
    this.subLane,
    this.repository,
    required this.start,
    required this.end,
  });

  factory PlanDone.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDone(
      group: members.required('group', Members.text),
      issue: members.required('issue', Members.text),
      shortName: members.optional('shortName', Members.text),
      title: members.optional('title', Members.text),
      size: members.optional('size', Members.text),
      link: members.optional('link', Members.text),
      lane: members.required('lane', Members.text),
      subLane: members.optional('subLane', Members.text),
      repository: members.optional('repository', Members.text),
      start: members.required('start', Members.text),
      end: members.required('end', Members.text),
    );
  }

  /// The group the issue has among the placements.
  final String group;

  final String issue;

  /// The issue's short name; absent where the board does not hold it.
  final String? shortName;

  /// The issue's title as the tracker holds it; absent where the planner does not hold it.
  final String? title;

  /// The issue's size; absent where it has none.
  ///
  /// One of [PlanDoneSize], or a word this code does not know.
  final String? size;

  /// The issue on the tracker; absent where the planner does not hold it.
  final String? link;

  /// The lane its task worked on, named as a placement's.
  final String lane;

  /// The sub-lane it stands on, named as a placement's; absent on the agent's own row. No two of the plan's done work
  /// stand on one sub-lane at once.
  final String? subLane;

  /// The repository whose task worked it, by its name; absent where the planner names none.
  final String? repository;

  /// When its task started.
  final String start;

  /// When its task ended; the work is done since it landed, which may be later.
  final String end;

  Map<String, Object?> toJson() => {
    'group': group,
    'issue': issue,
    'shortName': ?shortName,
    'title': ?title,
    'size': ?size,
    'link': ?link,
    'lane': lane,
    'subLane': ?subLane,
    'repository': ?repository,
    'start': start,
    'end': end,
  };

  @override
  String toString() => 'PlanDone(group, issue, shortName, title, size, link, lane, subLane, repository, start, end)';
}

/// The known words; a later version may add one.
abstract final class PlanDoneSize {
  static const xs = 'XS';
  static const s = 'S';
  static const m = 'M';
  static const l = 'L';
  static const xl = 'XL';

  static const values = [xs, s, m, l, xl];
}

/// A plan's draft with its open checks on the board as last read, and its plan placed on that board. Nothing of it
/// runs; it is not to be acted on until the person releases it.
final class PlanDraft {
  const PlanDraft({
    required this.id,
    this.name,
    required this.revision,
    required this.made,
    this.draftAnalysis,
    required this.issues,
    required this.checks,
    required this.modes,
    required this.plan,
    required this.release,
  });

  factory PlanDraft.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraft(
      id: members.required('id', Members.text),
      name: members.optional('name', Members.text),
      revision: members.required('revision', Members.whole),
      made: members.required('made', Members.text),
      draftAnalysis: members.optional('draftAnalysis', Members.text),
      issues: members.required('issues', Members.listOf(PlanDraftIssue.fromJson)),
      checks: members.required('checks', Members.listOf(PlanDraftCheck.fromJson)),
      modes: members.required('modes', Members.listOf(PlanDraftModes.fromJson)),
      plan: members.required('plan', Plan.fromJson),
      release: members.required('release', PlanDraftRelease.fromJson),
    );
  }

  final String id;

  /// The draft's name as the person gave it; absent while it has none.
  final String? name;

  /// The revision of the draft's last event; putDraft, deleteDraft and releasePlan send it back as `seen`.
  final int revision;

  /// When the draft was made; a later change of it does not move it.
  final String made;

  /// The id of the draft's analysis, which getAnalysis answers; absent where the work rules ask for none, the draft
  /// holds no story, or none could be made, which the check ANALYSIS_NOT_MADE says.
  final String? draftAnalysis;

  /// The draft's issues in the person's order.
  final List<PlanDraftIssue> issues;

  /// The open checks, in the draft's order and per issue in the order of their kinds; empty when it may be released.
  final List<PlanDraftCheck> checks;

  /// The work modes of each story and issue of no story whose order would be made, in the draft's order: none for a run
  /// whose issues a person works alone or whose order would be refused.
  final List<PlanDraftModes> modes;

  /// The plan a release now would start, in state DRAFT and at the draft's revision, with its placements unless
  /// getDraft is asked without them: each open issue of the draft the board holds on its agent's lane with its forecast
  /// time, counted as ready to start whatever its open checks. One that waits on an issue outside the draft has no time
  /// and the reason BLOCKED_BY; one without an estimate is marked `unestimated`. An issue the board does not hold, or a
  /// closed one, has no placement; a draft of no issue has no story and no placement. Computed at each answer and never
  /// kept. Its bounds are the end and tokens a release proposes, from the work rules at this answer, else 12 hours and
  /// 600,000,000 tokens.
  final Plan plan;

  final PlanDraftRelease release;

  Map<String, Object?> toJson() => {
    'id': id,
    'name': ?name,
    'revision': revision,
    'made': made,
    'draftAnalysis': ?draftAnalysis,
    'issues': [for (final e1 in issues) e1.toJson()],
    'checks': [for (final e1 in checks) e1.toJson()],
    'modes': [for (final e1 in modes) e1.toJson()],
    'plan': plan.toJson(),
    'release': release.toJson(),
  };

  @override
  String toString() => 'PlanDraft(id, name, revision, made, draftAnalysis, issues, checks, modes, plan, release)';
}

/// One open check of a draft.
final class PlanDraftCheck {
  const PlanDraftCheck({required this.kind, required this.issue, this.names, required this.settles});

  factory PlanDraftCheck.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftCheck(
      kind: members.required('kind', Members.text),
      issue: members.required('issue', Members.text),
      names: members.optional('names', Members.text),
      settles: members.required('settles', Members.listOf(Members.text)),
    );
  }

  /// One of [PlanDraftCheckKind], or a word this code does not know.
  final String kind;

  /// The draft's issue the check stands on.
  final String issue;

  /// What the check names besides: the field for NO_PLAN_FIELD, the state for NOT_IN_BACKLOG, the story for
  /// NOT_IN_STORY, the blocker for DEPENDENCY_OUTSIDE, the plan's id for HELD_BY_PLAN and STORY_HELD, or the field's
  /// text where it is no plan's mark, the draft's analysis for ANALYSIS_NOT_ACCEPTED, why none could be made for
  /// ANALYSIS_NOT_MADE, in one line of the planner's words; absent for the others, and for ANALYSIS_NOT_MADE while no
  /// reason is kept, as after a restart of the planner.
  final String? names;

  /// How the person may settle it in the draft, in this order; empty for a check settled outside the draft:
  /// NO_PLAN_FIELD, which the person settles by adding the text field Plan to the project's board,
  /// ANALYSIS_NOT_ACCEPTED, which the person settles by accepting the draft's analysis, and ANALYSIS_NOT_MADE, which
  /// goes once the planner made the analysis, tried again at the person's next read of the draft and at its release.
  ///
  /// One of [PlanDraftSettle], or a word this code does not know.
  final List<String> settles;

  Map<String, Object?> toJson() => {'kind': kind, 'issue': issue, 'names': ?names, 'settles': settles};

  @override
  String toString() => 'PlanDraftCheck(kind, issue, names, settles)';
}

/// The known words; a later version may add one.
abstract final class PlanDraftCheckKind {
  static const noPlanField = 'NO_PLAN_FIELD';
  static const notOnBoard = 'NOT_ON_BOARD';
  static const notInStory = 'NOT_IN_STORY';
  static const notInBacklog = 'NOT_IN_BACKLOG';
  static const noEstimate = 'NO_ESTIMATE';
  static const dependencyOutside = 'DEPENDENCY_OUTSIDE';
  static const heldByPlan = 'HELD_BY_PLAN';
  static const storyHeld = 'STORY_HELD';
  static const analysisNotAccepted = 'ANALYSIS_NOT_ACCEPTED';
  static const analysisNotMade = 'ANALYSIS_NOT_MADE';

  static const values = [
    noPlanField,
    notOnBoard,
    notInStory,
    notInBacklog,
    noEstimate,
    dependencyOutside,
    heldByPlan,
    storyHeld,
    analysisNotAccepted,
    analysisNotMade,
  ];
}

/// The issues of a new draft, in the person's order.
final class PlanDraftCreateRequest {
  const PlanDraftCreateRequest({required this.issues});

  factory PlanDraftCreateRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftCreateRequest(issues: members.required('issues', Members.listOf(PlanDraftIssue.fromJson)));
  }

  final List<PlanDraftIssue> issues;

  Map<String, Object?> toJson() => {
    'issues': [for (final e1 in issues) e1.toJson()],
  };

  @override
  String toString() => 'PlanDraftCreateRequest(issues)';
}

/// One issue of a draft, with its story or none.
final class PlanDraftIssue {
  const PlanDraftIssue({required this.issue, this.story});

  factory PlanDraftIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftIssue(
      issue: members.required('issue', Members.text),
      story: members.optional('story', Members.text),
    );
  }

  final String issue;

  /// The story it is chosen with, which holds it or its parent; absent for an issue of no story.
  final String? story;

  Map<String, Object?> toJson() => {'issue': issue, 'story': ?story};

  @override
  String toString() => 'PlanDraftIssue(issue, story)';
}

/// The work mode the person chose for one story, or one issue of no story, of a draft.
final class PlanDraftModeChoice {
  const PlanDraftModeChoice({required this.run, required this.mode});

  factory PlanDraftModeChoice.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftModeChoice(
      run: members.required('run', Members.text),
      mode: members.required('mode', Members.text),
    );
  }

  /// The story's id, or the issue's id for an issue of no story.
  final String run;

  /// One of the modes the draft answer offers for the run.
  final String mode;

  Map<String, Object?> toJson() => {'run': run, 'mode': mode};

  @override
  String toString() => 'PlanDraftModeChoice(run, mode)';
}

/// The work modes of one story, or one issue of no story, of a draft, as its order would be judged on the board as last
/// read.
final class PlanDraftModes {
  const PlanDraftModes({required this.run, required this.offered, required this.chosen, required this.picked});

  factory PlanDraftModes.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftModes(
      run: members.required('run', Members.text),
      offered: members.required('offered', Members.listOf(Members.text)),
      chosen: members.required('chosen', Members.text),
      picked: members.required('picked', Members.flag),
    );
  }

  /// The story's id, or the issue's id for an issue of no story.
  final String run;

  /// The modes its work rule names, in the rule's order.
  final List<String> offered;

  /// The mode its release orders it in: the person's choice, else the mode a plan takes by default, the unattended mode
  /// where the rule offers it, else the rule's first.
  final String chosen;

  /// Whether `chosen` is the person's choice; else it is the plan's default, which follows the work rules and which a
  /// window does not send back. A choice the rule no longer offers stays named, and the release is refused as
  /// InvalidSettings (400) until another is chosen.
  final bool picked;

  Map<String, Object?> toJson() => {'run': run, 'offered': offered, 'chosen': chosen, 'picked': picked};

  @override
  String toString() => 'PlanDraftModes(run, offered, chosen, picked)';
}

/// What a release of the draft has to name, as its orders would make them on the board as last read, counted by the
/// rules the orders follow and written nowhere: the tasks proposed are `firstTasks`, `heldBack`, `laterTasks`,
/// `deputyStarts` and `assistantStarts` together. A story whose order would be refused counts nothing.
final class PlanDraftRelease {
  const PlanDraftRelease({
    required this.firstTasks,
    required this.heldBack,
    required this.laterTasks,
    required this.deputyStarts,
    required this.assistantStarts,
    this.releaseRepositories,
    this.wholeProject,
    required this.byPerson,
  });

  factory PlanDraftRelease.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftRelease(
      firstTasks: members.required('firstTasks', Members.whole),
      heldBack: members.required('heldBack', Members.whole),
      laterTasks: members.required('laterTasks', Members.whole),
      deputyStarts: members.required('deputyStarts', Members.whole),
      assistantStarts: members.required('assistantStarts', Members.whole),
      releaseRepositories: members.optional('releaseRepositories', Members.listOf(ReleaseRepository.fromJson)),
      wholeProject: members.optional('wholeProject', Members.flag),
      byPerson: members.required('byPerson', Members.listOf(Members.text)),
    );
  }

  /// The first tasks of its stories and issues of no story the planner starts from the plan's stock with no press, one
  /// task working an issue with its blockers counted once.
  final int firstTasks;

  /// The first tasks of its issues a blocker or a wait holds back until it is done.
  final int heldBack;

  /// Issues a split adds later are in none of the counts. The readings and reworks the planner's reading rounds allow
  /// each open issue an agent works, held back ones included: one reading, and a rework and a reading for each further
  /// round.
  final int laterTasks;

  /// The starts of the plan's deputy over the time the plan is to run, also while it is switched off; 0 where the work
  /// rules name no deputy. They stand in no other count.
  final int deputyStarts;

  /// The starts of the plan's assistant over the time the plan is to run; 0 where the work rules name none. They stand
  /// in no other count.
  final int assistantStarts;

  /// The repositories its tasks may start in, as PlanStock's `releaseRepositories` names them once the plan runs;
  /// absent where a task's repository cannot be told.
  final List<ReleaseRepository>? releaseRepositories;

  /// Whether a task of it reads every repository of the project; present with `releaseRepositories`.
  final bool? wholeProject;

  /// Its issues a person works, in the draft's order: no order names them and nothing counts them, and the other issues
  /// of their stories start; each stays in the plan.
  final List<String> byPerson;

  Map<String, Object?> toJson() => {
    'firstTasks': firstTasks,
    'heldBack': heldBack,
    'laterTasks': laterTasks,
    'deputyStarts': deputyStarts,
    'assistantStarts': assistantStarts,
    if (releaseRepositories case final v1?) 'releaseRepositories': [for (final e2 in v1) e2.toJson()],
    'wholeProject': ?wholeProject,
    'byPerson': byPerson,
  };

  @override
  String toString() =>
      'PlanDraftRelease(firstTasks, heldBack, laterTasks, deputyStarts, assistantStarts, releaseRepositories, wholeProject, byPerson)';
}

/// A draft's issues, in the person's order, the work modes the person chose, and the draft's revision the person saw.
final class PlanDraftRequest {
  const PlanDraftRequest({required this.issues, this.modes, required this.seen});

  factory PlanDraftRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanDraftRequest(
      issues: members.required('issues', Members.listOf(PlanDraftIssue.fromJson)),
      modes: members.optional('modes', Members.listOf(PlanDraftModeChoice.fromJson)),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  final List<PlanDraftIssue> issues;

  /// The work mode the person chose for each story and issue of no story, whole: a run left out has no choice and is
  /// ordered in the plan's default, so absent or empty clears every choice. Each run once, one the draft's issues name,
  /// with a mode among the draft answer's `offered` for it; any other is refused as InvalidSettings and nothing is
  /// written.
  final List<PlanDraftModeChoice>? modes;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {
    'issues': [for (final e1 in issues) e1.toJson()],
    if (modes case final v1?) 'modes': [for (final e2 in v1) e2.toJson()],
    'seen': seen.toJson(),
  };

  @override
  String toString() => 'PlanDraftRequest(issues, modes, seen)';
}

/// The known words; a later version may add one.
abstract final class PlanDraftSettle {
  static const takeIn = 'TAKE_IN';
  static const leaveOut = 'LEAVE_OUT';

  static const values = [takeIn, leaveOut];
}

/// Ends the plan the person saw, while it runs.
final class PlanEndRequest {
  const PlanEndRequest({required this.seen});

  factory PlanEndRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanEndRequest(seen: members.required('seen', PlanSeen.fromJson));
  }

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'seen': seen.toJson()};

  @override
  String toString() => 'PlanEndRequest(seen)';
}

/// One change of the plan.
final class PlanEvent {
  const PlanEvent({
    required this.revision,
    required this.at,
    required this.kind,
    required this.maker,
    required this.reason,
    this.rule,
    required this.subject,
    required this.change,
  });

  factory PlanEvent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanEvent(
      revision: members.required('revision', Members.whole),
      at: members.required('at', Members.text),
      kind: members.required('kind', Members.text),
      maker: members.required('maker', PlanMaker.fromJson),
      reason: members.required('reason', PlanReason.fromJson),
      rule: members.optional('rule', Members.text),
      subject: members.required('subject', Members.text),
      change: members.required('change', Members.mapOf(Members.text)),
    );
  }

  final int revision;

  final String at;

  /// One of [PlanEventKind], or a word this code does not know.
  final String kind;

  final PlanMaker maker;

  final PlanReason reason;

  /// The work rule or right the change was made under, where one applies.
  final String? rule;

  /// What the change is about, by its id.
  final String subject;

  /// What changed, as members of strings.
  final Map<String, String> change;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'at': at,
    'kind': kind,
    'maker': maker.toJson(),
    'reason': reason.toJson(),
    'rule': ?rule,
    'subject': subject,
    'change': change,
  };

  @override
  String toString() => 'PlanEvent(revision, at, kind, maker, reason, rule, subject, change)';
}

/// The known words; a later version may add one.
abstract final class PlanEventKind {
  static const planStarted = 'PLAN_STARTED';
  static const planEnded = 'PLAN_ENDED';
  static const scopeChanged = 'SCOPE_CHANGED';
  static const boundChanged = 'BOUND_CHANGED';
  static const inputChanged = 'INPUT_CHANGED';
  static const planRenamed = 'PLAN_RENAMED';
  static const deputySwitchedOn = 'DEPUTY_SWITCHED_ON';
  static const deputySwitchedOff = 'DEPUTY_SWITCHED_OFF';
  static const draftChanged = 'DRAFT_CHANGED';
  static const runOrdered = 'RUN_ORDERED';
  static const placed = 'PLACED';
  static const reviewReached = 'REVIEW_REACHED';
  static const taskStarted = 'TASK_STARTED';
  static const taskEnded = 'TASK_ENDED';
  static const taskStopped = 'TASK_STOPPED';
  static const workAtGate = 'WORK_AT_GATE';
  static const workLanded = 'WORK_LANDED';
  static const issueMoved = 'ISSUE_MOVED';
  static const issueCreated = 'ISSUE_CREATED';
  static const attentionRaised = 'ATTENTION_RAISED';
  static const attentionAnswered = 'ATTENTION_ANSWERED';
  static const attentionLeft = 'ATTENTION_LEFT';
  static const planHeld = 'PLAN_HELD';
  static const planResumed = 'PLAN_RESUMED';
  static const usageReached = 'USAGE_REACHED';
  static const plannerAway = 'PLANNER_AWAY';

  static const values = [
    planStarted,
    planEnded,
    scopeChanged,
    boundChanged,
    inputChanged,
    planRenamed,
    deputySwitchedOn,
    deputySwitchedOff,
    draftChanged,
    runOrdered,
    placed,
    reviewReached,
    taskStarted,
    taskEnded,
    taskStopped,
    workAtGate,
    workLanded,
    issueMoved,
    issueCreated,
    attentionRaised,
    attentionAnswered,
    attentionLeft,
    planHeld,
    planResumed,
    usageReached,
    plannerAway,
  ];
}

/// One page of the plan's events.
final class PlanEvents {
  const PlanEvents({required this.events, this.next});

  factory PlanEvents.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanEvents(
      events: members.required('events', Members.listOf(PlanEvent.fromJson)),
      next: members.optional('next', Members.whole),
    );
  }

  final List<PlanEvent> events;

  /// The revision to pass as `since` for the following page; absent on the last page.
  final int? next;

  Map<String, Object?> toJson() => {
    'events': [for (final e1 in events) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'PlanEvents(events, next)';
}

/// One reason why the plan starts nothing now; CONVERSATION_UNREACHABLE, MEMORY_SHORT and SIGN_IN_NEEDED keep only the
/// starts they name, and the rest of the plan goes on. Porelo's hold after a restart is one of STARTS_HELD, named in
/// `holds` like every other.
final class PlanHeldReason {
  const PlanHeldReason({required this.code, required this.text, required this.holds, this.agent});

  factory PlanHeldReason.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanHeldReason(
      code: members.required('code', Members.text),
      text: members.required('text', Members.text),
      holds: members.required('holds', Members.listOf(StartsHold.fromJson)),
      agent: members.optional('agent', Members.text),
    );
  }

  /// STARTS_HELD: the account's unattended starts are held, `holds` names each, or none where Porelo did not say, which
  /// is never read as no hold. VAULT_LOCKED: the Porelo-Vault is locked; the placements rest on the last read
  /// (`placedAt`). USAGE_REACHED: the agents' usage limit is reached. RECORDS_UNREAD: Porelo's task records are not
  /// read yet. CONVERSATION_UNREACHABLE: a plan's chat cannot be reached now, in Porelo's words, which keeps that
  /// plan's tasks that start in its chat and passes by itself. FUNCTION_NOT_OFFERED: this machine's Porelo does not
  /// offer a function the plans' work needs, `text` names each; it passes by itself once they are offered.
  /// MEMORY_SHORT: too little of the person's memory on the host is free; `text` says in Porelo's words what the person
  /// may use, what is in use and what is free. It keeps only the starts Porelo refused for it, stops no other offer and
  /// passes by itself. SIGN_IN_NEEDED: Porelo refused a start because the agent `agent` names has no sign-in on this
  /// machine for the provider of its model; it keeps only that agent's starts, which start by themselves once the
  /// person signed it in. Each such agent is a reason of its own.
  ///
  /// One of [PlanHeldReasonCode], or a word this code does not know.
  final String code;

  /// The reason in words.
  final String text;

  /// For STARTS_HELD, each hold of the account's starts, Porelo's after a restart included; empty otherwise.
  final List<StartsHold> holds;

  /// Present exactly with SIGN_IN_NEEDED: the agent that needs the sign-in, by the name Porelo's Start names it.
  final String? agent;

  Map<String, Object?> toJson() => {
    'code': code,
    'text': text,
    'holds': [for (final e1 in holds) e1.toJson()],
    'agent': ?agent,
  };

  @override
  String toString() => 'PlanHeldReason(code, text, holds, agent)';
}

/// The known words; a later version may add one.
abstract final class PlanHeldReasonCode {
  static const startsHeld = 'STARTS_HELD';
  static const vaultLocked = 'VAULT_LOCKED';
  static const usageReached = 'USAGE_REACHED';
  static const recordsUnread = 'RECORDS_UNREAD';
  static const conversationUnreachable = 'CONVERSATION_UNREACHABLE';
  static const functionNotOffered = 'FUNCTION_NOT_OFFERED';
  static const memoryShort = 'MEMORY_SHORT';
  static const signInNeeded = 'SIGN_IN_NEEDED';

  static const values = [
    startsHeld,
    vaultLocked,
    usageReached,
    recordsUnread,
    conversationUnreachable,
    functionNotOffered,
    memoryShort,
    signInNeeded,
  ];
}

/// What changes: exactly one of the members; none or several are refused as InvalidSettings.
final class PlanInputChange {
  const PlanInputChange({this.remainingEstimate, this.planBlocker, this.subAgents, this.wip});

  factory PlanInputChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanInputChange(
      remainingEstimate: members.optional('remainingEstimate', PlanRemainingChange.fromJson),
      planBlocker: members.optional('planBlocker', PlanBlockerChange.fromJson),
      subAgents: members.optional('subAgents', PlanSubAgentsChange.fromJson),
      wip: members.optional('wip', PlanWipChange.fromJson),
    );
  }

  final PlanRemainingChange? remainingEstimate;

  final PlanBlockerChange? planBlocker;

  final PlanSubAgentsChange? subAgents;

  final PlanWipChange? wip;

  Map<String, Object?> toJson() => {
    'remainingEstimate': ?remainingEstimate?.toJson(),
    'planBlocker': ?planBlocker?.toJson(),
    'subAgents': ?subAgents?.toJson(),
    'wip': ?wip?.toJson(),
  };

  @override
  String toString() => 'PlanInputChange(remainingEstimate, planBlocker, subAgents, wip)';
}

/// One change of the inputs of a running plan by its assistant.
final class PlanInputChangeRequest {
  const PlanInputChangeRequest({required this.change, required this.reason, required this.seen});

  factory PlanInputChangeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanInputChangeRequest(
      change: members.required('change', PlanInputChange.fromJson),
      reason: members.required('reason', Members.text),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  final PlanInputChange change;

  /// Why, one line of words, kept in the plan's events.
  final String reason;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'change': change.toJson(), 'reason': reason, 'seen': seen.toJson()};

  @override
  String toString() => 'PlanInputChangeRequest(change, reason, seen)';
}

/// Inputs of a running plan. In a request a member left out stands as it is; in a variant as answered it is one the
/// plan had none of.
final class PlanInputs {
  const PlanInputs({this.issueOrder, this.subAgents, this.wip, this.end, this.usage, this.storyBounds});

  factory PlanInputs.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanInputs(
      issueOrder: members.optional('issueOrder', Members.listOf(Members.text)),
      subAgents: members.optional('subAgents', Members.mapOf(Members.whole)),
      wip: members.optional('wip', Members.whole),
      end: members.optional('end', Members.text),
      usage: members.optional('usage', PlanTokens.fromJson),
      storyBounds: members.optional('storyBounds', Members.mapOf(PlanStoryBound.fromJson)),
    );
  }

  /// The plan's issues in the order the person set, each named once.
  final List<String>? issueOrder;

  /// The sub-agents per lane, by the lane's repository, at most 4 each.
  final Map<String, int>? subAgents;

  /// The most groups at work at once.
  final int? wip;

  /// When the plan ends at the latest. One other than the plan's is at most 168 hours after now, else InvalidSettings.
  final String? end;

  final PlanTokens? usage;

  /// Per story, by its id, how many issues and minutes the assistant may add.
  final Map<String, PlanStoryBound>? storyBounds;

  Map<String, Object?> toJson() => {
    'issueOrder': ?issueOrder,
    'subAgents': ?subAgents,
    'wip': ?wip,
    'end': ?end,
    'usage': ?usage?.toJson(),
    if (storyBounds case final v1?) 'storyBounds': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
  };

  @override
  String toString() => 'PlanInputs(issueOrder, subAgents, wip, end, usage, storyBounds)';
}

/// The inputs in force of a running plan. The WIP limit and the sub-agents are the assistant's where it set them, at
/// most the person's, and a WIP limit also where the person set none; else the person's.
final class PlanInputsInForce {
  const PlanInputsInForce({
    this.wip,
    required this.subAgents,
    required this.remainingEstimates,
    required this.blockers,
  });

  factory PlanInputsInForce.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanInputsInForce(
      wip: members.optional('wip', Members.whole),
      subAgents: members.required('subAgents', Members.mapOf(Members.whole)),
      remainingEstimates: members.required('remainingEstimates', Members.mapOf(PlanRemaining.fromJson)),
      blockers: members.required('blockers', Members.mapOf(Members.listOf(Members.text))),
    );
  }

  /// The most tasks at work at once; absent where there is no limit.
  final int? wip;

  /// The sub-agents of each lane one is set for, by the lane as the placements name it.
  final Map<String, int> subAgents;

  /// The remaining estimates set in this plan, by the issue's id; the issue's estimate on the tracker is another.
  final Map<String, PlanRemaining> remainingEstimates;

  /// The blockers that count in this plan alone, by the id of the issue they hold back; those on the tracker are not
  /// among them.
  final Map<String, List<String>> blockers;

  Map<String, Object?> toJson() => {
    'wip': ?wip,
    'subAgents': subAgents,
    'remainingEstimates': {for (final e1 in remainingEstimates.entries) e1.key: e1.value.toJson()},
    'blockers': blockers,
  };

  @override
  String toString() => 'PlanInputsInForce(wip, subAgents, remainingEstimates, blockers)';
}

/// The inputs the person sets on a running plan; a member left out stays as it is.
final class PlanInputsRequest {
  const PlanInputsRequest({
    this.issueOrder,
    this.subAgents,
    this.wip,
    this.end,
    this.usage,
    this.storyBounds,
    required this.seen,
  });

  factory PlanInputsRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanInputsRequest(
      issueOrder: members.optional('issueOrder', Members.listOf(Members.text)),
      subAgents: members.optional('subAgents', Members.mapOf(Members.whole)),
      wip: members.optional('wip', Members.whole),
      end: members.optional('end', Members.text),
      usage: members.optional('usage', PlanTokens.fromJson),
      storyBounds: members.optional('storyBounds', Members.mapOf(PlanStoryBound.fromJson)),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  /// The plan's issues in the order the person set, each named once.
  final List<String>? issueOrder;

  /// The sub-agents per lane, by the lane as the placements name it, at most 4 each. A lane the plan does not know is
  /// refused.
  final Map<String, int>? subAgents;

  /// The most tasks at work at once; an issue of a task already at work counts no further.
  final int? wip;

  /// When the plan ends at the latest. One other than the plan's is at most 168 hours after now, else InvalidSettings.
  final String? end;

  final PlanTokens? usage;

  /// Per story, by its id, how many issues and minutes the assistant may add.
  final Map<String, PlanStoryBound>? storyBounds;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {
    'issueOrder': ?issueOrder,
    'subAgents': ?subAgents,
    'wip': ?wip,
    'end': ?end,
    'usage': ?usage?.toJson(),
    if (storyBounds case final v1?) 'storyBounds': {for (final e2 in v1.entries) e2.key: e2.value.toJson()},
    'seen': seen.toJson(),
  };

  @override
  String toString() => 'PlanInputsRequest(issueOrder, subAgents, wip, end, usage, storyBounds, seen)';
}

/// One lane's answer from the plan's analysis.
final class PlanLane {
  const PlanLane({required this.lane, required this.subAgentsMost});

  factory PlanLane.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanLane(
      lane: members.required('lane', Members.text),
      subAgentsMost: members.required('subAgentsMost', Members.whole),
    );
  }

  /// The lane, as its placements name it.
  final String lane;

  /// The most sub-agents that make sense for the lane's work; the person sets as many or fewer.
  final int subAgentsMost;

  Map<String, Object?> toJson() => {'lane': lane, 'subAgentsMost': subAgentsMost};

  @override
  String toString() => 'PlanLane(lane, subAgentsMost)';
}

/// A project's plans, in the order they started, the oldest first.
final class PlanList {
  const PlanList({required this.plans});

  factory PlanList.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanList(plans: members.required('plans', Members.listOf(PlanListed.fromJson)));
  }

  final List<PlanListed> plans;

  Map<String, Object?> toJson() => {
    'plans': [for (final e1 in plans) e1.toJson()],
  };

  @override
  String toString() => 'PlanList(plans)';
}

/// One plan of a project, as getProjectPlans lists it.
final class PlanListed {
  const PlanListed({required this.id, this.name, required this.state, required this.started, this.ended});

  factory PlanListed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanListed(
      id: members.required('id', Members.text),
      name: members.optional('name', Members.text),
      state: members.required('state', Members.text),
      started: members.required('started', Members.text),
      ended: members.optional('ended', Members.text),
    );
  }

  final String id;

  /// The plan's name as the person gave it; absent while it has none.
  final String? name;

  /// One of [PlanListedState], or a word this code does not know.
  final String state;

  /// When the plan started; for a draft, when it was made.
  final String started;

  /// When the plan ended, for an ended plan alone.
  final String? ended;

  Map<String, Object?> toJson() => {'id': id, 'name': ?name, 'state': state, 'started': started, 'ended': ?ended};

  @override
  String toString() => 'PlanListed(id, name, state, started, ended)';
}

/// The known words; a later version may add one.
abstract final class PlanListedState {
  static const draft = 'DRAFT';
  static const running = 'RUNNING';
  static const ended = 'ENDED';

  static const values = [draft, running, ended];
}

/// Who made a change: a kind, and for a task its role and its offer, or the label its call was certified under when no
/// offer names it; never a person's or an account's name.
final class PlanMaker {
  const PlanMaker({required this.kind, this.role, this.task});

  factory PlanMaker.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanMaker(
      kind: members.required('kind', Members.text),
      role: members.optional('role', Members.text),
      task: members.optional('task', Members.text),
    );
  }

  /// One of [PlanMakerKind], or a word this code does not know.
  final String kind;

  /// The role of a task that made the change, absent when no offer names the task.
  final String? role;

  /// The offer of a task that made the change, or its label when no offer names it.
  final String? task;

  Map<String, Object?> toJson() => {'kind': kind, 'role': ?role, 'task': ?task};

  @override
  String toString() => 'PlanMaker(kind, role, task)';
}

/// The known words; a later version may add one.
abstract final class PlanMakerKind {
  static const person = 'PERSON';
  static const deputy = 'DEPUTY';
  static const assistant = 'ASSISTANT';
  static const task = 'TASK';
  static const planner = 'PLANNER';
  static const outside = 'OUTSIDE';

  static const values = [person, deputy, assistant, task, planner, outside];
}

/// The known words; a later version may add one.
abstract final class PlanMilestone {
  static const joined = 'JOINED';
  static const taskStarted = 'TASK_STARTED';
  static const workAtGate = 'WORK_AT_GATE';
  static const workLanded = 'WORK_LANDED';
  static const built = 'BUILT';

  static const values = [joined, taskStarted, workAtGate, workLanded, built];
}

/// A group the inputs move.
final class PlanMove {
  const PlanMove({required this.group, required this.from, required this.to});

  factory PlanMove.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanMove(
      group: members.required('group', Members.text),
      from: members.required('from', PlanSpot.fromJson),
      to: members.required('to', PlanSpot.fromJson),
    );
  }

  /// The group, as its placement names it.
  final String group;

  final PlanSpot from;

  final PlanSpot to;

  Map<String, Object?> toJson() => {'group': group, 'from': from.toJson(), 'to': to.toJson()};

  @override
  String toString() => 'PlanMove(group, from, to)';
}

final class PlanOffer {
  const PlanOffer({required this.agent, required this.model});

  factory PlanOffer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanOffer(agent: members.required('agent', Members.text), model: members.required('model', Members.text));
  }

  final String agent;

  final String model;

  Map<String, Object?> toJson() => {'agent': agent, 'model': model};

  @override
  String toString() => 'PlanOffer(agent, model)';
}

/// What became of the order of one story, or one issue of no story, of a released plan: the offers it made, or the
/// refusal that left it without a run.
final class PlanOrder {
  const PlanOrder({
    required this.run,
    this.story,
    required this.issues,
    required this.offers,
    this.refused,
    this.detail,
  });

  factory PlanOrder.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanOrder(
      run: members.required('run', Members.text),
      story: members.optional('story', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      offers: members.required('offers', Members.listOf(Members.text)),
      refused: members.optional('refused', Members.text),
      detail: members.optional('detail', Members.text),
    );
  }

  /// The story, or the issue of no story.
  final String run;

  /// The story; absent for an issue of no story.
  final String? story;

  /// The plan's issues the order named, those that wait in its run for a blocker or a wait among them.
  final List<String> issues;

  /// The offers the order made, by id; empty where it was refused, and where every issue it named waits for a blocker
  /// or a wait.
  final List<String> offers;

  /// The name of the refusal that left it without a run, as a problem names it; absent where it was ordered.
  final String? refused;

  /// The planner's words for that refusal; absent where it was ordered.
  final String? detail;

  Map<String, Object?> toJson() => {
    'run': run,
    'story': ?story,
    'issues': issues,
    'offers': offers,
    'refused': ?refused,
    'detail': ?detail,
  };

  @override
  String toString() => 'PlanOrder(run, story, issues, offers, refused, detail)';
}

/// A running plan that reached a usage bound of its own, with what its tasks used.
final class PlanOverBound {
  const PlanOverBound({required this.plan, required this.reached});

  factory PlanOverBound.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanOverBound(
      plan: members.required('plan', Members.text),
      reached: members.required('reached', Members.listOf(PlanBoundReached.fromJson)),
    );
  }

  /// The plan's id, as getPlans names it.
  final String plan;

  /// The plan's total alone once it is reached, as it keeps every start, else each model's bound reached.
  final List<PlanBoundReached> reached;

  Map<String, Object?> toJson() => {
    'plan': plan,
    'reached': [for (final e1 in reached) e1.toJson()],
  };

  @override
  String toString() => 'PlanOverBound(plan, reached)';
}

/// Where a group is placed: a group is one issue of a story or one issue of no story, one of its sub-issues as a step
/// of it, or a step the issue takes beside its build, placed on the lane of the agent that works it and, when one of
/// the agent's sub-agents works it, on that sub-agent's sub-lane. A reader ignores a placement whose kind it does not
/// know.
final class PlanPlacement {
  const PlanPlacement({
    required this.group,
    required this.issue,
    this.shortName,
    required this.lane,
    this.subLane,
    this.repository,
    required this.kind,
    this.needs,
    this.critical,
    this.unestimated,
    this.title,
    this.size,
    this.priority,
    this.link,
    this.parent,
    this.step,
    required this.order,
    required this.reason,
    this.startsNow,
    this.start,
    this.end,
    this.tasks,
  });

  factory PlanPlacement.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanPlacement(
      group: members.required('group', Members.text),
      issue: members.required('issue', Members.text),
      shortName: members.optional('shortName', Members.text),
      lane: members.required('lane', Members.text),
      subLane: members.optional('subLane', Members.text),
      repository: members.optional('repository', Members.text),
      kind: members.required('kind', Members.text),
      needs: members.optional('needs', Members.listOf(Members.text)),
      critical: members.optional('critical', Members.flag),
      unestimated: members.optional('unestimated', Members.flag),
      title: members.optional('title', Members.text),
      size: members.optional('size', Members.text),
      priority: members.optional('priority', Members.text),
      link: members.optional('link', Members.text),
      parent: members.optional('parent', Members.text),
      step: members.optional('step', Members.text),
      order: members.required('order', Members.whole),
      reason: members.required('reason', PlanReason.fromJson),
      startsNow: members.optional('startsNow', Members.flag),
      start: members.optional('start', Members.text),
      end: members.optional('end', Members.text),
      tasks: members.optional('tasks', Members.listOf(PlanPlacementTask.fromJson)),
    );
  }

  /// The group, which it keeps over the plan's life: `<story>:<issue>` for an issue of a story, `<issue>` for an issue
  /// of no story, `<story>:<issue>:<sub-issue>` or `<issue>:<sub-issue>` for a sub-issue placed as a step of its issue,
  /// and `<story>:<issue>@<kind>` or `<issue>@<kind>` for a step beside the issue's build.
  final String group;

  /// The issue the group belongs to; for a step, a sub-issue's too, the issue it is a step of.
  final String issue;

  /// The short name of the group's own issue: the sub-issue's for a sub-issue placed as a step, else that of `issue`;
  /// absent where the board does not hold it.
  final String? shortName;

  /// The lane, the agent responsible for the repository whose task works the group, by its name, such as `Planner`, as
  /// the work rules' `plan.owners` name it; a repository no agent is named for is a lane of its own, named by the
  /// repository.
  final String lane;

  /// The sub-lane, the agent's sub-agent that works the group, such as `sub-agent 1`, or `readings` for a reading of
  /// the issue's plan or code by a sub-agent of another model; absent when the agent works it itself. No two groups
  /// stand on one sub-lane at once: an issue at work that finds the agent's row and every sub-agent's taken by others
  /// at work stands on a further sub-lane of its own, numbered on past the lane's sub-agents.
  final String? subLane;

  /// The repository whose task works the group, by its name; absent where the planner names none.
  final String? repository;

  /// GROUP for an issue's own work, its build, and for a sub-issue placed as a step of it; for a step beside the build,
  /// in the order an issue takes them, PLAN_READING (the plan's reading before the build), CODE_READING (the code's
  /// reading with its fixes), VM_RUN (the native build and the run on a VM), PUSH, FORGE_BUILD (the forge's Build of
  /// the pushed commit) and PIN_RAISE (the raise of the issue's pin where an issue of another repository waits for it).
  /// Only a GROUP starts a task. A reader ignores a kind it does not know.
  final String kind;

  /// The groups this one waits for, by their group; it starts once each has ended. An early delivery, such as an agreed
  /// contract, is a sub-issue of the delivering issue placed as a group of its own, so a group that needs only the
  /// contract names that sub-issue's group, never its parent's. Absent where it needs none.
  final List<String>? needs;

  /// Whether the group is on the critical path: the chain from the plan's last end back through what each group waited
  /// for, the group before it on its lane or the need released last.
  final bool? critical;

  /// True for a group whose issue has no estimate, absent for any other. It is placed in its turn and counts zero
  /// minutes, so its start and end say when its turn comes, not how long it takes, and the ends of its story count only
  /// what is estimated. The reason may name something else that holds it.
  final bool? unestimated;

  /// The title of the group's issue as the tracker holds it, where the group is one issue; absent otherwise.
  final String? title;

  /// The size of the group's issue, where it is one issue and sized; absent otherwise.
  ///
  /// One of [PlanPlacementSize], or a word this code does not know.
  final String? size;

  /// The priority of the group's issue, where it is one issue; absent otherwise.
  ///
  /// One of [PlanPlacementPriority], or a word this code does not know.
  final String? priority;

  /// The group's issue on the tracker, where it is one issue; absent otherwise.
  final String? link;

  /// Where the group is a sub-issue placed as a step of its own: its parent issue's group, on whose row it stands
  /// before the parent's remaining work; for a step beside an issue's build, that issue's group. Absent for an issue's
  /// own group.
  final String? parent;

  /// The sub-issue the step is, by its id, where the group is a sub-issue; absent otherwise.
  final String? step;

  /// The group's place, counted from 1.
  final int order;

  /// Why it stands there. A group at work reads AT_WORK; a group that starts now reads what decided it over another
  /// group of its lane, STORY_ORDER, PRIORITY, CRITICAL_PATH or ISSUE_ID, or LANE_FREE when no other could start; any
  /// other reads what it waits for: LANE_BUSY, BLOCKED_BY, STORY_ORDER, PRIORITY, CRITICAL_PATH, ISSUE_ID, WIP_LIMIT,
  /// UNESTIMATED, WAITS_AT_GATE or ELSEWHERE. A reader takes a code it does not know as a wait.
  final PlanReason reason;

  /// Whether the group's task is at work or starts now.
  final bool? startsNow;

  /// When the forecast starts the group; absent for a group at its gate, one a wait holds or one that waits on such a
  /// group. A group not started keeps the start of its last placement while only time passes.
  final String? start;

  /// When the forecast ends the group; absent for a group at its gate or one without a time.
  final String? end;

  /// Each task of the group at work or ended that the plan's runs started. The three members are absent for one no
  /// record of Porelo's was read for, which reads as weaker. Absent where the planner knows no task of the group.
  final List<PlanPlacementTask>? tasks;

  Map<String, Object?> toJson() => {
    'group': group,
    'issue': issue,
    'shortName': ?shortName,
    'lane': lane,
    'subLane': ?subLane,
    'repository': ?repository,
    'kind': kind,
    'needs': ?needs,
    'critical': ?critical,
    'unestimated': ?unestimated,
    'title': ?title,
    'size': ?size,
    'priority': ?priority,
    'link': ?link,
    'parent': ?parent,
    'step': ?step,
    'order': order,
    'reason': reason.toJson(),
    'startsNow': ?startsNow,
    'start': ?start,
    'end': ?end,
    if (tasks case final v1?) 'tasks': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'PlanPlacement(group, issue, shortName, lane, subLane, repository, kind, needs, critical, unestimated, title, size, priority, link, parent, step, order, reason, startsNow, start, end, tasks)';
}

/// The known words; a later version may add one.
abstract final class PlanPlacementPriority {
  static const highest = 'Highest';
  static const high = 'High';
  static const medium = 'Medium';
  static const low = 'Low';
  static const lowest = 'Lowest';

  static const values = [highest, high, medium, low, lowest];
}

/// The known words; a later version may add one.
abstract final class PlanPlacementSize {
  static const xs = 'XS';
  static const s = 'S';
  static const m = 'M';
  static const l = 'L';
  static const xl = 'XL';

  static const values = [xs, s, m, l, xl];
}

/// One task of a placement's group.
final class PlanPlacementTask {
  const PlanPlacementTask({required this.task, this.weaker, this.runtime, this.lacks});

  factory PlanPlacementTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanPlacementTask(
      task: members.required('task', Members.text),
      weaker: members.optional('weaker', Members.flag),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
    );
  }

  final String task;

  /// Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner
  /// keeps no rule of its own. Absent, it reads as true.
  final bool? weaker;

  /// The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too.
  /// Absent, it is not known.
  final String? runtime;

  /// The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks
  /// none; absent, nothing is known, which is never read as lacking none.
  final List<String>? lacks;

  Map<String, Object?> toJson() => {'task': task, 'weaker': ?weaker, 'runtime': ?runtime, 'lacks': ?lacks};

  @override
  String toString() => 'PlanPlacementTask(task, weaker, runtime, lacks)';
}

/// The placements the plan's inputs give, at the plan's revision.
final class PlanPlacements {
  const PlanPlacements({required this.revision, required this.placements});

  factory PlanPlacements.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanPlacements(
      revision: members.required('revision', Members.whole),
      placements: members.required('placements', Members.listOf(PlanPlacement.fromJson)),
    );
  }

  final int revision;

  final List<PlanPlacement> placements;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'placements': [for (final e1 in placements) e1.toJson()],
  };

  @override
  String toString() => 'PlanPlacements(revision, placements)';
}

/// A running plan as given inputs would place it; nothing of it is saved.
final class PlanPreview {
  const PlanPreview({
    required this.revision,
    required this.ends,
    required this.critical,
    required this.moved,
    this.placements,
  });

  factory PlanPreview.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanPreview(
      revision: members.required('revision', Members.whole),
      ends: members.required('ends', Members.listOf(PlanStory.fromJson)),
      critical: members.required('critical', Members.listOf(Members.text)),
      moved: members.required('moved', Members.listOf(PlanMove.fromJson)),
      placements: members.optional('placements', Members.listOf(PlanPlacement.fromJson)),
    );
  }

  /// The plan's revision the preview was computed at.
  final int revision;

  /// Each story of the preview's scope, and each issue of no story it holds, with its baseline, ends and milestones.
  final List<PlanStory> ends;

  /// The critical path's groups, those whose placement is `critical`, in the order they end, the one that ends last at
  /// the end.
  final List<String> critical;

  /// Each group placed both in the plan and in the preview whose lane, start or end differs.
  final List<PlanMove> moved;

  /// Every placement in order, only when asked for with `placements=true`.
  final List<PlanPlacement>? placements;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'ends': [for (final e1 in ends) e1.toJson()],
    'critical': critical,
    'moved': [for (final e1 in moved) e1.toJson()],
    if (placements case final v1?) 'placements': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'PlanPreview(revision, ends, critical, moved, placements)';
}

/// The inputs to weigh, a further story, and the plan's revision the caller saw.
final class PlanPreviewRequest {
  const PlanPreviewRequest({required this.inputs, this.story, required this.seen});

  factory PlanPreviewRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanPreviewRequest(
      inputs: members.required('inputs', PlanInputs.fromJson),
      story: members.optional('story', Members.text),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  final PlanInputs inputs;

  /// A story of the board weighed as joined to the plan; absent for none.
  final String? story;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'inputs': inputs.toJson(), 'story': ?story, 'seen': seen.toJson()};

  @override
  String toString() => 'PlanPreviewRequest(inputs, story, seen)';
}

/// A refusal of the plans and runs, which may also name what a refusal of the board names.
final class PlanProblem {
  const PlanProblem({
    required this.type,
    required this.title,
    required this.status,
    required this.detail,
    required this.parameters,
  });

  factory PlanProblem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanProblem(
      type: members.required('type', Members.text),
      title: members.required('title', Members.text),
      status: members.required('status', Members.whole),
      detail: members.required('detail', Members.text),
      parameters: members.required('parameters', PlanProblemParameters.fromJson),
    );
  }

  final String type;

  final String title;

  final int status;

  /// The planner's words for the refusal, never a credential or a local path.
  final String detail;

  final PlanProblemParameters parameters;

  Map<String, Object?> toJson() => {
    'type': type,
    'title': title,
    'status': status,
    'detail': detail,
    'parameters': parameters.toJson(),
  };

  @override
  String toString() => 'PlanProblem(type, title, status, detail, parameters)';
}

final class PlanProblemParameters {
  const PlanProblemParameters({
    this.project,
    this.story,
    this.issue,
    this.repository,
    this.branch,
    this.save,
    this.address,
    this.right,
    this.directory,
    this.item,
    this.line,
    this.text,
    this.warnings,
    this.changed,
    this.items,
    this.missing,
    this.field,
    this.from,
    this.to,
    this.read,
    this.total,
    this.since,
    this.retryAfter,
    this.nothingSaved,
    this.until,
    this.reason,
    this.issues,
    this.pushed,
    this.failed,
    this.detail,
    this.faults,
    this.part,
    this.fault,
    this.found,
    this.key,
    this.position,
    this.expected,
    this.view,
    this.views,
    this.column,
    this.columns,
    this.characters,
    this.most,
    this.oldest,
    this.tasks,
    this.task,
    this.offer,
    this.event,
    this.rounds,
    this.checks,
    this.analysis,
    this.functions,
    this.plan,
    this.bound,
    this.used,
    this.lane,
    this.answer,
    this.finding,
    this.state,
    this.maker,
    this.revision,
    this.operation,
    this.role,
    this.server,
    this.entry,
    this.projectFileLines,
  });

  factory PlanProblemParameters.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanProblemParameters(
      project: members.optional('project', Members.text),
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      repository: members.optional('repository', Members.text),
      branch: members.optional('branch', Members.text),
      save: members.optional('save', Members.text),
      address: members.optional('address', Members.text),
      right: members.optional('right', Members.text),
      directory: members.optional('directory', Members.text),
      item: members.optional('item', Members.text),
      line: members.optional('line', Members.whole),
      text: members.optional('text', Members.text),
      warnings: members.optional('warnings', Members.listOf(Members.text)),
      changed: members.optional('changed', Members.listOf(Members.text)),
      items: members.optional('items', Members.listOf(ChangedItem.fromJson)),
      missing: members.optional('missing', Members.listOf(Members.text)),
      field: members.optional('field', Members.text),
      from: members.optional('from', Members.text),
      to: members.optional('to', Members.text),
      read: members.optional('read', Members.whole),
      total: members.optional('total', Members.whole),
      since: members.optional('since', Members.text),
      retryAfter: members.optional('retryAfter', Members.whole),
      nothingSaved: members.optional('nothingSaved', Members.flag),
      until: members.optional('until', Members.text),
      reason: members.optional('reason', Members.text),
      issues: members.optional('issues', Members.text),
      pushed: members.optional('pushed', Members.text),
      failed: members.optional('failed', Members.text),
      detail: members.optional('detail', Members.text),
      faults: members.optional('faults', Members.listOf(Members.text)),
      part: members.optional('part', Members.text),
      fault: members.optional('fault', Members.text),
      found: members.optional('found', Members.text),
      key: members.optional('key', Members.text),
      position: members.optional('position', Members.whole),
      expected: members.optional('expected', Members.listOf(Members.text)),
      view: members.optional('view', Members.text),
      views: members.optional('views', Members.listOf(Members.text)),
      column: members.optional('column', Members.text),
      columns: members.optional('columns', Members.listOf(Members.text)),
      characters: members.optional('characters', Members.whole),
      most: members.optional('most', Members.whole),
      oldest: members.optional('oldest', Members.whole),
      tasks: members.optional('tasks', Members.listOf(Members.text)),
      task: members.optional('task', Members.text),
      offer: members.optional('offer', Members.text),
      event: members.optional('event', Members.text),
      rounds: members.optional('rounds', Members.whole),
      checks: members.optional('checks', Members.listOf(PlanDraftCheck.fromJson)),
      analysis: members.optional('analysis', Members.text),
      functions: members.optional('functions', Members.listOf(Members.text)),
      plan: members.optional('plan', Members.text),
      bound: members.optional('bound', PlanStoryBound.fromJson),
      used: members.optional('used', PlanStoryUsed.fromJson),
      lane: members.optional('lane', Members.text),
      answer: members.optional('answer', Members.text),
      finding: members.optional('finding', Members.text),
      state: members.optional('state', Members.text),
      maker: members.optional('maker', Members.text),
      revision: members.optional('revision', Members.whole),
      operation: members.optional('operation', Members.text),
      role: members.optional('role', Members.text),
      server: members.optional('server', Members.text),
      entry: members.optional('entry', Members.text),
      projectFileLines: members.optional('projectFileLines', Members.listOf(Members.text)),
    );
  }

  final String? project;

  final String? story;

  final String? issue;

  final String? repository;

  /// The branch of the source a SaveFromElsewhere refusal names, when it named one.
  final String? branch;

  /// The held save a resend or a drop is refused for.
  final String? save;

  /// A forge's https origin, for NoForgeAccess.
  final String? address;

  /// The right a forge names as missing, for NoForgeAccess, when it names one; for NeedsRight the right of the
  /// planner's own the task's role lacks.
  final String? right;

  /// The directory an ItemsDirectoryRefused refusal names, absolute: the person's own choice, named to them over the
  /// person's socket, unlike a path in a refusal's reason.
  final String? directory;

  final String? item;

  /// The number of the line a TextDated refusal names in the text sent, counted from 1.
  final int? line;

  /// The line a TextDated refusal names, as sent.
  final String? text;

  /// Each line a TextNeedsConfirm refusal names as naming who asked for it, as `<part> line <n>: <line>`.
  final List<String>? warnings;

  /// The targets an ItemChanged refusal names, each once.
  final List<String>? changed;

  /// Each target an ItemChanged refusal names, as the store holds it now or gone.
  final List<ChangedItem>? items;

  /// The targets a BasisIncomplete refusal names, for which `seen` holds no version.
  final List<String>? missing;

  /// The member of a new issue's or an edit's body a refusal is about, or empty.
  final String? field;

  /// A move's state it left, or for BoardLoading the place the board is read from, such as GitHub.
  final String? from;

  final String? to;

  /// The entries a BoardLoading read has read so far.
  final int? read;

  /// The entries the last read held, for BoardLoading, when one was read before.
  final int? total;

  /// When a BoardLoading read began.
  final String? since;

  /// The seconds a VaultLocked refusal asks the caller to wait before asking again, the same as its Retry-After header,
  /// so a caller reading either is told the same.
  final int? retryAfter;

  /// For SavesUnavailable, whether nothing of the call was written to the tracker nor will be, so it may be sent again
  /// with the same `requestKey`; false when it may stand or still be written.
  final bool? nothingSaved;

  /// For Busy, the time in UTC after which the planner sends itself a save the tracker turned away for its rate limit;
  /// present only for such a save.
  final String? until;

  final String? reason;

  /// Comma-joined, each issue with its state.
  final String? issues;

  /// Comma-joined repositories.
  final String? pushed;

  final String? failed;

  final String? detail;

  /// An idea's or a stage result's faults, each starting with the field it names, in fixed words.
  final List<String>? faults;

  /// The text part a refused text write is about, by its heading as the text writes it (What must be true, Plan), or
  /// `title`; empty when the write names no one part. For TextDated also a section's own heading, `paragraph` for a
  /// loose paragraph, `words` for the first words to an assistant, or `answer` for the person's words to an analysis's
  /// question. For an InvalidName refusal of a page's continuation that belongs to another selection, `next`, beside
  /// the project.
  final String? part;

  /// What is wrong in the part a refused text write names.
  ///
  /// One of [PlanProblemParametersFault], or a word this code does not know.
  final String? fault;

  /// The line of the part that holds the fault, at most its first 200 characters, each control or text-turning
  /// character in it shown as U+FFFD; empty for LENGTH and SECTIONS. For a QuerySyntax refusal, the offending token.
  final String? found;

  /// The key of a new issue of a board change a KeyRefused or NoSuchKey refusal names.
  final String? key;

  /// Where in the text a QuerySyntax or WrongType refusal stands, counted from 1 in characters.
  final int? position;

  /// What a QuerySyntax refusal expected, or the type a WrongType refusal names, as words.
  final List<String>? expected;

  /// The view an UnknownView, UnknownColumn, WrongType or ViewUnavailable refusal names, at most 200 characters.
  final String? view;

  final List<String>? views;

  /// The column an UnknownColumn or WrongType refusal names, at most 200 characters.
  final String? column;

  final List<String>? columns;

  /// How many characters a QueryTooLong text has.
  final int? characters;

  /// How many characters a text may have; for VariantLimit how many variants a plan may keep, for VariantTooLarge how
  /// many bytes one may have; for DeputyLimit how often an answer may be given for an issue; for BoundReached the most
  /// sub-agents of the lane, or the highest WIP limit where no lane and no story is named.
  final int? most;

  /// The oldest revision of the plan's events kept, for RevisionGone.
  final int? oldest;

  final List<String>? tasks;

  final String? task;

  final String? offer;

  /// One of [PlanProblemParametersEvent], or a word this code does not know.
  final String? event;

  final int? rounds;

  /// For DraftNotReady, each open check of the draft, as getDraft names it; for DraftAnalysisNotAccepted, the one check
  /// ANALYSIS_NOT_ACCEPTED or ANALYSIS_NOT_MADE.
  final List<PlanDraftCheck>? checks;

  /// For DraftAnalysisNotAccepted, the draft's analysis, absent while none is made.
  final String? analysis;

  /// For FunctionsNotOffered, each function the work needs and this machine's Porelo does not offer, once, by the name
  /// Porelo's contract gives it, such as Gate; at least one. A reader shows a name it does not know.
  final List<String>? functions;

  /// The plan a refusal of a plan's deputy, of its assistant or of a plan's work names.
  final String? plan;

  /// The bound the person set for the story a BoundReached refusal names; absent where they set none, and then nothing
  /// may be added.
  final PlanStoryBound? bound;

  /// What the assistant already added to the story a BoundReached refusal names; absent where `bound` is.
  final PlanStoryUsed? used;

  /// The lane a BoundReached or InvalidInput refusal is about.
  final String? lane;

  /// The answer a NotTheDeputys or DeputyLimit refusal names.
  ///
  /// One of [DeputyAnswerWord], or a word this code does not know.
  final String? answer;

  /// The finding a ReportNotConfirmed refusal names.
  ///
  /// One of [ReportFindingWord], or a word this code does not know.
  final String? finding;

  /// For PlanNotRunning, HELD or ENDED; for ItemMoved, where the item or the task stands now.
  final String? state;

  /// For ItemMoved, who made the change, one of the kinds of PlanMaker.
  final String? maker;

  /// For ItemMoved, the plan's revision that holds the change.
  final int? revision;

  /// The operation an OperationNotGranted refusal names, as this description names it.
  final String? operation;

  /// For ToolNotReleased, the role of the work rules that names the tool.
  final String? role;

  /// For ToolNotReleased, the service or outside MCP server the role names; absent where Porelo could not judge the
  /// role's tools.
  final String? server;

  /// For ToolNotReleased, the entry of the role the project's file does not release, as Porelo's Start names it; absent
  /// where the file does not list the server, and with `server`.
  final String? entry;

  /// For ProjectFileLacks, the lines `project.yml` still lacks, as AssistantStart gives them.
  final List<String>? projectFileLines;

  Map<String, Object?> toJson() => {
    'project': ?project,
    'story': ?story,
    'issue': ?issue,
    'repository': ?repository,
    'branch': ?branch,
    'save': ?save,
    'address': ?address,
    'right': ?right,
    'directory': ?directory,
    'item': ?item,
    'line': ?line,
    'text': ?text,
    'warnings': ?warnings,
    'changed': ?changed,
    if (items case final v1?) 'items': [for (final e2 in v1) e2.toJson()],
    'missing': ?missing,
    'field': ?field,
    'from': ?from,
    'to': ?to,
    'read': ?read,
    'total': ?total,
    'since': ?since,
    'retryAfter': ?retryAfter,
    'nothingSaved': ?nothingSaved,
    'until': ?until,
    'reason': ?reason,
    'issues': ?issues,
    'pushed': ?pushed,
    'failed': ?failed,
    'detail': ?detail,
    'faults': ?faults,
    'part': ?part,
    'fault': ?fault,
    'found': ?found,
    'key': ?key,
    'position': ?position,
    'expected': ?expected,
    'view': ?view,
    'views': ?views,
    'column': ?column,
    'columns': ?columns,
    'characters': ?characters,
    'most': ?most,
    'oldest': ?oldest,
    'tasks': ?tasks,
    'task': ?task,
    'offer': ?offer,
    'event': ?event,
    'rounds': ?rounds,
    if (checks case final v1?) 'checks': [for (final e2 in v1) e2.toJson()],
    'analysis': ?analysis,
    'functions': ?functions,
    'plan': ?plan,
    'bound': ?bound?.toJson(),
    'used': ?used?.toJson(),
    'lane': ?lane,
    'answer': ?answer,
    'finding': ?finding,
    'state': ?state,
    'maker': ?maker,
    'revision': ?revision,
    'operation': ?operation,
    'role': ?role,
    'server': ?server,
    'entry': ?entry,
    'projectFileLines': ?projectFileLines,
  };

  @override
  String toString() =>
      'PlanProblemParameters(project, story, issue, repository, branch, save, address, right, directory, item, line, text, warnings, changed, items, missing, field, from, to, read, total, since, retryAfter, nothingSaved, until, reason, issues, pushed, failed, detail, faults, part, fault, found, key, position, expected, view, views, column, columns, characters, most, oldest, tasks, task, offer, event, rounds, checks, analysis, functions, plan, bound, used, lane, answer, finding, state, maker, revision, operation, role, server, entry, projectFileLines)';
}

/// The known words; a later version may add one.
abstract final class PlanProblemParametersEvent {
  static const started = 'STARTED';
  static const ended = 'ENDED';
  static const stopped = 'STOPPED';
  static const landed = 'LANDED';

  static const values = [started, ended, stopped, landed];
}

/// The known words; a later version may add one.
abstract final class PlanProblemParametersFault {
  static const heading = 'HEADING';
  static const lead = 'LEAD';
  static const blankLine = 'BLANK_LINE';
  static const codeBlock = 'CODE_BLOCK';
  static const htmlComment = 'HTML_COMMENT';
  static const openBlock = 'OPEN_BLOCK';
  static const length = 'LENGTH';
  static const sections = 'SECTIONS';

  static const values = [heading, lead, blankLine, codeBlock, htmlComment, openBlock, length, sections];
}

/// One page of an answer over the plans and runs.
final class PlanQueryAnswer {
  const PlanQueryAnswer({
    required this.revision,
    required this.view,
    required this.columns,
    required this.rows,
    required this.total,
    required this.next,
    required this.generation,
  });

  factory PlanQueryAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanQueryAnswer(
      revision: members.required('revision', Members.text),
      view: members.required('view', Members.text),
      columns: members.required('columns', Members.listOf(QueryColumn.fromJson)),
      rows: members.required('rows', Members.listOf(Members.listOf(Members.any))),
      total: members.required('total', Members.whole),
      next: members.nullable('next', Members.text),
      generation: members.required('generation', Members.whole),
    );
  }

  final String revision;

  final String view;

  final List<QueryColumn> columns;

  /// The rows of this page, each an array of cells in the order of `columns`; a cell is a string, a number, a boolean,
  /// null or an array of strings.
  final List<List<Object?>> rows;

  /// The rows of the whole answer, not of this page.
  final int total;

  /// The next page's cursor, or null when the answer is complete.
  final String? next;

  /// The work record's generation the answer was read at.
  final int generation;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'view': view,
    'columns': [for (final e1 in columns) e1.toJson()],
    'rows': rows,
    'total': total,
    'next': next,
    'generation': generation,
  };

  @override
  String toString() => 'PlanQueryAnswer(revision, view, columns, rows, total, next, generation)';
}

/// How far the person has read a plan's report.
final class PlanReadMark {
  const PlanReadMark({required this.readTo});

  factory PlanReadMark.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReadMark(readTo: members.required('readTo', Members.whole));
  }

  /// The revision read last.
  final int readTo;

  Map<String, Object?> toJson() => {'readTo': readTo};

  @override
  String toString() => 'PlanReadMark(readTo)';
}

/// Marks a plan's report as read.
final class PlanReadRequest {
  const PlanReadRequest({required this.revision});

  factory PlanReadRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReadRequest(revision: members.required('revision', Members.whole));
  }

  /// The last revision the person read, as the report's `revision` names it.
  final int revision;

  Map<String, Object?> toJson() => {'revision': revision};

  @override
  String toString() => 'PlanReadRequest(revision)';
}

/// A reason as a fixed code and its text.
final class PlanReason {
  const PlanReason({required this.code, required this.text});

  factory PlanReason.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReason(code: members.required('code', Members.text), text: members.required('text', Members.text));
  }

  final String code;

  final String text;

  Map<String, Object?> toJson() => {'code': code, 'text': text};

  @override
  String toString() => 'PlanReason(code, text)';
}

/// Releases the draft the person saw, with the end and the bound on tokens the person read, and with the deputy
/// switched on or off.
final class PlanReleaseRequest {
  const PlanReleaseRequest({required this.seen, required this.end, required this.tokens, required this.deputy});

  factory PlanReleaseRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReleaseRequest(
      seen: members.required('seen', PlanSeen.fromJson),
      end: members.required('end', Members.text),
      tokens: members.required('tokens', Members.whole),
      deputy: members.required('deputy', Members.flag),
    );
  }

  final PlanSeen seen;

  /// When the plan ends, later than now and at most 168 hours after now, else InvalidSettings; it is the plan's end in
  /// place of the work rules' hours.
  final String end;

  /// The most tokens the plan's tasks may use, cache reads included, in place of the work rules' bound: once they are
  /// used it starts nothing more, and tasks at work go on.
  final int tokens;

  /// Whether the plan starts with its deputy switched on, false where the person did not ask for one; true is refused
  /// as InvalidSettings where the work rules name no role of a deputy.
  final bool deputy;

  Map<String, Object?> toJson() => {'seen': seen.toJson(), 'end': end, 'tokens': tokens, 'deputy': deputy};

  @override
  String toString() => 'PlanReleaseRequest(seen, end, tokens, deputy)';
}

/// A released plan as it started, with what became of the order of each of its stories and issues of no story.
final class PlanReleased {
  const PlanReleased({required this.plan, required this.orders});

  factory PlanReleased.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReleased(
      plan: members.required('plan', Plan.fromJson),
      orders: members.required('orders', Members.listOf(PlanOrder.fromJson)),
    );
  }

  final Plan plan;

  /// Each order, in the plan's order.
  final List<PlanOrder> orders;

  Map<String, Object?> toJson() => {
    'plan': plan.toJson(),
    'orders': [for (final e1 in orders) e1.toJson()],
  };

  @override
  String toString() => 'PlanReleased(plan, orders)';
}

/// What was said to be left of an issue.
final class PlanRemaining {
  const PlanRemaining({required this.minutes, required this.at});

  factory PlanRemaining.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanRemaining(minutes: members.required('minutes', Members.whole), at: members.required('at', Members.text));
  }

  /// The minutes left at that time; while the issue is worked they run down from then.
  final int minutes;

  /// When it was set.
  final String at;

  Map<String, Object?> toJson() => {'minutes': minutes, 'at': at};

  @override
  String toString() => 'PlanRemaining(minutes, at)';
}

/// What is left of an issue of the plan, from now on. The issue's estimate on the tracker stays.
final class PlanRemainingChange {
  const PlanRemainingChange({required this.issue, required this.minutes});

  factory PlanRemainingChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanRemainingChange(
      issue: members.required('issue', Members.text),
      minutes: members.required('minutes', Members.whole),
    );
  }

  final String issue;

  final int minutes;

  Map<String, Object?> toJson() => {'issue': issue, 'minutes': minutes};

  @override
  String toString() => 'PlanRemainingChange(issue, minutes)';
}

/// The plan's new name and the plan's revision the person saw.
final class PlanRenameRequest {
  const PlanRenameRequest({required this.name, required this.seen});

  factory PlanRenameRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanRenameRequest(
      name: members.required('name', Members.text),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  /// The new name: 1 to 120 code points, not only blanks, without a control character, a line or paragraph separator or
  /// an unpaired surrogate; kept as given, blanks at its ends taken off.
  final String name;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'name': name, 'seen': seen.toJson()};

  @override
  String toString() => 'PlanRenameRequest(name, seen)';
}

/// One page of what happened under one plan from a revision on, read from the plan's events.
final class PlanReport {
  const PlanReport({
    required this.since,
    this.sinceAt,
    required this.revision,
    this.readTo,
    required this.entries,
    this.next,
    this.tokensUsed,
    this.stories,
  });

  factory PlanReport.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReport(
      since: members.required('since', Members.whole),
      sinceAt: members.optional('sinceAt', Members.text),
      revision: members.required('revision', Members.whole),
      readTo: members.optional('readTo', Members.whole),
      entries: members.required('entries', Members.listOf(PlanReportEntry.fromJson)),
      next: members.optional('next', Members.whole),
      tokensUsed: members.optional('tokensUsed', Members.whole),
      stories: members.optional('stories', Members.listOf(PlanStory.fromJson)),
    );
  }

  /// The revision this page starts at.
  final int since;

  /// When the event before `since` was, or the plan's start where there is none; absent where that event is no longer
  /// kept.
  final String? sinceAt;

  /// The last revision this page covers, which markPlanRead takes; one below `since` when nothing is new.
  final int revision;

  /// The revision the person marked as read last; absent while they never did.
  final int? readTo;

  /// What happened, in the order of the revisions; an event of no group is left out.
  final List<PlanReportEntry> entries;

  /// The revision to pass as `since` for the following page; absent on the last page.
  final int? next;

  /// On the last page, the tokens the plan's tasks used, as Plan's `tokensUsed`; absent there wherever the figure is
  /// not known whole.
  final int? tokensUsed;

  /// On the last page, the plan's stories and issues of no story, each with its ends and how far it is off, as getPlan
  /// answers them.
  final List<PlanStory>? stories;

  Map<String, Object?> toJson() => {
    'since': since,
    'sinceAt': ?sinceAt,
    'revision': revision,
    'readTo': ?readTo,
    'entries': [for (final e1 in entries) e1.toJson()],
    'next': ?next,
    'tokensUsed': ?tokensUsed,
    if (stories case final v1?) 'stories': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'PlanReport(since, sinceAt, revision, readTo, entries, next, tokensUsed, stories)';
}

/// One event of a plan under the group the person reads it in.
final class PlanReportEntry {
  const PlanReportEntry({required this.group, required this.event, this.cause});

  factory PlanReportEntry.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanReportEntry(
      group: members.required('group', Members.text),
      event: members.required('event', PlanEvent.fromJson),
      cause: members.optional('cause', PlanEvent.fromJson),
    );
  }

  /// DECISION: what was decided. LEFT_FOR_PERSON: what waits for the person. TASK_STOPPED: a task stopped. AT_GATE:
  /// work waits at the gate. LANDED: work landed. ISSUE_CREATED: a new issue. FORECAST_MOVED: an end moved. USAGE:
  /// usage spent, or a bound reached. PLANNER_AWAY: the planner did not run.
  ///
  /// One of [PlanReportEntryGroup], or a word this code does not know.
  final String group;

  final PlanEvent event;

  /// For FORECAST_MOVED the event that moved it, for TASK_STOPPED the attention raised for the same run, which says
  /// why; absent for any other group, and where that event is no longer kept.
  final PlanEvent? cause;

  Map<String, Object?> toJson() => {'group': group, 'event': event.toJson(), 'cause': ?cause?.toJson()};

  @override
  String toString() => 'PlanReportEntry(group, event, cause)';
}

/// The known words; a later version may add one.
abstract final class PlanReportEntryGroup {
  static const decision = 'DECISION';
  static const leftForPerson = 'LEFT_FOR_PERSON';
  static const taskStopped = 'TASK_STOPPED';
  static const atGate = 'AT_GATE';
  static const landed = 'LANDED';
  static const issueCreated = 'ISSUE_CREATED';
  static const forecastMoved = 'FORECAST_MOVED';
  static const usage = 'USAGE';
  static const plannerAway = 'PLANNER_AWAY';

  static const values = [
    decision,
    leftForPerson,
    taskStopped,
    atGate,
    landed,
    issueCreated,
    forecastMoved,
    usage,
    plannerAway,
  ];
}

final class PlanRepositoryWork {
  const PlanRepositoryWork({required this.repository, required this.issues, required this.main, this.goesOnIn});

  factory PlanRepositoryWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanRepositoryWork(
      repository: members.required('repository', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      main: members.required('main', PlanWorker.fromJson),
      goesOnIn: members.optional('goesOnIn', Members.listOf(Members.text)),
    );
  }

  final String repository;

  /// The proposal's issue identities in order; immutable at acceptance.
  final List<String> issues;

  final PlanWorker main;

  /// The standing tasks this repository's rework goes on in, by their container names, as Porelo answered when the work
  /// was proposed; more than one where its issues were built by different tasks. In a proposal alone: absent in a run's
  /// record, and never read from an order. Absent where the work starts in new tasks, and where Porelo gave no whole
  /// answer.
  final List<String>? goesOnIn;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'issues': issues,
    'main': main.toJson(),
    'goesOnIn': ?goesOnIn,
  };

  @override
  String toString() => 'PlanRepositoryWork(repository, issues, main, goesOnIn)';
}

/// One plan's running work.
final class PlanRunningWork {
  const PlanRunningWork({required this.revision, required this.runs, required this.needsYou});

  factory PlanRunningWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanRunningWork(
      revision: members.required('revision', Members.whole),
      runs: members.required('runs', Members.listOf(ProjectWorkRun.fromJson)),
      needsYou: members.required('needsYou', Members.listOf(PlanWorkNeed.fromJson)),
    );
  }

  /// The plan's revision the answer was read at.
  final int revision;

  /// The plan's runs, as getProjectWork gives them.
  final List<ProjectWorkRun> runs;

  /// The items of the plan's own issues, by story and issue.
  final List<PlanWorkNeed> needsYou;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'runs': [for (final e1 in runs) e1.toJson()],
    'needsYou': [for (final e1 in needsYou) e1.toJson()],
  };

  @override
  String toString() => 'PlanRunningWork(revision, runs, needsYou)';
}

/// The plan's revision the person saw.
final class PlanSeen {
  const PlanSeen({required this.revision});

  factory PlanSeen.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSeen(revision: members.required('revision', Members.whole));
  }

  final int revision;

  Map<String, Object?> toJson() => {'revision': revision};

  @override
  String toString() => 'PlanSeen(revision)';
}

/// What became of a split.
final class PlanSplit {
  const PlanSplit({this.revision, required this.issues});

  factory PlanSplit.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSplit(
      revision: members.optional('revision', Members.whole),
      issues: members.required('issues', Members.listOf(PlanSplitResult.fromJson)),
    );
  }

  /// The plan's revision that holds it, the same one for the same split sent again, also where every issue was refused;
  /// absent while it is not known of an issue whether it stands, since the plan holds the split only once that is known
  /// of each.
  final int? revision;

  /// Each issue, in the order sent.
  final List<PlanSplitResult> issues;

  Map<String, Object?> toJson() => {
    'revision': ?revision,
    'issues': [for (final e1 in issues) e1.toJson()],
  };

  @override
  String toString() => 'PlanSplit(revision, issues)';
}

/// One new issue of a split.
final class PlanSplitIssue {
  const PlanSplitIssue({
    required this.title,
    required this.mustBeTrue,
    required this.estimateMinutes,
    required this.repository,
  });

  factory PlanSplitIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSplitIssue(
      title: members.required('title', Members.text),
      mustBeTrue: members.required('mustBeTrue', Members.text),
      estimateMinutes: members.required('estimateMinutes', Members.whole),
      repository: members.required('repository', Members.text),
    );
  }

  /// One line without control characters, as NewIssueRequest takes it.
  final String title;

  /// The paragraph the issue's text opens with, as NewIssueRequest takes it.
  final String mustBeTrue;

  /// Its estimate, which counts against the story's bound.
  final int estimateMinutes;

  /// The repository of the project it is made in.
  final String repository;

  Map<String, Object?> toJson() => {
    'title': title,
    'mustBeTrue': mustBeTrue,
    'estimateMinutes': estimateMinutes,
    'repository': repository,
  };

  @override
  String toString() => 'PlanSplitIssue(title, mustBeTrue, estimateMinutes, repository)';
}

/// Splits a story of a running plan into new issues.
final class PlanSplitRequest {
  const PlanSplitRequest({required this.issues, required this.reason, required this.seen});

  factory PlanSplitRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSplitRequest(
      issues: members.required('issues', Members.listOf(PlanSplitIssue.fromJson)),
      reason: members.required('reason', Members.text),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  /// The new issues, in the order they are made.
  final List<PlanSplitIssue> issues;

  /// Why, one line of words, kept in the plan's events.
  final String reason;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {
    'issues': [for (final e1 in issues) e1.toJson()],
    'reason': reason,
    'seen': seen.toJson(),
  };

  @override
  String toString() => 'PlanSplitRequest(issues, reason, seen)';
}

/// What became of one new issue: its id where it stands, or the refusal, never both; with neither it is not known yet
/// whether it stands, and the same call sent again tells.
final class PlanSplitResult {
  const PlanSplitResult({this.issue, this.refusal});

  factory PlanSplitResult.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSplitResult(
      issue: members.optional('issue', Members.text),
      refusal: members.optional('refusal', TrackerProblem.fromJson),
    );
  }

  final String? issue;

  final TrackerProblem? refusal;

  Map<String, Object?> toJson() => {'issue': ?issue, 'refusal': ?refusal?.toJson()};

  @override
  String toString() => 'PlanSplitResult(issue, refusal)';
}

/// Where a group stands.
final class PlanSpot {
  const PlanSpot({required this.lane, this.subLane, this.start, this.end});

  factory PlanSpot.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSpot(
      lane: members.required('lane', Members.text),
      subLane: members.optional('subLane', Members.text),
      start: members.optional('start', Members.text),
      end: members.optional('end', Members.text),
    );
  }

  /// The lane, as the group's placement names it.
  final String lane;

  /// The sub-lane, as the group's placement names it; absent when the agent works it itself.
  final String? subLane;

  /// When the forecast starts the group; absent where it has no start.
  final String? start;

  /// When the forecast ends the group; absent where it has no end.
  final String? end;

  Map<String, Object?> toJson() => {'lane': lane, 'subLane': ?subLane, 'start': ?start, 'end': ?end};

  @override
  String toString() => 'PlanSpot(lane, subLane, start, end)';
}

/// The known words; a later version may add one.
abstract final class PlanState {
  static const draft = 'DRAFT';
  static const running = 'RUNNING';
  static const ended = 'ENDED';

  static const values = [draft, running, ended];
}

/// The stock of certified keys of a running plan, whose purpose is `planner/<plan>`: the tasks of every story and every
/// issue of no story of the plan draw from it, and so do the plan's deputy and its assistant, and it ends with the
/// plan. Without a key left for the deputy or the assistant the plan goes on without it. Issues a split makes take only
/// keys the stock has left.
final class PlanStock {
  const PlanStock({
    required this.plan,
    required this.needsYou,
    required this.keysWanted,
    this.keysLeft,
    this.releaseRepositories,
    this.wholeProject,
  });

  factory PlanStock.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanStock(
      plan: members.required('plan', Members.text),
      needsYou: members.required('needsYou', Members.flag),
      keysWanted: members.required('keysWanted', Members.whole),
      keysLeft: members.optional('keysLeft', Members.whole),
      releaseRepositories: members.optional('releaseRepositories', Members.listOf(ReleaseRepository.fromJson)),
      wholeProject: members.optional('wholeProject', Members.flag),
    );
  }

  /// The plan's id, as getPlans names it.
  final String plan;

  /// Whether an issue of the plan's runs waits for a key, as no released task is left or its repository is not
  /// released: one item that asks the person for the whole plan, in place of an item for each such issue.
  final bool needsYou;

  /// How many certified keys the stock is to hold, the sum of `keysWanted` of the plan's runs and what the plan's
  /// deputy, also while it is switched off, and its assistant may still draw until the plan ends; the first task of an
  /// issue that waits for a blocker counts from the release on.
  final int keysWanted;

  /// The certified keys left in the stock; absent where Porelo did not say, which is never none.
  final int? keysLeft;

  /// What the stock's release has to name, over all the plan's runs together, in the order of the names: each
  /// repository of an offer that waits or of an open issue an agent works in the plan's stories and its issues of no
  /// story, those held back included, once; `wanted` adds up to `keysWanted`, a task that reads every repository and
  /// names none counted in the project's own. Absent while that is not known yet, as without a board or where a task's
  /// repository cannot be told: absent is not known, an empty list none.
  final List<ReleaseRepository>? releaseRepositories;

  /// Whether a task that waits for a key of the stock reads every repository of the project; present with
  /// `releaseRepositories`.
  final bool? wholeProject;

  Map<String, Object?> toJson() => {
    'plan': plan,
    'needsYou': needsYou,
    'keysWanted': keysWanted,
    'keysLeft': ?keysLeft,
    if (releaseRepositories case final v1?) 'releaseRepositories': [for (final e2 in v1) e2.toJson()],
    'wholeProject': ?wholeProject,
  };

  @override
  String toString() => 'PlanStock(plan, needsYou, keysWanted, keysLeft, releaseRepositories, wholeProject)';
}

/// A story of the plan's scope, or an issue of no story the scope holds, with its baseline and forecast. It names
/// exactly one of `story` and `issue`.
final class PlanStory {
  const PlanStory({
    this.story,
    this.issue,
    this.shortName,
    required this.baseline,
    required this.endByEstimates,
    this.endWithEveryIssueAtP80,
    this.title,
    this.link,
    this.planned,
    this.reached,
    this.offBy,
    required this.milestones,
  });

  factory PlanStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanStory(
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      shortName: members.optional('shortName', Members.text),
      baseline: members.required('baseline', PlanBaseline.fromJson),
      endByEstimates: members.required('endByEstimates', Members.text),
      endWithEveryIssueAtP80: members.optional('endWithEveryIssueAtP80', Members.text),
      title: members.optional('title', Members.text),
      link: members.optional('link', Members.text),
      planned: members.optional('planned', Members.text),
      reached: members.optional('reached', Members.text),
      offBy: members.optional('offBy', Members.fraction),
      milestones: members.required('milestones', Members.listOf(Members.text)),
    );
  }

  /// The story; absent for an issue of no story.
  final String? story;

  /// The issue of no story the scope holds, which owns its group `<issue>` as a story owns its issues' groups
  /// `<story>:<issue>`; absent for a story.
  final String? issue;

  /// The story's or issue's short name; absent where the board does not hold it.
  final String? shortName;

  final PlanBaseline baseline;

  /// The end the story's estimates give as last computed; the plan's end while none is known.
  final String endByEstimates;

  /// The end with every issue at its 80th percentile; absent where that is not measured.
  final String? endWithEveryIssueAtP80;

  /// The story's or issue's title as the tracker holds it; absent where the plan does not name it.
  final String? title;

  /// The story or issue on the tracker; absent where the plan does not name it.
  final String? link;

  /// The first end by estimates after joining, frozen once known; absent until known.
  final String? planned;

  /// The first time all its issues stood in review or closed; absent until reached.
  final String? reached;

  /// Reached minus planned in minutes, positive when late; absent unless both are known.
  final double? offBy;

  /// The milestones the story or issue reached, in the order reached.
  ///
  /// One of [PlanMilestone], or a word this code does not know.
  final List<String> milestones;

  Map<String, Object?> toJson() => {
    'story': ?story,
    'issue': ?issue,
    'shortName': ?shortName,
    'baseline': baseline.toJson(),
    'endByEstimates': endByEstimates,
    'endWithEveryIssueAtP80': ?endWithEveryIssueAtP80,
    'title': ?title,
    'link': ?link,
    'planned': ?planned,
    'reached': ?reached,
    'offBy': ?offBy,
    'milestones': milestones,
  };

  @override
  String toString() =>
      'PlanStory(story, issue, shortName, baseline, endByEstimates, endWithEveryIssueAtP80, title, link, planned, reached, offBy, milestones)';
}

/// How many issues and minutes the assistant may add to a story.
final class PlanStoryBound {
  const PlanStoryBound({required this.issues, required this.minutes});

  factory PlanStoryBound.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanStoryBound(
      issues: members.required('issues', Members.whole),
      minutes: members.required('minutes', Members.whole),
    );
  }

  final int issues;

  final int minutes;

  Map<String, Object?> toJson() => {'issues': issues, 'minutes': minutes};

  @override
  String toString() => 'PlanStoryBound(issues, minutes)';
}

/// The issues and minutes the assistant added to a story in one plan: those the tracker took, by the estimates they
/// were made with.
final class PlanStoryUsed {
  const PlanStoryUsed({required this.issues, required this.minutes});

  factory PlanStoryUsed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanStoryUsed(
      issues: members.required('issues', Members.whole),
      minutes: members.required('minutes', Members.whole),
    );
  }

  final int issues;

  final int minutes;

  Map<String, Object?> toJson() => {'issues': issues, 'minutes': minutes};

  @override
  String toString() => 'PlanStoryUsed(issues, minutes)';
}

/// How many sub-agents one lane has, at most as many as the person set for it, and none where the person set none.
final class PlanSubAgentsChange {
  const PlanSubAgentsChange({required this.lane, required this.count});

  factory PlanSubAgentsChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSubAgentsChange(
      lane: members.required('lane', Members.text),
      count: members.required('count', Members.whole),
    );
  }

  /// The lane, as the placements name it.
  final String lane;

  final int count;

  Map<String, Object?> toJson() => {'lane': lane, 'count': count};

  @override
  String toString() => 'PlanSubAgentsChange(lane, count)';
}

/// One plan of a project, summed up for the list of every plan.
final class PlanSummary {
  const PlanSummary({
    required this.id,
    this.name,
    required this.state,
    required this.project,
    required this.revision,
    required this.stories,
    required this.issues,
    this.built,
    required this.bounds,
    this.made,
    this.started,
    this.ended,
    this.endedReason,
    this.timeUsed,
    this.tokensUsed,
    required this.needsYou,
    required this.lanes,
    this.checks,
  });

  factory PlanSummary.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSummary(
      id: members.required('id', Members.text),
      name: members.optional('name', Members.text),
      state: members.required('state', Members.text),
      project: members.required('project', Members.text),
      revision: members.required('revision', Members.whole),
      stories: members.required('stories', Members.listOf(PlanSummaryStory.fromJson)),
      issues: members.required('issues', Members.whole),
      built: members.optional('built', Members.whole),
      bounds: members.required('bounds', PlanSummaryBounds.fromJson),
      made: members.optional('made', Members.text),
      started: members.optional('started', Members.text),
      ended: members.optional('ended', Members.text),
      endedReason: members.optional('endedReason', PlanReason.fromJson),
      timeUsed: members.optional('timeUsed', Members.fraction),
      tokensUsed: members.optional('tokensUsed', Members.whole),
      needsYou: members.required('needsYou', Members.whole),
      lanes: members.required('lanes', Members.listOf(PlanLane.fromJson)),
      checks: members.optional('checks', Members.listOf(PlanReason.fromJson)),
    );
  }

  final String id;

  /// The plan's name as the person gave it; absent while it has none.
  final String? name;

  /// One of [PlanSummaryState], or a word this code does not know.
  final String state;

  final String project;

  /// The revision of the plan's last event.
  final int revision;

  /// Each story of the plan's scope, then each issue of no story it holds, in the order they joined.
  final List<PlanSummaryStory> stories;

  /// How many issues the plan's scope holds.
  final int issues;

  /// How many of the scope's issues stand in review or later on the board the store holds; absent while it holds none.
  final int? built;

  final PlanSummaryBounds bounds;

  /// When the draft was made, for a draft alone; a later change of it does not move it.
  final String? made;

  /// When the plan started; absent for a draft.
  final String? started;

  /// When the plan ended, for an ended plan alone: the time of the event that ended it, else its end, which passed.
  final String? ended;

  /// Why the plan ended, for an ended plan alone: ENDED_BY_PERSON, the person ended it; ENDED_REVIEWED, every issue of
  /// it stands in review or is closed; ENDED_TIME, its end time passed.
  final PlanReason? endedReason;

  /// The share of the plan's time used, from its start to now or to when it ended, over its start to its end; absent
  /// for a draft.
  final double? timeUsed;

  /// The tokens the plan's tasks used, cache reads included, from Porelo's task records; absent for a draft and
  /// wherever the figure is not known whole, never 0 in its place.
  final int? tokensUsed;

  /// How many items of getProjectWork's needsYou name an issue the plan's scope holds, none of which is an analysis,
  /// one more while the running plan reached a usage bound of its own, and one more while its stock says `needsYou`.
  final int needsYou;

  /// Each lane's answer from the plan's last analysis, as getPlan names it; empty before a first analysis.
  final List<PlanLane> lanes;

  /// For a draft, the checks that stand before its release over the board the store holds, empty when it may be
  /// released; absent for a plan that is no draft and while the store holds no board. The code is one of NO_PLAN_FIELD,
  /// NOT_ON_BOARD, NOT_IN_STORY, NOT_IN_BACKLOG, NO_ESTIMATE, DEPENDENCY_OUTSIDE, HELD_BY_PLAN, STORY_HELD,
  /// ANALYSIS_NOT_ACCEPTED and ANALYSIS_NOT_MADE; a reader shows the words of a code it does not know.
  final List<PlanReason>? checks;

  Map<String, Object?> toJson() => {
    'id': id,
    'name': ?name,
    'state': state,
    'project': project,
    'revision': revision,
    'stories': [for (final e1 in stories) e1.toJson()],
    'issues': issues,
    'built': ?built,
    'bounds': bounds.toJson(),
    'made': ?made,
    'started': ?started,
    'ended': ?ended,
    'endedReason': ?endedReason?.toJson(),
    'timeUsed': ?timeUsed,
    'tokensUsed': ?tokensUsed,
    'needsYou': needsYou,
    'lanes': [for (final e1 in lanes) e1.toJson()],
    if (checks case final v1?) 'checks': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'PlanSummary(id, name, state, project, revision, stories, issues, built, bounds, made, started, ended, endedReason, timeUsed, tokensUsed, needsYou, lanes, checks)';
}

/// A plan's end and its usage bound in tokens; a draft's are those the work rules give now.
final class PlanSummaryBounds {
  const PlanSummaryBounds({required this.end, required this.tokens});

  factory PlanSummaryBounds.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSummaryBounds(
      end: members.required('end', Members.text),
      tokens: members.required('tokens', Members.whole),
    );
  }

  /// When the plan ends at the latest.
  final String end;

  /// The usage bound in tokens in total, cache reads included.
  final int tokens;

  Map<String, Object?> toJson() => {'end': end, 'tokens': tokens};

  @override
  String toString() => 'PlanSummaryBounds(end, tokens)';
}

/// The known words; a later version may add one.
abstract final class PlanSummaryState {
  static const draft = 'DRAFT';
  static const running = 'RUNNING';
  static const ended = 'ENDED';

  static const values = [draft, running, ended];
}

/// A story of a plan's scope, or an issue of no story it holds. It names exactly one of `story` and `issue`.
final class PlanSummaryStory {
  const PlanSummaryStory({this.story, this.issue, this.title});

  factory PlanSummaryStory.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanSummaryStory(
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      title: members.optional('title', Members.text),
    );
  }

  /// The story; absent for an issue of no story.
  final String? story;

  /// The issue of no story the scope holds; absent for a story.
  final String? issue;

  /// Its title on the board the store holds; absent while it holds none or holds no such item.
  final String? title;

  Map<String, Object?> toJson() => {'story': ?story, 'issue': ?issue, 'title': ?title};

  @override
  String toString() => 'PlanSummaryStory(story, issue, title)';
}

/// A usage bound in tokens, cache reads included, in total and optionally per model.
final class PlanTokens {
  const PlanTokens({required this.tokens, this.perModel});

  factory PlanTokens.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanTokens(
      tokens: members.required('tokens', Members.whole),
      perModel: members.optional('perModel', Members.mapOf(Members.whole)),
    );
  }

  final int tokens;

  /// The bound per model, by the model's name.
  final Map<String, int>? perModel;

  Map<String, Object?> toJson() => {'tokens': tokens, 'perModel': ?perModel};

  @override
  String toString() => 'PlanTokens(tokens, perModel)';
}

/// A named variant of one plan: inputs the person kept, and what they gave when they were kept. It is no plan: nothing
/// of it runs, is placed or reaches the board.
final class PlanVariant {
  const PlanVariant({
    required this.name,
    required this.at,
    required this.revision,
    required this.inputs,
    required this.estimates,
    required this.ends,
    required this.calibration,
  });

  factory PlanVariant.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariant(
      name: members.required('name', Members.text),
      at: members.required('at', Members.text),
      revision: members.required('revision', Members.whole),
      inputs: members.required('inputs', PlanInputs.fromJson),
      estimates: members.required('estimates', Members.listOf(PlanVariantEstimate.fromJson)),
      ends: members.required('ends', Members.listOf(PlanVariantEnd.fromJson)),
      calibration: members.required('calibration', PlanCalibration.fromJson),
    );
  }

  final String name;

  /// When it was kept.
  final String at;

  /// The plan's revision it was computed at.
  final int revision;

  /// Every input the variant stands for; one is absent only where the plan had none.
  final PlanInputs inputs;

  /// The estimates it was computed with, one for each issue.
  final List<PlanVariantEstimate> estimates;

  /// The ends it gave, in the plan's order.
  final List<PlanVariantEnd> ends;

  /// The calibration it was computed under.
  final PlanCalibration calibration;

  Map<String, Object?> toJson() => {
    'name': name,
    'at': at,
    'revision': revision,
    'inputs': inputs.toJson(),
    'estimates': [for (final e1 in estimates) e1.toJson()],
    'ends': [for (final e1 in ends) e1.toJson()],
    'calibration': calibration.toJson(),
  };

  @override
  String toString() => 'PlanVariant(name, at, revision, inputs, estimates, ends, calibration)';
}

/// The ends a variant gave one story, or one issue of no story; exactly one of `story` and `issue` is present, as in
/// PlanStory.
final class PlanVariantEnd {
  const PlanVariantEnd({this.story, this.issue, required this.endByEstimates, this.endWithEveryIssueAtP80});

  factory PlanVariantEnd.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariantEnd(
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      endByEstimates: members.required('endByEstimates', Members.text),
      endWithEveryIssueAtP80: members.optional('endWithEveryIssueAtP80', Members.text),
    );
  }

  final String? story;

  final String? issue;

  /// The end its estimates gave.
  final String endByEstimates;

  /// The end with every issue at its 80th percentile; absent where that was not measured.
  final String? endWithEveryIssueAtP80;

  Map<String, Object?> toJson() => {
    'story': ?story,
    'issue': ?issue,
    'endByEstimates': endByEstimates,
    'endWithEveryIssueAtP80': ?endWithEveryIssueAtP80,
  };

  @override
  String toString() => 'PlanVariantEnd(story, issue, endByEstimates, endWithEveryIssueAtP80)';
}

/// What a variant was computed with for one issue, in minutes.
final class PlanVariantEstimate {
  const PlanVariantEstimate({required this.issue, this.estimate, this.remaining, required this.source});

  factory PlanVariantEstimate.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariantEstimate(
      issue: members.required('issue', Members.text),
      estimate: members.optional('estimate', Members.whole),
      remaining: members.optional('remaining', Members.whole),
      source: members.required('source', Members.text),
    );
  }

  final String issue;

  /// The issue's estimate; absent where it had none.
  final int? estimate;

  /// What was left of it; absent where nothing said so.
  final int? remaining;

  /// Where the figures came from. TRACKER: the issue's estimate on the tracker.
  ///
  /// One of [PlanVariantEstimateSource], or a word this code does not know.
  final String source;

  Map<String, Object?> toJson() => {'issue': issue, 'estimate': ?estimate, 'remaining': ?remaining, 'source': source};

  @override
  String toString() => 'PlanVariantEstimate(issue, estimate, remaining, source)';
}

/// The known words; a later version may add one.
abstract final class PlanVariantEstimateSource {
  static const tracker = 'TRACKER';

  static const values = [tracker];
}

/// Keeps inputs of a plan as a variant.
final class PlanVariantRequest {
  const PlanVariantRequest({required this.name, this.inputs, required this.seen});

  factory PlanVariantRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariantRequest(
      name: members.required('name', Members.text),
      inputs: members.optional('inputs', PlanInputs.fromJson),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  /// The variant's name, by the rules of PlanRenameRequest's `name`.
  final String name;

  /// The inputs to keep; left out, or a member of it left out, the plan's present one.
  final PlanInputs? inputs;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'name': name, 'inputs': ?inputs?.toJson(), 'seen': seen.toJson()};

  @override
  String toString() => 'PlanVariantRequest(name, inputs, seen)';
}

/// Makes a variant's inputs the plan's.
final class PlanVariantTakeRequest {
  const PlanVariantTakeRequest({required this.name, required this.seen});

  factory PlanVariantTakeRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariantTakeRequest(
      name: members.required('name', Members.text),
      seen: members.required('seen', PlanSeen.fromJson),
    );
  }

  /// The name of the variant to take.
  final String name;

  final PlanSeen seen;

  Map<String, Object?> toJson() => {'name': name, 'seen': seen.toJson()};

  @override
  String toString() => 'PlanVariantTakeRequest(name, seen)';
}

/// One page of a plan's variants, ordered by name. It holds whole variants, its JSON under 60,000 characters unless its
/// one variant alone is longer.
final class PlanVariants {
  const PlanVariants({required this.variants, this.next});

  factory PlanVariants.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanVariants(
      variants: members.required('variants', Members.listOf(PlanVariant.fromJson)),
      next: members.optional('next', Members.text),
    );
  }

  final List<PlanVariant> variants;

  /// The name to pass as `after` for the following page; absent on the last page.
  final String? next;

  Map<String, Object?> toJson() => {
    'variants': [for (final e1 in variants) e1.toJson()],
    'next': ?next,
  };

  @override
  String toString() => 'PlanVariants(variants, next)';
}

/// What the plan's watch sees now.
final class PlanWatch {
  const PlanWatch({required this.at, required this.tasks, required this.findings});

  factory PlanWatch.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWatch(
      at: members.required('at', Members.text),
      tasks: members.required('tasks', Members.listOf(WatchedTask.fromJson)),
      findings: members.required('findings', Members.listOf(WatchFinding.fromJson)),
    );
  }

  /// When it was computed.
  final String at;

  /// The plan's tasks at work, its deputy and its assistant left out.
  final List<WatchedTask> tasks;

  final List<WatchFinding> findings;

  Map<String, Object?> toJson() => {
    'at': at,
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'findings': [for (final e1 in findings) e1.toJson()],
  };

  @override
  String toString() => 'PlanWatch(at, tasks, findings)';
}

/// The most tasks at work at once, at most what the person set.
final class PlanWipChange {
  const PlanWipChange({this.count});

  factory PlanWipChange.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWipChange(count: members.optional('count', Members.whole));
  }

  /// The limit; left out, the assistant's own goes and the person's stands again, or none where the person set none.
  final int? count;

  Map<String, Object?> toJson() => {'count': ?count};

  @override
  String toString() => 'PlanWipChange(count)';
}

final class PlanWork {
  const PlanWork({
    required this.run,
    required this.tasks,
    required this.coordinator,
    required this.since,
    required this.atWork,
    required this.repositories,
    required this.comment,
    required this.readingRounds,
    required this.issueReadingRounds,
    required this.issues,
    required this.starts,
    this.groups,
  });

  factory PlanWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWork(
      run: members.required('run', Members.text),
      tasks: members.required('tasks', Members.listOf(PlanWorkTask.fromJson)),
      coordinator: members.nullable('coordinator', Members.text),
      since: members.required('since', Members.text),
      atWork: members.required('atWork', Members.flag),
      repositories: members.required('repositories', Members.listOf(PlanRepositoryWork.fromJson)),
      comment: members.required('comment', Members.text),
      readingRounds: members.required('readingRounds', Members.whole),
      issueReadingRounds: members.required('issueReadingRounds', Members.listOf(IssueReadingRounds.fromJson)),
      issues: members.required('issues', Members.listOf(PlanWorkIssue.fromJson)),
      starts: members.required('starts', Members.listOf(PlanningStartTask.fromJson)),
      groups: members.optional('groups', Members.listOf(PlanWorkGroup.fromJson)),
    );
  }

  final String run;

  final List<PlanWorkTask> tasks;

  final String? coordinator;

  final String since;

  final bool atWork;

  final List<PlanRepositoryWork> repositories;

  final String comment;

  final int readingRounds;

  final List<IssueReadingRounds> issueReadingRounds;

  final List<PlanWorkIssue> issues;

  /// The run's offers made without a request of the window's, which wait for their Start: an author sent back to answer
  /// the points open at the gate push its work waits at, with the role that built the work and that push as its place,
  /// started under that push's name; an author sent back to answer the points open at its task's own pull request, once
  /// Porelo forwarded the gate push there, with the same role and place ownPullRequest, started under the same task's
  /// name; or an author of an issue that was built before, started again in the task of that build, with the place
  /// ownPullRequest, while its pull request is open, as a new task with no place that goes on in that pull request
  /// where the task is gone or somebody else's commit stands on its branch, and as a new task with no place from the
  /// default branch once it is merged, which is asked right before the Start; or, where the reading rule names a role
  /// that reads another task's work, a task of that role at a new head at the place the work waits at, with that place,
  /// started under a task name of its own, never the name of the task whose work it reads; or the building work of an
  /// issue the run's Start held back by a blocker or a wait not done, once each of them stands in review or closed,
  /// with the building rule's role, no place and no result, for that one issue, which the run's repositories then list,
  /// started under a task name of its own, and served only while nothing holds the issue back on the board as it
  /// stands. The planner starts each once through Porelo's Start, so the window only shows them; empty when none waits,
  /// and for a stopped or halted run.
  final List<PlanningStartTask> starts;

  /// Each group of the run's work with its lane, and the reason of one the plan holds back; absent where the plan names
  /// no groups.
  final List<PlanWorkGroup>? groups;

  Map<String, Object?> toJson() => {
    'run': run,
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'coordinator': coordinator,
    'since': since,
    'atWork': atWork,
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'comment': comment,
    'readingRounds': readingRounds,
    'issueReadingRounds': [for (final e1 in issueReadingRounds) e1.toJson()],
    'issues': [for (final e1 in issues) e1.toJson()],
    'starts': [for (final e1 in starts) e1.toJson()],
    if (groups case final v1?) 'groups': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'PlanWork(run, tasks, coordinator, since, atWork, repositories, comment, readingRounds, issueReadingRounds, issues, starts, groups)';
}

/// One group of the run's work, as the plan places it.
final class PlanWorkGroup {
  const PlanWorkGroup({required this.group, required this.lane, this.reason, this.reasonText});

  factory PlanWorkGroup.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWorkGroup(
      group: members.required('group', Members.text),
      lane: members.required('lane', Members.text),
      reason: members.optional('reason', Members.text),
      reasonText: members.optional('reasonText', Members.text),
    );
  }

  /// The plan's name of the group, `<story>:<issue>` for an issue of the run's story.
  final String group;

  /// The lane the group runs in, the agent responsible for its repository, else the repository.
  final String lane;

  /// Why the group waits, as `HeldGroup.reason`; absent for a group placed to start or at work.
  final String? reason;

  /// The reason in words, present with `reason`.
  final String? reasonText;

  Map<String, Object?> toJson() => {'group': group, 'lane': lane, 'reason': ?reason, 'reasonText': ?reasonText};

  @override
  String toString() => 'PlanWorkGroup(group, lane, reason, reasonText)';
}

final class PlanWorkIssue {
  const PlanWorkIssue({
    required this.issue,
    required this.reason,
    required this.rounds,
    required this.roundsMost,
    required this.atWork,
    required this.needsYou,
    required this.readingStopped,
    required this.findings,
    this.startRefusal,
  });

  factory PlanWorkIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWorkIssue(
      issue: members.required('issue', Members.text),
      reason: members.required('reason', Members.text),
      rounds: members.required('rounds', Members.whole),
      roundsMost: members.required('roundsMost', Members.whole),
      atWork: members.required('atWork', Members.flag),
      needsYou: members.required('needsYou', Members.flag),
      readingStopped: members.required('readingStopped', Members.flag),
      findings: members.required('findings', Members.listOf(Finding.fromJson)),
      startRefusal: members.optional('startRefusal', TaskRefusal.fromJson),
    );
  }

  final String issue;

  /// Why the issue needs attention, NONE if it does not; MANUAL says a person now works it by hand, so no further task
  /// of the run takes it, no role is bound to it and it needs nobody's attention; it is shown as the person's.
  /// BLOCKING_FINDINGS and ROUND_LIMIT both stop a reading with blocking findings, readingStopped true: below the
  /// readings granted and at them. In a run of a running plan a reading below them leads to its rework by itself and
  /// asks nobody, so BLOCKING_FINDINGS stands there only where no rework may follow, such as at an issue a person works
  /// by hand; a rework that cannot be offered leaves the reading stopped with NEXT_STEP_UNAVAILABLE. INVALID_FINDINGS
  /// stops a reading whose findings could not be read, readingStopped true, with a round counted, roundsMost raised by
  /// one without using up the limit, and no findings kept: the person has the same build read again or takes it to
  /// Review; an issue moved meanwhile gets NEXT_STEP_UNAVAILABLE without a stop, as at any end. FAILED says the task
  /// did not finish or declared its work failed, BLOCKED that it declared its work blocked; the issue stays in its
  /// state and the task's why says what went wrong. NOTHING_PUSHED says the task ended and Porelo's gate knows no push
  /// of it: its agent made no change, or handed none in; the issue stays in its state, and the task's answer says why.
  /// A reader's FAILED or BLOCKED stops its reading as INVALID_FINDINGS does, readingStopped true, with a round
  /// counted, roundsMost raised by one without using up the limit, and no findings kept. PLACE_CHANGED says what was
  /// read where the issue's work waits, or another author's end, named another task or place than the run keeps, or
  /// that Porelo refused to start the issue's rework at its kept place as NotTheTasksPush; the kept place stands and
  /// nothing moved. It also says that a rework waits, its offer still offered, as another task holds the branch of the
  /// open pull request of the issue's last build, or its task cannot go on there and the pull request's address is not
  /// known: no new task starts beside an open pull request, and the start is tried again. PLACE_UNREADABLE says the
  /// same of a rework while that pull request or its forge cannot be read. START_REFUSED says Porelo refused to start
  /// the issue's offered task, with `startRefusal` naming why; the offer stays offered, and each issue the planner
  /// moved to its working state for that Start goes back to the state it came from, in a write checked against the
  /// versions read just before, tried again while the tracker is busy; where one of them was moved since, nothing goes
  /// back and they ask with NEXT_STEP_UNAVAILABLE. The same give-back follows a stop, a halt, a new order, a story gone
  /// and a wait for a key run out of an offer whose task never started. STOP_HELD says Porelo would not stop the
  /// issue's started task because it holds work that never reached the gate: the task and the issue's lane stay, and
  /// `startRefusal` carries Porelo's words as its `detail` under the name HoldsWork. NO_CERTIFIED_KEY says the issue's
  /// offered task found no certified key in its plan's stock for one polling period (`planner.poll-interval`, three
  /// minutes unless set; counted from the planner's first pass that finds none, so it begins again after a restart):
  /// the offer stays offered with no refusal, and it starts once a start draws a key, which clears the reason; the
  /// run's stop replaces it, and so does START_REFUSED where Porelo refuses the offer for another reason. The person's
  /// Certify more for the plan is the way out, and a task the person pressed, which draws from the stock of its own
  /// press, asks nobody. NOT_RELEASED says the same of an offered task that found keys left in its stock for one
  /// polling period, but none whose release names the task's repository, or the whole project for a task that reads
  /// every repository: it ends as NO_CERTIFIED_KEY does, and the two replace each other when the cause changes. The
  /// person's release of the repository is the way out; an ended plan asks for neither. RESULT_WAITS says Porelo holds
  /// the result of the issue's stage task but the planner cannot take it for want of access to the forge; the planner
  /// takes it when the task hands it in again after access is given. A later hand-in refused or found missing replaces
  /// it with NEXT_STEP_UNAVAILABLE; a stop, a halt or the person's move ends it too. An issue that waits for its
  /// story's analysis or estimate says NONE, since the analysis itself asks the person; acceptAnalysis moves the issue
  /// on. REJECTED_WITHOUT_POINTS, REVIEW_ROUNDS_USED, PLACE_UNREADABLE, PLACE_CLOSED and MERGED_OTHER_HEAD stop an
  /// issue whose work waits at a place: rejected with nothing open, its reworks there used up, what is open there
  /// unreadable, closed unmerged, or merged, landed or approved at another head than the one reviewed; nothing moved.
  /// Points or findings open there, with nothing held and no task of the issue offered or at work, send the issue back
  /// to its rework instead, its author offered again in starts; a reviewer offered there and not started yet holds the
  /// rework back, and an end read there voids that reviewer. A move of the issue by hand clears its reason and its
  /// stop. STOPPED_ON_REPORT says the plan's deputy reported the issue's task, which was stopped, or works on where the
  /// plan's stops of the hour are used up; only the person answers it.
  ///
  /// One of [PlanWorkIssueReason], or a word this code does not know.
  final String reason;

  final int rounds;

  final int roundsMost;

  final bool atWork;

  final bool needsYou;

  final bool readingStopped;

  final List<Finding> findings;

  /// What Porelo refused the Start of the issue's offered task with, present while that refusal stands, the reason
  /// being START_REFUSED, or PLACE_CHANGED for a rework refused as NotTheTasksPush; with STOP_HELD it is the stop
  /// Porelo refused, named HoldsWork, with no parameters; with NEXT_STEP_UNAVAILABLE it is, named NotStartedByPlanner,
  /// why the planner did not make the issue's last start, as its story, an issue or a blocker changed since it was
  /// pressed or an earlier try of it failed and used its key, and absent where that reason has another cause. Its
  /// parameter `pullRequest` says that the start was not made for what became of the pull request of the issue's last
  /// build: CLOSED for one closed unmerged, UNKNOWN where nobody can tell, OTHER_CHOICE where the rework asks for a
  /// mode, agent, model or effort the task of that build cannot change to. The person's next Start of the issue passes
  /// over it and begins as a new task from the default branch. A StartRuleBroken names its `rule` and `detail` in the
  /// refusal's parameters as Porelo gave them, and a RightsChanged names nothing.
  final TaskRefusal? startRefusal;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'reason': reason,
    'rounds': rounds,
    'roundsMost': roundsMost,
    'atWork': atWork,
    'needsYou': needsYou,
    'readingStopped': readingStopped,
    'findings': [for (final e1 in findings) e1.toJson()],
    'startRefusal': ?startRefusal?.toJson(),
  };

  @override
  String toString() =>
      'PlanWorkIssue(issue, reason, rounds, roundsMost, atWork, needsYou, readingStopped, findings, startRefusal)';
}

/// The known words; a later version may add one.
abstract final class PlanWorkIssueReason {
  static const none = 'NONE';
  static const blockingFindings = 'BLOCKING_FINDINGS';
  static const roundLimit = 'ROUND_LIMIT';
  static const unpushed = 'UNPUSHED';
  static const nothingPushed = 'NOTHING_PUSHED';
  static const failed = 'FAILED';
  static const blocked = 'BLOCKED';
  static const stopped = 'STOPPED';
  static const invalidFindings = 'INVALID_FINDINGS';
  static const saveRefused = 'SAVE_REFUSED';
  static const nextStepUnavailable = 'NEXT_STEP_UNAVAILABLE';
  static const placeChanged = 'PLACE_CHANGED';
  static const rejectedWithoutPoints = 'REJECTED_WITHOUT_POINTS';
  static const reviewRoundsUsed = 'REVIEW_ROUNDS_USED';
  static const placeUnreadable = 'PLACE_UNREADABLE';
  static const startRefused = 'START_REFUSED';
  static const stopHeld = 'STOP_HELD';
  static const noCertifiedKey = 'NO_CERTIFIED_KEY';
  static const notReleased = 'NOT_RELEASED';
  static const resultWaits = 'RESULT_WAITS';
  static const placeClosed = 'PLACE_CLOSED';
  static const mergedOtherHead = 'MERGED_OTHER_HEAD';
  static const stoppedOnReport = 'STOPPED_ON_REPORT';
  static const manual = 'MANUAL';

  static const values = [
    none,
    blockingFindings,
    roundLimit,
    unpushed,
    nothingPushed,
    failed,
    blocked,
    stopped,
    invalidFindings,
    saveRefused,
    nextStepUnavailable,
    placeChanged,
    rejectedWithoutPoints,
    reviewRoundsUsed,
    placeUnreadable,
    startRefused,
    stopHeld,
    noCertifiedKey,
    notReleased,
    resultWaits,
    placeClosed,
    mergedOtherHead,
    stoppedOnReport,
    manual,
  ];
}

/// One issue that asks the person, with what the plan's deputy may do about it. An analysis is no item here: only the
/// person answers one.
final class PlanWorkNeed {
  const PlanWorkNeed({
    required this.issue,
    required this.story,
    required this.reason,
    required this.since,
    required this.versions,
    required this.deputyAnswers,
    this.startRefusal,
  });

  factory PlanWorkNeed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWorkNeed(
      issue: members.required('issue', Members.text),
      story: members.required('story', Members.text),
      reason: members.required('reason', Members.text),
      since: members.required('since', Members.text),
      versions: members.required('versions', NeedVersions.fromJson),
      deputyAnswers: members.required('deputyAnswers', Members.listOf(Members.text)),
      startRefusal: members.optional('startRefusal', TaskRefusal.fromJson),
    );
  }

  final String issue;

  final String story;

  /// The reason the board gives the issue, the values of an issue's `attention`.
  ///
  /// One of [PlanWorkNeedReason], or a word this code does not know.
  final String reason;

  /// When the last task that worked the issue ended, else when its run started.
  final String since;

  /// What an answer sends back as `seen`.
  final NeedVersions versions;

  /// The answers the deputy may give now, each once; empty for an item only the person answers. One used up for this
  /// issue is left out.
  ///
  /// One of [DeputyAnswerWord], or a word this code does not know.
  final List<String> deputyAnswers;

  /// The `startRefusal` a PlanWorkIssue gives for this issue in the plan's own run, present exactly when that one is,
  /// so with START_REFUSED always. With START_REFUSED or PLACE_CHANGED it is what Porelo refused the issue's start
  /// with, with STOP_HELD the stop Porelo refused, and with NEXT_STEP_UNAVAILABLE why the planner did not make the
  /// issue's last start. Its `name`, `parameters` and `detail` name the cause; a caller that answers the item reads it
  /// first.
  final TaskRefusal? startRefusal;

  Map<String, Object?> toJson() => {
    'issue': issue,
    'story': story,
    'reason': reason,
    'since': since,
    'versions': versions.toJson(),
    'deputyAnswers': deputyAnswers,
    'startRefusal': ?startRefusal?.toJson(),
  };

  @override
  String toString() => 'PlanWorkNeed(issue, story, reason, since, versions, deputyAnswers, startRefusal)';
}

/// The known words; a later version may add one.
abstract final class PlanWorkNeedReason {
  static const blockingFindings = 'BLOCKING_FINDINGS';
  static const roundLimit = 'ROUND_LIMIT';
  static const unpushed = 'UNPUSHED';
  static const nothingPushed = 'NOTHING_PUSHED';
  static const failed = 'FAILED';
  static const blocked = 'BLOCKED';
  static const stopped = 'STOPPED';
  static const invalidFindings = 'INVALID_FINDINGS';
  static const saveRefused = 'SAVE_REFUSED';
  static const nextStepUnavailable = 'NEXT_STEP_UNAVAILABLE';
  static const placeChanged = 'PLACE_CHANGED';
  static const rejectedWithoutPoints = 'REJECTED_WITHOUT_POINTS';
  static const reviewRoundsUsed = 'REVIEW_ROUNDS_USED';
  static const placeUnreadable = 'PLACE_UNREADABLE';
  static const startRefused = 'START_REFUSED';
  static const stopHeld = 'STOP_HELD';
  static const noCertifiedKey = 'NO_CERTIFIED_KEY';
  static const notReleased = 'NOT_RELEASED';
  static const resultWaits = 'RESULT_WAITS';
  static const placeClosed = 'PLACE_CLOSED';
  static const mergedOtherHead = 'MERGED_OTHER_HEAD';
  static const stoppedOnReport = 'STOPPED_ON_REPORT';

  static const values = [
    blockingFindings,
    roundLimit,
    unpushed,
    nothingPushed,
    failed,
    blocked,
    stopped,
    invalidFindings,
    saveRefused,
    nextStepUnavailable,
    placeChanged,
    rejectedWithoutPoints,
    reviewRoundsUsed,
    placeUnreadable,
    startRefused,
    stopHeld,
    noCertifiedKey,
    notReleased,
    resultWaits,
    placeClosed,
    mergedOtherHead,
    stoppedOnReport,
  ];
}

final class PlanWorkTask {
  const PlanWorkTask({
    required this.task,
    required this.containerId,
    required this.machine,
    required this.repository,
    required this.issues,
    required this.state,
    required this.done,
    required this.mode,
    required this.agent,
    required this.model,
    required this.effort,
    required this.role,
    required this.readLanded,
    required this.since,
    required this.atWork,
    required this.ended,
    this.place,
    this.held,
    this.weaker,
    this.runtime,
    this.lacks,
  });

  factory PlanWorkTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWorkTask(
      task: members.required('task', Members.text),
      containerId: members.required('containerId', Members.text),
      machine: members.nullable('machine', Members.text),
      repository: members.required('repository', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      state: members.required('state', Members.text),
      done: members.required('done', Members.text),
      mode: members.required('mode', Members.text),
      agent: members.required('agent', Members.text),
      model: members.required('model', Members.text),
      effort: members.nullable('effort', Members.text),
      role: members.required('role', TaskRole.fromJson),
      readLanded: members.required('readLanded', Members.listOf(Members.text)),
      since: members.required('since', Members.text),
      atWork: members.required('atWork', Members.flag),
      ended: members.nullable('ended', TaskEnded.fromJson),
      place: members.optional('place', RunPlace.fromJson),
      held: members.optional('held', Members.whole),
      weaker: members.optional('weaker', Members.flag),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
    );
  }

  final String task;

  final String containerId;

  /// The machine's name as the person sees it, kept and answered back verbatim, never used as a path, a file name or a
  /// URL. Null until a report names it. Length is measured in Unicode code points, not UTF-16 code units.
  final String? machine;

  final String repository;

  final List<String> issues;

  final String state;

  final String done;

  final String mode;

  final String agent;

  final String model;

  /// The effort the task's order said it starts with, as the person's order sent it back; null when nobody said, as for
  /// a task that started by itself, never the offered effort.
  final String? effort;

  /// The role the task was started with, as the project's work rules defined it then.
  final TaskRole role;

  /// The Porelo task names whose forwarded work the task was started to read besides; empty for none.
  final List<String> readLanded;

  final String since;

  final bool atWork;

  final TaskEnded? ended;

  /// Where the run works, as the offer the task was bound to handed it to Start. Absent for a new task's own gate push,
  /// which Start takes as the default. A pull request is an address from outside, to be shown as plain text and never
  /// opened by itself.
  final RunPlace? place;

  /// How many held items that wait for the owner account Porelo's newest record of this task gives, as that record was
  /// read since the planner started. Absent when it is unknown: no record of the task was read, or Porelo's record
  /// gives no count because the task's hold journal cannot be read or the record predates the count. Absent is shown as
  /// unknown, never as 0; the number is shown as served and nothing is judged from it.
  final int? held;

  /// Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner
  /// keeps no rule of its own. Absent, it reads as true.
  final bool? weaker;

  /// The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too.
  /// Absent, it is not known.
  final String? runtime;

  /// The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks
  /// none; absent, nothing is known, which is never read as lacking none.
  final List<String>? lacks;

  Map<String, Object?> toJson() => {
    'task': task,
    'containerId': containerId,
    'machine': machine,
    'repository': repository,
    'issues': issues,
    'state': state,
    'done': done,
    'mode': mode,
    'agent': agent,
    'model': model,
    'effort': effort,
    'role': role.toJson(),
    'readLanded': readLanded,
    'since': since,
    'atWork': atWork,
    'ended': ended?.toJson(),
    'place': ?place?.toJson(),
    'held': ?held,
    'weaker': ?weaker,
    'runtime': ?runtime,
    'lacks': ?lacks,
  };

  @override
  String toString() =>
      'PlanWorkTask(task, containerId, machine, repository, issues, state, done, mode, agent, model, effort, role, readLanded, since, atWork, ended, place, held, weaker, runtime, lacks)';
}

final class PlanWorker {
  const PlanWorker({
    required this.name,
    required this.role,
    required this.agent,
    required this.model,
    required this.brief,
    this.effort,
    this.chosenBy,
    this.offered,
  });

  factory PlanWorker.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanWorker(
      name: members.required('name', Members.text),
      role: members.required('role', TaskRole.fromJson),
      agent: members.required('agent', Members.text),
      model: members.required('model', Members.text),
      brief: members.required('brief', Members.text),
      effort: members.optional('effort', Members.text),
      chosenBy: members.optional('chosenBy', Members.text),
      offered: members.optional('offered', Members.listOf(PlanOffer.fromJson)),
    );
  }

  final String name;

  /// The role the work rule offers this task, as the project's work rules define it: one that pushes work for work that
  /// builds; one that reports findings for a reading started by hand, which starts one task per issue reading the
  /// issue's last landed build. The planner's words: of a role sent back only the name is read, and it must be the
  /// offered one.
  final TaskRole role;

  final String agent;

  final String model;

  /// The rule's order, expanded after the operator's final choices.
  final String brief;

  /// The effort chosen: the rule's for the issues' risk as proposed, or the person's as sent back; left out for none,
  /// and null is read as left out. An open name, not an enum, since its values are Porelo's per agent.
  final String? effort;

  /// Where the rule's choice of agent, model and effort came from, for example "Reading, risk harm"; the planner's
  /// words, which it never takes back from a caller. Empty when not known.
  final String? chosenBy;

  /// Every agent the rule offers this task, each with the model it offers, in the rule's order, the proposed agent
  /// first, so a window can preselect the first one ready on the machine the task goes to. The planner's words, which
  /// it never takes back from a caller; absent where it names none, as in a run's record or from an older planner.
  final List<PlanOffer>? offered;

  Map<String, Object?> toJson() => {
    'name': name,
    'role': role.toJson(),
    'agent': agent,
    'model': model,
    'brief': brief,
    'effort': ?effort,
    'chosenBy': ?chosenBy,
    if (offered case final v1?) 'offered': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'PlanWorker(name, role, agent, model, brief, effort, chosenBy, offered)';
}

/// The parameters of Start the planner orders; no other name is allowed.
final class PlanningStartParameters {
  const PlanningStartParameters({required this.ISSUE, required this.PHASE});

  factory PlanningStartParameters.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanningStartParameters(
      ISSUE: members.required('ISSUE', Members.listOf(Members.text)),
      PHASE: members.required('PHASE', Members.listOf(Members.text)),
    );
  }

  /// Every issue the task owns, in the order of the task's issues, each once.
  final List<String> ISSUE;

  /// The name of the stage's phase the task works, as one value.
  final List<String> PHASE;

  Map<String, Object?> toJson() => {'ISSUE': ISSUE, 'PHASE': PHASE};

  @override
  String toString() => 'PlanningStartParameters(ISSUE, PHASE)';
}

/// One task for Porelo's Start. The members `readOnly`, `allRepositories`, `noGate`, `place`, `rights`, `readLanded`
/// and `projectServices` are named as Start takes them and are handed to it as given: the window derives none of them
/// and adds none. The order has no other member for Start's parts but Start's `toolGrants`, which the planner hands on
/// by itself, from the role's tools in the work rules, for the person's assistant as startAssistant says, or as an
/// empty list, and names here nowhere; and none for `credentials`, `clearance` or `upstream`, which the planner never
/// hands on. No member names the kind of the workspace: `readOnly` is one repository read only, `allRepositories`,
/// which stands without `readOnly`, is every repository of the project read only, `noGate` is no workspace, a `place`
/// at another task's push or pull request is that task's work, and anything else is the task's own work. repository and
/// role are present for work and absent for the person's assistant; repositoryKey goes with repository and is also
/// absent where project.yml names no such repository; result is present only for a task whose role hands back a result,
/// and given only for it.
final class PlanningStartTask {
  const PlanningStartTask({
    required this.offer,
    this.repository,
    this.repositoryKey,
    required this.issues,
    required this.kind,
    this.role,
    this.task,
    this.ownTask,
    this.opensTerminal,
    required this.agent,
    required this.model,
    this.effort,
    this.chosenBy,
    required this.mode,
    required this.prompt,
    this.result,
    this.given,
    required this.screenGiven,
    this.readOnly,
    this.allRepositories,
    this.noGate,
    required this.rights,
    required this.readLanded,
    required this.projectServices,
    this.parameters,
    this.place,
  });

  factory PlanningStartTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlanningStartTask(
      offer: members.required('offer', Members.text),
      repository: members.optional('repository', Members.text),
      repositoryKey: members.optional('repositoryKey', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      kind: members.required('kind', Members.text),
      role: members.optional('role', TaskRole.fromJson),
      task: members.optional('task', Members.text),
      ownTask: members.optional('ownTask', Members.flag),
      opensTerminal: members.optional('opensTerminal', Members.flag),
      agent: members.required('agent', Members.text),
      model: members.required('model', Members.text),
      effort: members.optional('effort', Members.text),
      chosenBy: members.optional('chosenBy', Members.text),
      mode: members.required('mode', Members.text),
      prompt: members.required('prompt', Members.text),
      result: members.optional('result', Members.text),
      given: members.optional('given', Members.listOf(GivenFile.fromJson)),
      screenGiven: members.required('screenGiven', Members.flag),
      readOnly: members.optional('readOnly', Members.flag),
      allRepositories: members.optional('allRepositories', Members.flag),
      noGate: members.optional('noGate', Members.flag),
      rights: members.required('rights', Members.listOf(Members.text)),
      readLanded: members.required('readLanded', Members.listOf(Members.text)),
      projectServices: members.required('projectServices', Members.flag),
      parameters: members.optional('parameters', PlanningStartParameters.fromJson),
      place: members.optional('place', RunPlace.fromJson),
    );
  }

  final String offer;

  /// The repository's name at the forge, as the board and its issues name it.
  final String? repository;

  /// The key project.yml gives `repository`, the project's name for the project's own: the name Porelo knows it by, for
  /// everything the window asks Porelo about this start. Present whenever `repository` is, except where project.yml
  /// names no such repository; the window then asks Porelo nothing about this start and never takes `repository` in its
  /// place.
  final String? repositoryKey;

  final List<String> issues;

  /// work for a task a work rule offers, which names its role; assistant for the person's assistant, which names none.
  ///
  /// One of [PlanningStartTaskKind], or a word this code does not know.
  final String kind;

  /// The role bound to the offer, as the project's work rules define it, for the person to read; Start is handed no
  /// role. Present for work, absent for the person's assistant.
  final TaskRole? role;

  /// The name of the existing Porelo task Start is to run again, handed to Start as its task as given: present exactly
  /// for an author sent back to its own work, at its task's gate push or at its task's own pull request, and absent for
  /// every new task. Never present where the place is another task's work.
  final String? task;

  /// Present only as true: Start is asked under a task name of the window's own choosing, one no task of the project
  /// holds, never the repository's own task. Set for a task that reads another task's work and for the building work of
  /// an issue the run's Start held back; absent for every other. Never present together with `task`.
  final bool? ownTask;

  /// Present only as true, on at most one task of an answer: the first task with mode AGENT whose role pushes work, or
  /// the person's assistant. The window opens its terminal on that task; when none qualifies, none is marked.
  final bool? opensTerminal;

  final String agent;

  final String model;

  /// The effort Start is handed: the one the person's order sent back for a task started by hand, the rule's for the
  /// issues' risk for one that starts by itself; absent for none.
  final String? effort;

  /// Where the rule's choice of agent, model and effort came from; absent when not known.
  final String? chosenBy;

  final String mode;

  /// The complete starting prompt, at most 65536 UTF-8 bytes.
  final String prompt;

  /// The plain name of the file the task hands back, without a directory: readiness.json for a readiness check, the one
  /// stage that hands back its result; a story's analysis and estimate are analyses.
  final String? result;

  /// The files the task is given to read, read only, in the order of its issues: each issue's text as the store holds
  /// it now, newer than any copy in the task's checkout. Absent or empty for work that pushes. At most 16 files, each
  /// text at most 65536 UTF-8 bytes, all together at most 1048576.
  final List<GivenFile>? given;

  /// Start's `screenGiven`, always named and never left to Porelo's default: whether the message filter screens each
  /// file of `given` before the task is made. The planner always sets it, with files or without, so a file the filter
  /// withholds stops the start.
  final bool screenGiven;

  /// Start's `readOnly`, present only as true, for a task that only reads one repository; never beside
  /// `allRepositories`, which Start refuses.
  final bool? readOnly;

  /// Start's `allRepositories`, present only as true and without `readOnly`, for a task that reads every repository of
  /// the project.
  final bool? allRepositories;

  /// Start's `noGate`, present only as true, for a task without a workspace.
  final bool? noGate;

  /// Start's `rights`, always named and never left to Porelo's default: the actions and judgments of the task's role in
  /// one list. An empty list is a task holding no right.
  ///
  /// One of [RightName], or a word this code does not know.
  final List<String> rights;

  /// Start's `readLanded`, always named: the Porelo task names whose forwarded work the task also reads, so Porelo's
  /// gate gives it their branches read only; empty for none.
  final List<String> readLanded;

  /// Start's `projectServices`, always named: whether the task has the project's services; always false for a task at
  /// another task's work.
  final bool projectServices;

  /// The values Start is handed for the parameters its project file declares, each name with a list of values, a
  /// one-value parameter a list of one; present only on a planned stage's task of a project a tracker keeps, never on
  /// that of the person's assistant, and absent, never null, otherwise.
  final PlanningStartParameters? parameters;

  /// Where the run works, handed to Start as its `place` unchanged; absent only for a new task's own gate push, which
  /// Start takes as the default. A task at another task's work always names its place, the one push or pull request it
  /// reads, which alone tells Start whose work it is. The gate push of a task sent back to its own work is that task's
  /// own, and the order's `task` names it.
  final RunPlace? place;

  Map<String, Object?> toJson() => {
    'offer': offer,
    'repository': ?repository,
    'repositoryKey': ?repositoryKey,
    'issues': issues,
    'kind': kind,
    'role': ?role?.toJson(),
    'task': ?task,
    'ownTask': ?ownTask,
    'opensTerminal': ?opensTerminal,
    'agent': agent,
    'model': model,
    'effort': ?effort,
    'chosenBy': ?chosenBy,
    'mode': mode,
    'prompt': prompt,
    'result': ?result,
    if (given case final v1?) 'given': [for (final e2 in v1) e2.toJson()],
    'screenGiven': screenGiven,
    'readOnly': ?readOnly,
    'allRepositories': ?allRepositories,
    'noGate': ?noGate,
    'rights': rights,
    'readLanded': readLanded,
    'projectServices': projectServices,
    'parameters': ?parameters?.toJson(),
    'place': ?place?.toJson(),
  };

  @override
  String toString() =>
      'PlanningStartTask(offer, repository, repositoryKey, issues, kind, role, task, ownTask, opensTerminal, agent, model, effort, chosenBy, mode, prompt, result, given, screenGiven, readOnly, allRepositories, noGate, rights, readLanded, projectServices, parameters, place)';
}

/// The known words; a later version may add one.
abstract final class PlanningStartTaskKind {
  static const work = 'work';
  static const assistant = 'assistant';

  static const values = [work, assistant];
}

/// Every plan of every project, as listPlans answers it.
final class PlansList {
  const PlansList({required this.plans});

  factory PlansList.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PlansList(plans: members.required('plans', Members.listOf(PlanSummary.fromJson)));
  }

  /// The plans, by project name, then in the order they started or were drafted.
  final List<PlanSummary> plans;

  Map<String, Object?> toJson() => {
    'plans': [for (final e1 in plans) e1.toJson()],
  };

  @override
  String toString() => 'PlansList(plans)';
}

/// The known words; a later version may add one.
abstract final class Priority {
  static const highest = 'Highest';
  static const high = 'High';
  static const medium = 'Medium';
  static const low = 'Low';
  static const lowest = 'Lowest';

  static const values = [highest, high, medium, low, lowest];
}

/// A story's new priority, with the versions seen; its target is the story. No other member is taken.
final class PriorityRequest {
  const PriorityRequest({this.requestKey, required this.priority, required this.seen});

  factory PriorityRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PriorityRequest(
      requestKey: members.optional('requestKey', Members.text),
      priority: members.required('priority', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  /// One of [Priority], or a word this code does not know.
  final String priority;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'priority': priority, 'seen': seen};

  @override
  String toString() => 'PriorityRequest(requestKey, priority, seen)';
}

/// The board's revision after the save and the new versions of what it changed: the story.
final class PrioritySaved {
  const PrioritySaved({required this.revision, required this.versions});

  factory PrioritySaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return PrioritySaved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String revision;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions};

  @override
  String toString() => 'PrioritySaved(revision, versions)';
}

/// What every refusal has; the last part of its type is the refusal's name. A refusal of the board is a TrackerProblem,
/// one of the plans and runs a PlanProblem.
final class Problem {
  const Problem({required this.type, required this.title, required this.status, required this.detail});

  factory Problem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Problem(
      type: members.required('type', Members.text),
      title: members.required('title', Members.text),
      status: members.required('status', Members.whole),
      detail: members.required('detail', Members.text),
    );
  }

  final String type;

  final String title;

  final int status;

  /// The planner's words for the refusal, never a credential or a local path.
  final String detail;

  Map<String, Object?> toJson() => {'type': type, 'title': title, 'status': status, 'detail': detail};

  @override
  String toString() => 'Problem(type, title, status, detail)';
}

/// One project of Porelo's list and where the planner stands to it.
final class ProjectRow {
  const ProjectRow({required this.name, required this.state, this.needsYou, this.atWork, this.host, this.analyses});

  factory ProjectRow.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectRow(
      name: members.required('name', Members.text),
      state: members.required('state', Members.text),
      needsYou: members.optional('needsYou', Members.whole),
      atWork: members.optional('atWork', Members.whole),
      host: members.optional('host', Members.text),
      analyses: members.optional('analyses', Members.listOf(OpenAnalysis.fromJson)),
    );
  }

  /// The project's name.
  final String name;

  /// open, opening, unreadable and vaultLocked are those of a project planned here; elsewhere, one another host
  /// carries; unknown, one whose host Porelo has not said yet; noRepository, one Porelo lists without a repository,
  /// which is not planned since it needs one.
  ///
  /// One of [ProjectRowState], or a word this code does not know.
  final String state;

  /// How many items ask the person: the issues a run of the planner raised for the person, from its work record, each
  /// open analysis that asks, once however many stories it has, each running plan that reached its usage bound, plus
  /// the lines of the project's held saves as listHeldSaves answers them, from its outbox, with no board read; only for
  /// an open project, and absent while either cannot be read. An issue a person took over by hand since counts until
  /// the project's board is read.
  final int? needsYou;

  /// How many runs of the planner are at work in the project, from its work record, with no board read; only for an
  /// open project.
  final int? atWork;

  /// The name Porelo's list gives the host that carries the project; only for elsewhere.
  final String? host;

  /// Each open analysis of the project, from its making until it is accepted or ended, the oldest first, answered with
  /// no board read; only for an open project, empty where it has none, and absent while they cannot be read.
  final List<OpenAnalysis>? analyses;

  Map<String, Object?> toJson() => {
    'name': name,
    'state': state,
    'needsYou': ?needsYou,
    'atWork': ?atWork,
    'host': ?host,
    if (analyses case final v1?) 'analyses': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() => 'ProjectRow(name, state, needsYou, atWork, host, analyses)';
}

/// The known words; a later version may add one.
abstract final class ProjectRowState {
  static const open = 'open';
  static const opening = 'opening';
  static const unreadable = 'unreadable';
  static const vaultLocked = 'vaultLocked';
  static const elsewhere = 'elsewhere';
  static const unknown = 'unknown';
  static const noRepository = 'noRepository';

  static const values = [open, opening, unreadable, vaultLocked, elsewhere, unknown, noRepository];
}

/// One item that asks the person: an issue, with `issue`, `story` and `reason`, or an analysis, with `analysis` alone.
/// Exactly one of the two stands, and `since` always.
final class ProjectWorkNeed {
  const ProjectWorkNeed({this.issue, this.story, this.reason, this.analysis, required this.since});

  factory ProjectWorkNeed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectWorkNeed(
      issue: members.optional('issue', Members.text),
      story: members.optional('story', Members.text),
      reason: members.optional('reason', Members.text),
      analysis: members.optional('analysis', AnalysisNeed.fromJson),
      since: members.required('since', Members.text),
    );
  }

  /// The issue that asks; absent for an analysis.
  final String? issue;

  /// The issue's story, present exactly with `issue`.
  final String? story;

  /// The reason the board gives the issue, the values of an issue's `attention`; present exactly with `issue`.
  ///
  /// One of [ProjectWorkNeedReason], or a word this code does not know.
  final String? reason;

  /// The analysis that asks; absent for an issue.
  final AnalysisNeed? analysis;

  /// For an issue when the last task that worked it ended, else when its run started; for an analysis when it came to
  /// the standing it asks with.
  final String since;

  Map<String, Object?> toJson() => {
    'issue': ?issue,
    'story': ?story,
    'reason': ?reason,
    'analysis': ?analysis?.toJson(),
    'since': since,
  };

  @override
  String toString() => 'ProjectWorkNeed(issue, story, reason, analysis, since)';
}

/// The known words; a later version may add one.
abstract final class ProjectWorkNeedReason {
  static const blockingFindings = 'BLOCKING_FINDINGS';
  static const roundLimit = 'ROUND_LIMIT';
  static const unpushed = 'UNPUSHED';
  static const nothingPushed = 'NOTHING_PUSHED';
  static const failed = 'FAILED';
  static const blocked = 'BLOCKED';
  static const stopped = 'STOPPED';
  static const invalidFindings = 'INVALID_FINDINGS';
  static const saveRefused = 'SAVE_REFUSED';
  static const nextStepUnavailable = 'NEXT_STEP_UNAVAILABLE';
  static const placeChanged = 'PLACE_CHANGED';
  static const rejectedWithoutPoints = 'REJECTED_WITHOUT_POINTS';
  static const reviewRoundsUsed = 'REVIEW_ROUNDS_USED';
  static const placeUnreadable = 'PLACE_UNREADABLE';
  static const startRefused = 'START_REFUSED';
  static const stopHeld = 'STOP_HELD';
  static const noCertifiedKey = 'NO_CERTIFIED_KEY';
  static const notReleased = 'NOT_RELEASED';
  static const resultWaits = 'RESULT_WAITS';
  static const placeClosed = 'PLACE_CLOSED';
  static const mergedOtherHead = 'MERGED_OTHER_HEAD';
  static const stoppedOnReport = 'STOPPED_ON_REPORT';

  static const values = [
    blockingFindings,
    roundLimit,
    unpushed,
    nothingPushed,
    failed,
    blocked,
    stopped,
    invalidFindings,
    saveRefused,
    nextStepUnavailable,
    placeChanged,
    rejectedWithoutPoints,
    reviewRoundsUsed,
    placeUnreadable,
    startRefused,
    stopHeld,
    noCertifiedKey,
    notReleased,
    resultWaits,
    placeClosed,
    mergedOtherHead,
    stoppedOnReport,
  ];
}

final class ProjectWorkReply {
  const ProjectWorkReply({
    required this.runs,
    required this.needsYou,
    this.planHeld,
    this.placedAt,
    this.stories,
    this.issues,
    this.plan,
    this.planStocks,
    this.plansOverBound,
    this.installation,
  });

  factory ProjectWorkReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectWorkReply(
      runs: members.required('runs', Members.listOf(ProjectWorkRun.fromJson)),
      needsYou: members.required('needsYou', Members.listOf(ProjectWorkNeed.fromJson)),
      planHeld: members.optional('planHeld', Members.listOf(PlanHeldReason.fromJson)),
      placedAt: members.optional('placedAt', Members.text),
      stories: members.optional('stories', Members.listOf(StoryWork.fromJson)),
      issues: members.optional('issues', Members.listOf(IssueWork.fromJson)),
      plan: members.optional('plan', Members.text),
      planStocks: members.optional('planStocks', Members.listOf(PlanStock.fromJson)),
      plansOverBound: members.optional('plansOverBound', Members.listOf(PlanOverBound.fromJson)),
      installation: members.optional('installation', Installation.fromJson),
    );
  }

  /// Each run with a task at work, an issue asking the person, an issue that waits for its story's analysis or an
  /// unattended offer waiting for a key, by story.
  final List<ProjectWorkRun> runs;

  /// Each open item that asks the person, an issue or an analysis: the issues by story and issue, then the analyses,
  /// the oldest first, one item for each, also over several stories. An issue that waits for its story's analysis is no
  /// item. An issue of a running plan's run that waits for a key, as no released task is left or its repository is not
  /// released, is no item here: its plan's stock in `planStocks` says `needsYou` for all of them, one item for the
  /// plan.
  final List<ProjectWorkNeed> needsYou;

  /// Each reason why the project's plan starts nothing now, or keeps some of its starts back as PlanHeldReason says,
  /// the board's held line; absent or empty where none stands.
  final List<PlanHeldReason>? planHeld;

  /// When the plan's placements were read; where VAULT_LOCKED stands they rest on this earlier read.
  final String? placedAt;

  /// Each story with a recorded run, by story; one left out has none. Absent while the planner holds no board to read
  /// them against, which is not known yet.
  final List<StoryWork>? stories;

  /// Each issue with work, by issue; one left out has none, as `IssueWork` says. Absent while the planner holds no
  /// board to read them against, which is not known yet.
  final List<IssueWork>? issues;

  /// The id of the project's newest running plan, as getProjectPlans lists it; absent while no plan runs.
  final String? plan;

  /// The one stock of certified keys of each running plan that has a recorded run, by the plan's id; absent where no
  /// such plan runs.
  final List<PlanStock>? planStocks;

  /// Each running plan that starts nothing more, or nothing more of a model, as a usage bound of its own is reached:
  /// one item a plan that asks the person, beside `needsYou`, by the plan's id. Its tasks at work go on, and so do the
  /// project's other plans. It leaves once the person raises the bound with setPlanInputs or ends the plan, or once a
  /// sum that was not known is known and below the bound. Absent where no plan reached one.
  final List<PlanOverBound>? plansOverBound;

  /// This computer's installation, which decides whether the planner makes plans; a window that reads none takes plans
  /// as available.
  final Installation? installation;

  Map<String, Object?> toJson() => {
    'runs': [for (final e1 in runs) e1.toJson()],
    'needsYou': [for (final e1 in needsYou) e1.toJson()],
    if (planHeld case final v1?) 'planHeld': [for (final e2 in v1) e2.toJson()],
    'placedAt': ?placedAt,
    if (stories case final v1?) 'stories': [for (final e2 in v1) e2.toJson()],
    if (issues case final v1?) 'issues': [for (final e2 in v1) e2.toJson()],
    'plan': ?plan,
    if (planStocks case final v1?) 'planStocks': [for (final e2 in v1) e2.toJson()],
    if (plansOverBound case final v1?) 'plansOverBound': [for (final e2 in v1) e2.toJson()],
    'installation': ?installation?.toJson(),
  };

  @override
  String toString() =>
      'ProjectWorkReply(runs, needsYou, planHeld, placedAt, stories, issues, plan, planStocks, plansOverBound, installation)';
}

final class ProjectWorkRun {
  const ProjectWorkRun({
    required this.story,
    required this.run,
    this.plan,
    required this.since,
    required this.tasks,
    required this.keysWanted,
    this.keysLeft,
    this.releaseRepositories,
    this.wholeProject,
    this.issue,
    this.lastReleaseEnd,
    this.held,
  });

  factory ProjectWorkRun.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectWorkRun(
      story: members.required('story', Members.text),
      run: members.required('run', Members.text),
      plan: members.optional('plan', Members.text),
      since: members.required('since', Members.text),
      tasks: members.required('tasks', Members.listOf(ProjectWorkTask.fromJson)),
      keysWanted: members.required('keysWanted', Members.whole),
      keysLeft: members.optional('keysLeft', Members.whole),
      releaseRepositories: members.optional('releaseRepositories', Members.listOf(ReleaseRepository.fromJson)),
      wholeProject: members.optional('wholeProject', Members.flag),
      issue: members.optional('issue', Members.text),
      lastReleaseEnd: members.optional('lastReleaseEnd', Members.text),
      held: members.optional('held', Members.listOf(HeldGroup.fromJson)),
    );
  }

  final String story;

  /// The planner's id of the ordered run, as `getStoryWork` answers it; the stock of the run's certified keys has the
  /// purpose `planner/<run>`, unless the run names a `plan`.
  final String run;

  /// The id of the running plan whose stock the run draws its keys from, one of `planStocks`; absent for a run with a
  /// stock of its own, as a start from the board makes, and once the plan ended.
  final String? plan;

  /// When the run started.
  final String since;

  final List<ProjectWorkTask> tasks;

  /// How many of the run's offers the planner starts from its stock, without a press, are not started yet, so how many
  /// certified keys the stock is to hold: unattended offers by a role that starts no one, not refused by Porelo; in a
  /// run that names a `plan`, also one for each issue it holds back until a blocker or a wait is done; 0 for a stopped
  /// or halted run.
  final int keysWanted;

  /// The certified keys left in the run's stock; absent where Porelo did not say, which is never none, for a stopped or
  /// halted run, whose stock is ended, and for a run that names a `plan`, whose keys `planStocks` counts.
  final int? keysLeft;

  /// What the release of the run's stock has to name, in the order of the names: each repository of an offer that waits
  /// or of an open issue an agent works in the run's story, those held back included, once, so an issue added to the
  /// story in a new repository stands here before any task of it is offered; `wanted` adds up to `keysWanted`, a task
  /// that reads every repository and names none counted in the project's own. Absent for a run that names a `plan`,
  /// whose stock `planStocks` holds, and while it is not known yet, as without a board or where a task's repository
  /// cannot be told.
  final List<ReleaseRepository>? releaseRepositories;

  /// Whether a task that waits for a key of the run's stock reads every repository of the project; present with
  /// `releaseRepositories`.
  final bool? wholeProject;

  /// The one issue the run's work is for: the one its Start named, where it named exactly one and the run holds back no
  /// other issue; absent for the work of a story.
  final String? issue;

  /// The latest end of a release the planner saw in the run's stock, whenever a pass read the stock, also while the
  /// run's plan is held or its work waits; kept with the run so it holds after a restart: a run that waits for a key
  /// with an end here had a release whose keys were used or expired; for one without, the planner saw none, which may
  /// still have expired unseen. Absent while the planner saw no release for the run.
  final String? lastReleaseEnd;

  /// Each group of the run the plan holds back now, with its reason; absent or empty where none waits.
  final List<HeldGroup>? held;

  Map<String, Object?> toJson() => {
    'story': story,
    'run': run,
    'plan': ?plan,
    'since': since,
    'tasks': [for (final e1 in tasks) e1.toJson()],
    'keysWanted': keysWanted,
    'keysLeft': ?keysLeft,
    if (releaseRepositories case final v1?) 'releaseRepositories': [for (final e2 in v1) e2.toJson()],
    'wholeProject': ?wholeProject,
    'issue': ?issue,
    'lastReleaseEnd': ?lastReleaseEnd,
    if (held case final v1?) 'held': [for (final e2 in v1) e2.toJson()],
  };

  @override
  String toString() =>
      'ProjectWorkRun(story, run, plan, since, tasks, keysWanted, keysLeft, releaseRepositories, wholeProject, issue, lastReleaseEnd, held)';
}

final class ProjectWorkTask {
  const ProjectWorkTask({
    required this.key,
    required this.task,
    required this.issues,
    required this.role,
    required this.state,
    required this.since,
    required this.atWork,
    this.lastReport,
    this.place,
    this.threads,
    this.weaker,
    this.runtime,
    this.lacks,
  });

  factory ProjectWorkTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProjectWorkTask(
      key: members.required('key', Members.text),
      task: members.required('task', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      role: members.required('role', Members.text),
      state: members.required('state', Members.text),
      since: members.required('since', Members.text),
      atWork: members.required('atWork', Members.flag),
      lastReport: members.optional('lastReport', Members.text),
      place: members.optional('place', RunPlace.fromJson),
      threads: members.optional('threads', Members.whole),
      weaker: members.optional('weaker', Members.flag),
      runtime: members.optional('runtime', Members.text),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
    );
  }

  /// The key the task's offer was started by, which Porelo records as the caller's key.
  final String key;

  final String task;

  final List<String> issues;

  /// The name of the role the task was started with.
  final String role;

  /// The working state the task works its issues in.
  final String state;

  /// When the task started.
  final String since;

  /// False for a task that ended and is named because an item of `needsYou` names one of its issues.
  final bool atWork;

  /// When the task's end was reported. Absent while it works, since the record keeps no time for a report before the
  /// end.
  final String? lastReport;

  /// Where the task works, as PlanWorkTask gives it; absent for a new task's own gate push.
  final RunPlace? place;

  /// How many held items that wait for the owner account Porelo's newest record of the task gives, as PlanWorkTask's
  /// `held` does; absent when it is unknown, never 0.
  final int? threads;

  /// Whether the task runs or ran with less protection than Porelo's own, as Porelo's record of it says. The planner
  /// keeps no rule of its own. Absent, it reads as true.
  final bool? weaker;

  /// The runtime the task's container runs or ran under, in the word of Porelo's record, one not known here too.
  /// Absent, it is not known.
  final String? runtime;

  /// The protections the task does not have, in the words of Porelo's record, those not known here too. Empty, it lacks
  /// none; absent, nothing is known, which is never read as lacking none.
  final List<String>? lacks;

  Map<String, Object?> toJson() => {
    'key': key,
    'task': task,
    'issues': issues,
    'role': role,
    'state': state,
    'since': since,
    'atWork': atWork,
    'lastReport': ?lastReport,
    'place': ?place?.toJson(),
    'threads': ?threads,
    'weaker': ?weaker,
    'runtime': ?runtime,
    'lacks': ?lacks,
  };

  @override
  String toString() =>
      'ProjectWorkTask(key, task, issues, role, state, since, atWork, lastReport, place, threads, weaker, runtime, lacks)';
}

/// The analysis a Start would make, with the work rules' values, which hold unless the order's `analysis` chooses
/// others. Computing it makes nothing.
final class ProposedAnalysis {
  const ProposedAnalysis({required this.agents, required this.hours, required this.tokensPerIssue});

  factory ProposedAnalysis.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposedAnalysis(
      agents: members.required('agents', Members.listOf(ProposedAnalysisAgent.fromJson)),
      hours: members.required('hours', Members.whole),
      tokensPerIssue: members.required('tokensPerIssue', Members.whole),
    );
  }

  /// Each agent, the lanes before the whole-set reviewers, each name once.
  final List<ProposedAnalysisAgent> agents;

  /// How many hours the analysis runs at most, from the start of its agents.
  final int hours;

  /// Its usage bound in tokens for each issue of its stories, cache reads included.
  final int tokensPerIssue;

  Map<String, Object?> toJson() => {
    'agents': [for (final e1 in agents) e1.toJson()],
    'hours': hours,
    'tokensPerIssue': tokensPerIssue,
  };

  @override
  String toString() => 'ProposedAnalysis(agents, hours, tokensPerIssue)';
}

/// One agent of an analysis a Start would make.
final class ProposedAnalysisAgent {
  const ProposedAnalysisAgent({
    required this.name,
    required this.kind,
    required this.repositories,
    required this.wholeProject,
    required this.agent,
    required this.model,
    this.effort,
    required this.offered,
  });

  factory ProposedAnalysisAgent.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ProposedAnalysisAgent(
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      repositories: members.required('repositories', Members.listOf(Members.text)),
      wholeProject: members.required('wholeProject', Members.flag),
      agent: members.required('agent', Members.text),
      model: members.required('model', Members.text),
      effort: members.optional('effort', Members.text),
      offered: members.required('offered', Members.listOf(PlanOffer.fromJson)),
    );
  }

  /// Its name in the analysis, as AnalysisAgent has it once made; the order names it by this.
  final String name;

  /// LANE, the agent of the repositories one owner works; REVIEWER, a whole-set reviewer.
  ///
  /// One of [ProposedAnalysisAgentKind], or a word this code does not know.
  final String kind;

  final List<String> repositories;

  /// Whether its task reads all repositories of the project, read only.
  final bool wholeProject;

  /// The agent program proposed, by the name Porelo lists it.
  final String agent;

  final String model;

  /// The effort proposed; absent for none. An open name, since its values are Porelo's per agent.
  final String? effort;

  /// Every agent program the rule offers it, each with the model it offers, in the rule's order, the proposed one
  /// first.
  final List<PlanOffer> offered;

  Map<String, Object?> toJson() => {
    'name': name,
    'kind': kind,
    'repositories': repositories,
    'wholeProject': wholeProject,
    'agent': agent,
    'model': model,
    'effort': ?effort,
    'offered': [for (final e1 in offered) e1.toJson()],
  };

  @override
  String toString() => 'ProposedAnalysisAgent(name, kind, repositories, wholeProject, agent, model, effort, offered)';
}

/// The known words; a later version may add one.
abstract final class ProposedAnalysisAgentKind {
  static const lane = 'LANE';
  static const reviewer = 'REVIEWER';

  static const values = [lane, reviewer];
}

/// One page of an answer of the planner's language.
final class QueryAnswer {
  const QueryAnswer({
    required this.revision,
    required this.view,
    required this.columns,
    required this.rows,
    required this.total,
    required this.next,
  });

  factory QueryAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return QueryAnswer(
      revision: members.required('revision', Members.text),
      view: members.required('view', Members.text),
      columns: members.required('columns', Members.listOf(QueryColumn.fromJson)),
      rows: members.required('rows', Members.listOf(Members.listOf(Members.any))),
      total: members.required('total', Members.whole),
      next: members.nullable('next', Members.text),
    );
  }

  final String revision;

  final String view;

  final List<QueryColumn> columns;

  /// The rows of this page, each an array of cells in the order of `columns`; a cell is a string, a number, a boolean,
  /// null or an array of strings.
  final List<List<Object?>> rows;

  /// The rows of the whole answer, not of this page.
  final int total;

  /// The next page's cursor, or null when the answer is complete.
  final String? next;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'view': view,
    'columns': [for (final e1 in columns) e1.toJson()],
    'rows': rows,
    'total': total,
    'next': next,
  };

  @override
  String toString() => 'QueryAnswer(revision, view, columns, rows, total, next)';
}

/// One column of an answer.
final class QueryColumn {
  const QueryColumn({required this.name, required this.type, required this.nullable});

  factory QueryColumn.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return QueryColumn(
      name: members.required('name', Members.text),
      type: members.required('type', Members.text),
      nullable: members.required('nullable', Members.flag),
    );
  }

  final String name;

  /// A TIME cell is an ISO-8601 instant, a LIST cell an array of strings.
  ///
  /// One of [QueryColumnType], or a word this code does not know.
  final String type;

  final bool nullable;

  Map<String, Object?> toJson() => {'name': name, 'type': type, 'nullable': nullable};

  @override
  String toString() => 'QueryColumn(name, type, nullable)';
}

/// The known words; a later version may add one.
abstract final class QueryColumnType {
  static const string = 'STRING';
  static const integer = 'INTEGER';
  static const decimal = 'DECIMAL';
  static const boolean = 'BOOLEAN';
  static const time = 'TIME';
  static const list = 'LIST';

  static const values = [string, integer, decimal, boolean, time, list];
}

/// A question of the planner's language and, to follow an answer's pages, the cursor; no other member is taken.
final class QueryRequest {
  const QueryRequest({required this.text, this.after});

  factory QueryRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return QueryRequest(text: members.required('text', Members.text), after: members.optional('after', Members.text));
  }

  /// The question, at most 4000 characters.
  final String text;

  /// The `next` of the preceding page of this same text, left out for the first page. null is read as left out.
  final String? after;

  Map<String, Object?> toJson() => {'text': text, 'after': ?after};

  @override
  String toString() => 'QueryRequest(text, after)';
}

/// An item a batch of moves names, QUEUED in its save, or UNCHANGED when the batch queued none.
final class QueuedItem {
  const QueuedItem({required this.id, required this.state});

  factory QueuedItem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return QueuedItem(id: members.required('id', Members.text), state: members.required('state', Members.text));
  }

  final String id;

  /// One of [QueuedItemState], or a word this code does not know.
  final String state;

  Map<String, Object?> toJson() => {'id': id, 'state': state};

  @override
  String toString() => 'QueuedItem(id, state)';
}

/// The known words; a later version may add one.
abstract final class QueuedItemState {
  static const queued = 'QUEUED';
  static const unchanged = 'UNCHANGED';

  static const values = [queued, unchanged];
}

/// The known words; a later version may add one.
abstract final class ReadingChoice {
  static const reviewAnyway = 'REVIEW_ANYWAY';
  static const oneMoreRound = 'ONE_MORE_ROUND';
  static const rework = 'REWORK';

  static const values = [reviewAnyway, oneMoreRound, rework];
}

final class ReadingReply {
  const ReadingReply({required this.issue, required this.work, required this.revision, required this.tasks});

  factory ReadingReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadingReply(
      issue: members.required('issue', Issue.fromJson),
      work: members.required('work', PlanWork.fromJson),
      revision: members.required('revision', Members.text),
      tasks: members.required('tasks', Members.listOf(PlanningStartTask.fromJson)),
    );
  }

  final Issue issue;

  final PlanWork work;

  final String revision;

  final List<PlanningStartTask> tasks;

  Map<String, Object?> toJson() => {
    'issue': issue.toJson(),
    'work': work.toJson(),
    'revision': revision,
    'tasks': [for (final e1 in tasks) e1.toJson()],
  };

  @override
  String toString() => 'ReadingReply(issue, work, revision, tasks)';
}

final class ReadingRequest {
  const ReadingRequest({
    required this.story,
    required this.round,
    required this.choice,
    required this.comment,
    required this.seen,
    this.mode,
    this.agent,
    this.model,
  });

  factory ReadingRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReadingRequest(
      story: members.required('story', Members.text),
      round: members.required('round', Members.whole),
      choice: members.required('choice', Members.text),
      comment: members.required('comment', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
      mode: members.optional('mode', Members.text),
      agent: members.optional('agent', Members.text),
      model: members.optional('model', Members.text),
    );
  }

  final String story;

  final int round;

  /// One of [ReadingChoice], or a word this code does not know.
  final String choice;

  final String comment;

  final Map<String, String> seen;

  /// The rework's mode, one of the Reworking rule's modes. mode, agent and model come together or not at all; without
  /// them a rework takes the rule's first mode and first model, and another choice refuses them as InvalidSettings.
  final String? mode;

  /// The rework's agent, one of the Reworking rule's agents.
  final String? agent;

  /// The rework's model, the Reworking rule's model for that agent.
  final String? model;

  Map<String, Object?> toJson() => {
    'story': story,
    'round': round,
    'choice': choice,
    'comment': comment,
    'seen': seen,
    'mode': ?mode,
    'agent': ?agent,
    'model': ?model,
  };

  @override
  String toString() => 'ReadingRequest(story, round, choice, comment, seen, mode, agent, model)';
}

/// The revision after a fetch.
final class Refreshed {
  const Refreshed({required this.revision});

  factory Refreshed.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Refreshed(revision: members.nullable('revision', Members.text));
  }

  /// The revision, or null for a tracked project that holds no board yet.
  final String? revision;

  Map<String, Object?> toJson() => {'revision': revision};

  @override
  String toString() => 'Refreshed(revision)';
}

/// One repository a stock's release has to name, so that its tasks may start there: a repository of an offer that waits
/// for a key, or of an open issue an agent works, those held back included, which stands here before its first task is
/// offered. A key without a release fits every repository.
final class ReleaseRepository {
  const ReleaseRepository({required this.repository, required this.wanted, this.left});

  factory ReleaseRepository.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ReleaseRepository(
      repository: members.required('repository', Members.text),
      wanted: members.required('wanted', Members.whole),
      left: members.optional('left', Members.whole),
    );
  }

  final String repository;

  /// The tasks that wait for a key there, counted as `keysWanted` counts them, so one task that works an issue with its
  /// blockers counts once; 0 for a repository whose tasks are not offered yet.
  final int wanted;

  /// The certified keys left in the stock that fit the repository, those without a release among them; absent where
  /// Porelo did not say, as `keysLeft` is, and before a stock exists.
  final int? left;

  Map<String, Object?> toJson() => {'repository': repository, 'wanted': wanted, 'left': ?left};

  @override
  String toString() => 'ReleaseRepository(repository, wanted, left)';
}

/// The known words; a later version may add one.
abstract final class ReportFinding {
  static const stalled = 'STALLED';
  static const roundsExceeded = 'ROUNDS_EXCEEDED';
  static const ruleBroken = 'RULE_BROKEN';

  static const values = [stalled, roundsExceeded, ruleBroken];
}

/// The known words; a later version may add one.
abstract final class ReportFindingWord {
  static const stalled = 'STALLED';
  static const roundsExceeded = 'ROUNDS_EXCEEDED';
  static const ruleBroken = 'RULE_BROKEN';

  static const values = [stalled, roundsExceeded, ruleBroken];
}

/// The known words; a later version may add one.
abstract final class ReportOutcome {
  static const stopped = 'STOPPED';
  static const personAsked = 'PERSON_ASKED';

  static const values = [stopped, personAsked];
}

/// What is wrong in one of the project's repositories itself, rather than in a story or an issue: for TopicLabels, its
/// labels differ from the topic labels every repository of a project carries - documentation, security, tests, build,
/// dependencies, performance, usability, windows and macos, each with its color and description - or it still carries
/// one of the labels the forge gives a new repository, as the tracker's adapter names them. Its own labels, those of
/// neither list, are no part of it. It holds back no item and no work.
final class RepositoryWarning {
  const RepositoryWarning({
    required this.repository,
    required this.kind,
    required this.missing,
    required this.defaults,
    required this.differing,
    required this.correction,
  });

  factory RepositoryWarning.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RepositoryWarning(
      repository: members.required('repository', Members.text),
      kind: members.required('kind', Members.text),
      missing: members.required('missing', Members.listOf(Members.text)),
      defaults: members.required('defaults', Members.listOf(Members.text)),
      differing: members.required('differing', Members.listOf(Members.text)),
      correction: members.nullable('correction', Correction.fromJson),
    );
  }

  final String repository;

  /// An open name of what is wrong; a window shows a kind it does not know with its repository alone. The known kind is
  /// TopicLabels.
  final String kind;

  /// The topic labels the repository lacks, in the topic labels' order.
  final List<String> missing;

  /// The labels the forge gives a new repository that it still carries, less the topic labels, in the order the
  /// tracker's adapter names them; empty where it names none.
  final List<String> defaults;

  /// The topic labels the repository carries with another color or description, in the topic labels' order.
  final List<String> differing;

  /// The change the store offers to set the repository right, a Labels with no choices, or null when it offers none.
  final Correction? correction;

  Map<String, Object?> toJson() => {
    'repository': repository,
    'kind': kind,
    'missing': missing,
    'defaults': defaults,
    'differing': differing,
    'correction': correction?.toJson(),
  };

  @override
  String toString() => 'RepositoryWarning(repository, kind, missing, defaults, differing, correction)';
}

final class ResaveRequest {
  const ResaveRequest({required this.save});

  factory ResaveRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return ResaveRequest(save: members.required('save', Members.text));
  }

  final String save;

  Map<String, Object?> toJson() => {'save': save};

  @override
  String toString() => 'ResaveRequest(save)';
}

/// The known words; a later version may add one.
abstract final class Right {
  static const push = 'push';
  static const reply = 'reply';
  static const openThreads = 'openThreads';
  static const resolveThreads = 'resolveThreads';
  static const start = 'start';
  static const stop = 'stop';
  static const done = 'done';
  static const report = 'report';
  static const reject = 'reject';
  static const decide = 'decide';
  static const plan = 'plan';

  static const values = [push, reply, openThreads, resolveThreads, start, stop, done, report, reject, decide, plan];
}

/// The known words; a later version may add one.
abstract final class RightName {
  static const push = 'push';
  static const reply = 'reply';
  static const openThreads = 'openThreads';
  static const resolveThreads = 'resolveThreads';
  static const start = 'start';
  static const stop = 'stop';
  static const done = 'done';
  static const report = 'report';
  static const reject = 'reject';

  static const values = [push, reply, openThreads, resolveThreads, start, stop, done, report, reject];
}

/// One breach of the stories' rules. IssueInNoStory - an issue that is not closed stands in a state past the workflow's
/// first and in no story, directly or under a parent. StoryPriorityBelowIssue - a story's priority is below the highest
/// priority of its open issues, its sub-issues included; an issue without a priority is not ranked.
/// IssueFinishedOverOpenBlocker - an issue stands in the workflow's first closed state while an issue it waits on, on
/// the board or outside it, is open; an issue closed as not planned waits on nothing. IssueClosedOverOpenSubIssue - an
/// issue is closed while a sub-issue of its own is open. StoryFinishedOverOpenIssue - a story stands in the workflow's
/// first closed state while one of its issues, its sub-issues included, is not closed; a story whose issues are not all
/// known is not judged.
final class RuleBreach {
  const RuleBreach({required this.item, required this.rule, required this.words});

  factory RuleBreach.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RuleBreach(
      item: members.required('item', Members.text),
      rule: members.required('rule', Members.text),
      words: members.required('words', Members.text),
    );
  }

  /// The story's or the issue's id.
  final String item;

  /// One of [RuleBreachRule], or a word this code does not know.
  final String rule;

  /// The breach in the planner's fixed words, naming items only by their ids.
  final String words;

  Map<String, Object?> toJson() => {'item': item, 'rule': rule, 'words': words};

  @override
  String toString() => 'RuleBreach(item, rule, words)';
}

/// The known words; a later version may add one.
abstract final class RuleBreachRule {
  static const issueInNoStory = 'IssueInNoStory';
  static const storyPriorityBelowIssue = 'StoryPriorityBelowIssue';
  static const issueFinishedOverOpenBlocker = 'IssueFinishedOverOpenBlocker';
  static const issueClosedOverOpenSubIssue = 'IssueClosedOverOpenSubIssue';
  static const storyFinishedOverOpenIssue = 'StoryFinishedOverOpenIssue';

  static const values = [
    issueInNoStory,
    storyPriorityBelowIssue,
    issueFinishedOverOpenBlocker,
    issueClosedOverOpenSubIssue,
    storyFinishedOverOpenIssue,
  ];
}

/// A run with tasks at work over a batch of moves, with what its stop ends.
final class RunAtWork {
  const RunAtWork({
    required this.story,
    required this.from,
    required this.to,
    required this.run,
    required this.tasks,
    required this.offers,
  });

  factory RunAtWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RunAtWork(
      story: members.required('story', Members.text),
      from: members.required('from', Members.text),
      to: members.required('to', Members.text),
      run: members.required('run', Members.text),
      tasks: members.required('tasks', Members.listOf(Members.text)),
      offers: members.required('offers', Members.listOf(Members.text)),
    );
  }

  final String story;

  /// The story's state now.
  final String from;

  /// The state the batch moves the story to; empty when it moves only issues of it.
  final String to;

  final String run;

  /// Each task at work, which the stop ends.
  final List<String> tasks;

  /// Each offer not yet started, which the stop withdraws.
  final List<String> offers;

  Map<String, Object?> toJson() => {
    'story': story,
    'from': from,
    'to': to,
    'run': run,
    'tasks': tasks,
    'offers': offers,
  };

  @override
  String toString() => 'RunAtWork(story, from, to, run, tasks, offers)';
}

/// Where a run works. Exactly one member is present.
final class RunPlace {
  const RunPlace({this.gatePush, this.pullRequest, this.ownPullRequest});

  factory RunPlace.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return RunPlace(
      gatePush: members.optional('gatePush', GatePush.fromJson),
      pullRequest: members.optional('pullRequest', Members.text),
      ownPullRequest: members.optional('ownPullRequest', Members.flag),
    );
  }

  final GatePush? gatePush;

  /// A pull request at the forge by its address, such as https://github.com/owner/repo/pull/12, or http at a machine's
  /// own forge: ASCII only, with a host and without user info, query or fragment; Porelo judges at Start which forge
  /// the host names.
  final String? pullRequest;

  /// The task's own pull request, the one its pushes opened; present only as true.
  final bool? ownPullRequest;

  Map<String, Object?> toJson() => {
    'gatePush': ?gatePush?.toJson(),
    'pullRequest': ?pullRequest,
    'ownPullRequest': ?ownPullRequest,
  };

  @override
  String toString() => 'RunPlace(gatePush, pullRequest, ownPullRequest)';
}

/// The known words; a later version may add one.
abstract final class SaveEnding {
  static const saved = 'SAVED';
  static const refused = 'REFUSED';
  static const notSent = 'NOT_SENT';
  static const unknown = 'UNKNOWN';
  static const needless = 'NEEDLESS';
  static const held = 'HELD';

  static const values = [saved, refused, notSent, unknown, needless, held];
}

/// A batch of moves taken into the project's queue: the save's id and every item the batch moves, each once. A batch
/// that changes nothing queues no save: `save` is absent and every item UNCHANGED.
final class SaveQueued {
  const SaveQueued({this.save, required this.items});

  factory SaveQueued.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SaveQueued(
      save: members.optional('save', Members.text),
      items: members.required('items', Members.listOf(QueuedItem.fromJson)),
    );
  }

  /// The queued save, which getSave reads; absent when nothing was queued.
  final String? save;

  final List<QueuedItem> items;

  Map<String, Object?> toJson() => {
    'save': ?save,
    'items': [for (final e1 in items) e1.toJson()],
  };

  @override
  String toString() => 'SaveQueued(save, items)';
}

/// Where a queued save stands: QUEUED while it waits whole, SAVING while it is being written or a part of it is written
/// and the rest waits, SAVED once written whole with the revision it left, and a note when the planner itself ended it,
/// HELD once it was refused or held, with the reason.
final class SaveState {
  const SaveState({
    required this.id,
    required this.state,
    this.ending,
    this.revision,
    this.reason,
    this.note,
    required this.items,
  });

  factory SaveState.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SaveState(
      id: members.required('id', Members.text),
      state: members.required('state', Members.text),
      ending: members.optional('ending', Members.text),
      revision: members.optional('revision', Members.text),
      reason: members.optional('reason', Members.text),
      note: members.optional('note', Members.text),
      items: members.required('items', Members.listOf(Members.text)),
    );
  }

  final String id;

  /// One of [SaveStateState], or a word this code does not know.
  final String state;

  /// How the save ended or why it waits: SAVED or NEEDLESS with the state SAVED; REFUSED, UNKNOWN or HELD with the
  /// state HELD; NOT_SENT while it waits for the tracker. After REFUSED nothing of what was refused was written, and of
  /// an agent's save no person is asked: its caller reads the board, corrects the save and sends what is missing anew
  /// with a new `requestKey`, since the old key answers as the first call did. UNKNOWN may have been written and the
  /// planner looks it up, so it is read again later; HELD waits for a person. Its caller sends neither again. Absent
  /// while it waits for its turn or is written, and for a save stopped on its call of which a write stands, as `items`
  /// then names, or may stand.
  ///
  /// One of [SaveEnding], or a word this code does not know.
  final String? ending;

  /// The revision the save left; present exactly when SAVED.
  final String? revision;

  /// Why the save was refused or is held, in one plain sentence of the planner's fixed words; present exactly when
  /// HELD.
  final String? reason;

  /// Words for the person on how the planner itself ended the save after the tracker did not tell whether its write
  /// stood, or once nothing of it was left to write: found written on the tracker, sent again on its own and written,
  /// or needless, since the board shows it already or a later change replaced it. Also present when SAVED and the
  /// tracker refused to write the state of a story whose issues the save moved or made: the save stands, and the
  /// planner writes that state again with the next save that moves, makes or adds an issue of the story. Present only
  /// when SAVED and in one of these cases; absent otherwise.
  final String? note;

  /// The items the save writes, each once, in the order of its commands, a story whose priority it raised included; of
  /// a save stopped part way on its call, those of which a write stands; of one that ended REFUSED and left the queue,
  /// the same where a part stands, and every item it would have written where none does.
  final List<String> items;

  Map<String, Object?> toJson() => {
    'id': id,
    'state': state,
    'ending': ?ending,
    'revision': ?revision,
    'reason': ?reason,
    'note': ?note,
    'items': items,
  };

  @override
  String toString() => 'SaveState(id, state, ending, revision, reason, note, items)';
}

/// The known words; a later version may add one.
abstract final class SaveStateState {
  static const queued = 'QUEUED';
  static const saving = 'SAVING';
  static const saved = 'SAVED';
  static const held = 'HELD';

  static const values = [queued, saving, saved, held];
}

/// The items whose title or text holds every word searched for.
final class SearchAnswer {
  const SearchAnswer({required this.revision, required this.matches, required this.more, required this.next});

  factory SearchAnswer.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SearchAnswer(
      revision: members.required('revision', Members.text),
      matches: members.required('matches', Members.listOf(SearchMatch.fromJson)),
      more: members.required('more', Members.flag),
      next: members.nullable('next', Members.text),
    );
  }

  final String revision;

  final List<SearchMatch> matches;

  final bool more;

  /// The next page cursor, or null when the selection is complete.
  final String? next;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'matches': [for (final e1 in matches) e1.toJson()],
    'more': more,
    'next': next,
  };

  @override
  String toString() => 'SearchAnswer(revision, matches, more, next)';
}

/// One matching story or issue and where its words were found.
final class SearchMatch {
  const SearchMatch({
    required this.id,
    required this.kind,
    required this.title,
    required this.state,
    required this.found,
  });

  factory SearchMatch.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return SearchMatch(
      id: members.required('id', Members.text),
      kind: members.required('kind', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      found: members.required('found', Members.listOf(Members.text)),
    );
  }

  final String id;

  /// One of [SearchMatchKind], or a word this code does not know.
  final String kind;

  final String title;

  final String state;

  /// Where the words were found, `title`, a part's name or `text` (a text that cannot be split, or words outside every
  /// part), each once.
  final List<String> found;

  Map<String, Object?> toJson() => {'id': id, 'kind': kind, 'title': title, 'state': state, 'found': found};

  @override
  String toString() => 'SearchMatch(id, kind, title, state, found)';
}

/// The known words; a later version may add one.
abstract final class SearchMatchKind {
  static const story = 'STORY';
  static const issue = 'ISSUE';

  static const values = [story, issue];
}

/// The known words; a later version may add one.
abstract final class Size {
  static const xs = 'XS';
  static const s = 'S';
  static const m = 'M';
  static const l = 'L';
  static const xl = 'XL';

  static const values = [xs, s, m, l, xl];
}

/// The result format porelo-stage-result-1, as a readiness check's task wrote it to readiness.json, of at most 1048576
/// bytes, as Porelo's Result hands it: one entry per issue the order named. A story's analysis and estimate are
/// analyses of the analysis module and hand back no such file. READINESS needs ready and takes nothing else for a ready
/// issue, and lacks and why for an issue not ready. No text holds a control or direction character; lengths are in code
/// points. Unknown members are refused, so a later format changes format.
final class StageResultFile {
  const StageResultFile({required this.format, required this.kind, required this.issues});

  factory StageResultFile.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StageResultFile(
      format: members.required('format', Members.text),
      kind: members.required('kind', Members.text),
      issues: members.required('issues', Members.listOf(StageResultIssue.fromJson)),
    );
  }

  /// One of [StageResultFileFormat], or a word this code does not know.
  final String format;

  /// One of [StageResultKind], or a word this code does not know.
  final String kind;

  final List<StageResultIssue> issues;

  Map<String, Object?> toJson() => {
    'format': format,
    'kind': kind,
    'issues': [for (final e1 in issues) e1.toJson()],
  };

  @override
  String toString() => 'StageResultFile(format, kind, issues)';
}

/// The known words; a later version may add one.
abstract final class StageResultFileFormat {
  static const poreloStageResult1 = 'porelo-stage-result-1';

  static const values = [poreloStageResult1];
}

/// One issue's entry of a readiness check; ready is required.
final class StageResultIssue {
  const StageResultIssue({required this.id, this.ready, this.lacks, this.why});

  factory StageResultIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StageResultIssue(
      id: members.required('id', Members.text),
      ready: members.optional('ready', Members.flag),
      lacks: members.optional('lacks', Members.listOf(Members.text)),
      why: members.optional('why', Members.text),
    );
  }

  final String id;

  /// Whether the issue names a plan, a size and its blockers, or that it has none.
  final bool? ready;

  /// What an issue not ready lacks.
  ///
  /// One of [StageResultLack], or a word this code does not know.
  final List<String>? lacks;

  /// One line why the issue is not ready, kept beside it.
  final String? why;

  Map<String, Object?> toJson() => {'id': id, 'ready': ?ready, 'lacks': ?lacks, 'why': ?why};

  @override
  String toString() => 'StageResultIssue(id, ready, lacks, why)';
}

/// The known words; a later version may add one.
abstract final class StageResultKind {
  static const readiness = 'READINESS';

  static const values = [readiness];
}

/// The known words; a later version may add one.
abstract final class StageResultLack {
  static const plan = 'PLAN';
  static const size = 'SIZE';
  static const blockers = 'BLOCKERS';

  static const values = [plan, size, blockers];
}

/// What became of the start of one offer. `key` is the callerKey the planner gave Start, always the offer's id, by
/// which the task is found again in Porelo's task list and records. The task is named by its container and its machine,
/// which together open its terminal.
final class StartedTask {
  const StartedTask({
    required this.offer,
    required this.key,
    required this.state,
    this.container,
    this.machine,
    this.waitsOn,
    this.signInAgent,
    this.functions,
    this.refusal,
  });

  factory StartedTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartedTask(
      offer: members.required('offer', Members.text),
      key: members.required('key', Members.text),
      state: members.required('state', Members.text),
      container: members.optional('container', Members.text),
      machine: members.optional('machine', Members.text),
      waitsOn: members.optional('waitsOn', Members.text),
      signInAgent: members.optional('signInAgent', Members.text),
      functions: members.optional('functions', Members.listOf(Members.text)),
      refusal: members.optional('refusal', TaskRefusal.fromJson),
    );
  }

  final String offer;

  /// The callerKey Start was given; equal to `offer`.
  final String key;

  /// starting: Start was called and has not answered yet. started: Porelo started the task, `container` and `machine`
  /// are present. waiting: Porelo cannot start now and the planner asks again by itself, nothing was made and nothing
  /// is lost; `waitsOn` says for what. refused: Porelo refused, or the planner starts no task of the offer
  /// (NotStartedByPlanner); `refusal` has its name, parameters and words, and the planner does not ask again. A waiting
  /// start that was pressed for, or that of the person's assistant, ends with the planner's restart and is pressed for
  /// again; the planner gives back the keys of such a press when it ends.
  ///
  /// One of [StartedTaskState], or a word this code does not know.
  final String state;

  /// The started task's container name, present with started.
  final String? container;

  /// The machine the task runs on, present with started.
  final String? machine;

  /// Present with waiting. vaultLocked: the Porelo-Vault is locked, so unlock it. startsHeld: the account's unattended
  /// starts are held and the person lifts the hold in Porelo. noCertifiedKey: the stock of keys for the run (or for
  /// this pressed start) is used up, so the person certifies more in Porelo. notReleased: keys are left in that stock,
  /// but the release of none names the task's repository, or the whole project for a task that reads every repository,
  /// so the person releases it in Porelo; the run's or the plan's stock `releaseRepositories` says what the release has
  /// to name. conversationUnreachable: the plan's chat cannot be reached now, which passes by itself; the project's
  /// `planHeld` says why in Porelo's words. functionNotOffered: this machine's Porelo no longer offers a function the
  /// work needs, `functions` names each; nothing was taken, and the planner goes on by itself once they are offered.
  /// memoryShort: Porelo refused the start because too little of the person's memory on the host is free; nothing was
  /// made, the planner asks again by itself, and the project's `planHeld` says why in Porelo's words. Stopping a task
  /// helps. signInNeeded: Porelo answered SignInNeeded, since the agent `signInAgent` names has no sign-in on this
  /// machine for the provider of its model, one for another provider not counting; the person signs it in, nothing was
  /// made, and the planner asks again by itself.
  ///
  /// One of [StartedTaskWaitsOn], or a word this code does not know.
  final String? waitsOn;

  /// Present exactly with signInNeeded: the agent that needs the sign-in, by the name Porelo's Start names it.
  final String? signInAgent;

  /// Present exactly with functionNotOffered: each function the work needs and this machine's Porelo does not offer,
  /// once, by the name Porelo's contract gives it, such as Gate; at least one. A reader shows a name it does not know.
  final List<String>? functions;

  final TaskRefusal? refusal;

  Map<String, Object?> toJson() => {
    'offer': offer,
    'key': key,
    'state': state,
    'container': ?container,
    'machine': ?machine,
    'waitsOn': ?waitsOn,
    'signInAgent': ?signInAgent,
    'functions': ?functions,
    'refusal': ?refusal?.toJson(),
  };

  @override
  String toString() => 'StartedTask(offer, key, state, container, machine, waitsOn, signInAgent, functions, refusal)';
}

/// The known words; a later version may add one.
abstract final class StartedTaskState {
  static const starting = 'starting';
  static const started = 'started';
  static const waiting = 'waiting';
  static const refused = 'refused';

  static const values = [starting, started, waiting, refused];
}

/// The known words; a later version may add one.
abstract final class StartedTaskWaitsOn {
  static const vaultLocked = 'vaultLocked';
  static const startsHeld = 'startsHeld';
  static const noCertifiedKey = 'noCertifiedKey';
  static const notReleased = 'notReleased';
  static const conversationUnreachable = 'conversationUnreachable';
  static const functionNotOffered = 'functionNotOffered';
  static const memoryShort = 'memoryShort';
  static const signInNeeded = 'signInNeeded';

  static const values = [
    vaultLocked,
    startsHeld,
    noCertifiedKey,
    notReleased,
    conversationUnreachable,
    functionNotOffered,
    memoryShort,
    signInNeeded,
  ];
}

/// One hold of the account's unattended starts, as Porelo lists it.
final class StartsHold {
  const StartsHold({required this.kind, required this.id, this.since, this.by, this.reasons, required this.liftable});

  factory StartsHold.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StartsHold(
      kind: members.required('kind', Members.text),
      id: members.required('id', Members.text),
      since: members.optional('since', Members.text),
      by: members.optional('by', Members.text),
      reasons: members.optional('reasons', Members.listOf(Members.text)),
      liftable: members.required('liftable', Members.flag),
    );
  }

  /// emergency (the person's emergency stop), host (the host holds the starts), restart (Porelo holds the unattended
  /// starts after a restart until the person lifts it), or a kind not known, shown by its word and never as no hold.
  final String kind;

  /// Names the hold, which its lift names.
  final String id;

  /// When it began; absent where Porelo gave no readable time.
  final String? since;

  /// Who set it, as `<kind>:<id>` such as person:cli or host:porelo-host; absent where Porelo names nobody.
  final String? by;

  /// For kind host, why the host holds (lock, down); absent for the other kinds.
  final List<String>? reasons;

  /// Whether the person lifts it on the machine's page of the window; a host's hold only the host lifts.
  final bool liftable;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'id': id,
    'since': ?since,
    'by': ?by,
    'reasons': ?reasons,
    'liftable': liftable,
  };

  @override
  String toString() => 'StartsHold(kind, id, since, by, reasons, liftable)';
}

/// One state of the workflow.
final class State {
  const State({required this.name, required this.kind, required this.measured, this.box, this.preAnalysis});

  factory State.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return State(
      name: members.required('name', Members.text),
      kind: members.required('kind', Members.text),
      measured: members.required('measured', Members.flag),
      box: members.optional('box', Members.text),
      preAnalysis: members.optional('preAnalysis', Members.flag),
    );
  }

  final String name;

  /// What the workflow marks the state as: CLOSED, WORKING while somebody works in it, REVIEW for the one state that
  /// waits for the person's review, else WAITING.
  ///
  /// One of [StateKind], or a word this code does not know.
  final String kind;

  /// Whether moving an issue into the state needs a stage record. An open story's state is derived from its issues:
  /// building starts in the first measured open state, the open state before it is the backlog, and a story waits for
  /// review in the state of the kind REVIEW.
  final bool measured;

  /// The label of the box the board shows for a waiting or closed state at the top of its phase's column; a story
  /// dropped on it moves into the state. A waiting state's box takes an open story from a state before it in the
  /// workflow, in any phase, a closed state's box any open story. Absent when the state takes no drop but a working
  /// state's start, which no box stands on.
  final String? box;

  /// Whether the state is the pre-analysis, in which a story without issues, or only with issues closed as not planned,
  /// stands until its first issues are made; absent reads as false. At most one state carries it, and its `kind` is
  /// WORKING.
  final bool? preAnalysis;

  Map<String, Object?> toJson() => {
    'name': name,
    'kind': kind,
    'measured': measured,
    'box': ?box,
    'preAnalysis': ?preAnalysis,
  };

  @override
  String toString() => 'State(name, kind, measured, box, preAnalysis)';
}

/// The known words; a later version may add one.
abstract final class StateKind {
  static const waiting = 'WAITING';
  static const working = 'WORKING';
  static const review = 'REVIEW';
  static const closed = 'CLOSED';

  static const values = [waiting, working, review, closed];
}

/// One issue or story moved to a state, each once in a batch.
final class StateMove {
  const StateMove({required this.issue, required this.to, this.reason, this.through});

  factory StateMove.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StateMove(
      issue: members.required('issue', Members.text),
      to: members.required('to', Members.text),
      reason: members.optional('reason', Members.text),
      through: members.optional('through', Members.listOf(Members.text)),
    );
  }

  /// The issue's or the story's id; a story passes no states on its way (no through).
  final String issue;

  final String to;

  /// Why the issue is closed, taken only on a move into a closed state, as Move's reason; with through, it goes with
  /// the last step.
  final String? reason;

  /// The states the issue passes before its target, in order, each judged and saved as a move of its own on the board
  /// the steps before it leave, so the issue's history shows each stage. A step the rules refuse refuses the whole move
  /// with that step named (its from and to), and nothing of it is saved; a store failure after a step stood answers the
  /// issue PartlySaved, naming the steps that stand. No closed state is passed, none twice, and neither the issue's own
  /// state nor its target.
  final List<String>? through;

  Map<String, Object?> toJson() => {'issue': issue, 'to': to, 'reason': ?reason, 'through': ?through};

  @override
  String toString() => 'StateMove(issue, to, reason, through)';
}

/// Issues each moved to a state.
final class StateMoves {
  const StateMoves({this.requestKey, required this.moves});

  factory StateMoves.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StateMoves(
      requestKey: members.optional('requestKey', Members.text),
      moves: members.required('moves', Members.listOf(StateMove.fromJson)),
    );
  }

  final String? requestKey;

  final List<StateMove> moves;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'moves': [for (final e1 in moves) e1.toJson()],
  };

  @override
  String toString() => 'StateMoves(requestKey, moves)';
}

/// The run the person saw, which the stop ends only while it stands, and what they saw of it before a move. `tasks`,
/// `offers` and `move` are taken only beside `run`.
final class StopRequest {
  const StopRequest({this.run, this.tasks, this.offers, this.move});

  factory StopRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StopRequest(
      run: members.optional('run', Members.text),
      tasks: members.optional('tasks', Members.listOf(Members.text)),
      offers: members.optional('offers', Members.listOf(Members.text)),
      move: members.optional('move', Moves.fromJson),
    );
  }

  final String? run;

  /// Each task at work the person was shown, as movesOverWork names it, in any order.
  final List<String>? tasks;

  /// Each offer not yet started the person was shown, in any order.
  final List<String>? offers;

  /// The batch of moves the run is stopped for, as saveMoves is sent it right after, but without a `requestKey`: the
  /// stop saves nothing of it, so one sent here is checked and then passed over.
  final Moves? move;

  Map<String, Object?> toJson() => {'run': ?run, 'tasks': ?tasks, 'offers': ?offers, 'move': ?move?.toJson()};

  @override
  String toString() => 'StopRequest(run, tasks, offers, move)';
}

/// One story as the board shows it. Two stories share an id only when each carries the warning IdTwice; neither is then
/// worked, moved or edited, and a read of the story by that id answers NoSuchStory.
final class Story {
  const Story({
    required this.version,
    required this.id,
    required this.sortKey,
    required this.shortName,
    required this.title,
    required this.state,
    required this.closedAt,
    required this.priority,
    required this.leastPriority,
    required this.size,
    required this.labels,
    required this.link,
    required this.issues,
    required this.warnings,
    this.preAnalysis,
  });

  factory Story.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Story(
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      sortKey: members.required('sortKey', Members.text),
      shortName: members.required('shortName', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      closedAt: members.nullable('closedAt', Members.text),
      priority: members.required('priority', Members.text),
      leastPriority: members.nullable('leastPriority', Members.text),
      size: members.nullable('size', Members.text),
      labels: members.required('labels', Members.listOf(Members.text)),
      link: members.nullable('link', Members.text),
      issues: members.required('issues', Members.listOf(Issue.fromJson)),
      warnings: members.required('warnings', Members.listOf(ItemWarning.fromJson)),
      preAnalysis: members.optional('preAnalysis', StartedTask.fromJson),
    );
  }

  final String version;

  final String id;

  final String sortKey;

  final String shortName;

  final String title;

  /// One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board
  /// shows in a column of its own at its end named after the value, or empty when no state can be told for it
  /// (NoState).
  final String state;

  /// When the story was closed as done, the day its test passed; null while it is open or closed for another reason, or
  /// where its store keeps no such time.
  final String? closedAt;

  final String priority;

  /// The lowest priority the story may be set to: the highest priority of its open issues before review, its sub-issues
  /// included, whatever the story's own priority is; a priority set below it is refused (MoveNotAllowed). Null when
  /// none of those issues has a priority.
  final String? leastPriority;

  /// The story's size, XS to XL, given when it was estimated, or null when it has none. It is the story's own, never
  /// added up from its issues' sizes.
  final String? size;

  final List<String> labels;

  /// The story's web page, or null when it has none.
  final String? link;

  /// The issues the story names, in its order, then the sub-issues below them at any depth that it does not name
  /// itself, each once with its parent: a move of the story carries them.
  final List<Issue> issues;

  /// What the store could not read in the story, which the board shows beside it; empty when nothing. The story is
  /// never left out for it.
  final List<ItemWarning> warnings;

  /// The start of the assistant for the story's pre-analysis and what became of it, so that a window can open its
  /// terminal or say why none runs. Absent where no pre-analysis of the story is recorded, and once it is over.
  final StartedTask? preAnalysis;

  Map<String, Object?> toJson() => {
    'version': version,
    'id': id,
    'sortKey': sortKey,
    'shortName': shortName,
    'title': title,
    'state': state,
    'closedAt': closedAt,
    'priority': priority,
    'leastPriority': leastPriority,
    'size': size,
    'labels': labels,
    'link': link,
    'issues': [for (final e1 in issues) e1.toJson()],
    'warnings': [for (final e1 in warnings) e1.toJson()],
    'preAnalysis': ?preAnalysis?.toJson(),
  };

  @override
  String toString() =>
      'Story(version, id, sortKey, shortName, title, state, closedAt, priority, leastPriority, size, labels, link, issues, warnings, preAnalysis)';
}

/// The new story's id, its issues' ids - the new ones in the idea's order, or the existing ones in the order named -
/// the board's revision after the save and the new versions of what it changed.
final class StoryAdded {
  const StoryAdded({required this.id, required this.issues, required this.revision, required this.versions});

  factory StoryAdded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryAdded(
      id: members.required('id', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String id;

  final List<String> issues;

  final String revision;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {'id': id, 'issues': issues, 'revision': revision, 'versions': versions};

  @override
  String toString() => 'StoryAdded(id, issues, revision, versions)';
}

/// One story with its description.
final class StoryDetail {
  const StoryDetail({
    required this.version,
    required this.id,
    required this.shortName,
    required this.title,
    required this.state,
    required this.closedAt,
    required this.priority,
    required this.leastPriority,
    required this.size,
    required this.labels,
    required this.link,
    required this.issues,
    required this.warnings,
    required this.description,
    required this.descriptionFormat,
    required this.attachments,
  });

  factory StoryDetail.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryDetail(
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      shortName: members.required('shortName', Members.text),
      title: members.required('title', Members.text),
      state: members.required('state', Members.text),
      closedAt: members.nullable('closedAt', Members.text),
      priority: members.required('priority', Members.text),
      leastPriority: members.nullable('leastPriority', Members.text),
      size: members.nullable('size', Members.text),
      labels: members.required('labels', Members.listOf(Members.text)),
      link: members.nullable('link', Members.text),
      issues: members.required('issues', Members.listOf(Issue.fromJson)),
      warnings: members.required('warnings', Members.listOf(ItemWarning.fromJson)),
      description: members.required('description', Members.text),
      descriptionFormat: members.required('descriptionFormat', Members.text),
      attachments: members.required('attachments', Members.listOf(Attachment.fromJson)),
    );
  }

  final String version;

  final String id;

  final String shortName;

  final String title;

  /// One of the workflow's states; with a warning about its state, a value the workflow does not know, which the board
  /// shows in a column of its own at its end named after the value, or empty when no state can be told for it
  /// (NoState).
  final String state;

  /// When the story was closed as done, the day its test passed; null while it is open or closed for another reason, or
  /// where its store keeps no such time.
  final String? closedAt;

  final String priority;

  /// The lowest priority the story may be set to: the highest priority of its open issues before review, its sub-issues
  /// included, whatever the story's own priority is; a priority set below it is refused (MoveNotAllowed). Null when
  /// none of those issues has a priority.
  final String? leastPriority;

  /// The story's size, XS to XL, given when it was estimated, or null when it has none. It is the story's own, never
  /// added up from its issues' sizes.
  final String? size;

  final List<String> labels;

  /// The story's web page, or null when it has none.
  final String? link;

  /// The issues the story names, in its order, then the sub-issues below them at any depth that it does not name
  /// itself, each once with its parent: a move of the story carries them.
  final List<Issue> issues;

  /// What the store could not read in the story, which the board shows beside it; empty when nothing. The story is
  /// never left out for it.
  final List<ItemWarning> warnings;

  /// The story's text.
  final String description;

  final String descriptionFormat;

  /// The files attached to the story, those of its section Attachments first and then those linked elsewhere in its
  /// text, each in the text's order; empty when there are none, and on a board that takes no attachments.
  final List<Attachment> attachments;

  Map<String, Object?> toJson() => {
    'version': version,
    'id': id,
    'shortName': shortName,
    'title': title,
    'state': state,
    'closedAt': closedAt,
    'priority': priority,
    'leastPriority': leastPriority,
    'size': size,
    'labels': labels,
    'link': link,
    'issues': [for (final e1 in issues) e1.toJson()],
    'warnings': [for (final e1 in warnings) e1.toJson()],
    'description': description,
    'descriptionFormat': descriptionFormat,
    'attachments': [for (final e1 in attachments) e1.toJson()],
  };

  @override
  String toString() =>
      'StoryDetail(version, id, shortName, title, state, closedAt, priority, leastPriority, size, labels, link, issues, warnings, description, descriptionFormat, attachments)';
}

/// The known words; a later version may add one.
abstract final class StoryFilter {
  static const none = 'none';

  static const values = [none];
}

/// A new story over issues that stand on the board, with the versions seen; its targets are the issues named, and on a
/// retry the story the earlier attempt made. No other member is taken, and no new issue is made.
final class StoryFromIssuesRequest implements CreateStoryRequest {
  const StoryFromIssuesRequest({
    this.requestKey,
    required this.story,
    required this.existing,
    required this.seen,
    this.confirm,
  });

  factory StoryFromIssuesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryFromIssuesRequest(
      requestKey: members.optional('requestKey', Members.text),
      story: members.required('story', IdeaStory.fromJson),
      existing: members.required('existing', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  final IdeaStory story;

  /// The issues the story takes, in its order, each named once.
  final List<String> existing;

  final Map<String, String> seen;

  /// Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a
  /// line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated).
  final bool? confirm;

  @override
  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'story': story.toJson(),
    'existing': existing,
    'seen': seen,
    'confirm': ?confirm,
  };

  @override
  String toString() => 'StoryFromIssuesRequest(requestKey, story, existing, seen, confirm)';
}

/// A story's whole issue list, in its order, with the versions seen; its targets are the story and every issue hung in
/// or taken out. No other member is taken.
final class StoryIssuesRequest {
  const StoryIssuesRequest({this.requestKey, required this.issues, required this.seen});

  factory StoryIssuesRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryIssuesRequest(
      requestKey: members.optional('requestKey', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  final List<String> issues;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'issues': issues, 'seen': seen};

  @override
  String toString() => 'StoryIssuesRequest(requestKey, issues, seen)';
}

/// Stories at one revision.
final class StoryList {
  const StoryList({required this.revision, required this.stories, required this.next});

  factory StoryList.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryList(
      revision: members.required('revision', Members.text),
      stories: members.required('stories', Members.listOf(Story.fromJson)),
      next: members.nullable('next', Members.text),
    );
  }

  final String revision;

  final List<Story> stories;

  /// The next page cursor, or null when the selection is complete.
  final String? next;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'stories': [for (final e1 in stories) e1.toJson()],
    'next': next,
  };

  @override
  String toString() => 'StoryList(revision, stories, next)';
}

/// One story's priority to set.
final class StoryPrioritySet {
  const StoryPrioritySet({required this.story, required this.priority});

  factory StoryPrioritySet.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryPrioritySet(
      story: members.required('story', Members.text),
      priority: members.required('priority', Members.text),
    );
  }

  final String story;

  /// One of [Priority], or a word this code does not know.
  final String priority;

  Map<String, Object?> toJson() => {'story': story, 'priority': priority};

  @override
  String toString() => 'StoryPrioritySet(story, priority)';
}

/// One story at one revision.
final class StoryReply {
  const StoryReply({required this.revision, required this.story});

  factory StoryReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryReply(
      revision: members.required('revision', Members.text),
      story: members.required('story', StoryDetail.fromJson),
    );
  }

  final String revision;

  final StoryDetail story;

  Map<String, Object?> toJson() => {'revision': revision, 'story': story.toJson()};

  @override
  String toString() => 'StoryReply(revision, story)';
}

/// A new story with its issues, or without any, in the idea format, with the versions seen; it has no target. No other
/// member is taken.
final class StoryRequest implements CreateStoryRequest {
  const StoryRequest({this.requestKey, required this.idea, required this.seen, this.confirm});

  factory StoryRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryRequest(
      requestKey: members.optional('requestKey', Members.text),
      idea: members.required('idea', Idea.fromJson),
      seen: members.required('seen', Members.mapOf(Members.text)),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  final Idea idea;

  final Map<String, String> seen;

  /// Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a
  /// line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated).
  final bool? confirm;

  @override
  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'idea': idea.toJson(),
    'seen': seen,
    'confirm': ?confirm,
  };

  @override
  String toString() => 'StoryRequest(requestKey, idea, seen, confirm)';
}

/// A story's title and parts to write, with the versions seen; its target is the story. A member left out stays as it
/// is, null removes a part where the story may be without it, and no other member is taken. Each of plan, acceptance,
/// openQuestions and toBeChecked is the section of that name as setIssueText writes it.
final class StoryTextRequest {
  const StoryTextRequest({
    this.requestKey,
    this.title,
    this.covers,
    this.whatMustBeTrue,
    this.gain,
    this.test,
    this.plan,
    this.acceptance,
    this.openQuestions,
    this.toBeChecked,
    this.sections,
    this.labels,
    required this.seen,
    this.confirm,
  });

  factory StoryTextRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryTextRequest(
      requestKey: members.optional('requestKey', Members.text),
      title: members.optional('title', Members.text),
      covers: members.optional('covers', Members.text),
      whatMustBeTrue: members.optional('whatMustBeTrue', Members.text),
      gain: members.given('gain', Members.text),
      test: members.given('test', Members.text),
      plan: members.given('plan', Members.text),
      acceptance: members.given('acceptance', Members.text),
      openQuestions: members.given('openQuestions', Members.text),
      toBeChecked: members.given('toBeChecked', Members.text),
      sections: members.optional('sections', Members.listOf(OwnSectionEdit.fromJson)),
      labels: members.optional('labels', Members.listOf(Members.text)),
      seen: members.required('seen', Members.mapOf(Members.text)),
      confirm: members.optional('confirm', Members.flag),
    );
  }

  final String? requestKey;

  /// One line without control characters; the spaces around it are dropped. At most 1,000 characters; the tracker may
  /// take fewer.
  final String? title;

  /// The first paragraph, which says what the story covers and stands before every lead; one paragraph, never removed.
  final String? covers;

  /// What must be true, never removed: one paragraph is written after the lead What must be true, before What a user
  /// gains and The test; a text of several paragraphs as the section What must be true, above every other section.
  final String? whatMustBeTrue;

  /// The paragraph after the lead What a user gains; one paragraph; null removes it.
  final Given<String>? gain;

  /// The paragraph after the lead The test; one paragraph; null removes it.
  final Given<String>? test;

  /// The section Plan; null removes it.
  final Given<String>? plan;

  /// The section Acceptance; null removes it.
  final Given<String>? acceptance;

  /// The section Open questions; null removes it.
  final Given<String>? openQuestions;

  /// The section To be checked; null removes it.
  final Given<String>? toBeChecked;

  final List<OwnSectionEdit>? sections;

  /// One of [TopicLabel], or a word this code does not know.
  final List<String>? labels;

  final Map<String, String> seen;

  /// Whether the caller confirms the lines the write adds or changes that name who asked for them; without it such a
  /// line refuses the write (TextNeedsConfirm). A dated line is refused either way (TextDated).
  final bool? confirm;

  Map<String, Object?> toJson() => {
    'requestKey': ?requestKey,
    'title': ?title,
    'covers': ?covers,
    'whatMustBeTrue': ?whatMustBeTrue,
    if (gain case final v1?) 'gain': v1.value,
    if (test case final v1?) 'test': v1.value,
    if (plan case final v1?) 'plan': v1.value,
    if (acceptance case final v1?) 'acceptance': v1.value,
    if (openQuestions case final v1?) 'openQuestions': v1.value,
    if (toBeChecked case final v1?) 'toBeChecked': v1.value,
    if (sections case final v1?) 'sections': [for (final e2 in v1) e2.toJson()],
    'labels': ?labels,
    'seen': seen,
    'confirm': ?confirm,
  };

  @override
  String toString() =>
      'StoryTextRequest(requestKey, title, covers, whatMustBeTrue, gain, test, plan, acceptance, openQuestions, toBeChecked, sections, labels, seen, confirm)';
}

/// One story's recorded run; an issue of no story a released plan works has its run under its own id.
final class StoryWork {
  const StoryWork({required this.story, required this.work, required this.resavable});

  factory StoryWork.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWork(
      story: members.required('story', Members.text),
      work: members.required('work', PlanWork.fromJson),
      resavable: members.required('resavable', Members.listOf(Members.text)),
    );
  }

  final String story;

  final PlanWork work;

  final List<String> resavable;

  Map<String, Object?> toJson() => {'story': story, 'work': work.toJson(), 'resavable': resavable};

  @override
  String toString() => 'StoryWork(story, work, resavable)';
}

/// The offers the order recorded and what became of their starts. The planner, not the window, hands each offer to
/// Porelo's Start, with the offer as Start's callerKey, and again by itself only while it waits; the answer comes after
/// the planner's first pass over these offers has ended, at most 60 seconds, and an offer Porelo has not answered by
/// then is `starting` and is followed by the planner on. A group of the order is offered only while the plan places it
/// to start now: `tasks` holds the offers placed now and `held` every other group of the order with its reason, which
/// is offered by itself, with the settings the person chose, once the plan places it. An order whose groups all wait
/// answers no task, which is no refusal: the order was taken.
final class StoryWorkOrder {
  const StoryWorkOrder({required this.revision, required this.tasks, this.held, required this.starts, this.analysis});

  factory StoryWorkOrder.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWorkOrder(
      revision: members.required('revision', Members.text),
      tasks: members.required('tasks', Members.listOf(PlanningStartTask.fromJson)),
      held: members.optional('held', Members.listOf(HeldGroup.fromJson)),
      starts: members.required('starts', Members.listOf(StartedTask.fromJson)),
      analysis: members.optional('analysis', Members.text),
    );
  }

  final String revision;

  /// The offers the plan places to start now, as ordered, for display; nothing in them is handed to Start by the
  /// window. Empty where every group of the order waits.
  final List<PlanningStartTask> tasks;

  /// Each group of the order the plan holds back now, with its reason; absent or empty where none waits. Its offer is
  /// recorded and is not in `tasks` or `starts`.
  final List<HeldGroup>? held;

  /// One entry for each offer in `tasks`, in the same order.
  final List<StartedTask> starts;

  /// The analysis the Start made, present exactly for a working state whose rule's `result` is ANALYSIS or ESTIMATE;
  /// `tasks` and `starts` are then empty and `held` is absent. Its agents are not started yet: getAnalysis answers its
  /// release, and startAnalysis starts them once the person released the keys.
  final String? analysis;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'tasks': [for (final e1 in tasks) e1.toJson()],
    if (held case final v1?) 'held': [for (final e2 in v1) e2.toJson()],
    'starts': [for (final e1 in starts) e1.toJson()],
    'analysis': ?analysis,
  };

  @override
  String toString() => 'StoryWorkOrder(revision, tasks, held, starts, analysis)';
}

final class StoryWorkProposal {
  const StoryWorkProposal({
    required this.modes,
    required this.repositories,
    required this.coordinator,
    required this.comment,
    required this.readingRounds,
    required this.issueReadingRounds,
    required this.revision,
    required this.manual,
    required this.held,
    required this.noModel,
    required this.releaseRepositories,
    required this.wholeProject,
    this.issue,
    this.analysis,
  });

  factory StoryWorkProposal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWorkProposal(
      modes: members.required('modes', Members.listOf(Members.text)),
      repositories: members.required('repositories', Members.listOf(PlanRepositoryWork.fromJson)),
      coordinator: members.required('coordinator', Members.text),
      comment: members.required('comment', Members.text),
      readingRounds: members.required('readingRounds', Members.whole),
      issueReadingRounds: members.required('issueReadingRounds', Members.listOf(IssueReadingRounds.fromJson)),
      revision: members.required('revision', Members.text),
      manual: members.required('manual', Members.listOf(Members.text)),
      held: members.required('held', Members.listOf(HeldIssue.fromJson)),
      noModel: members.required('noModel', Members.listOf(Members.text)),
      releaseRepositories: members.required('releaseRepositories', Members.listOf(ReleaseRepository.fromJson)),
      wholeProject: members.required('wholeProject', Members.flag),
      issue: members.optional('issue', Members.text),
      analysis: members.optional('analysis', ProposedAnalysis.fromJson),
    );
  }

  final List<String> modes;

  final List<PlanRepositoryWork> repositories;

  /// START until the run supplies an active coordinator record; otherwise TELL.
  ///
  /// One of [StoryWorkProposalCoordinator], or a word this code does not know.
  final String coordinator;

  final String comment;

  final int readingRounds;

  final List<IssueReadingRounds> issueReadingRounds;

  final String revision;

  /// The story's open issues a person works (worker MANUAL), in story order: no task of this proposal names them, and a
  /// person moves them through the work by hand.
  final List<String> manual;

  /// The story's open issues held back, in story order, each with why: by a warning about their state, parent, blockers
  /// or id, as the run of another story began it and goes on with it, or, for the building work alone, by an open
  /// blocker or wait. No task of this proposal names them. A Start naming one is refused; a plan's release gives one
  /// that only a blocker or a wait holds to the task of its blockers or keeps it waiting in its run.
  final List<HeldIssue> held;

  /// The agents of the planner's machine that take no model, by name, sorted: Porelo lists them without a model flag
  /// and refuses any model for them. The planner starts them with none, whatever a rule or an order names; the window
  /// asks no model for them and sends the one their rule offers. Empty where Porelo could not list its agents.
  final List<String> noModel;

  /// What the release of the Start's stock has to name, before a run exists, in the order of the names: each repository
  /// of the first tasks the order offers and of the story's open issues an agent works, those held back included, once.
  /// `wanted` counts the first tasks an unattended order starts without a press; `left` is absent, as no stock exists
  /// yet. `repositories` names only the repositories whose work starts now.
  final List<ReleaseRepository> releaseRepositories;

  /// Whether a first task of the order reads every repository of the project.
  final bool wholeProject;

  /// The one issue the work is for: the one the Start names, where it names exactly one and the run would hold back no
  /// other issue of the story; absent for the work of a story.
  final String? issue;

  /// The analysis the Start makes, present exactly for a working state whose rule's `result` is ANALYSIS or ESTIMATE.
  /// The Start then starts no task of a run: `repositories` is empty, `modes` keeps its values only since an order
  /// names a `mode`, and that mode, `readingRounds` and `issueReadingRounds` have no effect. `releaseRepositories` and
  /// `wholeProject` name what the analysis's agents need, reviewers included.
  final ProposedAnalysis? analysis;

  Map<String, Object?> toJson() => {
    'modes': modes,
    'repositories': [for (final e1 in repositories) e1.toJson()],
    'coordinator': coordinator,
    'comment': comment,
    'readingRounds': readingRounds,
    'issueReadingRounds': [for (final e1 in issueReadingRounds) e1.toJson()],
    'revision': revision,
    'manual': manual,
    'held': [for (final e1 in held) e1.toJson()],
    'noModel': noModel,
    'releaseRepositories': [for (final e1 in releaseRepositories) e1.toJson()],
    'wholeProject': wholeProject,
    'issue': ?issue,
    'analysis': ?analysis?.toJson(),
  };

  @override
  String toString() =>
      'StoryWorkProposal(modes, repositories, coordinator, comment, readingRounds, issueReadingRounds, revision, manual, held, noModel, releaseRepositories, wholeProject, issue, analysis)';
}

/// The known words; a later version may add one.
abstract final class StoryWorkProposalCoordinator {
  static const start = 'START';
  static const tell = 'TELL';

  static const values = [start, tell];
}

final class StoryWorkProposalRequest {
  const StoryWorkProposalRequest({required this.to, this.issues});

  factory StoryWorkProposalRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWorkProposalRequest(
      to: members.required('to', Members.text),
      issues: members.optional('issues', Members.listOf(Members.text)),
    );
  }

  /// A state named by the workflow.
  final String to;

  final List<String>? issues;

  Map<String, Object?> toJson() => {'to': to, 'issues': ?issues};

  @override
  String toString() => 'StoryWorkProposalRequest(to, issues)';
}

final class StoryWorkReply {
  const StoryWorkReply({required this.work, required this.resavable});

  factory StoryWorkReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWorkReply(
      work: members.nullable('work', PlanWork.fromJson),
      resavable: members.required('resavable', Members.listOf(Members.text)),
    );
  }

  final PlanWork? work;

  final List<String> resavable;

  Map<String, Object?> toJson() => {'work': work?.toJson(), 'resavable': resavable};

  @override
  String toString() => 'StoryWorkReply(work, resavable)';
}

final class StoryWorkRequest {
  const StoryWorkRequest({
    required this.project,
    required this.story,
    required this.to,
    required this.mode,
    required this.seen,
    this.repositories,
    this.comment,
    this.findings,
    this.readingRounds,
    this.issueReadingRounds,
    this.issues,
    this.replaces,
    this.passOver,
    this.analysis,
  });

  factory StoryWorkRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return StoryWorkRequest(
      project: members.required('project', Members.text),
      story: members.required('story', Members.text),
      to: members.required('to', Members.text),
      mode: members.required('mode', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
      repositories: members.optional('repositories', Members.listOf(PlanRepositoryWork.fromJson)),
      comment: members.optional('comment', Members.text),
      findings: members.optional('findings', Members.text),
      readingRounds: members.optional('readingRounds', Members.whole),
      issueReadingRounds: members.optional('issueReadingRounds', Members.listOf(IssueReadingRounds.fromJson)),
      issues: members.optional('issues', Members.listOf(Members.text)),
      replaces: members.optional('replaces', Members.text),
      passOver: members.optional('passOver', PassOver.fromJson),
      analysis: members.optional('analysis', ChosenAnalysis.fromJson),
    );
  }

  final String project;

  final String story;

  final String to;

  final String mode;

  final Map<String, String> seen;

  final List<PlanRepositoryWork>? repositories;

  final String? comment;

  /// What the person found, for a rework from outside its reading, such as a story dropped from Review onto Reworking:
  /// such a start needs it, nonblank, and is refused without it as ReworkNeedsFindings; every other start is refused
  /// with it as InvalidSettings. It is written as each such issue's Findings, one bullet a line, before the offers, and
  /// handed to the task's order as a reading's findings are.
  final String? findings;

  final int? readingRounds;

  /// Only proposal issues, each at most once.
  final List<IssueReadingRounds>? issueReadingRounds;

  final List<String>? issues;

  final String? replaces;

  final PassOver? passOver;

  /// What the person chose for the analysis the Start makes; without it the proposal's values hold. At a Start into a
  /// state whose rule asks for no analysis or estimate it is refused as InvalidSettings.
  final ChosenAnalysis? analysis;

  Map<String, Object?> toJson() => {
    'project': project,
    'story': story,
    'to': to,
    'mode': mode,
    'seen': seen,
    if (repositories case final v1?) 'repositories': [for (final e2 in v1) e2.toJson()],
    'comment': ?comment,
    'findings': ?findings,
    'readingRounds': ?readingRounds,
    if (issueReadingRounds case final v1?) 'issueReadingRounds': [for (final e2 in v1) e2.toJson()],
    'issues': ?issues,
    'replaces': ?replaces,
    'passOver': ?passOver?.toJson(),
    'analysis': ?analysis?.toJson(),
  };

  @override
  String toString() =>
      'StoryWorkRequest(project, story, to, mode, seen, repositories, comment, findings, readingRounds, issueReadingRounds, issues, replaces, passOver, analysis)';
}

/// An item a write changes, with the version it stands at.
final class Target {
  const Target({required this.id, required this.version});

  factory Target.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Target(id: members.required('id', Members.text), version: members.required('version', Members.text));
  }

  /// An issue's or a story's id.
  final String id;

  final String version;

  Map<String, Object?> toJson() => {'id': id, 'version': version};

  @override
  String toString() => 'Target(id, version)';
}

/// The known words; a later version may add one.
abstract final class TaskEndKind {
  static const pushesWork = 'PUSHES_WORK';
  static const reportsFindings = 'REPORTS_FINDINGS';
  static const givesPoints = 'GIVES_POINTS';
  static const handsBackResult = 'HANDS_BACK_RESULT';

  static const values = [pushesWork, reportsFindings, givesPoints, handsBackResult];
}

final class TaskEnded {
  const TaskEnded({
    required this.at,
    required this.finished,
    required this.why,
    required this.answer,
    required this.unpushed,
    this.landed,
    this.outcome,
    this.neverLands,
  });

  factory TaskEnded.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskEnded(
      at: members.required('at', Members.text),
      finished: members.required('finished', Members.flag),
      why: members.required('why', Members.text),
      answer: members.required('answer', Members.text),
      unpushed: members.required('unpushed', Members.whole),
      landed: members.optional('landed', Members.listOf(Landing.fromJson)),
      outcome: members.optional('outcome', Members.text),
      neverLands: members.optional('neverLands', Members.text),
    );
  }

  final String at;

  final bool finished;

  final String why;

  /// The agent's unmapped answer, at most 65536 UTF-8 bytes.
  final String answer;

  final int unpushed;

  /// Where the task's work landed, copied unchanged from Porelo's task row; absent or empty while the work still waits
  /// at the gate.
  final List<Landing>? landed;

  /// The outcome the task declared, copied unchanged from Porelo's end record; absent when it declared none. BLOCKED
  /// and FAILED leave the task's issues in their state under Needs you, whatever finished says, and why carries the
  /// task's reason; DONE and an absent outcome are judged by finished and unpushed, and the end of a task whose role
  /// reports findings by finished and its findings alone, since it delivers only its answer.
  ///
  /// One of [TaskOutcome], or a word this code does not know.
  final String? outcome;

  /// Why the task's work will never land, one line in the planner's words, such as "Its task ended failed, so its work
  /// never lands."; present once the planner has settled it, absent while the work may still land. The planner keeps it
  /// in the run's record, so it is settled once and no longer read from Porelo's records, a restart included; the
  /// screen shows it on the offer's row in place of waiting for its landing. The planner alone sets it: a task event
  /// whose ended names it is refused.
  final String? neverLands;

  Map<String, Object?> toJson() => {
    'at': at,
    'finished': finished,
    'why': why,
    'answer': answer,
    'unpushed': unpushed,
    if (landed case final v1?) 'landed': [for (final e2 in v1) e2.toJson()],
    'outcome': ?outcome,
    'neverLands': ?neverLands,
  };

  @override
  String toString() => 'TaskEnded(at, finished, why, answer, unpushed, landed, outcome, neverLands)';
}

/// The known words; a later version may add one.
abstract final class TaskEventKind {
  static const started = 'STARTED';
  static const ended = 'ENDED';
  static const stopped = 'STOPPED';
  static const landed = 'LANDED';
  static const refused = 'REFUSED';

  static const values = [started, ended, stopped, landed, refused];
}

final class TaskEventReply {
  const TaskEventReply({required this.revision, required this.work, required this.tasks});

  factory TaskEventReply.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskEventReply(
      revision: members.required('revision', Members.text),
      work: members.required('work', PlanWork.fromJson),
      tasks: members.required('tasks', Members.listOf(PlanningStartTask.fromJson)),
    );
  }

  final String revision;

  final PlanWork work;

  final List<PlanningStartTask> tasks;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'work': work.toJson(),
    'tasks': [for (final e1 in tasks) e1.toJson()],
  };

  @override
  String toString() => 'TaskEventReply(revision, work, tasks)';
}

/// container is required for every event but REFUSED and forbidden for it, since Porelo started none; ended is required
/// only for ENDED and forbidden for the others; landed, with at least one entry, is required only for LANDED and
/// forbidden for the others, whose end carries its own; refusal is required only for REFUSED and forbidden for the
/// others.
final class TaskEventRequest {
  const TaskEventRequest({
    required this.offer,
    required this.event,
    this.container,
    required this.machine,
    this.ended,
    this.landed,
    this.refusal,
  });

  factory TaskEventRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskEventRequest(
      offer: members.required('offer', Members.text),
      event: members.required('event', Members.text),
      container: members.optional('container', Members.text),
      machine: members.required('machine', Members.text),
      ended: members.optional('ended', TaskEnded.fromJson),
      landed: members.optional('landed', Members.listOf(Landing.fromJson)),
      refusal: members.optional('refusal', TaskRefusal.fromJson),
    );
  }

  final String offer;

  /// One of [TaskEventKind], or a word this code does not know.
  final String event;

  final String? container;

  /// The machine's name as the person sees it, 1 to 128 Unicode code points (not UTF-16 code units), without control
  /// characters or line breaks. Kept and answered back verbatim, never used as a path, a file name or a URL.
  final String machine;

  final TaskEnded? ended;

  final List<Landing>? landed;

  final TaskRefusal? refusal;

  Map<String, Object?> toJson() => {
    'offer': offer,
    'event': event,
    'container': ?container,
    'machine': machine,
    'ended': ?ended?.toJson(),
    if (landed case final v1?) 'landed': [for (final e2 in v1) e2.toJson()],
    'refusal': ?refusal?.toJson(),
  };

  @override
  String toString() => 'TaskEventRequest(offer, event, container, machine, ended, landed, refusal)';
}

/// The known words; a later version may add one.
abstract final class TaskOutcome {
  static const done = 'DONE';
  static const blocked = 'BLOCKED';
  static const failed = 'FAILED';

  static const values = [done, blocked, failed];
}

/// What a Start was refused with, kept as given; the planner judges no name of Porelo's. The planner's own refusal of
/// an offer it does not start is named NotStartedByPlanner, with the right or the reason in `detail`.
final class TaskRefusal {
  const TaskRefusal({required this.name, required this.parameters, required this.detail});

  factory TaskRefusal.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskRefusal(
      name: members.required('name', Members.text),
      parameters: members.required('parameters', Members.mapOf(Members.text)),
      detail: members.required('detail', Members.text),
    );
  }

  /// Porelo's name for the refusal, 1 to 64 letters and digits.
  final String name;

  /// The refusal's parameters, each key 1 to 64 characters; no control character anywhere.
  final Map<String, String> parameters;

  /// Porelo's words, with no control character but line breaks, and a longer text shortened in its middle. Empty where
  /// Porelo sent none; the planner puts no sentence of its own in their place. For NotStartedByPlanner alone the
  /// planner's words.
  final String detail;

  Map<String, Object?> toJson() => {'name': name, 'parameters': parameters, 'detail': detail};

  @override
  String toString() => 'TaskRefusal(name, parameters, detail)';
}

/// A report of a task that stalls or breaks a rule.
final class TaskReportRequest {
  const TaskReportRequest({required this.finding, this.rule, required this.reason, required this.seen});

  factory TaskReportRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskReportRequest(
      finding: members.required('finding', Members.text),
      rule: members.optional('rule', Members.text),
      reason: members.required('reason', Members.text),
      seen: members.required('seen', Members.text),
    );
  }

  /// One of [ReportFinding], or a word this code does not know.
  final String finding;

  /// The work rule's name, with RULE_BROKEN alone, where it is required.
  final String? rule;

  /// Why, one line of words, kept in the plan's events.
  final String reason;

  /// The task's mark, as getPlanWatch gave it.
  final String seen;

  Map<String, Object?> toJson() => {'finding': finding, 'rule': ?rule, 'reason': reason, 'seen': seen};

  @override
  String toString() => 'TaskReportRequest(finding, rule, reason, seen)';
}

/// What became of a report.
final class TaskReported {
  const TaskReported({required this.task, required this.outcome, required this.revision});

  factory TaskReported.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskReported(
      task: members.required('task', Members.text),
      outcome: members.required('outcome', Members.text),
      revision: members.required('revision', Members.whole),
    );
  }

  final String task;

  /// One of [ReportOutcome], or a word this code does not know.
  final String outcome;

  /// The plan's revision that holds it; the same one for the same report sent again.
  final int revision;

  Map<String, Object?> toJson() => {'task': task, 'outcome': outcome, 'revision': revision};

  @override
  String toString() => 'TaskReported(task, outcome, revision)';
}

/// A role of the project's tasks, as its work rules define it: a name, how its task ends and the parts of a start. The
/// planner knows no role by its name, so a role a project adds is served like any other; Porelo is never handed a role,
/// only the parts.
final class TaskRole {
  const TaskRole({
    required this.name,
    required this.endKind,
    required this.workspace,
    required this.readLanded,
    required this.projectServices,
    required this.rights,
  });

  factory TaskRole.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TaskRole(
      name: members.required('name', Members.text),
      endKind: members.required('endKind', Members.text),
      workspace: members.required('workspace', Members.text),
      readLanded: members.required('readLanded', Members.flag),
      projectServices: members.required('projectServices', Members.flag),
      rights: members.required('rights', Members.listOf(Members.text)),
    );
  }

  /// The role's name in the project's work rules, shown as given; the work rules load no name that holds a control
  /// character or a format character, such as one that changes the direction of text.
  final String name;

  /// How a task of the role ends, from the planner's fixed list: it pushes work, reports findings, gives points at a
  /// place, or hands back a result. A role that may reject ends as GIVES_POINTS and holds reject among its rights.
  ///
  /// One of [TaskEndKind], or a word this code does not know.
  final String endKind;

  /// The kind of the role's workspace, in the words Porelo's task row records it by: the task's own work, another
  /// task's work, read only for one repository or for all, or no workspace. Shown only; a start order tells the
  /// workspace by Start's own members.
  ///
  /// One of [TaskWorkspace], or a word this code does not know.
  final String workspace;

  /// Whether a task of the role also reads the forwarded work of the tasks whose build it reads.
  final bool readLanded;

  /// Whether a task of the role has the project's services; never true for another task's work.
  final bool projectServices;

  /// The role's actions and judgments in one list; empty for a role holding no right.
  ///
  /// One of [Right], or a word this code does not know.
  final List<String> rights;

  Map<String, Object?> toJson() => {
    'name': name,
    'endKind': endKind,
    'workspace': workspace,
    'readLanded': readLanded,
    'projectServices': projectServices,
    'rights': rights,
  };

  @override
  String toString() => 'TaskRole(name, endKind, workspace, readLanded, projectServices, rights)';
}

/// The known words; a later version may add one.
abstract final class TaskWorkspace {
  static const own = 'own';
  static const foreign = 'foreign';
  static const readOnly = 'readOnly';
  static const allRepositories = 'allRepositories';
  static const none = 'none';

  static const values = [own, foreign, readOnly, allRepositories, none];
}

/// An issue's text by its parts, each by the name setIssueText writes it under; a part the text does not hold is
/// absent.
final class TextParts {
  const TextParts({
    this.covers,
    this.whyThisSize,
    this.whatMustBeTrue,
    this.plan,
    this.acceptance,
    this.openQuestions,
    this.toBeChecked,
    this.findings,
  });

  factory TextParts.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TextParts(
      covers: members.optional('covers', Members.text),
      whyThisSize: members.optional('whyThisSize', Members.text),
      whatMustBeTrue: members.optional('whatMustBeTrue', Members.text),
      plan: members.optional('plan', Members.text),
      acceptance: members.optional('acceptance', Members.text),
      openQuestions: members.optional('openQuestions', Members.text),
      toBeChecked: members.optional('toBeChecked', Members.text),
      findings: members.optional('findings', Members.text),
    );
  }

  final String? covers;

  final String? whyThisSize;

  final String? whatMustBeTrue;

  final String? plan;

  final String? acceptance;

  final String? openQuestions;

  final String? toBeChecked;

  final String? findings;

  Map<String, Object?> toJson() => {
    'covers': ?covers,
    'whyThisSize': ?whyThisSize,
    'whatMustBeTrue': ?whatMustBeTrue,
    'plan': ?plan,
    'acceptance': ?acceptance,
    'openQuestions': ?openQuestions,
    'toBeChecked': ?toBeChecked,
    'findings': ?findings,
  };

  @override
  String toString() =>
      'TextParts(covers, whyThisSize, whatMustBeTrue, plan, acceptance, openQuestions, toBeChecked, findings)';
}

/// The known words; a later version may add one.
abstract final class TopicLabel {
  static const documentation = 'documentation';
  static const security = 'security';
  static const tests = 'tests';
  static const build = 'build';
  static const dependencies = 'dependencies';
  static const performance = 'performance';
  static const usability = 'usability';
  static const windows = 'windows';
  static const macos = 'macos';

  static const values = [documentation, security, tests, build, dependencies, performance, usability, windows, macos];
}

/// Where the planner keeps a project's stories and issues.
final class Tracker {
  const Tracker({required this.kind, this.adapter, this.displayName, this.items, this.default_});

  factory Tracker.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Tracker(
      kind: members.required('kind', Members.text),
      adapter: members.optional('adapter', Members.text),
      displayName: members.optional('displayName', Members.text),
      items: members.optional('items', Members.text),
      default_: members.optional('default', Members.text),
    );
  }

  /// `local` when the planner keeps them in a directory of this computer, which the person may choose; `adapter` when a
  /// tracker keeps them that the planner reads and writes through an adapter, whatever forge it is.
  ///
  /// One of [TrackerKind], or a word this code does not know.
  final String kind;

  /// Present only for `adapter`, and always then: the name of the adapter, as its executable is found.
  final String? adapter;

  /// Present only for `adapter`: the name of the tracker's product to show to a person, such as GitHub, as the adapter
  /// names it; absent where it names none, and a window then shows `adapter`.
  final String? displayName;

  /// Present only for `local`: the directory the planner uses, the default included. It is named absolute, unlike a
  /// path in a refusal's reason, since it is the person's own choice, shown to them and offered as where a folder
  /// dialog opens, and the answer goes only over the person's socket. A kept or default directory that is no
  /// ItemsDirectory is never answered here: the project's reads are refused as ItemsDirectoryRefused instead.
  final String? items;

  /// Present only for `local`: the project's default directory, which `items` equals while no other directory is kept
  /// and which a PUT of `null` goes back to; a window offers going back to it only while `items` differs.
  final String? default_;

  Map<String, Object?> toJson() => {
    'kind': kind,
    'adapter': ?adapter,
    'displayName': ?displayName,
    'items': ?items,
    'default': ?default_,
  };

  @override
  String toString() => 'Tracker(kind, adapter, displayName, items, default)';
}

/// The known words; a later version may add one.
abstract final class TrackerKind {
  static const adapter = 'adapter';
  static const local = 'local';

  static const values = [adapter, local];
}

/// A refusal of the board: what it names is an item, a save, a text or the tracker.
final class TrackerProblem {
  const TrackerProblem({
    required this.type,
    required this.title,
    required this.status,
    required this.detail,
    required this.parameters,
  });

  factory TrackerProblem.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TrackerProblem(
      type: members.required('type', Members.text),
      title: members.required('title', Members.text),
      status: members.required('status', Members.whole),
      detail: members.required('detail', Members.text),
      parameters: members.required('parameters', TrackerProblemParameters.fromJson),
    );
  }

  final String type;

  final String title;

  final int status;

  /// The planner's words for the refusal, never a credential or a local path.
  final String detail;

  final TrackerProblemParameters parameters;

  Map<String, Object?> toJson() => {
    'type': type,
    'title': title,
    'status': status,
    'detail': detail,
    'parameters': parameters.toJson(),
  };

  @override
  String toString() => 'TrackerProblem(type, title, status, detail, parameters)';
}

/// Typed subjects and checked words describing the refusal; only the members the refusal names are present, never one
/// written as null.
final class TrackerProblemParameters {
  const TrackerProblemParameters({
    this.project,
    this.story,
    this.issue,
    this.repository,
    this.branch,
    this.save,
    this.address,
    this.right,
    this.directory,
    this.item,
    this.attachment,
    this.contentType,
    this.allowed,
    this.limit,
    this.uploaded,
    this.line,
    this.text,
    this.warnings,
    this.changed,
    this.items,
    this.missing,
    this.field,
    this.from,
    this.to,
    this.read,
    this.total,
    this.since,
    this.retryAfter,
    this.nothingSaved,
    this.until,
    this.reason,
    this.issues,
    this.pushed,
    this.failed,
    this.detail,
    this.faults,
    this.part,
    this.fault,
    this.found,
    this.key,
    this.position,
    this.expected,
    this.view,
    this.views,
    this.column,
    this.columns,
    this.characters,
    this.most,
    this.operation,
  });

  factory TrackerProblemParameters.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return TrackerProblemParameters(
      project: members.optional('project', Members.text),
      story: members.optional('story', Members.text),
      issue: members.optional('issue', Members.text),
      repository: members.optional('repository', Members.text),
      branch: members.optional('branch', Members.text),
      save: members.optional('save', Members.text),
      address: members.optional('address', Members.text),
      right: members.optional('right', Members.text),
      directory: members.optional('directory', Members.text),
      item: members.optional('item', Members.text),
      attachment: members.optional('attachment', Members.text),
      contentType: members.optional('contentType', Members.text),
      allowed: members.optional('allowed', Members.listOf(Members.text)),
      limit: members.optional('limit', Members.whole),
      uploaded: members.optional('uploaded', Members.text),
      line: members.optional('line', Members.whole),
      text: members.optional('text', Members.text),
      warnings: members.optional('warnings', Members.listOf(Members.text)),
      changed: members.optional('changed', Members.listOf(Members.text)),
      items: members.optional('items', Members.listOf(ChangedItem.fromJson)),
      missing: members.optional('missing', Members.listOf(Members.text)),
      field: members.optional('field', Members.text),
      from: members.optional('from', Members.text),
      to: members.optional('to', Members.text),
      read: members.optional('read', Members.whole),
      total: members.optional('total', Members.whole),
      since: members.optional('since', Members.text),
      retryAfter: members.optional('retryAfter', Members.whole),
      nothingSaved: members.optional('nothingSaved', Members.flag),
      until: members.optional('until', Members.text),
      reason: members.optional('reason', Members.text),
      issues: members.optional('issues', Members.text),
      pushed: members.optional('pushed', Members.text),
      failed: members.optional('failed', Members.text),
      detail: members.optional('detail', Members.text),
      faults: members.optional('faults', Members.listOf(Members.text)),
      part: members.optional('part', Members.text),
      fault: members.optional('fault', Members.text),
      found: members.optional('found', Members.text),
      key: members.optional('key', Members.text),
      position: members.optional('position', Members.whole),
      expected: members.optional('expected', Members.listOf(Members.text)),
      view: members.optional('view', Members.text),
      views: members.optional('views', Members.listOf(Members.text)),
      column: members.optional('column', Members.text),
      columns: members.optional('columns', Members.listOf(Members.text)),
      characters: members.optional('characters', Members.whole),
      most: members.optional('most', Members.whole),
      operation: members.optional('operation', Members.text),
    );
  }

  final String? project;

  final String? story;

  final String? issue;

  final String? repository;

  /// The branch of the source a SaveFromElsewhere refusal names, when it named one.
  final String? branch;

  /// The held save a resend or a drop is refused for.
  final String? save;

  /// A forge's https origin, for NoForgeAccess.
  final String? address;

  /// The right a forge names as missing, for NoForgeAccess, when it names one.
  final String? right;

  /// The directory an ItemsDirectoryRefused refusal names, absolute: the person's own choice, named to them over the
  /// person's socket, unlike a path in a refusal's reason.
  final String? directory;

  final String? item;

  /// The attachment a NoSuchAttachment or AttachmentInText refusal names, as the call named it.
  final String? attachment;

  /// The media type an AttachmentTooLarge or AttachmentTypeRefused refusal is about; absent when it could not be told.
  final String? contentType;

  /// The media types attachFile takes on this board, for AttachmentTypeRefused.
  final List<String>? allowed;

  /// The largest file taken, in bytes, for AttachmentTooLarge.
  final int? limit;

  /// The address of a file the tracker took before attachFile was refused: the file stands there and no text links it.
  /// Absent when none was uploaded.
  final String? uploaded;

  /// The number of the line a TextDated refusal names in the text sent, counted from 1.
  final int? line;

  /// The line a TextDated refusal names, as sent.
  final String? text;

  /// Each line a TextNeedsConfirm refusal names as naming who asked for it, as `<part> line <n>: <line>`.
  final List<String>? warnings;

  /// The targets an ItemChanged refusal names, each once.
  final List<String>? changed;

  /// Each target an ItemChanged refusal names, as the store holds it now or gone.
  final List<ChangedItem>? items;

  /// The targets a BasisIncomplete refusal names, for which `seen` holds no version.
  final List<String>? missing;

  /// The member of a new issue's or an edit's body a refusal is about, or empty.
  final String? field;

  /// A move's state it left, or for BoardLoading the place the board is read from, such as GitHub.
  final String? from;

  final String? to;

  /// The entries a BoardLoading read has read so far.
  final int? read;

  /// The entries the last read held, for BoardLoading, when one was read before.
  final int? total;

  /// When a BoardLoading read began.
  final String? since;

  /// The seconds a VaultLocked refusal asks the caller to wait before asking again, the same as its Retry-After header,
  /// so a caller reading either is told the same.
  final int? retryAfter;

  /// For SavesUnavailable, whether nothing of the call was written to the tracker nor will be, so it may be sent again
  /// with the same `requestKey`; false when it may stand or still be written.
  final bool? nothingSaved;

  /// For Busy, the time in UTC after which the planner sends itself a save the tracker turned away for its rate limit;
  /// present only for such a save.
  final String? until;

  final String? reason;

  /// Comma-joined, each issue with its state.
  final String? issues;

  /// Comma-joined repositories.
  final String? pushed;

  final String? failed;

  final String? detail;

  /// An idea's or a stage result's faults, each starting with the field it names, in fixed words.
  final List<String>? faults;

  /// The text part a refused text write is about, by its heading as the text writes it (What must be true, Plan), or
  /// `title`; empty when the write names no one part. For TextDated also a section's own heading, `paragraph` for a
  /// loose paragraph, `words` for the first words to an assistant, or `answer` for the person's words to an analysis's
  /// question. For an InvalidName refusal of a page's continuation that belongs to another selection, `next`, beside
  /// the project.
  final String? part;

  /// What is wrong in the part a refused text write names.
  ///
  /// One of [TrackerProblemParametersFault], or a word this code does not know.
  final String? fault;

  /// The line of the part that holds the fault, at most its first 200 characters, each control or text-turning
  /// character in it shown as U+FFFD; empty for LENGTH and SECTIONS. For a QuerySyntax refusal, the offending token.
  final String? found;

  /// The key of a new issue of a board change a KeyRefused or NoSuchKey refusal names.
  final String? key;

  /// Where in the text a QuerySyntax or WrongType refusal stands, counted from 1 in characters.
  final int? position;

  /// What a QuerySyntax refusal expected, or the type a WrongType refusal names, as words.
  final List<String>? expected;

  /// The view an UnknownView, UnknownColumn, WrongType or ViewUnavailable refusal names, at most 200 characters.
  final String? view;

  final List<String>? views;

  /// The column an UnknownColumn or WrongType refusal names, at most 200 characters.
  final String? column;

  final List<String>? columns;

  /// How many characters a QueryTooLong text has.
  final int? characters;

  /// How many characters a text may have.
  final int? most;

  /// The operation an OperationNotGranted refusal names, as this description names it.
  final String? operation;

  Map<String, Object?> toJson() => {
    'project': ?project,
    'story': ?story,
    'issue': ?issue,
    'repository': ?repository,
    'branch': ?branch,
    'save': ?save,
    'address': ?address,
    'right': ?right,
    'directory': ?directory,
    'item': ?item,
    'attachment': ?attachment,
    'contentType': ?contentType,
    'allowed': ?allowed,
    'limit': ?limit,
    'uploaded': ?uploaded,
    'line': ?line,
    'text': ?text,
    'warnings': ?warnings,
    'changed': ?changed,
    if (items case final v1?) 'items': [for (final e2 in v1) e2.toJson()],
    'missing': ?missing,
    'field': ?field,
    'from': ?from,
    'to': ?to,
    'read': ?read,
    'total': ?total,
    'since': ?since,
    'retryAfter': ?retryAfter,
    'nothingSaved': ?nothingSaved,
    'until': ?until,
    'reason': ?reason,
    'issues': ?issues,
    'pushed': ?pushed,
    'failed': ?failed,
    'detail': ?detail,
    'faults': ?faults,
    'part': ?part,
    'fault': ?fault,
    'found': ?found,
    'key': ?key,
    'position': ?position,
    'expected': ?expected,
    'view': ?view,
    'views': ?views,
    'column': ?column,
    'columns': ?columns,
    'characters': ?characters,
    'most': ?most,
    'operation': ?operation,
  };

  @override
  String toString() =>
      'TrackerProblemParameters(project, story, issue, repository, branch, save, address, right, directory, item, attachment, contentType, allowed, limit, uploaded, line, text, warnings, changed, items, missing, field, from, to, read, total, since, retryAfter, nothingSaved, until, reason, issues, pushed, failed, detail, faults, part, fault, found, key, position, expected, view, views, column, columns, characters, most, operation)';
}

/// The known words; a later version may add one.
abstract final class TrackerProblemParametersFault {
  static const heading = 'HEADING';
  static const lead = 'LEAD';
  static const blankLine = 'BLANK_LINE';
  static const codeBlock = 'CODE_BLOCK';
  static const htmlComment = 'HTML_COMMENT';
  static const openBlock = 'OPEN_BLOCK';
  static const length = 'LENGTH';
  static const sections = 'SECTIONS';

  static const values = [heading, lead, blankLine, codeBlock, htmlComment, openBlock, length, sections];
}

/// An open issue of one of the project's repositories that is no item of the project. Its title is the tracker's text,
/// shown as plain text.
final class UnlistedIssue {
  const UnlistedIssue({
    required this.version,
    required this.id,
    required this.repository,
    required this.title,
    required this.kind,
    required this.link,
    this.author,
    this.authorAssociation,
  });

  factory UnlistedIssue.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return UnlistedIssue(
      version: members.required('version', Members.text),
      id: members.required('id', Members.text),
      repository: members.required('repository', Members.text),
      title: members.required('title', Members.text),
      kind: members.required('kind', Members.text),
      link: members.required('link', Members.text),
      author: members.optional('author', Members.text),
      authorAssociation: members.optional('authorAssociation', Members.text),
    );
  }

  final String version;

  final String id;

  final String repository;

  final String title;

  /// An open name of what the issue is; a window shows a kind it does not know as an issue. Known kinds are story, when
  /// the tracker's issue type is Story and the issue is in the project's own repository, and issue otherwise.
  final String kind;

  /// The issue's page on the tracker, as the tracker gives it.
  final String link;

  /// The login of the account that opened the issue, shown as plain text; left out when the tracker named none of a
  /// login's form, as for an account the tracker no longer holds; the window then shows no author.
  final String? author;

  /// How that account stands to the issue's repository, in the words of the Issues contract's Standing, whatever the
  /// tracker calls it, shown as plain text; left out when the tracker told none; the window then shows none.
  ///
  /// One of [UnlistedIssueAuthorAssociation], or a word this code does not know.
  final String? authorAssociation;

  Map<String, Object?> toJson() => {
    'version': version,
    'id': id,
    'repository': repository,
    'title': title,
    'kind': kind,
    'link': link,
    'author': ?author,
    'authorAssociation': ?authorAssociation,
  };

  @override
  String toString() => 'UnlistedIssue(version, id, repository, title, kind, link, author, authorAssociation)';
}

/// The known words; a later version may add one.
abstract final class UnlistedIssueAuthorAssociation {
  static const owner = 'owner';
  static const member = 'member';
  static const collaborator = 'collaborator';
  static const contributor = 'contributor';
  static const none = 'none';

  static const values = [owner, member, collaborator, contributor, none];
}

/// An issue an issue of the board waits on that the board does not hold.
final class Wait {
  const Wait({required this.reference, required this.done, required this.link});

  factory Wait.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Wait(
      reference: members.nullable('reference', Members.text),
      done: members.nullable('done', Members.flag),
      link: members.nullable('link', Members.text),
    );
  }

  /// The issue's id as the tracker names it, which for one outside the project may hold a `/`, such as
  /// `other-org/elsewhere#7`; or null when the tracker names a blocker the person's login cannot read.
  final String? reference;

  /// Whether it is done; null when it could not be read, which holds the issue back as not done.
  final bool? done;

  /// Where a person reads it on the tracker, or null when not known.
  final String? link;

  Map<String, Object?> toJson() => {'reference': reference, 'done': done, 'link': link};

  @override
  String toString() => 'Wait(reference, done, link)';
}

/// One finding of the plan's watch.
final class WatchFinding {
  const WatchFinding({
    required this.finding,
    required this.issue,
    this.task,
    required this.measured,
    required this.bound,
  });

  factory WatchFinding.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchFinding(
      finding: members.required('finding', Members.text),
      issue: members.required('issue', Members.text),
      task: members.optional('task', Members.text),
      measured: members.required('measured', Members.whole),
      bound: members.required('bound', Members.whole),
    );
  }

  /// STALLED: no sign of work for longer than the estimate times the factor. ROUNDS_EXCEEDED: the reading rounds are
  /// used up. STARTS_REFUSED: a start was refused as often as the bound says.
  ///
  /// One of [WatchFindingFinding], or a word this code does not know.
  final String finding;

  final String issue;

  /// The task at work it is about; absent where none is, always for STARTS_REFUSED.
  final String? task;

  /// What was counted: minutes without a sign of work, rounds or refused starts.
  final int measured;

  /// The bound it passed or reached, in the same unit.
  final int bound;

  Map<String, Object?> toJson() => {
    'finding': finding,
    'issue': issue,
    'task': ?task,
    'measured': measured,
    'bound': bound,
  };

  @override
  String toString() => 'WatchFinding(finding, issue, task, measured, bound)';
}

/// The known words; a later version may add one.
abstract final class WatchFindingFinding {
  static const stalled = 'STALLED';
  static const roundsExceeded = 'ROUNDS_EXCEEDED';
  static const startsRefused = 'STARTS_REFUSED';

  static const values = [stalled, roundsExceeded, startsRefused];
}

/// One task of the plan at work.
final class WatchedTask {
  const WatchedTask({
    required this.task,
    required this.issues,
    required this.lastSign,
    required this.noEstimate,
    required this.mark,
  });

  factory WatchedTask.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WatchedTask(
      task: members.required('task', Members.text),
      issues: members.required('issues', Members.listOf(Members.text)),
      lastSign: members.required('lastSign', Members.text),
      noEstimate: members.required('noEstimate', Members.flag),
      mark: members.required('mark', Members.text),
    );
  }

  final String task;

  final List<String> issues;

  /// The last sign of its work, as the planner knows it.
  final String lastSign;

  /// Whether STALLED cannot be told of the task, as an issue of it has no estimate.
  final bool noEstimate;

  /// What a report of this task sends back as `seen`.
  final String mark;

  Map<String, Object?> toJson() => {
    'task': task,
    'issues': issues,
    'lastSign': lastSign,
    'noEstimate': noEstimate,
    'mark': mark,
  };

  @override
  String toString() => 'WatchedTask(task, issues, lastSign, noEstimate, mark)';
}

/// What the runs of a project are or changed, as the event `work` of the stream carries it, read with the board at
/// `revision` or, for a change of a run or the rules alone, with the board told last. Frame 0 is whole: it replaces all
/// work held, a story or issue it leaves out has none, and an absent `plan` means that none runs. The first on each
/// connection is frame 0, and so is one that no change can express: one with `unavailable`, the first after it, and one
/// whose running plan went away. Each other frame follows the one before by one and tells what changed: `stories` and
/// `issues` replace the work of each id they name, the removed lists name those that have none any more, and an absent
/// member left the work held as it was; a frame with none of them moves only `revision`. `rules` is told in each frame
/// 0 and when it changed, also with `unavailable`. A frame that does not follow the one held is not applied: reconnect
/// instead. A frame with `unavailable` tells that the work record cannot be read: all work and the running plan are
/// unknown, never none, until the next frame 0 without it.
final class WorkFrame {
  const WorkFrame({
    required this.frame,
    required this.revision,
    this.generation,
    this.unavailable,
    this.stories,
    this.removedStories,
    this.issues,
    this.removedIssues,
    this.plan,
    this.installation,
    this.rules,
  });

  factory WorkFrame.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkFrame(
      frame: members.required('frame', Members.whole),
      revision: members.required('revision', Members.text),
      generation: members.optional('generation', Members.whole),
      unavailable: members.optional('unavailable', Members.text),
      stories: members.optional('stories', Members.listOf(StoryWork.fromJson)),
      removedStories: members.optional('removedStories', Members.listOf(Members.text)),
      issues: members.optional('issues', Members.listOf(IssueWork.fromJson)),
      removedIssues: members.optional('removedIssues', Members.listOf(Members.text)),
      plan: members.optional('plan', Members.text),
      installation: members.optional('installation', Installation.fromJson),
      rules: members.optional('rules', Members.text),
    );
  }

  final int frame;

  /// The revision of the board the work was read with.
  final String revision;

  /// The work record's generation the work was read at; absent with `unavailable`. A generation that moved while
  /// nothing here changed sends no frame.
  final int? generation;

  /// Why the work record cannot be read; absent while it can.
  final String? unavailable;

  /// Each story whose recorded run is new or changed, by story; in frame 0 each with one.
  final List<StoryWork>? stories;

  /// The stories that have no recorded run any more.
  final List<String>? removedStories;

  /// Each issue whose work is new or changed, by issue; in frame 0 each with any.
  final List<IssueWork>? issues;

  /// The issues that have no work any more.
  final List<String>? removedIssues;

  /// The id of the project's newest running plan, in frame 0 and when another one runs.
  final String? plan;

  /// This computer's installation, in frame 0 and when it changed.
  final Installation? installation;

  /// A digest of the work rules as read, in frame 0 and when it changed; `getWorkRules` is read anew only when it
  /// differs from the one held. Absent in frame 0 when the rules could not be read.
  final String? rules;

  Map<String, Object?> toJson() => {
    'frame': frame,
    'revision': revision,
    'generation': ?generation,
    'unavailable': ?unavailable,
    if (stories case final v1?) 'stories': [for (final e2 in v1) e2.toJson()],
    'removedStories': ?removedStories,
    if (issues case final v1?) 'issues': [for (final e2 in v1) e2.toJson()],
    'removedIssues': ?removedIssues,
    'plan': ?plan,
    'installation': ?installation?.toJson(),
    'rules': ?rules,
  };

  @override
  String toString() =>
      'WorkFrame(frame, revision, generation, unavailable, stories, removedStories, issues, removedIssues, plan, installation, rules)';
}

/// How work is done in a working state.
final class WorkRule {
  const WorkRule({
    required this.state,
    required this.from,
    required this.done,
    required this.then,
    required this.blocked,
    required this.per,
    required this.modes,
    required this.order,
    required this.models,
    this.result,
  });

  factory WorkRule.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkRule(
      state: members.required('state', Members.text),
      from: members.required('from', Members.listOf(Members.text)),
      done: members.required('done', Members.text),
      then: members.nullable('then', Members.text),
      blocked: members.nullable('blocked', Members.text),
      per: members.required('per', Members.text),
      modes: members.required('modes', Members.listOf(Members.text)),
      order: members.required('order', Members.text),
      models: members.required('models', Members.mapOf(Members.text)),
      result: members.optional('result', Members.text),
    );
  }

  /// The working state.
  final String state;

  /// The states work may start from.
  final List<String> from;

  /// The state a story or issue reaches when the work is done.
  final String done;

  /// The state that follows the done state, or null when none does.
  final String? then;

  /// The state a blocked work goes to, or null when none is named.
  final String? blocked;

  /// Whether one task works the whole story or one each repository.
  ///
  /// One of [WorkRulePer], or a word this code does not know.
  final String per;

  /// The ways the work may run, such as SHELL, AGENT or UNATTENDED.
  final List<String> modes;

  /// The work order given to the task.
  final String order;

  /// The model for each agent, in order of preference.
  final Map<String, String> models;

  /// What the work results in, where the rule names it: ANALYSIS or ESTIMATE, for which a start makes an analysis in
  /// place of tasks, or READINESS, a check a task makes; absent for a rule that names none.
  ///
  /// One of [WorkRuleResult], or a word this code does not know.
  final String? result;

  Map<String, Object?> toJson() => {
    'state': state,
    'from': from,
    'done': done,
    'then': then,
    'blocked': blocked,
    'per': per,
    'modes': modes,
    'order': order,
    'models': models,
    'result': ?result,
  };

  @override
  String toString() => 'WorkRule(state, from, done, then, blocked, per, modes, order, models, result)';
}

/// The known words; a later version may add one.
abstract final class WorkRulePer {
  static const story = 'story';
  static const repository = 'repository';

  static const values = [story, repository];
}

/// The known words; a later version may add one.
abstract final class WorkRuleResult {
  static const analysis = 'ANALYSIS';
  static const estimate = 'ESTIMATE';
  static const readiness = 'READINESS';

  static const values = [analysis, estimate, readiness];
}

/// How work is done in the project's working states.
final class WorkRules {
  const WorkRules({required this.rules, required this.faults});

  factory WorkRules.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkRules(
      rules: members.required('rules', Members.listOf(WorkRule.fromJson)),
      faults: members.required('faults', Members.listOf(Members.text)),
    );
  }

  /// The sound work rules, in the order of the project's file.
  final List<WorkRule> rules;

  /// What was found wrong reading the work rules, in the planner's words; a rule at fault is left out of `rules`, and
  /// the board is shown and changed without it.
  final List<String> faults;

  Map<String, Object?> toJson() => {
    'rules': [for (final e1 in rules) e1.toJson()],
    'faults': faults,
  };

  @override
  String toString() => 'WorkRules(rules, faults)';
}

/// The known words; a later version may add one.
abstract final class Worker {
  static const agent = 'AGENT';
  static const manual = 'MANUAL';

  static const values = [agent, manual];
}

/// An issue's new worker, with the versions seen; its target is the issue. No other member is taken.
final class WorkerRequest {
  const WorkerRequest({this.requestKey, required this.worker, required this.seen});

  factory WorkerRequest.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkerRequest(
      requestKey: members.optional('requestKey', Members.text),
      worker: members.required('worker', Members.text),
      seen: members.required('seen', Members.mapOf(Members.text)),
    );
  }

  final String? requestKey;

  /// One of [Worker], or a word this code does not know.
  final String worker;

  final Map<String, String> seen;

  Map<String, Object?> toJson() => {'requestKey': ?requestKey, 'worker': worker, 'seen': seen};

  @override
  String toString() => 'WorkerRequest(requestKey, worker, seen)';
}

/// The board's revision after the save and the new versions of what it changed.
final class WorkerSaved {
  const WorkerSaved({required this.revision, required this.versions});

  factory WorkerSaved.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return WorkerSaved(
      revision: members.required('revision', Members.text),
      versions: members.required('versions', Members.mapOf(Members.text)),
    );
  }

  final String revision;

  final Map<String, String> versions;

  Map<String, Object?> toJson() => {'revision': revision, 'versions': versions};

  @override
  String toString() => 'WorkerSaved(revision, versions)';
}

/// A project's workflow.
final class Workflow {
  const Workflow({
    required this.revision,
    required this.confirmedAt,
    this.lookFailure,
    required this.tracker,
    required this.states,
    required this.phases,
    required this.faults,
    required this.reasons,
  });

  factory Workflow.fromJson(Object? document, [String place = '']) {
    final members = Members.of(document, place);
    return Workflow(
      revision: members.required('revision', Members.text),
      confirmedAt: members.nullable('confirmedAt', Members.text),
      lookFailure: members.optional('lookFailure', LookFailure.fromJson),
      tracker: members.required('tracker', Tracker.fromJson),
      states: members.required('states', Members.listOf(State.fromJson)),
      phases: members.required('phases', Members.listOf(Phase.fromJson)),
      faults: members.required('faults', Members.listOf(Members.text)),
      reasons: members.required('reasons', Members.flag),
    );
  }

  final String revision;

  /// As the Board's confirmedAt, at the time of this read.
  final String? confirmedAt;

  final LookFailure? lookFailure;

  final Tracker tracker;

  /// The states in workflow order.
  final List<State> states;

  /// The board's columns in order.
  final List<Phase> phases;

  /// What was found wrong reading the workflow, and each story, issue or reference left out because it could not be
  /// read, in the planner's words. The rest of the board is answered.
  final List<String> faults;

  /// Whether the store keeps a move's `reason` with the item it closes; a window offers the reason only when true and
  /// reads an answer without it as false.
  final bool reasons;

  Map<String, Object?> toJson() => {
    'revision': revision,
    'confirmedAt': confirmedAt,
    'lookFailure': ?lookFailure?.toJson(),
    'tracker': tracker.toJson(),
    'states': [for (final e1 in states) e1.toJson()],
    'phases': [for (final e1 in phases) e1.toJson()],
    'faults': faults,
    'reasons': reasons,
  };

  @override
  String toString() => 'Workflow(revision, confirmedAt, lookFailure, tracker, states, phases, faults, reasons)';
}
