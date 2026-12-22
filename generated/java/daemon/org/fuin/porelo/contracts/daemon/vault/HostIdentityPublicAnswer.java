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
 * The answer of HostIdentityPublic.
 *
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
 */
public record HostIdentityPublicAnswer(HostIdentity identity) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentityPublicAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final HostIdentity identity =
                                members_.required("identity", HostIdentity.SHAPE);
                        if (!members_.sound() || identity == null) {
                            return null;
                        }
                        return new HostIdentityPublicAnswer(identity);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentityPublicAnswer {
        Objects.requireNonNull(identity, "identity");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentityPublicAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("identity", this.identity.toDocument());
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
        return new Builder().identity(this.identity);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentityPublicAnswer[identity]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable HostIdentity identity;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentityPublicAnswer build() {
            return new HostIdentityPublicAnswer(Objects.requireNonNull(this.identity, "identity"));
        }
    }
}
