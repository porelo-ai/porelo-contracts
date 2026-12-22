package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ForgetSubtreeSource.
 *
 * @param forgotten The member forgotten.
 */
public record ForgetSubtreeSourceAnswer(boolean forgotten) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgetSubtreeSourceAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean forgotten = members_.required("forgotten", Shapes.TRUTH);
                        if (!members_.sound() || forgotten == null) {
                            return null;
                        }
                        return new ForgetSubtreeSourceAnswer(forgotten);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgetSubtreeSourceAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("forgotten", this.forgotten);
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
        return new Builder().forgotten(this.forgotten);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgetSubtreeSourceAnswer[forgotten]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean forgotten;

        private Builder() {}

        /**
         * Sets forgotten.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forgotten(final boolean value) {
            this.forgotten = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgetSubtreeSourceAnswer build() {
            return new ForgetSubtreeSourceAnswer(
                    Objects.requireNonNull(this.forgotten, "forgotten"));
        }
    }
}
