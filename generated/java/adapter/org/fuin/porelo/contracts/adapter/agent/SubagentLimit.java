package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * What an agent's adapter can enforce of the subagents a task allows its agent.
 *
 * <p>- `off`: The adapter can switch its agent's subagents off and bound nothing else: only 0 is
 * held. - `count`: The adapter bounds how many subagents its agent runs at the same time: any count
 * is held.
 */
public enum SubagentLimit {
    /** off. */
    OFF("off"),
    /** count. */
    COUNT("count");
    private final String text;

    SubagentLimit(final String text) {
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
    public static @Nullable SubagentLimit of(final String text) {
        for (final SubagentLimit each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
