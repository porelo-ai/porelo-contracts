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
 * A repository of 'default' that a project of the organization names.
 *
 * @param name Its name in 'default', what LeaveDefault takes.
 * @param upstream Where its history comes from and its approved work goes in 'default'.
 * @param project The organization's project that names it.
 * @param projectRepository The repository's key in that project, what Start's 'repository' takes
 *     there.
 * @param removal The command that takes it out of 'default' at a terminal.
 */
public record NamedDefaultRepository(
        String name, String upstream, String project, String projectRepository, String removal)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NamedDefaultRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String upstream = members_.required("upstream", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        final String projectRepository =
                                members_.required("projectRepository", Shapes.TEXT);
                        final String removal = members_.required("removal", Shapes.TEXT);
                        if (!members_.sound()
                                || name == null
                                || upstream == null
                                || project == null
                                || projectRepository == null
                                || removal == null) {
                            return null;
                        }
                        return new NamedDefaultRepository(
                                name, upstream, project, projectRepository, removal);
                    });

    /** Refuses a missing member and copies the lists. */
    public NamedDefaultRepository {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(upstream, "upstream");
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(projectRepository, "projectRepository");
        Objects.requireNonNull(removal, "removal");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NamedDefaultRepository> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("upstream", this.upstream);
        document.put("project", this.project);
        document.put("projectRepository", this.projectRepository);
        document.put("removal", this.removal);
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
                .name(this.name)
                .upstream(this.upstream)
                .project(this.project)
                .projectRepository(this.projectRepository)
                .removal(this.removal);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NamedDefaultRepository[name, upstream, project, projectRepository, removal]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String upstream;
        private @Nullable String project;
        private @Nullable String projectRepository;
        private @Nullable String removal;

        private Builder() {}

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
         * Sets upstream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder upstream(final String value) {
            this.upstream = value;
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
         * Sets projectRepository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder projectRepository(final String value) {
            this.projectRepository = value;
            return this;
        }

        /**
         * Sets removal.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removal(final String value) {
            this.removal = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NamedDefaultRepository build() {
            return new NamedDefaultRepository(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.upstream, "upstream"),
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.projectRepository, "projectRepository"),
                    Objects.requireNonNull(this.removal, "removal"));
        }
    }
}
