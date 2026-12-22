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
 * An open thread, as ReviewOpen counts it.
 *
 * @param thread The member thread.
 * @param path The file the thread is on; absent for a thread on the whole push.
 * @param line The thread's first line on that file; absent with path.
 * @param lastBy Who wrote the thread's last item: "owner account", "task &lt;id&gt;", or the
 *     forge's login; a task's item no certified key signed reads "task &lt;id&gt;, unsigned".
 * @param lastAt When the thread's last item was written. An item written before items carried a
 *     time reads as the time its push started waiting.
 */
public record OpenPoint(
        String thread, @Nullable String path, @Nullable Long line, String lastBy, String lastAt)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OpenPoint> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String thread = members_.required("thread", Shapes.TEXT);
                        final String path = members_.optional("path", Shapes.TEXT);
                        final Long line = members_.optional("line", Shapes.WHOLE);
                        final String lastBy = members_.required("lastBy", Shapes.TEXT);
                        final String lastAt = members_.required("lastAt", Shapes.TEXT);
                        if (!members_.sound()
                                || thread == null
                                || lastBy == null
                                || lastAt == null) {
                            return null;
                        }
                        return new OpenPoint(thread, path, line, lastBy, lastAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public OpenPoint {
        Objects.requireNonNull(thread, "thread");
        Objects.requireNonNull(lastBy, "lastBy");
        Objects.requireNonNull(lastAt, "lastAt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OpenPoint> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("thread", this.thread);
        if (this.path != null) {
            document.put("path", this.path);
        }
        if (this.line != null) {
            document.put("line", this.line);
        }
        document.put("lastBy", this.lastBy);
        document.put("lastAt", this.lastAt);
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
                .thread(this.thread)
                .path(this.path)
                .line(this.line)
                .lastBy(this.lastBy)
                .lastAt(this.lastAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OpenPoint[thread, path, line, lastBy, lastAt]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String thread;
        private @Nullable String path;
        private @Nullable Long line;
        private @Nullable String lastBy;
        private @Nullable String lastAt;

        private Builder() {}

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
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable Long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets lastBy.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastBy(final String value) {
            this.lastBy = value;
            return this;
        }

        /**
         * Sets lastAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastAt(final String value) {
            this.lastAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OpenPoint build() {
            return new OpenPoint(
                    Objects.requireNonNull(this.thread, "thread"),
                    this.path,
                    this.line,
                    Objects.requireNonNull(this.lastBy, "lastBy"),
                    Objects.requireNonNull(this.lastAt, "lastAt"));
        }
    }
}
