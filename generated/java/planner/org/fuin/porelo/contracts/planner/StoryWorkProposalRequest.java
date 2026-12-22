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
 * The record StoryWorkProposalRequest.
 *
 * @param to A state named by the workflow.
 * @param issues The story's issues the work is for, each an open issue of the story an agent works,
 *     standing in a state the target's rule takes work from, or in the target itself where the
 *     story's run raised it with the reason the Start passes over, or for a proposal with any
 *     reason a Start may pass over, and it is worked there again; absent for the story's own work,
 *     its least advanced open issues the rule takes from. A list naming any other issue is refused
 *     whole.
 */
public record StoryWorkProposalRequest(String to, @Nullable List<String> issues)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWorkProposalRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String to = members_.required("to", Shapes.TEXT);
                        final List<String> issues =
                                members_.optional("issues", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || to == null) {
                            return null;
                        }
                        return new StoryWorkProposalRequest(to, issues);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWorkProposalRequest {
        Objects.requireNonNull(to, "to");
        issues = issues == null ? null : List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWorkProposalRequest> read(final @Nullable Object document) {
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
        document.put("to", this.to);
        if (this.issues != null) {
            document.put("issues", this.issues);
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
        return new Builder().to(this.to).issues(this.issues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWorkProposalRequest[to, issues]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param to As {@link StoryWorkProposalRequest#to}.
     * @param issues As {@link StoryWorkProposalRequest#issues}.
     */
    public record Draft(@Nullable String to, @Nullable List<@Nullable String> issues) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("to", Shapes.TEXT),
                                        members_.optional(
                                                "issues", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StoryWorkProposalRequest.Draft[to, issues]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String to;
        private @Nullable List<String> issues;

        private Builder() {}

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWorkProposalRequest build() {
            return new StoryWorkProposalRequest(Objects.requireNonNull(this.to, "to"), this.issues);
        }
    }
}
