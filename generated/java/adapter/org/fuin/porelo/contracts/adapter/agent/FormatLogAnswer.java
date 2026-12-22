package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of FormatLog.
 *
 * @param line The member line.
 */
public record FormatLogAnswer(@Nullable String line) implements WireRecord {

    /** How it is read. */
    public static final Shape<FormatLogAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String line = members_.optional("line", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new FormatLogAnswer(line);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FormatLogAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.line != null) {
            document.put("line", this.line);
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
        return new Builder().line(this.line);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FormatLogAnswer[line]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String line;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder line(final @Nullable String value) {
            this.line = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FormatLogAnswer build() {
            return new FormatLogAnswer(this.line);
        }
    }
}
