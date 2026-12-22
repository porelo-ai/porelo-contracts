package org.fuin.porelo.contracts.daemon.vault;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.Authorization;
import org.jspecify.annotations.Nullable;

/**
 * The purposes a credential may serve: "git" and "any". "git" is the only one anything reads today;
 * a record with another is kept and used by nothing. When a second consumer appears it will be
 * named here.
 *
 * <p>One entry in the vault. Never its value: this interface cannot be used to read a secret.
 *
 * @param name The member name.
 * @param type What kind of credential it is, or "" when nothing recorded it.
 * @param characters Length of the stored value, so an interface can show that something is there.
 * @param settings What goes with the secret and is not secret - a client id, a token URL, scopes -
 *     by name. Configuration, shown whole; never a secret.
 * @param noExpiry True when nothing Porelo holds ends the secret it attaches, so a leak of it does
 *     not decay: an entry with no expires_at setting, or a grant held as an access token that never
 *     expires. Never for a renewable sign-in, an entry with expires_at, or a grant renewed by a
 *     refresh token, nor for a grant nobody has granted yet.
 * @param grant For an entry a person grants (oauth-device, oauth-code): who granted it and when, or
 *     absent while nobody has. The grant itself is never shown.
 */
public record Credential(
        String name,
        String type,
        long characters,
        Map<String, String> settings,
        boolean noExpiry,
        @Nullable Authorization grant)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Credential> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String type = members_.required("type", Shapes.TEXT);
                        final Long characters = members_.required("characters", Shapes.WHOLE);
                        final Map<String, String> settings =
                                members_.required("settings", Shapes.map(Shapes.TEXT));
                        final Boolean noExpiry = members_.required("noExpiry", Shapes.TRUTH);
                        final Authorization grant = members_.optional("grant", Authorization.SHAPE);
                        if (!members_.sound()
                                || name == null
                                || type == null
                                || characters == null
                                || settings == null
                                || noExpiry == null) {
                            return null;
                        }
                        return new Credential(name, type, characters, settings, noExpiry, grant);
                    });

    /** Refuses a missing member and copies the lists. */
    public Credential {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        settings = Shapes.copy(settings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Credential> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("type", this.type);
        document.put("characters", this.characters);
        document.put("settings", this.settings);
        document.put("noExpiry", this.noExpiry);
        if (this.grant != null) {
            document.put("grant", this.grant.toDocument());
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
                .name(this.name)
                .type(this.type)
                .characters(this.characters)
                .settings(this.settings)
                .noExpiry(this.noExpiry)
                .grant(this.grant);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Credential[name, type, characters, settings, noExpiry, grant]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String type;
        private @Nullable Long characters;
        private @Nullable Map<String, String> settings;
        private @Nullable Boolean noExpiry;
        private @Nullable Authorization grant;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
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
         * Sets characters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder characters(final long value) {
            this.characters = value;
            return this;
        }

        /**
         * Sets settings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder settings(final Map<String, String> value) {
            this.settings = value;
            return this;
        }

        /**
         * Sets noExpiry.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noExpiry(final boolean value) {
            this.noExpiry = value;
            return this;
        }

        /**
         * Sets grant.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder grant(final @Nullable Authorization value) {
            this.grant = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Credential build() {
            return new Credential(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.characters, "characters"),
                    Objects.requireNonNull(this.settings, "settings"),
                    Objects.requireNonNull(this.noExpiry, "noExpiry"),
                    this.grant);
        }
    }
}
