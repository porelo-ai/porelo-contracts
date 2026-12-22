package org.fuin.porelo.contracts.adapter.agent;

import org.jspecify.annotations.Nullable;

/**
 * Who installs a file.
 *
 * <p>- `root`: Installed as root, before the fragments run as root, so one of them can unpack it. -
 * `agent`: Installed as the agent's user, before the fragments run as that user.
 */
public enum ArtifactOwner {
    /** root. */
    ROOT("root"),
    /** agent. */
    AGENT("agent");
    private final String text;

    ArtifactOwner(final String text) {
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
    public static @Nullable ArtifactOwner of(final String text) {
        for (final ArtifactOwner each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
