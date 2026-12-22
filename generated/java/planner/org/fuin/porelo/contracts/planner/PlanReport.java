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
 * One page of what happened under one plan from a revision on, read from the plan's events.
 *
 * @param since The revision this page starts at.
 * @param sinceAt When the event before `since` was, or the plan's start where there is none; absent
 *     where that event is no longer kept.
 * @param revision The last revision this page covers, which markPlanRead takes; one below `since`
 *     when nothing is new.
 * @param readTo The revision the person marked as read last; absent while they never did.
 * @param entries What happened, in the order of the revisions; an event of no group is left out.
 * @param next The revision to pass as `since` for the following page; absent on the last page.
 * @param tokensUsed On the last page, the tokens the plan's tasks used, as Plan's `tokensUsed`;
 *     absent there wherever the figure is not known whole.
 * @param stories On the last page, the plan's stories and issues of no story, each with its ends
 *     and how far it is off, as getPlan answers them.
 */
public record PlanReport(
        long since,
        @Nullable String sinceAt,
        long revision,
        @Nullable Long readTo,
        List<PlanReportEntry> entries,
        @Nullable Long next,
        @Nullable Long tokensUsed,
        @Nullable List<PlanStory> stories)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanReport> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long since = members_.required("since", Shapes.WHOLE);
                        final String sinceAt = members_.optional("sinceAt", Shapes.TEXT);
                        final Long revision = members_.required("revision", Shapes.WHOLE);
                        final Long readTo = members_.optional("readTo", Shapes.WHOLE);
                        final List<PlanReportEntry> entries =
                                members_.required("entries", Shapes.list(PlanReportEntry.SHAPE));
                        final Long next = members_.optional("next", Shapes.WHOLE);
                        final Long tokensUsed = members_.optional("tokensUsed", Shapes.WHOLE);
                        final List<PlanStory> stories =
                                members_.optional("stories", Shapes.list(PlanStory.SHAPE));
                        if (!members_.sound()
                                || since == null
                                || revision == null
                                || entries == null) {
                            return null;
                        }
                        return new PlanReport(
                                since,
                                sinceAt,
                                revision,
                                readTo,
                                entries,
                                next,
                                tokensUsed,
                                stories);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanReport {
        entries = List.copyOf(entries);
        stories = stories == null ? null : List.copyOf(stories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanReport> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("since", this.since);
        if (this.sinceAt != null) {
            document.put("sinceAt", this.sinceAt);
        }
        document.put("revision", this.revision);
        if (this.readTo != null) {
            document.put("readTo", this.readTo);
        }
        document.put("entries", Shapes.each(this.entries, each1 -> each1.toDocument()));
        if (this.next != null) {
            document.put("next", this.next);
        }
        if (this.tokensUsed != null) {
            document.put("tokensUsed", this.tokensUsed);
        }
        if (this.stories != null) {
            document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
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
                .since(this.since)
                .sinceAt(this.sinceAt)
                .revision(this.revision)
                .readTo(this.readTo)
                .entries(this.entries)
                .next(this.next)
                .tokensUsed(this.tokensUsed)
                .stories(this.stories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanReport[since, sinceAt, revision, readTo, entries, next, tokensUsed, stories]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long since;
        private @Nullable String sinceAt;
        private @Nullable Long revision;
        private @Nullable Long readTo;
        private @Nullable List<PlanReportEntry> entries;
        private @Nullable Long next;
        private @Nullable Long tokensUsed;
        private @Nullable List<PlanStory> stories;

        private Builder() {}

        /**
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final long value) {
            this.since = value;
            return this;
        }

        /**
         * Sets sinceAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sinceAt(final @Nullable String value) {
            this.sinceAt = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets readTo.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readTo(final @Nullable Long value) {
            this.readTo = value;
            return this;
        }

        /**
         * Sets entries.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder entries(final List<PlanReportEntry> value) {
            this.entries = value;
            return this;
        }

        /**
         * Sets next.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder next(final @Nullable Long value) {
            this.next = value;
            return this;
        }

        /**
         * Sets tokensUsed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokensUsed(final @Nullable Long value) {
            this.tokensUsed = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stories(final @Nullable List<PlanStory> value) {
            this.stories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanReport build() {
            return new PlanReport(
                    Objects.requireNonNull(this.since, "since"),
                    this.sinceAt,
                    Objects.requireNonNull(this.revision, "revision"),
                    this.readTo,
                    Objects.requireNonNull(this.entries, "entries"),
                    this.next,
                    this.tokensUsed,
                    this.stories);
        }
    }
}
