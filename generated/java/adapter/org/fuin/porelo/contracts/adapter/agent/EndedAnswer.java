package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Ended.
 *
 * @param ended How an agent's run ended, as the agent reads its own last event.
 */
public record EndedAnswer(@Nullable AgentEnd ended) implements WireRecord {

    /** How it is read. */
    public static final Shape<EndedAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final AgentEnd ended = members_.readable("ended", AgentEnd.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new EndedAnswer(ended);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EndedAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.ended != null) {
            document.put("ended", this.ended.toDocument());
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
        return new Builder().ended(this.ended);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EndedAnswer[ended]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable AgentEnd ended;

        private Builder() {}

        /**
         * Sets ended.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ended(final @Nullable AgentEnd value) {
            this.ended = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EndedAnswer build() {
            return new EndedAnswer(this.ended);
        }
    }
}
