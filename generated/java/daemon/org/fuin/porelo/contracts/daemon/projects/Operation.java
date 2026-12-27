package org.fuin.porelo.contracts.daemon.projects;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.fuin.porelo.contracts.http.ContractOperation;

/** The calls of Projects. */
public enum Operation implements ContractOperation {
    /**
     * Adds a repository to 'default': by its address, named by hand or picked from a forge's list,
     * or by a checkout on this machine.
     */
    ADD_TO_DEFAULT("AddToDefault", "Projects", false, false, "upstream", "name", "checkout"),
    /**
     * A person's yes to the settings a SETTINGS_NOT_ALLOWED answer showed, for a repository of
     * 'default', or of the project named, which CanStart was asked about.
     */
    ALLOW_SETTINGS("AllowSettings", "Projects", false, false, "repository", "hash", "project"),
    /** What backups have been taken of a project's mirror. */
    BACKUPS("Backups", "Projects", false, false, "project", "repository"),
    /** Checks a draft project.yml against this machine, before a person commits it. */
    CHECK_PROJECT_FILE("CheckProjectFile", "Projects", false, false, "text"),
    /**
     * Clears a project from this machine, or with no project the whole account, in one step -
     * 'porelo project clear' and 'porelo clear', from the same code.
     */
    CLEAR("Clear", "Projects", false, false, "project", "dryRun", "force"),
    /**
     * A person's yes to the text a hash names: writes a new porelo.yml into the checkout, adds the
     * checkout to 'default' and allows what its repository settings ask, so the following start
     * asks nothing again.
     */
    CONFIRM_FIRST_START("ConfirmFirstStart", "Projects", false, false, "checkout", "hash", "proxy"),
    /**
     * The repositories of the project 'default': where every task runs whose start names no other
     * project, also one in a checkout whose origin a project names.
     */
    DEFAULT_REPOSITORIES("DefaultRepositories", "Projects", false, false),
    /** Removes one backup: the bundle file and the record of it. */
    DELETE_BACKUP("DeleteBackup", "Projects", false, false, "project", "bundle", "dryRun"),
    /** Retired: always answers DeployKeyRefused. */
    DEPLOY_KEY(
            "DeployKey",
            "Projects",
            false,
            false,
            "project",
            "repository",
            "readOnly",
            "new",
            "upstream"),
    /**
     * What a first start in a checkout on this computer is to do, changing no checkout or project.
     */
    FIRST_START("FirstStart", "Projects", false, false, "checkout", "proxy"),
    /**
     * Every repository the person's forge credentials on this machine reach, by instance and full
     * name, each instance read through its adapter.
     */
    FORGE_REPOSITORIES(
            "ForgeRepositories", "Projects", false, false, "instance", "search", "reading"),
    /** The rest of a ForgeRepositories answer, page by page, in its order. */
    FORGE_REPOSITORIES_PAGE("ForgeRepositoriesPage", "Projects", false, false, "reading", "from"),
    /**
     * Forgets what KeepSubtreeSource kept for one directory; forgotten is false when nothing was.
     */
    FORGET_SUBTREE_SOURCE(
            "ForgetSubtreeSource",
            "Projects",
            false,
            false,
            "checkout",
            "project",
            "repository",
            "directory"),
    /** What a host offers, so a person can compare it with what they were told. */
    HOST_KEYS("HostKeys", "Projects", false, false, "host"),
    /**
     * Keeps where one subtree of a checkout comes from, on this machine and never in the
     * repository: its address, its branch and, where the project's builds do not read it, its build
     * source.
     */
    KEEP_SUBTREE_SOURCE(
            "KeepSubtreeSource",
            "Projects",
            false,
            false,
            "checkout",
            "project",
            "repository",
            "directory",
            "address",
            "branch",
            "build"),
    /**
     * Takes a repository out of 'default' on the person's word, through the same removal
     * RemoveFromDefault and 'porelo project default remove' make: its mirror, and anything waiting
     * in it, stays, and this machine's deploy key for it is forgotten and answered in 'keys'.
     */
    LEAVE_DEFAULT("LeaveDefault", "Projects", false, false, "name"),
    /**
     * The repositories of 'default' that a project of the organization names: the project that
     * names the checkout's origin (or the address) and its key for the repository there.
     */
    NAMED_DEFAULT_REPOSITORIES("NamedDefaultRepositories", "Projects", false, false),
    /**
     * The keys a project file may hold in each section, as this machine's Porelo knows them - for
     * an editor built from what the machine would accept.
     */
    PROJECT_FILE_SCHEMA("ProjectFileSchema", "Projects", false, false),
    /**
     * Asks every installed ecosystem adapter what it recognizes in a repository of 'default' and
     * merges the answers into a project.yml draft, as 'porelo project init' does: one
     * implementation, two renderings.
     */
    PROPOSE_PROJECT("ProposeProject", "Projects", true, true, "project", "repository"),
    /**
     * The model a start on the project would run on for each provider this machine knows, when the
     * start names none: the repository's porelo.yml's for that provider, else project.yml's
     * (providers.&lt;provider&gt;.model), else the agent's own default.
     */
    PROVIDER_MODELS("ProviderModels", "Projects", false, false, "project", "repository"),
    /**
     * Shows what nothing on this machine owns any more, and removes it with apply - what 'porelo
     * prune' does.
     */
    PRUNE("Prune", "Projects", false, false, "apply", "includingWork"),
    /**
     * Brings the named directories up to their sources' branches with git subtree pull --squash, in
     * the checkout on this machine.
     */
    PULL_SUBTREES(
            "PullSubtrees",
            "Projects",
            true,
            false,
            "checkout",
            "project",
            "repository",
            "directories"),
    /** Takes a repository out of 'default'. */
    REMOVE_FROM_DEFAULT("RemoveFromDefault", "Projects", false, false, "name"),
    /**
     * Removes a project of this machine alone: a file a person wrote, and what Porelo built for it.
     */
    REMOVE_PROJECT("RemoveProject", "Projects", false, false, "name", "dryRun", "force"),
    /**
     * The branches of one repository, as its address answers git, with the person's credential for
     * it and never through a forge's API.
     */
    REPOSITORY_BRANCHES(
            "RepositoryBranches",
            "Projects",
            false,
            false,
            "address",
            "project",
            "repository",
            "search",
            "reading"),
    /** The rest of a RepositoryBranches answer, page by page, in its order. */
    REPOSITORY_BRANCHES_PAGE("RepositoryBranchesPage", "Projects", false, false, "reading", "from"),
    /** Restores a project's mirror from a bundle. */
    RESTORE_BACKUP(
            "RestoreBackup",
            "Projects",
            false,
            false,
            "project",
            "repository",
            "bundle",
            "dryRun",
            "force"),
    /**
     * The subtrees of a checkout, from the git-subtree lines of its history, by directory, each
     * with its address, its branch and whether it was squashed.
     */
    SUBTREES("Subtrees", "Projects", false, false, "checkout", "project", "repository"),
    /** Measures one repository's distance from its upstream, now. */
    SYNC_UPSTREAM("SyncUpstream", "Projects", false, false, "project", "repository"),
    /** Brings the file of a project Project.carried names, as a start would. */
    TAKE_PROJECT("TakeProject", "Projects", false, false, "project"),
    /**
     * Records the person's answer to a proposal for a repository of 'default': ASKED, whichever the
     * choice, so no interface asks again.
     */
    TAKE_PROPOSAL("TakeProposal", "Projects", false, false, "project", "repository", "choice"),
    /** Records ONE key for a host: the one a person confirmed. */
    TRUST_HOST_KEY("TrustHostKey", "Projects", false, false, "host", "fingerprint"),
    /** The same answer, again whenever it changes. */
    WATCH_PROJECTS("WatchProjects", "Projects", true, false);
    private final String call;

    private final String function;

    private final boolean streams;

    private final boolean streamsOnly;

    private final Set<String> members;

    Operation(
            final String call,
            final String function,
            final boolean streams,
            final boolean streamsOnly,
            final String... members) {
        this.call = call;
        this.function = function;
        this.streams = streams;
        this.streamsOnly = streamsOnly;
        this.members = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(members)));
    }

    @Override
    public String contract() {
        return "Projects";
    }

    @Override
    public String call() {
        return call;
    }

    @Override
    public String function() {
        return function;
    }

    @Override
    public boolean streams() {
        return streams;
    }

    @Override
    public boolean streamsOnly() {
        return streamsOnly;
    }

    @Override
    public Set<String> members() {
        return members;
    }
}
