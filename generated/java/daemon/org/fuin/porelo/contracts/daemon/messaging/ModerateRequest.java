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
 * The request of Moderate.
 *
 * @param task A task of the conversation the decision is for. Absent, it is for the project's tasks
 *     that take part in no conversation.
 * @param project The project's name, as the other project methods take it. Its verified project.yml
 *     decides whether unread work may leave.
 * @param name The peer to decide about.
 * @param held Whether to hold everything for it, or absent to leave that as it is.
 * @param mode Refused when given: a mode is set in project.yml. Accepted so an older client is told
 *     why.
 */
public record ModerateRequest(
        @Nullable String task,
        String project,
        String name,
        @Nullable Boolean held,
        @Nullable String mode)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ModerateRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.optional("task", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean held = members_.optional("held", Shapes.TRUTH);
                        final String mode = members_.optional("mode", Shapes.TEXT);
                        if (!members_.sound() || project == null || name == null) {
                            return null;
                        }
                        return new ModerateRequest(task, project, name, held, mode);
                    });

    /** Refuses a missing member and copies the lists. */
    public ModerateRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ModerateRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.task != null) {
            document.put("task", this.task);
        }
        document.put("project", this.project);
        document.put("name", this.name);
        if (this.held != null) {
            document.put("held", this.held);
        }
        if (this.mode != null) {
            document.put("mode", this.mode);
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
                .project(this.project)
                .name(this.name)
                .held(this.held)
                .mode(this.mode);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ModerateRequest[task, project, name, held, mode]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String project;
        private @Nullable String name;
        private @Nullable Boolean held;
        private @Nullable String mode;

        private Builder() {}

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
         * Sets held.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder held(final @Nullable Boolean value) {
            this.held = value;
            return this;
        }

        /**
         * Sets mode.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mode(final @Nullable String value) {
            this.mode = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ModerateRequest build() {
            return new ModerateRequest(
                    this.task,
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.name, "name"),
                    this.held,
                    this.mode);
        }
    }
}
