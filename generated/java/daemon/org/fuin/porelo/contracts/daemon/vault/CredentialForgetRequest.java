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
 * The request of CredentialForget.
 *
 * @param id The record's id, as CredentialRecord gives it.
 */
public record CredentialForgetRequest(String id) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialForgetRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || id == null) {
                            return null;
                        }
                        return new CredentialForgetRequest(id);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialForgetRequest {
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialForgetRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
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
        return new Builder().id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialForgetRequest[id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialForgetRequest build() {
            return new CredentialForgetRequest(Objects.requireNonNull(this.id, "id"));
        }
    }
}
