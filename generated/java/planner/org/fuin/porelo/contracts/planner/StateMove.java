package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One issue or story moved to a state, each once in a batch.
 *
 * @param issue The issue's or the story's id; a story passes no states on its way (no through).
 * @param to The member to.
 * @param reason Why the issue is closed, taken only on a move into a closed state, as Move's
 *     reason; with through, it goes with the last step.
 * @param through The states the issue passes before its target, in order, each judged and saved as
 *     a move of its own on the board the steps before it leave, so the issue's history shows each
 *     stage. A step the rules refuse refuses the whole move with that step named (its from and to),
 *     and nothing of it is saved; a store failure after a step stood answers the issue PartlySaved,
 *     naming the steps that stand. No closed state is passed, none twice, and neither the issue's
 *     own state nor its target.
 */
public record StateMove(
        String issue, String to, @Nullable String reason, @Nullable List<String> through)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StateMove> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final List<String> through =
                                members_.optional("through", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || issue == null || to == null) {
                            return null;
                        }
                        return new StateMove(issue, to, reason, through);
                    });

    /** Refuses a missing member and copies the lists. */
    public StateMove {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(to, "to");
        through = through == null ? null : List.copyOf(through);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StateMove> read(final @Nullable Object document) {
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
        document.put("to", this.to);
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.through != null) {
            document.put("through", this.through);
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
                .issue(this.issue)
                .to(this.to)
                .reason(this.reason)
                .through(this.through);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StateMove[issue, to, reason, through]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link StateMove#issue}.
     * @param to As {@link StateMove#to}.
     * @param reason As {@link StateMove#reason}.
     * @param through As {@link StateMove#through}.
     */
    public record Draft(
            @Nullable String issue,
            @Nullable String to,
            @Nullable String reason,
            @Nullable List<@Nullable String> through) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issue", Shapes.TEXT),
                                        members_.required("to", Shapes.TEXT),
                                        members_.optional("reason", Shapes.TEXT),
                                        members_.optional(
                                                "through", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StateMove.Draft[issue, to, reason, through]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String to;
        private @Nullable String reason;
        private @Nullable List<String> through;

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
         * Sets through.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder through(final @Nullable List<String> value) {
            this.through = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StateMove build() {
            return new StateMove(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.to, "to"),
                    this.reason,
                    this.through);
        }
    }
}
