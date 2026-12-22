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
 * The request of Pending.
 *
 * @param project Project NAME, as Projects.name gives it.
 * @param upstream Upstream to gate against. Default: the project's own.
 * @param repository Which repository of the project. Default: the project's own.
 */
public record PendingRequest(String project, @Nullable String upstream, @Nullable String repository)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PendingRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new PendingRequest(project, upstream, repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public PendingRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PendingRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.upstream != null) {
            document.put("upstream", this.upstream);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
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
                .upstream(this.upstream)
                .repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PendingRequest[project, upstream, repository]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String upstream;
        private @Nullable String repository;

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PendingRequest build() {
            return new PendingRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.upstream,
                    this.repository);
        }
    }
}
