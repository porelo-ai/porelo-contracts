package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A host's identity: the keys a rented host is given again at each later rental, so that it is the
 * same host to the central forge and to every machine that pinned its host keys. The person's vault
 * keeps one entry per host, encrypted like every entry, under the reserved name
 * host-identity/&lt;host&gt;; 'porelo vault put' and 'porelo vault remove', CredentialReplace,
 * CredentialRemove, SealCredential and ReceiveCredential refuse that name, Credentials never lists
 * it, and 'porelo vault clear' names each of its keys as left at the central forge.
 *
 * <p>Only the person's own socket reaches these methods: a task's socket never does, whatever its
 * list says. A shut vault answers VaultLocked. A value is checked whole when it is kept and its
 * fields again on every read, and a refusal is InvalidParameter naming the field, such as
 * identity.repositories[0].key_id, never any part of a key; a field the shape does not know is
 * named by where it is, such as 'identity.repositories[0]: an unknown field', never by its name.
 *
 * <p>A host's identity, at most 256 KiB written as JSON. Unknown fields are refused, and no text
 * holds a control character but the line breaks of a private key.
 *
 * @param host The host, as its card names it; the same as the call's host.
 * @param organization The organization's read key, registered at the central forge as 'porelo host
 *     read key &lt;fingerprint&gt;'.
 * @param repositories At most 256, each project's repository once.
 * @param ssh_host_keys One to three, one of each type.
 */
public record HostIdentity(
        String host,
        HostIdentityKey organization,
        List<HostIdentityRepository> repositories,
        List<HostIdentitySshKey> ssh_host_keys)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostIdentity> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final HostIdentityKey organization =
                                members_.required("organization", HostIdentityKey.SHAPE);
                        final List<HostIdentityRepository> repositories =
                                members_.required(
                                        "repositories", Shapes.list(HostIdentityRepository.SHAPE));
                        final List<HostIdentitySshKey> ssh_host_keys =
                                members_.required(
                                        "ssh_host_keys", Shapes.list(HostIdentitySshKey.SHAPE));
                        if (!members_.sound()
                                || host == null
                                || organization == null
                                || repositories == null
                                || ssh_host_keys == null) {
                            return null;
                        }
                        return new HostIdentity(host, organization, repositories, ssh_host_keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostIdentity {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(organization, "organization");
        repositories = List.copyOf(repositories);
        ssh_host_keys = List.copyOf(ssh_host_keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostIdentity> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
        document.put("organization", this.organization.toDocument());
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        document.put("ssh_host_keys", Shapes.each(this.ssh_host_keys, each1 -> each1.toDocument()));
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
                .host(this.host)
                .organization(this.organization)
                .repositories(this.repositories)
                .ssh_host_keys(this.ssh_host_keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostIdentity[host, organization, repositories, ssh_host_keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;
        private @Nullable HostIdentityKey organization;
        private @Nullable List<HostIdentityRepository> repositories;
        private @Nullable List<HostIdentitySshKey> ssh_host_keys;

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
         * Sets organization.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder organization(final HostIdentityKey value) {
            this.organization = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<HostIdentityRepository> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets ssh_host_keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ssh_host_keys(final List<HostIdentitySshKey> value) {
            this.ssh_host_keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostIdentity build() {
            return new HostIdentity(
                    Objects.requireNonNull(this.host, "host"),
                    Objects.requireNonNull(this.organization, "organization"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.ssh_host_keys, "ssh_host_keys"));
        }
    }
}
