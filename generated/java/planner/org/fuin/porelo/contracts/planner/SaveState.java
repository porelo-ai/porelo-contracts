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
 * Where a queued save stands: QUEUED while it waits whole, SAVING while it is being written or a
 * part of it is written and the rest waits, SAVED once written whole with the revision it left, and
 * a note when the planner itself ended it, HELD once it was refused or held, with the reason.
 *
 * @param id A save's group of commands, drawn by the planner when the window's save is taken;
 *     opaque to the window, which compares it only for equality and sends it back to resend or drop
 *     the group.
 * @param state The member state.
 * @param ending How the save ended or why it waits: SAVED or NEEDLESS with the state SAVED;
 *     REFUSED, UNKNOWN or HELD with the state HELD; NOT_SENT while it waits for the tracker. After
 *     REFUSED nothing of what was refused was written, and of an agent's save no person is asked:
 *     its caller reads the board, corrects the save and sends what is missing anew with a new
 *     `requestKey`, since the old key answers as the first call did. UNKNOWN may have been written
 *     and the planner looks it up, so it is read again later; HELD waits for a person. Its caller
 *     sends neither again. Absent while it waits for its turn or is written, and for a save stopped
 *     on its call of which a write stands, as `items` then names, or may stand.
 * @param revision The revision the save left; present exactly when SAVED.
 * @param reason Why the save was refused or is held, in one plain sentence of the planner's fixed
 *     words; present exactly when HELD.
 * @param note Words for the person on how the planner itself ended the save after the tracker did
 *     not tell whether its write stood, or once nothing of it was left to write: found written on
 *     the tracker, sent again on its own and written, or needless, since the board shows it already
 *     or a later change replaced it. Also present when SAVED and the tracker refused to write the
 *     state of a story whose issues the save moved or made: the save stands, and the planner writes
 *     that state again with the next save that moves, makes or adds an issue of the story. Present
 *     only when SAVED and in one of these cases; absent otherwise.
 * @param items The items the save writes, each once, in the order of its commands, a story whose
 *     priority it raised included; of a save stopped part way on its call, those of which a write
 *     stands; of one that ended REFUSED and left the queue, the same where a part stands, and every
 *     item it would have written where none does.
 */
public record SaveState(
        String id,
        String state,
        @Nullable String ending,
        @Nullable String revision,
        @Nullable String reason,
        @Nullable String note,
        List<String> items)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SaveState> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String ending = members_.optional("ending", Shapes.TEXT);
                        final String revision = members_.optional("revision", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final String note = members_.optional("note", Shapes.TEXT);
                        final List<String> items =
                                members_.required("items", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || id == null || state == null || items == null) {
                            return null;
                        }
                        return new SaveState(id, state, ending, revision, reason, note, items);
                    });

    /** Refuses a missing member and copies the lists. */
    public SaveState {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(state, "state");
        items = List.copyOf(items);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SaveState> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("state", this.state);
        if (this.ending != null) {
            document.put("ending", this.ending);
        }
        if (this.revision != null) {
            document.put("revision", this.revision);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.note != null) {
            document.put("note", this.note);
        }
        document.put("items", this.items);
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
                .id(this.id)
                .state(this.state)
                .ending(this.ending)
                .revision(this.revision)
                .reason(this.reason)
                .note(this.note)
                .items(this.items);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SaveState[id, state, ending, revision, reason, note, items]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** QUEUED. */
        public static final String QUEUED = "QUEUED";

        /** SAVING. */
        public static final String SAVING = "SAVING";

        /** SAVED. */
        public static final String SAVED = "SAVED";

        /** HELD. */
        public static final String HELD = "HELD";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String state;
        private @Nullable String ending;
        private @Nullable String revision;
        private @Nullable String reason;
        private @Nullable String note;
        private @Nullable List<String> items;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets ending.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ending(final @Nullable String value) {
            this.ending = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revision(final @Nullable String value) {
            this.revision = value;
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
         * Sets note.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder note(final @Nullable String value) {
            this.note = value;
            return this;
        }

        /**
         * Sets items.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder items(final List<String> value) {
            this.items = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SaveState build() {
            return new SaveState(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.state, "state"),
                    this.ending,
                    this.revision,
                    this.reason,
                    this.note,
                    Objects.requireNonNull(this.items, "items"));
        }
    }
}
