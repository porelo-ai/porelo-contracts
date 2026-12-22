package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Show.
 *
 * @param number The member number.
 */
public record ShowAnswer(long number) implements WireRecord {

    /** How it is read. */
    public static final Shape<ShowAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long number = members_.required("number", Shapes.WHOLE);
                        if (!members_.sound() || number == null) {
                            return null;
                        }
                        return new ShowAnswer(number);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShowAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("number", this.number);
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
        return new Builder().number(this.number);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShowAnswer[number]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long number;

        private Builder() {}

        /**
         * Sets number.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder number(final long value) {
            this.number = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShowAnswer build() {
            return new ShowAnswer(Objects.requireNonNull(this.number, "number"));
        }
    }
}
