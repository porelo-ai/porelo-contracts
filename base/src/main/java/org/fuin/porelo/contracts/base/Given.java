package org.fuin.porelo.contracts.base;

import org.jspecify.annotations.Nullable;

/**
 * A member that was given, where leaving it out and sending {@code null} mean different things.
 *
 * <p>No {@code Given} at all is a member left out; one of {@code null} is written as {@code null}.
 *
 * @param <T> The member's type.
 * @param value What was given, or {@code null} to clear it.
 */
public record Given<T>(@Nullable T value) {

    /**
     * Gives a value.
     *
     * @param <T> The member's type.
     * @param value The value.
     * @return The given value.
     */
    public static <T> Given<T> of(final T value) {
        return new Given<>(value);
    }

    /**
     * Gives {@code null}, which clears the member.
     *
     * @param <T> The member's type.
     * @return The given {@code null}.
     */
    public static <T> Given<T> cleared() {
        return new Given<>(null);
    }

    /** Names no value: a member may hold a secret. */
    @Override
    public String toString() {
        return value == null ? "Given[null]" : "Given[...]";
    }
}
