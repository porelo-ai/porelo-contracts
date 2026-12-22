package org.fuin.porelo.contracts.daemon.clearance;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Who answered a question: an owner by owner, a task by project and task together, a caller nobody
 * established by unknown.
 *
 * @param owner The login of the account that answered.
 * @param project The project of the task that answered.
 * @param task The container of the task that answered.
 * @param unknown Why nobody knows who answered.
 */
public record AnsweredBy(
        @Nullable String owner,
        @Nullable String project,
        @Nullable String task,
        @Nullable String unknown)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnsweredBy> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String owner = members_.optional("owner", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String unknown = members_.optional("unknown", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new AnsweredBy(owner, project, task, unknown);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnsweredBy> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.owner != null) {
            document.put("owner", this.owner);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.task != null) {
            document.put("task", this.task);
        }
        if (this.unknown != null) {
            document.put("unknown", this.unknown);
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
                .owner(this.owner)
                .project(this.project)
                .task(this.task)
                .unknown(this.unknown);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnsweredBy[owner, project, task, unknown]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String owner;
        private @Nullable String project;
        private @Nullable String task;
        private @Nullable String unknown;

        private Builder() {}

        /**
         * Sets owner.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder owner(final @Nullable String value) {
            this.owner = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets unknown.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unknown(final @Nullable String value) {
            this.unknown = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnsweredBy build() {
            return new AnsweredBy(this.owner, this.project, this.task, this.unknown);
        }
    }
}
