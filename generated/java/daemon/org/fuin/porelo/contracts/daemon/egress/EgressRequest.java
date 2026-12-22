package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Egress.
 *
 * @param project Project NAME, as Projects.name gives it.
 * @param repository Which of its repositories to answer for. Default: the project's own. What a
 *     task may reach is the project's alone, so every repository answers the same; one the file
 *     does not name is refused. Each host says what granted it, in EgressHost.origin.
 * @param agent Agent whose grants to include. Default: the agent the project file names for the
 *     repository, else the only one installed.
 */
public record EgressRequest(String project, @Nullable String repository, @Nullable String agent)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EgressRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String agent = members_.optional("agent", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new EgressRequest(project, repository, agent);
                    });

    /** Refuses a missing member and copies the lists. */
    public EgressRequest {
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EgressRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.agent != null) {
            document.put("agent", this.agent);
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
        return new Builder().project(this.project).repository(this.repository).agent(this.agent);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EgressRequest[project, repository, agent]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String agent;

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
         * Sets agent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder agent(final @Nullable String value) {
            this.agent = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EgressRequest build() {
            return new EgressRequest(
                    Objects.requireNonNull(this.project, "project"), this.repository, this.agent);
        }
    }
}
