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
 * What an agent's batch of moves queued, left unchanged and refused, every issue sent once, in the
 * order sent, with the id of the save it queued.
 *
 * @param save The queued save, which getSave reads; absent when nothing was queued.
 * @param items The member items.
 */
public record MovesQueued(@Nullable String save, List<MoveQueued> items) implements WireRecord {

    /** How it is read. */
    public static final Shape<MovesQueued> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String save = members_.optional("save", Shapes.TEXT);
                        final List<MoveQueued> items =
                                members_.required("items", Shapes.list(MoveQueued.SHAPE));
                        if (!members_.sound() || items == null) {
                            return null;
                        }
                        return new MovesQueued(save, items);
                    });

    /** Refuses a missing member and copies the lists. */
    public MovesQueued {
        items = List.copyOf(items);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MovesQueued> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.save != null) {
            document.put("save", this.save);
        }
        document.put("items", Shapes.each(this.items, each1 -> each1.toDocument()));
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
        return new Builder().save(this.save).items(this.items);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MovesQueued[save, items]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String save;
        private @Nullable List<MoveQueued> items;

        private Builder() {}

        /**
         * Sets save.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder save(final @Nullable String value) {
            this.save = value;
            return this;
        }

        /**
         * Sets items.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder items(final List<MoveQueued> value) {
            this.items = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MovesQueued build() {
            return new MovesQueued(this.save, Objects.requireNonNull(this.items, "items"));
        }
    }
}
