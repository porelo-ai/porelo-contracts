package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.StartsHold;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Watch.
 *
 * @param tasks The member tasks.
 * @param unrecognized The member unrecognized.
 * @param startsHeld The member startsHeld.
 * @param restartedAt The member restartedAt.
 * @param usageReached The member usageReached.
 * @param deputy The account's deputy. state is NONE (the account has none), LIVE (its task runs) or
 *     DOWN (it has one and its task does not run); task names the deputy's task where state is LIVE
 *     or DOWN.
 * @param starts The starts under way and the failed ones, as RunningStart says; an empty list is
 *     none. Absent from a daemon older than 1.14, and always on a task's own socket.
 */
public record WatchAnswer(
        List<Task> tasks,
        List<String> unrecognized,
        @Nullable List<StartsHold> startsHeld,
        @Nullable String restartedAt,
        @Nullable List<UsageLimit> usageReached,
        @Nullable Deputy deputy,
        @Nullable List<RunningStart> starts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Task> tasks =
                                members_.required("tasks", Shapes.list(Task.SHAPE));
                        final List<String> unrecognized =
                                members_.required("unrecognized", Shapes.list(Shapes.TEXT));
                        final List<StartsHold> startsHeld =
                                members_.optional("startsHeld", Shapes.list(StartsHold.SHAPE));
                        final String restartedAt = members_.optional("restartedAt", Shapes.TEXT);
                        final List<UsageLimit> usageReached =
                                members_.optional("usageReached", Shapes.list(UsageLimit.SHAPE));
                        final Deputy deputy = members_.optional("deputy", Deputy.SHAPE);
                        final List<RunningStart> starts =
                                members_.optional("starts", Shapes.list(RunningStart.SHAPE));
                        if (!members_.sound() || tasks == null || unrecognized == null) {
                            return null;
                        }
                        return new WatchAnswer(
                                tasks,
                                unrecognized,
                                startsHeld,
                                restartedAt,
                                usageReached,
                                deputy,
                                starts);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchAnswer {
        tasks = List.copyOf(tasks);
        unrecognized = List.copyOf(unrecognized);
        startsHeld = startsHeld == null ? null : List.copyOf(startsHeld);
        usageReached = usageReached == null ? null : List.copyOf(usageReached);
        starts = starts == null ? null : List.copyOf(starts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        document.put("unrecognized", this.unrecognized);
        if (this.startsHeld != null) {
            document.put("startsHeld", Shapes.each(this.startsHeld, each1 -> each1.toDocument()));
        }
        if (this.restartedAt != null) {
            document.put("restartedAt", this.restartedAt);
        }
        if (this.usageReached != null) {
            document.put(
                    "usageReached", Shapes.each(this.usageReached, each1 -> each1.toDocument()));
        }
        if (this.deputy != null) {
            document.put("deputy", this.deputy.toDocument());
        }
        if (this.starts != null) {
            document.put("starts", Shapes.each(this.starts, each1 -> each1.toDocument()));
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
                .tasks(this.tasks)
                .unrecognized(this.unrecognized)
                .startsHeld(this.startsHeld)
                .restartedAt(this.restartedAt)
                .usageReached(this.usageReached)
                .deputy(this.deputy)
                .starts(this.starts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchAnswer[tasks, unrecognized, startsHeld, restartedAt, usageReached, deputy,"
                   + " starts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Task> tasks;
        private @Nullable List<String> unrecognized;
        private @Nullable List<StartsHold> startsHeld;
        private @Nullable String restartedAt;
        private @Nullable List<UsageLimit> usageReached;
        private @Nullable Deputy deputy;
        private @Nullable List<RunningStart> starts;

        private Builder() {}

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<Task> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets unrecognized.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unrecognized(final List<String> value) {
            this.unrecognized = value;
            return this;
        }

        /**
         * Sets startsHeld.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder startsHeld(final @Nullable List<StartsHold> value) {
            this.startsHeld = value;
            return this;
        }

        /**
         * Sets restartedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder restartedAt(final @Nullable String value) {
            this.restartedAt = value;
            return this;
        }

        /**
         * Sets usageReached.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder usageReached(final @Nullable List<UsageLimit> value) {
            this.usageReached = value;
            return this;
        }

        /**
         * Sets deputy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder deputy(final @Nullable Deputy value) {
            this.deputy = value;
            return this;
        }

        /**
         * Sets starts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder starts(final @Nullable List<RunningStart> value) {
            this.starts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchAnswer build() {
            return new WatchAnswer(
                    Objects.requireNonNull(this.tasks, "tasks"),
                    Objects.requireNonNull(this.unrecognized, "unrecognized"),
                    this.startsHeld,
                    this.restartedAt,
                    this.usageReached,
                    this.deputy,
                    this.starts);
        }
    }
}
