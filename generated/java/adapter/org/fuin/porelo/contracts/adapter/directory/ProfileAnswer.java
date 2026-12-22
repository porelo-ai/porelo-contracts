package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Profile.
 *
 * @param login The member login.
 * @param name The member name.
 * @param email The member email.
 */
public record ProfileAnswer(String login, @Nullable String name, @Nullable String email)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProfileAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String login = members_.required("login", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        final String email = members_.optional("email", Shapes.TEXT);
                        if (!members_.sound() || login == null) {
                            return null;
                        }
                        return new ProfileAnswer(login, name, email);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProfileAnswer {
        Objects.requireNonNull(login, "login");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProfileAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("login", this.login);
        if (this.name != null) {
            document.put("name", this.name);
        }
        if (this.email != null) {
            document.put("email", this.email);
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
        return new Builder().login(this.login).name(this.name).email(this.email);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProfileAnswer[login, name, email]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String login;
        private @Nullable String name;
        private @Nullable String email;

        private Builder() {}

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
         * Sets name.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder name(final @Nullable String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets email.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder email(final @Nullable String value) {
            this.email = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProfileAnswer build() {
            return new ProfileAnswer(
                    Objects.requireNonNull(this.login, "login"), this.name, this.email);
        }
    }
}
