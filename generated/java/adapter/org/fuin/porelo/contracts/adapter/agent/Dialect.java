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
 * How the agent addresses one further wire format it speaks.
 *
 * @param baseUrlEnvironment Variable naming the endpoint URL, not blank and named for no other
 *     dialect.
 * @param addsPath Whether the agent adds the dialect's path to its base URL itself.
 */
public record Dialect(String baseUrlEnvironment, @Nullable Boolean addsPath) implements WireRecord {

    /** How it is read. */
    public static final Shape<Dialect> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String baseUrlEnvironment =
                                members_.required("baseUrlEnvironment", Shapes.TEXT);
                        final Boolean addsPath = members_.optional("addsPath", Shapes.TRUTH);
                        if (!members_.sound() || baseUrlEnvironment == null) {
                            return null;
                        }
                        return new Dialect(baseUrlEnvironment, addsPath);
                    });

    /** Refuses a missing member and copies the lists. */
    public Dialect {
        Objects.requireNonNull(baseUrlEnvironment, "baseUrlEnvironment");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Dialect> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("baseUrlEnvironment", this.baseUrlEnvironment);
        if (this.addsPath != null) {
            document.put("addsPath", this.addsPath);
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
        return new Builder().baseUrlEnvironment(this.baseUrlEnvironment).addsPath(this.addsPath);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Dialect[baseUrlEnvironment, addsPath]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String baseUrlEnvironment;
        private @Nullable Boolean addsPath;

        private Builder() {}

        /**
         * Sets baseUrlEnvironment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder baseUrlEnvironment(final String value) {
            this.baseUrlEnvironment = value;
            return this;
        }

        /**
         * Sets addsPath.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder addsPath(final @Nullable Boolean value) {
            this.addsPath = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Dialect build() {
            return new Dialect(
                    Objects.requireNonNull(this.baseUrlEnvironment, "baseUrlEnvironment"),
                    this.addsPath);
        }
    }
}
