package org.fuin.porelo.contracts.http;

import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Reads a record from a document already parsed; every generated record has one as {@code read}.
 *
 * @param <T> The record.
 */
@FunctionalInterface
public interface RecordReader<T extends WireRecord> {

    /**
     * Reads the document.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    Reading<T> read(@Nullable Object document);
}
