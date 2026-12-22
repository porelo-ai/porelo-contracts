package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A checkout Porelo made: its path on the machine, and the project and repository a start names to
 * run there again.
 *
 * @param path The member path.
 * @param project The member project.
 * @param repository The member repository.
 */
public record MadeCheckout(String path, String project, String repository) implements WireRecord {

    /** How it is read. */
    public static final Shape<MadeCheckout> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        if (!members_.sound()
                                || path == null
                                || project == null
                                || repository == null) {
                            return null;
                        }
                        return new MadeCheckout(path, project, repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public MadeCheckout {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MadeCheckout> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("project", this.project);
        document.put("repository", this.repository);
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
        return new Builder().path(this.path).project(this.project).repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MadeCheckout[path, project, repository]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String project;
        private @Nullable String repository;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MadeCheckout build() {
            return new MadeCheckout(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"));
        }
    }
}
