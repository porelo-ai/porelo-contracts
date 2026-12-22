package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An account at the forge, bounded as review profile 2 bounds porelo/forgeAccountId and
 * porelo/forgeAccountName: id is the forge's id of the account, which a renamed account keeps, 1 to
 * 64 characters (for GitHub its numeric id as a decimal string); login its name as shown, 1 to 256
 * characters. Neither holds a control character.
 *
 * @param id The member id.
 * @param login The member login.
 */
public record ForgeAccount(String id, String login) implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgeAccount> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String login = members_.required("login", Shapes.TEXT);
                        if (!members_.sound() || id == null || login == null) {
                            return null;
                        }
                        return new ForgeAccount(id, login);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgeAccount {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(login, "login");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgeAccount> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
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
        return "ForgeAccount[id, login]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String login;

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
        public ForgeAccount build() {
            return new ForgeAccount(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.login, "login"));
        }
    }
}
