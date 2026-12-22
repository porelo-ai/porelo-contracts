package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Reported token totals. tokens is null only where no request of the set reported the kind; missing
 * counts only the requests whose format reports the kind and whose reply left it out (a cut stream,
 * a failed request), never one whose format does not report it. A line of a format Porelo does not
 * know counts every kind it left out as missing.
 *
 * @param tokens The member tokens.
 * @param missing The member missing.
 */
public record UsageCount(@Nullable Long tokens, long missing) implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageCount> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long tokens = members_.nullable("tokens", Shapes.WHOLE);
                        final Long missing = members_.required("missing", Shapes.WHOLE);
                        if (!members_.sound() || missing == null) {
                            return null;
                        }
                        return new UsageCount(tokens, missing);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageCount> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("tokens", this.tokens);
        document.put("missing", this.missing);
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
        return new Builder().tokens(this.tokens).missing(this.missing);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageCount[tokens, missing]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long tokens;
        private @Nullable Long missing;

        private Builder() {}

        /**
         * Sets tokens.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tokens(final @Nullable Long value) {
            this.tokens = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder missing(final long value) {
            this.missing = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageCount build() {
            return new UsageCount(this.tokens, Objects.requireNonNull(this.missing, "missing"));
        }
    }
}
