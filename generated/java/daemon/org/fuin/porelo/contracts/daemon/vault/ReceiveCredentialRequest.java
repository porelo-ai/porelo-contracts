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
 * The request of ReceiveCredential.
 *
 * @param sealed As SealCredential answered it.
 * @param name The name to store it under, as SealCredential answered it; another name does not
 *     open.
 * @param kind The kind, as SealCredential answered it; another kind does not open.
 * @param replace Whether an entry of that name already here is replaced.
 */
public record ReceiveCredentialRequest(String sealed, String name, String kind, boolean replace)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReceiveCredentialRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String sealed = members_.required("sealed", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final Boolean replace = members_.required("replace", Shapes.TRUTH);
                        if (!members_.sound()
                                || sealed == null
                                || name == null
                                || kind == null
                                || replace == null) {
                            return null;
                        }
                        return new ReceiveCredentialRequest(sealed, name, kind, replace);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReceiveCredentialRequest {
        Objects.requireNonNull(sealed, "sealed");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReceiveCredentialRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("sealed", this.sealed);
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("replace", this.replace);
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
                .sealed(this.sealed)
                .name(this.name)
                .kind(this.kind)
                .replace(this.replace);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReceiveCredentialRequest[sealed, name, kind, replace]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String sealed;
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable Boolean replace;

        private Builder() {}

        /**
         * Sets sealed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sealed(final String value) {
            this.sealed = value;
            return this;
        }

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
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets replace.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder replace(final boolean value) {
            this.replace = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReceiveCredentialRequest build() {
            return new ReceiveCredentialRequest(
                    Objects.requireNonNull(this.sealed, "sealed"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.replace, "replace"));
        }
    }
}
