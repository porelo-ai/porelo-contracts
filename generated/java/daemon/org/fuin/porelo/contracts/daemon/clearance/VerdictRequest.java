package org.fuin.porelo.contracts.daemon.clearance;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Verdict.
 *
 * @param key The question's key, unchanged.
 * @param address The address to open when the verdict allows it, from the event.
 * @param allow Whether to let it through; absent is no.
 * @param by Who answered, as the daemon's own connection established them. The watcher records it
 *     as it is given. Absent when nobody established them.
 */
public record VerdictRequest(
        String key, String address, @Nullable Boolean allow, @Nullable AnsweredBy by)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerdictRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final Boolean allow = members_.optional("allow", Shapes.TRUTH);
                        final AnsweredBy by = members_.optional("by", AnsweredBy.SHAPE);
                        if (!members_.sound() || key == null || address == null) {
                            return null;
                        }
                        return new VerdictRequest(key, address, allow, by);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerdictRequest {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerdictRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("address", this.address);
        if (this.allow != null) {
            document.put("allow", this.allow);
        }
        if (this.by != null) {
            document.put("by", this.by.toDocument());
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
        return new Builder().key(this.key).address(this.address).allow(this.allow).by(this.by);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerdictRequest[key, address, allow, by]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String address;
        private @Nullable Boolean allow;
        private @Nullable AnsweredBy by;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets allow.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder allow(final @Nullable Boolean value) {
            this.allow = value;
            return this;
        }

        /**
         * Sets by.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder by(final @Nullable AnsweredBy value) {
            this.by = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerdictRequest build() {
            return new VerdictRequest(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.address, "address"),
                    this.allow,
                    this.by);
        }
    }
}
