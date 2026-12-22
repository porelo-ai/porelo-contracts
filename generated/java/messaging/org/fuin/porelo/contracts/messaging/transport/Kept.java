package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Something `clear` left where it is.
 *
 * @param what The member what.
 * @param why The member why.
 */
public record Kept(String what, String why) implements WireRecord {

    /** How it is read. */
    public static final Shape<Kept> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String what = members_.required("what", Shapes.TEXT);
                        final String why = members_.required("why", Shapes.TEXT);
                        if (!members_.sound() || what == null || why == null) {
                            return null;
                        }
                        return new Kept(what, why);
                    });

    /** Refuses a missing member and copies the lists. */
    public Kept {
        Objects.requireNonNull(what, "what");
        Objects.requireNonNull(why, "why");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Kept> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("what", this.what);
        document.put("why", this.why);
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
        return new Builder().what(this.what).why(this.why);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Kept[what, why]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String what;
        private @Nullable String why;

        private Builder() {}

        /**
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final String value) {
            this.what = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Kept build() {
            return new Kept(
                    Objects.requireNonNull(this.what, "what"),
                    Objects.requireNonNull(this.why, "why"));
        }
    }
}
