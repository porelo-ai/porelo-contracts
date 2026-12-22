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
 * One ssh key this account has, described without its value.
 *
 * @param path Where it is. This is what a FILE credential names.
 * @param type The algorithm, or "" when a passphrase hides it - an encrypted key says nothing about
 *     itself.
 * @param fingerprint SHA256:... of the public half, or "" when it cannot be worked out.
 * @param comment What the public half calls it, usually an address. Often the only thing that tells
 *     two keys apart to the person who made them.
 * @param encrypted Whether a passphrase protects it.
 * @param privateHalf Whether the PRIVATE half is there. False means only a .pub was found - which
 *     is not a credential, and is the mistake anybody makes once.
 * @param usable Whether this machine can sign with it as it stands.
 * @param found DIRECTORY, CONFIGURED (IdentityFile in ~/.ssh/config), or AGENT (public identity
 *     from ssh-agent).
 * @param obstacle Why it cannot be used as it stands, with what to do about it, or "".
 * @param publicKey Public half for an AGENT key, empty for files. No private value crosses this
 *     socket.
 */
public record SshKey(
        String path,
        String type,
        String fingerprint,
        String comment,
        boolean encrypted,
        boolean privateHalf,
        boolean usable,
        String found,
        String obstacle,
        @Nullable String publicKey)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SshKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String type = members_.required("type", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String comment = members_.required("comment", Shapes.TEXT);
                        final Boolean encrypted = members_.required("encrypted", Shapes.TRUTH);
                        final Boolean privateHalf = members_.required("privateHalf", Shapes.TRUTH);
                        final Boolean usable = members_.required("usable", Shapes.TRUTH);
                        final String found = members_.required("found", Shapes.TEXT);
                        final String obstacle = members_.required("obstacle", Shapes.TEXT);
                        final String publicKey = members_.optional("publicKey", Shapes.TEXT);
                        if (!members_.sound()
                                || path == null
                                || type == null
                                || fingerprint == null
                                || comment == null
                                || encrypted == null
                                || privateHalf == null
                                || usable == null
                                || found == null
                                || obstacle == null) {
                            return null;
                        }
                        return new SshKey(
                                path,
                                type,
                                fingerprint,
                                comment,
                                encrypted,
                                privateHalf,
                                usable,
                                found,
                                obstacle,
                                publicKey);
                    });

    /** Refuses a missing member and copies the lists. */
    public SshKey {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(comment, "comment");
        Objects.requireNonNull(found, "found");
        Objects.requireNonNull(obstacle, "obstacle");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SshKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("type", this.type);
        document.put("fingerprint", this.fingerprint);
        document.put("comment", this.comment);
        document.put("encrypted", this.encrypted);
        document.put("privateHalf", this.privateHalf);
        document.put("usable", this.usable);
        document.put("found", this.found);
        document.put("obstacle", this.obstacle);
        if (this.publicKey != null) {
            document.put("publicKey", this.publicKey);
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
        return new Builder()
                .path(this.path)
                .type(this.type)
                .fingerprint(this.fingerprint)
                .comment(this.comment)
                .encrypted(this.encrypted)
                .privateHalf(this.privateHalf)
                .usable(this.usable)
                .found(this.found)
                .obstacle(this.obstacle)
                .publicKey(this.publicKey);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SshKey[path, type, fingerprint, comment, encrypted, privateHalf, usable, found,"
                   + " obstacle, publicKey]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String type;
        private @Nullable String fingerprint;
        private @Nullable String comment;
        private @Nullable Boolean encrypted;
        private @Nullable Boolean privateHalf;
        private @Nullable Boolean usable;
        private @Nullable String found;
        private @Nullable String obstacle;
        private @Nullable String publicKey;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final String value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets encrypted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder encrypted(final boolean value) {
            this.encrypted = value;
            return this;
        }

        /**
         * Sets privateHalf.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder privateHalf(final boolean value) {
            this.privateHalf = value;
            return this;
        }

        /**
         * Sets usable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder usable(final boolean value) {
            this.usable = value;
            return this;
        }

        /**
         * Sets found.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder found(final String value) {
            this.found = value;
            return this;
        }

        /**
         * Sets obstacle.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder obstacle(final String value) {
            this.obstacle = value;
            return this;
        }

        /**
         * Sets publicKey.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder publicKey(final @Nullable String value) {
            this.publicKey = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SshKey build() {
            return new SshKey(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.comment, "comment"),
                    Objects.requireNonNull(this.encrypted, "encrypted"),
                    Objects.requireNonNull(this.privateHalf, "privateHalf"),
                    Objects.requireNonNull(this.usable, "usable"),
                    Objects.requireNonNull(this.found, "found"),
                    Objects.requireNonNull(this.obstacle, "obstacle"),
                    this.publicKey);
        }
    }
}
