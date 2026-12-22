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
 * New issues and changes of existing issues, applied in one call.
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
 * @param creates The member creates.
 * @param updates The member updates.
 * @param confirm Whether the caller confirms the lines the write adds or changes that name who
 *     asked for them; without it such a line refuses its item (TextNeedsConfirm). A dated line is
 *     refused either way (TextDated).
 */
public record BoardChange(
        @Nullable String requestKey,
        @Nullable List<NewItem> creates,
        @Nullable List<ItemUpdate> updates,
        @Nullable Boolean confirm)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BoardChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String requestKey = members_.optional("requestKey", Shapes.TEXT);
                        final List<NewItem> creates =
                                members_.optional("creates", Shapes.list(NewItem.SHAPE));
                        final List<ItemUpdate> updates =
                                members_.optional("updates", Shapes.list(ItemUpdate.SHAPE));
                        final Boolean confirm = members_.optional("confirm", Shapes.TRUTH);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new BoardChange(requestKey, creates, updates, confirm);
                    });

    /** Refuses a missing member and copies the lists. */
    public BoardChange {
        creates = creates == null ? null : List.copyOf(creates);
        updates = updates == null ? null : List.copyOf(updates);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BoardChange> read(final @Nullable Object document) {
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
        if (this.creates != null) {
            document.put("creates", Shapes.each(this.creates, each1 -> each1.toDocument()));
        }
        if (this.updates != null) {
            document.put("updates", Shapes.each(this.updates, each1 -> each1.toDocument()));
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
                .creates(this.creates)
                .updates(this.updates)
                .confirm(this.confirm);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BoardChange[requestKey, creates, updates, confirm]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param requestKey As {@link BoardChange#requestKey}.
     * @param creates As {@link BoardChange#creates}.
     * @param updates As {@link BoardChange#updates}.
     * @param confirm As {@link BoardChange#confirm}.
     */
    public record Draft(
            @Nullable String requestKey,
            @Nullable List<NewItem.@Nullable Draft> creates,
            @Nullable List<ItemUpdate.@Nullable Draft> updates,
            @Nullable Boolean confirm) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("requestKey", Shapes.TEXT),
                                        members_.optional(
                                                "creates", Shapes.draftList(NewItem.Draft.SHAPE)),
                                        members_.optional(
                                                "updates",
                                                Shapes.draftList(ItemUpdate.Draft.SHAPE)),
                                        members_.optional("confirm", Shapes.TRUTH)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "BoardChange.Draft[requestKey, creates, updates, confirm]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String requestKey;
        private @Nullable List<NewItem> creates;
        private @Nullable List<ItemUpdate> updates;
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
         * Sets creates.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder creates(final @Nullable List<NewItem> value) {
            this.creates = value;
            return this;
        }

        /**
         * Sets updates.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder updates(final @Nullable List<ItemUpdate> value) {
            this.updates = value;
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
        public BoardChange build() {
            return new BoardChange(this.requestKey, this.creates, this.updates, this.confirm);
        }
    }
}
