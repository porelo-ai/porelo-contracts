package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The forge's own answer to a call that was refused, word for word: its message and further words
 * joined by a semicolon and a blank, with any token removed and control characters escaped, at most
 * 4096 bytes in UTF-8.
 *
 * @param status The HTTP status the forge answered with; 0 when it answered none.
 * @param text The forge's words; empty when it gave none.
 * @param requestId The id the forge gave the request, for its support; absent when it gave none.
 */
public record HeldAnswer(long status, String text, @Nullable String requestId)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long status = members_.required("status", Shapes.WHOLE);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String requestId = members_.optional("requestId", Shapes.TEXT);
                        if (!members_.sound() || status == null || text == null) {
                            return null;
                        }
                        return new HeldAnswer(status, text, requestId);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldAnswer {
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("status", this.status);
        document.put("text", this.text);
        if (this.requestId != null) {
            document.put("requestId", this.requestId);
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
        return new Builder().status(this.status).text(this.text).requestId(this.requestId);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldAnswer[status, text, requestId]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long status;
        private @Nullable String text;
        private @Nullable String requestId;

        private Builder() {}

        /**
         * Sets status.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder status(final long value) {
            this.status = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Sets requestId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder requestId(final @Nullable String value) {
            this.requestId = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldAnswer build() {
            return new HeldAnswer(
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.text, "text"),
                    this.requestId);
        }
    }
}
