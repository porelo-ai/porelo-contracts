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
 * The answer of Credentials.
 *
 * @param vault Where the vault file is.
 * @param exists Whether that file exists.
 * @param credentials The member credentials.
 * @param readable Whether the list can be believed. The vault opens only if its passphrase is
 *     already in the kernel keyring - a daemon has no terminal to ask at - so an empty list from a
 *     locked vault and an empty list from an empty vault are different things an interface must not
 *     conflate. False means locked or undecryptable, and only then is there a passphrase to ask
 *     for. A vault that does not exist yet is readable and empty: there is nothing to unlock.
 * @param records The credential records: what this machine may use where, for whom, which is a
 *     different list from the one above. Readable with the vault shut, because a record holds no
 *     secret - which is what lets an interface say "a credential for this instance is recorded,
 *     unlock the vault" instead of "nothing is here".
 */
public record CredentialsAnswer(
        String vault,
        boolean exists,
        List<Credential> credentials,
        boolean readable,
        List<CredentialRecord> records)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vault = members_.required("vault", Shapes.TEXT);
                        final Boolean exists = members_.required("exists", Shapes.TRUTH);
                        final List<Credential> credentials =
                                members_.required("credentials", Shapes.list(Credential.SHAPE));
                        final Boolean readable = members_.required("readable", Shapes.TRUTH);
                        final List<CredentialRecord> records =
                                members_.required("records", Shapes.list(CredentialRecord.SHAPE));
                        if (!members_.sound()
                                || vault == null
                                || exists == null
                                || credentials == null
                                || readable == null
                                || records == null) {
                            return null;
                        }
                        return new CredentialsAnswer(vault, exists, credentials, readable, records);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialsAnswer {
        Objects.requireNonNull(vault, "vault");
        credentials = List.copyOf(credentials);
        records = List.copyOf(records);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("vault", this.vault);
        document.put("exists", this.exists);
        document.put("credentials", Shapes.each(this.credentials, each1 -> each1.toDocument()));
        document.put("readable", this.readable);
        document.put("records", Shapes.each(this.records, each1 -> each1.toDocument()));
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
                .vault(this.vault)
                .exists(this.exists)
                .credentials(this.credentials)
                .readable(this.readable)
                .records(this.records);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialsAnswer[vault, exists, credentials, readable, records]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vault;
        private @Nullable Boolean exists;
        private @Nullable List<Credential> credentials;
        private @Nullable Boolean readable;
        private @Nullable List<CredentialRecord> records;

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
         * Sets exists.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder exists(final boolean value) {
            this.exists = value;
            return this;
        }

        /**
         * Sets credentials.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentials(final List<Credential> value) {
            this.credentials = value;
            return this;
        }

        /**
         * Sets readable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readable(final boolean value) {
            this.readable = value;
            return this;
        }

        /**
         * Sets records.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder records(final List<CredentialRecord> value) {
            this.records = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialsAnswer build() {
            return new CredentialsAnswer(
                    Objects.requireNonNull(this.vault, "vault"),
                    Objects.requireNonNull(this.exists, "exists"),
                    Objects.requireNonNull(this.credentials, "credentials"),
                    Objects.requireNonNull(this.readable, "readable"),
                    Objects.requireNonNull(this.records, "records"));
        }
    }
}
