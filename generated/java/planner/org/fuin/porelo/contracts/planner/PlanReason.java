package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A reason as a fixed code and its text.
 *
 * @param code The member code.
 * @param text The member text.
 */
public record PlanReason(String code, String text) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReason> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String code = members_.required("code", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound() || code == null || text == null) {
                            return null;
                        }
                        return new PlanReason(code, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanReason {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReason> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("code", this.code);
        document.put("text", this.text);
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
        return new Builder().code(this.code).text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReason[code, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String code;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets code.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder code(final String value) {
            this.code = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReason build() {
            return new PlanReason(
                    Objects.requireNonNull(this.code, "code"),
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
