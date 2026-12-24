package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Which memory was short when a helper ended. See HelperEnded.endedBy.
 *
 * <p>- `helper_memory_limit`: The helper reached the bound Porelo sets for it. -
 * `person_memory_limit`: The person's work together reached the memory bound the host sets for each
 * person. - `machine_memory`: The machine had no memory left. - `memory`: Memory was the reason and
 * the bound is not known, as when porelod was not running at that moment.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HelperEndedBy {
    /** helper_memory_limit. */
    public static final String HELPER_MEMORY_LIMIT = "helper_memory_limit";

    /** person_memory_limit. */
    public static final String PERSON_MEMORY_LIMIT = "person_memory_limit";

    /** machine_memory. */
    public static final String MACHINE_MEMORY = "machine_memory";

    /** memory. */
    public static final String MEMORY = "memory";

    private HelperEndedBy() {
        throw new UnsupportedOperationException("Utility class");
    }
}
