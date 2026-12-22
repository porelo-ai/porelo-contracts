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
 * The new bounds of an analysis a bound stopped.
 *
 * @param hours Hours from now, 1 to 168; another value is refused as BOUNDS.
 * @param tokensPerIssue Tokens per issue, above 0; another value is refused as BOUNDS.
 */
public record AnalysisExtendRequest(long hours, long tokensPerIssue) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisExtendRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long hours = members_.required("hours", Shapes.WHOLE);
                        final Long tokensPerIssue =
                                members_.required("tokensPerIssue", Shapes.WHOLE);
                        if (!members_.sound() || hours == null || tokensPerIssue == null) {
                            return null;
                        }
                        return new AnalysisExtendRequest(hours, tokensPerIssue);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisExtendRequest> read(final @Nullable Object document) {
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
        document.put("hours", this.hours);
        document.put("tokensPerIssue", this.tokensPerIssue);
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
        return new Builder().hours(this.hours).tokensPerIssue(this.tokensPerIssue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisExtendRequest[hours, tokensPerIssue]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param hours As {@link AnalysisExtendRequest#hours}.
     * @param tokensPerIssue As {@link AnalysisExtendRequest#tokensPerIssue}.
     */
    public record Draft(@Nullable Long hours, @Nullable Long tokensPerIssue) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("hours", Shapes.WHOLE),
                                        members_.required("tokensPerIssue", Shapes.WHOLE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisExtendRequest.Draft[hours, tokensPerIssue]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long hours;
        private @Nullable Long tokensPerIssue;

        private Builder() {}

        /**
         * Sets hours.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hours(final long value) {
            this.hours = value;
            return this;
        }

        /**
         * Sets tokensPerIssue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tokensPerIssue(final long value) {
            this.tokensPerIssue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisExtendRequest build() {
            return new AnalysisExtendRequest(
                    Objects.requireNonNull(this.hours, "hours"),
                    Objects.requireNonNull(this.tokensPerIssue, "tokensPerIssue"));
        }
    }
}
