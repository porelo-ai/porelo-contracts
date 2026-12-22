package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of ShownContent.
 *
 * @param data The member data.
 * @param more The member more.
 */
public record ShownContentAnswer(String data, boolean more) implements WireRecord {

    /** How it is read. */
    public static final Shape<ShownContentAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String data = members_.required("data", Shapes.TEXT);
                        final Boolean more = members_.required("more", Shapes.TRUTH);
                        if (!members_.sound() || data == null || more == null) {
                            return null;
                        }
                        return new ShownContentAnswer(data, more);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShownContentAnswer {
        Objects.requireNonNull(data, "data");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShownContentAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("data", this.data);
        document.put("more", this.more);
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
        return new Builder().data(this.data).more(this.more);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShownContentAnswer[data, more]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String data;
        private @Nullable Boolean more;

        private Builder() {}

        /**
         * Sets data.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder data(final String value) {
            this.data = value;
            return this;
        }

        /**
         * Sets more.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder more(final boolean value) {
            this.more = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShownContentAnswer build() {
            return new ShownContentAnswer(
                    Objects.requireNonNull(this.data, "data"),
                    Objects.requireNonNull(this.more, "more"));
        }
    }
}
