package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of FormatLog.
 *
 * @param source The member source.
 */
public record FormatLogRequest(String source) implements WireRecord {

    /** How it is read. */
    public static final Shape<FormatLogRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String source = members_.required("source", Shapes.TEXT);
                        if (!members_.sound() || source == null) {
                            return null;
                        }
                        return new FormatLogRequest(source);
                    });

    /** Refuses a missing member and copies the lists. */
    public FormatLogRequest {
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FormatLogRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("source", this.source);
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
        return new Builder().source(this.source);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FormatLogRequest[source]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String source;

        private Builder() {}

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FormatLogRequest build() {
            return new FormatLogRequest(Objects.requireNonNull(this.source, "source"));
        }
    }
}
