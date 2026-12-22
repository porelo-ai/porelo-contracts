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
 * The record ReadingReply.
 *
 * @param issue One issue on the board. Two issues share an id only when each carries the warning
 *     IdTwice; neither is then worked, moved or edited, and a read of the issue by that id answers
 *     NoSuchIssue.
 * @param work The member work.
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param tasks The member tasks.
 */
public record ReadingReply(
        Issue issue, PlanWork work, String revision, List<PlanningStartTask> tasks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadingReply> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Issue issue = members_.required("issue", Issue.SHAPE);
                        final PlanWork work = members_.required("work", PlanWork.SHAPE);
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<PlanningStartTask> tasks =
                                members_.required("tasks", Shapes.list(PlanningStartTask.SHAPE));
                        if (!members_.sound()
                                || issue == null
                                || work == null
                                || revision == null
                                || tasks == null) {
                            return null;
                        }
                        return new ReadingReply(issue, work, revision, tasks);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReadingReply {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(work, "work");
        Objects.requireNonNull(revision, "revision");
        tasks = List.copyOf(tasks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadingReply> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue.toDocument());
        document.put("work", this.work.toDocument());
        document.put("revision", this.revision);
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
        return new Builder()
                .issue(this.issue)
                .work(this.work)
                .revision(this.revision)
                .tasks(this.tasks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadingReply[issue, work, revision, tasks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Issue issue;
        private @Nullable PlanWork work;
        private @Nullable String revision;
        private @Nullable List<PlanningStartTask> tasks;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final Issue value) {
            this.issue = value;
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
        public ReadingReply build() {
            return new ReadingReply(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.work, "work"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.tasks, "tasks"));
        }
    }
}
