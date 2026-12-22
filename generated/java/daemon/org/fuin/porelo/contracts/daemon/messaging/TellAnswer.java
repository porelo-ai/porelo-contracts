package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Tell.
 *
 * @param message The file written into the task's inbox.
 */
public record TellAnswer(String message) implements WireRecord {

    /** How it is read. */
    public static final Shape<TellAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || message == null) {
                            return null;
                        }
                        return new TellAnswer(message);
                    });

    /** Refuses a missing member and copies the lists. */
    public TellAnswer {
        Objects.requireNonNull(message, "message");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TellAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("message", this.message);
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
        return new Builder().message(this.message);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TellAnswer[message]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String message;

        private Builder() {}

        /**
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TellAnswer build() {
            return new TellAnswer(Objects.requireNonNull(this.message, "message"));
        }
    }
}
