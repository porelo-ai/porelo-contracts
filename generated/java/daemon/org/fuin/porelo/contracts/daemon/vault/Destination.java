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
 * A service a credential is for that is not a model provider: where it is, and where its key goes.
 *
 * @param name The member name.
 * @param label The member label.
 * @param upstream Where requests go, https.
 * @param authHeader The header the key goes in, and the text before it.
 * @param authPrefix The member authPrefix.
 * @param authQuery The URL parameter the key goes in instead of the header, or "" for the header.
 * @param file The file that declares it.
 * @param packaged Whether a package installed it. A packaged one cannot be changed or removed here;
 *     writing one of the same name puts the user's own in its place.
 * @param inForce Whether it is the one in force for its name. A packaged one the user's own takes
 *     the place of is listed too, with this false.
 */
public record Destination(
        String name,
        String label,
        String upstream,
        String authHeader,
        String authPrefix,
        String authQuery,
        String file,
        boolean packaged,
        boolean inForce)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Destination> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String authHeader = members_.required("authHeader", Shapes.TEXT);
                        final String authPrefix = members_.required("authPrefix", Shapes.TEXT);
                        final String authQuery = members_.required("authQuery", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Boolean packaged = members_.required("packaged", Shapes.TRUTH);
                        final Boolean inForce = members_.required("inForce", Shapes.TRUTH);
                        if (!members_.sound()
                                || name == null
                                || label == null
                                || upstream == null
                                || authHeader == null
                                || authPrefix == null
                                || authQuery == null
                                || file == null
                                || packaged == null
                                || inForce == null) {
                            return null;
                        }
                        return new Destination(
                                name,
                                label,
                                upstream,
                                authHeader,
                                authPrefix,
                                authQuery,
                                file,
                                packaged,
                                inForce);
                    });

    /** Refuses a missing member and copies the lists. */
    public Destination {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(authHeader, "authHeader");
        Objects.requireNonNull(authPrefix, "authPrefix");
        Objects.requireNonNull(authQuery, "authQuery");
        Objects.requireNonNull(file, "file");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Destination> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("label", this.label);
        document.put("upstream", this.upstream);
        document.put("authHeader", this.authHeader);
        document.put("authPrefix", this.authPrefix);
        document.put("authQuery", this.authQuery);
        document.put("file", this.file);
        document.put("packaged", this.packaged);
        document.put("inForce", this.inForce);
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
                .label(this.label)
                .upstream(this.upstream)
                .authHeader(this.authHeader)
                .authPrefix(this.authPrefix)
                .authQuery(this.authQuery)
                .file(this.file)
                .packaged(this.packaged)
                .inForce(this.inForce);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Destination[name, label, upstream, authHeader, authPrefix, authQuery, file,"
                   + " packaged, inForce]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String label;
        private @Nullable String upstream;
        private @Nullable String authHeader;
        private @Nullable String authPrefix;
        private @Nullable String authQuery;
        private @Nullable String file;
        private @Nullable Boolean packaged;
        private @Nullable Boolean inForce;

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
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Sets authHeader.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder authHeader(final String value) {
            this.authHeader = value;
            return this;
        }

        /**
         * Sets authPrefix.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder authPrefix(final String value) {
            this.authPrefix = value;
            return this;
        }

        /**
         * Sets authQuery.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder authQuery(final String value) {
            this.authQuery = value;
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
         * Sets packaged.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder packaged(final boolean value) {
            this.packaged = value;
            return this;
        }

        /**
         * Sets inForce.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder inForce(final boolean value) {
            this.inForce = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Destination build() {
            return new Destination(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.label, "label"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.authHeader, "authHeader"),
                    Objects.requireNonNull(this.authPrefix, "authPrefix"),
                    Objects.requireNonNull(this.authQuery, "authQuery"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.packaged, "packaged"),
                    Objects.requireNonNull(this.inForce, "inForce"));
        }
    }
}
