package org.fuin.porelo.contracts.daemon.setup;

/**
 * A part of the machine a run changed.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class ChangedPart {
    /** packages. */
    public static final String PACKAGES = "packages";

    /** key. */
    public static final String KEY = "key";

    /** source. */
    public static final String SOURCE = "source";

    /** porelo. */
    public static final String PORELO = "porelo";

    /** filter. */
    public static final String FILTER = "filter";

    /** with. */
    public static final String WITH = "with";

    /** gvisor. */
    public static final String GVISOR = "gvisor";

    /** account. */
    public static final String ACCOUNT = "account";

    /** linger. */
    public static final String LINGER = "linger";

    /** subids. */
    public static final String SUBIDS = "subids";

    /** between-users. */
    public static final String BETWEEN_USERS = "between-users";

    /** drop. */
    public static final String DROP = "drop";

    /** firewall. */
    public static final String FIREWALL = "firewall";

    /** ssh. */
    public static final String SSH = "ssh";

    private ChangedPart() {
        throw new UnsupportedOperationException("Utility class");
    }
}
