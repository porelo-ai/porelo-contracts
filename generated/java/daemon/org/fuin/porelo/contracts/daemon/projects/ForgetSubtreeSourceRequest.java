package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of ForgetSubtreeSource.
 *
 * @param checkout The member checkout.
 * @param project The member project.
 * @param repository The member repository.
 * @param directory The member directory.
 */
public record ForgetSubtreeSourceRequest(
        @Nullable String checkout,
        @Nullable String project,
        @Nullable String repository,
        String directory)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ForgetSubtreeSourceRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String directory = members_.required("directory", Shapes.TEXT);
                        if (!members_.sound() || directory == null) {
                            return null;
                        }
                        return new ForgetSubtreeSourceRequest(
                                checkout, project, repository, directory);
                    });

    /** Refuses a missing member and copies the lists. */
    public ForgetSubtreeSourceRequest {
        Objects.requireNonNull(directory, "directory");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ForgetSubtreeSourceRequest> read(final @Nullable Object document) {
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
                .directory(this.directory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ForgetSubtreeSourceRequest[checkout, project, repository, directory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String directory;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ForgetSubtreeSourceRequest build() {
            return new ForgetSubtreeSourceRequest(
                    this.checkout,
                    this.project,
                    this.repository,
                    Objects.requireNonNull(this.directory, "directory"));
        }
    }
}
