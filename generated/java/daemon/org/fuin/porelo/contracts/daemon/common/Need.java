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
 * What something needs a credential for. Exactly one of instance and address is given.
 *
 * @param instance Where a credential is used: one instance of an adapter, and optionally a part of
 *     it.
 * @param address A repository's address. Mapped to its instance as a project file without git or
 *     reviews is: the installed adapter whose git addresses cover it (INSTANCE_UNKNOWN when none
 *     does, INSTANCE_AMBIGUOUS when two do).
 * @param service The service the credential is used with: "git", "review", "build", ...
 * @param function The function of that service, when only one is needed.
 * @param holder Whose credential it is. A task's credential is never another task's, a project's
 *     never a person's.
 * @param account The account's login, when it must be that one.
 * @param kind The kind, when it must be that one.
 */
public record Need(
        @Nullable CredentialInstance instance,
        @Nullable String address,
        String service,
        @Nullable String function,
        CredentialHolder holder,
        @Nullable String account,
        @Nullable String kind)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Need> SHAPE =
            Shapes.object(
                    members_ -> {
                        final CredentialInstance instance =
                                members_.optional("instance", CredentialInstance.SHAPE);
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String service = members_.required("service", Shapes.TEXT);
                        final String function = members_.optional("function", Shapes.TEXT);
                        final CredentialHolder holder =
                                members_.required("holder", CredentialHolder.SHAPE);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final String kind = members_.optional("kind", Shapes.TEXT);
                        if (!members_.sound() || service == null || holder == null) {
                            return null;
                        }
                        return new Need(
                                instance, address, service, function, holder, account, kind);
                    });

    /** Refuses a missing member and copies the lists. */
    public Need {
        Objects.requireNonNull(service, "service");
        Objects.requireNonNull(holder, "holder");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Need> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.instance != null) {
            document.put("instance", this.instance.toDocument());
        }
        if (this.address != null) {
            document.put("address", this.address);
        }
        document.put("service", this.service);
        if (this.function != null) {
            document.put("function", this.function);
        }
        document.put("holder", this.holder.toDocument());
        if (this.account != null) {
            document.put("account", this.account);
        }
        if (this.kind != null) {
            document.put("kind", this.kind);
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
                .instance(this.instance)
                .address(this.address)
                .service(this.service)
                .function(this.function)
                .holder(this.holder)
                .account(this.account)
                .kind(this.kind);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Need[instance, address, service, function, holder, account, kind]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable CredentialInstance instance;
        private @Nullable String address;
        private @Nullable String service;
        private @Nullable String function;
        private @Nullable CredentialHolder holder;
        private @Nullable String account;
        private @Nullable String kind;

        private Builder() {}

        /**
         * Sets instance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder instance(final @Nullable CredentialInstance value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
            return this;
        }

        /**
         * Sets function.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder function(final @Nullable String value) {
            this.function = value;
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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder kind(final @Nullable String value) {
            this.kind = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Need build() {
            return new Need(
                    this.instance,
                    this.address,
                    Objects.requireNonNull(this.service, "service"),
                    this.function,
                    Objects.requireNonNull(this.holder, "holder"),
                    this.account,
                    this.kind);
        }
    }
}
