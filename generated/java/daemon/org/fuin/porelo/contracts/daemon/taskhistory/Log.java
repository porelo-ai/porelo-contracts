package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One log a task has written.
 *
 * @param name Pass this to Tail unchanged.
 * @param bytes How large it is now.
 * @param at When it was last written, ISO-8601.
 * @param what What this log holds, for a name that does not say - absent where it does. Two files
 *     need it and they are the two somebody looks for: 'events.jsonl' is what the firewall stopped,
 *     and 'reader.err' is the process that records those complaining. A table of names at the
 *     client end would drift the day a file is added - the list grows, the new one has no sentence,
 *     and it looks like the ordinary case. Only this side knows which files exist. Absent, empty
 *     and whitespace all mean the same thing: nothing to say. Sent absent rather than empty,
 *     because an empty line under a name reads as a description that failed.
 */
public record Log(String name, long bytes, String at, @Nullable String what) implements WireRecord {

    /** How it is read. */
    public static final Shape<Log> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String what = members_.optional("what", Shapes.TEXT);
                        if (!members_.sound() || name == null || bytes == null || at == null) {
                            return null;
                        }
                        return new Log(name, bytes, at, what);
                    });

    /** Refuses a missing member and copies the lists. */
    public Log {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(at, "at");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Log> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("bytes", this.bytes);
        document.put("at", this.at);
        if (this.what != null) {
            document.put("what", this.what);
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
        return new Builder().name(this.name).bytes(this.bytes).at(this.at).what(this.what);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Log[name, bytes, at, what]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Long bytes;
        private @Nullable String at;
        private @Nullable String what;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final long value) {
            this.bytes = value;
            return this;
        }

        /**
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets what.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder what(final @Nullable String value) {
            this.what = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Log build() {
            return new Log(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    Objects.requireNonNull(this.at, "at"),
                    this.what);
        }
    }
}
