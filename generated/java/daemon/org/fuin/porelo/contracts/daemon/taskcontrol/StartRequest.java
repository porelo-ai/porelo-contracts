package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.ParameterValue;
import org.fuin.porelo.contracts.daemon.common.Place;
import org.fuin.porelo.contracts.daemon.common.Right;
import org.fuin.porelo.contracts.daemon.common.ToolGrant;
import org.jspecify.annotations.Nullable;

/**
 * The request of Start.
 *
 * <p>A member marked x-porelo-function belongs to that function, one without the mark to
 * TaskControl. A daemon that does not offer the function, as Describe tells, refuses the member as
 * InvalidParameter naming it, before anything is read or made; with several, the first in this
 * order. Left out, null or false it asks for nothing; any other value does, an empty list too. A
 * task's own socket judges by the functions of the person's, not by the calls it is cut to.
 *
 * @param task Task name within the project. Omitted, the repository's name, or the next free one
 *     (my-first-2), never an existing task's.
 * @param short_ Optional container spelling: [a-z][a-z0-9-]*, at most 16 characters, no underscore
 *     or porelo- prefix. Recorded at creation, alongside the project's short spelling; an existing
 *     task keeps its name. Container creation currently retains the legacy name.
 * @param display The name a person is shown for the task, given back as display by its row and by
 *     its running start. One line of 1 to 100 characters, counted as code points, without control
 *     characters and without the separators U+2028 and U+2029. Any other is refused as
 *     InvalidParameter naming display, before anything is made, in a dry run too; it is never cut.
 *     It need not be unique, no call takes it, and no name, key, certificate or right comes from
 *     it. A start that brings back a task keeps the one the task has, or none. Default: none. Not
 *     offered through a task's MCP start.
 * @param project Project NAME, as Projects.name gives it. REQUIRED - there is no default directory
 *     any more.
 * @param agent Agent to run, by the name Agents reports. Default: the agent the project file names
 *     for the repository (Repository.agent), else the one found signed in on this machine, else the
 *     only one installed, or an error naming them all when that does not decide.
 * @param provider Provider to route through; one named here is never replaced. Default, the same
 *     whether the agent is named or not: the agent's own declared default when the vault holds its
 *     credential, else a provider the agent can use whose credential the vault holds, else the
 *     declared default, or an error when it declares none. A project file may name a repository's
 *     agent, never a provider.
 * @param credentialType Overrides the stored credential kind for this run.
 * @param waitForSignIn Waits on this agent's running sign-in when its selected model credential is
 *     missing. The wait has its own 30-minute limit, independent of minutes. Afterwards the vault
 *     is re-checked for exactly the credential this start needs. A sign-in for another provider, or
 *     one that stored nothing, leaves SignInNeeded; a locked vault answers VaultLocked. Missing
 *     other credentials (forge, builds, other grants) never cause this wait. Omitted or false
 *     refuses immediately. Not offered through a task's MCP start.
 * @param stopOnExit Stops and keeps the task when its session's shell exits normally. Omitted means
 *     false. A detach or interrupt keeps it running. Refused with exitCode 64 beside rm. A start
 *     that cannot record either choice ends with exitCode 70 and nothing started. Not offered
 *     through a task's MCP start.
 * @param endWithAgent Ends the session when its agent ends, with no shell left, and stops and keeps
 *     the task. Implies stopOnExit. Omitted means false. Refused with exitCode 64 unless mode is
 *     AGENT; an omitted mode is SHELL, or UNATTENDED with a prompt. Not offered through a task's
 *     MCP start.
 * @param tokenHours Lifetime of the gate token. Default: 8.
 * @param upstream Upstream to gate against. Default: the project's own.
 * @param repository Which of the project's repositories this task works on. REQUIRED, and there is
 *     no default. A project is a unit of work over one or more repositories, and a task works on
 *     exactly one of them. The project's own repository - where project.yml and what the project is
 *     run by live - is one of the choices, and is how an agent gets a task for planning.
 *     Project.repositories lists what to offer, its own first. Not defaulted even when a project
 *     has exactly one. A default would be paid for later and somewhere else: a project that grew a
 *     second repository would silently change what an existing call does. Omitting it is refused,
 *     and the refusal names what there is to choose from.
 * @param credentials Credentials this task holds beyond the agent's own and the project's: a vault
 *     entry's name to the destination or provider it is for. They add to the project's and cannot
 *     point one of its elsewhere. Each reaches the task as PORELO_TOKEN_&lt;ENTRY&gt; and
 *     PORELO_URL_&lt;ENTRY&gt;, a token worthless anywhere else.
 * @param parameters Values for what project.yml declares under 'parameters:', by name. Each is
 *     checked against its declaration before anything is made, a declared default fills one left
 *     out, and the task records each with the origin the client gives ("client" when it gives
 *     none). Refused when a value is not allowed, names nothing declared, or a required one is
 *     missing: CanStart answers PARAMETER_REFUSED. A task brought back keeps the values it was made
 *     with and refuses new ones. A parameter declared with list: true takes 1 to 16 values; any
 *     other exactly one. The task sees a list parameter as one variable whose values are joined by
 *     a newline, in their order, and its guide names one line per value.
 * @param branch The task's branch at the forge, named outright: what an online task's push arrives
 *     as, and where a guarded task's approval goes by default in a project with a branch block.
 *     Omitted, project.yml's branch.template makes it (porelo/&lt;task&gt; without one), but for an
 *     online start from a checkout: that takes the branch the checkout is on, unless it is on none
 *     or on the repository's default branch. It must match branch.pattern; CanStart answers
 *     BRANCH_REFUSED for one that does not. Settled at the start and kept: a task brought back
 *     keeps it.
 * @param online Makes this one task online: what it pushes, and each comment it signed with its
 *     certified key, goes on to the central forge at once, with no approval; a comment no certified
 *     key signed is held all the same. The forge is the one the checkout's own files configure,
 *     else the checkout's origin; CanStart's target names it before anything is made. Absent or
 *     false the task is guarded, in 'default'; a project's file decides for its own tasks. Its
 *     class is recorded: a task brought back keeps it and refuses online beside its name. What
 *     cannot be online is refused with reason "online_refused", as ONLINE_REFUSED says. Not offered
 *     through a task's MCP start.
 * @param from Starting branch; a remote caller supplies its local checkout branch explicitly.
 *     Otherwise base_branch in project.yml, then the repository default. A resume keeps its base.
 * @param fromLanded Starts on work another task of this project landed in the same repository, in
 *     place of a branch. Only a landed record is taken: work still waiting at the gate, a free
 *     commit, or a task that landed nothing in this repository is refused with exitCode 64 before
 *     anything is made, and so is fromLanded beside from, upstream, noGate, allRepositories,
 *     readOnly, sources or a place at another task's work. The task named is readable as if it
 *     stood in readLanded, so its later work can be fetched. The gate keeps the base for the task's
 *     life, whatever becomes of the task named, and its review shows its own commits against it. A
 *     resume keeps its base and takes no new one. Not offered through a task's MCP start.
 * @param goesOnIn Goes on in an open pull request of this task's repository whose own task is gone,
 *     by its address as Place.pullRequest takes one: the task works on that pull request's branch,
 *     starts from its head, and what it passes on goes to that same branch, so no second pull
 *     request is made. Checked before anything is made: one that is merged or closed is refused
 *     with reason "pull_request_ended", one whose branch no longer stands at the head its forge
 *     answered with "pull_request_moved", and one whose branch a task of this machine still holds,
 *     a stopped one included, with "branch_taken". One of another repository, from a fork, whose
 *     forge does not say its branch or that branch's owner, on the repository's default branch, or
 *     on a branch branch.pattern does not match is refused with exitCode 64. So are every pull
 *     request of a repository made of subtrees, whose sources have branches of their own, and
 *     goesOnIn in 'default' or beside online, from, fromLanded, branch, upstream, noGate,
 *     allRepositories, readOnly, sources, checkout or a place at another task's work. An address
 *     that is none is InvalidParameter; a forge that is not known or cannot be read is
 *     UnknownForge, NoSuchPullRequest or PlaceUnreadable, as for a place. A task brought back keeps
 *     its branch and takes no new one. Not offered through a task's MCP start.
 * @param noGate Runs with no workspace and no git gate: the agent gets an empty directory and can
 *     commit nowhere. On a daemon that does not offer Gate, a start without it is refused as
 *     InvalidParameter naming noGate, unless it is readOnly or allRepositories, which have no gate.
 * @param allRepositories Gives the task every repository of the project to read, the project's own
 *     among them, instead of one to work on: each at its main as this machine takes it, under
 *     /workspace/&lt;repository&gt;/, read only and without .git, and never what tasks pushed for
 *     review. No gate and no push target; its end asks nothing about work: without rm it is stopped
 *     and kept, with its Result, until it is removed; with rm it is removed. Its agent, image and
 *     egress are the project's own repository's, which is the task's 'repository'. A repository
 *     that cannot be read is named among the output lines and left out; none readable refuses the
 *     start (exitCode 69). Refused with exitCode 64 beside repository, branch, from, noGate or
 *     upstream. Unnamed, the task is named "all", or the next free one. Not offered through a
 *     task's MCP start. An existing task is brought back only as the kind it was made:
 *     allRepositories for a task on one repository, or repository or noGate for one that reads them
 *     all, is refused with exitCode 64. A prompt run ends it the same way, whatever its exit.
 * @param readOnly Gives the task its one repository to read instead of to work on: that repository
 *     alone, at its main as this machine takes it, under /workspace/&lt;repository&gt;/, read only
 *     and without .git, and never what tasks pushed for review. Its agent, image and egress are
 *     that repository's, as for a task that works on it; 'repository' names it and is required as
 *     it is without readOnly. No gate and no push target; its end asks nothing about work: without
 *     rm it is stopped and kept, with its Result, until it is removed; with rm it is removed. The
 *     repository not readable here refuses the start (exitCode 69). Refused with exitCode 64 beside
 *     allRepositories, branch, from, noGate or upstream ("--read-only works on one repository read
 *     only and with no gate, so it takes no &lt;options&gt;"). An existing task is brought back
 *     only as the kind it was made: readOnly for a task made otherwise, or allRepositories or
 *     noGate for one made readOnly, is refused with exitCode 64. Not offered through a task's MCP
 *     start.
 * @param result The name of the one file the task hands back at its end: a file name, no directory,
 *     at most 255 bytes of UTF-8, no control character, never "." or "..". The task finds
 *     /run/porelo/result/ writable, and is told the name in its guide. At its end the host takes
 *     the file from there, at most 1 MiB of UTF-8 text, and keeps it on this machine until the next
 *     start of the name; Result answers it, and Task.result and AgentEnded.result say what was
 *     taken. A name that is no file's is refused with exitCode 64 before anything is made. A task
 *     brought back keeps the name it was made with: another is refused with exitCode 64.
 * @param given Files the task is given to read, file name to UTF-8 text. Each name as 'result'
 *     takes one: a file name, no directory, at most 255 bytes of UTF-8, no control character, never
 *     "." or "..". At most 16 files, each at most 1 MiB of UTF-8, and all of them together, written
 *     as JSON, under 8 MiB less 64 KiB, which is left for the rest of the Start: a caller keeps the
 *     prompt, parameters and credentials within it. Otherwise refused with exitCode 64 before
 *     anything is made ("--given: &lt;why&gt;"), in dryRun too. The host keeps them where only its
 *     account reads them and mounts them read only at /run/porelo/given/, and the task's guide
 *     names them as the current text, newer than any copy under /workspace/. Porelo itself never
 *     reads what they hold; screenGiven says whether the message filter does. A task brought back
 *     keeps the files it was made with, and a start that brings it back with given is refused with
 *     exitCode 64; a new task of the name has only its own. Not offered through a task's MCP start.
 * @param screenGiven Whether each file of given is screened by the message filter before anything
 *     is made. Absent means true. Screened, a file the filter withholds stops the start with reason
 *     "given_withheld" (exitCode 65), and one it cannot judge, or a filter that cannot be reached,
 *     with reason "given_unscreened" (exitCode 69); either reply carries givenRefused, the file's
 *     name, and its line names the file alone, never what it holds. Screened in dryRun too. false
 *     hands every file over unread. Without given it changes nothing and is accepted. Not offered
 *     through a task's MCP start.
 * @param dryRun Does everything up to starting the container, then stops and reports. Nothing is
 *     created.
 * @param clearance What to do with a blocked connection: prompt, allow, deny or off. Default:
 *     "prompt".
 * @param rm Removes the container when the session ends. Default: false. REPLACES 'keep', whose
 *     default was the other way round: the command a person reaches for first removed what it had
 *     just made, which is how an operator lost a task by typing the obvious thing. Keeping is the
 *     safe default; throwing away is the deliberate one.
 * @param now Unused: accepted and ignored, so a client that sends it keeps working. Start answers
 *     when its start has ended either way.
 * @param mode How somebody is meant to be involved, recorded on the task and answered by List and
 *     Watch. Default: UNATTENDED when a prompt is given, SHELL otherwise - so a caller that gives a
 *     prompt need not repeat itself, and one that gives neither gets the honest answer for a
 *     container nobody is attached to.
 * @param noAgent Starts the task with no agent and no right: no agent is selected, no agent files,
 *     provider credential, provider proxy or phantom token are made, and the task has no MCP
 *     endpoint, whatever the project file says. At another task's waiting push it gets the
 *     project's services (egress, repository broker, host services) and no credential. Recorded on
 *     the task (Task.noAgent); no agent can ever be started in it, which is refused as NoAgent.
 *     With it, agent, provider, credentialType, prompt, model, effort, subagents, maxTurns, result,
 *     tokenHours, credentials, waiting for a sign-in, ending the session with its agent, a
 *     non-empty rights and a mode other than SHELL are refused with exitCode 64 before anything is
 *     made; rights is then none. Omitted means false. Not offered through a task's MCP start.
 * @param prompt What an unattended task is asked to do. Recorded on the task and kept after it
 *     finishes. Giving one makes this call RUN the agent, not merely start the container: the call
 *     lasts as long as the run does, and on a stream the agent's own output arrives as it is
 *     produced. The exit code in the reply is then the agent's. Without a prompt the container
 *     comes up and the call returns, as it always did. With mode AGENT the prompt runs nothing: the
 *     call returns once the task stands, and the agent's attended session, when it first starts,
 *     takes the prompt as its first turn and then waits for the person. An agent that cannot take
 *     one is refused with 64.
 * @param openSession Starts a new attended task's agent session at once, with nobody attached, in
 *     the task's own screen, as a first attach would: the prompt is its first turn, no time limit
 *     applies, and the session stays up for a person to attach to and for Tell to wake. The call
 *     answers once the session stands; a session that cannot be started (its agent's binary
 *     refused, its effort no longer taken, the screen not started) ends it with that reason, the
 *     task kept running and the prompt kept for the next attach. Taken only with mode AGENT: true
 *     with any other mode, an omitted one included, is refused with exitCode 64 before anything is
 *     made. A task that exists is brought back without it. Omitted means false.
 * @param model Model to ask the agent for, one word. Omitted, the repository's porelo.yml's for the
 *     task's provider, else project.yml's (providers.&lt;provider&gt;.model), else the agent's own
 *     default. A model for an agent that declares no model flag, a model that is not one word, and
 *     through a task's MCP endpoint one its mcp.agents does not allow, whichever file named it, are
 *     refused with exitCode 2 before anything is made. A task brought back keeps the model it was
 *     made with. A client leaves this out to take the default when the person did not choose a
 *     model. Sending even that same model explicitly records modelFrom as "start", rather than its
 *     file's source.
 * @param effort Reasoning effort to start the agent with: one of the values its Agent entry lists
 *     in efforts, handed to it as its definition says. Absent, nothing is passed and the agent runs
 *     on its own; "no effort" has no other spelling. A value the agent does not list, or any for an
 *     agent that lists none, is refused with exitCode 64 before anything is made. A task brought
 *     back keeps the effort it was made with: the same is taken, another is refused with exitCode
 *     64. A client marks a proposed effort only where the chosen agent lists it.
 * @param maxTurns Turn limit, when the agent declares one. Only for a run: an attended task's
 *     session has none.
 * @param subagents The most subagents the agent may run at the same time inside the task; 0 for
 *     none. Default: the project file's limits.subagents, else 0. A number the agent's definition
 *     says it cannot enforce is refused with exitCode 64 before anything is made, and so is
 *     anything but a whole number from 0 to 2147483647 (a fraction, a string, a boolean); CanStart
 *     answers SUBAGENTS_REFUSED for the project file's number. A task brought back keeps its number
 *     and hands it to its agent again: the same number is taken, another is refused with exitCode
 *     64.
 * @param minutes How long the agent may run, in minutes. Default: 30. On expiry Porelo stops the
 *     task as a stop does, ending its agent in the container, and keeps what it produced - the exit
 *     code is 124, the log holds what it managed to say, and List's agentEnded says limit: true.
 *     The limit holds when porelod restarts during the run: at its start and once a minute, porelod
 *     ends a run whose minutes passed while no process waited on it any more. Only for a run: an
 *     attended task's session lasts as long as the person keeps it. Anything but a whole number
 *     from 1 to 2147483647 (0, a negative number, a fraction, a string, a boolean) is refused with
 *     exitCode 64 before anything is made, in the command line's words; only an absent one takes
 *     the default.
 * @param callerKey A key of the caller's own, kept with the task from its creation and given back
 *     on its row by List and Watch as callerKey, so a caller that restarts finds every task it
 *     started. Opaque to porelo: it is never shown as a caption, Label never changes it, and a
 *     start that brings back an existing task keeps the key that task was created with. At most 200
 *     characters and no control characters, else InvalidParameter. Default: none. A key names one
 *     task for ever: per project, a start with a key that a task has or had, running, ended or
 *     removed (as long as the project's records are kept), makes nothing and is refused
 *     CallerKeyUsed naming that task. A start that brings that same task back by its name keeps its
 *     key and is never refused for it. A start that made nothing frees its key. The key proves
 *     nothing about its caller, and a task's endpoint cannot give one (ParameterNotAllowed).
 * @param certifiedAhead The purpose of a key the person certified ahead (KeyStock, CertifyStock):
 *     the start takes the oldest key of exactly this purpose from the project's stock whose release
 *     covers the start, that key names the task, and the task starts certified with no ssh agent
 *     asked, attended or not, with a workspace or without one. A start with allRepositories needs a
 *     key released for the whole project; every other start, with a workspace, readOnly or noGate,
 *     a key whose repositories hold the repository the start is settled on, by its key in the
 *     project file (the project's own for noGate naming none); a key certified before releases
 *     covers every start until it ends. It needs callerKey and no task name. The stock is looked at
 *     first: with keys left and none released for the start, it is refused NotReleased; with no key
 *     left, or only ones other starts took, NoCertifiedKey. Both make nothing, reserve no name,
 *     spend no key and leave the caller's key unclaimed. A key found, the caller key is claimed
 *     before it is drawn, so a start refused CallerKeyUsed draws nothing. A start refused before
 *     its container gives its key back; after that the key is spent. A task's endpoint cannot give
 *     it (ParameterNotAllowed). Default: none, and the start certifies as before.
 * @param certificateMeantToEnd Says that the task's work is meant to end with the time its key was
 *     released for, as an analysis's is; its row says so in certificateMeantToEnd. It changes no
 *     certificate, no end and no right. true without certifiedAhead is refused as InvalidParameter
 *     naming certificateMeantToEnd, before anything is made, since such a task has no released
 *     time. Omitted means false. Not offered through a task's MCP start.
 * @param conversation The conversation of its project the task is put into, [a-z][a-z0-9-]{0,47}:
 *     any other name is refused with exitCode 64 before anything is made. Kept with the task: one
 *     brought back keeps it, and naming another is refused with exitCode 64. Absent, the task is in
 *     none. Not offered through a task's MCP start.
 * @param certify Asks the person's own computer for the task's certificate, on a stream only: one
 *     continuing reply may carry certify, answered by Certify on another connection. An interface
 *     sends it for a machine that is not its own, as a host starts no task uncertified and holds no
 *     person's agent. A start in default on a machine that is no host asks nothing, as nothing
 *     there needs a certificate.
 * @param steps Streams each step as its own reply, carrying step and no line. Default false: the
 *     stream is lines only, as before.
 * @param rights The rights the run holds, actions and judgments in one list. Absent takes the
 *     default set, push and reply, for own work alone; with readOnly, allRepositories or noGate
 *     absent is the empty set, and push named there is refused as StartRuleBroken with the rule
 *     pushWithoutOwnWork. An empty list is a start holding no right and never becomes the default
 *     set. A start from a checkout in 'default' at a pull request may name push, whoever wrote it.
 *     Guarded, its commits go into the checkout, on the target's branch, once approved, also for a
 *     pull request from a fork. Online, they go to the pull request's branch at once, only over the
 *     head the task started from or what this gate put there; one from a fork, from the
 *     repository's default branch, or whose branch the forge does not say, is then refused as
 *     StartRuleBroken with the rule foreignWorkLeadsOut. Every other limit of a task at another's
 *     work stays: no project services, no added credentials, no tool grants and no clearance of
 *     allow or off. Anywhere else at another's work, in a named project too, push is refused with
 *     that rule. A start whose place is another task's work has no default: absent there is refused
 *     as StartRuleBroken with the rule foreignWorkNamesNoRights. A list that breaks one of Porelo's
 *     own start rules is refused as StartRuleBroken before anything is made. A task brought back
 *     keeps its recorded parts when the start names none; one naming other parts is refused as
 *     RightsChanged.
 * @param toolGrants What the task may call of the services the project file lists as signed and of
 *     the outside MCP servers it names. Absent takes everything the project file releases, as it
 *     stands at the start; at a start through a task's own endpoint absent takes the grant of the
 *     task that starts, so that task need not know its own. An empty list grants nothing, in both
 *     cases, and never becomes either. At another task's unreviewed work absent grants nothing, and
 *     a list that is not empty is refused as StartRuleBroken with the rule foreignWorkLeadsOut.
 *     What was taken is recorded: a file that releases more later gives a task no more, one that
 *     releases less takes it away. A service or server the file does not list is refused as
 *     StartRuleBroken with the rule serverNotListed, an entry the file does not release with
 *     toolNotReleased, and one beyond the starting task's own grant with exceedsParent. A service
 *     named twice, or a pattern that is no regular expression, is InvalidParameter naming
 *     toolGrants. A task brought back keeps its recorded grant when the start names none; one
 *     naming another is refused as RightsChanged. A daemon whose TaskControl is older than 1.3 does
 *     not judge it: ask Info before relying on it.
 * @param readLanded Tasks of the same project whose reviewed work this one may read, once it
 *     landed: its clone fetches each one's landed refs as
 *     refs/remotes/origin/landed/&lt;task&gt;/&lt;branch&gt;, read only. Work still waiting at the
 *     gate is shown only to a task whose place is exactly that push, never through this list.
 *     Absent and empty both read none, though an empty list still asks for Gate. A name that is not
 *     a plain task name is refused with InvalidParameter.
 * @param projectServices Whether the task gets the project's services: its credentials, package
 *     repositories, host services and egress, as one switch. Absent is true for own work, read only
 *     and no workspace. At another task's work it is always off, and true there is refused as
 *     StartRuleBroken with the rule foreignWorkLeadsOut.
 * @param place Where the run works. Absent means the task's own gate push. A gate push or pull
 *     request of another task of the same project makes the run's workspace that task's work,
 *     frozen at its head and read only; no field of its own names that kind. In 'default' a start
 *     from a checkout takes a pull request of its origin's repository, whose head is fetched from
 *     the forge, never from the checkout; there the right push lets the task commit on top. One of
 *     another repository, or any for a checkout without an origin, is refused before a credential
 *     is used. A pull request the forge does not know as NoSuchPullRequest; a place that cannot be
 *     read as PlaceUnreadable. A further run at the same place is a further Start of the same task:
 *     there is no round or sequence. A task that is running answers as it does without a place.
 * @param sources The repositories of a new checkout, from the person's forges (project "default")
 *     or from the project's own. Each is added with git subtree add --squash, in this order; the
 *     task then starts in that checkout as in one on disk. No remote and no address of a source is
 *     left in it. Refused with exitCode 64 beside repository, upstream, allRepositories, readOnly,
 *     noGate or from, and for a task that exists: continuing a task never changes its sources. Not
 *     offered through a task's MCP start.
 * @param checkout Where the new checkout is made; required with sources and refused with exitCode
 *     64 without. A start that fails before its task is made removes the checkout and leaves the
 *     folder as it was. Not offered through a task's MCP start.
 * @param hostDirectory A directory of the machine the task runs on, by its absolute path, to be
 *     mounted into the task at /porelo/exchange: the task and the person both read, change and
 *     delete what is in it. Porelo adds entries to the directory's access list for it and never
 *     changes its owner; Remove takes them away again, unless another task still uses the
 *     directory, and leaves everything in it. What is judged, changed and mounted is one and the
 *     same directory, links in its path resolved, and the start is refused where that is not
 *     certain. A path that is not absolute, an empty one too, is InvalidParameter naming
 *     hostDirectory. One that cannot be mounted, or whose reminder was not accepted, is
 *     HostDirectoryRefused, before anything is made or changed. With dryRun it is judged the same
 *     way, and nothing is changed, the access list neither. Porelo keeps it with the task, outside
 *     what the task can reach: a start that brings the task back leaves both members out, mounts
 *     the same directory again and needs no new reminder; one that names either for a task that
 *     exists is InvalidParameter naming it. Send it only to a daemon whose Describe names
 *     HostDirectory, since one older than its members may pass over them. Default: none. Not
 *     offered through a task's MCP start, and refused at a start asked on a task's own socket.
 * @param hostDirectoryAccepted True says that the person was reminded, for this directory of this
 *     machine and this start, and goes on: that it is potentially insecure, since the task can
 *     read, change and delete everything in it, a program it leaves there runs as the person when
 *     they use it, and Porelo changes the directory's access list. Left out or false beside
 *     hostDirectory, the start is HostDirectoryRefused with NOT_ACCEPTED. Without hostDirectory it
 *     changes nothing. Never set by a client on its own. Not offered through a task's MCP start.
 * @param runtimeNoticeShown The id of the CanStartAnswer.runtimeNotice the person was shown. A
 *     start that goes ahead records that notice as said; an id that is not the one of this start's
 *     own notice records nothing and refuses nothing. Omitted, the start goes ahead too, and the
 *     notice is left to be said.
 */
public record StartRequest(
        @Nullable String task,
        @Nullable String short_,
        @Nullable String display,
        @Nullable String project,
        @Nullable String agent,
        @Nullable String provider,
        @Nullable String credentialType,
        @Nullable Boolean waitForSignIn,
        @Nullable Boolean stopOnExit,
        @Nullable Boolean endWithAgent,
        @Nullable Long tokenHours,
        @Nullable String upstream,
        @Nullable String repository,
        @Nullable Map<String, String> credentials,
        @Nullable Map<String, ParameterValue> parameters,
        @Nullable String branch,
        @Nullable Boolean online,
        @Nullable String from,
        @Nullable LandedBase fromLanded,
        @Nullable String goesOnIn,
        @Nullable Boolean noGate,
        @Nullable Boolean allRepositories,
        @Nullable Boolean readOnly,
        @Nullable String result,
        @Nullable Map<String, String> given,
        @Nullable Boolean screenGiven,
        @Nullable Boolean dryRun,
        @Nullable String clearance,
        @Nullable Boolean rm,
        @Nullable Boolean now,
        @Nullable Mode mode,
        @Nullable Boolean noAgent,
        @Nullable String prompt,
        @Nullable Boolean openSession,
        @Nullable String model,
        @Nullable String effort,
        @Nullable Long maxTurns,
        @Nullable Long subagents,
        @Nullable Long minutes,
        @Nullable String callerKey,
        @Nullable String certifiedAhead,
        @Nullable Boolean certificateMeantToEnd,
        @Nullable String conversation,
        @Nullable Boolean certify,
        @Nullable Boolean steps,
        @Nullable List<Right> rights,
        @Nullable List<ToolGrant> toolGrants,
        @Nullable List<String> readLanded,
        @Nullable Boolean projectServices,
        @Nullable Place place,
        @Nullable List<ChosenSource> sources,
        @Nullable NewCheckout checkout,
        @Nullable String hostDirectory,
        @Nullable Boolean hostDirectoryAccepted,
        @Nullable String runtimeNoticeShown)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StartRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String short_ = members_.optional("short", Shapes.TEXT);
                        final String display = members_.optional("display", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        final String credentialType =
                                members_.optional("credentialType", Shapes.TEXT);
                        final Boolean waitForSignIn =
                                members_.optional("waitForSignIn", Shapes.TRUTH);
                        final Boolean stopOnExit = members_.optional("stopOnExit", Shapes.TRUTH);
                        final Boolean endWithAgent =
                                members_.optional("endWithAgent", Shapes.TRUTH);
                        final Long tokenHours = members_.optional("tokenHours", Shapes.WHOLE);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final Map<String, String> credentials =
                                members_.optional("credentials", Shapes.map(Shapes.TEXT));
                        final Map<String, ParameterValue> parameters =
                                members_.optional("parameters", Shapes.map(ParameterValue.SHAPE));
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final Boolean online = members_.optional("online", Shapes.TRUTH);
                        final String from = members_.optional("from", Shapes.TEXT);
                        final LandedBase fromLanded =
                                members_.optional("fromLanded", LandedBase.SHAPE);
                        final String goesOnIn = members_.optional("goesOnIn", Shapes.TEXT);
                        final Boolean noGate = members_.optional("noGate", Shapes.TRUTH);
                        final Boolean allRepositories =
                                members_.optional("allRepositories", Shapes.TRUTH);
                        final Boolean readOnly = members_.optional("readOnly", Shapes.TRUTH);
                        final String result = members_.optional("result", Shapes.TEXT);
                        final Map<String, String> given =
                                members_.optional("given", Shapes.map(Shapes.TEXT));
                        final Boolean screenGiven = members_.optional("screenGiven", Shapes.TRUTH);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        final String clearance = members_.optional("clearance", Shapes.TEXT);
                        final Boolean rm = members_.optional("rm", Shapes.TRUTH);
                        final Boolean now = members_.optional("now", Shapes.TRUTH);
                        final Mode mode = members_.optional("mode", Shapes.word(Mode::of));
                        final Boolean noAgent = members_.optional("noAgent", Shapes.TRUTH);
                        final String prompt = members_.optional("prompt", Shapes.TEXT);
                        final Boolean openSession = members_.optional("openSession", Shapes.TRUTH);
                        final String model = members_.optional("model", Shapes.TEXT);
                        final String effort = members_.optional("effort", Shapes.TEXT);
                        final Long maxTurns = members_.optional("maxTurns", Shapes.WHOLE);
                        final Long subagents = members_.optional("subagents", Shapes.WHOLE);
                        final Long minutes = members_.optional("minutes", Shapes.WHOLE);
                        final String callerKey = members_.optional("callerKey", Shapes.TEXT);
                        final String certifiedAhead =
                                members_.optional("certifiedAhead", Shapes.TEXT);
                        final Boolean certificateMeantToEnd =
                                members_.optional("certificateMeantToEnd", Shapes.TRUTH);
                        final String conversation = members_.optional("conversation", Shapes.TEXT);
                        final Boolean certify = members_.optional("certify", Shapes.TRUTH);
                        final Boolean steps = members_.optional("steps", Shapes.TRUTH);
                        final List<Right> rights =
                                members_.optional("rights", Shapes.list(Shapes.word(Right::of)));
                        final List<ToolGrant> toolGrants =
                                members_.optional("toolGrants", Shapes.list(ToolGrant.SHAPE));
                        final List<String> readLanded =
                                members_.optional("readLanded", Shapes.list(Shapes.TEXT));
                        final Boolean projectServices =
                                members_.optional("projectServices", Shapes.TRUTH);
                        final Place place = members_.optional("place", Place.SHAPE);
                        final List<ChosenSource> sources =
                                members_.optional("sources", Shapes.list(ChosenSource.SHAPE));
                        final NewCheckout checkout =
                                members_.optional("checkout", NewCheckout.SHAPE);
                        final String hostDirectory =
                                members_.optional("hostDirectory", Shapes.TEXT);
                        final Boolean hostDirectoryAccepted =
                                members_.optional("hostDirectoryAccepted", Shapes.TRUTH);
                        final String runtimeNoticeShown =
                                members_.optional("runtimeNoticeShown", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new StartRequest(
                                task,
                                short_,
                                display,
                                project,
                                agent,
                                provider,
                                credentialType,
                                waitForSignIn,
                                stopOnExit,
                                endWithAgent,
                                tokenHours,
                                upstream,
                                repository,
                                credentials,
                                parameters,
                                branch,
                                online,
                                from,
                                fromLanded,
                                goesOnIn,
                                noGate,
                                allRepositories,
                                readOnly,
                                result,
                                given,
                                screenGiven,
                                dryRun,
                                clearance,
                                rm,
                                now,
                                mode,
                                noAgent,
                                prompt,
                                openSession,
                                model,
                                effort,
                                maxTurns,
                                subagents,
                                minutes,
                                callerKey,
                                certifiedAhead,
                                certificateMeantToEnd,
                                conversation,
                                certify,
                                steps,
                                rights,
                                toolGrants,
                                readLanded,
                                projectServices,
                                place,
                                sources,
                                checkout,
                                hostDirectory,
                                hostDirectoryAccepted,
                                runtimeNoticeShown);
                    });

    /** Refuses a missing member and copies the lists. */
    public StartRequest {
        credentials = credentials == null ? null : Shapes.copy(credentials);
        parameters = parameters == null ? null : Shapes.copy(parameters);
        given = given == null ? null : Shapes.copy(given);
        rights = rights == null ? null : List.copyOf(rights);
        toolGrants = toolGrants == null ? null : List.copyOf(toolGrants);
        readLanded = readLanded == null ? null : List.copyOf(readLanded);
        sources = sources == null ? null : List.copyOf(sources);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StartRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.short_ != null) {
            document.put("short", this.short_);
        }
        if (this.display != null) {
            document.put("display", this.display);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
        }
        if (this.credentialType != null) {
            document.put("credentialType", this.credentialType);
        }
        if (this.waitForSignIn != null) {
            document.put("waitForSignIn", this.waitForSignIn);
        }
        if (this.stopOnExit != null) {
            document.put("stopOnExit", this.stopOnExit);
        }
        if (this.endWithAgent != null) {
            document.put("endWithAgent", this.endWithAgent);
        }
        if (this.tokenHours != null) {
            document.put("tokenHours", this.tokenHours);
        }
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.credentials != null) {
            document.put("credentials", this.credentials);
        }
        if (this.parameters != null) {
            document.put(
                    "parameters", Shapes.eachValue(this.parameters, each1 -> each1.toDocument()));
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.online != null) {
            document.put("online", this.online);
        }
        if (this.from != null) {
            document.put("from", this.from);
        }
        if (this.fromLanded != null) {
            document.put("fromLanded", this.fromLanded.toDocument());
        }
        if (this.goesOnIn != null) {
            document.put("goesOnIn", this.goesOnIn);
        }
        if (this.noGate != null) {
            document.put("noGate", this.noGate);
        }
        if (this.allRepositories != null) {
            document.put("allRepositories", this.allRepositories);
        }
        if (this.readOnly != null) {
            document.put("readOnly", this.readOnly);
        }
        if (this.result != null) {
            document.put("result", this.result);
        }
        if (this.given != null) {
            document.put("given", this.given);
        }
        if (this.screenGiven != null) {
            document.put("screenGiven", this.screenGiven);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
        }
        if (this.clearance != null) {
            document.put("clearance", this.clearance);
        }
        if (this.rm != null) {
            document.put("rm", this.rm);
        }
        if (this.now != null) {
            document.put("now", this.now);
        }
        if (this.mode != null) {
            document.put("mode", this.mode.text());
        }
        if (this.noAgent != null) {
            document.put("noAgent", this.noAgent);
        }
        if (this.prompt != null) {
            document.put("prompt", this.prompt);
        }
        if (this.openSession != null) {
            document.put("openSession", this.openSession);
        }
        if (this.model != null) {
            document.put("model", this.model);
        }
        if (this.effort != null) {
            document.put("effort", this.effort);
        }
        if (this.maxTurns != null) {
            document.put("maxTurns", this.maxTurns);
        }
        if (this.subagents != null) {
            document.put("subagents", this.subagents);
        }
        if (this.minutes != null) {
            document.put("minutes", this.minutes);
        }
        if (this.callerKey != null) {
            document.put("callerKey", this.callerKey);
        }
        if (this.certifiedAhead != null) {
            document.put("certifiedAhead", this.certifiedAhead);
        }
        if (this.certificateMeantToEnd != null) {
            document.put("certificateMeantToEnd", this.certificateMeantToEnd);
        }
        if (this.conversation != null) {
            document.put("conversation", this.conversation);
        }
        if (this.certify != null) {
            document.put("certify", this.certify);
        }
        if (this.steps != null) {
            document.put("steps", this.steps);
        }
        if (this.rights != null) {
            document.put("rights", Shapes.each(this.rights, each1 -> each1.text()));
        }
        if (this.toolGrants != null) {
            document.put("toolGrants", Shapes.each(this.toolGrants, each1 -> each1.toDocument()));
        }
        if (this.readLanded != null) {
            document.put("readLanded", this.readLanded);
        }
        if (this.projectServices != null) {
            document.put("projectServices", this.projectServices);
        }
        if (this.place != null) {
            document.put("place", this.place.toDocument());
        }
        if (this.sources != null) {
            document.put("sources", Shapes.each(this.sources, each1 -> each1.toDocument()));
        }
        if (this.checkout != null) {
            document.put("checkout", this.checkout.toDocument());
        }
        if (this.hostDirectory != null) {
            document.put("hostDirectory", this.hostDirectory);
        }
        if (this.hostDirectoryAccepted != null) {
            document.put("hostDirectoryAccepted", this.hostDirectoryAccepted);
        }
        if (this.runtimeNoticeShown != null) {
            document.put("runtimeNoticeShown", this.runtimeNoticeShown);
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
                .task(this.task)
                .short_(this.short_)
                .display(this.display)
                .project(this.project)
                .agent(this.agent)
                .provider(this.provider)
                .credentialType(this.credentialType)
                .waitForSignIn(this.waitForSignIn)
                .stopOnExit(this.stopOnExit)
                .endWithAgent(this.endWithAgent)
                .tokenHours(this.tokenHours)
                .upstream(this.upstream)
                .repository(this.repository)
                .credentials(this.credentials)
                .parameters(this.parameters)
                .branch(this.branch)
                .online(this.online)
                .from(this.from)
                .fromLanded(this.fromLanded)
                .goesOnIn(this.goesOnIn)
                .noGate(this.noGate)
                .allRepositories(this.allRepositories)
                .readOnly(this.readOnly)
                .result(this.result)
                .given(this.given)
                .screenGiven(this.screenGiven)
                .dryRun(this.dryRun)
                .clearance(this.clearance)
                .rm(this.rm)
                .now(this.now)
                .mode(this.mode)
                .noAgent(this.noAgent)
                .prompt(this.prompt)
                .openSession(this.openSession)
                .model(this.model)
                .effort(this.effort)
                .maxTurns(this.maxTurns)
                .subagents(this.subagents)
                .minutes(this.minutes)
                .callerKey(this.callerKey)
                .certifiedAhead(this.certifiedAhead)
                .certificateMeantToEnd(this.certificateMeantToEnd)
                .conversation(this.conversation)
                .certify(this.certify)
                .steps(this.steps)
                .rights(this.rights)
                .toolGrants(this.toolGrants)
                .readLanded(this.readLanded)
                .projectServices(this.projectServices)
                .place(this.place)
                .sources(this.sources)
                .checkout(this.checkout)
                .hostDirectory(this.hostDirectory)
                .hostDirectoryAccepted(this.hostDirectoryAccepted)
                .runtimeNoticeShown(this.runtimeNoticeShown);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StartRequest[task, short_, display, project, agent, provider, credentialType,"
                   + " waitForSignIn, stopOnExit, endWithAgent, tokenHours, upstream, repository,"
                   + " credentials, parameters, branch, online, from, fromLanded, goesOnIn, noGate,"
                   + " allRepositories, readOnly, result, given, screenGiven, dryRun, clearance,"
                   + " rm, now, mode, noAgent, prompt, openSession, model, effort, maxTurns,"
                   + " subagents, minutes, callerKey, certifiedAhead, certificateMeantToEnd,"
                   + " conversation, certify, steps, rights, toolGrants, readLanded,"
                   + " projectServices, place, sources, checkout, hostDirectory,"
                   + " hostDirectoryAccepted, runtimeNoticeShown]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String short_;
        private @Nullable String display;
        private @Nullable String project;
        private @Nullable String agent;
        private @Nullable String provider;
        private @Nullable String credentialType;
        private @Nullable Boolean waitForSignIn;
        private @Nullable Boolean stopOnExit;
        private @Nullable Boolean endWithAgent;
        private @Nullable Long tokenHours;
        private @Nullable String upstream;
        private @Nullable String repository;
        private @Nullable Map<String, String> credentials;
        private @Nullable Map<String, ParameterValue> parameters;
        private @Nullable String branch;
        private @Nullable Boolean online;
        private @Nullable String from;
        private @Nullable LandedBase fromLanded;
        private @Nullable String goesOnIn;
        private @Nullable Boolean noGate;
        private @Nullable Boolean allRepositories;
        private @Nullable Boolean readOnly;
        private @Nullable String result;
        private @Nullable Map<String, String> given;
        private @Nullable Boolean screenGiven;
        private @Nullable Boolean dryRun;
        private @Nullable String clearance;
        private @Nullable Boolean rm;
        private @Nullable Boolean now;
        private @Nullable Mode mode;
        private @Nullable Boolean noAgent;
        private @Nullable String prompt;
        private @Nullable Boolean openSession;
        private @Nullable String model;
        private @Nullable String effort;
        private @Nullable Long maxTurns;
        private @Nullable Long subagents;
        private @Nullable Long minutes;
        private @Nullable String callerKey;
        private @Nullable String certifiedAhead;
        private @Nullable Boolean certificateMeantToEnd;
        private @Nullable String conversation;
        private @Nullable Boolean certify;
        private @Nullable Boolean steps;
        private @Nullable List<Right> rights;
        private @Nullable List<ToolGrant> toolGrants;
        private @Nullable List<String> readLanded;
        private @Nullable Boolean projectServices;
        private @Nullable Place place;
        private @Nullable List<ChosenSource> sources;
        private @Nullable NewCheckout checkout;
        private @Nullable String hostDirectory;
        private @Nullable Boolean hostDirectoryAccepted;
        private @Nullable String runtimeNoticeShown;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets short_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder short_(final @Nullable String value) {
            this.short_ = value;
            return this;
        }

        /**
         * Sets display.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder display(final @Nullable String value) {
            this.display = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder provider(final @Nullable String value) {
            this.provider = value;
            return this;
        }

        /**
         * Sets credentialType.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credentialType(final @Nullable String value) {
            this.credentialType = value;
            return this;
        }

        /**
         * Sets waitForSignIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder waitForSignIn(final @Nullable Boolean value) {
            this.waitForSignIn = value;
            return this;
        }

        /**
         * Sets stopOnExit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stopOnExit(final @Nullable Boolean value) {
            this.stopOnExit = value;
            return this;
        }

        /**
         * Sets endWithAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endWithAgent(final @Nullable Boolean value) {
            this.endWithAgent = value;
            return this;
        }

        /**
         * Sets tokenHours.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokenHours(final @Nullable Long value) {
            this.tokenHours = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upstream(final @Nullable String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets credentials.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credentials(final @Nullable Map<String, String> value) {
            this.credentials = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parameters(final @Nullable Map<String, ParameterValue> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets online.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder online(final @Nullable Boolean value) {
            this.online = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets fromLanded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fromLanded(final @Nullable LandedBase value) {
            this.fromLanded = value;
            return this;
        }

        /**
         * Sets goesOnIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder goesOnIn(final @Nullable String value) {
            this.goesOnIn = value;
            return this;
        }

        /**
         * Sets noGate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder noGate(final @Nullable Boolean value) {
            this.noGate = value;
            return this;
        }

        /**
         * Sets allRepositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder allRepositories(final @Nullable Boolean value) {
            this.allRepositories = value;
            return this;
        }

        /**
         * Sets readOnly.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readOnly(final @Nullable Boolean value) {
            this.readOnly = value;
            return this;
        }

        /**
         * Sets result.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder result(final @Nullable String value) {
            this.result = value;
            return this;
        }

        /**
         * Sets given.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder given(final @Nullable Map<String, String> value) {
            this.given = value;
            return this;
        }

        /**
         * Sets screenGiven.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder screenGiven(final @Nullable Boolean value) {
            this.screenGiven = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Sets clearance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder clearance(final @Nullable String value) {
            this.clearance = value;
            return this;
        }

        /**
         * Sets rm.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rm(final @Nullable Boolean value) {
            this.rm = value;
            return this;
        }

        /**
         * Sets now.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder now(final @Nullable Boolean value) {
            this.now = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mode(final @Nullable Mode value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets noAgent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder noAgent(final @Nullable Boolean value) {
            this.noAgent = value;
            return this;
        }

        /**
         * Sets prompt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder prompt(final @Nullable String value) {
            this.prompt = value;
            return this;
        }

        /**
         * Sets openSession.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder openSession(final @Nullable Boolean value) {
            this.openSession = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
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
         * Sets maxTurns.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder maxTurns(final @Nullable Long value) {
            this.maxTurns = value;
            return this;
        }

        /**
         * Sets subagents.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subagents(final @Nullable Long value) {
            this.subagents = value;
            return this;
        }

        /**
         * Sets minutes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder minutes(final @Nullable Long value) {
            this.minutes = value;
            return this;
        }

        /**
         * Sets callerKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder callerKey(final @Nullable String value) {
            this.callerKey = value;
            return this;
        }

        /**
         * Sets certifiedAhead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certifiedAhead(final @Nullable String value) {
            this.certifiedAhead = value;
            return this;
        }

        /**
         * Sets certificateMeantToEnd.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certificateMeantToEnd(final @Nullable Boolean value) {
            this.certificateMeantToEnd = value;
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
         * Sets certify.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder certify(final @Nullable Boolean value) {
            this.certify = value;
            return this;
        }

        /**
         * Sets steps.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder steps(final @Nullable Boolean value) {
            this.steps = value;
            return this;
        }

        /**
         * Sets rights.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rights(final @Nullable List<Right> value) {
            this.rights = value;
            return this;
        }

        /**
         * Sets toolGrants.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toolGrants(final @Nullable List<ToolGrant> value) {
            this.toolGrants = value;
            return this;
        }

        /**
         * Sets readLanded.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readLanded(final @Nullable List<String> value) {
            this.readLanded = value;
            return this;
        }

        /**
         * Sets projectServices.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder projectServices(final @Nullable Boolean value) {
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
         * Sets sources.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sources(final @Nullable List<ChosenSource> value) {
            this.sources = value;
            return this;
        }

        /**
         * Sets checkout.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkout(final @Nullable NewCheckout value) {
            this.checkout = value;
            return this;
        }

        /**
         * Sets hostDirectory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostDirectory(final @Nullable String value) {
            this.hostDirectory = value;
            return this;
        }

        /**
         * Sets hostDirectoryAccepted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hostDirectoryAccepted(final @Nullable Boolean value) {
            this.hostDirectoryAccepted = value;
            return this;
        }

        /**
         * Sets runtimeNoticeShown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtimeNoticeShown(final @Nullable String value) {
            this.runtimeNoticeShown = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StartRequest build() {
            return new StartRequest(
                    this.task,
                    this.short_,
                    this.display,
                    this.project,
                    this.agent,
                    this.provider,
                    this.credentialType,
                    this.waitForSignIn,
                    this.stopOnExit,
                    this.endWithAgent,
                    this.tokenHours,
                    this.upstream,
                    this.repository,
                    this.credentials,
                    this.parameters,
                    this.branch,
                    this.online,
                    this.from,
                    this.fromLanded,
                    this.goesOnIn,
                    this.noGate,
                    this.allRepositories,
                    this.readOnly,
                    this.result,
                    this.given,
                    this.screenGiven,
                    this.dryRun,
                    this.clearance,
                    this.rm,
                    this.now,
                    this.mode,
                    this.noAgent,
                    this.prompt,
                    this.openSession,
                    this.model,
                    this.effort,
                    this.maxTurns,
                    this.subagents,
                    this.minutes,
                    this.callerKey,
                    this.certifiedAhead,
                    this.certificateMeantToEnd,
                    this.conversation,
                    this.certify,
                    this.steps,
                    this.rights,
                    this.toolGrants,
                    this.readLanded,
                    this.projectServices,
                    this.place,
                    this.sources,
                    this.checkout,
                    this.hostDirectory,
                    this.hostDirectoryAccepted,
                    this.runtimeNoticeShown);
        }
    }
}
