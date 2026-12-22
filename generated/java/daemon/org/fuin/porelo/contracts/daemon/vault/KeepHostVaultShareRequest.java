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
 * The request of KeepHostVaultShare.
 *
 * @param vault The member vault.
 * @param share The member share.
 */
public record KeepHostVaultShareRequest(String vault, String share) implements WireRecord {

    /** How it is read. */
    public static final Shape<KeepHostVaultShareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.required("vault", Shapes.TEXT);
                        final String share = members_.required("share", Shapes.TEXT);
                        if (!members_.sound() || vault == null || share == null) {
                            return null;
                        }
                        return new KeepHostVaultShareRequest(vault, share);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeepHostVaultShareRequest {
        Objects.requireNonNull(vault, "vault");
        Objects.requireNonNull(share, "share");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeepHostVaultShareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("vault", this.vault);
        document.put("share", this.share);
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
        return new Builder().vault(this.vault).share(this.share);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeepHostVaultShareRequest[vault, share]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;
        private @Nullable String share;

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
         * Sets share.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder share(final String value) {
            this.share = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeepHostVaultShareRequest build() {
            return new KeepHostVaultShareRequest(
                    Objects.requireNonNull(this.vault, "vault"),
                    Objects.requireNonNull(this.share, "share"));
        }
    }
}
