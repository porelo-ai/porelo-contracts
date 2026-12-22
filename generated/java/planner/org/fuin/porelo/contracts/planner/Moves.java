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
 * A batch of moves with the versions seen, its preview's targets, and the digest of its preview; a
 * batch that confirms its warnings may leave the digest out, and the planner's preview of the same
 * moves stands for it.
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
 * @param moves The member moves.
 * @param digest A SHA-256 over what a preview showed, as 64 lower-case hexadecimal characters;
 *     opaque to the window, which only sends it back with the save.
 * @param confirm Whether the person confirmed the preview's warnings.
 */
public record Moves(
        @Nullable String requestKey,
        Map<String, String> seen,
        List<Move> moves,
        @Nullable String digest,
        @Nullable Boolean confirm)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Moves> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final List<Move> moves =
                                members_.required("moves", Shapes.list(Move.SHAPE));
                        final String digest = members_.optional("digest", Shapes.TEXT);
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        if (!members_.sound() || seen == null || moves == null) {
                            return null;
                        }
                        return new Moves(requestKey, seen, moves, digest, confirm);
                    });

    /** Refuses a missing member and copies the lists. */
    public Moves {
        seen = Shapes.copy(seen);
        moves = List.copyOf(moves);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Moves> read(final @Nullable Object document) {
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
        document.put("seen", this.seen);
        document.put("moves", Shapes.each(this.moves, each1 -> each1.toDocument()));
        if (this.digest != null) {
            document.put("digest", this.digest);
        }
        if (this.confirm != null) {
            document.put("confirm", this.confirm);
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
                .requestKey(this.requestKey)
                .seen(this.seen)
                .moves(this.moves)
                .digest(this.digest)
                .confirm(this.confirm);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Moves[requestKey, seen, moves, digest, confirm]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link Moves#requestKey}.
     * @param seen As {@link Moves#seen}.
     * @param moves As {@link Moves#moves}.
     * @param digest As {@link Moves#digest}.
     * @param confirm As {@link Moves#confirm}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable List<Move.@Nullable Draft> moves,
            @Nullable String digest,
            @Nullable Boolean confirm) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.required(
                                                "moves", Shapes.draftList(Move.Draft.SHAPE)),
                                        members_.optional("digest", Shapes.TEXT),
                                        members_.optional("confirm", Shapes.TRUTH)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "Moves.Draft[requestKey, seen, moves, digest, confirm]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable Map<String, String> seen;
        private @Nullable List<Move> moves;
        private @Nullable String digest;
        private @Nullable Boolean confirm;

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
         * Sets moves.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder moves(final List<Move> value) {
            this.moves = value;
            return this;
        }

        /**
         * Sets digest.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder digest(final @Nullable String value) {
            this.digest = value;
            return this;
        }

        /**
         * Sets confirm.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder confirm(final @Nullable Boolean value) {
            this.confirm = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Moves build() {
            return new Moves(
                    this.requestKey,
                    Objects.requireNonNull(this.seen, "seen"),
                    Objects.requireNonNull(this.moves, "moves"),
                    this.digest,
                    this.confirm);
        }
    }
}
