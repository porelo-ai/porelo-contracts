package org.fuin.porelo.contracts.daemon.vault;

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
 * The one service, and optionally the functions of it, a record is narrowed to. Absent on a record
 * that serves every service of its instance.
 *
 * @param service A service of the instance's adapter: "review", "build", ... or "git", which
 *     Porelo's own git adapter serves at every instance whose adapter's describe names a git
 *     address (a push key of forge-a&#64;https://forge.example/ is {service: git, functions:
 *     [push]}, kind ssh-key).
 * @param functions Functions of that service as its describe names them; empty for all of them.
 */
public record CredentialException(String service, List<String> functions) implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialException> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final List<String> functions =
                                members_.required("functions", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || service == null || functions == null) {
                            return null;
                        }
                        return new CredentialException(service, functions);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialException {
        Objects.requireNonNull(service, "service");
        functions = List.copyOf(functions);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialException> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        document.put("functions", this.functions);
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
        return new Builder().service(this.service).functions(this.functions);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialException[service, functions]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable List<String> functions;

        private Builder() {}

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialException build() {
            return new CredentialException(
                    Objects.requireNonNull(this.service, "service"),
                    Objects.requireNonNull(this.functions, "functions"));
        }
    }
}
