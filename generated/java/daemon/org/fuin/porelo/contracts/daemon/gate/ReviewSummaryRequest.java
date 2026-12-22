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
 * The request of ReviewSummary.
 *
 * @param project The member project.
 * @param repository The member repository.
 * @param name Ref name, from PendingPush.name.
 * @param commit The full commit the caller reviewed; refused as MovedSinceReview when the push
 *     moved past it, so the counts are of the commit that was read.
 */
public record ReviewSummaryRequest(String project, String repository, String name, String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewSummaryRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || repository == null
                                || name == null
                                || commit == null) {
                            return null;
                        }
                        return new ReviewSummaryRequest(project, repository, name, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewSummaryRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewSummaryRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("repository", this.repository);
        document.put("name", this.name);
        document.put("commit", this.commit);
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
                .commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewSummaryRequest[project, repository, name, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String commit;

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
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewSummaryRequest build() {
            return new ReviewSummaryRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"));
        }
    }
}
