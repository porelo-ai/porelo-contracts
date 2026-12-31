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
 * An analysis neither accepted nor ended.
 *
 * @param analysis An analysis's id, drawn by the planner when the analysis is made: at most 39
 *     lower-case letters, digits and hyphens, so that its chat `analysis-&lt;id&gt;` is a
 *     conversation name Porelo takes.
 * @param stories The member stories.
 * @param standing How an analysis stands for the person, worked out by the planner alone, so that
 *     every page says the same. The first that holds: RUNNING while its agents are being started or
 *     it is being accepted; NOT_STARTED where it is made and no start of it is under way; READY
 *     where nothing holds its acceptance (`waiting` is empty), also after a bound stopped it;
 *     STOPPED once a bound stopped it, or once the task of one of its agents ended without a
 *     finished result, also while other agents still work: `waiting` names that agent, `state`
 *     stays RUNNING, `stoppedBy` stays absent, and extendAnalysis answers NOT_STOPPED, so
 *     analyzeAgain is the way on; QUESTION where a question to the person is open, or where no
 *     agent works any more and a blocking finding waits for the person; RUNNING otherwise. Points
 *     the person has not decided change nothing of it.
 * @param tasks The task of each of its agents that has one, by its machine, its project on Porelo
 *     and its name; empty before the start.
 * @param plan The id of the draft of a plan the analysis belongs to; absent where it belongs to
 *     none.
 */
public record OpenAnalysis(
        String analysis,
        List<String> stories,
        String standing,
        List<AnalysisTask> tasks,
        @Nullable String plan)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OpenAnalysis> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String analysis = members_.required("analysis", Shapes.TEXT);
                        final List<String> stories =
                                members_.required("stories", Shapes.list(Shapes.TEXT));
                        final String standing = members_.required("standing", Shapes.TEXT);
                        final List<AnalysisTask> tasks =
                                members_.required("tasks", Shapes.list(AnalysisTask.SHAPE));
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        if (!members_.sound()
                                || analysis == null
                                || stories == null
                                || standing == null
                                || tasks == null) {
                            return null;
                        }
                        return new OpenAnalysis(analysis, stories, standing, tasks, plan);
                    });

    /** Refuses a missing member and copies the lists. */
    public OpenAnalysis {
        Objects.requireNonNull(analysis, "analysis");
        stories = List.copyOf(stories);
        Objects.requireNonNull(standing, "standing");
        tasks = List.copyOf(tasks);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OpenAnalysis> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis);
        document.put("stories", this.stories);
        document.put("standing", this.standing);
        document.put("tasks", Shapes.each(this.tasks, each1 -> each1.toDocument()));
        if (this.plan != null) {
            document.put("plan", this.plan);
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
                .analysis(this.analysis)
                .stories(this.stories)
                .standing(this.standing)
                .tasks(this.tasks)
                .plan(this.plan);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OpenAnalysis[analysis, stories, standing, tasks, plan]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String analysis;
        private @Nullable List<String> stories;
        private @Nullable String standing;
        private @Nullable List<AnalysisTask> tasks;
        private @Nullable String plan;

        private Builder() {}

        /**
         * Sets analysis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder analysis(final String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<String> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final String value) {
            this.standing = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasks(final List<AnalysisTask> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OpenAnalysis build() {
            return new OpenAnalysis(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.standing, "standing"),
                    Objects.requireNonNull(this.tasks, "tasks"),
                    this.plan);
        }
    }
}
