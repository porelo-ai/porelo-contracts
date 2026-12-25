package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What runs a task's container. See Task.runtime.
 *
 * <p>- `standard`: The container runtime's own; the task shares the machine's kernel. - `gvisor`:
 * gVisor, which gives the task a kernel of its own.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class TaskRuntime {
    /** standard. */
    public static final String STANDARD = "standard";

    /** gvisor. */
    public static final String GVISOR = "gvisor";

    private TaskRuntime() {
        throw new UnsupportedOperationException("Utility class");
    }
}
