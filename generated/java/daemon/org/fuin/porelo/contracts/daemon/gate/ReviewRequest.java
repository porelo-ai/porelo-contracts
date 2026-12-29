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
 * The request of Review.
 *
 * @param project The member project.
 * @param upstream The member upstream.
 * @param repository Which repository of the project. Default: the project's own.
 * @param name Ref name, from PendingPush.name.
 * @param against What to diff against. Default: the task's recorded starting branch as the mirror
 *     holds it now, or for a start on landed work, on a pull request or on another task's branch
 *     the commit kept for it in refs/porelo/base/&lt;task&gt;; the mirror's HEAD for older tasks;
 *     with none in the mirror, the whole history to the commit. A named ref or commit the mirror
 *     does not hold is refused as Failed, never taken as no base.
 * @param ignoreLineEndings Ignore whitespace at line endings in the diff (git
 *     --ignore-space-at-eol). Default: false. Counts, file ranking and log are unchanged by this
 *     switch.
 */
public record ReviewRequest(
        String project,
        @Nullable String upstream,
        @Nullable String repository,
        String name,
        @Nullable String against,
        @Nullable Boolean ignoreLineEndings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String against = members_.optional("against", Shapes.TEXT);
                        final Boolean ignoreLineEndings =
                                members_.optional("ignoreLineEndings", Shapes.TRUTH);
                        if (!members_.sound() || project == null || name == null) {
                            return null;
                        }
                        return new ReviewRequest(
                                project, upstream, repository, name, against, ignoreLineEndings);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewRequest> read(final @Nullable Object document) {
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
        document.put("name", this.name);
        if (this.against != null) {
            document.put("against", this.against);
        }
        if (this.ignoreLineEndings != null) {
            document.put("ignoreLineEndings", this.ignoreLineEndings);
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
                .repository(this.repository)
                .name(this.name)
                .against(this.against)
                .ignoreLineEndings(this.ignoreLineEndings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewRequest[project, upstream, repository, name, against, ignoreLineEndings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String upstream;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String against;
        private @Nullable Boolean ignoreLineEndings;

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
         * Sets against.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder against(final @Nullable String value) {
            this.against = value;
            return this;
        }

        /**
         * Sets ignoreLineEndings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ignoreLineEndings(final @Nullable Boolean value) {
            this.ignoreLineEndings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewRequest build() {
            return new ReviewRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.upstream,
                    this.repository,
                    Objects.requireNonNull(this.name, "name"),
                    this.against,
                    this.ignoreLineEndings);
        }
    }
}
