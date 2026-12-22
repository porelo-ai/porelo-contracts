package org.fuin.porelo.contracts.base;

/**
 * One fault of a document, by its place and kind, never by the text that was sent.
 *
 * @param place Where it is, such as {@code idea.issues[0].title}; for anything below a map, the
 *     map.
 * @param kind What is wrong.
 */
public record Fault(String place, Kind kind) {

    /** What can be wrong with a member. */
    public enum Kind {
        /** A required member is not there. */
        MISSING,
        /** The value has another type, {@code null} for a member that takes none included. */
        WRONG_TYPE,
        /** The text is none of the member's closed set. */
        NO_SUCH_VALUE
    }
}
