package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.AgentEnded;
import org.fuin.porelo.contracts.daemon.common.Authorization;
import org.fuin.porelo.contracts.daemon.common.Build;
import org.fuin.porelo.contracts.daemon.common.HandedFile;
import org.fuin.porelo.contracts.daemon.common.Landed;
import org.fuin.porelo.contracts.daemon.common.MadeCheckout;
import org.fuin.porelo.contracts.daemon.common.MissingCredential;
import org.fuin.porelo.contracts.daemon.common.ParameterValue;
import org.fuin.porelo.contracts.daemon.common.Place;
import org.fuin.porelo.contracts.daemon.common.TaskEnded;
import org.fuin.porelo.contracts.daemon.common.TaskResult;
import org.fuin.porelo.contracts.daemon.common.TaskSource;
import org.fuin.porelo.contracts.daemon.common.ToolGrant;
import org.jspecify.annotations.Nullable;

/**
 * One task on this machine, running or not.
 *
 * <p>A task is a container plus the helpers Porelo started beside it. Both halves matter: a
 * container that is up with no helpers has lost its gate or its clearance watcher, and is not the
 * same thing as a healthy task.
 *
 * @param name Container name, which is what every other method takes as its task parameter.
 * @param project Project the task belongs to, or "" when nothing recorded it.
 * @param repository Which of the project's repositories this task works on. "" for a container
 *     created before repositories existed. That is a task on the project's own repository - the
 *     only one there was - and is to be rendered as such, NOT as "unknown". A task works on exactly
 *     one repository, fixed when the task was created. Carry it over when offering to start a
 *     stopped task again, and pass it back as Start's 'repository'.
 * @param commit The commit this task's configuration was verified at, or "" when nothing verified
 *     it. A task of an organization's project runs against the file its start judged, and that file
 *     moves on. "What was this task actually running under" is asked after something went wrong, so
 *     it is kept with the task rather than read back out of the project.
 * @param securityClass offline, guarded or online - or "" when nothing recorded it.
 * @param runtime The runtime its container runs under. Absent, nothing recorded it: the runtime is
 *     not known, and the task counts as weaker.
 * @param lacks The protections this task does not have, in the words Describe explains, as its last
 *     start recorded them: not what the machine keeps now. It is there whenever runtime is, for
 *     every runtime: a standard task that no security label confines names security_label. Empty,
 *     the task lacks none. Absent, nothing is known, which is never read as lacking none. gate is
 *     named where the task has work to hand on and no gate holds it. A task with none to hand on,
 *     as workspace says (none, readOnly, allRepositories), does not name it.
 * @param weaker Whether this task runs with less protection than Porelo's own. True when its
 *     runtime or what it lacks is not known, or when it lacks egress_enforced, credentials_outside
 *     or gate; false otherwise, also where only security_label is missing. The daemon says it, and
 *     a client keeps no rule of its own. Absent, it reads as true.
 * @param state "done" when activity is DONE; otherwise the container runtime's own words, such as
 *     "Up 4 minutes" or "Exited (143) 2 seconds ago". Use activity for the work and running for the
 *     container; a running container can hold completed work. Other free text is not parsed.
 * @param running Whether the runtime says it is up.
 * @param helpers How many recorded helper processes are alive.
 * @param agent Agent running in it, by the name Agents reports. "" when it has none, or when the
 *     task was started by a Porelo that did not record it.
 * @param provider The model provider its agent was brokered to, by the name Providers reports. ""
 *     when it was brokered to none, or when the task was started by a Porelo that did not record
 *     it.
 * @param model The model its agent runs on, as its start settled it: the start's own, else the
 *     repository's porelo.yml's for its provider, else project.yml's. "" for the agent's own
 *     default. A task brought back keeps it.
 * @param modelLabel What a person is shown for the model, as the file that named it gives it. ""
 *     when it gives none, and for a model the start named.
 * @param modelFrom Where the model came from: "start", "repository", "project", or "agent" when
 *     nothing named one and the agent runs on its own default. A task started before it was
 *     recorded reads "start" where it has a model and "agent" where it has none. "" when nothing
 *     recorded the task.
 * @param effort The reasoning effort its agent was started with, as Start took it: one of the
 *     agent's efforts. Absent when the start named none, and the agent runs on its own. A task
 *     brought back keeps it.
 * @param conversation The conversation of its project it takes part in, as its start named it, kept
 *     through a restart and a bring-back. Absent for a standalone task, which no peer and no person
 *     reaches through a chat.
 * @param mode How somebody is meant to be involved: SHELL, AGENT or UNATTENDED, spelled as Mode
 *     spells them. A string rather than the Mode type because it has a fourth state the type does
 *     not: "" for a task started before this field existed, where nothing recorded one and
 *     inventing an answer would be worse than admitting there is none.
 * @param noAgent Whether the task was started without an agent (Start.noAgent): its agent is "" and
 *     its mode SHELL, and no agent can be started in it.
 * @param prompt What an unattended task was asked to do, or the first turn an attended task was
 *     started with. Kept after it has finished, because "what was this asked to do" is a question
 *     people have about a task that is over. "" for a shell, and for an attended task started
 *     without one.
 * @param branch Ref its work goes to, such as refs/porelo/incoming/shell. "" when it has no gate.
 * @param forgeBranch The branch its work carries beyond the gate, as its start settled it (Start's
 *     branch): what an online task's push arrives as at the forge, and where a guarded task's
 *     approval goes by default in a project with a branch block. porelo/&lt;task&gt; for a task
 *     started before it was recorded; "" when it has no gate.
 * @param minutes The time limit in minutes its last unattended run was given (Start's minutes,
 *     default 30). 0 for an attended session, which has none, and for a task whose run predates
 *     this field.
 * @param landed Where its reviewed work landed, one entry per branch, readable by a task started
 *     with readLanded naming it. [] while its work waits at the gate, where only a task started at
 *     exactly that push (Start's place.gatePush) sees it, and for a task that never landed
 *     anything.
 * @param certified Whether its commits are signed by a key of its own, certified at its start by a
 *     key that certifies the project's tasks, as TaskCertificates says, and judged at its gate when
 *     they arrive. false for a task whose starter's agent held no such key, and for every task
 *     started before this field existed.
 * @param certifiedUntil When its current certificate ends, ISO-8601 in UTC, renewed by 'porelo task
 *     certify'. "" when it has none, or for a task started before this field existed.
 * @param certificateMeantToEnd Whether its work is meant to end with its current certificate, at
 *     certifiedUntil, so that nobody need be asked to renew it. true only where its start said so
 *     with certificateMeantToEnd and that certificate is still the one its key was released with;
 *     false once it was certified anew, and for every other task. A key certified ahead does not
 *     make it true: such a task can still be at work when its certificate ends.
 * @param verified Whether the file of its project was verified: false where nothing verified it
 *     (commit is ""), true for the project default, which has no file to verify. With certified it
 *     is the task's mark, shown wherever the task is: certified false is "unsigned", verified false
 *     is "unverified". Absent from a daemon before this field, which is never read as true.
 * @param since When the container's current state began, ISO-8601: a running task since it started,
 *     a stopped one since it exited. "" when the runtime could not say - a container that was
 *     created and never started has no honest answer. This is what "idle for forty minutes" is
 *     arithmetic on; state is not.
 * @param activity What the work is doing. A recorded done declaration applies only to stopped or
 *     IDLE work; WORKING, WAITING, AT_REST, UNKNOWN and ENDED keep their meaning. The declaration
 *     stays until a start.
 * @param lastWrote Last modification time of task.log, as an ISO-8601 instant; "" without a
 *     readable log. Ask Tail(last: 1) for the last line when showing it. This timestamp alone does
 *     not change Watch.
 * @param inboxWaiting Number of .json files in the host-side inbox/new, 0 without a readable
 *     mailbox. Reported for running, ended and stopped tasks alike; a change does change Watch.
 * @param agentEnded How its agent's run ended: while activity is ENDED, and for a stopped task
 *     whose container stopped with its run (activity DEAD). Absent while it runs, and for an agent
 *     that does not read its own end.
 * @param endedBy What ended the task's last run, where Porelo knows it was none of the agent's
 *     doing; for an attended task, what ended its agent's session. Absent, nothing is known, which
 *     never says that memory was not the reason. It stands until the task's next run begins, and
 *     through a restart of porelod. agentEnded.error, where the task has an agentEnded, says the
 *     same in words for a person; endedBy is for a client that acts on it. An end at the time limit
 *     has no word here: agentEnded.limit says it, and stays false for an end by memory.
 * @param helpersEnded The recorded helpers that are not running and whose end Porelo knows to be
 *     for want of memory, in the order they are recorded in. Absent, never empty, when nothing is
 *     known, which never says that every helper is well or that memory was not the reason. An entry
 *     goes once its helper runs again, and all go with the task's next start; a stopped task keeps
 *     them. The helper that follows the builds is never among them: buildProblem says in words that
 *     it ended while the task runs.
 * @param ended The task's declaration, else FAILED when agentEnded.finished is false, else absent.
 *     A declaration from before outcomes reads as DONE with why "" and the mark's modification
 *     time. This does not change activity: only a declared DONE can give stopped or IDLE work
 *     activity DONE.
 * @param result What was taken of the file it hands back, the same as agentEnded.result, and also
 *     for a task whose agent did not end on its own: after Done, a stop or a prompt run. Absent for
 *     a task started without Start's result, and while nothing was taken.
 * @param reports The sequence number of the task's last report, 0 before its first; it changes when
 *     a report arrives, so Watch sends the row again. Reports answers the reports themselves.
 * @param workspace The kind of workspace Porelo recorded for the task, so a reader derives nothing:
 *     own (its own branch and a gate), foreign (another task's push or pull request, frozen; read
 *     only but for push at a pull request in 'default'), readOnly (one repository under /workspace/
 *     read only, no gate), allRepositories (every repository read only, no gate) or none (an empty
 *     directory, no gate).
 * @param waitingFor What it is waiting to be told: a clearance question, or review while its work
 *     is on the gate's waiting list. A passed online push supplies no review reason. "" for a
 *     stopped task.
 * @param clearance What this task does with a blocked connection: "prompt", "allow", "deny" or
 *     "off" - the value Start was given. "" when nothing recorded it, which is every task started
 *     before this field existed. "off" is the one to mark wherever the task appears: nobody is
 *     asked, while the firewall stays loaded and still closes every address nobody allowed. It is a
 *     state somebody chose, and an interface that shows it like any other run is hiding the choice.
 * @param label A changeable caption somebody gave this task. "" when nobody has, which is every
 *     task by default and is a normal state rather than a gap. BESIDE the name, never instead of
 *     it: 'name' is what every other method takes and what somebody types into porelo at the
 *     machine, so a row that showed only this would make the interface and the command line
 *     disagree about what a thing is called. Absent and empty are deliberately the same state.
 * @param callerKey The key Start's callerKey gave this task, as given; "" when its start was given
 *     none. The caller's own and opaque to porelo: never shown as a caption, never changed by
 *     Label, kept by a resume and through a restart of the caller, the daemon and the machine, and
 *     carried by a task whose start failed once its container was made.
 * @param afterRestart What became of the task after a restart of the host took it down; absent for
 *     a task no restart took. HELD: interrupted, waiting for the person's Go on (LiftStartsHold).
 *     WAITING: Go on was given and it waits for something named in afterRestartWhy (the vault's
 *     unlock, another hold). BACK: brought back by Go on, its session continued. NOT_BACK: it
 *     cannot come back by itself, afterRestartWhy says why; the person's own start is the way.
 *     PERSON: a task a person drove, which waits for the person to open it. Kept through a restart
 *     of porelod.
 * @param afterRestartWhy Why a task is WAITING or NOT_BACK, in words for the person; absent
 *     otherwise.
 * @param recordUpdatedAt When its work record was last written, as TaskRecord.updatedAt, so Watch
 *     sends the row again once a run's end, a stop or a removal is in the record. Absent without a
 *     record, and where the record cannot be read.
 * @param waiting Whether this task's own work is on the gate's waiting list, using its recorded
 *     class. 1 when its recorded ref waits for review, 0 otherwise. An online task's ordinary push
 *     passes on at once. Rescued refs remain in the gate's queue; a name suffix alone does not link
 *     a task. Answered here rather than left to a join, because there is no join to make: 'name' is
 *     a CONTAINER name (porelo-&lt;project&gt;_&lt;task&gt;, or porelo_&lt;task&gt; in project
 *     porelo, for a new task, the older forms for one made before), PendingPush.name is a TASK
 *     name, and several containers over time share one ref. Anything lined up from the two would be
 *     right for at most one of them and silently wrong for the rest.
 * @param task Name within the project, which is what Start takes. 'name' is the container it
 *     produced. Carried rather than derived: an interface must not cut a prefix off 'name' to get
 *     it, because the two are related only by a rule Porelo owns and may change - it changed in
 *     this release. "" for a container from before this field existed, where nothing recorded one.
 * @param short_ The same name within the project, under the name the rows of other clients read; ""
 *     as for task.
 * @param named The name the task's start was given by the person or the task that started it; ""
 *     when the start took its name from the repository, numbered it, or was made before this field
 *     existed.
 * @param display What a client shows for the task: the display its start was given, else named,
 *     else short, else the container name. Never what a method takes - that is name - and two
 *     tasks, also of one project, can show the same one.
 * @param startAction What Start would do to this task, without doing it.
 * @param startDetail Which refusal, when startAction is one: the StartOutcome value for NOT_READY,
 *     the task a SUPERSEDED_NAME belonged to, free text otherwise. For RESUME, "" - or, for a task
 *     the machine's restart took down, "the machine restarted; starting it brings it back whole",
 *     so an interface can say why it is down without reading a boot log. For one started with a
 *     prompt and left to run, "the machine's restart interrupted its run; it stays stopped with its
 *     session kept, and its next start continues it": nothing starts it on its own. "" otherwise.
 * @param phase What this task is doing that takes minutes and has no other visible sign, such as
 *     "building". "" when it is in none. Here rather than only in Start's stream, because a stream
 *     is seen only by the call that started it. A window opened a minute later, or a second machine
 *     watching the same daemon, would otherwise see a task with nothing behind it. The output
 *     itself is read with Tail.
 * @param screen Whether the agent's own screen shows it waiting for a person - DERIVED from a rule
 *     the agent's package declares, read from the screen tmux draws in an attached task. Never
 *     observed, and kept apart from activity and waitingFor, which are: render it as a reading, not
 *     a fact. WAITING a declared rule matched NOT_WAITING the agent declares rules and none matched
 *     - quiet is not waiting UNDECLARED the agent declares nothing for its screen, so nothing can
 *     be said. Not NOT_WAITING: "this agent cannot tell us" is honest, "not waiting" would not be
 *     UNSEEN nothing here can see its screen: not attached, not running, or a pager is over it
 * @param screenWaitingFor What it waits for, when the rule that matched says. "" otherwise.
 * @param screenUnproven The agent declares rules, its screen has been read for a day, and none has
 *     ever matched: more likely a declaration its current version no longer fits than an agent that
 *     never waits.
 * @param lastMessage What its last unattended run said last, from the run's own records, where the
 *     agent declares which record that is. Observed, not derived. "" when it does not say, or said
 *     nothing yet. The run's next start replaces it.
 * @param asked Whether that last message put something to the person. DERIVED, and three-valued on
 *     purpose: CANNOT_SAY is what every agent answers until one can declare that it stopped to ask
 *     - a run that ended with a question looks exactly like one that finished.
 * @param askedFrom Where asked came from: "declared" for a rule the agent declares, "" for none.
 * @param session The session its agent was running, recorded where the agent declares how to name
 *     one - from an unattended run's records, or an attached agent's own session files when the
 *     task stops. Starting the task again continues it, and says so. "" when none is recorded: the
 *     next start is a fresh session. An identifier, not a credential; gone when the task is
 *     removed.
 * @param sessionContinued Whether the task's last start, an unattended run's or an attached one's,
 *     continued a recorded session: false for a fresh one, an agent that names no session, or a
 *     task not started since.
 * @param credentials What this task was given beyond its agent's own credential, from the project
 *     and its run: a vault entry's name to the destination it is for. Names only, never a token.
 * @param grants For each of those credentials a person granted: who and when, as it stood when the
 *     task started - the person this task acts as. Empty when none is a grant.
 * @param parameters The values it was started with, by the name project.yml declares under
 *     'parameters:', each with where it came from. Fixed for the task's life, as its environment
 *     is. Empty when it was started with none.
 * @param run The container this task is: the id Porelo recorded when it was created. A task's name
 *     is the next free one in its project, so after a remove a later task can carry the same name;
 *     HandIns tells their records apart by this. "" for a task with none recorded.
 * @param handInLimit The bytes one file handed to this task may have: the project's limits.hand_in
 *     when it started (64 MiB unless the project file says otherwise), fixed for the task's life
 *     like its other limits. A client refuses a larger file before reading it; HandIn refuses it
 *     too, as FileTooLarge.
 * @param takeOutLimit The bytes one file taken out of this task may have: the project's
 *     limits.take_out when the task was made (64 MiB unless the project file says otherwise, and
 *     for a task made before the setting), fixed for the task's life. A client refuses a larger
 *     file before it asks for a part; TakeOut refuses it too, as FileTooLarge.
 * @param hostDirectory The directory of the host that is mounted into this task. An empty path says
 *     that the task has none. Absent, the daemon cannot say: the task's record cannot be read, or
 *     the daemon is older than 1.16. From a daemon that offers HostDirectory, a client about to
 *     remove a task and make it anew takes absent as not known, never as none, and removes nothing.
 *     A daemon that does not offer it mounts none.
 * @param files What is in /porelo/files now, as this run was handed it, oldest first. Empty when
 *     nothing was.
 * @param builds What the builds of this run's pushes did, the newest push first, each with its
 *     newest verdict. Empty outside an online project that names a forge under builds, and before
 *     the first push. A helper on the host follows every commit the task pushes; the task asks for
 *     nothing and holds no forge credential.
 * @param buildReader The forge whose builds of this task's pushes are followed, as the project
 *     names it under builds.forge ("forge-a"); "" when the project names none, or the task is not
 *     online. With builds empty and buildProblem empty, it means no push yet.
 * @param buildProblem Why the named reader does not follow them: not installed, would not start,
 *     speaks another version of the build protocol, the task's launch stopped before the helper
 *     that follows them, or that helper ended while the task runs. "" while it follows them, and
 *     when buildReader is "". What goes wrong while it follows - a rate limit, a refused
 *     credential, the vault shut - is each Build's detail instead.
 * @param buildsCredential Set when this start follows no builds because the host's configured vault
 *     entry is absent. The sentence remains in buildProblem; afterStore is "restart", even once the
 *     entry is stored.
 * @param rights The rights the task's start recorded, written out: a start that named none shows
 *     the default set at own work and [] for a task that only reads or has no workspace.
 * @param toolGrants What the task may call of the services and outside MCP servers of its project,
 *     as its start recorded it, written out: a start that named none shows what it took. [] for a
 *     task that may call nothing.
 * @param readLanded The tasks whose landed work it reads, as its start recorded them; [] for none.
 * @param projectServices Whether it has the project's services, as its start recorded it.
 * @param place Where the task's current or last run works, as Start's place took it. A start that
 *     named none works at the task's own gate push, which is then given here. Absent for a task
 *     without a gate.
 * @param pullRequestNumber The number of the pull request place names, as its forge's adapter
 *     answered it. Absent for any other place, and where the adapter did not say it.
 * @param held How many of the task's items, over its runs and places, wait for the owner account's
 *     decision: as many as HeldItems of Gate lists for it, the released ones that did not arrive
 *     included. Absent while the task's hold journal cannot be read; the daemon's log and `porelo
 *     doctor` name it.
 * @param heldRevision Changes with every change of what HeldItems of Gate lists for this task: an
 *     item added, decided, edited, lapsed, or released and come back, also when it comes back as it
 *     was; it never returns to an earlier value. It may change while the list stays the same, as
 *     when an item is being sent. Opaque: a client compares it for equality alone and reads
 *     HeldItems again when it differs. Absent when held is.
 * @param sources The repositories its checkout holds as subtrees, by directory, as its start
 *     recorded them. Empty for a task on one repository without subtrees, whose builds are in
 *     builds alone.
 * @param built Whether the work counts as built, over the pushed sources and the checkout's own
 *     repository where it has builds: success only once each one's newest verdict is, failure when
 *     any is failure or cancelled, else pending. A source without changes is left out, and one
 *     whose builds nothing can read, whose buildProblem says why; one the newest work did not reach
 *     is pending. Absent for a task without sources, before the first release, and where no build
 *     is followed.
 * @param checkoutMade The checkout, when Porelo made it.
 * @param view The view of the task's virtual screen. Absent: the task has none.
 */
public record Task(
        String name,
        String project,
        String repository,
        String commit,
        String securityClass,
        @Nullable String runtime,
        @Nullable List<String> lacks,
        boolean weaker,
        String state,
        boolean running,
        long helpers,
        String agent,
        String provider,
        String model,
        String modelLabel,
        String modelFrom,
        @Nullable String effort,
        @Nullable String conversation,
        String mode,
        boolean noAgent,
        String prompt,
        String branch,
        String forgeBranch,
        long minutes,
        List<Landed> landed,
        boolean certified,
        String certifiedUntil,
        boolean certificateMeantToEnd,
        @Nullable Boolean verified,
        String since,
        String activity,
        String lastWrote,
        long inboxWaiting,
        @Nullable AgentEnded agentEnded,
        @Nullable String endedBy,
        @Nullable List<HelperEnded> helpersEnded,
        @Nullable TaskEnded ended,
        @Nullable TaskResult result,
        long reports,
        String workspace,
        String waitingFor,
        String clearance,
        String label,
        String callerKey,
        @Nullable String afterRestart,
        @Nullable String afterRestartWhy,
        @Nullable String recordUpdatedAt,
        long waiting,
        String task,
        String short_,
        String named,
        String display,
        String startAction,
        String startDetail,
        String phase,
        String screen,
        String screenWaitingFor,
        boolean screenUnproven,
        String lastMessage,
        String asked,
        String askedFrom,
        String session,
        boolean sessionContinued,
        Map<String, String> credentials,
        Map<String, Authorization> grants,
        Map<String, ParameterValue> parameters,
        String run,
        long handInLimit,
        long takeOutLimit,
        @Nullable MountedDirectory hostDirectory,
        List<HandedFile> files,
        List<Build> builds,
        String buildReader,
        String buildProblem,
        @Nullable MissingCredential buildsCredential,
        List<String> rights,
        List<ToolGrant> toolGrants,
        List<String> readLanded,
        boolean projectServices,
        @Nullable Place place,
        @Nullable Long pullRequestNumber,
        @Nullable Long held,
        @Nullable String heldRevision,
        List<TaskSource> sources,
        @Nullable String built,
        @Nullable MadeCheckout checkoutMade,
        @Nullable TaskView view)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Task> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String securityClass =
                                members_.required("securityClass", Shapes.TEXT);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        final Boolean weaker =
                                Objects.requireNonNullElse(
                                        members_.optional("weaker", Shapes.TRUTH), true);
                        final String state = members_.required("state", Shapes.TEXT);
                        final Boolean running = members_.required("running", Shapes.TRUTH);
                        final Long helpers = members_.required("helpers", Shapes.WHOLE);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final String modelLabel = members_.required("modelLabel", Shapes.TEXT);
                        final String modelFrom = members_.required("modelFrom", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final String conversation = members_.optional("conversation", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Boolean noAgent = members_.required("noAgent", Shapes.TRUTH);
                        final String prompt = members_.required("prompt", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String forgeBranch = members_.required("forgeBranch", Shapes.TEXT);
                        final Long minutes = members_.required("minutes", Shapes.WHOLE);
                        final List<Landed> landed =
                                members_.required("landed", Shapes.list(Landed.SHAPE));
                        final Boolean certified = members_.required("certified", Shapes.TRUTH);
                        final String certifiedUntil =
                                members_.required("certifiedUntil", Shapes.TEXT);
                        final Boolean certificateMeantToEnd =
                                members_.required("certificateMeantToEnd", Shapes.TRUTH);
                        final Boolean verified = members_.optional("verified", Shapes.TRUTH);
                        final String since = members_.required("since", Shapes.TEXT);
                        final String activity = members_.required("activity", Shapes.TEXT);
                        final String lastWrote = members_.required("lastWrote", Shapes.TEXT);
                        final Long inboxWaiting = members_.required("inboxWaiting", Shapes.WHOLE);
                        final AgentEnded agentEnded =
                                members_.optional("agentEnded", AgentEnded.SHAPE);
                        final String endedBy = members_.optional("endedBy", Shapes.TEXT);
                        final List<HelperEnded> helpersEnded =
                                members_.optional("helpersEnded", Shapes.list(HelperEnded.SHAPE));
                        final TaskEnded ended = members_.optional("ended", TaskEnded.SHAPE);
                        final TaskResult result = members_.optional("result", TaskResult.SHAPE);
                        final Long reports = members_.required("reports", Shapes.WHOLE);
                        final String workspace = members_.required("workspace", Shapes.TEXT);
                        final String waitingFor = members_.required("waitingFor", Shapes.TEXT);
                        final String clearance = members_.required("clearance", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String callerKey = members_.required("callerKey", Shapes.TEXT);
                        final String afterRestart = members_.optional("afterRestart", Shapes.TEXT);
                        final String afterRestartWhy =
                                members_.optional("afterRestartWhy", Shapes.TEXT);
                        final String recordUpdatedAt =
                                members_.optional("recordUpdatedAt", Shapes.TEXT);
                        final Long waiting = members_.required("waiting", Shapes.WHOLE);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String short_ = members_.required("short", Shapes.TEXT);
                        final String named = members_.required("named", Shapes.TEXT);
                        final String display = members_.required("display", Shapes.TEXT);
                        final String startAction = members_.required("startAction", Shapes.TEXT);
                        final String startDetail = members_.required("startDetail", Shapes.TEXT);
                        final String phase = members_.required("phase", Shapes.TEXT);
                        final String screen = members_.required("screen", Shapes.TEXT);
                        final String screenWaitingFor =
                                members_.required("screenWaitingFor", Shapes.TEXT);
                        final Boolean screenUnproven =
                                members_.required("screenUnproven", Shapes.TRUTH);
                        final String lastMessage = members_.required("lastMessage", Shapes.TEXT);
                        final String asked = members_.required("asked", Shapes.TEXT);
                        final String askedFrom = members_.required("askedFrom", Shapes.TEXT);
                        final String session = members_.required("session", Shapes.TEXT);
                        final Boolean sessionContinued =
                                members_.required("sessionContinued", Shapes.TRUTH);
                        final Map<String, String> credentials =
                                members_.required("credentials", Shapes.map(Shapes.TEXT));
                        final Map<String, Authorization> grants =
                                members_.required("grants", Shapes.map(Authorization.SHAPE));
                        final Map<String, ParameterValue> parameters =
                                members_.required("parameters", Shapes.map(ParameterValue.SHAPE));
                        final String run = members_.required("run", Shapes.TEXT);
                        final Long handInLimit = members_.required("handInLimit", Shapes.WHOLE);
                        final Long takeOutLimit = members_.required("takeOutLimit", Shapes.WHOLE);
                        final MountedDirectory hostDirectory =
                                members_.optional("hostDirectory", MountedDirectory.SHAPE);
                        final List<HandedFile> files =
                                members_.required("files", Shapes.list(HandedFile.SHAPE));
                        final List<Build> builds =
                                members_.required("builds", Shapes.list(Build.SHAPE));
                        final String buildReader = members_.required("buildReader", Shapes.TEXT);
                        final String buildProblem = members_.required("buildProblem", Shapes.TEXT);
                        final MissingCredential buildsCredential =
                                members_.optional("buildsCredential", MissingCredential.SHAPE);
                        final List<String> rights =
                                members_.required("rights", Shapes.list(Shapes.TEXT));
                        final List<ToolGrant> toolGrants =
                                members_.required("toolGrants", Shapes.list(ToolGrant.SHAPE));
                        final List<String> readLanded =
                                members_.required("readLanded", Shapes.list(Shapes.TEXT));
                        final Boolean projectServices =
                                members_.required("projectServices", Shapes.TRUTH);
                        final Place place = members_.optional("place", Place.SHAPE);
                        final Long pullRequestNumber =
                                members_.optional("pullRequestNumber", Shapes.WHOLE);
                        final Long held = members_.optional("held", Shapes.WHOLE);
                        final String heldRevision = members_.optional("heldRevision", Shapes.TEXT);
                        final List<TaskSource> sources =
                                members_.required("sources", Shapes.list(TaskSource.SHAPE));
                        final String built = members_.optional("built", Shapes.TEXT);
                        final MadeCheckout checkoutMade =
                                members_.optional("checkoutMade", MadeCheckout.SHAPE);
                        final TaskView view = members_.optional("view", TaskView.SHAPE);
                        if (!members_.sound()
                                || name == null
                                || project == null
                                || repository == null
                                || commit == null
                                || securityClass == null
                                || state == null
                                || running == null
                                || helpers == null
                                || agent == null
                                || provider == null
                                || model == null
                                || modelLabel == null
                                || modelFrom == null
                                || mode == null
                                || noAgent == null
                                || prompt == null
                                || branch == null
                                || forgeBranch == null
                                || minutes == null
                                || landed == null
                                || certified == null
                                || certifiedUntil == null
                                || certificateMeantToEnd == null
                                || since == null
                                || activity == null
                                || lastWrote == null
                                || inboxWaiting == null
                                || reports == null
                                || workspace == null
                                || waitingFor == null
                                || clearance == null
                                || label == null
                                || callerKey == null
                                || waiting == null
                                || task == null
                                || short_ == null
                                || named == null
                                || display == null
                                || startAction == null
                                || startDetail == null
                                || phase == null
                                || screen == null
                                || screenWaitingFor == null
                                || screenUnproven == null
                                || lastMessage == null
                                || asked == null
                                || askedFrom == null
                                || session == null
                                || sessionContinued == null
                                || credentials == null
                                || grants == null
                                || parameters == null
                                || run == null
                                || handInLimit == null
                                || takeOutLimit == null
                                || files == null
                                || builds == null
                                || buildReader == null
                                || buildProblem == null
                                || rights == null
                                || toolGrants == null
                                || readLanded == null
                                || projectServices == null
                                || sources == null) {
                            return null;
                        }
                        return new Task(
                                name,
                                project,
                                repository,
                                commit,
                                securityClass,
                                runtime,
                                lacks,
                                weaker,
                                state,
                                running,
                                helpers,
                                agent,
                                provider,
                                model,
                                modelLabel,
                                modelFrom,
                                effort,
                                conversation,
                                mode,
                                noAgent,
                                prompt,
                                branch,
                                forgeBranch,
                                minutes,
                                landed,
                                certified,
                                certifiedUntil,
                                certificateMeantToEnd,
                                verified,
                                since,
                                activity,
                                lastWrote,
                                inboxWaiting,
                                agentEnded,
                                endedBy,
                                helpersEnded,
                                ended,
                                result,
                                reports,
                                workspace,
                                waitingFor,
                                clearance,
                                label,
                                callerKey,
                                afterRestart,
                                afterRestartWhy,
                                recordUpdatedAt,
                                waiting,
                                task,
                                short_,
                                named,
                                display,
                                startAction,
                                startDetail,
                                phase,
                                screen,
                                screenWaitingFor,
                                screenUnproven,
                                lastMessage,
                                asked,
                                askedFrom,
                                session,
                                sessionContinued,
                                credentials,
                                grants,
                                parameters,
                                run,
                                handInLimit,
                                takeOutLimit,
                                hostDirectory,
                                files,
                                builds,
                                buildReader,
                                buildProblem,
                                buildsCredential,
                                rights,
                                toolGrants,
                                readLanded,
                                projectServices,
                                place,
                                pullRequestNumber,
                                held,
                                heldRevision,
                                sources,
                                built,
                                checkoutMade,
                                view);
                    });

    /** Refuses a missing member and copies the lists. */
    public Task {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(securityClass, "securityClass");
        lacks = lacks == null ? null : List.copyOf(lacks);
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(modelLabel, "modelLabel");
        Objects.requireNonNull(modelFrom, "modelFrom");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(prompt, "prompt");
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(forgeBranch, "forgeBranch");
        landed = List.copyOf(landed);
        Objects.requireNonNull(certifiedUntil, "certifiedUntil");
        Objects.requireNonNull(since, "since");
        Objects.requireNonNull(activity, "activity");
        Objects.requireNonNull(lastWrote, "lastWrote");
        helpersEnded = helpersEnded == null ? null : List.copyOf(helpersEnded);
        Objects.requireNonNull(workspace, "workspace");
        Objects.requireNonNull(waitingFor, "waitingFor");
        Objects.requireNonNull(clearance, "clearance");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(callerKey, "callerKey");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(short_, "short");
        Objects.requireNonNull(named, "named");
        Objects.requireNonNull(display, "display");
        Objects.requireNonNull(startAction, "startAction");
        Objects.requireNonNull(startDetail, "startDetail");
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(screen, "screen");
        Objects.requireNonNull(screenWaitingFor, "screenWaitingFor");
        Objects.requireNonNull(lastMessage, "lastMessage");
        Objects.requireNonNull(asked, "asked");
        Objects.requireNonNull(askedFrom, "askedFrom");
        Objects.requireNonNull(session, "session");
        credentials = Shapes.copy(credentials);
        grants = Shapes.copy(grants);
        parameters = Shapes.copy(parameters);
        Objects.requireNonNull(run, "run");
        files = List.copyOf(files);
        builds = List.copyOf(builds);
        Objects.requireNonNull(buildReader, "buildReader");
        Objects.requireNonNull(buildProblem, "buildProblem");
        rights = List.copyOf(rights);
        toolGrants = List.copyOf(toolGrants);
        readLanded = List.copyOf(readLanded);
        sources = List.copyOf(sources);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Task> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("commit", this.commit);
        document.put("securityClass", this.securityClass);
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
        }
        document.put("weaker", this.weaker);
        document.put("state", this.state);
        document.put("running", this.running);
        document.put("helpers", this.helpers);
        document.put("agent", this.agent);
        document.put("provider", this.provider);
        document.put("model", this.model);
        document.put("modelLabel", this.modelLabel);
        document.put("modelFrom", this.modelFrom);
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.conversation != null) {
            document.put("conversation", this.conversation);
        }
        document.put("mode", this.mode);
        document.put("noAgent", this.noAgent);
        document.put("prompt", this.prompt);
        document.put("branch", this.branch);
        document.put("forgeBranch", this.forgeBranch);
        document.put("minutes", this.minutes);
        document.put("landed", Shapes.each(this.landed, each1 -> each1.toDocument()));
        document.put("certified", this.certified);
        document.put("certifiedUntil", this.certifiedUntil);
        document.put("certificateMeantToEnd", this.certificateMeantToEnd);
        if (this.verified != null) {
            document.put("verified", this.verified);
        }
        document.put("since", this.since);
        document.put("activity", this.activity);
        document.put("lastWrote", this.lastWrote);
        document.put("inboxWaiting", this.inboxWaiting);
        if (this.agentEnded != null) {
            document.put("agentEnded", this.agentEnded.toDocument());
        }
        if (this.endedBy != null) {
            document.put("endedBy", this.endedBy);
        }
        if (this.helpersEnded != null) {
            document.put(
                    "helpersEnded", Shapes.each(this.helpersEnded, each1 -> each1.toDocument()));
        }
        if (this.ended != null) {
            document.put("ended", this.ended.toDocument());
        }
        if (this.result != null) {
            document.put("result", this.result.toDocument());
        }
        document.put("reports", this.reports);
        document.put("workspace", this.workspace);
        document.put("waitingFor", this.waitingFor);
        document.put("clearance", this.clearance);
        document.put("label", this.label);
        document.put("callerKey", this.callerKey);
        if (this.afterRestart != null) {
            document.put("afterRestart", this.afterRestart);
        }
        if (this.afterRestartWhy != null) {
            document.put("afterRestartWhy", this.afterRestartWhy);
        }
        if (this.recordUpdatedAt != null) {
            document.put("recordUpdatedAt", this.recordUpdatedAt);
        }
        document.put("waiting", this.waiting);
        document.put("task", this.task);
        document.put("short", this.short_);
        document.put("named", this.named);
        document.put("display", this.display);
        document.put("startAction", this.startAction);
        document.put("startDetail", this.startDetail);
        document.put("phase", this.phase);
        document.put("screen", this.screen);
        document.put("screenWaitingFor", this.screenWaitingFor);
        document.put("screenUnproven", this.screenUnproven);
        document.put("lastMessage", this.lastMessage);
        document.put("asked", this.asked);
        document.put("askedFrom", this.askedFrom);
        document.put("session", this.session);
        document.put("sessionContinued", this.sessionContinued);
        document.put("credentials", this.credentials);
        document.put("grants", Shapes.eachValue(this.grants, each1 -> each1.toDocument()));
        document.put("parameters", Shapes.eachValue(this.parameters, each1 -> each1.toDocument()));
        document.put("run", this.run);
        document.put("handInLimit", this.handInLimit);
        document.put("takeOutLimit", this.takeOutLimit);
        if (this.hostDirectory != null) {
            document.put("hostDirectory", this.hostDirectory.toDocument());
        }
        document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
        document.put("builds", Shapes.each(this.builds, each1 -> each1.toDocument()));
        document.put("buildReader", this.buildReader);
        document.put("buildProblem", this.buildProblem);
        if (this.buildsCredential != null) {
            document.put("buildsCredential", this.buildsCredential.toDocument());
        }
        document.put("rights", this.rights);
        document.put("toolGrants", Shapes.each(this.toolGrants, each1 -> each1.toDocument()));
        document.put("readLanded", this.readLanded);
        document.put("projectServices", this.projectServices);
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.pullRequestNumber != null) {
            document.put("pullRequestNumber", this.pullRequestNumber);
        }
        if (this.held != null) {
            document.put("held", this.held);
        }
        if (this.heldRevision != null) {
            document.put("heldRevision", this.heldRevision);
        }
        document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        if (this.built != null) {
            document.put("built", this.built);
        }
        if (this.checkoutMade != null) {
            document.put("checkoutMade", this.checkoutMade.toDocument());
        }
        if (this.view != null) {
            document.put("view", this.view.toDocument());
        }
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder()
                .name(this.name)
                .project(this.project)
                .repository(this.repository)
                .commit(this.commit)
                .securityClass(this.securityClass)
                .runtime(this.runtime)
                .lacks(this.lacks)
                .weaker(this.weaker)
                .state(this.state)
                .running(this.running)
                .helpers(this.helpers)
                .agent(this.agent)
                .provider(this.provider)
                .model(this.model)
                .modelLabel(this.modelLabel)
                .modelFrom(this.modelFrom)
                .effort(this.effort)
                .conversation(this.conversation)
                .mode(this.mode)
                .noAgent(this.noAgent)
                .prompt(this.prompt)
                .branch(this.branch)
                .forgeBranch(this.forgeBranch)
                .minutes(this.minutes)
                .landed(this.landed)
                .certified(this.certified)
                .certifiedUntil(this.certifiedUntil)
                .certificateMeantToEnd(this.certificateMeantToEnd)
                .verified(this.verified)
                .since(this.since)
                .activity(this.activity)
                .lastWrote(this.lastWrote)
                .inboxWaiting(this.inboxWaiting)
                .agentEnded(this.agentEnded)
                .endedBy(this.endedBy)
                .helpersEnded(this.helpersEnded)
                .ended(this.ended)
                .result(this.result)
                .reports(this.reports)
                .workspace(this.workspace)
                .waitingFor(this.waitingFor)
                .clearance(this.clearance)
                .label(this.label)
                .callerKey(this.callerKey)
                .afterRestart(this.afterRestart)
                .afterRestartWhy(this.afterRestartWhy)
                .recordUpdatedAt(this.recordUpdatedAt)
                .waiting(this.waiting)
                .task(this.task)
                .short_(this.short_)
                .named(this.named)
                .display(this.display)
                .startAction(this.startAction)
                .startDetail(this.startDetail)
                .phase(this.phase)
                .screen(this.screen)
                .screenWaitingFor(this.screenWaitingFor)
                .screenUnproven(this.screenUnproven)
                .lastMessage(this.lastMessage)
                .asked(this.asked)
                .askedFrom(this.askedFrom)
                .session(this.session)
                .sessionContinued(this.sessionContinued)
                .credentials(this.credentials)
                .grants(this.grants)
                .parameters(this.parameters)
                .run(this.run)
                .handInLimit(this.handInLimit)
                .takeOutLimit(this.takeOutLimit)
                .hostDirectory(this.hostDirectory)
                .files(this.files)
                .builds(this.builds)
                .buildReader(this.buildReader)
                .buildProblem(this.buildProblem)
                .buildsCredential(this.buildsCredential)
                .rights(this.rights)
                .toolGrants(this.toolGrants)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .place(this.place)
                .pullRequestNumber(this.pullRequestNumber)
                .held(this.held)
                .heldRevision(this.heldRevision)
                .sources(this.sources)
                .built(this.built)
                .checkoutMade(this.checkoutMade)
                .view(this.view);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Task[name, project, repository, commit, securityClass, runtime, lacks, weaker,"
                   + " state, running, helpers, agent, provider, model, modelLabel, modelFrom,"
                   + " effort, conversation, mode, noAgent, prompt, branch, forgeBranch, minutes,"
                   + " landed, certified, certifiedUntil, certificateMeantToEnd, verified, since,"
                   + " activity, lastWrote, inboxWaiting, agentEnded, endedBy, helpersEnded, ended,"
                   + " result, reports, workspace, waitingFor, clearance, label, callerKey,"
                   + " afterRestart, afterRestartWhy, recordUpdatedAt, waiting, task, short_,"
                   + " named, display, startAction, startDetail, phase, screen, screenWaitingFor,"
                   + " screenUnproven, lastMessage, asked, askedFrom, session, sessionContinued,"
                   + " credentials, grants, parameters, run, handInLimit, takeOutLimit,"
                   + " hostDirectory, files, builds, buildReader, buildProblem, buildsCredential,"
                   + " rights, toolGrants, readLanded, projectServices, place, pullRequestNumber,"
                   + " held, heldRevision, sources, built, checkoutMade, view]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String commit;
        private @Nullable String securityClass;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;
        private boolean weaker = true;
        private @Nullable String state;
        private @Nullable Boolean running;
        private @Nullable Long helpers;
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String model;
        private @Nullable String modelLabel;
        private @Nullable String modelFrom;
        private @Nullable String effort;
        private @Nullable String conversation;
        private @Nullable String mode;
        private @Nullable Boolean noAgent;
        private @Nullable String prompt;
        private @Nullable String branch;
        private @Nullable String forgeBranch;
        private @Nullable Long minutes;
        private @Nullable List<Landed> landed;
        private @Nullable Boolean certified;
        private @Nullable String certifiedUntil;
        private @Nullable Boolean certificateMeantToEnd;
        private @Nullable Boolean verified;
        private @Nullable String since;
        private @Nullable String activity;
        private @Nullable String lastWrote;
        private @Nullable Long inboxWaiting;
        private @Nullable AgentEnded agentEnded;
        private @Nullable String endedBy;
        private @Nullable List<HelperEnded> helpersEnded;
        private @Nullable TaskEnded ended;
        private @Nullable TaskResult result;
        private @Nullable Long reports;
        private @Nullable String workspace;
        private @Nullable String waitingFor;
        private @Nullable String clearance;
        private @Nullable String label;
        private @Nullable String callerKey;
        private @Nullable String afterRestart;
        private @Nullable String afterRestartWhy;
        private @Nullable String recordUpdatedAt;
        private @Nullable Long waiting;
        private @Nullable String task;
        private @Nullable String short_;
        private @Nullable String named;
        private @Nullable String display;
        private @Nullable String startAction;
        private @Nullable String startDetail;
        private @Nullable String phase;
        private @Nullable String screen;
        private @Nullable String screenWaitingFor;
        private @Nullable Boolean screenUnproven;
        private @Nullable String lastMessage;
        private @Nullable String asked;
        private @Nullable String askedFrom;
        private @Nullable String session;
        private @Nullable Boolean sessionContinued;
        private @Nullable Map<String, String> credentials;
        private @Nullable Map<String, Authorization> grants;
        private @Nullable Map<String, ParameterValue> parameters;
        private @Nullable String run;
        private @Nullable Long handInLimit;
        private @Nullable Long takeOutLimit;
        private @Nullable MountedDirectory hostDirectory;
        private @Nullable List<HandedFile> files;
        private @Nullable List<Build> builds;
        private @Nullable String buildReader;
        private @Nullable String buildProblem;
        private @Nullable MissingCredential buildsCredential;
        private @Nullable List<String> rights;
        private @Nullable List<ToolGrant> toolGrants;
        private @Nullable List<String> readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable Place place;
        private @Nullable Long pullRequestNumber;
        private @Nullable Long held;
        private @Nullable String heldRevision;
        private @Nullable List<TaskSource> sources;
        private @Nullable String built;
        private @Nullable MadeCheckout checkoutMade;
        private @Nullable TaskView view;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets securityClass.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder securityClass(final String value) {
            this.securityClass = value;
            return this;
        }

        /**
         * Sets runtime.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtime(final @Nullable String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Sets weaker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder weaker(final boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets running.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder running(final boolean value) {
            this.running = value;
            return this;
        }

        /**
         * Sets helpers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder helpers(final long value) {
            this.helpers = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder provider(final String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder model(final String value) {
            this.model = value;
            return this;
        }

        /**
         * Sets modelLabel.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modelLabel(final String value) {
            this.modelLabel = value;
            return this;
        }

        /**
         * Sets modelFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modelFrom(final String value) {
            this.modelFrom = value;
            return this;
        }

        /**
         * Sets effort.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder effort(final @Nullable String value) {
            this.effort = value;
            return this;
        }

        /**
         * Sets conversation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder conversation(final @Nullable String value) {
            this.conversation = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets noAgent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noAgent(final boolean value) {
            this.noAgent = value;
            return this;
        }

        /**
         * Sets prompt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder prompt(final String value) {
            this.prompt = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branch(final String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets forgeBranch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forgeBranch(final String value) {
            this.forgeBranch = value;
            return this;
        }

        /**
         * Sets minutes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder minutes(final long value) {
            this.minutes = value;
            return this;
        }

        /**
         * Sets landed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder landed(final List<Landed> value) {
            this.landed = value;
            return this;
        }

        /**
         * Sets certified.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certified(final boolean value) {
            this.certified = value;
            return this;
        }

        /**
         * Sets certifiedUntil.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certifiedUntil(final String value) {
            this.certifiedUntil = value;
            return this;
        }

        /**
         * Sets certificateMeantToEnd.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certificateMeantToEnd(final boolean value) {
            this.certificateMeantToEnd = value;
            return this;
        }

        /**
         * Sets verified.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder verified(final @Nullable Boolean value) {
            this.verified = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets activity.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder activity(final String value) {
            this.activity = value;
            return this;
        }

        /**
         * Sets lastWrote.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastWrote(final String value) {
            this.lastWrote = value;
            return this;
        }

        /**
         * Sets inboxWaiting.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder inboxWaiting(final long value) {
            this.inboxWaiting = value;
            return this;
        }

        /**
         * Sets agentEnded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agentEnded(final @Nullable AgentEnded value) {
            this.agentEnded = value;
            return this;
        }

        /**
         * Sets endedBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endedBy(final @Nullable String value) {
            this.endedBy = value;
            return this;
        }

        /**
         * Sets helpersEnded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder helpersEnded(final @Nullable List<HelperEnded> value) {
            this.helpersEnded = value;
            return this;
        }

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable TaskEnded value) {
            this.ended = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable TaskResult value) {
            this.result = value;
            return this;
        }

        /**
         * Sets reports.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reports(final long value) {
            this.reports = value;
            return this;
        }

        /**
         * Sets workspace.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder workspace(final String value) {
            this.workspace = value;
            return this;
        }

        /**
         * Sets waitingFor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waitingFor(final String value) {
            this.waitingFor = value;
            return this;
        }

        /**
         * Sets clearance.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder clearance(final String value) {
            this.clearance = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Sets callerKey.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder callerKey(final String value) {
            this.callerKey = value;
            return this;
        }

        /**
         * Sets afterRestart.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder afterRestart(final @Nullable String value) {
            this.afterRestart = value;
            return this;
        }

        /**
         * Sets afterRestartWhy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder afterRestartWhy(final @Nullable String value) {
            this.afterRestartWhy = value;
            return this;
        }

        /**
         * Sets recordUpdatedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder recordUpdatedAt(final @Nullable String value) {
            this.recordUpdatedAt = value;
            return this;
        }

        /**
         * Sets waiting.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder waiting(final long value) {
            this.waiting = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets short_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder short_(final String value) {
            this.short_ = value;
            return this;
        }

        /**
         * Sets named.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder named(final String value) {
            this.named = value;
            return this;
        }

        /**
         * Sets display.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder display(final String value) {
            this.display = value;
            return this;
        }

        /**
         * Sets startAction.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startAction(final String value) {
            this.startAction = value;
            return this;
        }

        /**
         * Sets startDetail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startDetail(final String value) {
            this.startDetail = value;
            return this;
        }

        /**
         * Sets phase.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder phase(final String value) {
            this.phase = value;
            return this;
        }

        /**
         * Sets screen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder screen(final String value) {
            this.screen = value;
            return this;
        }

        /**
         * Sets screenWaitingFor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder screenWaitingFor(final String value) {
            this.screenWaitingFor = value;
            return this;
        }

        /**
         * Sets screenUnproven.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder screenUnproven(final boolean value) {
            this.screenUnproven = value;
            return this;
        }

        /**
         * Sets lastMessage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastMessage(final String value) {
            this.lastMessage = value;
            return this;
        }

        /**
         * Sets asked.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asked(final String value) {
            this.asked = value;
            return this;
        }

        /**
         * Sets askedFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder askedFrom(final String value) {
            this.askedFrom = value;
            return this;
        }

        /**
         * Sets session.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder session(final String value) {
            this.session = value;
            return this;
        }

        /**
         * Sets sessionContinued.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sessionContinued(final boolean value) {
            this.sessionContinued = value;
            return this;
        }

        /**
         * Sets credentials.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentials(final Map<String, String> value) {
            this.credentials = value;
            return this;
        }

        /**
         * Sets grants.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder grants(final Map<String, Authorization> value) {
            this.grants = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parameters(final Map<String, ParameterValue> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets handInLimit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder handInLimit(final long value) {
            this.handInLimit = value;
            return this;
        }

        /**
         * Sets takeOutLimit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder takeOutLimit(final long value) {
            this.takeOutLimit = value;
            return this;
        }

        /**
         * Sets hostDirectory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostDirectory(final @Nullable MountedDirectory value) {
            this.hostDirectory = value;
            return this;
        }

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<HandedFile> value) {
            this.files = value;
            return this;
        }

        /**
         * Sets builds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder builds(final List<Build> value) {
            this.builds = value;
            return this;
        }

        /**
         * Sets buildReader.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder buildReader(final String value) {
            this.buildReader = value;
            return this;
        }

        /**
         * Sets buildProblem.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder buildProblem(final String value) {
            this.buildProblem = value;
            return this;
        }

        /**
         * Sets buildsCredential.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder buildsCredential(final @Nullable MissingCredential value) {
            this.buildsCredential = value;
            return this;
        }

        /**
         * Sets rights.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rights(final List<String> value) {
            this.rights = value;
            return this;
        }

        /**
         * Sets toolGrants.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder toolGrants(final List<ToolGrant> value) {
            this.toolGrants = value;
            return this;
        }

        /**
         * Sets readLanded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readLanded(final List<String> value) {
            this.readLanded = value;
            return this;
        }

        /**
         * Sets projectServices.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projectServices(final boolean value) {
            this.projectServices = value;
            return this;
        }

        /**
         * Sets place.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder place(final @Nullable Place value) {
            this.place = value;
            return this;
        }

        /**
         * Sets pullRequestNumber.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pullRequestNumber(final @Nullable Long value) {
            this.pullRequestNumber = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder held(final @Nullable Long value) {
            this.held = value;
            return this;
        }

        /**
         * Sets heldRevision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder heldRevision(final @Nullable String value) {
            this.heldRevision = value;
            return this;
        }

        /**
         * Sets sources.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sources(final List<TaskSource> value) {
            this.sources = value;
            return this;
        }

        /**
         * Sets built.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder built(final @Nullable String value) {
            this.built = value;
            return this;
        }

        /**
         * Sets checkoutMade.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkoutMade(final @Nullable MadeCheckout value) {
            this.checkoutMade = value;
            return this;
        }

        /**
         * Sets view.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder view(final @Nullable TaskView value) {
            this.view = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Task build() {
            return new Task(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.securityClass, "securityClass"),
                    this.runtime,
                    this.lacks,
                    this.weaker,
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.running, "running"),
                    Objects.requireNonNull(this.helpers, "helpers"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.provider, "provider"),
                    Objects.requireNonNull(this.model, "model"),
                    Objects.requireNonNull(this.modelLabel, "modelLabel"),
                    Objects.requireNonNull(this.modelFrom, "modelFrom"),
                    this.effort,
                    this.conversation,
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.noAgent, "noAgent"),
                    Objects.requireNonNull(this.prompt, "prompt"),
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.forgeBranch, "forgeBranch"),
                    Objects.requireNonNull(this.minutes, "minutes"),
                    Objects.requireNonNull(this.landed, "landed"),
                    Objects.requireNonNull(this.certified, "certified"),
                    Objects.requireNonNull(this.certifiedUntil, "certifiedUntil"),
                    Objects.requireNonNull(this.certificateMeantToEnd, "certificateMeantToEnd"),
                    this.verified,
                    Objects.requireNonNull(this.since, "since"),
                    Objects.requireNonNull(this.activity, "activity"),
                    Objects.requireNonNull(this.lastWrote, "lastWrote"),
                    Objects.requireNonNull(this.inboxWaiting, "inboxWaiting"),
                    this.agentEnded,
                    this.endedBy,
                    this.helpersEnded,
                    this.ended,
                    this.result,
                    Objects.requireNonNull(this.reports, "reports"),
                    Objects.requireNonNull(this.workspace, "workspace"),
                    Objects.requireNonNull(this.waitingFor, "waitingFor"),
                    Objects.requireNonNull(this.clearance, "clearance"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.callerKey, "callerKey"),
                    this.afterRestart,
                    this.afterRestartWhy,
                    this.recordUpdatedAt,
                    Objects.requireNonNull(this.waiting, "waiting"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.short_, "short"),
                    Objects.requireNonNull(this.named, "named"),
                    Objects.requireNonNull(this.display, "display"),
                    Objects.requireNonNull(this.startAction, "startAction"),
                    Objects.requireNonNull(this.startDetail, "startDetail"),
                    Objects.requireNonNull(this.phase, "phase"),
                    Objects.requireNonNull(this.screen, "screen"),
                    Objects.requireNonNull(this.screenWaitingFor, "screenWaitingFor"),
                    Objects.requireNonNull(this.screenUnproven, "screenUnproven"),
                    Objects.requireNonNull(this.lastMessage, "lastMessage"),
                    Objects.requireNonNull(this.asked, "asked"),
                    Objects.requireNonNull(this.askedFrom, "askedFrom"),
                    Objects.requireNonNull(this.session, "session"),
                    Objects.requireNonNull(this.sessionContinued, "sessionContinued"),
                    Objects.requireNonNull(this.credentials, "credentials"),
                    Objects.requireNonNull(this.grants, "grants"),
                    Objects.requireNonNull(this.parameters, "parameters"),
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.handInLimit, "handInLimit"),
                    Objects.requireNonNull(this.takeOutLimit, "takeOutLimit"),
                    this.hostDirectory,
                    Objects.requireNonNull(this.files, "files"),
                    Objects.requireNonNull(this.builds, "builds"),
                    Objects.requireNonNull(this.buildReader, "buildReader"),
                    Objects.requireNonNull(this.buildProblem, "buildProblem"),
                    this.buildsCredential,
                    Objects.requireNonNull(this.rights, "rights"),
                    Objects.requireNonNull(this.toolGrants, "toolGrants"),
                    Objects.requireNonNull(this.readLanded, "readLanded"),
                    Objects.requireNonNull(this.projectServices, "projectServices"),
                    this.place,
                    this.pullRequestNumber,
                    this.held,
                    this.heldRevision,
                    Objects.requireNonNull(this.sources, "sources"),
                    this.built,
                    this.checkoutMade,
                    this.view);
        }
    }
}
