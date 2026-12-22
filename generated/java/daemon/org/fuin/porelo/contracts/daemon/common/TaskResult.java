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
 * What the host took of the one file a task hands back, named by Start's result.
 *
 * @param name The file's name, as Start was given it.
 * @param state "handed": taken whole, its text answered by Result. "missing": no file of that name
 *     was there. "too-large": larger than 1 MiB (1048576 bytes). "unreadable": a link, a directory
 *     or anything but a regular file, one the host may not read, or one that is not UTF-8 text or
 *     holds a control character other than tab, line feed and carriage return. A client shows a
 *     word it does not know by itself; this list may grow.
 * @param bytes What was read; for "too-large" the size the file's attributes give. 0 for "missing",
 *     and for "unreadable" where nothing could be read.
 */
public record TaskResult(String name, String state, long bytes) implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskResult> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        if (!members_.sound() || name == null || state == null || bytes == null) {
                            return null;
                        }
                        return new TaskResult(name, state, bytes);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskResult {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskResult> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        document.put("bytes", this.bytes);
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
        return new Builder().name(this.name).state(this.state).bytes(this.bytes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskResult[name, state, bytes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable Long bytes;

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskResult build() {
            return new TaskResult(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.bytes, "bytes"));
        }
    }
}
