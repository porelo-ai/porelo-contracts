package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One path and its mode before and after, as rw-r--r--.
 *
 * @param path The member path.
 * @param from The member from.
 * @param to The member to.
 */
public record TightenedPath(String path, String from, String to) implements WireRecord {

    /** How it is read. */
    public static final Shape<TightenedPath> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        if (!members_.sound() || path == null || from == null || to == null) {
                            return null;
                        }
                        return new TightenedPath(path, from, to);
                    });

    /** Refuses a missing member and copies the lists. */
    public TightenedPath {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TightenedPath> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("from", this.from);
        document.put("to", this.to);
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
        return new Builder().path(this.path).from(this.from).to(this.to);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TightenedPath[path, from, to]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String from;
        private @Nullable String to;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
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
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TightenedPath build() {
            return new TightenedPath(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"));
        }
    }
}
