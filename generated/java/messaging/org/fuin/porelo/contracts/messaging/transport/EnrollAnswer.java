package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What `enroll` prints.
 *
 * @param secrets The task's secrets, which its `send`, `read` and `receipt` read.
 * @param address How the task is named in the conversation; `receipt --by` takes it.
 * @param leaves Whether a stop of the task takes it out of its room, as `retire` does; absent means
 *     it does not.
 */
public record EnrollAnswer(
        @Nullable Map<String, String> secrets, @Nullable String address, @Nullable Boolean leaves)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EnrollAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, String> secrets =
                                members_.optional("secrets", Shapes.map(Shapes.TEXT));
                        final String address = members_.optional("address", Shapes.TEXT);
                        final Boolean leaves = members_.optional("leaves", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new EnrollAnswer(secrets, address, leaves);
                    });

    /** Refuses a missing member and copies the lists. */
    public EnrollAnswer {
        secrets = secrets == null ? null : Shapes.copy(secrets);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EnrollAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.secrets != null) {
            document.put("secrets", this.secrets);
        }
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.leaves != null) {
            document.put("leaves", this.leaves);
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
        return new Builder().secrets(this.secrets).address(this.address).leaves(this.leaves);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EnrollAnswer[secrets, address, leaves]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, String> secrets;
        private @Nullable String address;
        private @Nullable Boolean leaves;

        private Builder() {}

        /**
         * Sets secrets.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secrets(final @Nullable Map<String, String> value) {
            this.secrets = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets leaves.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder leaves(final @Nullable Boolean value) {
            this.leaves = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EnrollAnswer build() {
            return new EnrollAnswer(this.secrets, this.address, this.leaves);
        }
    }
}
