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
 * One plan's running work.
 *
 * @param revision The plan's revision the answer was read at.
 * @param runs The plan's runs, as getProjectWork gives them.
 * @param needsYou The items of the plan's own issues, by story and issue.
 */
public record PlanRunningWork(long revision, List<ProjectWorkRun> runs, List<PlanWorkNeed> needsYou)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanRunningWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final List<ProjectWorkRun> runs =
                                members_.required("runs", Shapes.list(ProjectWorkRun.SHAPE));
                        final List<PlanWorkNeed> needsYou =
                                members_.required("needsYou", Shapes.list(PlanWorkNeed.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || runs == null
                                || needsYou == null) {
                            return null;
                        }
                        return new PlanRunningWork(revision, runs, needsYou);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanRunningWork {
        runs = List.copyOf(runs);
        needsYou = List.copyOf(needsYou);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanRunningWork> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("runs", Shapes.each(this.runs, each1 -> each1.toDocument()));
        document.put("needsYou", Shapes.each(this.needsYou, each1 -> each1.toDocument()));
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
        return new Builder().revision(this.revision).runs(this.runs).needsYou(this.needsYou);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanRunningWork[revision, runs, needsYou]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long revision;
        private @Nullable List<ProjectWorkRun> runs;
        private @Nullable List<PlanWorkNeed> needsYou;

        private Builder() {}

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets runs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder runs(final List<ProjectWorkRun> value) {
            this.runs = value;
            return this;
        }

        /**
         * Sets needsYou.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder needsYou(final List<PlanWorkNeed> value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanRunningWork build() {
            return new PlanRunningWork(
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.runs, "runs"),
                    Objects.requireNonNull(this.needsYou, "needsYou"));
        }
    }
}
