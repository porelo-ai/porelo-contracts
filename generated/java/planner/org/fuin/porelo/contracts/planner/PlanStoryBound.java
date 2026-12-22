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
 * How many issues and minutes the assistant may add to a story.
 *
 * @param issues The member issues.
 * @param minutes The member minutes.
 */
public record PlanStoryBound(long issues, long minutes) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanStoryBound> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long issues = members_.required("issues", Shapes.WHOLE);
                        final Long minutes = members_.required("minutes", Shapes.WHOLE);
                        if (!members_.sound() || issues == null || minutes == null) {
                            return null;
                        }
                        return new PlanStoryBound(issues, minutes);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanStoryBound> read(final @Nullable Object document) {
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
        document.put("issues", this.issues);
        document.put("minutes", this.minutes);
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
        return new Builder().issues(this.issues).minutes(this.minutes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanStoryBound[issues, minutes]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issues As {@link PlanStoryBound#issues}.
     * @param minutes As {@link PlanStoryBound#minutes}.
     */
    public record Draft(@Nullable Long issues, @Nullable Long minutes) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issues", Shapes.WHOLE),
                                        members_.required("minutes", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanStoryBound.Draft[issues, minutes]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long issues;
        private @Nullable Long minutes;

        private Builder() {}

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final long value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets minutes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder minutes(final long value) {
            this.minutes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanStoryBound build() {
            return new PlanStoryBound(
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.minutes, "minutes"));
        }
    }
}
