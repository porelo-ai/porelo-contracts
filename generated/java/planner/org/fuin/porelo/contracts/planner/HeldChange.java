package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One field of one item a held save would change: the value it would write, and the value the
 * tracker held at the planner's last read of the board. `now` and `nowAt` are both absent when the
 * item was never read or the store tells no time of its read, and for a value the board does not
 * hold, such as an item's text; `nowUnset` and `nowAt` tell a value read and empty.
 *
 * @param target The issue or story the field belongs to, by its id.
 * @param field The field by the name its item carries it under on the board (state, worker,
 *     priority, size, title, labels, blockedBy, issues, and plan, an issue's field Plan, which a
 *     save clears with no saved value), or for a value the board does not hold by its own name
 *     (reason, estimateMinutes, rank, a text part such as whatMustBeTrue, and attachment). An
 *     attachment is told by its file's name, one change for each file: in saved for a file the save
 *     adds, and in now, with no saved value, for a file it removes; where no board was read, a
 *     removal has neither. An issue's or a story's own section is told as `section:` and its
 *     heading. A rename also gives `heading:` and its original heading, with the new heading in
 *     saved. A loose paragraph gives `paragraph:` and its exact original text, with its replacement
 *     in saved or no saved value for a removal.
 * @param now The value at the planner's last read; a list joined by a comma and a blank. Absent
 *     when not known or read empty.
 * @param nowUnset True when the value was read and empty; absent otherwise.
 * @param nowAt When the board holding `now` was read, in UTC; present exactly when `now` or
 *     `nowUnset` is.
 * @param saved The value the save would write; a list joined by a comma and a blank. Absent when
 *     the save removes or empties the value.
 * @param movesBack True for an issue's state change when the issue changed since the save was
 *     judged and its state at the planner's last read, `now`, stands later in the workflow's order
 *     than `saved`, so that sending the save again would set the issue back; absent otherwise, and
 *     for every other field.
 */
public record HeldChange(
        String target,
        String field,
        @Nullable String now,
        @Nullable Boolean nowUnset,
        @Nullable String nowAt,
        @Nullable String saved,
        @Nullable Boolean movesBack)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldChange> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String target = members_.required("target", Shapes.TEXT);
                        final String field = members_.required("field", Shapes.TEXT);
                        final String now = members_.optional("now", Shapes.TEXT);
                        final Boolean nowUnset = members_.optional("nowUnset", Shapes.TRUTH);
                        final String nowAt = members_.optional("nowAt", Shapes.TEXT);
                        final String saved = members_.optional("saved", Shapes.TEXT);
                        final Boolean movesBack = members_.optional("movesBack", Shapes.TRUTH);
                        if (!members_.sound() || target == null || field == null) {
                            return null;
                        }
                        return new HeldChange(
                                target, field, now, nowUnset, nowAt, saved, movesBack);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldChange {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(field, "field");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldChange> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("target", this.target);
        document.put("field", this.field);
        if (this.now != null) {
            document.put("now", this.now);
        }
        if (this.nowUnset != null) {
            document.put("nowUnset", this.nowUnset);
        }
        if (this.nowAt != null) {
            document.put("nowAt", this.nowAt);
        }
        if (this.saved != null) {
            document.put("saved", this.saved);
        }
        if (this.movesBack != null) {
            document.put("movesBack", this.movesBack);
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
                .target(this.target)
                .field(this.field)
                .now(this.now)
                .nowUnset(this.nowUnset)
                .nowAt(this.nowAt)
                .saved(this.saved)
                .movesBack(this.movesBack);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldChange[target, field, now, nowUnset, nowAt, saved, movesBack]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String target;
        private @Nullable String field;
        private @Nullable String now;
        private @Nullable Boolean nowUnset;
        private @Nullable String nowAt;
        private @Nullable String saved;
        private @Nullable Boolean movesBack;

        private Builder() {}

        /**
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets field.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder field(final String value) {
            this.field = value;
            return this;
        }

        /**
         * Sets now.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder now(final @Nullable String value) {
            this.now = value;
            return this;
        }

        /**
         * Sets nowUnset.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder nowUnset(final @Nullable Boolean value) {
            this.nowUnset = value;
            return this;
        }

        /**
         * Sets nowAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder nowAt(final @Nullable String value) {
            this.nowAt = value;
            return this;
        }

        /**
         * Sets saved.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder saved(final @Nullable String value) {
            this.saved = value;
            return this;
        }

        /**
         * Sets movesBack.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder movesBack(final @Nullable Boolean value) {
            this.movesBack = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldChange build() {
            return new HeldChange(
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.field, "field"),
                    this.now,
                    this.nowUnset,
                    this.nowAt,
                    this.saved,
                    this.movesBack);
        }
    }
}
