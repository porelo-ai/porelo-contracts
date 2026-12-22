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
 * Something wrong with one answer.
 *
 * @param field Which answer, named as the call named it.
 * @param what The member what.
 * @param fatal Whether it stops the project being created. A non-fatal one is worth showing and not
 *     worth blocking on - a base image that is not on the machine yet will simply be pulled.
 */
public record Problem(String field, String what, boolean fatal) implements WireRecord {

    /** How it is read. */
    public static final Shape<Problem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String field = members_.required("field", Shapes.TEXT);
                        final String what = members_.required("what", Shapes.TEXT);
                        final Boolean fatal = members_.required("fatal", Shapes.TRUTH);
                        if (!members_.sound() || field == null || what == null || fatal == null) {
                            return null;
                        }
                        return new Problem(field, what, fatal);
                    });

    /** Refuses a missing member and copies the lists. */
    public Problem {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(what, "what");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Problem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("field", this.field);
        document.put("what", this.what);
        document.put("fatal", this.fatal);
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
        return new Builder().field(this.field).what(this.what).fatal(this.fatal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Problem[field, what, fatal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String field;
        private @Nullable String what;
        private @Nullable Boolean fatal;

        private Builder() {}

        /**
         * Sets field.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder field(final String value) {
            this.field = value;
            return this;
        }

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
         * Sets fatal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fatal(final boolean value) {
            this.fatal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Problem build() {
            return new Problem(
                    Objects.requireNonNull(this.field, "field"),
                    Objects.requireNonNull(this.what, "what"),
                    Objects.requireNonNull(this.fatal, "fatal"));
        }
    }
}
