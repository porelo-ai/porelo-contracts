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
 * An analysis that asks the person, whether a Start, the person or a plan's draft made it.
 *
 * @param analysis An analysis's id, drawn by the planner when the analysis is made: at most 39
 *     lower-case letters, digits and hyphens, so that its chat `analysis-&lt;id&gt;` is a
 *     conversation name Porelo takes.
 * @param stories The member stories.
 * @param standing What is wanted: NOT_STARTED, READY, STOPPED or QUESTION. Never RUNNING, which
 *     asks nobody.
 */
public record AnalysisNeed(String analysis, List<String> stories, String standing)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisNeed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String analysis = members_.required("analysis", Shapes.TEXT);
                        final List<String> stories =
                                members_.required("stories", Shapes.list(Shapes.TEXT));
                        final String standing = members_.required("standing", Shapes.TEXT);
                        if (!members_.sound()
                                || analysis == null
                                || stories == null
                                || standing == null) {
                            return null;
                        }
                        return new AnalysisNeed(analysis, stories, standing);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisNeed {
        Objects.requireNonNull(analysis, "analysis");
        stories = List.copyOf(stories);
        Objects.requireNonNull(standing, "standing");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisNeed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("analysis", this.analysis);
        document.put("stories", this.stories);
        document.put("standing", this.standing);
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
        return new Builder().analysis(this.analysis).stories(this.stories).standing(this.standing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisNeed[analysis, stories, standing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String analysis;
        private @Nullable List<String> stories;
        private @Nullable String standing;

        private Builder() {}

        /**
         * Sets analysis.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder analysis(final String value) {
            this.analysis = value;
            return this;
        }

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
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final String value) {
            this.standing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisNeed build() {
            return new AnalysisNeed(
                    Objects.requireNonNull(this.analysis, "analysis"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.standing, "standing"));
        }
    }
}
