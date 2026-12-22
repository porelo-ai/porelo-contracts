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
 * The answer of KeyStock.
 *
 * @param wanted The member wanted.
 * @param left The member left.
 * @param certifiers The member certifiers.
 */
public record KeyStockAnswer(List<StockKey> wanted, long left, List<String> certifiers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<KeyStockAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<StockKey> wanted =
                                members_.required("wanted", Shapes.list(StockKey.SHAPE));
                        final Long left = members_.required("left", Shapes.WHOLE);
                        final List<String> certifiers =
                                members_.required("certifiers", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || wanted == null
                                || left == null
                                || certifiers == null) {
                            return null;
                        }
                        return new KeyStockAnswer(wanted, left, certifiers);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeyStockAnswer {
        wanted = List.copyOf(wanted);
        certifiers = List.copyOf(certifiers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeyStockAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("wanted", Shapes.each(this.wanted, each1 -> each1.toDocument()));
        document.put("left", this.left);
        document.put("certifiers", this.certifiers);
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
        return new Builder().wanted(this.wanted).left(this.left).certifiers(this.certifiers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeyStockAnswer[wanted, left, certifiers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<StockKey> wanted;
        private @Nullable Long left;
        private @Nullable List<String> certifiers;

        private Builder() {}

        /**
         * Sets wanted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wanted(final List<StockKey> value) {
            this.wanted = value;
            return this;
        }

        /**
         * Sets left.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder left(final long value) {
            this.left = value;
            return this;
        }

        /**
         * Sets certifiers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certifiers(final List<String> value) {
            this.certifiers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeyStockAnswer build() {
            return new KeyStockAnswer(
                    Objects.requireNonNull(this.wanted, "wanted"),
                    Objects.requireNonNull(this.left, "left"),
                    Objects.requireNonNull(this.certifiers, "certifiers"));
        }
    }
}
