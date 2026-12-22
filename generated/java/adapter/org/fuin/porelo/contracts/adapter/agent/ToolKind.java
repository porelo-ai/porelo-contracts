package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * What kind of tool a call is of.
 *
 * <p>- `shell`: Runs a command line. - `edit`: Writes or changes a file. - `read`: Reads a file. -
 * `search`: Searches files or their contents. - `web`: Fetches from or searches the web. -
 * `sub-agent`: Hands work to a sub-agent. - `mcp`: Calls a tool of an MCP server. - `other`: Any
 * other, or one the agent cannot tell.
 */
public enum ToolKind {
    /** shell. */
    SHELL("shell"),
    /** edit. */
    EDIT("edit"),
    /** read. */
    READ("read"),
    /** search. */
    SEARCH("search"),
    /** web. */
    WEB("web"),
    /** sub-agent. */
    SUB_AGENT("sub-agent"),
    /** mcp. */
    MCP("mcp"),
    /** other. */
    OTHER("other");
    private final String text;

    ToolKind(final String text) {
        this.text = text;
    }

    /**
     * Gives the text on the wire.
     *
     * @return The text.
     */
    public String text() {
        return text;
    }

    /**
     * Gives the constant of a text.
     *
     * @param text The text on the wire.
     * @return The constant, or {@code null} when there is none.
     */
    public static @Nullable ToolKind of(final String text) {
        for (final ToolKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
