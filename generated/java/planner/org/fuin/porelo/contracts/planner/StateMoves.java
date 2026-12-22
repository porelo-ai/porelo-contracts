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
 * Issues each moved to a state.
 *
 * @param requestKey The caller's own key of this save, drawn once for it, such as a random UUID.
 *     The same key with the same content answers as the first call did and makes nothing new, also
 *     after the planner restarted; a repeat while the first call still runs waits for it. So a save
 *     that was queued and then refused needs a new key to be sent anew: its old key answers that it
 *     was queued, and sends nothing. A call itself refused with nothing written frees its key. The
 *     same key with other content, or from another caller, is refused as RequestKeyReused and
 *     writes nothing; `confirm` is content. So is a key whose save is no longer kept: the board is
 *     read before anything is sent again. `GET /projects/{project}/saves/{save}` takes the key in
 *     place of the save's id. The key stays with the planner and is written into no issue. The
 *     newest 1000 ended saves of a project are kept; in a project without an adapter they are kept
 *     only until the planner stops.
 * @param moves The member moves.
 */
public record StateMoves(@Nullable String requestKey, List<StateMove> moves) implements WireRecord {

    /** How it is read. */
    public static final Shape<StateMoves> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final List<StateMove> moves =
                                members_.required("moves", Shapes.list(StateMove.SHAPE));
                        if (!members_.sound() || moves == null) {
                            return null;
                        }
                        return new StateMoves(requestKey, moves);
                    });

    /** Refuses a missing member and copies the lists. */
    public StateMoves {
        moves = List.copyOf(moves);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StateMoves> read(final @Nullable Object document) {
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
        if (this.requestKey != null) {
            document.put("requestKey", this.requestKey);
        }
        document.put("moves", Shapes.each(this.moves, each1 -> each1.toDocument()));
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
        return new Builder().requestKey(this.requestKey).moves(this.moves);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StateMoves[requestKey, moves]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link StateMoves#requestKey}.
     * @param moves As {@link StateMoves#moves}.
     */
    public record Draft(
            @Nullable String requestKey, @Nullable List<StateMove.@Nullable Draft> moves) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required(
                                                "moves", Shapes.draftList(StateMove.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StateMoves.Draft[requestKey, moves]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable List<StateMove> moves;

        private Builder() {}

        /**
         * Sets requestKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder requestKey(final @Nullable String value) {
            this.requestKey = value;
            return this;
        }

        /**
         * Sets moves.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder moves(final List<StateMove> value) {
            this.moves = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StateMoves build() {
            return new StateMoves(this.requestKey, Objects.requireNonNull(this.moves, "moves"));
        }
    }
}
