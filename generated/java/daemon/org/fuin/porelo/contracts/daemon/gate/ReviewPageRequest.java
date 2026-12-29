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
 * The request of ReviewPage.
 *
 * @param project The member project.
 * @param upstream The member upstream.
 * @param repository The member repository.
 * @param name The member name.
 * @param commit Review.commit; refused as MovedSinceReview when the push has moved since, so every
 *     page is of one commit.
 * @param against Review.base: log and commits are of &lt;against&gt;..&lt;commit&gt;, diff and
 *     files of &lt;against&gt;...&lt;commit&gt;, or of the two as they stand where they never met;
 *     all of the whole history to commit when "". Never a default resolved again, so a base that
 *     moved since Review cannot change the pages; anything but "" or a full commit is refused as
 *     InvalidParameter naming against.
 * @param ignoreLineEndings As Review was asked with it.
 * @param part "files", "commits", "log" or "diff"; another is refused as InvalidParameter naming
 *     part.
 * @param from Where this page starts: Review.paged's next for the part, or a page's next. A
 *     position the daemon did not give - past the part's end, or not at the start of an entry, a
 *     line, or for diff a file - is refused as InvalidParameter naming from.
 */
public record ReviewPageRequest(
        String project,
        @Nullable String upstream,
        @Nullable String repository,
        String name,
        String commit,
        String against,
        boolean ignoreLineEndings,
        String part,
        long from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReviewPageRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String upstream = members_.optional("upstream", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String against = members_.required("against", Shapes.TEXT);
                        final Boolean ignoreLineEndings =
                                members_.required("ignoreLineEndings", Shapes.TRUTH);
                        final String part = members_.required("part", Shapes.TEXT);
                        final Long from = members_.required("from", Shapes.WHOLE);
                        if (!members_.sound()
                                || project == null
                                || name == null
                                || commit == null
                                || against == null
                                || ignoreLineEndings == null
                                || part == null
                                || from == null) {
                            return null;
                        }
                        return new ReviewPageRequest(
                                project,
                                upstream,
                                repository,
                                name,
                                commit,
                                against,
                                ignoreLineEndings,
                                part,
                                from);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReviewPageRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(against, "against");
        Objects.requireNonNull(part, "part");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReviewPageRequest> read(final @Nullable Object document) {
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
        document.put("commit", this.commit);
        document.put("against", this.against);
        document.put("ignoreLineEndings", this.ignoreLineEndings);
        document.put("part", this.part);
        document.put("from", this.from);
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
                .commit(this.commit)
                .against(this.against)
                .ignoreLineEndings(this.ignoreLineEndings)
                .part(this.part)
                .from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReviewPageRequest[project, upstream, repository, name, commit, against,"
                   + " ignoreLineEndings, part, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String upstream;
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String commit;
        private @Nullable String against;
        private @Nullable Boolean ignoreLineEndings;
        private @Nullable String part;
        private @Nullable Long from;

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
         * Sets against.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder against(final String value) {
            this.against = value;
            return this;
        }

        /**
         * Sets ignoreLineEndings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ignoreLineEndings(final boolean value) {
            this.ignoreLineEndings = value;
            return this;
        }

        /**
         * Sets part.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder part(final String value) {
            this.part = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final long value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReviewPageRequest build() {
            return new ReviewPageRequest(
                    Objects.requireNonNull(this.project, "project"),
                    this.upstream,
                    this.repository,
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.against, "against"),
                    Objects.requireNonNull(this.ignoreLineEndings, "ignoreLineEndings"),
                    Objects.requireNonNull(this.part, "part"),
                    Objects.requireNonNull(this.from, "from"));
        }
    }
}
