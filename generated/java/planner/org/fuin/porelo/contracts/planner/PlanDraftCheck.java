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
 * One open check of a draft.
 *
 * @param kind What stands against an issue of a draft.
 * @param issue The draft's issue the check stands on.
 * @param names What the check names besides: the field for NO_PLAN_FIELD, the state for
 *     NOT_IN_BACKLOG, the story for NOT_IN_STORY, the blocker for DEPENDENCY_OUTSIDE, the plan's id
 *     for HELD_BY_PLAN and STORY_HELD, or the field's text where it is no plan's mark, the draft's
 *     analysis for ANALYSIS_NOT_ACCEPTED, why none could be made for ANALYSIS_NOT_MADE, in one line
 *     of the planner's words; absent for the others, and for ANALYSIS_NOT_MADE while no reason is
 *     kept, as after a restart of the planner.
 * @param settles How the person may settle it in the draft, in this order; empty for a check
 *     settled outside the draft: NO_PLAN_FIELD, which the person settles by adding the text field
 *     Plan to the project's board, ANALYSIS_NOT_ACCEPTED, which the person settles by accepting the
 *     draft's analysis, and ANALYSIS_NOT_MADE, which goes once the planner made the analysis, tried
 *     again at the person's next read of the draft and at its release.
 */
public record PlanDraftCheck(
        String kind, String issue, @Nullable String names, List<String> settles)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftCheck> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String names = members_.optional("names", Shapes.TEXT);
                        final List<String> settles =
                                members_.required("settles", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || kind == null || issue == null || settles == null) {
                            return null;
                        }
                        return new PlanDraftCheck(kind, issue, names, settles);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftCheck {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(issue, "issue");
        settles = List.copyOf(settles);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftCheck> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("issue", this.issue);
        if (this.names != null) {
            document.put("names", this.names);
        }
        document.put("settles", this.settles);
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
                .kind(this.kind)
                .issue(this.issue)
                .names(this.names)
                .settles(this.settles);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftCheck[kind, issue, names, settles]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String issue;
        private @Nullable String names;
        private @Nullable List<String> settles;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets names.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder names(final @Nullable String value) {
            this.names = value;
            return this;
        }

        /**
         * Sets settles.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder settles(final List<String> value) {
            this.settles = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftCheck build() {
            return new PlanDraftCheck(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.issue, "issue"),
                    this.names,
                    Objects.requireNonNull(this.settles, "settles"));
        }
    }
}
