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
 * One instance of an adapter's service that a readable project file names.
 *
 * @param service The service, as AdapterService names it.
 * @param address Scheme, host and port, ending in "/".
 * @param projects The projects whose files name it, by name.
 * @param comments How this project instance reads review comments; absent for another service.
 * @param signIn Only where the review service serves sign-in: READY or NO_CLIENT_ID. Absent
 *     otherwise.
 * @param forgeName The name of the forge's product to show, as the adapter's describe gives it
 *     (displayName), and only where a git address of the adapter names the instance's host itself:
 *     an address form for any host says nothing about which product runs there. Absent otherwise;
 *     the host's name is then what can be shown.
 */
public record AdapterInstance(
        String service,
        String address,
        List<String> projects,
        @Nullable String comments,
        @Nullable String signIn,
        @Nullable String forgeName)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AdapterInstance> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final List<String> projects =
                                members_.required("projects", Shapes.list(Shapes.TEXT));
                        final String comments = members_.optional("comments", Shapes.TEXT);
                        final String signIn = members_.optional("signIn", Shapes.TEXT);
                        final String forgeName = members_.optional("forgeName", Shapes.TEXT);
                        if (!members_.sound()
                                || service == null
                                || address == null
                                || projects == null) {
                            return null;
                        }
                        return new AdapterInstance(
                                service, address, projects, comments, signIn, forgeName);
                    });

    /** Refuses a missing member and copies the lists. */
    public AdapterInstance {
        Objects.requireNonNull(service, "service");
        Objects.requireNonNull(address, "address");
        projects = List.copyOf(projects);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AdapterInstance> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        document.put("address", this.address);
        document.put("projects", this.projects);
        if (this.comments != null) {
            document.put("comments", this.comments);
        }
        if (this.signIn != null) {
            document.put("signIn", this.signIn);
        }
        if (this.forgeName != null) {
            document.put("forgeName", this.forgeName);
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
                .service(this.service)
                .address(this.address)
                .projects(this.projects)
                .comments(this.comments)
                .signIn(this.signIn)
                .forgeName(this.forgeName);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AdapterInstance[service, address, projects, comments, signIn, forgeName]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable String address;
        private @Nullable List<String> projects;
        private @Nullable String comments;
        private @Nullable String signIn;
        private @Nullable String forgeName;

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
         * Sets projects.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projects(final List<String> value) {
            this.projects = value;
            return this;
        }

        /**
         * Sets comments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder comments(final @Nullable String value) {
            this.comments = value;
            return this;
        }

        /**
         * Sets signIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signIn(final @Nullable String value) {
            this.signIn = value;
            return this;
        }

        /**
         * Sets forgeName.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder forgeName(final @Nullable String value) {
            this.forgeName = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AdapterInstance build() {
            return new AdapterInstance(
                    Objects.requireNonNull(this.service, "service"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.projects, "projects"),
                    this.comments,
                    this.signIn,
                    this.forgeName);
        }
    }
}
