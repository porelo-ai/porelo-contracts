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
 * The request of CredentialTryPush.
 *
 * @param project The member project.
 * @param repository The member repository.
 * @param refspec The member refspec.
 * @param source The member source.
 * @param id The member id.
 */
public record CredentialTryPushRequest(
        String project, @Nullable String repository, String refspec, String source, String id)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CredentialTryPushRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String refspec = members_.required("refspec", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || refspec == null
                                || source == null
                                || id == null) {
                            return null;
                        }
                        return new CredentialTryPushRequest(
                                project, repository, refspec, source, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public CredentialTryPushRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(refspec, "refspec");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CredentialTryPushRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("refspec", this.refspec);
        document.put("source", this.source);
        document.put("id", this.id);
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
                .refspec(this.refspec)
                .source(this.source)
                .id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CredentialTryPushRequest[project, repository, refspec, source, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String refspec;
        private @Nullable String source;
        private @Nullable String id;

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
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets refspec.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refspec(final String value) {
            this.refspec = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CredentialTryPushRequest build() {
            return new CredentialTryPushRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.repository,
                    Objects.requireNonNull(this.refspec, "refspec"),
                    Objects.requireNonNull(this.source, "source"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
