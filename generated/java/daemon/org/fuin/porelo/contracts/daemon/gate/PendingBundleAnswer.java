package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of PendingBundle.
 *
 * @param bundle The bundle, base64.
 * @param bytes The member bytes.
 */
public record PendingBundleAnswer(String bundle, long bytes) implements WireRecord {

    /** How it is read. */
    public static final Shape<PendingBundleAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String bundle = members_.required("bundle", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        if (!members_.sound() || bundle == null || bytes == null) {
                            return null;
                        }
                        return new PendingBundleAnswer(bundle, bytes);
                    });

    /** Refuses a missing member and copies the lists. */
    public PendingBundleAnswer {
        Objects.requireNonNull(bundle, "bundle");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PendingBundleAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("bundle", this.bundle);
        document.put("bytes", this.bytes);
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
        return new Builder().bundle(this.bundle).bytes(this.bytes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PendingBundleAnswer[bundle, bytes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String bundle;
        private @Nullable Long bytes;

        private Builder() {}

        /**
         * Sets bundle.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bundle(final String value) {
            this.bundle = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final long value) {
            this.bytes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PendingBundleAnswer build() {
            return new PendingBundleAnswer(
                    Objects.requireNonNull(this.bundle, "bundle"),
                    Objects.requireNonNull(this.bytes, "bytes"));
        }
    }
}
