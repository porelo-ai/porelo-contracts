package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Result.
 *
 * @param name The member name.
 * @param state The member state.
 * @param bytes The member bytes.
 * @param content The member content.
 * @param takenAt When the answered file was taken, RFC 3339 in UTC. It moves only when a take finds
 *     other bytes than the file kept, so asking again with now for the same file answers the same
 *     time. Absent before anything was taken.
 * @param found Only with now: what this take found when it found no usable file while an earlier
 *     one is answered: "missing", "too-large" or "unreadable". Absent when the answer is this
 *     take's own file or nothing was handed before.
 */
public record ResultAnswer(
        String name,
        String state,
        long bytes,
        @Nullable String content,
        @Nullable String takenAt,
        @Nullable String found)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ResultAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final String content = members_.optional("content", Shapes.TEXT);
                        final String takenAt = members_.optional("takenAt", Shapes.TEXT);
                        final String found = members_.optional("found", Shapes.TEXT);
                        if (!members_.sound() || name == null || state == null || bytes == null) {
                            return null;
                        }
                        return new ResultAnswer(name, state, bytes, content, takenAt, found);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResultAnswer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResultAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        document.put("bytes", this.bytes);
        if (this.content != null) {
            document.put("content", this.content);
        }
        if (this.takenAt != null) {
            document.put("takenAt", this.takenAt);
        }
        if (this.found != null) {
            document.put("found", this.found);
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
        return new Builder()
                .name(this.name)
                .state(this.state)
                .bytes(this.bytes)
                .content(this.content)
                .takenAt(this.takenAt)
                .found(this.found);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResultAnswer[name, state, bytes, content, takenAt, found]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable Long bytes;
        private @Nullable String content;
        private @Nullable String takenAt;
        private @Nullable String found;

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
         * Sets content.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder content(final @Nullable String value) {
            this.content = value;
            return this;
        }

        /**
         * Sets takenAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder takenAt(final @Nullable String value) {
            this.takenAt = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder found(final @Nullable String value) {
            this.found = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResultAnswer build() {
            return new ResultAnswer(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.bytes, "bytes"),
                    this.content,
                    this.takenAt,
                    this.found);
        }
    }
}
