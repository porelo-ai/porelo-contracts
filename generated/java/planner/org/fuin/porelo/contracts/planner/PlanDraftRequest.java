package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A draft's issues, in the person's order, the work modes the person chose, and the draft's
 * revision the person saw.
 *
 * @param issues The member issues.
 * @param modes The work mode the person chose for each story and issue of no story, whole: a run
 *     left out has no choice and is ordered in the plan's default, so absent or empty clears every
 *     choice. Each run once, one the draft's issues name, with a mode among the draft answer's
 *     `offered` for it; any other is refused as InvalidSettings and nothing is written.
 * @param seen The plan's revision the person saw.
 */
public record PlanDraftRequest(
        List<PlanDraftIssue> issues, @Nullable List<PlanDraftModeChoice> modes, PlanSeen seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<PlanDraftIssue> issues =
                                members_.required("issues", Shapes.list(PlanDraftIssue.SHAPE));
                        final List<PlanDraftModeChoice> modes =
                                members_.optional("modes", Shapes.list(PlanDraftModeChoice.SHAPE));
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        if (!members_.sound() || issues == null || seen == null) {
                            return null;
                        }
                        return new PlanDraftRequest(issues, modes, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftRequest {
        issues = List.copyOf(issues);
        modes = modes == null ? null : List.copyOf(modes);
        Objects.requireNonNull(seen, "seen");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        if (this.modes != null) {
            document.put("modes", Shapes.each(this.modes, each1 -> each1.toDocument()));
        }
        document.put("seen", this.seen.toDocument());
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
        return new Builder().issues(this.issues).modes(this.modes).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftRequest[issues, modes, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issues As {@link PlanDraftRequest#issues}.
     * @param modes As {@link PlanDraftRequest#modes}.
     * @param seen As {@link PlanDraftRequest#seen}.
     */
    public record Draft(
            @Nullable List<PlanDraftIssue.@Nullable Draft> issues,
            @Nullable List<PlanDraftModeChoice.@Nullable Draft> modes,
            PlanSeen.@Nullable Draft seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "issues",
                                                Shapes.draftList(PlanDraftIssue.Draft.SHAPE)),
                                        members_.optional(
                                                "modes",
                                                Shapes.draftList(PlanDraftModeChoice.Draft.SHAPE)),
                                        members_.required("seen", PlanSeen.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanDraftRequest.Draft[issues, modes, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<PlanDraftIssue> issues;
        private @Nullable List<PlanDraftModeChoice> modes;
        private @Nullable PlanSeen seen;

        private Builder() {}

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
         * Sets modes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder modes(final @Nullable List<PlanDraftModeChoice> value) {
            this.modes = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final PlanSeen value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftRequest build() {
            return new PlanDraftRequest(
                    Objects.requireNonNull(this.issues, "issues"),
                    this.modes,
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
