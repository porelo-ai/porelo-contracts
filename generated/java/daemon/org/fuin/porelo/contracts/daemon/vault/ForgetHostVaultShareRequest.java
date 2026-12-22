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
 * The request of ForgetHostVaultShare.
 *
 * @param vault The member vault.
 */
public record ForgetHostVaultShareRequest(String vault) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgetHostVaultShareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.required("vault", Shapes.TEXT);
                        if (!members_.sound() || vault == null) {
                            return null;
                        }
                        return new ForgetHostVaultShareRequest(vault);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgetHostVaultShareRequest {
        Objects.requireNonNull(vault, "vault");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgetHostVaultShareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("vault", this.vault);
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
        return new Builder().vault(this.vault);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgetHostVaultShareRequest[vault]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;

        private Builder() {}

        /**
         * Sets vault.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder vault(final String value) {
            this.vault = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgetHostVaultShareRequest build() {
            return new ForgetHostVaultShareRequest(Objects.requireNonNull(this.vault, "vault"));
        }
    }
}
