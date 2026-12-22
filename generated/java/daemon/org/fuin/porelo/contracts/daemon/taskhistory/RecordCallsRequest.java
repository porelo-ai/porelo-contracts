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
 * The request of RecordCalls.
 *
 * @param project The member project.
 * @param task The record's task, startedAt and updatedAt, as Records answered them; updatedAt
 *     absent where the record had none.
 * @param startedAt The member startedAt.
 * @param updatedAt The member updatedAt.
 * @param from The record's toolCallsNext, or a page's next. A position at or past the record's last
 *     call, or below 0, answers InvalidParameter naming from.
 */
public record RecordCallsRequest(
        String project, String task, String startedAt, @Nullable String updatedAt, long from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RecordCallsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String startedAt = members_.required("startedAt", Shapes.TEXT);
                        final String updatedAt = members_.optional("updatedAt", Shapes.TEXT);
                        final Long from = members_.required("from", Shapes.WHOLE);
                        if (!members_.sound()
                                || project == null
                                || task == null
                                || startedAt == null
                                || from == null) {
                            return null;
                        }
                        return new RecordCallsRequest(project, task, startedAt, updatedAt, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public RecordCallsRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(startedAt, "startedAt");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RecordCallsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("task", this.task);
        document.put("startedAt", this.startedAt);
        if (this.updatedAt != null) {
            document.put("updatedAt", this.updatedAt);
        }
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
        return new Builder()
                .project(this.project)
                .task(this.task)
                .startedAt(this.startedAt)
                .updatedAt(this.updatedAt)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RecordCallsRequest[project, task, startedAt, updatedAt, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String task;
        private @Nullable String startedAt;
        private @Nullable String updatedAt;
        private @Nullable Long from;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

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
         * Sets startedAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startedAt(final String value) {
            this.startedAt = value;
            return this;
        }

        /**
         * Sets updatedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder updatedAt(final @Nullable String value) {
            this.updatedAt = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final long value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RecordCallsRequest build() {
            return new RecordCallsRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.startedAt, "startedAt"),
                    this.updatedAt,
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
