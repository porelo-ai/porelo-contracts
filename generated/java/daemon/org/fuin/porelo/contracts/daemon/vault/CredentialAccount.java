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
 * The account on the instance the credential acts as.
 *
 * @param id What the instance answered for the account; absent until it has answered.
 * @param login The member login.
 */
public record CredentialAccount(@Nullable String id, String login) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialAccount> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.optional("id", Shapes.TEXT);
                        final String login = members_.required("login", Shapes.TEXT);
                        if (!members_.sound() || login == null) {
                            return null;
                        }
                        return new CredentialAccount(id, login);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialAccount {
        Objects.requireNonNull(login, "login");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialAccount> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.id != null) {
            document.put("id", this.id);
        }
        document.put("login", this.login);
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
        return new Builder().id(this.id).login(this.login);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialAccount[id, login]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String login;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder id(final @Nullable String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets login.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder login(final String value) {
            this.login = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialAccount build() {
            return new CredentialAccount(this.id, Objects.requireNonNull(this.login, "login"));
        }
    }
}
