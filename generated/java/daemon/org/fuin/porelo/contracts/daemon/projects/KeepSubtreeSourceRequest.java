package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.SourceBuild;
import org.jspecify.annotations.Nullable;

/**
 * The request of KeepSubtreeSource.
 *
 * @param checkout The member checkout.
 * @param project The member project.
 * @param repository The member repository.
 * @param directory The member directory.
 * @param address Read with the person's credential for its own host; refused as NotThatSource
 *     unless it holds the subtree's split commit.
 * @param branch Absent: the address's default branch.
 * @param build Where one source's builds are read, as project.yml's builds keys spell them; kept on
 *     this machine alone. credential is the vault entry's name, never its value.
 */
public record KeepSubtreeSourceRequest(
        @Nullable String checkout,
        @Nullable String project,
        @Nullable String repository,
        String directory,
        String address,
        @Nullable String branch,
        @Nullable SourceBuild build)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<KeepSubtreeSourceRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final SourceBuild build = members_.optional("build", SourceBuild.SHAPE);
                        if (!members_.sound() || directory == null || address == null) {
                            return null;
                        }
                        return new KeepSubtreeSourceRequest(
                                checkout, project, repository, directory, address, branch, build);
                    });

    /** Refuses a missing member and copies the lists. */
    public KeepSubtreeSourceRequest {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<KeepSubtreeSourceRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.checkout != null) {
            document.put("checkout", this.checkout);
        }
        if (this.project != null) {
            document.put("project", this.project);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("directory", this.directory);
        document.put("address", this.address);
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.build != null) {
            document.put("build", this.build.toDocument());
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
                .checkout(this.checkout)
                .project(this.project)
                .repository(this.repository)
                .directory(this.directory)
                .address(this.address)
                .branch(this.branch)
                .build(this.build);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "KeepSubtreeSourceRequest[checkout, project, repository, directory, address, branch,"
                   + " build]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String directory;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable SourceBuild build;

        private Builder() {}

        /**
         * Sets checkout.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder checkout(final @Nullable String value) {
            this.checkout = value;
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
         * Sets directory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directory(final String value) {
            this.directory = value;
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
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets build.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder build(final @Nullable SourceBuild value) {
            this.build = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public KeepSubtreeSourceRequest build() {
            return new KeepSubtreeSourceRequest(
                    this.checkout,
                    this.project,
                    this.repository,
                    Objects.requireNonNull(this.directory, "directory"),
                    Objects.requireNonNull(this.address, "address"),
                    this.branch,
                    this.build);
        }
    }
}
