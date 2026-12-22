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
 * The request of Ended.
 *
 * @param line The member line.
 */
public record EndedRequest(String line) implements WireRecord {

    /** How it is read. */
    public static final Shape<EndedRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String line = members_.required("line", Shapes.TEXT);
                        if (!members_.sound() || line == null) {
                            return null;
                        }
                        return new EndedRequest(line);
                    });

    /** Refuses a missing member and copies the lists. */
    public EndedRequest {
        Objects.requireNonNull(line, "line");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EndedRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("line", this.line);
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
        return "EndedRequest[line]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String line;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final String value) {
            this.line = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EndedRequest build() {
            return new EndedRequest(Objects.requireNonNull(this.line, "line"));
        }
    }
}
