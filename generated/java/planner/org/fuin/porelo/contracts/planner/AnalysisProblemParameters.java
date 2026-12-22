package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record AnalysisProblemParameters.
 *
 * @param project The member project.
 * @param analysis The member analysis.
 * @param story The member story.
 * @param code For AnalysisRefused, what was refused.
 * @param reasons For AnalysisChanged, each story or issue that changed; for NOT_ACCEPTABLE, each
 *     reason.
 * @param release The values the person's key stock for the analysis, `planner/analysis/&lt;id&gt;`,
 *     is released with: the planner fills every one, so the person only confirms them.
 */
public record AnalysisProblemParameters(
        @Nullable String project,
        @Nullable String analysis,
        @Nullable String story,
        @Nullable String code,
        @Nullable List<String> reasons,
        @Nullable AnalysisRelease release)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisProblemParameters> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String analysis = members_.optional("analysis", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String code = members_.optional("code", Shapes.TEXT);
                        final List<String> reasons =
                                members_.optional("reasons", Shapes.list(Shapes.TEXT));
                        final AnalysisRelease release =
                                members_.optional("release", AnalysisRelease.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new AnalysisProblemParameters(
                                project, analysis, story, code, reasons, release);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisProblemParameters {
        reasons = reasons == null ? null : List.copyOf(reasons);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisProblemParameters> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.analysis != null) {
            document.put("analysis", this.analysis);
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.code != null) {
            document.put("code", this.code);
        }
        if (this.reasons != null) {
            document.put("reasons", this.reasons);
        }
        if (this.release != null) {
            document.put("release", this.release.toDocument());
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
        return new Builder()
                .project(this.project)
                .analysis(this.analysis)
                .story(this.story)
                .code(this.code)
                .reasons(this.reasons)
                .release(this.release);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisProblemParameters[project, analysis, story, code, reasons, release]";
    }

    /** The words {@code code} has today; a reader passes over one it does not know. */
    public static final class CodeWords {
        /** UNKNOWN_POINT. */
        public static final String UNKNOWN_POINT = "UNKNOWN_POINT";

        /** ANSWERED. */
        public static final String ANSWERED = "ANSWERED";

        /** UNKNOWN_CHOICE. */
        public static final String UNKNOWN_CHOICE = "UNKNOWN_CHOICE";

        /** STARTED. */
        public static final String STARTED = "STARTED";

        /** NOT_STARTED. */
        public static final String NOT_STARTED = "NOT_STARTED";

        /** STOPPED. */
        public static final String STOPPED = "STOPPED";

        /** NOT_STOPPED. */
        public static final String NOT_STOPPED = "NOT_STOPPED";

        /** BOUNDS. */
        public static final String BOUNDS = "BOUNDS";

        /** NOT_ACCEPTABLE. */
        public static final String NOT_ACCEPTABLE = "NOT_ACCEPTABLE";

        /** ACCEPTED. */
        public static final String ACCEPTED = "ACCEPTED";

        /** ENDED. */
        public static final String ENDED = "ENDED";

        private CodeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String analysis;
        private @Nullable String story;
        private @Nullable String code;
        private @Nullable List<String> reasons;
        private @Nullable AnalysisRelease release;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable String value) {
            this.analysis = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets code.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder code(final @Nullable String value) {
            this.code = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasons(final @Nullable List<String> value) {
            this.reasons = value;
            return this;
        }

        /**
         * Sets release.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder release(final @Nullable AnalysisRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisProblemParameters build() {
            return new AnalysisProblemParameters(
                    this.project, this.analysis, this.story, this.code, this.reasons, this.release);
        }
    }
}
