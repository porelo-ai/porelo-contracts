package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The tokens a sub-agent spent, each from 0 up and left out where the stream says not: never zero
 * for an unknown count.
 *
 * @param input Input tokens.
 * @param cacheRead Tokens read from the cache.
 * @param cacheWrite Tokens written to the cache.
 * @param output Output tokens, its reasoning among them.
 * @param reasoning The part of the output that is reasoning.
 */
public record TokenCounts(
        @Nullable Long input,
        @Nullable Long cacheRead,
        @Nullable Long cacheWrite,
        @Nullable Long output,
        @Nullable Long reasoning)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TokenCounts> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long input = members_.optional("input", Shapes.WHOLE);
                        final Long cacheRead = members_.optional("cacheRead", Shapes.WHOLE);
                        final Long cacheWrite = members_.optional("cacheWrite", Shapes.WHOLE);
                        final Long output = members_.optional("output", Shapes.WHOLE);
                        final Long reasoning = members_.optional("reasoning", Shapes.WHOLE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new TokenCounts(input, cacheRead, cacheWrite, output, reasoning);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TokenCounts> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.input != null) {
            document.put("input", this.input);
        }
        if (this.cacheRead != null) {
            document.put("cacheRead", this.cacheRead);
        }
        if (this.cacheWrite != null) {
            document.put("cacheWrite", this.cacheWrite);
        }
        if (this.output != null) {
            document.put("output", this.output);
        }
        if (this.reasoning != null) {
            document.put("reasoning", this.reasoning);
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
                .input(this.input)
                .cacheRead(this.cacheRead)
                .cacheWrite(this.cacheWrite)
                .output(this.output)
                .reasoning(this.reasoning);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TokenCounts[input, cacheRead, cacheWrite, output, reasoning]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long input;
        private @Nullable Long cacheRead;
        private @Nullable Long cacheWrite;
        private @Nullable Long output;
        private @Nullable Long reasoning;

        private Builder() {}

        /**
         * Sets input.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder input(final @Nullable Long value) {
            this.input = value;
            return this;
        }

        /**
         * Sets cacheRead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cacheRead(final @Nullable Long value) {
            this.cacheRead = value;
            return this;
        }

        /**
         * Sets cacheWrite.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cacheWrite(final @Nullable Long value) {
            this.cacheWrite = value;
            return this;
        }

        /**
         * Sets output.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder output(final @Nullable Long value) {
            this.output = value;
            return this;
        }

        /**
         * Sets reasoning.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasoning(final @Nullable Long value) {
            this.reasoning = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TokenCounts build() {
            return new TokenCounts(
                    this.input, this.cacheRead, this.cacheWrite, this.output, this.reasoning);
        }
    }
}
