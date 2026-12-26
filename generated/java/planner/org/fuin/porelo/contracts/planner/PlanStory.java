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
 * A story of the plan's scope, or an issue of no story the scope holds, with its baseline and
 * forecast. It names exactly one of `story` and `issue`.
 *
 * @param story The story; absent for an issue of no story.
 * @param issue The issue of no story the scope holds, which owns its group `&lt;issue&gt;` as a
 *     story owns its issues' groups `&lt;story&gt;:&lt;issue&gt;`; absent for a story.
 * @param shortName The story's or issue's short name; absent where the board does not hold it.
 * @param baseline What the plan promised a story when it joined the running plan, frozen then.
 * @param endByEstimates The end the story's estimates give as last computed; the plan's end while
 *     none is known.
 * @param endWithEveryIssueAtP80 The end with every issue at its 80th percentile; absent where that
 *     is not measured.
 * @param title The story's or issue's title as the tracker holds it; absent where the plan does not
 *     name it.
 * @param link The story or issue on the tracker; absent where the plan does not name it.
 * @param planned The first end by estimates after joining, frozen once known; absent until known.
 * @param reached The first time all its issues stood in review or closed; absent until reached.
 * @param offBy Reached minus planned in minutes, positive when late; absent unless both are known.
 * @param milestones The milestones the story or issue reached, in the order reached.
 */
public record PlanStory(
        @Nullable String story,
        @Nullable String issue,
        @Nullable String shortName,
        PlanBaseline baseline,
        String endByEstimates,
        @Nullable String endWithEveryIssueAtP80,
        @Nullable String title,
        @Nullable String link,
        @Nullable String planned,
        @Nullable String reached,
        @Nullable Double offBy,
        List<String> milestones)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanStory> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String shortName = members_.optional("shortName", Shapes.TEXT);
                        final PlanBaseline baseline =
                                members_.required("baseline", PlanBaseline.SHAPE);
                        final String endByEstimates =
                                members_.required("endByEstimates", Shapes.TEXT);
                        final String endWithEveryIssueAtP80 =
                                members_.optional("endWithEveryIssueAtP80", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String link = members_.optional("link", Shapes.TEXT);
                        final String planned = members_.optional("planned", Shapes.TEXT);
                        final String reached = members_.optional("reached", Shapes.TEXT);
                        final Double offBy = members_.optional("offBy", Shapes.NUMBER);
                        final List<String> milestones =
                                members_.required("milestones", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || baseline == null
                                || endByEstimates == null
                                || milestones == null) {
                            return null;
                        }
                        return new PlanStory(
                                story,
                                issue,
                                shortName,
                                baseline,
                                endByEstimates,
                                endWithEveryIssueAtP80,
                                title,
                                link,
                                planned,
                                reached,
                                offBy,
                                milestones);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanStory {
        Objects.requireNonNull(baseline, "baseline");
        Objects.requireNonNull(endByEstimates, "endByEstimates");
        milestones = List.copyOf(milestones);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanStory> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.shortName != null) {
            document.put("shortName", this.shortName);
        }
        document.put("baseline", this.baseline.toDocument());
        document.put("endByEstimates", this.endByEstimates);
        if (this.endWithEveryIssueAtP80 != null) {
            document.put("endWithEveryIssueAtP80", this.endWithEveryIssueAtP80);
        }
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.link != null) {
            document.put("link", this.link);
        }
        if (this.planned != null) {
            document.put("planned", this.planned);
        }
        if (this.reached != null) {
            document.put("reached", this.reached);
        }
        if (this.offBy != null) {
            document.put("offBy", this.offBy);
        }
        document.put("milestones", this.milestones);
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
                .story(this.story)
                .issue(this.issue)
                .shortName(this.shortName)
                .baseline(this.baseline)
                .endByEstimates(this.endByEstimates)
                .endWithEveryIssueAtP80(this.endWithEveryIssueAtP80)
                .title(this.title)
                .link(this.link)
                .planned(this.planned)
                .reached(this.reached)
                .offBy(this.offBy)
                .milestones(this.milestones);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanStory[story, issue, shortName, baseline, endByEstimates,"
                   + " endWithEveryIssueAtP80, title, link, planned, reached, offBy, milestones]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String shortName;
        private @Nullable PlanBaseline baseline;
        private @Nullable String endByEstimates;
        private @Nullable String endWithEveryIssueAtP80;
        private @Nullable String title;
        private @Nullable String link;
        private @Nullable String planned;
        private @Nullable String reached;
        private @Nullable Double offBy;
        private @Nullable List<String> milestones;

        private Builder() {}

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
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets shortName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder shortName(final @Nullable String value) {
            this.shortName = value;
            return this;
        }

        /**
         * Sets baseline.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder baseline(final PlanBaseline value) {
            this.baseline = value;
            return this;
        }

        /**
         * Sets endByEstimates.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder endByEstimates(final String value) {
            this.endByEstimates = value;
            return this;
        }

        /**
         * Sets endWithEveryIssueAtP80.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder endWithEveryIssueAtP80(final @Nullable String value) {
            this.endWithEveryIssueAtP80 = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder link(final @Nullable String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets planned.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder planned(final @Nullable String value) {
            this.planned = value;
            return this;
        }

        /**
         * Sets reached.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reached(final @Nullable String value) {
            this.reached = value;
            return this;
        }

        /**
         * Sets offBy.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder offBy(final @Nullable Double value) {
            this.offBy = value;
            return this;
        }

        /**
         * Sets milestones.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder milestones(final List<String> value) {
            this.milestones = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanStory build() {
            return new PlanStory(
                    this.story,
                    this.issue,
                    this.shortName,
                    Objects.requireNonNull(this.baseline, "baseline"),
                    Objects.requireNonNull(this.endByEstimates, "endByEstimates"),
                    this.endWithEveryIssueAtP80,
                    this.title,
                    this.link,
                    this.planned,
                    this.reached,
                    this.offBy,
                    Objects.requireNonNull(this.milestones, "milestones"));
        }
    }
}
