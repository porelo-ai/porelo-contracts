package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of CheckProjectFile.
 *
 * @param text The member text.
 */
public record CheckProjectFileRequest(String text) implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckProjectFileRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound() || text == null) {
                            return null;
                        }
                        return new CheckProjectFileRequest(text);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckProjectFileRequest {
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckProjectFileRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("text", this.text);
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
        return new Builder().text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckProjectFileRequest[text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String text;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckProjectFileRequest build() {
            return new CheckProjectFileRequest(Objects.requireNonNull(this.text, "text"));
        }
    }
}
