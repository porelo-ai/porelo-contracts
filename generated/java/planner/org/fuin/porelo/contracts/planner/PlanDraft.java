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
 * A plan's draft with its open checks on the board as last read, and its plan placed on that board.
 * Nothing of it runs; it is not to be acted on until the person releases it.
 *
 * @param id The member id.
 * @param name The draft's name as the person gave it; absent while it has none.
 * @param revision The revision of the draft's last event; putDraft, deleteDraft and releasePlan
 *     send it back as `seen`.
 * @param made When the draft was made; a later change of it does not move it.
 * @param draftAnalysis The id of the draft's analysis, which getAnalysis answers; absent where the
 *     work rules ask for none, the draft holds no story, or none could be made, which the check
 *     ANALYSIS_NOT_MADE says.
 * @param issues The draft's issues in the person's order.
 * @param checks The open checks, in the draft's order and per issue in the order of their kinds;
 *     empty when it may be released.
 * @param modes The work modes of each story and issue of no story whose order would be made, in the
 *     draft's order: none for a run whose issues a person works alone or whose order would be
 *     refused.
 * @param plan The plan a release now would start, in state DRAFT and at the draft's revision, with
 *     its placements unless getDraft is asked without them: each open issue of the draft the board
 *     holds on its agent's lane with its forecast time, counted as ready to start whatever its open
 *     checks. One that waits on an issue outside the draft has no time and the reason BLOCKED_BY;
 *     one without an estimate is marked `unestimated`. An issue the board does not hold, or a
 *     closed one, has no placement; a draft of no issue has no story and no placement. Computed at
 *     each answer and never kept. Its bounds are the end and tokens a release proposes, from the
 *     work rules at this answer, else 12 hours and 600,000,000 tokens.
 * @param release What a release of the draft has to name, as its orders would make them on the
 *     board as last read, counted by the rules the orders follow and written nowhere: the tasks
 *     proposed are `firstTasks`, `heldBack`, `laterTasks`, `deputyStarts` and `assistantStarts`
 *     together. A story whose order would be refused counts nothing.
 */
public record PlanDraft(
        String id,
        @Nullable String name,
        long revision,
        String made,
        @Nullable String draftAnalysis,
        List<PlanDraftIssue> issues,
        List<PlanDraftCheck> checks,
        List<PlanDraftModes> modes,
        Plan plan,
        PlanDraftRelease release)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraft> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final String made = members_.required("made", Shapes.TEXT);
                        final String draftAnalysis =
                                members_.optional("draftAnalysis", Shapes.TEXT);
                        final List<PlanDraftIssue> issues =
                                members_.required("issues", Shapes.list(PlanDraftIssue.SHAPE));
                        final List<PlanDraftCheck> checks =
                                members_.required("checks", Shapes.list(PlanDraftCheck.SHAPE));
                        final List<PlanDraftModes> modes =
                                members_.required("modes", Shapes.list(PlanDraftModes.SHAPE));
                        final Plan plan = members_.required("plan", Plan.SHAPE);
                        final PlanDraftRelease release =
                                members_.required("release", PlanDraftRelease.SHAPE);
                        if (!members_.sound()
                                || id == null
                                || revision == null
                                || made == null
                                || issues == null
                                || checks == null
                                || modes == null
                                || plan == null
                                || release == null) {
                            return null;
                        }
                        return new PlanDraft(
                                id,
                                name,
                                revision,
                                made,
                                draftAnalysis,
                                issues,
                                checks,
                                modes,
                                plan,
                                release);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraft {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(made, "made");
        issues = List.copyOf(issues);
        checks = List.copyOf(checks);
        modes = List.copyOf(modes);
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(release, "release");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraft> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.name != null) {
            document.put("name", this.name);
        }
        document.put("revision", this.revision);
        document.put("made", this.made);
        if (this.draftAnalysis != null) {
            document.put("draftAnalysis", this.draftAnalysis);
        }
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("checks", Shapes.each(this.checks, each1 -> each1.toDocument()));
        document.put("modes", Shapes.each(this.modes, each1 -> each1.toDocument()));
        document.put("plan", this.plan.toDocument());
        document.put("release", this.release.toDocument());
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
                .id(this.id)
                .name(this.name)
                .revision(this.revision)
                .made(this.made)
                .draftAnalysis(this.draftAnalysis)
                .issues(this.issues)
                .checks(this.checks)
                .modes(this.modes)
                .plan(this.plan)
                .release(this.release);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraft[id, name, revision, made, draftAnalysis, issues, checks, modes, plan,"
                   + " release]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String name;
        private @Nullable Long revision;
        private @Nullable String made;
        private @Nullable String draftAnalysis;
        private @Nullable List<PlanDraftIssue> issues;
        private @Nullable List<PlanDraftCheck> checks;
        private @Nullable List<PlanDraftModes> modes;
        private @Nullable Plan plan;
        private @Nullable PlanDraftRelease release;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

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
         * Sets made.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder made(final String value) {
            this.made = value;
            return this;
        }

        /**
         * Sets draftAnalysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder draftAnalysis(final @Nullable String value) {
            this.draftAnalysis = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<PlanDraftIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets checks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checks(final List<PlanDraftCheck> value) {
            this.checks = value;
            return this;
        }

        /**
         * Sets modes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modes(final List<PlanDraftModes> value) {
            this.modes = value;
            return this;
        }

        /**
         * Sets plan.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder plan(final Plan value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets release.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder release(final PlanDraftRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraft build() {
            return new PlanDraft(
                    Objects.requireNonNull(this.id, "id"),
                    this.name,
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.made, "made"),
                    this.draftAnalysis,
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.checks, "checks"),
                    Objects.requireNonNull(this.modes, "modes"),
                    Objects.requireNonNull(this.plan, "plan"),
                    Objects.requireNonNull(this.release, "release"));
        }
    }
}
