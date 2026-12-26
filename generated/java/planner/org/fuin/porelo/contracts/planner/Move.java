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
 * One move, naming exactly one story or one issue. An open story follows its issues: it is moved to
 * close it, or into a waiting state whose State names a `box` from a state before it in the
 * workflow, which carries along each of its issues standing in such a state and is refused
 * (MoveNotAllowed) when one of them is held; with no issue left to it, to its own state before
 * building, carrying none. Its other moves to an open state are refused (MoveNotAllowed). Its move
 * to the workflow's first closed state closes it as completed and closes with it each of its issues
 * in Review; to a later closed state, closes it as not planned and closes with it each of its
 * issues in an open state of the workflow. A closed story is reopened only into the workflow's
 * first state, and alone.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issue An issue of the board. One warned StateOutsideWorkflow moves from the state it
 *     stands in into a state of the workflow, which repairs it, under the same rules as any issue.
 * @param to The state it moves to.
 * @param reason The person's one sentence why the item is closed: what was built, or why not. Taken
 *     only on a move into a closed state and optional there, a blank one counting as none; a
 *     story's reason is given to each issue the same move closes; when the story stands in that
 *     state already, the same move sent again, each issue of it standing there too keeps it, so a
 *     comment that failed is written then; an issue's own move in the batch keeps its own reason or
 *     none. It holds at most 280 code points after trimming and no control, format, surrogate,
 *     unassigned or private-use character, no line or paragraph separator, and none of U+115F,
 *     U+2800 or U+3164, which show as blank; it is refused (MoveNotAllowed, whose own `reason`
 *     parameter is the planner's words, not this text) on a move into a state that is not closed,
 *     on an issue move whose issue stands in that state already, and on a store that keeps no
 *     reasons, before anything is written.
 */
public record Move(
        @Nullable String story, @Nullable String issue, String to, @Nullable String reason)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Move> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        if (!members_.sound() || to == null) {
                            return null;
                        }
                        return new Move(story, issue, to, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public Move {
        Objects.requireNonNull(to, "to");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Move> read(final @Nullable Object document) {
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
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        document.put("to", this.to);
        if (this.reason != null) {
            document.put("reason", this.reason);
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
        return new Builder().story(this.story).issue(this.issue).to(this.to).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Move[story, issue, to, reason]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param story As {@link Move#story}.
     * @param issue As {@link Move#issue}.
     * @param to As {@link Move#to}.
     * @param reason As {@link Move#reason}.
     */
    public record Draft(
            @Nullable String story,
            @Nullable String issue,
            @Nullable String to,
            @Nullable String reason) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional("issue", Shapes.TEXT),
                                        members_.required("to", Shapes.TEXT),
                                        members_.optional("reason", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "Move.Draft[story, issue, to, reason]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String to;
        private @Nullable String reason;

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
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Move build() {
            return new Move(
                    this.story, this.issue, Objects.requireNonNull(this.to, "to"), this.reason);
        }
    }
}
