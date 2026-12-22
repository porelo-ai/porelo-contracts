package org.fuin.porelo.contracts.adapter.issues;

import org.jspecify.annotations.Nullable;

/**
 * Why something failed.
 *
 * <p>One of `rateLimited`, `credentialRefused`, `notFound`, `notSupported`, `invalid`, `refused`,
 * `unreachable`, `notLoaded`, `internal`.
 */
public enum FailureKind {
    /** rateLimited. */
    RATE_LIMITED("rateLimited"),
    /** credentialRefused. */
    CREDENTIAL_REFUSED("credentialRefused"),
    /** notFound. */
    NOT_FOUND("notFound"),
    /** notSupported. */
    NOT_SUPPORTED("notSupported"),
    /** invalid. */
    INVALID("invalid"),
    /** refused. */
    REFUSED("refused"),
    /** unreachable. */
    UNREACHABLE("unreachable"),
    /** notLoaded. */
    NOT_LOADED("notLoaded"),
    /** internal. */
    INTERNAL("internal");
    private final String text;

    FailureKind(final String text) {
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
    public static @Nullable FailureKind of(final String text) {
        for (final FailureKind each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
