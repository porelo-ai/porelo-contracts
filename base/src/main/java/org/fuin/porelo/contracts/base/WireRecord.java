package org.fuin.porelo.contracts.base;

import java.util.Map;
import org.jspecify.annotations.Nullable;

/** What every generated record implements: it gives its own document, with no reflection. */
public interface WireRecord {

    /**
     * Gives this record as a document {@link Json} writes.
     *
     * @return The members in the contract's order; one left out is absent, one that is {@code null}
     *     on the wire is there with {@code null}.
     */
    Map<String, @Nullable Object> toDocument();

    /**
     * Writes this record as JSON.
     *
     * @return The JSON text.
     */
    default String toJson() {
        return Json.write(toDocument());
    }
}
