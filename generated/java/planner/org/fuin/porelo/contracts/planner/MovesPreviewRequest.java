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
 * A batch of moves to preview against the board as the planner reads it; it carries no versions.
 *
 * @param moves The member moves.
 */
public record MovesPreviewRequest(List<Move> moves) implements WireRecord {

    /** How it is read. */
    public static final Shape<MovesPreviewRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Move> moves =
                                members_.required("moves", Shapes.list(Move.SHAPE));
                        if (!members_.sound() || moves == null) {
                            return null;
                        }
                        return new MovesPreviewRequest(moves);
                    });

    /** Refuses a missing member and copies the lists. */
    public MovesPreviewRequest {
        moves = List.copyOf(moves);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MovesPreviewRequest> read(final @Nullable Object document) {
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
        return new Builder().moves(this.moves);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MovesPreviewRequest[moves]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param moves As {@link MovesPreviewRequest#moves}.
     */
    public record Draft(@Nullable List<Move.@Nullable Draft> moves) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required(
                                                "moves", Shapes.draftList(Move.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "MovesPreviewRequest.Draft[moves]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Move> moves;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MovesPreviewRequest build() {
            return new MovesPreviewRequest(Objects.requireNonNull(this.moves, "moves"));
        }
    }
}
