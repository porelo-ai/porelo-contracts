package org.fuin.porelo.contracts.base;

import org.jspecify.annotations.Nullable;

/**
 * How one value of a document is read; generated code puts shapes together.
 *
 * @param <T> What it reads.
 */
@FunctionalInterface
public interface Shape<T> {

    /**
     * Reads a value that is not {@code null}.
     *
     * @param value What Json parsed.
     * @param place Where it stands.
     * @param findings Takes every fault.
     * @return The value, or {@code null} when it has a fault.
     */
    @Nullable T read(Object value, String place, Findings findings);
}
