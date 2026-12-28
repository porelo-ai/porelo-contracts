package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Releases the draft the person saw, with the end and the bound on tokens the person read.
 *
 * @param seen The plan's revision the person saw.
 * @param end When the plan ends, later than now and at most 168 hours after now, else
 *     InvalidSettings; it is the plan's end in place of the work rules' hours.
 * @param tokens The most tokens the plan's tasks may use, cache reads included, in place of the
 *     work rules' bound: once they are used it starts nothing more, and tasks at work go on.
 */
public record PlanReleaseRequest(PlanSeen seen, String end, long tokens) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReleaseRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PlanSeen seen = members_.required("seen", PlanSeen.SHAPE);
                        final String end = members_.required("end", Shapes.TEXT);
                        final Long tokens = members_.required("tokens", Shapes.WHOLE);
                        if (!members_.sound() || seen == null || end == null || tokens == null) {
                            return null;
                        }
                        return new PlanReleaseRequest(seen, end, tokens);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanReleaseRequest {
        Objects.requireNonNull(seen, "seen");
        Objects.requireNonNull(end, "end");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReleaseRequest> read(final @Nullable Object document) {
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
        document.put("seen", this.seen.toDocument());
        document.put("end", this.end);
        document.put("tokens", this.tokens);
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
        return new Builder().seen(this.seen).end(this.end).tokens(this.tokens);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReleaseRequest[seen, end, tokens]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param seen As {@link PlanReleaseRequest#seen}.
     * @param end As {@link PlanReleaseRequest#end}.
     * @param tokens As {@link PlanReleaseRequest#tokens}.
     */
    public record Draft(
            PlanSeen.@Nullable Draft seen, @Nullable String end, @Nullable Long tokens) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("seen", PlanSeen.Draft.SHAPE),
                                        members_.required("end", Shapes.TEXT),
                                        members_.required("tokens", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanReleaseRequest.Draft[seen, end, tokens]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PlanSeen seen;
        private @Nullable String end;
        private @Nullable Long tokens;

        private Builder() {}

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
         * Sets end.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder end(final String value) {
            this.end = value;
            return this;
        }

        /**
         * Sets tokens.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokens(final long value) {
            this.tokens = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReleaseRequest build() {
            return new PlanReleaseRequest(
                    Objects.requireNonNull(this.seen, "seen"),
                    Objects.requireNonNull(this.end, "end"),
                    Objects.requireNonNull(this.tokens, "tokens"));
        }
    }
}
