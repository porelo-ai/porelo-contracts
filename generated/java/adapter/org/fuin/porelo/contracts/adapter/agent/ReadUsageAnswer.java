package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ReadUsage.
 *
 * @param usage One answer's usage as the agent's provider reported it, read by the adapter from
 *     what porelo's proxy saw. format: an opaque label of the answer's format, a name, which porelo
 *     writes as is. modelAsked: the model the request named; modelAnswered: the one the answer
 *     named. The counts are left out when the answer does not carry them or the reader cannot trust
 *     them. reported: the kinds of count this answer's format carries, each one of "input",
 *     "cacheRead", "cacheWrite", "output", "reasoning". tools: each tool name called, with its call
 *     count. reportedCost: a cost the answer reports, by its name, as decimal text. finishReason:
 *     the answer's own. complete: the format's own end mark was seen. error: the answer holds an
 *     error event or object. limitReached: true when the answer says the agent's usage limit for
 *     this credential is reached, told by the answer's status, its declared headers and its error
 *     object, never by generated text; absent when it says nothing of a limit, never false (Porelo
 *     clears a limit on a positive answer). limitResets: when the limit resets, ISO-8601 in UTC
 *     ending in Z, only with limitReached; absent when the provider names no time, as for a spent
 *     paid balance.
 */
public record ReadUsageAnswer(@Nullable Usage usage) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadUsageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Usage usage = members_.optional("usage", Usage.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ReadUsageAnswer(usage);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadUsageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.usage != null) {
            document.put("usage", this.usage.toDocument());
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
        return new Builder().usage(this.usage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadUsageAnswer[usage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Usage usage;

        private Builder() {}

        /**
         * Sets usage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder usage(final @Nullable Usage value) {
            this.usage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReadUsageAnswer build() {
            return new ReadUsageAnswer(this.usage);
        }
    }
}
