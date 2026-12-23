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
 * The answer of PullRequest.
 *
 * @param repository The member repository.
 * @param head The member head.
 * @param base The member base.
 * @param mergeBase The member mergeBase.
 * @param state How a pull request stands. One of `open`, `merged`, `closed`.
 * @param approved The member approved.
 * @param mergeCommit The member mergeCommit.
 * @param mergedHead The member mergedHead.
 * @param decidedAt The member decidedAt.
 * @param account An account at the forge, bounded as review profile 2 bounds porelo/forgeAccountId
 *     and porelo/forgeAccountName: id is the forge's id of the account, which a renamed account
 *     keeps, 1 to 64 characters (for GitHub its numeric id as a decimal string); login its name as
 *     shown, 1 to 256 characters. Neither holds a control character.
 * @param author The member author.
 * @param authorId The member authorId.
 * @param branch The member branch.
 * @param sourceOwner The member sourceOwner.
 * @param baseBranch The member baseBranch.
 * @param openedAt The member openedAt.
 * @param number The pull request's number, as PullRequestRow has it; absent from an adapter that
 *     serves an older minor.
 */
public record PullRequestAnswer(
        String repository,
        String head,
        String base,
        String mergeBase,
        PullRequestState state,
        boolean approved,
        @Nullable String mergeCommit,
        @Nullable String mergedHead,
        @Nullable String decidedAt,
        @Nullable ForgeAccount account,
        @Nullable String author,
        @Nullable String authorId,
        @Nullable String branch,
        @Nullable String sourceOwner,
        @Nullable String baseBranch,
        @Nullable String openedAt,
        @Nullable Long number)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PullRequestAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String head = members_.required("head", Shapes.TEXT);
                        final String base = members_.required("base", Shapes.TEXT);
                        final String mergeBase = members_.required("mergeBase", Shapes.TEXT);
                        final PullRequestState state =
                                members_.required("state", Shapes.word(PullRequestState::of));
                        final Boolean approved = members_.required("approved", Shapes.TRUTH);
                        final String mergeCommit = members_.optional("mergeCommit", Shapes.TEXT);
                        final String mergedHead = members_.optional("mergedHead", Shapes.TEXT);
                        final String decidedAt = members_.optional("decidedAt", Shapes.TEXT);
                        final ForgeAccount account =
                                members_.optional("account", ForgeAccount.SHAPE);
                        final String author = members_.optional("author", Shapes.TEXT);
                        final String authorId = members_.optional("authorId", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String sourceOwner = members_.optional("sourceOwner", Shapes.TEXT);
                        final String baseBranch = members_.optional("baseBranch", Shapes.TEXT);
                        final String openedAt = members_.optional("openedAt", Shapes.TEXT);
                        final Long number = members_.optional("number", Shapes.WHOLE);
                        if (!members_.sound()
                                || repository == null
                                || head == null
                                || base == null
                                || mergeBase == null
                                || state == null
                                || approved == null) {
                            return null;
                        }
                        return new PullRequestAnswer(
                                repository,
                                head,
                                base,
                                mergeBase,
                                state,
                                approved,
                                mergeCommit,
                                mergedHead,
                                decidedAt,
                                account,
                                author,
                                authorId,
                                branch,
                                sourceOwner,
                                baseBranch,
                                openedAt,
                                number);
                    });

    /** Refuses a missing member and copies the lists. */
    public PullRequestAnswer {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(head, "head");
        Objects.requireNonNull(base, "base");
        Objects.requireNonNull(mergeBase, "mergeBase");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PullRequestAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("head", this.head);
        document.put("base", this.base);
        document.put("mergeBase", this.mergeBase);
        document.put("state", this.state.text());
        document.put("approved", this.approved);
        if (this.mergeCommit != null) {
            document.put("mergeCommit", this.mergeCommit);
        }
        if (this.mergedHead != null) {
            document.put("mergedHead", this.mergedHead);
        }
        if (this.decidedAt != null) {
            document.put("decidedAt", this.decidedAt);
        }
        if (this.account != null) {
            document.put("account", this.account.toDocument());
        }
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
        if (this.number != null) {
            document.put("number", this.number);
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
                .repository(this.repository)
                .head(this.head)
                .base(this.base)
                .mergeBase(this.mergeBase)
                .state(this.state)
                .approved(this.approved)
                .mergeCommit(this.mergeCommit)
                .mergedHead(this.mergedHead)
                .decidedAt(this.decidedAt)
                .account(this.account)
                .author(this.author)
                .authorId(this.authorId)
                .branch(this.branch)
                .sourceOwner(this.sourceOwner)
                .baseBranch(this.baseBranch)
                .openedAt(this.openedAt)
                .number(this.number);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PullRequestAnswer[repository, head, base, mergeBase, state, approved, mergeCommit,"
                   + " mergedHead, decidedAt, account, author, authorId, branch, sourceOwner,"
                   + " baseBranch, openedAt, number]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String head;
        private @Nullable String base;
        private @Nullable String mergeBase;
        private @Nullable PullRequestState state;
        private @Nullable Boolean approved;
        private @Nullable String mergeCommit;
        private @Nullable String mergedHead;
        private @Nullable String decidedAt;
        private @Nullable ForgeAccount account;
        private @Nullable String author;
        private @Nullable String authorId;
        private @Nullable String branch;
        private @Nullable String sourceOwner;
        private @Nullable String baseBranch;
        private @Nullable String openedAt;
        private @Nullable Long number;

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
         * Sets base.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder base(final String value) {
            this.base = value;
            return this;
        }

        /**
         * Sets mergeBase.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mergeBase(final String value) {
            this.mergeBase = value;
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
         * Sets approved.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder approved(final boolean value) {
            this.approved = value;
            return this;
        }

        /**
         * Sets mergeCommit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mergeCommit(final @Nullable String value) {
            this.mergeCommit = value;
            return this;
        }

        /**
         * Sets mergedHead.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder mergedHead(final @Nullable String value) {
            this.mergedHead = value;
            return this;
        }

        /**
         * Sets decidedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder decidedAt(final @Nullable String value) {
            this.decidedAt = value;
            return this;
        }

        /**
         * Sets account.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder account(final @Nullable ForgeAccount value) {
            this.account = value;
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
         * Sets number.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder number(final @Nullable Long value) {
            this.number = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PullRequestAnswer build() {
            return new PullRequestAnswer(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.head, "head"),
                    Objects.requireNonNull(this.base, "base"),
                    Objects.requireNonNull(this.mergeBase, "mergeBase"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.approved, "approved"),
                    this.mergeCommit,
                    this.mergedHead,
                    this.decidedAt,
                    this.account,
                    this.author,
                    this.authorId,
                    this.branch,
                    this.sourceOwner,
                    this.baseBranch,
                    this.openedAt,
                    this.number);
        }
    }
}
