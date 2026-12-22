package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing a repository may reach.
 *
 * @param value The set name or the host.
 * @param kind "set" or "domain".
 * @param from Which block declared it: "project", since what a task may reach is the project's
 *     alone.
 */
public record Grant(String value, String kind, String from) implements WireRecord {

    /** How it is read. */
    public static final Shape<Grant> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String value = members_.required("value", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        if (!members_.sound() || value == null || kind == null || from == null) {
                            return null;
                        }
                        return new Grant(value, kind, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public Grant {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(from, "from");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Grant> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("value", this.value);
        document.put("kind", this.kind);
        document.put("from", this.from);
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
        return new Builder().value(this.value).kind(this.kind).from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Grant[value, kind, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String value;
        private @Nullable String kind;
        private @Nullable String from;

        private Builder() {}

        /**
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Grant build() {
            return new Grant(
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
