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
 * @param changed The key of each entry of the analysis's `changed` the person was shown and said
 *     yes to write over. Left out, none was shown, as with an empty list: the acceptance is refused
 *     where there is one. A key that stands for no difference any more changes nothing.
 */
public record AnalysisAcceptRequest(List<String> undecided, @Nullable List<String> changed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisAcceptRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> undecided =
                                members_.required("undecided", Shapes.list(Shapes.TEXT));
                        final List<String> changed =
                                members_.optional("changed", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || undecided == null) {
                            return null;
                        }
                        return new AnalysisAcceptRequest(undecided, changed);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisAcceptRequest {
        undecided = List.copyOf(undecided);
        changed = changed == null ? null : List.copyOf(changed);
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
        if (this.changed != null) {
            document.put("changed", this.changed);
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
        return new Builder().undecided(this.undecided).changed(this.changed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisAcceptRequest[undecided, changed]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param undecided As {@link AnalysisAcceptRequest#undecided}.
     * @param changed As {@link AnalysisAcceptRequest#changed}.
     */
    public record Draft(
            @Nullable List<@Nullable String> undecided, @Nullable List<@Nullable String> changed) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "undecided", Shapes.draftList(Shapes.TEXT)),
                                        members_.optional(
                                                "changed", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisAcceptRequest.Draft[undecided, changed]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> undecided;
        private @Nullable List<String> changed;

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
         * Sets changed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder changed(final @Nullable List<String> value) {
            this.changed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisAcceptRequest build() {
            return new AnalysisAcceptRequest(
                    Objects.requireNonNull(this.undecided, "undecided"), this.changed);
        }
    }
}
