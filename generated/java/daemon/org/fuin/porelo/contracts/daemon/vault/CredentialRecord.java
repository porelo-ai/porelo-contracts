package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.CredentialHolder;
import org.fuin.porelo.contracts.daemon.common.CredentialInstance;
import org.jspecify.annotations.Nullable;

/**
 * One credential this machine may use, described without its secret.
 *
 * <p>The record is NOT secret: what exists, where, for whom, of what kind, under which id. That is
 * why an interface may write one (CredentialDeclare) while no value ever crosses this socket. These
 * fields are bound to the secret in the vault, by a SHA-256 stored beside it: id, instance,
 * exception, holder, account (id and login), kind, parameters, the names in carried and, for a
 * VAULT record, source. expires, confirmed, protected, present and, outside the vault, location are
 * not bound. A record whose bound fields were changed in credentials.yml after it was stored is
 * refused by name at its next use (FIELDS_CHANGED), and its secret stays in the vault. The secret
 * is not carried to another vault: SealCredential refuses a 'credential/' name.
 *
 * @param id The record's own name, given by the person and unique on this machine:
 *     [a-z][a-z0-9-]{0,62}.
 * @param instance Where a credential is used: one instance of an adapter, and optionally a part of
 *     it.
 * @param forgeName As AdapterInstance.forgeName, for this instance's adapter.
 * @param exception The one service, and optionally the functions of it, a record is narrowed to.
 *     Absent on a record that serves every service of its instance.
 * @param holder Whose credential it is. A task's credential is never another task's, a project's
 *     never a person's.
 * @param account Absent when nobody named the account and the instance was not asked.
 * @param kind As adapters spell it in a describe's credentialKinds: token, ssh-key, basic, header,
 *     ... Compared with a service's credentialKinds as a plain string; a new one is never an error.
 * @param parameters The kind's values that are not secret, by name: a basic credential's 'user', a
 *     header credential's 'header' (the header's name); a kind that has none sends an empty map.
 * @param carried The names of the values carried beside the secret, which the vault holds; never
 *     the values.
 * @param source VAULT, FILE, ENVIRONMENT or AGENT. FILE and ENVIRONMENT point at something this
 *     machine did not create and does not protect - a key in ~/.ssh, a token already exported -
 *     which is what somebody working on their own computer wants, and is a state to SHOW rather
 *     than a fault. AGENT reads nothing at all: the command inherits the account's own ssh-agent.
 * @param location Where the value is outside the vault: the path for FILE, the variable's name for
 *     ENVIRONMENT, the SHA256: fingerprint for AGENT (absent for every agent key). Absent for
 *     VAULT.
 * @param protected_ Whether the secret is somewhere this machine encrypts and can shut. False for
 *     FILE, ENVIRONMENT and AGENT. Show it; do not refuse it.
 * @param present Whether the secret is actually there right now: an entry in the vault, a readable
 *     file, a set variable. False with a shut vault only tells you the vault is shut - read
 *     'readable' too.
 * @param expires When the secret stops working, RFC 3339, or absent. A machine that knows this
 *     refuses first and says what to run, instead of letting the destination answer 401.
 * @param confirmed Whether the instance confirmed the account when the credential was stored. False
 *     where the adapter does not serve the question; shown, never refused.
 */
public record CredentialRecord(
        String id,
        CredentialInstance instance,
        @Nullable String forgeName,
        @Nullable CredentialException exception,
        CredentialHolder holder,
        @Nullable CredentialAccount account,
        String kind,
        Map<String, String> parameters,
        List<String> carried,
        String source,
        @Nullable String location,
        boolean protected_,
        boolean present,
        @Nullable String expires,
        boolean confirmed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialRecord> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final CredentialInstance instance =
                                members_.required("instance", CredentialInstance.SHAPE);
                        final String forgeName = members_.optional("forgeName", Shapes.TEXT);
                        final CredentialException exception =
                                members_.optional("exception", CredentialException.SHAPE);
                        final CredentialHolder holder =
                                members_.required("holder", CredentialHolder.SHAPE);
                        final CredentialAccount account =
                                members_.optional("account", CredentialAccount.SHAPE);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final Map<String, String> parameters =
                                members_.required("parameters", Shapes.map(Shapes.TEXT));
                        final List<String> carried =
                                members_.required("carried", Shapes.list(Shapes.TEXT));
                        final String source = members_.required("source", Shapes.TEXT);
                        final String location = members_.optional("location", Shapes.TEXT);
                        final Boolean protected_ = members_.required("protected", Shapes.TRUTH);
                        final Boolean present = members_.required("present", Shapes.TRUTH);
                        final String expires = members_.optional("expires", Shapes.TEXT);
                        final Boolean confirmed = members_.required("confirmed", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || instance == null
                                || holder == null
                                || kind == null
                                || parameters == null
                                || carried == null
                                || source == null
                                || protected_ == null
                                || present == null
                                || confirmed == null) {
                            return null;
                        }
                        return new CredentialRecord(
                                id,
                                instance,
                                forgeName,
                                exception,
                                holder,
                                account,
                                kind,
                                parameters,
                                carried,
                                source,
                                location,
                                protected_,
                                present,
                                expires,
                                confirmed);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialRecord {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(instance, "instance");
        Objects.requireNonNull(holder, "holder");
        Objects.requireNonNull(kind, "kind");
        parameters = Shapes.copy(parameters);
        carried = List.copyOf(carried);
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialRecord> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("instance", this.instance.toDocument());
        if (this.forgeName != null) {
            document.put("forgeName", this.forgeName);
        }
        if (this.exception != null) {
            document.put("exception", this.exception.toDocument());
        }
        document.put("holder", this.holder.toDocument());
        if (this.account != null) {
            document.put("account", this.account.toDocument());
        }
        document.put("kind", this.kind);
        document.put("parameters", this.parameters);
        document.put("carried", this.carried);
        document.put("source", this.source);
        if (this.location != null) {
            document.put("location", this.location);
        }
        document.put("protected", this.protected_);
        document.put("present", this.present);
        if (this.expires != null) {
            document.put("expires", this.expires);
        }
        document.put("confirmed", this.confirmed);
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
                .id(this.id)
                .instance(this.instance)
                .forgeName(this.forgeName)
                .exception(this.exception)
                .holder(this.holder)
                .account(this.account)
                .kind(this.kind)
                .parameters(this.parameters)
                .carried(this.carried)
                .source(this.source)
                .location(this.location)
                .protected_(this.protected_)
                .present(this.present)
                .expires(this.expires)
                .confirmed(this.confirmed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialRecord[id, instance, forgeName, exception, holder, account, kind,"
                   + " parameters, carried, source, location, protected_, present, expires,"
                   + " confirmed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable CredentialInstance instance;
        private @Nullable String forgeName;
        private @Nullable CredentialException exception;
        private @Nullable CredentialHolder holder;
        private @Nullable CredentialAccount account;
        private @Nullable String kind;
        private @Nullable Map<String, String> parameters;
        private @Nullable List<String> carried;
        private @Nullable String source;
        private @Nullable String location;
        private @Nullable Boolean protected_;
        private @Nullable Boolean present;
        private @Nullable String expires;
        private @Nullable Boolean confirmed;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets instance.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder instance(final CredentialInstance value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets forgeName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder forgeName(final @Nullable String value) {
            this.forgeName = value;
            return this;
        }

        /**
         * Sets exception.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder exception(final @Nullable CredentialException value) {
            this.exception = value;
            return this;
        }

        /**
         * Sets holder.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holder(final CredentialHolder value) {
            this.holder = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable CredentialAccount value) {
            this.account = value;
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
         * Sets parameters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parameters(final Map<String, String> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets carried.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder carried(final List<String> value) {
            this.carried = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets location.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder location(final @Nullable String value) {
            this.location = value;
            return this;
        }

        /**
         * Sets protected_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder protected_(final boolean value) {
            this.protected_ = value;
            return this;
        }

        /**
         * Sets present.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder present(final boolean value) {
            this.present = value;
            return this;
        }

        /**
         * Sets expires.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder expires(final @Nullable String value) {
            this.expires = value;
            return this;
        }

        /**
         * Sets confirmed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder confirmed(final boolean value) {
            this.confirmed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialRecord build() {
            return new CredentialRecord(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.instance, "instance"),
                    this.forgeName,
                    this.exception,
                    Objects.requireNonNull(this.holder, "holder"),
                    this.account,
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.parameters, "parameters"),
                    Objects.requireNonNull(this.carried, "carried"),
                    Objects.requireNonNull(this.source, "source"),
                    this.location,
                    Objects.requireNonNull(this.protected_, "protected"),
                    Objects.requireNonNull(this.present, "present"),
                    this.expires,
                    Objects.requireNonNull(this.confirmed, "confirmed"));
        }
    }
}
