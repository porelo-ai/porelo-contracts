package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One service an adapter describes: it serves the contract of that name at that major version.
 *
 * @param name Lower case: "review", "build", "git".
 * @param contract The contract's name: "Review", "Build", "Git".
 * @param version The contract's major.
 * @param minor The contract's minor the adapter describes; absent for 0 and from a daemon before
 *     this field.
 * @param functions The functions it serves, as the contract names them: review's read, open,
 *     comment, thread-open, thread-resolve, approve, merge, account; build's read-status, read-log;
 *     git's fetch, push, admin.
 * @param credentialKinds The credential kinds it takes, lower case: token, ssh-key, basic, header,
 *     ...
 */
public record AdapterService(
        String name,
        String contract,
        long version,
        @Nullable Long minor,
        List<String> functions,
        List<String> credentialKinds)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AdapterService> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String contract = members_.required("contract", Shapes.TEXT);
                        final Long version = members_.required("version", Shapes.WHOLE);
                        final Long minor = members_.optional("minor", Shapes.WHOLE);
                        final List<String> functions =
                                members_.required("functions", Shapes.list(Shapes.TEXT));
                        final List<String> credentialKinds =
                                members_.required("credentialKinds", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || name == null
                                || contract == null
                                || version == null
                                || functions == null
                                || credentialKinds == null) {
                            return null;
                        }
                        return new AdapterService(
                                name, contract, version, minor, functions, credentialKinds);
                    });

    /** Refuses a missing member and copies the lists. */
    public AdapterService {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(contract, "contract");
        functions = List.copyOf(functions);
        credentialKinds = List.copyOf(credentialKinds);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AdapterService> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("contract", this.contract);
        document.put("version", this.version);
        if (this.minor != null) {
            document.put("minor", this.minor);
        }
        document.put("functions", this.functions);
        document.put("credentialKinds", this.credentialKinds);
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
                .contract(this.contract)
                .version(this.version)
                .minor(this.minor)
                .functions(this.functions)
                .credentialKinds(this.credentialKinds);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AdapterService[name, contract, version, minor, functions, credentialKinds]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String contract;
        private @Nullable Long version;
        private @Nullable Long minor;
        private @Nullable List<String> functions;
        private @Nullable List<String> credentialKinds;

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
         * Sets contract.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder contract(final String value) {
            this.contract = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final long value) {
            this.version = value;
            return this;
        }

        /**
         * Sets minor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder minor(final @Nullable Long value) {
            this.minor = value;
            return this;
        }

        /**
         * Sets functions.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder functions(final List<String> value) {
            this.functions = value;
            return this;
        }

        /**
         * Sets credentialKinds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder credentialKinds(final List<String> value) {
            this.credentialKinds = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AdapterService build() {
            return new AdapterService(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.contract, "contract"),
                    Objects.requireNonNull(this.version, "version"),
                    this.minor,
                    Objects.requireNonNull(this.functions, "functions"),
                    Objects.requireNonNull(this.credentialKinds, "credentialKinds"));
        }
    }
}
