package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Comments.
 *
 * @param project The member project.
 * @param repository The member repository.
 * @param name The member name.
 * @param cursor Where the page starts, from the last page's cursor; absent for the first.
 */
public record CommentsRequest(
        String project, String repository, String name, @Nullable String cursor)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CommentsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String cursor = members_.optional("cursor", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || name == null) {
                            return null;
                        }
                        return new CommentsRequest(project, repository, name, cursor);
                    });

    /** Refuses a missing member and copies the lists. */
    public CommentsRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CommentsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("name", this.name);
        if (this.cursor != null) {
            document.put("cursor", this.cursor);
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
                .project(this.project)
                .repository(this.repository)
                .name(this.name)
                .cursor(this.cursor);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CommentsRequest[project, repository, name, cursor]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String cursor;

        private Builder() {}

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
         * Sets cursor.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder cursor(final @Nullable String value) {
            this.cursor = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CommentsRequest build() {
            return new CommentsRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.name, "name"),
                    this.cursor);
        }
    }
}
