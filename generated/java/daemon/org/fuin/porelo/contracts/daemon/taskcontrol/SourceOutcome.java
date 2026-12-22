package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Whether one source can take part in a start. New values may appear; show an unknown one by
 * SourceCheck.detail.
 *
 * <p>One of `READY`, `UNKNOWN_HOST_KEY`.
 *
 * <p>- `SUBMODULE`: A submodule, in a checkout that also holds subtrees or in a chosen repository:
 * the gate would get only the pointer, neither its commit nor its files. In a checkout it has a
 * check of its own, with its path as directory. - `NOT_SQUASHED`: The subtree was added or pulled
 * without --squash. - `ADDRESS_UNKNOWN`: No address is known for it: KeepSubtreeSource first. -
 * `ADDRESS_UNCONFIRMED`: address is only suggested, by a remote of the checkout or by project.yml:
 * KeepSubtreeSource with it, once for this checkout and directory. The lines that make a directory
 * a subtree are text any commit can carry, so nothing is pushed to an address the person has not
 * confirmed. - `PUSH_REFUSED`: The forge refuses the person's credential the task's branch. -
 * `BRANCH_TAKEN`: The source already holds the task's branch. - `UNKNOWN_BRANCH`: The named branch
 * is not at the address. - `DIRECTORY_TAKEN`: Two sources would share one directory. -
 * `NOT_ALLOWED`: The address, directory or branch is not one Porelo takes, two sources have one
 * address or one has the checkout's own, so that their branches would meet, or one's directory lies
 * in another's; detail says which. - `NOT_ON_BASE`: The subtree's commit is not on the branch the
 * task starts from. - `UNREADABLE`: The address cannot be read; detail says why. -
 * `CREDENTIAL_MISSING`: No credential of the person's serves git at its instance; missing names it.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class SourceOutcome {
    /** READY. */
    public static final String READY = "READY";

    /** SUBMODULE. */
    public static final String SUBMODULE = "SUBMODULE";

    /** NOT_SQUASHED. */
    public static final String NOT_SQUASHED = "NOT_SQUASHED";

    /** ADDRESS_UNKNOWN. */
    public static final String ADDRESS_UNKNOWN = "ADDRESS_UNKNOWN";

    /** ADDRESS_UNCONFIRMED. */
    public static final String ADDRESS_UNCONFIRMED = "ADDRESS_UNCONFIRMED";

    /** PUSH_REFUSED. */
    public static final String PUSH_REFUSED = "PUSH_REFUSED";

    /** BRANCH_TAKEN. */
    public static final String BRANCH_TAKEN = "BRANCH_TAKEN";

    /** UNKNOWN_BRANCH. */
    public static final String UNKNOWN_BRANCH = "UNKNOWN_BRANCH";

    /** DIRECTORY_TAKEN. */
    public static final String DIRECTORY_TAKEN = "DIRECTORY_TAKEN";

    /** NOT_ALLOWED. */
    public static final String NOT_ALLOWED = "NOT_ALLOWED";

    /** NOT_ON_BASE. */
    public static final String NOT_ON_BASE = "NOT_ON_BASE";

    /** UNKNOWN_HOST_KEY. */
    public static final String UNKNOWN_HOST_KEY = "UNKNOWN_HOST_KEY";

    /** UNREADABLE. */
    public static final String UNREADABLE = "UNREADABLE";

    /** CREDENTIAL_MISSING. */
    public static final String CREDENTIAL_MISSING = "CREDENTIAL_MISSING";

    private SourceOutcome() {
        throw new UnsupportedOperationException("Utility class");
    }
}
