package org.fuin.porelo.contracts.daemon.events;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One event, as the log holds it.
 *
 * @param at When it was recorded, ISO-8601.
 * @param kind approved, rejected, clearance, hand-in, credential, project-applied, stopped-all,
 *     arrived, passed-on or started; unreadable for a line that cannot be read, its other fields
 *     "". started is a task another task started through its MCP endpoint: task is the one started,
 *     detail names the parent. rejected by a task holding the right reject: task is the one whose
 *     push was discarded, detail names the task that rejected it. passed-on is one source's
 *     release: detail names its directory, address, branch and state.
 * @param project The project, or "".
 * @param task The task's container, or "".
 * @param detail What happened, in words and values; never a secret.
 * @param hash This line's hash, and the one before it ("" for the first).
 * @param previous The member previous.
 */
public record Event(
        String at,
        String kind,
        String project,
        String task,
        String detail,
        String hash,
        String previous)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Event> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String at = members_.required("at", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String hash = members_.required("hash", Shapes.TEXT);
                        final String previous = members_.required("previous", Shapes.TEXT);
                        if (!members_.sound()
                                || at == null
                                || kind == null
                                || project == null
                                || task == null
                                || detail == null
                                || hash == null
                                || previous == null) {
                            return null;
                        }
                        return new Event(at, kind, project, task, detail, hash, previous);
                    });

    /** Refuses a missing member and copies the lists. */
    public Event {
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(hash, "hash");
        Objects.requireNonNull(previous, "previous");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Event> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("at", this.at);
        document.put("kind", this.kind);
        document.put("project", this.project);
        document.put("task", this.task);
        document.put("detail", this.detail);
        document.put("hash", this.hash);
        document.put("previous", this.previous);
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
                .at(this.at)
                .kind(this.kind)
                .project(this.project)
                .task(this.task)
                .detail(this.detail)
                .hash(this.hash)
                .previous(this.previous);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Event[at, kind, project, task, detail, hash, previous]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String at;
        private @Nullable String kind;
        private @Nullable String project;
        private @Nullable String task;
        private @Nullable String detail;
        private @Nullable String hash;
        private @Nullable String previous;

        private Builder() {}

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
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
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets hash.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hash(final String value) {
            this.hash = value;
            return this;
        }

        /**
         * Sets previous.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder previous(final String value) {
            this.previous = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Event build() {
            return new Event(
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.hash, "hash"),
                    Objects.requireNonNull(this.previous, "previous"));
        }
    }
}
