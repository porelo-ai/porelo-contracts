package org.fuin.porelo.contracts.daemon.taskfiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of TakeOut.
 *
 * @param task The member task.
 * @param path The file's absolute path in the task's container, such as /workspace/shop/report.pdf.
 *     One that is not absolute is InvalidParameter naming path. Every part repeats it.
 * @param accepted True says that the person was reminded, for this one file, that it comes from an
 *     agent and may do harm when it is opened or run, and goes on; a yes to one file is none to
 *     another. False is ReminderNotAccepted, before anything is read; left out, null or no truth
 *     value it is InvalidParameter naming accepted. Every part repeats it.
 * @param offset Where the part starts, 0 for the first; below 0 or above the file's bytes is
 *     InvalidParameter naming offset.
 * @param copy The copy the first answer named; every later part names it. Absent, a new copy is
 *     made, and offset is then 0, or InvalidParameter naming offset.
 */
public record TakeOutRequest(
        String task, String path, boolean accepted, long offset, @Nullable String copy)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeOutRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        final Boolean accepted = members_.required("accepted", Shapes.TRUTH);
                        final Long offset = members_.required("offset", Shapes.WHOLE);
                        final String copy = members_.optional("copy", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || path == null
                                || accepted == null
                                || offset == null) {
                            return null;
                        }
                        return new TakeOutRequest(task, path, accepted, offset, copy);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeOutRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(path, "path");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeOutRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("path", this.path);
        document.put("accepted", this.accepted);
        document.put("offset", this.offset);
        if (this.copy != null) {
            document.put("copy", this.copy);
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
                .task(this.task)
                .path(this.path)
                .accepted(this.accepted)
                .offset(this.offset)
                .copy(this.copy);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeOutRequest[task, path, accepted, offset, copy]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String path;
        private @Nullable Boolean accepted;
        private @Nullable Long offset;
        private @Nullable String copy;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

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
         * Sets accepted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder accepted(final boolean value) {
            this.accepted = value;
            return this;
        }

        /**
         * Sets offset.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offset(final long value) {
            this.offset = value;
            return this;
        }

        /**
         * Sets copy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder copy(final @Nullable String value) {
            this.copy = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeOutRequest build() {
            return new TakeOutRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.accepted, "accepted"),
                    Objects.requireNonNull(this.offset, "offset"),
                    this.copy);
        }
    }
}
