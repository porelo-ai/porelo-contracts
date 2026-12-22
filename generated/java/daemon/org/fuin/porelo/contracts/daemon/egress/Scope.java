package org.fuin.porelo.contracts.daemon.egress;

import org.jspecify.annotations.Nullable;

/**
 * How far a change to a running task goes. There is no default: "this run only" and "this run and
 * the project file" are different intentions, and a client that did not say which it meant must not
 * have one picked for it.
 *
 * <p>- `RUN`: The running task, and nothing else. The project file is untouched and the next task
 * will ask again - a resumed task loses it too, because its ruleset and resolver are rebuilt from
 * what is on disk. - `RUN_AND_PROJECT`: The running task, and detail says what a person writes into
 * the project file so the next task starts with it. Porelo changes no project file itself.
 */
public enum Scope {
    /** RUN. */
    RUN("RUN"),
    /** RUN_AND_PROJECT. */
    RUN_AND_PROJECT("RUN_AND_PROJECT");
    private final String text;

    Scope(final String text) {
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
    public static @Nullable Scope of(final String text) {
        for (final Scope each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
