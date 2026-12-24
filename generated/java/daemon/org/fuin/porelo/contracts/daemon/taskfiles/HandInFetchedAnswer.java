package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.HandedFile;
import org.jspecify.annotations.Nullable;

/**
 * The answer of HandInFetched.
 *
 * @param received Bytes the daemon holds for this file.
 * @param file Set once the last part made it complete and it is in the task.
 */
public record HandInFetchedAnswer(long received, @Nullable HandedFile file) implements WireRecord {

    /** How it is read. */
    public static final Shape<HandInFetchedAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long received = members_.required("received", Shapes.WHOLE);
                        final HandedFile file = members_.optional("file", HandedFile.SHAPE);
                        if (!members_.sound() || received == null) {
                            return null;
                        }
                        return new HandInFetchedAnswer(received, file);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HandInFetchedAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("received", this.received);
        if (this.file != null) {
            document.put("file", this.file.toDocument());
        }
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder().received(this.received).file(this.file);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HandInFetchedAnswer[received, file]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long received;
        private @Nullable HandedFile file;

        private Builder() {}

        /**
         * Sets received.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder received(final long value) {
            this.received = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder file(final @Nullable HandedFile value) {
            this.file = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HandInFetchedAnswer build() {
            return new HandInFetchedAnswer(
                    Objects.requireNonNull(this.received, "received"), this.file);
        }
    }
}
