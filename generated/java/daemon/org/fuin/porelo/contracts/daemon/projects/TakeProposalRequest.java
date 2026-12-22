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
 * The request of TakeProposal.
 *
 * @param project The project: "default" alone.
 * @param repository The repository's name in 'default'.
 * @param choice TOOLS, TOOLS_AND_DRAFT or NONE.
 */
public record TakeProposalRequest(String project, String repository, String choice)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeProposalRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String choice = members_.required("choice", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || choice == null) {
                            return null;
                        }
                        return new TakeProposalRequest(project, repository, choice);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeProposalRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(choice, "choice");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeProposalRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("choice", this.choice);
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
        return new Builder().project(this.project).repository(this.repository).choice(this.choice);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeProposalRequest[project, repository, choice]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String choice;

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
         * Sets choice.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder choice(final String value) {
            this.choice = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeProposalRequest build() {
            return new TakeProposalRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.choice, "choice"));
        }
    }
}
