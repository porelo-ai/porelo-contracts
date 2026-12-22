package org.fuin.porelo.contracts.daemon.agents;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One package this machine could install.
 *
 * @param name The real package name, which is what may be installed.
 * @param kind 'agent', 'transport' or 'homeserver'. What a person chooses between - the virtual
 *     package name that this was read from ('porelo-agent', 'porelo-transport',
 *     'porelo-homeserver') is the mechanism and is not returned. A homeserver is what a transport's
 *     conversation runs on when the project names none of its own; offer it beside the transport
 *     that needs it.
 * @param description One line, from the package itself.
 * @param installed Whether it is on this machine now.
 * @param version What is installed, or what the repository offers. "" when neither is known.
 */
public record Installable(
        String name, String kind, String description, boolean installed, String version)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Installable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String description = members_.required("description", Shapes.TEXT);
                        final Boolean installed = members_.required("installed", Shapes.TRUTH);
                        final String version = members_.required("version", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || kind == null
                                || description == null
                                || installed == null
                                || version == null) {
                            return null;
                        }
                        return new Installable(name, kind, description, installed, version);
                    });

    /** Refuses a missing member and copies the lists. */
    public Installable {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Installable> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("kind", this.kind);
        document.put("description", this.description);
        document.put("installed", this.installed);
        document.put("version", this.version);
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
                .kind(this.kind)
                .description(this.description)
                .installed(this.installed)
                .version(this.version);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Installable[name, kind, description, installed, version]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String kind;
        private @Nullable String description;
        private @Nullable Boolean installed;
        private @Nullable String version;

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
         * Sets description.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder description(final String value) {
            this.description = value;
            return this;
        }

        /**
         * Sets installed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder installed(final boolean value) {
            this.installed = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Installable build() {
            return new Installable(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.description, "description"),
                    Objects.requireNonNull(this.installed, "installed"),
                    Objects.requireNonNull(this.version, "version"));
        }
    }
}
