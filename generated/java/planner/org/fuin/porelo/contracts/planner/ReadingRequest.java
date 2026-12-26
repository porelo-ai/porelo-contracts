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
 * The record ReadingRequest.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param round The member round.
 * @param choice The member choice.
 * @param comment The member comment.
 * @param seen The versions the person saw, by item id: the edit basis a write is checked against.
 *     The planner determines the write's targets, the items whose own stored state it changes, each
 *     request schema naming them; a target whose version here differs from the one it stands at is
 *     refused (ItemChanged), and a target without an entry is refused (BasisIncomplete), never
 *     taken as one not to check. An entry for an item that is no target is not checked, so a window
 *     may send the version of every item it showed. Always present; `{}` for a write without
 *     targets. At most 2000 entries, so the check of one write never holds an unbounded map: the
 *     most targets a write can name, a full batch of moves each carrying its story's issues, is far
 *     larger, while a window sends the versions of the items it acts on; an object of more entries
 *     is refused like one that names no versions.
 * @param mode The rework's mode, one of the Reworking rule's modes. mode, agent and model come
 *     together or not at all; without them a rework takes the rule's first mode and first model,
 *     and another choice refuses them as InvalidSettings.
 * @param agent The rework's agent, one of the Reworking rule's agents.
 * @param model The rework's model, the Reworking rule's model for that agent.
 */
public record ReadingRequest(
        String story,
        long round,
        ReadingChoice choice,
        String comment,
        Map<String, String> seen,
        @Nullable String mode,
        @Nullable String agent,
        @Nullable String model)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadingRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.required("story", Shapes.TEXT);
                        final Long round = members_.required("round", Shapes.WHOLE);
                        final ReadingChoice choice =
                                members_.required("choice", Shapes.word(ReadingChoice::of));
                        final String comment = members_.required("comment", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final String mode = members_.optional("mode", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        final String model = members_.optional("model", Shapes.TEXT);
                        if (!members_.sound()
                                || story == null
                                || round == null
                                || choice == null
                                || comment == null
                                || seen == null) {
                            return null;
                        }
                        return new ReadingRequest(
                                story, round, choice, comment, seen, mode, agent, model);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReadingRequest {
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(choice, "choice");
        Objects.requireNonNull(comment, "comment");
        seen = Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadingRequest> read(final @Nullable Object document) {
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
        document.put("story", this.story);
        document.put("round", this.round);
        document.put("choice", this.choice.text());
        document.put("comment", this.comment);
        document.put("seen", this.seen);
        if (this.mode != null) {
            document.put("mode", this.mode);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
        }
        if (this.model != null) {
            document.put("model", this.model);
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
                .story(this.story)
                .round(this.round)
                .choice(this.choice)
                .comment(this.comment)
                .seen(this.seen)
                .mode(this.mode)
                .agent(this.agent)
                .model(this.model);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadingRequest[story, round, choice, comment, seen, mode, agent, model]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param story As {@link ReadingRequest#story}.
     * @param round As {@link ReadingRequest#round}.
     * @param choice As {@link ReadingRequest#choice}.
     * @param comment As {@link ReadingRequest#comment}.
     * @param seen As {@link ReadingRequest#seen}.
     * @param mode As {@link ReadingRequest#mode}.
     * @param agent As {@link ReadingRequest#agent}.
     * @param model As {@link ReadingRequest#model}.
     */
    public record Draft(
            @Nullable String story,
            @Nullable Long round,
            @Nullable ReadingChoice choice,
            @Nullable String comment,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable String mode,
            @Nullable String agent,
            @Nullable String model) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("story", Shapes.TEXT),
                                        members_.required("round", Shapes.WHOLE),
                                        members_.required("choice", Shapes.word(ReadingChoice::of)),
                                        members_.required("comment", Shapes.TEXT),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional("mode", Shapes.TEXT),
                                        members_.optional("agent", Shapes.TEXT),
                                        members_.optional("model", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ReadingRequest.Draft[story, round, choice, comment, seen, mode, agent, model]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable Long round;
        private @Nullable ReadingChoice choice;
        private @Nullable String comment;
        private @Nullable Map<String, String> seen;
        private @Nullable String mode;
        private @Nullable String agent;
        private @Nullable String model;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets round.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder round(final long value) {
            this.round = value;
            return this;
        }

        /**
         * Sets choice.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder choice(final ReadingChoice value) {
            this.choice = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final String value) {
            this.comment = value;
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
         * Sets mode.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mode(final @Nullable String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets model.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder model(final @Nullable String value) {
            this.model = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReadingRequest build() {
            return new ReadingRequest(
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.round, "round"),
                    Objects.requireNonNull(this.choice, "choice"),
                    Objects.requireNonNull(this.comment, "comment"),
                    Objects.requireNonNull(this.seen, "seen"),
                    this.mode,
                    this.agent,
                    this.model);
        }
    }
}
