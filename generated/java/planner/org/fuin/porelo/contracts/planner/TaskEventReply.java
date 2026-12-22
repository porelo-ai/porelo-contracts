package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record TaskEventReply.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param work The member work.
 * @param tasks The member tasks.
 */
public record TaskEventReply(String revision, PlanWork work, List<PlanningStartTask> tasks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskEventReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final PlanWork work = members_.required("work", PlanWork.SHAPE);
                        final List<PlanningStartTask> tasks =
                                members_.required("tasks", Shapes.list(PlanningStartTask.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || work == null
                                || tasks == null) {
                            return null;
                        }
                        return new TaskEventReply(revision, work, tasks);
                    });

    /** Refuses a missing member and copies the lists. */
    public TaskEventReply {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(work, "work");
        tasks = List.copyOf(tasks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskEventReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("work", this.work.toDocument());
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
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
        return new Builder().revision(this.revision).work(this.work).tasks(this.tasks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskEventReply[revision, work, tasks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable PlanWork work;
        private @Nullable List<PlanningStartTask> tasks;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets work.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder work(final PlanWork value) {
            this.work = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<PlanningStartTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskEventReply build() {
            return new TaskEventReply(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.work, "work"),
                    Objects.requireNonNull(this.tasks, "tasks"));
        }
    }
}
