package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Decide.
 *
 * @param task Container name, from Prompt.task.
 * @param key From Prompt.key, unchanged.
 * @param address From Prompt.destination.
 * @param allow Whether to let it through.
 */
public record DecideRequest(String task, String key, String address, @Nullable Boolean allow)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DecideRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String key = members_.required("key", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final Boolean allow = members_.optional("allow", Shapes.TRUTH);
                        if (!members_.sound() || task == null || key == null || address == null) {
                            return null;
                        }
                        return new DecideRequest(task, key, address, allow);
                    });

    /** Refuses a missing member and copies the lists. */
    public DecideRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DecideRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("key", this.key);
        document.put("address", this.address);
        if (this.allow != null) {
            document.put("allow", this.allow);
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
        return new Builder().task(this.task).key(this.key).address(this.address).allow(this.allow);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DecideRequest[task, key, address, allow]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String key;
        private @Nullable String address;
        private @Nullable Boolean allow;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DecideRequest build() {
            return new DecideRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.address, "address"),
                    this.allow);
        }
    }
}
