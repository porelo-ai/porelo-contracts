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
 * The stories to analyze, at the versions the person saw.
 *
 * @param stories The member stories.
 * @param seen The version of each story and issue the person saw, by its id; a story or issue named
 *     here whose version changed since is refused as AnalysisChanged.
 */
public record AnalysisRequest(List<String> stories, Map<String, String> seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> stories =
                                members_.required("stories", Shapes.list(Shapes.TEXT));
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        if (!members_.sound() || stories == null || seen == null) {
                            return null;
                        }
                        return new AnalysisRequest(stories, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisRequest {
        stories = List.copyOf(stories);
        seen = Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisRequest> read(final @Nullable Object document) {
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
        document.put("stories", this.stories);
        document.put("seen", this.seen);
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
        return new Builder().stories(this.stories).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisRequest[stories, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param stories As {@link AnalysisRequest#stories}.
     * @param seen As {@link AnalysisRequest#seen}.
     */
    public record Draft(
            @Nullable List<@Nullable String> stories,
            @Nullable Map<String, @Nullable String> seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("stories", Shapes.draftList(Shapes.TEXT)),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "AnalysisRequest.Draft[stories, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> stories;
        private @Nullable Map<String, String> seen;

        private Builder() {}

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<String> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final Map<String, String> value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisRequest build() {
            return new AnalysisRequest(
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
