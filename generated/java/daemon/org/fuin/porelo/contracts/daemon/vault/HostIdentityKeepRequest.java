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
 * The request of HostIdentityKeep.
 *
 * @param host The host, as its card names it.
 * @param identity A host's identity: the keys a rented host is given again at each later rental, so
 *     that it is the same host to the central forge and to every machine that pinned its host keys.
 *     The person's vault keeps one entry per host, encrypted like every entry, under the reserved
 *     name host-identity/&lt;host&gt;; 'porelo vault put' and 'porelo vault remove',
 *     CredentialReplace, CredentialRemove, SealCredential and ReceiveCredential refuse that name,
 *     Credentials never lists it, and 'porelo vault clear' names each of its keys as left at the
 *     central forge. Only the person's own socket reaches these methods: a task's socket never
 *     does, whatever its list says. A shut vault answers VaultLocked. A value is checked whole when
 *     it is kept and its fields again on every read, and a refusal is InvalidParameter naming the
 *     field, such as identity.repositories[0].key_id, never any part of a key; a field the shape
 *     does not know is named by where it is, such as 'identity.repositories[0]: an unknown field',
 *     never by its name. A host's identity, at most 256 KiB written as JSON. Unknown fields are
 *     refused, and no text holds a control character but the line breaks of a private key.
 * @param replace Replaces whatever is kept for the host.
 */
public record HostIdentityKeepRequest(String host, HostIdentity identity, @Nullable Boolean replace)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentityKeepRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final HostIdentity identity =
                                members_.required("identity", HostIdentity.SHAPE);
                        final Boolean replace = members_.optional("replace", Shapes.TRUTH);
                        if (!members_.sound() || host == null || identity == null) {
                            return null;
                        }
                        return new HostIdentityKeepRequest(host, identity, replace);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentityKeepRequest {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(identity, "identity");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentityKeepRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("identity", this.identity.toDocument());
        if (this.replace != null) {
            document.put("replace", this.replace);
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
        return new Builder().host(this.host).identity(this.identity).replace(this.replace);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentityKeepRequest[host, identity, replace]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable HostIdentity identity;
        private @Nullable Boolean replace;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets identity.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder identity(final HostIdentity value) {
            this.identity = value;
            return this;
        }

        /**
         * Sets replace.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder replace(final @Nullable Boolean value) {
            this.replace = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentityKeepRequest build() {
            return new HostIdentityKeepRequest(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.identity, "identity"),
                    this.replace);
        }
    }
}
