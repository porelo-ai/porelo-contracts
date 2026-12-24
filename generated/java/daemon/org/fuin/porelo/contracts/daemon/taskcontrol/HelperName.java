package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Which helper of a task an entry is about. See HelperEnded.name.
 *
 * <p>- `gate`: Takes the task's pushes; without it nothing can be pushed. - `broker`: Lends the
 * agent its provider's credentials; its relay counts as this helper. - `repository`: Lends the
 * credentials of the package repositories; its relay counts as this helper. - `clearance`: Watches
 * the connections the task's network block stops, and asks a person where it is set to. - `mcp`:
 * Serves the task's MCP tools. - `egress`: Answers the task's name lookups and carries its web
 * connections; without it the task reaches no name.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HelperName {
    /** gate. */
    public static final String GATE = "gate";

    /** broker. */
    public static final String BROKER = "broker";

    /** repository. */
    public static final String REPOSITORY = "repository";

    /** clearance. */
    public static final String CLEARANCE = "clearance";

    /** mcp. */
    public static final String MCP = "mcp";

    /** egress. */
    public static final String EGRESS = "egress";

    private HelperName() {
        throw new UnsupportedOperationException("Utility class");
    }
}
