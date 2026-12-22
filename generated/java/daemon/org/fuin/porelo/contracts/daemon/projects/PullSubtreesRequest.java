package org.fuin.porelo.contracts.daemon.projects;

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
 * The request of PullSubtrees.
 *
 * @param checkout The member checkout.
 * @param project The member project.
 * @param repository The member repository.
 * @param directories The member directories.
 */
public record PullSubtreesRequest(
        @Nullable String checkout,
        @Nullable String project,
        @Nullable String repository,
        List<String> directories)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullSubtreesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.optional("checkout", Shapes.TEXT);
                        final String project = members_.optional("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final List<String> directories =
                                members_.required("directories", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || directories == null) {
                            return null;
                        }
                        return new PullSubtreesRequest(checkout, project, repository, directories);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullSubtreesRequest {
        directories = List.copyOf(directories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullSubtreesRequest> read(final @Nullable Object document) {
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
        document.put("directories", this.directories);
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
                .directories(this.directories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullSubtreesRequest[checkout, project, repository, directories]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String checkout;
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable List<String> directories;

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
         * Sets directories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directories(final List<String> value) {
            this.directories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullSubtreesRequest build() {
            return new PullSubtreesRequest(
                    this.checkout,
                    this.project,
                    this.repository,
                    Objects.requireNonNull(this.directories, "directories"));
        }
    }
}
