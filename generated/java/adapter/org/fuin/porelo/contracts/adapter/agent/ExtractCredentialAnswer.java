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
 * The answer of ExtractCredential.
 *
 * @param found The member found.
 * @param type The member type.
 * @param secret The member secret.
 * @param attributes The member attributes.
 * @param provider The member provider.
 */
public record ExtractCredentialAnswer(
        boolean found,
        @Nullable String type,
        @Nullable String secret,
        @Nullable Map<String, String> attributes,
        @Nullable String provider)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ExtractCredentialAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean found = members_.required("found", Shapes.TRUTH);
                        final String type = members_.optional("type", Shapes.TEXT);
                        final String secret = members_.optional("secret", Shapes.TEXT);
                        final Map<String, String> attributes =
                                members_.optional("attributes", Shapes.map(Shapes.TEXT));
                        final String provider = members_.optional("provider", Shapes.TEXT);
                        if (!members_.sound() || found == null) {
                            return null;
                        }
                        return new ExtractCredentialAnswer(
                                found, type, secret, attributes, provider);
                    });

    /** Refuses a missing member and copies the lists. */
    public ExtractCredentialAnswer {
        attributes = attributes == null ? null : Shapes.copy(attributes);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ExtractCredentialAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("found", this.found);
        if (this.type != null) {
            document.put("type", this.type);
        }
        if (this.secret != null) {
            document.put("secret", this.secret);
        }
        if (this.attributes != null) {
            document.put("attributes", this.attributes);
        }
        if (this.provider != null) {
            document.put("provider", this.provider);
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
        return new Builder()
                .found(this.found)
                .type(this.type)
                .secret(this.secret)
                .attributes(this.attributes)
                .provider(this.provider);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ExtractCredentialAnswer[found, type, secret, attributes, provider]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean found;
        private @Nullable String type;
        private @Nullable String secret;
        private @Nullable Map<String, String> attributes;
        private @Nullable String provider;

        private Builder() {}

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final boolean value) {
            this.found = value;
            return this;
        }

        /**
         * Sets type.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder type(final @Nullable String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets secret.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder secret(final @Nullable String value) {
            this.secret = value;
            return this;
        }

        /**
         * Sets attributes.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder attributes(final @Nullable Map<String, String> value) {
            this.attributes = value;
            return this;
        }

        /**
         * Sets provider.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder provider(final @Nullable String value) {
            this.provider = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ExtractCredentialAnswer build() {
            return new ExtractCredentialAnswer(
                    Objects.requireNonNull(this.found, "found"),
                    this.type,
                    this.secret,
                    this.attributes,
                    this.provider);
        }
    }
}
