package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Need;
import org.jspecify.annotations.Nullable;

/**
 * The request of CredentialCheck.
 *
 * @param need What something needs a credential for. Exactly one of instance and address is given.
 */
public record CredentialCheckRequest(Need need) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialCheckRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Need need = members_.required("need", Need.SHAPE);
                        if (!members_.sound() || need == null) {
                            return null;
                        }
                        return new CredentialCheckRequest(need);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialCheckRequest {
        Objects.requireNonNull(need, "need");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialCheckRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("need", this.need.toDocument());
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
        return new Builder().need(this.need);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialCheckRequest[need]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Need need;

        private Builder() {}

        /**
         * Sets need.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder need(final Need value) {
            this.need = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialCheckRequest build() {
            return new CredentialCheckRequest(Objects.requireNonNull(this.need, "need"));
        }
    }
}
