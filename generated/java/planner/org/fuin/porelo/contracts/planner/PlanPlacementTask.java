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
 * One task of a placement's group.
 *
 * @param task The member task.
 * @param weaker Whether the task runs or ran with less protection than Porelo's own, as Porelo's
 *     record of it says. The planner keeps no rule of its own. Absent, it reads as true.
 * @param runtime The runtime the task's container runs or ran under, in the word of Porelo's
 *     record, one not known here too. Absent, it is not known.
 * @param lacks The protections the task does not have, in the words of Porelo's record, those not
 *     known here too. Empty, it lacks none; absent, nothing is known, which is never read as
 *     lacking none.
 */
public record PlanPlacementTask(
        String task,
        @Nullable Boolean weaker,
        @Nullable String runtime,
        @Nullable List<String> lacks)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanPlacementTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Boolean weaker = members_.optional("weaker", Shapes.TRUTH);
                        final String runtime = members_.optional("runtime", Shapes.TEXT);
                        final List<String> lacks =
                                members_.optional("lacks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new PlanPlacementTask(task, weaker, runtime, lacks);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanPlacementTask {
        Objects.requireNonNull(task, "task");
        lacks = lacks == null ? null : List.copyOf(lacks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanPlacementTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.weaker != null) {
            document.put("weaker", this.weaker);
        }
        if (this.runtime != null) {
            document.put("runtime", this.runtime);
        }
        if (this.lacks != null) {
            document.put("lacks", this.lacks);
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
                .weaker(this.weaker)
                .runtime(this.runtime)
                .lacks(this.lacks);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanPlacementTask[task, weaker, runtime, lacks]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Boolean weaker;
        private @Nullable String runtime;
        private @Nullable List<String> lacks;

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
         * Sets weaker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder weaker(final @Nullable Boolean value) {
            this.weaker = value;
            return this;
        }

        /**
         * Sets runtime.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder runtime(final @Nullable String value) {
            this.runtime = value;
            return this;
        }

        /**
         * Sets lacks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lacks(final @Nullable List<String> value) {
            this.lacks = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanPlacementTask build() {
            return new PlanPlacementTask(
                    Objects.requireNonNull(this.task, "task"),
                    this.weaker,
                    this.runtime,
                    this.lacks);
        }
    }
}
