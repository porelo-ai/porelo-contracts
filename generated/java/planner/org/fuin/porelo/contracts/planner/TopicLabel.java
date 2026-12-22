package org.fuin.porelo.contracts.planner;

import org.jspecify.annotations.Nullable;

/**
 * One of the nine labels every repository of a project carries, the labels the planner sets: the
 * seven topic labels and the two platform labels, windows (WSL included, which has no label of its
 * own) and macos. Where this description speaks of the topic labels, it means all nine.
 */
public enum TopicLabel {
    /** documentation. */
    DOCUMENTATION("documentation"),
    /** security. */
    SECURITY("security"),
    /** tests. */
    TESTS("tests"),
    /** build. */
    BUILD("build"),
    /** dependencies. */
    DEPENDENCIES("dependencies"),
    /** performance. */
    PERFORMANCE("performance"),
    /** usability. */
    USABILITY("usability"),
    /** windows. */
    WINDOWS("windows"),
    /** macos. */
    MACOS("macos");
    private final String text;

    TopicLabel(final String text) {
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
    public static @Nullable TopicLabel of(final String text) {
        for (final TopicLabel each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
