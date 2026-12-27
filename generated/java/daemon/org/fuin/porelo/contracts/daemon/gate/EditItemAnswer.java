package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of EditItem.
 *
 * @param item The whole changed item, with its new digest.
 */
public record EditItemAnswer(HeldItem item) implements WireRecord {

    /** How it is read. */
    public static final Shape<EditItemAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final HeldItem item = members_.required("item", HeldItem.SHAPE);
                        if (!members_.sound() || item == null) {
                            return null;
                        }
                        return new EditItemAnswer(item);
                    });

    /** Refuses a missing member and copies the lists. */
    public EditItemAnswer {
        Objects.requireNonNull(item, "item");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EditItemAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("item", this.item.toDocument());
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
        return new Builder().item(this.item);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EditItemAnswer[item]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable HeldItem item;

        private Builder() {}

        /**
         * Sets item.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder item(final HeldItem value) {
            this.item = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EditItemAnswer build() {
            return new EditItemAnswer(Objects.requireNonNull(this.item, "item"));
        }
    }
}
