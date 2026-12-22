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
 * The request of ProviderModels.
 *
 * @param project Project NAME, as Start takes it.
 * @param repository The repository the task would be for, as Start takes it. Omitted, project.yml
 *     alone answers.
 */
public record ProviderModelsRequest(String project, @Nullable String repository)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProviderModelsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new ProviderModelsRequest(project, repository);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProviderModelsRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProviderModelsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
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
        return new Builder().project(this.project).repository(this.repository);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProviderModelsRequest[project, repository]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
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
        public ProviderModelsRequest build() {
            return new ProviderModelsRequest(
                    Objects.requireNonNull(this.project, "project"), this.repository);
        }
    }
}
