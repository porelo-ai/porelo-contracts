package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Release.
 *
 * @param task Container name of the task.
 * @param id Message id or file name, as Talk and 'porelo talk held' show it.
 * @param refuse Whether to refuse it for good. The sender is told.
 * @param reason With refuse: why, in the person's words. The sender is told them with the refusal.
 */
public record ReleaseRequest(
        String task, String id, @Nullable Boolean refuse, @Nullable String reason)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReleaseRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final Boolean refuse = members_.optional("refuse", Shapes.TRUTH);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        if (!members_.sound() || task == null || id == null) {
                            return null;
                        }
                        return new ReleaseRequest(task, id, refuse, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReleaseRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReleaseRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("id", this.id);
        if (this.refuse != null) {
            document.put("refuse", this.refuse);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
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
        return new Builder().task(this.task).id(this.id).refuse(this.refuse).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReleaseRequest[task, id, refuse, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String id;
        private @Nullable Boolean refuse;
        private @Nullable String reason;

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
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets refuse.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refuse(final @Nullable Boolean value) {
            this.refuse = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReleaseRequest build() {
            return new ReleaseRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.id, "id"),
                    this.refuse,
                    this.reason);
        }
    }
}
