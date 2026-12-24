package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * What ended a task's last run, where Porelo knows it was none of the agent's doing. See
 * Task.endedBy.
 *
 * <p>- `memory_limit`: The task reached its own memory limit, limits.memory in the project. -
 * `person_memory_limit`: The person's work together reached the memory bound the host sets for each
 * person. - `machine_memory`: The machine had no memory left.
 *
 * <p>memory_limit here says what ended the task; the word of the same name in Protection says that
 * a limit is kept.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class TaskEndedBy {
    /** memory_limit. */
    public static final String MEMORY_LIMIT = "memory_limit";

    /** person_memory_limit. */
    public static final String PERSON_MEMORY_LIMIT = "person_memory_limit";

    /** machine_memory. */
    public static final String MACHINE_MEMORY = "machine_memory";

    private TaskEndedBy() {
        throw new UnsupportedOperationException("Utility class");
    }
}
