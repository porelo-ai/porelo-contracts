package org.fuin.porelo.contracts.daemon.taskcertificates;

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
 * The answer of StockLeft.
 *
 * @param left The member left.
 */
public record StockLeftAnswer(List<StockLeftKey> left) implements WireRecord {

    /** How it is read. */
    public static final Shape<StockLeftAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<StockLeftKey> left =
                                members_.required("left", Shapes.list(StockLeftKey.SHAPE));
                        if (!members_.sound() || left == null) {
                            return null;
                        }
                        return new StockLeftAnswer(left);
                    });

    /** Refuses a missing member and copies the lists. */
    public StockLeftAnswer {
        left = List.copyOf(left);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StockLeftAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("left", Shapes.each(this.left, each1 -> each1.toDocument()));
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
        return new Builder().left(this.left);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StockLeftAnswer[left]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<StockLeftKey> left;

        private Builder() {}

        /**
         * Sets left.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder left(final List<StockLeftKey> value) {
            this.left = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StockLeftAnswer build() {
            return new StockLeftAnswer(Objects.requireNonNull(this.left, "left"));
        }
    }
}
