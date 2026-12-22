package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of CredentialReplace.
 *
 * @param name The entry, as Credentials names it.
 * @param value The new secret. A private key is kept as 'porelo vault put' keeps it, and read back
 *     first.
 */
public record CredentialReplaceRequest(String name, String value) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialReplaceRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String value = members_.required("value", Shapes.TEXT);
                        if (!members_.sound() || name == null || value == null) {
                            return null;
                        }
                        return new CredentialReplaceRequest(name, value);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialReplaceRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(value, "value");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialReplaceRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("value", this.value);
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
        return new Builder().name(this.name).value(this.value);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialReplaceRequest[name, value]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String value;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialReplaceRequest build() {
            return new CredentialReplaceRequest(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.value, "value"));
        }
    }
}
