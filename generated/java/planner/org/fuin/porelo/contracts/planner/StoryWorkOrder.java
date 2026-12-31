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
 * The offers the order recorded and what became of their starts. The planner, not the window, hands
 * each offer to Porelo's Start, with the offer as Start's callerKey, and again by itself only while
 * it waits; the answer comes after the planner's first pass over these offers has ended, at most 60
 * seconds, and an offer Porelo has not answered by then is `starting` and is followed by the
 * planner on. A group of the order is offered only while the plan places it to start now: `tasks`
 * holds the offers placed now and `held` every other group of the order with its reason, which is
 * offered by itself, with the settings the person chose, once the plan places it. An order whose
 * groups all wait answers no task, which is no refusal: the order was taken.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param tasks The offers the plan places to start now, as ordered, for display; nothing in them is
 *     handed to Start by the window. Empty where every group of the order waits.
 * @param held Each group of the order the plan holds back now, with its reason; absent or empty
 *     where none waits. Its offer is recorded and is not in `tasks` or `starts`.
 * @param starts One entry for each offer in `tasks`, in the same order.
 * @param analysis The analysis the Start made, present exactly for a working state whose rule's
 *     `result` is ANALYSIS or ESTIMATE; `tasks` and `starts` are then empty and `held` is absent.
 *     Its agents are not started yet: getAnalysis answers its release, and startAnalysis starts
 *     them once the person released the keys.
 */
public record StoryWorkOrder(
        String revision,
        List<PlanningStartTask> tasks,
        @Nullable List<HeldGroup> held,
        List<StartedTask> starts,
        @Nullable String analysis)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWorkOrder> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<PlanningStartTask> tasks =
                                members_.required("tasks", Shapes.list(PlanningStartTask.SHAPE));
                        final List<HeldGroup> held =
                                members_.optional("held", Shapes.list(HeldGroup.SHAPE));
                        final List<StartedTask> starts =
                                members_.required("starts", Shapes.list(StartedTask.SHAPE));
                        final String analysis = members_.optional("analysis", Shapes.TEXT);
                        if (!members_.sound()
                                || revision == null
                                || tasks == null
                                || starts == null) {
                            return null;
                        }
                        return new StoryWorkOrder(revision, tasks, held, starts, analysis);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWorkOrder {
        Objects.requireNonNull(revision, "revision");
        tasks = List.copyOf(tasks);
        held = held == null ? null : List.copyOf(held);
        starts = List.copyOf(starts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWorkOrder> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        if (this.held != null) {
            document.put("held", Shapes.each(this.held, each1 -> each1.toDocument()));
        }
        document.put("starts", Shapes.each(this.starts, each1 -> each1.toDocument()));
        if (this.analysis != null) {
            document.put("analysis", this.analysis);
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
                .revision(this.revision)
                .tasks(this.tasks)
                .held(this.held)
                .starts(this.starts)
                .analysis(this.analysis);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWorkOrder[revision, tasks, held, starts, analysis]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable List<PlanningStartTask> tasks;
        private @Nullable List<HeldGroup> held;
        private @Nullable List<StartedTask> starts;
        private @Nullable String analysis;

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
         * Sets held.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder held(final @Nullable List<HeldGroup> value) {
            this.held = value;
            return this;
        }

        /**
         * Sets starts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder starts(final List<StartedTask> value) {
            this.starts = value;
            return this;
        }

        /**
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWorkOrder build() {
            return new StoryWorkOrder(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    this.held,
                    Objects.requireNonNull(this.starts, "starts"),
                    this.analysis);
        }
    }
}
