package org.fuin.porelo.contracts.daemon.vault;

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
 * The answer of Keyslots.
 *
 * @param slots The member slots.
 */
public record KeyslotsAnswer(List<Keyslot> slots) implements WireRecord {

    /** How it is read. */
    public static final Shape<KeyslotsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Keyslot> slots =
                                members_.required("slots", Shapes.list(Keyslot.SHAPE));
                        if (!members_.sound() || slots == null) {
                            return null;
                        }
                        return new KeyslotsAnswer(slots);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeyslotsAnswer {
        slots = List.copyOf(slots);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeyslotsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("slots", Shapes.each(this.slots, each1 -> each1.toDocument()));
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
        return new Builder().slots(this.slots);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeyslotsAnswer[slots]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Keyslot> slots;

        private Builder() {}

        /**
         * Sets slots.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder slots(final List<Keyslot> value) {
            this.slots = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeyslotsAnswer build() {
            return new KeyslotsAnswer(Objects.requireNonNull(this.slots, "slots"));
        }
    }
}
