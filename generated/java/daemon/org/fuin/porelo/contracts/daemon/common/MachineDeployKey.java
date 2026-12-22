package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A deploy key this machine made for one repository: the public half, for a person or an interface
 * to register at the forge. The secret half never leaves this machine's vault.
 *
 * @param credential The id of the credential that holds its secret half.
 * @param repository The member repository.
 * @param upstream The repository's upstream it is declared for.
 * @param publicKey 'ssh-ed25519 AAAA... porelo&#64;&lt;host&gt;'.
 * @param fingerprint 'SHA256:...'.
 * @param title What the forge should call it: 'porelo &lt;machine&gt;
 *     &lt;project&gt;/&lt;repository&gt;'.
 * @param writeAccess Whether to register it with write access. False for the project's own
 *     repository, which a machine reads and never writes; true for a work repository, where
 *     approved work is pushed.
 * @param made Whether it was made just now rather than found.
 */
public record MachineDeployKey(
        String credential,
        String repository,
        String upstream,
        String publicKey,
        String fingerprint,
        String title,
        boolean writeAccess,
        boolean made)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MachineDeployKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String credential = members_.required("credential", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String publicKey = members_.required("publicKey", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final Boolean writeAccess = members_.required("writeAccess", Shapes.TRUTH);
                        final Boolean made = members_.required("made", Shapes.TRUTH);
                        if (!members_.sound()
                                || credential == null
                                || repository == null
                                || upstream == null
                                || publicKey == null
                                || fingerprint == null
                                || title == null
                                || writeAccess == null
                                || made == null) {
                            return null;
                        }
                        return new MachineDeployKey(
                                credential,
                                repository,
                                upstream,
                                publicKey,
                                fingerprint,
                                title,
                                writeAccess,
                                made);
                    });

    /** Refuses a missing member and copies the lists. */
    public MachineDeployKey {
        Objects.requireNonNull(credential, "credential");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(publicKey, "publicKey");
        Objects.requireNonNull(fingerprint, "fingerprint");
        Objects.requireNonNull(title, "title");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MachineDeployKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("credential", this.credential);
        document.put("repository", this.repository);
        document.put("upstream", this.upstream);
        document.put("publicKey", this.publicKey);
        document.put("fingerprint", this.fingerprint);
        document.put("title", this.title);
        document.put("writeAccess", this.writeAccess);
        document.put("made", this.made);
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
                .credential(this.credential)
                .repository(this.repository)
                .upstream(this.upstream)
                .publicKey(this.publicKey)
                .fingerprint(this.fingerprint)
                .title(this.title)
                .writeAccess(this.writeAccess)
                .made(this.made);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MachineDeployKey[credential, repository, upstream, publicKey, fingerprint, title,"
                   + " writeAccess, made]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String credential;
        private @Nullable String repository;
        private @Nullable String upstream;
        private @Nullable String publicKey;
        private @Nullable String fingerprint;
        private @Nullable String title;
        private @Nullable Boolean writeAccess;
        private @Nullable Boolean made;

        private Builder() {}

        /**
         * Sets credential.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credential(final String value) {
            this.credential = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets publicKey.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder publicKey(final String value) {
            this.publicKey = value;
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
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets writeAccess.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder writeAccess(final boolean value) {
            this.writeAccess = value;
            return this;
        }

        /**
         * Sets made.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder made(final boolean value) {
            this.made = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MachineDeployKey build() {
            return new MachineDeployKey(
                    Objects.requireNonNull(this.credential, "credential"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.publicKey, "publicKey"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.writeAccess, "writeAccess"),
                    Objects.requireNonNull(this.made, "made"));
        }
    }
}
