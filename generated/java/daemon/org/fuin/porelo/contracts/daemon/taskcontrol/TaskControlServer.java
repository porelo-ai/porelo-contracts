package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves TaskControl. */
public interface TaskControlServer {
    /**
     * Agent binaries installed on this machine. An agent is started only when its program is new or
     * changed (path, size, modification time, inode or mode), so an unchanged machine is answered
     * in milliseconds. One that would not start for a lasting reason is asked again only once its
     * program changed; one that timed out or failed to start is asked again by the next call. A
     * second program saying a name another has already is in 'failures'.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    AgentsAnswer agents(Call<AgentsRequest> call) throws IOException;

    /**
     * Whether work could start here, asked before anything is created.
     *
     * <p>This exists because the only other way to find out was to start a task and read an exit
     * code and a stream of prose. It takes the same choices Start takes and answers from the same
     * code, so a check that says READY and a Start that refuses cannot disagree. A directory of the
     * host is the exception: it is no choice here, and Start may refuse it after READY as
     * HostDirectoryRefused.
     *
     * <p>What it CANNOT tell you: whether the credential is still valid at the provider. It answers
     * that something usable is stored under the name this run would look for, which is a different
     * claim.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CanStartAnswer canStart(Call<CanStartRequest> call) throws IOException;

    /**
     * The pull requests open from a branch of a checkout's own repository, in pages. The forge is
     * asked for every open one of the repository, and the branch's own are picked out, so a page
     * may be empty and still name a further one: that none is open is known only once cursor is
     * absent, and is an ordinary answer. One from a fork, or whose owner the forge does not say, is
     * left out. Reads alone; the forge is asked with the person's credential.
     *
     * <p>A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable
     * with MissingForgeToken, a forge that does not answer PlaceUnreadable with Unreachable, and a
     * shut vault VaultLocked.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CheckoutPullRequestsAnswer checkoutPullRequests(Call<CheckoutPullRequestsRequest> call)
            throws IOException;

    /**
     * Closes the open view of a task's virtual screen, whoever opened it. It ends the view alone,
     * never the task or a program on its screen. A view that does not end in time is answered
     * ViewNotClosed.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CloseViewAnswer closeView(Call<CloseViewRequest> call) throws IOException;

    /**
     * What this daemon offers and what it protects a task with, in one answer. A method of the task
     * core, every daemon answers it, one that offers nothing but the core too; on the person's own
     * socket alone, never on a task's.
     *
     * <p>functions names each function of this contract (as porelo-tasks-contract's parts list
     * names them) whose every method this daemon answers on the person's own socket: SignFor and
     * HandInFetched, which only a task's own socket carries, are not counted. A name says the
     * methods are there, never that a call of them succeeds. A client that needs one method relies
     * on its function's name and asks nothing else. HostDirectory has no method: its name says that
     * Start takes the members marked with it and does what they say.
     *
     * <p>protections names each protection this daemon keeps for a task of the standard runtime
     * that runs here now, as one of these words: "keeps_work_over_stop": the work of a task is kept
     * over a stop of its container, the files it wrote inside its workspace and outside it.
     * "no_new_privileges": nothing in a task's container gains a privilege it did not start with.
     * "capabilities_dropped": a task's container holds no capability beyond the few Porelo adds
     * back. "private_network": a task's container has a network namespace of its own, where its
     * firewall is loaded. "reaping_init": the first process of a task's container reaps every
     * process orphaned in it. "memory_limit": a task's container is held to a memory limit.
     * "processor_limit": a task's container is held to a processor limit. "process_limit": a task's
     * container is held to a limit on its number of processes. "security_label": the processes of a
     * task's container are confined by the machine's SELinux or AppArmor label: SELinux enforces
     * and podman labels its containers, or Porelo's AppArmor profile is in force for this Porelo.
     * Where neither holds, as for an account's own install under AppArmor, the word is not named;
     * tasks start there too. "egress_enforced": the programs and hooks the network block needs, to
     * load it and to change it, are there; each start proves the block in its own task and is
     * refused where it does not hold. "credentials_outside": a task gets stand-ins worthless
     * elsewhere, and the real credential stays outside its container. A property of this build's
     * start, which has no other way to hand a task a credential: no probe reads it. "gate": what
     * the git gate needs is there, so a task's work can be held for a person. The first eight are
     * what the container runtime keeps; the last four Porelo reads or keeps itself. A word stands
     * only where the probes it rests on (the same as porelo doctor's, without its proof; no
     * container is started) answered OK within 10 seconds: one that is degraded, unknown, could not
     * run or did not answer in time leaves its word out, and the call itself does not fail. Where a
     * start is refused on every task, no word is named: a podman that fails 'podman version',
     * answers a version that cannot be read or is below 5, or whose pause.pid names a process that
     * does not run, which fails every podman call; OpenSSH or pasta too old; the hooks not
     * registered; nft or nsenter missing, without which the hook that loads a task's firewall
     * refuses its container; or a runtime that tells no process of its tasks. A word says what is
     * kept when a task runs here now, never that the next start keeps it: each start still proves
     * its own and is refused where it does not hold. One whole reading of the probes is answered
     * again for 30 seconds from when it began, so a word may be that old; one that its 10 seconds
     * cut answers its own call alone. The functions are read at each call. What one task has is in
     * its own row: runtime names what it runs under, and lacks the protections it is without; a
     * task started without a gate is marked there.
     *
     * <p>Both lists are sets, in no order a client relies on. A word not named is a protection not
     * there; a word a client does not know is shown and not relied on.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DescribeAnswer describe(Call<DescribeRequest> call) throws IOException;

    /**
     * Who answers here, and which contracts it serves at which version. Answered at once, with no
     * probe behind it; what the daemon offers and protects is Describe's to say.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    InfoAnswer info(Call<InfoRequest> call) throws IOException;

    /**
     * Every task on this machine, running or stopped.
     *
     * <p>unrecognized names the containers named like a task that are not one: Porelo holds no
     * container id for them (made before it recorded one, or by something else), so no method acts
     * on them and none adopts them. A client shows them as what they are, never as tasks: removing
     * one removes what is in it.
     *
     * <p>startsHeld names what keeps the account's unattended starts back: a start that runs an
     * agent with nobody attached is refused StartsHeld while one stands. Absent where it was not
     * read; an empty list is none. restartedAt is when the host last started, ISO-8601 UTC, read
     * once per porelod process; absent where it cannot be read. usageReached names each agent and
     * provider whose usage limit an answer said is reached, for one of the account's credentials;
     * an empty list is none, as a fresh account answers. Absent only when the account's records
     * exist but cannot be read; a caller then takes every agent as reached. deputy says whether the
     * account's deputy runs; NONE while the account has none. starts names every start under way,
     * and every failed one while it is kept. A task's own socket never answers it.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ListAnswer list(Call<ListRequest> call) throws IOException;

    /**
     * Every project this machine knows, one row each.
     *
     * <p>A row whose file is "" can be started when carried is false and repositories is not empty:
     * a project whose recorded file is gone or does not read lists no repository, and that tells
     * the two apart.
     *
     * <p>A field that belongs to a function this daemon does not offer, as Describe names them, is
     * "", 0, false or absent, and that says nothing of the project. Each such field, with its
     * function: Projects carried, host, hostState, hostWhy, hostTakingDone, hostTakingTotal,
     * hostTakingSince, hostFileError, hostedHere, behind, behindMeasured, behindReason and
     * behindDetail, and of each repository ahead, aheadMeasured, central, centralWhy, carriedHere,
     * hostState, hostWhy, behind, behindMeasured, behindReason, behindDetail, keptHere and
     * subtrees; Gate mirror and pending, also of each repository; TaskCare prepared and
     * preparedState; Vault credentials; Egress each repository's egress.
     *
     * <p>Every project this machine knows about, alphabetically.
     *
     * <p>The list is assembled from what is durable: the gate mirrors, the tasks that exist, and
     * the project files task starts have recorded. A project appears here once somebody has run a
     * task with it - there is no registration step, because nobody would run one.
     *
     * <p>This is the method that makes the gate reachable from an interface. Pending, Review,
     * Approve, Reject and Start all take a project file path, and a client on another machine has
     * no filesystem here to find one in.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ProjectsAnswer projects(Call<ProjectsRequest> call) throws IOException;

    /**
     * Removes a task: its container, its state, and the workspace inside it.
     *
     * <p>Refuses rather than destroys, in three ways, and an interface should render each as a
     * question rather than an error:
     *
     * <p>STILL_RUNNING it is up. Stop it first, or pass force. HOLDS_WORK it holds commits that
     * never reached the gate. 'work' says what. Ask again with rescue to push them into the mirror
     * first, or force to discard them. NOTHING_KNOWS nothing could say what it holds, so nothing
     * was removed.
     *
     * <p>The record NOTHING_KNOWS rests on is written by Stop. Where that record lives decides
     * whether this guard survives a restart of the machine; see the note on the runtime directory.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RemoveAnswer remove(Call<RemoveRequest> call) throws IOException;

    /**
     * The file a task hands back, as the host took it, read from this machine's files alone: also
     * after its container is gone and after the task was removed, until the next start of its name,
     * which forgets it. The host takes the file at the task's end: at Done, at the end of a prompt
     * run, when a listing finds its agent ended or its container stopped, and at its removal; with
     * now also on this call, while the task runs or after it stopped, as long as its result folder
     * is there. The file taken at Done is final for that run and is kept as it was. Every other
     * take replaces an earlier file with a newer one, and a take that finds no usable file keeps
     * the earlier one. content is the file's UTF-8 text, only when state is "handed". Before
     * anything was taken this answers state "missing" with bytes 0. NoResultNamed for a task
     * started without Start's result; NoSuchTask for a name no task holds and nothing was kept for.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ResultAnswer result(Call<ResultRequest> call) throws IOException;

    /**
     * What a task's terminal session shows, read without attaching: for work in a terminal, which
     * has no log to follow. A snapshot, not a stream; a client asks again.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ScreenAnswer screen(Call<ScreenRequest> call) throws IOException;

    /**
     * The task shows its person a picture: a file in its /workspace. The daemon takes a copy out of
     * the container, never following a link, keeps it only when its bytes are a PNG, JPEG, WebP,
     * GIF or SVG within limits.shown_bytes, and numbers it in the task's own sequence. An SVG is
     * parsed on the host and written anew from an allowlist: no script, event handler,
     * foreignObject, style element, link, animation or reference outside the file; only the cleaned
     * SVG is kept. On the task socket only, and there only when the project's mcp.methods includes
     * Show: without it the socket does not carry the method (MethodNotFound). NotAllowed when the
     * project's limits.shown is 0; task must be that socket's task, else NotItsOwn. Past
     * limits.shown the oldest draft is pushed out. path is absolute under /workspace or relative to
     * it; one that leaves it (.., a link) is FileNameRefused. NotAPicture names the kind seen: png,
     * jpeg, webp or gif for one whose header states more than 16384 pixels a side or 100000000 in
     * all, or whose bytes end with its header; "svg" for an SVG of an XML version other than 1.0,
     * with a DOCTYPE, an entity, a processing instruction other than the XML declaration, more than
     * 10,000 elements, a depth over 64, or one too costly to draw (use references adding more than
     * 10,000 instances or leading back to themselves, a filter value past its bound, a side over
     * 16,384 pixels). PictureTooLarge names the bound, also for an SVG whose cleaned bytes exceed
     * it.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ShowAnswer show(Call<ShowRequest> call) throws IOException;

    /**
     * Starts a task: creates one that is not there, or brings back one that is stopped.
     *
     * <p>One verb, because the caller cannot know which case they are in - and pressing is not how
     * somebody should find out. That is what startAction on the listing is for. A task that is
     * already running is refused rather than started twice. One whose container is up but whose
     * agent's run has ended is run again (action RERUN, answered only when the agent ran).
     *
     * <p>Asked for a stream it sends lines as they happen; steps: true adds step-only answers. An
     * interface should show them: building an image takes minutes, and showing nothing for that
     * long is indistinguishable from having hung. Start answers when its start has ended, "now"
     * given or not; meanwhile the task is in List and Watch with its phase set, and Tail reads the
     * output.
     *
     * <p>On a host, a start that creates a task first has the host follow central once ('porelo
     * host follow') and is refused with exitCode 69, reason "central_behind", before anything is
     * made unless the host's copy of the repository then holds central's main: a copy behind
     * central that the follow could not move (a change of its workflows), one that diverged from
     * it, or a standing that cannot be read. Its line names the way back. A task brought back is
     * not asked, and neither is a guarded start from a checkout in 'default', which uses nothing of
     * the host's copy. CanStart does not ask the host to follow and does not answer this.
     *
     * <p>The task outlives this call and this connection either way. Closing the socket mid-build
     * does not cancel it; List shows it afterwards.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void start(Call<StartRequest> call, Answers<? super StartAnswer> answers) throws IOException;

    /**
     * Has an agent review one open pull request of a checkout's repository, in a task of 'default'.
     * The task of this checkout that reviews it already runs again; otherwise one is made, named
     * review-&lt;number&gt; or the next free name after it. The checkout is added to 'default' when
     * it is not in it yet.
     *
     * <p>The review is guarded or online, as online says: - guarded: its comments wait for release,
     * a change of code for approval. A new one has the rights reply, openThreads and push. -
     * online: a comment signed with the task's key goes out at once, an unsigned one waits for
     * release, and the agent may change no code. A new one has the rights reply and openThreads.
     *
     * <p>A task that runs again keeps its rights and its class. It runs only when online names that
     * class; otherwise it is ReviewKeepsClass, in both directions, and nothing was made.
     *
     * <p>CanStart answers for a new review with the checkout, the pull request as place, the rights
     * of its class, and online for an online one; for a guarded one that runs again with its name
     * and without rights. It does not answer ReviewWorking, ReviewKeepsClass or SeveralReviews. An
     * online review needs the person's key, a new one and one that runs again: without it CanStart
     * answers SIGNING_KEY_MISSING with addKeyCommand, and the start ends with reason
     * certification_refused before anything is made. CanStart refuses online beside the name of a
     * task that is there, so for an online one that runs again it is asked as for a new one:
     * SIGNING_KEY_MISSING then holds for it too, while any other answer is about a new review and
     * says nothing sure of this one.
     *
     * <p>It lasts as long as the agent's run and outlives this call, as a Start with a prompt does.
     * Whatever refuses it before the start is an error, and nothing was made; what the start itself
     * refuses is a final reply whose start carries reason and exitCode. A first start in the
     * checkout is asked and confirmed before, by FirstStart and ConfirmFirstStart. One of another
     * repository is PlaceUnreadable with NotInProject, one the forge does not know
     * NoSuchPullRequest.
     *
     * <p>A forge this machine does not know is UnknownForge, a missing credential PlaceUnreadable
     * with MissingForgeToken, a forge that does not answer PlaceUnreadable with Unreachable, and a
     * shut vault VaultLocked. Several tasks that review it are SeveralReviews, also while the agent
     * of one works; ReviewWorking is for the only one.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void startReview(Call<StartReviewRequest> call, Answers<? super StartReviewAnswer> answers)
            throws IOException;

    /**
     * Stops a task and the helpers Porelo started beside it.
     *
     * <p>The container is stopped, NOT removed: its filesystem is the task's workspace, so removing
     * it would throw away the agent's work. Removal is Remove's decision, and asking for it here is
     * what purge used to do.
     *
     * <p>On the way down it writes what the task holds, while that is still knowable - whoever
     * removes it later cannot ask the container itself.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    StopAnswer stop(Call<StopRequest> call) throws IOException;

    /**
     * Ends a start under way, whoever began it, before its container exists and after.
     *
     * <p>What the start made for a new task is taken away. A task that was there before, brought
     * back or run again, is stopped and keeps its work. The call that began the start is answered
     * with reason "start_stopped".
     *
     * <p>Either the start is ended or it succeeds, never both: once its task is handed to its
     * session or its run, this answers ALREADY_OVER and touches nothing, and Stop ends the task.
     * Not served on a task's own socket, which answers MethodNotFound.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    StopStartAnswer stopStart(Call<StopStartRequest> call) throws IOException;

    /**
     * Reads one of a task's log files, and asked for a stream follows it as it is written.
     *
     * <p>The log name is checked against the files that are there rather than resolved as a path.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void tail(Call<TailRequest> call, Answers<? super TailAnswer> answers) throws IOException;

    /**
     * The same answer, again whenever it changes.
     *
     * <p>Called without asking for a stream this answers once, exactly as List does, so a client
     * that cannot stream is not locked out of the data.
     *
     * <p>Asked for a stream it sends the whole list on every change and nothing in between. The age
     * in state is deliberately not a change: it moves on its own, and a view that redrew for it
     * would redraw every second forever.
     *
     * <p>startsHeld, restartedAt, usageReached and deputy as List answers them; a hold set or
     * lifted, a limit recorded, cleared or ended, a change of the deputy's state, one of a task's
     * heldRevision and a view opened or ended are each a change. So is each change of a start, sent
     * at most once a second for one start; a start that begins, fails or goes is always sent. On a
     * task's own socket a change of a start alone sends nothing.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void watch(Call<WatchRequest> call, Answers<? super WatchAnswer> answers) throws IOException;
}
