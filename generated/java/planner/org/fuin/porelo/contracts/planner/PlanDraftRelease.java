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
 * What a release of the draft has to name, as its orders would make them on the board as last read,
 * counted by the rules the orders follow and written nowhere: the tasks proposed are `firstTasks`,
 * `heldBack`, `laterTasks`, `deputyStarts` and `assistantStarts` together. A story whose order
 * would be refused counts nothing.
 *
 * @param firstTasks The first tasks of its stories and issues of no story the planner starts from
 *     the plan's stock with no press, one task working an issue with its blockers counted once.
 * @param heldBack The first tasks of its issues a blocker or a wait holds back until it is done.
 * @param laterTasks Issues a split adds later are in none of the counts. The readings and reworks
 *     the planner's reading rounds allow each open issue an agent works, held back ones included:
 *     one reading, and a rework and a reading for each further round.
 * @param deputyStarts The starts of the plan's deputy over the time the plan is to run, also while
 *     it is switched off; 0 where the work rules name no deputy. They stand in no other count.
 * @param assistantStarts The starts of the plan's assistant over the time the plan is to run; 0
 *     where the work rules name none. They stand in no other count.
 * @param releaseRepositories The repositories its tasks may start in, as PlanStock's
 *     `releaseRepositories` names them once the plan runs; absent where a task's repository cannot
 *     be told.
 * @param wholeProject Whether a task of it reads every repository of the project; present with
 *     `releaseRepositories`.
 * @param byPerson Its issues a person works, in the draft's order: no order names them and nothing
 *     counts them, and the other issues of their stories start; each stays in the plan.
 */
public record PlanDraftRelease(
        long firstTasks,
        long heldBack,
        long laterTasks,
        long deputyStarts,
        long assistantStarts,
        @Nullable List<ReleaseRepository> releaseRepositories,
        @Nullable Boolean wholeProject,
        List<String> byPerson)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftRelease> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long firstTasks = members_.required("firstTasks", Shapes.WHOLE);
                        final Long heldBack = members_.required("heldBack", Shapes.WHOLE);
                        final Long laterTasks = members_.required("laterTasks", Shapes.WHOLE);
                        final Long deputyStarts = members_.required("deputyStarts", Shapes.WHOLE);
                        final Long assistantStarts =
                                members_.required("assistantStarts", Shapes.WHOLE);
                        final List<ReleaseRepository> releaseRepositories =
                                members_.optional(
                                        "releaseRepositories",
                                        Shapes.list(ReleaseRepository.SHAPE));
                        final Boolean wholeProject =
                                members_.optional("wholeProject", Shapes.TRUTH);
                        final List<String> byPerson =
                                members_.required("byPerson", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || firstTasks == null
                                || heldBack == null
                                || laterTasks == null
                                || deputyStarts == null
                                || assistantStarts == null
                                || byPerson == null) {
                            return null;
                        }
                        return new PlanDraftRelease(
                                firstTasks,
                                heldBack,
                                laterTasks,
                                deputyStarts,
                                assistantStarts,
                                releaseRepositories,
                                wholeProject,
                                byPerson);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftRelease {
        releaseRepositories = releaseRepositories == null ? null : List.copyOf(releaseRepositories);
        byPerson = List.copyOf(byPerson);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftRelease> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("firstTasks", this.firstTasks);
        document.put("heldBack", this.heldBack);
        document.put("laterTasks", this.laterTasks);
        document.put("deputyStarts", this.deputyStarts);
        document.put("assistantStarts", this.assistantStarts);
        if (this.releaseRepositories != null) {
            document.put(
                    "releaseRepositories",
                    Shapes.each(this.releaseRepositories, each1 -> each1.toDocument()));
        }
        if (this.wholeProject != null) {
            document.put("wholeProject", this.wholeProject);
        }
        document.put("byPerson", this.byPerson);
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
                .firstTasks(this.firstTasks)
                .heldBack(this.heldBack)
                .laterTasks(this.laterTasks)
                .deputyStarts(this.deputyStarts)
                .assistantStarts(this.assistantStarts)
                .releaseRepositories(this.releaseRepositories)
                .wholeProject(this.wholeProject)
                .byPerson(this.byPerson);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftRelease[firstTasks, heldBack, laterTasks, deputyStarts, assistantStarts,"
                   + " releaseRepositories, wholeProject, byPerson]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long firstTasks;
        private @Nullable Long heldBack;
        private @Nullable Long laterTasks;
        private @Nullable Long deputyStarts;
        private @Nullable Long assistantStarts;
        private @Nullable List<ReleaseRepository> releaseRepositories;
        private @Nullable Boolean wholeProject;
        private @Nullable List<String> byPerson;

        private Builder() {}

        /**
         * Sets firstTasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder firstTasks(final long value) {
            this.firstTasks = value;
            return this;
        }

        /**
         * Sets heldBack.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder heldBack(final long value) {
            this.heldBack = value;
            return this;
        }

        /**
         * Sets laterTasks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder laterTasks(final long value) {
            this.laterTasks = value;
            return this;
        }

        /**
         * Sets deputyStarts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder deputyStarts(final long value) {
            this.deputyStarts = value;
            return this;
        }

        /**
         * Sets assistantStarts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder assistantStarts(final long value) {
            this.assistantStarts = value;
            return this;
        }

        /**
         * Sets releaseRepositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder releaseRepositories(final @Nullable List<ReleaseRepository> value) {
            this.releaseRepositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder wholeProject(final @Nullable Boolean value) {
            this.wholeProject = value;
            return this;
        }

        /**
         * Sets byPerson.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder byPerson(final List<String> value) {
            this.byPerson = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftRelease build() {
            return new PlanDraftRelease(
                    Objects.requireNonNull(this.firstTasks, "firstTasks"),
                    Objects.requireNonNull(this.heldBack, "heldBack"),
                    Objects.requireNonNull(this.laterTasks, "laterTasks"),
                    Objects.requireNonNull(this.deputyStarts, "deputyStarts"),
                    Objects.requireNonNull(this.assistantStarts, "assistantStarts"),
                    this.releaseRepositories,
                    this.wholeProject,
                    Objects.requireNonNull(this.byPerson, "byPerson"));
        }
    }
}
