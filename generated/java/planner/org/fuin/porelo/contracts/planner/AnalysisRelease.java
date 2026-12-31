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
 * The values the person's key stock for the analysis, `planner/analysis/&lt;id&gt;`, is released
 * with: the planner fills every one, so the person only confirms them.
 *
 * @param stock The stock's purpose, `planner/analysis/&lt;id&gt;`.
 * @param tasksWanted The unused keys the stock is to hold before the agents start, those it holds
 *     already included: one for each agent the start, Extend or Analyze again starts. Keys already
 *     used are not in it; it is the `count` KeyStock takes.
 * @param releaseRepositories The repositories the lanes work, each with the unused keys wanted
 *     there, one for each agent that works it, never counting tasks started before.
 * @param wholeProject True where a whole-set reviewer, or a lane of more than one repository, reads
 *     all repositories of the project.
 * @param until The end the analysis gets, which the release's keys are kept within: before its
 *     start, the time asked plus the hours its Start chose, else the work rules' analysis hours
 *     (one hour without rules); for an Extend, the new end it asks for; once started, the end it
 *     runs until. Where it follows the clock, the stream does not send the analysis again for it
 *     alone, so read the analysis anew right before the release.
 */
public record AnalysisRelease(
        String stock,
        long tasksWanted,
        List<ReleaseRepository> releaseRepositories,
        boolean wholeProject,
        String until)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisRelease> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String stock = members_.required("stock", Shapes.TEXT);
                        final Long tasksWanted = members_.required("tasksWanted", Shapes.WHOLE);
                        final List<ReleaseRepository> releaseRepositories =
                                members_.required(
                                        "releaseRepositories",
                                        Shapes.list(ReleaseRepository.SHAPE));
                        final Boolean wholeProject =
                                members_.required("wholeProject", Shapes.TRUTH);
                        final String until = members_.required("until", Shapes.TEXT);
                        if (!members_.sound()
                                || stock == null
                                || tasksWanted == null
                                || releaseRepositories == null
                                || wholeProject == null
                                || until == null) {
                            return null;
                        }
                        return new AnalysisRelease(
                                stock, tasksWanted, releaseRepositories, wholeProject, until);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisRelease {
        Objects.requireNonNull(stock, "stock");
        releaseRepositories = List.copyOf(releaseRepositories);
        Objects.requireNonNull(until, "until");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisRelease> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("stock", this.stock);
        document.put("tasksWanted", this.tasksWanted);
        document.put(
                "releaseRepositories",
                Shapes.each(this.releaseRepositories, each1 -> each1.toDocument()));
        document.put("wholeProject", this.wholeProject);
        document.put("until", this.until);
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
                .stock(this.stock)
                .tasksWanted(this.tasksWanted)
                .releaseRepositories(this.releaseRepositories)
                .wholeProject(this.wholeProject)
                .until(this.until);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisRelease[stock, tasksWanted, releaseRepositories, wholeProject, until]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String stock;
        private @Nullable Long tasksWanted;
        private @Nullable List<ReleaseRepository> releaseRepositories;
        private @Nullable Boolean wholeProject;
        private @Nullable String until;

        private Builder() {}

        /**
         * Sets stock.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stock(final String value) {
            this.stock = value;
            return this;
        }

        /**
         * Sets tasksWanted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tasksWanted(final long value) {
            this.tasksWanted = value;
            return this;
        }

        /**
         * Sets releaseRepositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder releaseRepositories(final List<ReleaseRepository> value) {
            this.releaseRepositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wholeProject(final boolean value) {
            this.wholeProject = value;
            return this;
        }

        /**
         * Sets until.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder until(final String value) {
            this.until = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisRelease build() {
            return new AnalysisRelease(
                    Objects.requireNonNull(this.stock, "stock"),
                    Objects.requireNonNull(this.tasksWanted, "tasksWanted"),
                    Objects.requireNonNull(this.releaseRepositories, "releaseRepositories"),
                    Objects.requireNonNull(this.wholeProject, "wholeProject"),
                    Objects.requireNonNull(this.until, "until"));
        }
    }
}
