package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing that is lost for good. Which members it has, its kind says.
 *
 * @param kind - vault, settings, projects, tasks: Porelo's data in an account, tasks being what
 *     they said and printed; `account`. - account: an account Porelo made, with everything in it;
 *     `name`. - forge, homeserver, vms, telemetry: the data of a server's feature; no member.
 * @param account The member account.
 * @param name The member name.
 */
public record Losing(String kind, @Nullable String account, @Nullable String name)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Losing> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String account = members_.optional("account", Shapes.TEXT);
                        final String name = members_.optional("name", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Losing(kind, account, name);
                    });

    /** Refuses a missing member and copies the lists. */
    public Losing {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Losing> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        if (this.account != null) {
            document.put("account", this.account);
        }
        if (this.name != null) {
            document.put("name", this.name);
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
        return new Builder().kind(this.kind).account(this.account).name(this.name);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Losing[kind, account, name]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** vault. */
        public static final String VAULT = "vault";

        /** settings. */
        public static final String SETTINGS = "settings";

        /** projects. */
        public static final String PROJECTS = "projects";

        /** tasks. */
        public static final String TASKS = "tasks";

        /** account. */
        public static final String ACCOUNT = "account";

        /** forge. */
        public static final String FORGE = "forge";

        /** homeserver. */
        public static final String HOMESERVER = "homeserver";

        /** vms. */
        public static final String VMS = "vms";

        /** telemetry. */
        public static final String TELEMETRY = "telemetry";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String account;
        private @Nullable String name;

        private Builder() {}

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Losing build() {
            return new Losing(Objects.requireNonNull(this.kind, "kind"), this.account, this.name);
        }
    }
}
