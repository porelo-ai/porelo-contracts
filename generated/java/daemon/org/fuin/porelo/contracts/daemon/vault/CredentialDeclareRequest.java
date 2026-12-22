package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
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
 * The request of CredentialDeclare.
 *
 * @param id The record's id. The same id again replaces its record.
 * @param instance Where a credential is used: one instance of an adapter, and optionally a part of
 *     it.
 * @param exception The one service, and optionally the functions of it, a record is narrowed to.
 *     Absent on a record that serves every service of its instance.
 * @param holder Whose credential it is. A task's credential is never another task's, a project's
 *     never a person's.
 * @param account The account's login the credential must act as. Absent: whatever the instance
 *     answers.
 * @param kind The member kind.
 * @param parameters The member parameters.
 * @param source VAULT (the default), FILE, ENVIRONMENT or AGENT.
 * @param location For FILE the path, for ENVIRONMENT the variable, for AGENT one SHA256 fingerprint
 *     or public key line (absent: every agent key). Absent for VAULT.
 * @param fromFile A file ON THAT MACHINE the value is in. Only with source VAULT, and only a
 *     convenience: the answer's storeCommand then reads that file instead of asking for the value
 *     to be piped, so "use the key that is already here" is one command a client runs unchanged.
 *     Nothing is read here.
 * @param dryRun Says what declaring this would do, and writes NOTHING. Every refusal a real
 *     declaration gives. For an ssh key it also asks the forge who that key logs in as - see
 *     'identity'.
 */
public record CredentialDeclareRequest(
        String id,
        CredentialInstance instance,
        @Nullable CredentialException exception,
        CredentialHolder holder,
        @Nullable String account,
        String kind,
        @Nullable Map<String, String> parameters,
        @Nullable String source,
        @Nullable String location,
        @Nullable String fromFile,
        @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialDeclareRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final CredentialInstance instance =
                                members_.required("instance", CredentialInstance.SHAPE);
                        final CredentialException exception =
                                members_.optional("exception", CredentialException.SHAPE);
                        final CredentialHolder holder =
                                members_.required("holder", CredentialHolder.SHAPE);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final Map<String, String> parameters =
                                members_.optional("parameters", Shapes.map(Shapes.TEXT));
                        final String source = members_.optional("source", Shapes.TEXT);
                        final String location = members_.optional("location", Shapes.TEXT);
                        final String fromFile = members_.optional("fromFile", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || instance == null
                                || holder == null
                                || kind == null) {
                            return null;
                        }
                        return new CredentialDeclareRequest(
                                id,
                                instance,
                                exception,
                                holder,
                                account,
                                kind,
                                parameters,
                                source,
                                location,
                                fromFile,
                                dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialDeclareRequest {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(instance, "instance");
        Objects.requireNonNull(holder, "holder");
        Objects.requireNonNull(kind, "kind");
        parameters = parameters == null ? null : Shapes.copy(parameters);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialDeclareRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("instance", this.instance.toDocument());
        if (this.exception != null) {
            document.put("exception", this.exception.toDocument());
        }
        document.put("holder", this.holder.toDocument());
        if (this.account != null) {
            document.put("account", this.account);
        }
        document.put("kind", this.kind);
        if (this.parameters != null) {
            document.put("parameters", this.parameters);
        }
        if (this.source != null) {
            document.put("source", this.source);
        }
        if (this.location != null) {
            document.put("location", this.location);
        }
        if (this.fromFile != null) {
            document.put("fromFile", this.fromFile);
        }
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
                .id(this.id)
                .instance(this.instance)
                .exception(this.exception)
                .holder(this.holder)
                .account(this.account)
                .kind(this.kind)
                .parameters(this.parameters)
                .source(this.source)
                .location(this.location)
                .fromFile(this.fromFile)
                .dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialDeclareRequest[id, instance, exception, holder, account, kind,"
                   + " parameters, source, location, fromFile, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable CredentialInstance instance;
        private @Nullable CredentialException exception;
        private @Nullable CredentialHolder holder;
        private @Nullable String account;
        private @Nullable String kind;
        private @Nullable Map<String, String> parameters;
        private @Nullable String source;
        private @Nullable String location;
        private @Nullable String fromFile;
        private @Nullable Boolean dryRun;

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
        public Builder account(final @Nullable String value) {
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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder parameters(final @Nullable Map<String, String> value) {
            this.parameters = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder source(final @Nullable String value) {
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
         * Sets fromFile.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder fromFile(final @Nullable String value) {
            this.fromFile = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialDeclareRequest build() {
            return new CredentialDeclareRequest(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.instance, "instance"),
                    this.exception,
                    Objects.requireNonNull(this.holder, "holder"),
                    this.account,
                    Objects.requireNonNull(this.kind, "kind"),
                    this.parameters,
                    this.source,
                    this.location,
                    this.fromFile,
                    this.dryRun);
        }
    }
}
