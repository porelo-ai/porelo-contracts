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
 * The request of DeployKey.
 *
 * @param project The member project.
 * @param repository Default: the project's own.
 * @param readOnly Retained for compatibility; ignored.
 * @param new_ Retained for compatibility; ignored.
 * @param upstream The repository's address, used to name its host when the project is unknown.
 */
public record DeployKeyRequest(
        String project,
        @Nullable String repository,
        @Nullable Boolean readOnly,
        @Nullable Boolean new_,
        @Nullable String upstream)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DeployKeyRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final Boolean readOnly = members_.optional("readOnly", Shapes.TRUTH);
                        final Boolean new_ = members_.optional("new", Shapes.TRUTH);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new DeployKeyRequest(project, repository, readOnly, new_, upstream);
                    });

    /** Refuses a missing member and copies the lists. */
    public DeployKeyRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DeployKeyRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.readOnly != null) {
            document.put("readOnly", this.readOnly);
        }
        if (this.new_ != null) {
            document.put("new", this.new_);
        }
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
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
                .readOnly(this.readOnly)
                .new_(this.new_)
                .upstream(this.upstream);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DeployKeyRequest[project, repository, readOnly, new_, upstream]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable Boolean readOnly;
        private @Nullable Boolean new_;
        private @Nullable String upstream;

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
         * Sets readOnly.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readOnly(final @Nullable Boolean value) {
            this.readOnly = value;
            return this;
        }

        /**
         * Sets new_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder new_(final @Nullable Boolean value) {
            this.new_ = value;
            return this;
        }

        /**
         * Sets upstream.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder upstream(final @Nullable String value) {
            this.upstream = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DeployKeyRequest build() {
            return new DeployKeyRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.repository,
                    this.readOnly,
                    this.new_,
                    this.upstream);
        }
    }
}
