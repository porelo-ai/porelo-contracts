package org.fuin.porelo.contracts.adapter.review;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * url is https, or http at exactly the scheme, host and port of an api that is itself http on the
 * loopback (127.0.0.1, [::1] or localhost, with a port); an https api never accepts an http url,
 * and an http api elsewhere is refused before any call. head is the full commit id of the pull
 * request's head. author, authorId, branch, sourceOwner, baseBranch and openedAt are as PullRequest
 * answers them, absent only where the forge does not say.
 *
 * @param url The member url.
 * @param number The member number.
 * @param title The member title.
 * @param head The member head.
 * @param state How a pull request stands. One of `open`, `merged`, `closed`.
 * @param author The member author.
 * @param authorId The member authorId.
 * @param branch The member branch.
 * @param sourceOwner The member sourceOwner.
 * @param baseBranch The member baseBranch.
 * @param openedAt The member openedAt.
 */
public record PullRequestRow(
        String url,
        long number,
        String title,
        String head,
        PullRequestState state,
        @Nullable String author,
        @Nullable String authorId,
        @Nullable String branch,
        @Nullable String sourceOwner,
        @Nullable String baseBranch,
        @Nullable String openedAt)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestRow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String url = members_.required("url", Shapes.TEXT);
                        final Long number = members_.required("number", Shapes.WHOLE);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String head = members_.required("head", Shapes.TEXT);
                        final PullRequestState state =
                                members_.required("state", Shapes.word(PullRequestState::of));
                        final String author = members_.optional("author", Shapes.TEXT);
                        final String authorId = members_.optional("authorId", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String sourceOwner = members_.optional("sourceOwner", Shapes.TEXT);
                        final String baseBranch = members_.optional("baseBranch", Shapes.TEXT);
                        final String openedAt = members_.optional("openedAt", Shapes.TEXT);
                        if (!members_.sound()
                                || url == null
                                || number == null
                                || title == null
                                || head == null
                                || state == null) {
                            return null;
                        }
                        return new PullRequestRow(
                                url,
                                number,
                                title,
                                head,
                                state,
                                author,
                                authorId,
                                branch,
                                sourceOwner,
                                baseBranch,
                                openedAt);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestRow {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(head, "head");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestRow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("url", this.url);
        document.put("number", this.number);
        document.put("title", this.title);
        document.put("head", this.head);
        document.put("state", this.state.text());
        if (this.author != null) {
            document.put("author", this.author);
        }
        if (this.authorId != null) {
            document.put("authorId", this.authorId);
        }
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.sourceOwner != null) {
            document.put("sourceOwner", this.sourceOwner);
        }
        if (this.baseBranch != null) {
            document.put("baseBranch", this.baseBranch);
        }
        if (this.openedAt != null) {
            document.put("openedAt", this.openedAt);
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
                .url(this.url)
                .number(this.number)
                .title(this.title)
                .head(this.head)
                .state(this.state)
                .author(this.author)
                .authorId(this.authorId)
                .branch(this.branch)
                .sourceOwner(this.sourceOwner)
                .baseBranch(this.baseBranch)
                .openedAt(this.openedAt);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestRow[url, number, title, head, state, author, authorId, branch,"
                   + " sourceOwner, baseBranch, openedAt]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String url;
        private @Nullable Long number;
        private @Nullable String title;
        private @Nullable String head;
        private @Nullable PullRequestState state;
        private @Nullable String author;
        private @Nullable String authorId;
        private @Nullable String branch;
        private @Nullable String sourceOwner;
        private @Nullable String baseBranch;
        private @Nullable String openedAt;

        private Builder() {}

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final PullRequestState value) {
            this.state = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable String value) {
            this.author = value;
            return this;
        }

        /**
         * Sets authorId.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder authorId(final @Nullable String value) {
            this.authorId = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets sourceOwner.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder sourceOwner(final @Nullable String value) {
            this.sourceOwner = value;
            return this;
        }

        /**
         * Sets baseBranch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder baseBranch(final @Nullable String value) {
            this.baseBranch = value;
            return this;
        }

        /**
         * Sets openedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder openedAt(final @Nullable String value) {
            this.openedAt = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestRow build() {
            return new PullRequestRow(
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.number, "number"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.head, "head"),
                    Objects.requireNonNull(this.state, "state"),
                    this.author,
                    this.authorId,
                    this.branch,
                    this.sourceOwner,
                    this.baseBranch,
                    this.openedAt);
        }
    }
}
