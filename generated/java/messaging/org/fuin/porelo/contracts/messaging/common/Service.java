package org.fuin.porelo.contracts.messaging.common;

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
 * One service: name is how Porelo and a credential name it ("review", "build"); contract is the
 * contract's name ("Review", "Build"), under which the service is served; version the contract's
 * version the adapter was built for; functions every function of the contract the adapter serves,
 * mandatory and optional, as the contract spells them; credentialKinds every kind of credential the
 * service takes ("token", "ssh-key", "basic", "header", ...). Porelo lends no credential of another
 * kind to it.
 *
 * @param name How Porelo and a credential name it: 1 to 64 letters, digits, dots, underscores and
 *     hyphens.
 * @param contract The contract's name, of the same characters.
 * @param version The contract's version, MAJOR.MINOR, as "2.0".
 * @param functions Every function the adapter serves of it, each once.
 * @param credentialKinds Every kind of credential the service takes, each once; empty when it takes
 *     none.
 */
public record Service(
        String name,
        String contract,
        String version,
        List<String> functions,
        List<String> credentialKinds)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Service> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String contract = members_.required("contract", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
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
                        return new Service(name, contract, version, functions, credentialKinds);
                    });

    /** Refuses a missing member and copies the lists. */
    public Service {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(contract, "contract");
        Objects.requireNonNull(version, "version");
        functions = List.copyOf(functions);
        credentialKinds = List.copyOf(credentialKinds);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Service> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("contract", this.contract);
        document.put("version", this.version);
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
                .functions(this.functions)
                .credentialKinds(this.credentialKinds);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Service[name, contract, version, functions, credentialKinds]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String contract;
        private @Nullable String version;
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
        public Builder version(final String value) {
            this.version = value;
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
        public Service build() {
            return new Service(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.contract, "contract"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.functions, "functions"),
                    Objects.requireNonNull(this.credentialKinds, "credentialKinds"));
        }
    }
}
