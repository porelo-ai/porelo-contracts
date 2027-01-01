package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A host forge review, observed with this account's person token.
 *
 * @param repository The repository key in project.yml, not the forge's display name.
 * @param number The member number.
 * @param title Outside text for plain-text display: controls and line separators removed, at most
 *     1000 code points.
 * @param head A full 40- or 64-digit lowercase hexadecimal commit id.
 * @param author Makers of exactly head, read from the local mirror or the head fetched from the
 *     host's forge into Porelo's own store, never from the forge's user fields. Author, committer
 *     and each trailer are shown text cut to 1000 code points.
 * @param committer The member committer.
 * @param trailers At most 50 Assisted-by, Co-Authored-By and Porelo-Gate trailers, unfolded by git.
 *     `Porelo-Gate: none` is on each commit made in a task without a gate, written by the commit
 *     hook of the program that runs the task. It is a notice, not proof: whoever takes the work out
 *     can remove it.
 * @param state open, merged or closed. These are observations, not signature or approval judgments.
 */
public record HostPullRequest(
        String repository,
        long number,
        String title,
        String head,
        String author,
        String committer,
        List<String> trailers,
        String state)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HostPullRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String head = members_.required("head", Shapes.TEXT);
                        final String author = members_.required("author", Shapes.TEXT);
                        final String committer = members_.required("committer", Shapes.TEXT);
                        final List<String> trailers =
                                members_.required("trailers", Shapes.list(Shapes.TEXT));
                        final String state = members_.required("state", Shapes.TEXT);
                        if (!members_.sound()
                                || repository == null
                                || number == null
                                || title == null
                                || head == null
                                || author == null
                                || committer == null
                                || trailers == null
                                || state == null) {
                            return null;
                        }
                        return new HostPullRequest(
                                repository,
                                number,
                                title,
                                head,
                                author,
                                committer,
                                trailers,
                                state);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostPullRequest {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(head, "head");
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(committer, "committer");
        trailers = List.copyOf(trailers);
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostPullRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("number", this.number);
        document.put("title", this.title);
        document.put("head", this.head);
        document.put("author", this.author);
        document.put("committer", this.committer);
        document.put("trailers", this.trailers);
        document.put("state", this.state);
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
                .repository(this.repository)
                .number(this.number)
                .title(this.title)
                .head(this.head)
                .author(this.author)
                .committer(this.committer)
                .trailers(this.trailers)
                .state(this.state);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostPullRequest[repository, number, title, head, author, committer, trailers,"
                   + " state]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable Long number;
        private @Nullable String title;
        private @Nullable String head;
        private @Nullable String author;
        private @Nullable String committer;
        private @Nullable List<String> trailers;
        private @Nullable String state;

        private Builder() {}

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
         * Sets number.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder number(final long value) {
            this.number = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets head.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder head(final String value) {
            this.head = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder author(final String value) {
            this.author = value;
            return this;
        }

        /**
         * Sets committer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder committer(final String value) {
            this.committer = value;
            return this;
        }

        /**
         * Sets trailers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder trailers(final List<String> value) {
            this.trailers = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostPullRequest build() {
            return new HostPullRequest(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.number, "number"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.head, "head"),
                    Objects.requireNonNull(this.author, "author"),
                    Objects.requireNonNull(this.committer, "committer"),
                    Objects.requireNonNull(this.trailers, "trailers"),
                    Objects.requireNonNull(this.state, "state"));
        }
    }
}
