package org.fuin.porelo.contracts.daemon.projects;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves Projects. */
public interface ProjectsServer {
    /**
     * Adds a repository to 'default' by its address - named by hand or picked from a forge's list.
     * The same address again answers the entry already there. Refused with Failed for a name that
     * is taken or is not a repository name, and with a checkout when the record of kept addresses
     * cannot be read, with nothing added, or not written: the repository is then added, and the
     * same call again takes over.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    AddToDefaultAnswer addToDefault(Call<AddToDefaultRequest> call) throws IOException;

    /**
     * A person's yes to the settings a SETTINGS_NOT_ALLOWED answer showed, for a repository of
     * 'default', or of the project named, which CanStart was asked about. outcome is ALLOWED, after
     * which CanStart answers READY for them, or CHANGED when porelo.yml moved since the hash was
     * answered: nothing is allowed, and CanStart shows the new list. A name that is no repository
     * of the project is CHANGED too, with nothing to allow.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    AllowSettingsAnswer allowSettings(Call<AllowSettingsRequest> call) throws IOException;

    /**
     * What backups have been taken of a project's mirror.
     *
     * <p>A bundle is written wherever an operator names it, so nothing could work this out
     * afterwards - this is read from a record written when each one was taken. An interface cannot
     * offer to restore from a list it cannot read, which is what this is for.
     *
     * <p>Newest first. Empty is an ordinary answer: a project nobody has backed up, or one backed
     * up by a Porelo older than the record.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    BackupsAnswer backups(Call<BackupsRequest> call) throws IOException;

    /**
     * Checks a draft project.yml against this machine, before a person commits it. 'refused' is
     * what Porelo refuses anywhere and blocks the commit; 'refusedHere' is what this machine's
     * follow would refuse (an egress set it does not have); 'warnings' is what only this machine
     * lacks, or a key a later Porelo may know.
     *
     * <p>A section under 'mail.transports' is asked of that transport here, when it is installed
     * and its describe lists 'settings': what it refuses anywhere comes back in 'refused', what it
     * warns of in 'warnings', each beginning 'mail.transports.&lt;scheme&gt;: '. A transport that
     * does not offer the check leaves its section open.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CheckProjectFileAnswer checkProjectFile(Call<CheckProjectFileRequest> call) throws IOException;

    /**
     * Clears a project from this machine, or with no project the whole account, in one step -
     * 'porelo project clear' and 'porelo clear', from the same code.
     *
     * <p>Per project: its tasks with their workspaces and mailboxes (refused originals included),
     * its mirrors and image, its conversation through the transport's 'clear' and what this machine
     * kept for it, and its deploy keys from the vault. The account: every project, the built-in
     * project's tasks, then what each transport keeps for the account. The vault, the person's keys
     * and the packages stay.
     *
     * <p>What only a person's credentials can remove is answered, never attempted: the deploy keys
     * at the forges (keys) and this machine's line in each project's machine-signers (signer). Run
     * twice, the second answer has no items.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ClearAnswer clear(Call<ClearRequest> call) throws IOException;

    /**
     * A person's yes to the text a hash names: writes a new porelo.yml into the checkout, adds the
     * checkout to 'default' and allows what its repository settings ask, so the following start
     * asks nothing again. For an existing project.yml it makes this machine's copy the project,
     * which a start by the project's name reads whatever the checkout then holds. A No has no call,
     * and nothing is kept. The lookup FirstStart made answers the yes; one no longer kept is made
     * anew, through proxy as FirstStart takes it, and a text that changed with it is MOVED_ON.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ConfirmFirstStartAnswer confirmFirstStart(Call<ConfirmFirstStartRequest> call)
            throws IOException;

    /**
     * The repositories of the project 'default': where work goes on a repository that no other
     * project names. Every machine has 'default', its settings are Porelo's ('guarded', nothing
     * reachable beyond the agent's provider, blocked connections refused, no conversation), and it
     * is never removed. A task is started in it with Start(project: "default", repository:
     * &lt;name&gt;) like any other. Removing it, giving its tasks egress or a credential, and
     * choosing another upstream are refused, naming a project repository as the way.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DefaultRepositoriesAnswer defaultRepositories(Call<DefaultRepositoriesRequest> call)
            throws IOException;

    /**
     * Removes one backup: the bundle file and the record of it.
     *
     * <p>The bundle may be somebody's only copy of work that never reached the gate, so this takes
     * the path rather than an index - a list that shifted between reading it and acting on it would
     * otherwise delete a different backup than the one somebody chose.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DeleteBackupAnswer deleteBackup(Call<DeleteBackupRequest> call) throws IOException;

    /**
     * Retired: always answers DeployKeyRefused. Git uses the person's own ssh key for an ssh
     * address, or a credential declared for the git instance and person at an HTTPS address.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DeployKeyAnswer deployKey(Call<DeployKeyRequest> call) throws IOException;

    /**
     * What a first start in a checkout on this computer is to do, changing no checkout or project.
     * outcome is ASK_NEW (nothing is configured and something was recognized), ASK_UNKNOWN_FILE (a
     * project.yml this machine has not approved), KNOWN (nothing to ask), NOT_DEFAULT (a repository
     * of an organization's project), NO_PLUGIN or NOTHING_RECOGNIZED. A new draft is porelo.yml and
     * project is 'default'; an existing porelo.yml is KNOWN, with its settings still checked by
     * CanStart. An existing local project keeps its project.yml approval and the files it names.
     * found, hosts and marked are for a person to read before a yes, and 'marked' names the hosts
     * only the checkout names, in no curated set, for which a yes is not the default. file is the
     * text that would be written; for a project.yml already there, every line of it and of each
     * file it names, under a line '--- &lt;name&gt; ---', made printable. hash is what the answer
     * names: exactly the draft's text and filename, or an existing project file and each file it
     * names, with their names. An interface then starts as usual, by the project's name. refusal
     * says why a project.yml here cannot be taken, for a person to read as a warning, and ""
     * otherwise: the outcome is then ASK_UNKNOWN_FILE with no file and no hash, and the start goes
     * on in 'default' without it. notes are for a person to read above the question, for any
     * outcome: an adapter that failed or was refused, what an adapter read and could place nowhere,
     * and a lookup that failed. An approved local project's checkout gets one line of advice about
     * porelo.yml, once per checkout on this machine, remembered in state. A note is not part of
     * what a hash names. Where a file would be made, each adapter first looks up what it read
     * (Resolve), the one time an adapter opens a connection for its answer: the lines it fetched
     * are in found, each 'image line' whole, and in the file and its hash. proxy holds the caller's
     * HTTP_PROXY, HTTPS_PROXY, NO_PROXY and their lower-case forms, as its environment has them;
     * only these names are read, and only an adapter's process gets them. They never appear in an
     * answer, a note or a log. Without proxy, an adapter looks up with none. fileName names the
     * file a yes writes or approves: "porelo.yml" for a new repository draft in 'default',
     * "project.yml" for an existing local project, or "" when no file is named.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    FirstStartAnswer firstStart(Call<FirstStartRequest> call) throws IOException;

    /**
     * Every repository the person's forge credentials on this machine reach, by instance and full
     * name, each instance read through its adapter. An instance that cannot answer is named in
     * refused, and the others still answer.
     *
     * <p>A reading is kept for ten minutes. reading names the whole of it, and given again with
     * another search it is searched without asking a forge; one no longer kept answers
     * ForgeReadingGone, and the caller asks without it. When the rows do not fit one message,
     * repositories holds the first and paged says how ForgeRepositoriesPage gives the rest.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ForgeRepositoriesAnswer forgeRepositories(Call<ForgeRepositoriesRequest> call)
            throws IOException;

    /**
     * The rest of a ForgeRepositories answer, page by page, in its order.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ForgeRepositoriesPageAnswer forgeRepositoriesPage(Call<ForgeRepositoriesPageRequest> call)
            throws IOException;

    /**
     * Forgets what KeepSubtreeSource kept for one directory; forgotten is false when nothing was.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ForgetSubtreeSourceAnswer forgetSubtreeSource(Call<ForgetSubtreeSourceRequest> call)
            throws IOException;

    /**
     * What a host offers, so a person can compare it with what they were told.
     *
     * <p>Shown, never recorded: recording is TrustHostKey, which takes the fingerprint back.
     * Accepting a host key on first use would be easier and is exactly what an interception looks
     * like, so this machine refuses to decide it - attended or not, because a timer that learns a
     * host at three in the morning has answered the question this refuses to answer.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    HostKeysAnswer hostKeys(Call<HostKeysRequest> call) throws IOException;

    /**
     * Keeps where one subtree of a checkout comes from, on this machine and never in the
     * repository: its address, its branch and, where the project's builds do not read it, its build
     * source. Replaces what was kept for it. Answers the subtree as Subtrees then reads it.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    KeepSubtreeSourceAnswer keepSubtreeSource(Call<KeepSubtreeSourceRequest> call)
            throws IOException;

    /**
     * Takes a repository out of 'default' on the person's word, through the same removal
     * RemoveFromDefault and 'porelo project default remove' make: its mirror, and anything waiting
     * in it, stays, and this machine's deploy key for it is forgotten and answered in 'keys'.
     * Refused with DefaultRepositoryInUse while a task of 'default' works on it, and with
     * NoSuchDefaultRepository for a name 'default' does not have; either way nothing is removed.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LeaveDefaultAnswer leaveDefault(Call<LeaveDefaultRequest> call) throws IOException;

    /**
     * The repositories of 'default' that a project of the organization names: the project that
     * names the checkout's origin (or the address) and its key for the repository there. A start
     * from such a checkout goes into that project; the repository stays in 'default' until the
     * person takes it out with LeaveDefault, which an interface offers beside this row. Empty when
     * the organization names none of them.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    NamedDefaultRepositoriesAnswer namedDefaultRepositories(
            Call<NamedDefaultRepositoriesRequest> call) throws IOException;

    /**
     * The keys a project file may hold in each section, as this machine's Porelo knows them - for
     * an editor built from what the machine would accept. 'sections' maps a section ("" is the top
     * level; 'mail.peers.&lt;peer&gt;' and 'repositories.&lt;repository&gt;' stand for each named
     * one) to its keys; 'open' names what Porelo does not check - the project's own names and each
     * transport's settings. 'keys' describes every key in 'sections', so a form a person new to
     * Porelo can fill is built from Porelo's own words.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ProjectFileSchemaAnswer projectFileSchema(Call<ProjectFileSchemaRequest> call)
            throws IOException;

    /**
     * Asks every installed ecosystem adapter what it recognizes in a repository of 'default' and
     * merges the answers into a project.yml draft, as 'porelo project init' does: one
     * implementation, two renderings. Streamed: one reply per adapter as it answers, carrying
     * 'adapter', then a last reply carrying 'proposal'; asked for no stream it is refused with
     * StreamRequired. Nothing is written and nothing is recorded - TakeProposal records the
     * person's answer. Only a repository of 'default' added from a checkout on this machine is
     * read, as the person sees it; any other is refused with NotProposable and stays UNASKED. A
     * credential is named by its id alone: no reply carries a value. An older daemon answers
     * MethodNotFound, which a client reads as "this machine cannot propose".
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void proposeProject(
            Call<ProposeProjectRequest> call, Answers<? super ProposeProjectAnswer> answers)
            throws IOException;

    /**
     * The model a start on the project would run on for each provider this machine knows, when the
     * start names none: the repository's porelo.yml's for that provider, else project.yml's
     * (providers.&lt;provider&gt;.model), else the agent's own default. So New work shows it before
     * starting. A file that does not read, or names a provider this machine does not know, is
     * Failed, as Start refuses it.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ProviderModelsAnswer providerModels(Call<ProviderModelsRequest> call) throws IOException;

    /**
     * Shows what nothing on this machine owns any more, and removes it with apply - what 'porelo
     * prune' does. Orphaned means only: a project with no running task and no readable project
     * file, with its mirrors, image, build context and stopped tasks; what is kept for a task whose
     * container is gone; and images, build contexts, records and vault entries named after a
     * project that exists nowhere. A running task and a placed project are never in it.
     *
     * <p>What holds work nobody has looked at - a push nobody reviewed, a stopped task's workspace,
     * a message waiting for a person - is in 'keeps', saying what in 'holds', and stays unless
     * includingWork. Without apply nothing is removed and 'removes' is what would go.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    PruneAnswer prune(Call<PruneRequest> call) throws IOException;

    /**
     * Brings the named directories up to their sources' branches with git subtree pull --squash, in
     * the checkout on this machine. Each commit's message names the directory and the commit alone,
     * never what the source's own commits say. On a stream one reply for each directory's change of
     * state; without one, the last directory's end alone. A directory that fails leaves the
     * checkout as it was before it, and the rest are still pulled.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void pullSubtrees(Call<PullSubtreesRequest> call, Answers<? super PullSubtreesAnswer> answers)
            throws IOException;

    /**
     * Takes a repository out of 'default'. Its mirror, and anything waiting in it, stays. 'removed'
     * is false when 'default' has no repository of that name. This machine's deploy key for it is
     * forgotten and answered in 'keys', as RemoveProject answers them, so it is removed at the
     * forge too. The addresses kept for its subtrees are forgotten, those AddToDefault took over
     * included; what is kept for the checkout they came from stays, unless that checkout is the
     * repository's upstream itself.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RemoveFromDefaultAnswer removeFromDefault(Call<RemoveFromDefaultRequest> call)
            throws IOException;

    /**
     * Removes a project of this machine alone: a file a person wrote, and what Porelo built for it.
     *
     * <p>It deletes, so it refuses first: a mirror may hold pushes nobody has reviewed and tasks
     * may still be up. A project of the organization and 'default' are refused with NotAllowed, and
     * a name this machine does not list with NoSuchProject.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RemoveProjectAnswer removeProject(Call<RemoveProjectRequest> call) throws IOException;

    /**
     * The branches of one repository, as its address answers git, with the person's credential for
     * it and never through a forge's API. Exactly one of address and project with repository is
     * given, else InvalidParameter. search, reading and paged as in ForgeRepositories. An empty
     * repository answers no branches. Refused as UnknownHostKey and UpstreamUnreadable.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RepositoryBranchesAnswer repositoryBranches(Call<RepositoryBranchesRequest> call)
            throws IOException;

    /**
     * The rest of a RepositoryBranches answer, page by page, in its order.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RepositoryBranchesPageAnswer repositoryBranchesPage(Call<RepositoryBranchesPageRequest> call)
            throws IOException;

    /**
     * Restores a project's mirror from a bundle.
     *
     * <p>Refuses when the mirror holds pushes nobody has reviewed, and names them. Those exist ONLY
     * in the mirror - not on the upstream, not in a workspace, not in the bundle being restored -
     * so overwriting one destroys the only copy. Same outcome name as DeleteProject and Stop, for
     * the same situation.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RestoreBackupAnswer restoreBackup(Call<RestoreBackupRequest> call) throws IOException;

    /**
     * The subtrees of a checkout, from the git-subtree lines of its history, by directory, each
     * with its address, its branch and whether it was squashed. Exactly one of checkout, a path on
     * this machine, and project with repository is given, else InvalidParameter. Asks each address
     * kept or made whether its branch moved, never one only suggested, whose movedWhy says so;
     * writes nothing. submodules names the submodules at the checkout's HEAD, which refuse a start
     * beside a subtree. origin is the checkout's own address without a credential, "" when it has
     * none or when a credential in it cannot be told apart, and branch the one checked out, "" when
     * none is.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    SubtreesAnswer subtrees(Call<SubtreesRequest> call) throws IOException;

    /**
     * Measures one repository's distance from its upstream, now.
     *
     * <p>Its own operation on purpose. The distance is otherwise measured on a timer and read from
     * a record, because measuring reaches the network - and a listing that fetched would make the
     * queue cost what a listing must not. So this cannot be a flag on a read; it is something
     * somebody asked for.
     *
     * <p>It goes through the same measurement the timer uses and writes the same record, so a
     * triggered fetch and a timed one cannot disagree about how far behind a project is, and
     * Projects shows whichever ran last without being told.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    SyncUpstreamAnswer syncUpstream(Call<SyncUpstreamRequest> call) throws IOException;

    /**
     * Brings the file of a project Project.carried names, as a start would. For a person's act,
     * never for a list: it fetches once, and on a host replaces the person's forge token.
     *
     * <p>A refusal is an answer: file is "", reason is the contract's word, and words say it to a
     * person. On success reason and words are "". A name this machine does not carry for this
     * person is reason "not-carried" and writes nothing.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    TakeProjectAnswer takeProject(Call<TakeProjectRequest> call) throws IOException;

    /**
     * Records the person's answer to a proposal for a repository of 'default': ASKED, whichever the
     * choice, so no interface asks again. TOOLS and TOOLS_AND_DRAFT ask the adapters again and
     * write the tools they found as the checkout's .porelo.yml, with a line in its
     * .git/info/exclude so no tracked file changes, or for a repository added by address, read from
     * its mirror's export, under $XDG_CONFIG_HOME/porelo/projects/default/&lt;repository&gt;/;
     * nothing is written when they found none, and a .porelo.yml that is there is never written
     * over (NotProposable, reason configured). TOOLS_AND_DRAFT also answers the project.yml draft,
     * which the person files themselves. Nothing is recorded when any of it fails. Refused as
     * ProposeProject is, and the repository then stays UNASKED.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    TakeProposalAnswer takeProposal(Call<TakeProposalRequest> call) throws IOException;

    /**
     * Records ONE key for a host: the one a person confirmed.
     *
     * <p>The fingerprint comes from them, not from here. The host is asked again and the key is
     * recorded only if it still offers that one - which is what stops a key that arrived between
     * being shown and being confirmed from being the one written down.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    TrustHostKeyAnswer trustHostKey(Call<TrustHostKeyRequest> call) throws IOException;

    /**
     * The same answer, again whenever it changes.
     *
     * <p>Called without asking for a stream this answers once, exactly as Projects does, so a
     * client that cannot stream is not locked out of the data.
     *
     * <p>Asked for a stream it sends the whole list on every change and nothing in between. Unlike
     * Watch there is no age to exclude: every field here is a count, a state or a recorded moment,
     * and "behindMeasured" moving IS a change - the age an interface draws beside the number resets
     * with it.
     *
     * <p>Slower than Watch on purpose. A scan runs the container runtime and reads the gate's refs
     * for every project, and what it answers changes on human timescales: a project created, a push
     * arriving at the gate, an environment prepared. The one place where latency costs something
     * real is Prompts, where a question expires; work waiting at the gate has no deadline.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void watchProjects(
            Call<WatchProjectsRequest> call, Answers<? super WatchProjectsAnswer> answers)
            throws IOException;
}
