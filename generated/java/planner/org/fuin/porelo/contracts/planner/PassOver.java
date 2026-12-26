package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The reason of one issue a Start answers with a new run in place of the run named, as the person
 * saw it.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param reason The member reason.
 * @param run A story's run, drawn by the planner when the run starts and kept while it stands;
 *     opaque to the window, which compares it only for equality.
 */
public record PassOver(String issue, PassOverReason reason, String run) implements WireRecord {

    /** How it is read. */
    public static final Shape<PassOver> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final PassOverReason reason =
                                members_.required("reason", Shapes.word(PassOverReason::of));
                        final String run = members_.required("run", Shapes.TEXT);
                        if (!members_.sound() || issue == null || reason == null || run == null) {
                            return null;
                        }
                        return new PassOver(issue, reason, run);
                    });

    /** Refuses a missing member and copies the lists. */
    public PassOver {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(run, "run");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PassOver> read(final @Nullable Object document) {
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
        document.put("issue", this.issue);
        document.put("reason", this.reason.text());
        document.put("run", this.run);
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
        return new Builder().issue(this.issue).reason(this.reason).run(this.run);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PassOver[issue, reason, run]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link PassOver#issue}.
     * @param reason As {@link PassOver#reason}.
     * @param run As {@link PassOver#run}.
     */
    public record Draft(
            @Nullable String issue, @Nullable PassOverReason reason, @Nullable String run) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issue", Shapes.TEXT),
                                        members_.required(
                                                "reason", Shapes.word(PassOverReason::of)),
                                        members_.required("run", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PassOver.Draft[issue, reason, run]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable PassOverReason reason;
        private @Nullable String run;

        private Builder() {}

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
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final PassOverReason value) {
            this.reason = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PassOver build() {
            return new PassOver(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.run, "run"));
        }
    }
}
