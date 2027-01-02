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
 * The stock of certified keys of a running plan, whose purpose is `planner/&lt;plan&gt;`: the tasks
 * of every story and every issue of no story of the plan draw from it, and so do the plan's deputy
 * and its assistant, and it ends with the plan. Without a key left for the deputy or the assistant
 * the plan goes on without it. Issues a split makes take only keys the stock has left.
 *
 * @param plan The plan's id, as getPlans names it.
 * @param needsYou Whether an issue of the plan's runs waits for a key, as no released task is left
 *     or its repository is not released: one item that asks the person for the whole plan, in place
 *     of an item for each such issue.
 * @param keysWanted How many certified keys the stock is to hold, the sum of `keysWanted` of the
 *     plan's runs and what the plan's deputy, also while it is switched off, and its assistant may
 *     still draw until the plan ends; the first task of an issue that waits for a blocker counts
 *     from the release on.
 * @param keysLeft The certified keys left in the stock; absent where Porelo did not say, which is
 *     never none.
 * @param releaseRepositories What the stock's release has to name, over all the plan's runs
 *     together, in the order of the names: each repository of an offer that waits or of an open
 *     issue an agent works in the plan's stories and its issues of no story, those held back
 *     included, once; `wanted` adds up to `keysWanted`, a task that reads every repository and
 *     names none counted in the project's own. Absent while that is not known yet, as without a
 *     board or where a task's repository cannot be told: absent is not known, an empty list none.
 * @param wholeProject Whether a task that waits for a key of the stock reads every repository of
 *     the project; present with `releaseRepositories`.
 */
public record PlanStock(
        String plan,
        boolean needsYou,
        long keysWanted,
        @Nullable Long keysLeft,
        @Nullable List<ReleaseRepository> releaseRepositories,
        @Nullable Boolean wholeProject)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanStock> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String plan = members_.required("plan", Shapes.TEXT);
                        final Boolean needsYou = members_.required("needsYou", Shapes.TRUTH);
                        final Long keysWanted = members_.required("keysWanted", Shapes.WHOLE);
                        final Long keysLeft = members_.optional("keysLeft", Shapes.WHOLE);
                        final List<ReleaseRepository> releaseRepositories =
                                members_.optional(
                                        "releaseRepositories",
                                        Shapes.list(ReleaseRepository.SHAPE));
                        final Boolean wholeProject =
                                members_.optional("wholeProject", Shapes.TRUTH);
                        if (!members_.sound()
                                || plan == null
                                || needsYou == null
                                || keysWanted == null) {
                            return null;
                        }
                        return new PlanStock(
                                plan,
                                needsYou,
                                keysWanted,
                                keysLeft,
                                releaseRepositories,
                                wholeProject);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanStock {
        Objects.requireNonNull(plan, "plan");
        releaseRepositories = releaseRepositories == null ? null : List.copyOf(releaseRepositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanStock> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("plan", this.plan);
        document.put("needsYou", this.needsYou);
        document.put("keysWanted", this.keysWanted);
        if (this.keysLeft != null) {
            document.put("keysLeft", this.keysLeft);
        }
        if (this.releaseRepositories != null) {
            document.put(
                    "releaseRepositories",
                    Shapes.each(this.releaseRepositories, each1 -> each1.toDocument()));
        }
        if (this.wholeProject != null) {
            document.put("wholeProject", this.wholeProject);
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
                .plan(this.plan)
                .needsYou(this.needsYou)
                .keysWanted(this.keysWanted)
                .keysLeft(this.keysLeft)
                .releaseRepositories(this.releaseRepositories)
                .wholeProject(this.wholeProject);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanStock[plan, needsYou, keysWanted, keysLeft, releaseRepositories, wholeProject]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String plan;
        private @Nullable Boolean needsYou;
        private @Nullable Long keysWanted;
        private @Nullable Long keysLeft;
        private @Nullable List<ReleaseRepository> releaseRepositories;
        private @Nullable Boolean wholeProject;

        private Builder() {}

        /**
         * Sets plan.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plan(final String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets needsYou.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder needsYou(final boolean value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Sets keysWanted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keysWanted(final long value) {
            this.keysWanted = value;
            return this;
        }

        /**
         * Sets keysLeft.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder keysLeft(final @Nullable Long value) {
            this.keysLeft = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanStock build() {
            return new PlanStock(
                    Objects.requireNonNull(this.plan, "plan"),
                    Objects.requireNonNull(this.needsYou, "needsYou"),
                    Objects.requireNonNull(this.keysWanted, "keysWanted"),
                    this.keysLeft,
                    this.releaseRepositories,
                    this.wholeProject);
        }
    }
}
