package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A credential the tool's own settings hold for a repository or a mirror, offered to Porelo to
 * store as a record at that address and path. id is the tool's own name for it, such as a Maven
 * server id, from which Porelo makes its credential id; several offers may share an id at different
 * addresses, one server serving several repositories with its one secret. address is the
 * repository's or mirror's address with the path below its manager: https, or http on this
 * machine's loopback. addressFrom says whose files name that address itself: YOURS the person's,
 * MACHINE the machine's, or CHECKOUT the checkout's, such as a pom repository whose id matches a
 * server in the person's settings; Porelo offers nothing at an address only the checkout names,
 * since a checkout may name any. kind is basic, with its login in login and header "", or header,
 * with the name of the header in header and login "". file is the settings file that holds it,
 * relative to the home, and line its line, 0 without one; origin is YOURS, the person's own
 * settings, or MACHINE, the machine's, whose file may be "" with line 0 or absolute. typed says the
 * person types the secret: the tool keeps it encrypted with a password only the person knows, or
 * takes it from the environment, so OfferedSecret has none to give. Never the secret.
 *
 * @param id The member id.
 * @param address The member address.
 * @param addressFrom Whose files name an address. One of `YOURS`, `MACHINE`, `CHECKOUT`.
 * @param kind How a credential is given to the server. One of `basic`, `header`.
 * @param login The member login.
 * @param header The member header.
 * @param file The member file.
 * @param line The member line.
 * @param origin Whose settings hold a credential. One of `YOURS`, `MACHINE`.
 * @param typed The member typed.
 */
public record Offer(
        String id,
        String address,
        AddressOrigin addressFrom,
        OfferKind kind,
        String login,
        String header,
        String file,
        long line,
        SettingsOrigin origin,
        boolean typed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Offer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final AddressOrigin addressFrom =
                                members_.required("addressFrom", Shapes.word(AddressOrigin::of));
                        final OfferKind kind =
                                members_.required("kind", Shapes.word(OfferKind::of));
                        final String login = members_.required("login", Shapes.TEXT);
                        final String header = members_.required("header", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final SettingsOrigin origin =
                                members_.required("origin", Shapes.word(SettingsOrigin::of));
                        final Boolean typed = members_.required("typed", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || address == null
                                || addressFrom == null
                                || kind == null
                                || login == null
                                || header == null
                                || file == null
                                || line == null
                                || origin == null
                                || typed == null) {
                            return null;
                        }
                        return new Offer(
                                id,
                                address,
                                addressFrom,
                                kind,
                                login,
                                header,
                                file,
                                line,
                                origin,
                                typed);
                    });

    /** Refuses a missing member and copies the lists. */
    public Offer {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(addressFrom, "addressFrom");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(login, "login");
        Objects.requireNonNull(header, "header");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(origin, "origin");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Offer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("address", this.address);
        document.put("addressFrom", this.addressFrom.text());
        document.put("kind", this.kind.text());
        document.put("login", this.login);
        document.put("header", this.header);
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("origin", this.origin.text());
        document.put("typed", this.typed);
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
                .address(this.address)
                .addressFrom(this.addressFrom)
                .kind(this.kind)
                .login(this.login)
                .header(this.header)
                .file(this.file)
                .line(this.line)
                .origin(this.origin)
                .typed(this.typed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Offer[id, address, addressFrom, kind, login, header, file, line, origin, typed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String address;
        private @Nullable AddressOrigin addressFrom;
        private @Nullable OfferKind kind;
        private @Nullable String login;
        private @Nullable String header;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable SettingsOrigin origin;
        private @Nullable Boolean typed;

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
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets addressFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder addressFrom(final AddressOrigin value) {
            this.addressFrom = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final OfferKind value) {
            this.kind = value;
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
         * Sets header.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder header(final String value) {
            this.header = value;
            return this;
        }

        /**
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final SettingsOrigin value) {
            this.origin = value;
            return this;
        }

        /**
         * Sets typed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder typed(final boolean value) {
            this.typed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Offer build() {
            return new Offer(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.addressFrom, "addressFrom"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.login, "login"),
                    Objects.requireNonNull(this.header, "header"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.origin, "origin"),
                    Objects.requireNonNull(this.typed, "typed"));
        }
    }
}
