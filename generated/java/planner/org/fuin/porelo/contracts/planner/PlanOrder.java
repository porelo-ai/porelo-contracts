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
 * What became of the order of one story, or one issue of no story, of a released plan: the offers
 * it made, or the refusal that left it without a run.
 *
 * @param run The story, or the issue of no story.
 * @param story The story; absent for an issue of no story.
 * @param issues The plan's issues the order named, those that wait in its run for a blocker or a
 *     wait among them.
 * @param offers The offers the order made, by id; empty where it was refused, and where every issue
 *     it named waits for a blocker or a wait.
 * @param refused The name of the refusal that left it without a run, as a problem names it; absent
 *     where it was ordered.
 * @param detail The planner's words for that refusal; absent where it was ordered.
 */
public record PlanOrder(
        String run,
        @Nullable String story,
        List<String> issues,
        List<String> offers,
        @Nullable String refused,
        @Nullable String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanOrder> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String run = members_.required("run", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final List<String> offers =
                                members_.required("offers", Shapes.list(Shapes.TEXT));
                        final String refused = members_.optional("refused", Shapes.TEXT);
                        final String detail = members_.optional("detail", Shapes.TEXT);
                        if (!members_.sound() || run == null || issues == null || offers == null) {
                            return null;
                        }
                        return new PlanOrder(run, story, issues, offers, refused, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanOrder {
        Objects.requireNonNull(run, "run");
        issues = List.copyOf(issues);
        offers = List.copyOf(offers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanOrder> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("run", this.run);
        if (this.story != null) {
            document.put("story", this.story);
        }
        document.put("issues", this.issues);
        document.put("offers", this.offers);
        if (this.refused != null) {
            document.put("refused", this.refused);
        }
        if (this.detail != null) {
            document.put("detail", this.detail);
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
                .run(this.run)
                .story(this.story)
                .issues(this.issues)
                .offers(this.offers)
                .refused(this.refused)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanOrder[run, story, issues, offers, refused, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String run;
        private @Nullable String story;
        private @Nullable List<String> issues;
        private @Nullable List<String> offers;
        private @Nullable String refused;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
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
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets offers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder offers(final List<String> value) {
            this.offers = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable String value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder detail(final @Nullable String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanOrder build() {
            return new PlanOrder(
                    Objects.requireNonNull(this.run, "run"),
                    this.story,
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.offers, "offers"),
                    this.refused,
                    this.detail);
        }
    }
}
