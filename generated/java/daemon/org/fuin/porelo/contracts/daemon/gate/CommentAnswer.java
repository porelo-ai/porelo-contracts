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
 * The answer of Comment.
 *
 * @param guid The comment's own id, and the thread it opened.
 * @param thread The member thread.
 */
public record CommentAnswer(String guid, String thread) implements WireRecord {

    /** How it is read. */
    public static final Shape<CommentAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String guid = members_.required("guid", Shapes.TEXT);
                        final String thread = members_.required("thread", Shapes.TEXT);
                        if (!members_.sound() || guid == null || thread == null) {
                            return null;
                        }
                        return new CommentAnswer(guid, thread);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommentAnswer {
        Objects.requireNonNull(guid, "guid");
        Objects.requireNonNull(thread, "thread");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommentAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("guid", this.guid);
        document.put("thread", this.thread);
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
        return new Builder().guid(this.guid).thread(this.thread);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommentAnswer[guid, thread]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String guid;
        private @Nullable String thread;

        private Builder() {}

        /**
         * Sets guid.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder guid(final String value) {
            this.guid = value;
            return this;
        }

        /**
         * Sets thread.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder thread(final String value) {
            this.thread = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommentAnswer build() {
            return new CommentAnswer(
                    Objects.requireNonNull(this.guid, "guid"),
                    Objects.requireNonNull(this.thread, "thread"));
        }
    }
}
