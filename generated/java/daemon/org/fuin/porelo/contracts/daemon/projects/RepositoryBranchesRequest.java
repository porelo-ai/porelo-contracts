package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of RepositoryBranches.
 *
 * @param address The member address.
 * @param project The member project.
 * @param repository The member repository.
 * @param search The member search.
 * @param reading The member reading.
 */
public record RepositoryBranchesRequest(
        @Nullable String address,
        @Nullable String project,
        @Nullable String repository,
        @Nullable String search,
        @Nullable String reading)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoryBranchesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String address = members_.optional("address", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String search = members_.optional("search", Shapes.TEXT);
                        final String reading = members_.optional("reading", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new RepositoryBranchesRequest(
                                address, project, repository, search, reading);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoryBranchesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.address != null) {
            document.put("address", this.address);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.search != null) {
            document.put("search", this.search);
        }
        if (this.reading != null) {
            document.put("reading", this.reading);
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
                .address(this.address)
                .project(this.project)
                .repository(this.repository)
                .search(this.search)
                .reading(this.reading);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoryBranchesRequest[address, project, repository, search, reading]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String address;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String search;
        private @Nullable String reading;

        private Builder() {}

        /**
         * Sets address.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder address(final @Nullable String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder project(final @Nullable String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets search.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder search(final @Nullable String value) {
            this.search = value;
            return this;
        }

        /**
         * Sets reading.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reading(final @Nullable String value) {
            this.reading = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoryBranchesRequest build() {
            return new RepositoryBranchesRequest(
                    this.address, this.project, this.repository, this.search, this.reading);
        }
    }
}
