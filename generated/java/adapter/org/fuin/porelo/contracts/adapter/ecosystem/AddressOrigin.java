package org.fuin.porelo.contracts.adapter.ecosystem;

import org.jspecify.annotations.Nullable;

/**
 * Whose files name an address.
 *
 * <p>One of `YOURS`, `MACHINE`, `CHECKOUT`.
 */
public enum AddressOrigin {
    /** YOURS. */
    YOURS("YOURS"),
    /** MACHINE. */
    MACHINE("MACHINE"),
    /** CHECKOUT. */
    CHECKOUT("CHECKOUT");
    private final String text;

    AddressOrigin(final String text) {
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
    public static @Nullable AddressOrigin of(final String text) {
        for (final AddressOrigin each : values()) {
            if (each.text.equals(text)) {
                return each;
            }
        }
        return null;
    }
}
