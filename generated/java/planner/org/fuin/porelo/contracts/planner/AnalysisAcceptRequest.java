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
 * What the person said yes to with the acceptance.
 *
 * @param undecided The key of each point the person has not decided yet, OPEN or IN_DISCUSSION, as
 *     the person was shown them, blocking findings excepted; empty where none is undecided.
 */
public record AnalysisAcceptRequest(List<String> undecided) implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAcceptRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> undecided =
                                members_.required("undecided", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || undecided == null) {
                            return null;
                        }
                        return new AnalysisAcceptRequest(undecided);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAcceptRequest {
        undecided = List.copyOf(undecided);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisAcceptRequest> read(final @Nullable Object document) {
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
        document.put("undecided", this.undecided);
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
        return new Builder().undecided(this.undecided);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAcceptRequest[undecided]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param undecided As {@link AnalysisAcceptRequest#undecided}.
     */
    public record Draft(@Nullable List<@Nullable String> undecided) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "undecided", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisAcceptRequest.Draft[undecided]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> undecided;

        private Builder() {}

        /**
         * Sets undecided.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder undecided(final List<String> value) {
            this.undecided = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAcceptRequest build() {
            return new AnalysisAcceptRequest(Objects.requireNonNull(this.undecided, "undecided"));
        }
    }
}
