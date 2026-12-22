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
 * The answer of Reject.
 *
 * @param rejected The member rejected.
 * @param told The member told.
 * @param endUnkept The member endUnkept.
 */
public record RejectAnswer(String rejected, boolean told, @Nullable String endUnkept)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RejectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String rejected = members_.required("rejected", Shapes.TEXT);
                        final Boolean told = members_.required("told", Shapes.TRUTH);
                        final String endUnkept = members_.optional("endUnkept", Shapes.TEXT);
                        if (!members_.sound() || rejected == null || told == null) {
                            return null;
                        }
                        return new RejectAnswer(rejected, told, endUnkept);
                    });

    /** Refuses a missing member and copies the lists. */
    public RejectAnswer {
        Objects.requireNonNull(rejected, "rejected");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RejectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("rejected", this.rejected);
        document.put("told", this.told);
        if (this.endUnkept != null) {
            document.put("endUnkept", this.endUnkept);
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
        return new Builder().rejected(this.rejected).told(this.told).endUnkept(this.endUnkept);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RejectAnswer[rejected, told, endUnkept]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String rejected;
        private @Nullable Boolean told;
        private @Nullable String endUnkept;

        private Builder() {}

        /**
         * Sets rejected.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder rejected(final String value) {
            this.rejected = value;
            return this;
        }

        /**
         * Sets told.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder told(final boolean value) {
            this.told = value;
            return this;
        }

        /**
         * Sets endUnkept.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endUnkept(final @Nullable String value) {
            this.endUnkept = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RejectAnswer build() {
            return new RejectAnswer(
                    Objects.requireNonNull(this.rejected, "rejected"),
                    Objects.requireNonNull(this.told, "told"),
                    this.endUnkept);
        }
    }
}
