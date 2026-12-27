package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Why work could not start here, or that it could.
 *
 * <p>New values may appear; render an unrecognised one rather than throwing, by the same rule as
 * every other enumeration here. The three that mean different ACTIONS are NO_PROVIDER_CHOSEN (pick
 * a provider), CREDENTIAL_MISSING (store a secret) and VAULT_LOCKED (unlock it) - showing any of
 * those as another is telling somebody to do the wrong thing.
 *
 * <p>- `READY`: Nothing is in the way. - `NO_PROJECT_FILE`: The project file is not there, or
 * cannot be read. - `BAD_TASK_NAME`: The task name is one Start would refuse: lowercase letters,
 * digits and inner hyphens, not only digits, and 'porelo-&lt;project&gt;-&lt;task&gt;' at most 64
 * characters, which no shorter form of a new task's container name exceeds. 'detail' says which. -
 * `PARAMETER_REFUSED`: A value handed in is one project.yml's 'parameters:' does not allow, names
 * no declaration, or a required one is missing. 'detail' names it and what is allowed. Answered in
 * every mode: no value nothing allows reaches a task. - `BRANCH_REFUSED`: The task's branch at the
 * forge - named with 'branch', or made by project.yml's branch.template from the task's name and
 * values - is not one branch.pattern accepts or git can name, or the template names a value the
 * start does not give. 'detail' names the branch and the pattern. - `NO_REPOSITORY_CHOSEN`: No
 * repository was named and Start never picks one, not even for a project that has exactly one.
 * Somebody chooses a REPOSITORY; Project.repositories lists them, its own first, and 'detail' names
 * them too. This is the outcome a start dialog turns into its required choice. -
 * `UNKNOWN_REPOSITORY`: A repository was named and the project has none of that name. 'detail'
 * lists what it has. - `UNKNOWN_HOST_KEY`: The chosen repository is reached over ssh at a host this
 * machine never met. 'host' names it and 'hostKeys' says what it offers now: a person confirms one
 * with TrustHostKey against what its owner publishes, then asks again. Before, the start went ahead
 * without a gate. - `UPSTREAM_KEY_REFUSED`: The chosen repository's upstream was read as the gate's
 * clone would read it, and could not be, with no mirror yet for the task to start from. Asked last,
 * once everything else is ready, because it reaches the network. 'detail' says what was tried and
 * ends with the command that fixes it. With a mirror there, the start goes on from it and Start
 * prints why among its output lines: CanStart answers READY and does not ask the network. A
 * successful read counts for 30 seconds, so a dialog that asks again while a person chooses does
 * not reach the upstream each time; a refusal is never kept, so asking again after a fix sees it.
 * The host refused what was offered: no key it accepts, or a token it does not. 'detail' names what
 * was offered - nothing stored, or which vault entry. - `UPSTREAM_NOT_FOUND`: The host answered and
 * has no such repository, or none the credential may read. - `UPSTREAM_UNREACHABLE`: Nothing
 * answered: no route, no such name, a timeout of ten seconds. - `UPSTREAM_UNREADABLE`: Anything
 * else; 'detail' carries git's own last line. - `NO_AGENT`: Nothing is installed to run. A task
 * with no agent can still be started as a plain shell, so this is not "the machine is broken". -
 * `UNKNOWN_AGENT`: A name was given and nothing is installed under it. - `SEVERAL_AGENTS`: Several
 * are installed and none was named. Somebody chooses an agent. - `NO_PROVIDER_CHOSEN`: The agent
 * names no default provider and none was chosen. Somebody chooses a PROVIDER - not a secret, which
 * is why this is not folded into CREDENTIAL_MISSING. - `UNKNOWN_PROVIDER`: The provider asked for
 * is not declared on this machine. - `WRONG_DIALECT`: The provider is declared but does not serve
 * the dialect this agent speaks. - `UNKNOWN_TO_AGENT`: The agent speaks each provider's own wire
 * format ('native') and lists the providers it knows, and the one asked for is not among them: it
 * would be told only the name, and fail inside the task. 'detail' names the agent, the provider and
 * the ones it knows. - `VAULT_LOCKED`: The vault cannot be read, so this question cannot be
 * answered yet. NOT a missing credential: the one thing that helps is unlocking, and telling
 * somebody to store a secret they already have is the instruction that cannot help them. -
 * `CREDENTIAL_MISSING`: The vault is readable and holds nothing under the name this run would look
 * for. 'credential' names it. - `CREDENTIAL_UNUSABLE`: Something is stored and cannot be brokered -
 * the wrong kind for this provider. 'detail' says what. - `UNKNOWN_DESTINATION`: A credential the
 * project or the run names is for a destination nobody declared here, or the run points one of the
 * project's elsewhere. 'credential' names it; 'detail' says whether the project or the run named
 * it. Start refuses the same case with NoSuchDestination, before anything is launched. -
 * `AUTHORIZATION_NEEDED`: A credential the project or the run names is one a person grants
 * (oauth-device, oauth-code), and nobody has granted it. 'credential' names the entry; 'detail'
 * gives the command that grants it, and Authorize is how an interface grants it. Start refuses an
 * unattended or agent run for it; a shell starts with a warning. A grant that ended at the service
 * is not seen here: it is found when spent. - `HOST_SERVICES_NEED_A_GATE`: The start would have no
 * gate (noGate), and the project declares host services, which a task reaches at the gate's
 * address. 'detail' names them. Start refuses the same case before anything is created. -
 * `ALL_REPOSITORIES_REFUSED`: allRepositories was asked beside an option that names one repository
 * or its gate: repository, branch or noGate. 'detail' names them, in the words Start refuses with
 * (exitCode 64). - `READ_ONLY_REFUSED`: readOnly was asked beside an option it cannot go with:
 * allRepositories, branch, from, noGate or upstream. 'detail' names them, in the words Start
 * refuses with (exitCode 64). - `LANDED_REFUSED`: fromLanded names work the task cannot start on:
 * none that landed in this repository, several branches with none named, another commit than the
 * one pinned, or an option it cannot go with. 'detail' says which, in the words Start refuses with
 * (exitCode 64, or 65 for a commit that moved). - `PULL_REQUEST_REFUSED`: goesOnIn names a pull
 * request the task cannot go on in, or stands beside an option it cannot go with. 'detail' says
 * why, in the words Start refuses with (exitCode 64, or 65 for one that ended or moved). -
 * `GIVEN_REFUSED`: given holds a name that is no file's, more than 16 files, one over 1 MiB, or
 * more than one message carries. 'detail' says which, in the words Start refuses with (exitCode
 * 64). - `EFFORT_REFUSED`: effort names a value the agent does not list in its efforts, or the
 * agent lists none. 'detail' names the agent and the values it takes, in the words Start refuses
 * with (exitCode 64). - `SUBAGENTS_REFUSED`: project.yml's limits.subagents, or the repository's,
 * asks the agent for more subagents at the same time than its definition says it can enforce.
 * 'detail' names the agent and where the number came from, in the words Start refuses with
 * (exitCode 64). - `MODEL_REFUSED`: The model the start would settle - the repository's
 * porelo.yml's or project.yml's for the provider - is one the agent cannot take: its definition
 * declares no model flag. 'detail' names the model and the file. Start refuses the same case before
 * anything is created (exitCode 2). - `SETTINGS_NOT_ALLOWED`: In 'default', the repository's
 * porelo.yml, or the person's .porelo.yml beside it, sets something other than the project does,
 * its image among it, and this machine has not allowed exactly that; or, in a project written on
 * this machine, the repository's porelo.yml, which nobody signs, adds a base image, a line or a
 * variable to the image that this machine has not allowed. settingsToAllow lists what is new,
 * changed or removed since the last allowance (the first time, all of it); settingsHash names the
 * whole state asked for now. AllowSettings with that hash allows it, and asking again answers READY
 * until the files ask for something else. Start refuses the same case, and asks in a terminal. -
 * `SETTINGS_UNSIGNED`: In an organization's project, a commit that changed the repository's
 * porelo.yml is not signed by a project admin or a developer with access to that repository. 'file'
 * and 'commit' name it, 'detail' says it in words; a history rewritten under the change this
 * machine took last is refused the same way, with 'commit' "". Nothing here can allow it: a person
 * signs with their own commit. - `HOST_UNREAD`: /etc/porelo-host holds a host.yml the
 * installation's kind cannot be read from (not root's alone, not YAML, or no installation local or
 * host), or the directory's owner and mode cannot be read, so whether this machine is a host cannot
 * be said; the directory without host.yml is no host. 'detail' names the file and why. Answered
 * whatever else would be; Start refuses every start the same way (exitCode 65). -
 * `SOURCES_REFUSED`: A source - chosen, or a subtree of the repository's checkout - cannot take
 * part. 'sources' says which and why. Start refuses the same case as SourcesRefused. -
 * `CHECKOUT_REFUSED`: The new checkout cannot be made where 'checkout' says. 'checkoutReason' says
 * why. Start refuses the same case as CheckoutRefused. - `MEMORY_SHORT`: On a host where each
 * person has a memory bound, too little of it is free for one more task. 'detail' says how much the
 * person may use, how much is in use and how much is free. Stopping a task helps. Wherever Start
 * would refuse with reason memory_short (exitCode 75), this is answered before every other
 * obstacle; what Start refuses before it looks at the memory, as with HOST_UNREAD, keeps its own
 * answer. - `RUNTIME_UNAVAILABLE`: The runtime the project asks for cannot run a task here: it is
 * missing, unreadable, older than this Porelo accepts, not to be trusted or being taken out, or a
 * task's bounds cannot be set under it. 'detail' says which, and the command that helps where one
 * does. - `ONLINE_REFUSED`: online was asked and the task cannot be online: its repository is not
 * one of 'default', there is neither a configured central forge nor an origin, the task is brought
 * back, the machine is a host with its own forge, or online stands beside noGate, readOnly or
 * allRepositories. Also, for a guarded start too, when the checkout's own files set security_class.
 * 'detail' says which, in the words Start refuses with (exitCode 64). - `FORGE_CREDENTIAL_MISSING`:
 * No credential of the person's answers what the task will need at its forge: PUSH for an online
 * start, REVIEW for one at a pull request, both for one that is both, the first one missing named.
 * A guarded start from a checkout at no pull request needs none, nor does a central repository that
 * is a folder of this machine. missingForgeCredential says which and the command that helps. Read
 * from this machine's records alone, so one missing for fetching alone does not hold a start back
 * here. SIGNING_KEY_MISSING is answered before it. Start refuses the same case with reason
 * credential_refused (exitCode 69). - `SIGNING_KEY_MISSING`: An online start, and the person's ssh
 * agent holds no Ed25519 key; a key of another type does not count. addKeyCommand adds one. Start
 * refuses the same case with reason certification_refused (exitCode 65).
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class StartOutcome {
    /** READY. */
    public static final String READY = "READY";

    /** NO_PROJECT_FILE. */
    public static final String NO_PROJECT_FILE = "NO_PROJECT_FILE";

    /** BAD_TASK_NAME. */
    public static final String BAD_TASK_NAME = "BAD_TASK_NAME";

    /** PARAMETER_REFUSED. */
    public static final String PARAMETER_REFUSED = "PARAMETER_REFUSED";

    /** BRANCH_REFUSED. */
    public static final String BRANCH_REFUSED = "BRANCH_REFUSED";

    /** NO_REPOSITORY_CHOSEN. */
    public static final String NO_REPOSITORY_CHOSEN = "NO_REPOSITORY_CHOSEN";

    /** UNKNOWN_REPOSITORY. */
    public static final String UNKNOWN_REPOSITORY = "UNKNOWN_REPOSITORY";

    /** UNKNOWN_HOST_KEY. */
    public static final String UNKNOWN_HOST_KEY = "UNKNOWN_HOST_KEY";

    /** UPSTREAM_KEY_REFUSED. */
    public static final String UPSTREAM_KEY_REFUSED = "UPSTREAM_KEY_REFUSED";

    /** UPSTREAM_NOT_FOUND. */
    public static final String UPSTREAM_NOT_FOUND = "UPSTREAM_NOT_FOUND";

    /** UPSTREAM_UNREACHABLE. */
    public static final String UPSTREAM_UNREACHABLE = "UPSTREAM_UNREACHABLE";

    /** UPSTREAM_UNREADABLE. */
    public static final String UPSTREAM_UNREADABLE = "UPSTREAM_UNREADABLE";

    /** NO_AGENT. */
    public static final String NO_AGENT = "NO_AGENT";

    /** UNKNOWN_AGENT. */
    public static final String UNKNOWN_AGENT = "UNKNOWN_AGENT";

    /** SEVERAL_AGENTS. */
    public static final String SEVERAL_AGENTS = "SEVERAL_AGENTS";

    /** NO_PROVIDER_CHOSEN. */
    public static final String NO_PROVIDER_CHOSEN = "NO_PROVIDER_CHOSEN";

    /** UNKNOWN_PROVIDER. */
    public static final String UNKNOWN_PROVIDER = "UNKNOWN_PROVIDER";

    /** WRONG_DIALECT. */
    public static final String WRONG_DIALECT = "WRONG_DIALECT";

    /** UNKNOWN_TO_AGENT. */
    public static final String UNKNOWN_TO_AGENT = "UNKNOWN_TO_AGENT";

    /** VAULT_LOCKED. */
    public static final String VAULT_LOCKED = "VAULT_LOCKED";

    /** CREDENTIAL_MISSING. */
    public static final String CREDENTIAL_MISSING = "CREDENTIAL_MISSING";

    /** CREDENTIAL_UNUSABLE. */
    public static final String CREDENTIAL_UNUSABLE = "CREDENTIAL_UNUSABLE";

    /** UNKNOWN_DESTINATION. */
    public static final String UNKNOWN_DESTINATION = "UNKNOWN_DESTINATION";

    /** AUTHORIZATION_NEEDED. */
    public static final String AUTHORIZATION_NEEDED = "AUTHORIZATION_NEEDED";

    /** HOST_SERVICES_NEED_A_GATE. */
    public static final String HOST_SERVICES_NEED_A_GATE = "HOST_SERVICES_NEED_A_GATE";

    /** ALL_REPOSITORIES_REFUSED. */
    public static final String ALL_REPOSITORIES_REFUSED = "ALL_REPOSITORIES_REFUSED";

    /** READ_ONLY_REFUSED. */
    public static final String READ_ONLY_REFUSED = "READ_ONLY_REFUSED";

    /** LANDED_REFUSED. */
    public static final String LANDED_REFUSED = "LANDED_REFUSED";

    /** PULL_REQUEST_REFUSED. */
    public static final String PULL_REQUEST_REFUSED = "PULL_REQUEST_REFUSED";

    /** GIVEN_REFUSED. */
    public static final String GIVEN_REFUSED = "GIVEN_REFUSED";

    /** EFFORT_REFUSED. */
    public static final String EFFORT_REFUSED = "EFFORT_REFUSED";

    /** SUBAGENTS_REFUSED. */
    public static final String SUBAGENTS_REFUSED = "SUBAGENTS_REFUSED";

    /** MODEL_REFUSED. */
    public static final String MODEL_REFUSED = "MODEL_REFUSED";

    /** SETTINGS_NOT_ALLOWED. */
    public static final String SETTINGS_NOT_ALLOWED = "SETTINGS_NOT_ALLOWED";

    /** SETTINGS_UNSIGNED. */
    public static final String SETTINGS_UNSIGNED = "SETTINGS_UNSIGNED";

    /** HOST_UNREAD. */
    public static final String HOST_UNREAD = "HOST_UNREAD";

    /** SOURCES_REFUSED. */
    public static final String SOURCES_REFUSED = "SOURCES_REFUSED";

    /** CHECKOUT_REFUSED. */
    public static final String CHECKOUT_REFUSED = "CHECKOUT_REFUSED";

    /** MEMORY_SHORT. */
    public static final String MEMORY_SHORT = "MEMORY_SHORT";

    /** RUNTIME_UNAVAILABLE. */
    public static final String RUNTIME_UNAVAILABLE = "RUNTIME_UNAVAILABLE";

    /** ONLINE_REFUSED. */
    public static final String ONLINE_REFUSED = "ONLINE_REFUSED";

    /** FORGE_CREDENTIAL_MISSING. */
    public static final String FORGE_CREDENTIAL_MISSING = "FORGE_CREDENTIAL_MISSING";

    /** SIGNING_KEY_MISSING. */
    public static final String SIGNING_KEY_MISSING = "SIGNING_KEY_MISSING";

    private StartOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
