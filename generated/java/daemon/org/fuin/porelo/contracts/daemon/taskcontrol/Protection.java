package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * One protection of a task, as Describe explains each: one a daemon keeps, or in Task.lacks one a
 * task is without.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class Protection {
    /** keeps_work_over_stop. */
    public static final String KEEPS_WORK_OVER_STOP = "keeps_work_over_stop";

    /** no_new_privileges. */
    public static final String NO_NEW_PRIVILEGES = "no_new_privileges";

    /** capabilities_dropped. */
    public static final String CAPABILITIES_DROPPED = "capabilities_dropped";

    /** private_network. */
    public static final String PRIVATE_NETWORK = "private_network";

    /** reaping_init. */
    public static final String REAPING_INIT = "reaping_init";

    /** memory_limit. */
    public static final String MEMORY_LIMIT = "memory_limit";

    /** processor_limit. */
    public static final String PROCESSOR_LIMIT = "processor_limit";

    /** process_limit. */
    public static final String PROCESS_LIMIT = "process_limit";

    /** security_label. */
    public static final String SECURITY_LABEL = "security_label";

    /** egress_enforced. */
    public static final String EGRESS_ENFORCED = "egress_enforced";

    /** credentials_outside. */
    public static final String CREDENTIALS_OUTSIDE = "credentials_outside";

    /** gate. */
    public static final String GATE = "gate";

    private Protection() {
        throw new UnsupportedOperationException("Utility class");
    }
}
