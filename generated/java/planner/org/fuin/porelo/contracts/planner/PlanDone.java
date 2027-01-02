package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One issue's work that landed, over the one task of the plan that built or reworked it. An issue
 * built and then reworked has one each. A reading has none, nor has an issue done without a task of
 * this plan.
 *
 * @param group The group the issue has among the placements.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param shortName The issue's short name; absent where the board does not hold it.
 * @param title The issue's title as the tracker holds it; absent where the planner does not hold
 *     it.
 * @param size The issue's size; absent where it has none.
 * @param link The issue on the tracker; absent where the planner does not hold it.
 * @param lane The lane its task worked on, named as a placement's.
 * @param subLane The sub-lane it stands on, named as a placement's; absent on the agent's own row.
 *     No two of the plan's done work stand on one sub-lane at once.
 * @param repository The repository whose task worked it, by its name; absent where the planner
 *     names none.
 * @param start When its task started.
 * @param end When its task ended; the work is done since it landed, which may be later.
 */
public record PlanDone(
        String group,
        String issue,
        @Nullable String shortName,
        @Nullable String title,
        @Nullable String size,
        @Nullable String link,
        String lane,
        @Nullable String subLane,
        @Nullable String repository,
        String start,
        String end)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDone> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String group = members_.required("group", Shapes.TEXT);
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String shortName = members_.optional("shortName", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String size = members_.optional("size", Shapes.TEXT);
                        final String link = members_.optional("link", Shapes.TEXT);
                        final String lane = members_.required("lane", Shapes.TEXT);
                        final String subLane = members_.optional("subLane", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String start = members_.required("start", Shapes.TEXT);
                        final String end = members_.required("end", Shapes.TEXT);
                        if (!members_.sound()
                                || group == null
                                || issue == null
                                || lane == null
                                || start == null
                                || end == null) {
                            return null;
                        }
                        return new PlanDone(
                                group,
                                issue,
                                shortName,
                                title,
                                size,
                                link,
                                lane,
                                subLane,
                                repository,
                                start,
                                end);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDone {
        Objects.requireNonNull(group, "group");
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(lane, "lane");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDone> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("group", this.group);
        document.put("issue", this.issue);
        if (this.shortName != null) {
            document.put("shortName", this.shortName);
        }
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.size != null) {
            document.put("size", this.size);
        }
        if (this.link != null) {
            document.put("link", this.link);
        }
        document.put("lane", this.lane);
        if (this.subLane != null) {
            document.put("subLane", this.subLane);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("start", this.start);
        document.put("end", this.end);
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
                .group(this.group)
                .issue(this.issue)
                .shortName(this.shortName)
                .title(this.title)
                .size(this.size)
                .link(this.link)
                .lane(this.lane)
                .subLane(this.subLane)
                .repository(this.repository)
                .start(this.start)
                .end(this.end);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDone[group, issue, shortName, title, size, link, lane, subLane, repository,"
                   + " start, end]";
    }

    /** The words {@code size} has today; a reader passes over one it does not know. */
    public static final class SizeWords {
        /** XS. */
        public static final String XS = "XS";

        /** S. */
        public static final String S = "S";

        /** M. */
        public static final String M = "M";

        /** L. */
        public static final String L = "L";

        /** XL. */
        public static final String XL = "XL";

        private SizeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String group;
        private @Nullable String issue;
        private @Nullable String shortName;
        private @Nullable String title;
        private @Nullable String size;
        private @Nullable String link;
        private @Nullable String lane;
        private @Nullable String subLane;
        private @Nullable String repository;
        private @Nullable String start;
        private @Nullable String end;

        private Builder() {}

        /**
         * Sets group.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder group(final String value) {
            this.group = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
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
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable String value) {
            this.size = value;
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
         * Sets lane.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lane(final String value) {
            this.lane = value;
            return this;
        }

        /**
         * Sets subLane.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder subLane(final @Nullable String value) {
            this.subLane = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder start(final String value) {
            this.start = value;
            return this;
        }

        /**
         * Sets end.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder end(final String value) {
            this.end = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDone build() {
            return new PlanDone(
                    Objects.requireNonNull(this.group, "group"),
                    Objects.requireNonNull(this.issue, "issue"),
                    this.shortName,
                    this.title,
                    this.size,
                    this.link,
                    Objects.requireNonNull(this.lane, "lane"),
                    this.subLane,
                    this.repository,
                    Objects.requireNonNull(this.start, "start"),
                    Objects.requireNonNull(this.end, "end"));
        }
    }
}
