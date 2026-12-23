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
 * One task of the plan at work.
 *
 * @param task The member task.
 * @param issues The member issues.
 * @param lastSign The last sign of its work, as the planner knows it.
 * @param noEstimate Whether STALLED cannot be told of the task, as an issue of it has no estimate.
 * @param mark What a report of this task sends back as `seen`.
 */
public record WatchedTask(
        String task, List<String> issues, String lastSign, boolean noEstimate, String mark)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WatchedTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final String lastSign = members_.required("lastSign", Shapes.TEXT);
                        final Boolean noEstimate = members_.required("noEstimate", Shapes.TRUTH);
                        final String mark = members_.required("mark", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || issues == null
                                || lastSign == null
                                || noEstimate == null
                                || mark == null) {
                            return null;
                        }
                        return new WatchedTask(task, issues, lastSign, noEstimate, mark);
                    });

    /** Refuses a missing member and copies the lists. */
    public WatchedTask {
        Objects.requireNonNull(task, "task");
        issues = List.copyOf(issues);
        Objects.requireNonNull(lastSign, "lastSign");
        Objects.requireNonNull(mark, "mark");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WatchedTask> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("issues", this.issues);
        document.put("lastSign", this.lastSign);
        document.put("noEstimate", this.noEstimate);
        document.put("mark", this.mark);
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
                .issues(this.issues)
                .lastSign(this.lastSign)
                .noEstimate(this.noEstimate)
                .mark(this.mark);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WatchedTask[task, issues, lastSign, noEstimate, mark]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable List<String> issues;
        private @Nullable String lastSign;
        private @Nullable Boolean noEstimate;
        private @Nullable String mark;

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
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets lastSign.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lastSign(final String value) {
            this.lastSign = value;
            return this;
        }

        /**
         * Sets noEstimate.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noEstimate(final boolean value) {
            this.noEstimate = value;
            return this;
        }

        /**
         * Sets mark.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mark(final String value) {
            this.mark = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WatchedTask build() {
            return new WatchedTask(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.lastSign, "lastSign"),
                    Objects.requireNonNull(this.noEstimate, "noEstimate"),
                    Objects.requireNonNull(this.mark, "mark"));
        }
    }
}
