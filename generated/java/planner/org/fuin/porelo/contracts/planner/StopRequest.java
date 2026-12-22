package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The run the person saw, which the stop ends only while it stands, and what they saw of it before
 * a move. `tasks`, `offers` and `move` are taken only beside `run`.
 *
 * @param run A story's run, drawn by the planner when the run starts and kept while it stands;
 *     opaque to the window, which compares it only for equality.
 * @param tasks Each task at work the person was shown, as movesOverWork names it, in any order.
 * @param offers Each offer not yet started the person was shown, in any order.
 * @param move The batch of moves the run is stopped for, as saveMoves is sent it right after, but
 *     without a `requestKey`: the stop saves nothing of it, so one sent here is checked and then
 *     passed over.
 */
public record StopRequest(
        @Nullable String run,
        @Nullable List<String> tasks,
        @Nullable List<String> offers,
        @Nullable Moves move)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StopRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String run = members_.optional("run", Shapes.TEXT);
                        final List<String> tasks =
                                members_.optional("tasks", Shapes.list(Shapes.TEXT));
                        final List<String> offers =
                                members_.optional("offers", Shapes.list(Shapes.TEXT));
                        final Moves move = members_.optional("move", Moves.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new StopRequest(run, tasks, offers, move);
                    });

    /** Refuses a missing member and copies the lists. */
    public StopRequest {
        tasks = tasks == null ? null : List.copyOf(tasks);
        offers = offers == null ? null : List.copyOf(offers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StopRequest> read(final @Nullable Object document) {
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
        if (this.run != null) {
            document.put("run", this.run);
        }
        if (this.tasks != null) {
            document.put("tasks", this.tasks);
        }
        if (this.offers != null) {
            document.put("offers", this.offers);
        }
        if (this.move != null) {
            document.put("move", this.move.toDocument());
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
        return new Builder().run(this.run).tasks(this.tasks).offers(this.offers).move(this.move);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StopRequest[run, tasks, offers, move]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param run As {@link StopRequest#run}.
     * @param tasks As {@link StopRequest#tasks}.
     * @param offers As {@link StopRequest#offers}.
     * @param move As {@link StopRequest#move}.
     */
    public record Draft(
            @Nullable String run,
            @Nullable List<@Nullable String> tasks,
            @Nullable List<@Nullable String> offers,
            Moves.@Nullable Draft move) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("run", Shapes.TEXT),
                                        members_.optional("tasks", Shapes.draftList(Shapes.TEXT)),
                                        members_.optional("offers", Shapes.draftList(Shapes.TEXT)),
                                        members_.optional("move", Moves.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StopRequest.Draft[run, tasks, offers, move]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String run;
        private @Nullable List<String> tasks;
        private @Nullable List<String> offers;
        private @Nullable Moves move;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder run(final @Nullable String value) {
            this.run = value;
            return this;
        }

        /**
         * Sets tasks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tasks(final @Nullable List<String> value) {
            this.tasks = value;
            return this;
        }

        /**
         * Sets offers.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder offers(final @Nullable List<String> value) {
            this.offers = value;
            return this;
        }

        /**
         * Sets move.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder move(final @Nullable Moves value) {
            this.move = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StopRequest build() {
            return new StopRequest(this.run, this.tasks, this.offers, this.move);
        }
    }
}
