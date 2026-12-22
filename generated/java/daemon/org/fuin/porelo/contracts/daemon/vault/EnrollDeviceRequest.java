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
 * The request of EnrollDevice.
 *
 * @param name What to call the device in a list.
 * @param share 32 random bytes, base64. The device generates them and keeps them in its platform's
 *     keystore.
 * @param storage USER_SCOPED, APPLICATION_SCOPED, FIDO2 or TPM2.
 */
public record EnrollDeviceRequest(String name, String share, String storage) implements WireRecord {

    /** How it is read. */
    public static final Shape<EnrollDeviceRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String share = members_.required("share", Shapes.TEXT);
                        final String storage = members_.required("storage", Shapes.TEXT);
                        if (!members_.sound() || name == null || share == null || storage == null) {
                            return null;
                        }
                        return new EnrollDeviceRequest(name, share, storage);
                    });

    /** Refuses a missing member and copies the lists. */
    public EnrollDeviceRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(share, "share");
        Objects.requireNonNull(storage, "storage");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EnrollDeviceRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("share", this.share);
        document.put("storage", this.storage);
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
        return new Builder().name(this.name).share(this.share).storage(this.storage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EnrollDeviceRequest[name, share, storage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String share;
        private @Nullable String storage;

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
         * Sets storage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storage(final String value) {
            this.storage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EnrollDeviceRequest build() {
            return new EnrollDeviceRequest(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.share, "share"),
                    Objects.requireNonNull(this.storage, "storage"));
        }
    }
}
