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
 * The answer of SignedMergePrepare: everything the person signs, before it is made.
 *
 * @param preparation The preparation, for SignedMergeMake: for one use, and 30 minutes at most.
 * @param address The repository the merge goes to, to be shown to the person always.
 * @param branch The branch it goes onto, the default branch by its name.
 * @param branchCommit The full commit the branch stands at: the merge's first parent.
 * @param commit The full commit that is merged: the merge's second parent.
 * @param commits Every commit the merge brings onto the branch: those of commit that branchCommit
 *     does not hold.
 * @param files Every file the merge changes against branchCommit, in the order of diff.
 * @param diff The whole unified diff from branchCommit to the merge as it will be made; never a
 *     part of it. What the work's own attributes say of a file hides nothing of it, and no
 *     difference in white space is left out. A file whose content is binary is named as binary
 *     without its content, as Review.diff names one.
 * @param message The merge's message, as it will be signed.
 * @param keys The keys the merge can be signed with, at least one.
 */
public record SignedMergePrepareAnswer(
        String preparation,
        String address,
        String branch,
        String branchCommit,
        String commit,
        List<ReviewCommit> commits,
        List<ReviewFile> files,
        String diff,
        String message,
        List<SigningKey> keys)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SignedMergePrepareAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String preparation = members_.required("preparation", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String branchCommit = members_.required("branchCommit", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final List<ReviewCommit> commits =
                                members_.required("commits", Shapes.list(ReviewCommit.SHAPE));
                        final List<ReviewFile> files =
                                members_.required("files", Shapes.list(ReviewFile.SHAPE));
                        final String diff = members_.required("diff", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final List<SigningKey> keys =
                                members_.required("keys", Shapes.list(SigningKey.SHAPE));
                        if (!members_.sound()
                                || preparation == null
                                || address == null
                                || branch == null
                                || branchCommit == null
                                || commit == null
                                || commits == null
                                || files == null
                                || diff == null
                                || message == null
                                || keys == null) {
                            return null;
                        }
                        return new SignedMergePrepareAnswer(
                                preparation,
                                address,
                                branch,
                                branchCommit,
                                commit,
                                commits,
                                files,
                                diff,
                                message,
                                keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignedMergePrepareAnswer {
        Objects.requireNonNull(preparation, "preparation");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(branchCommit, "branchCommit");
        Objects.requireNonNull(commit, "commit");
        commits = List.copyOf(commits);
        files = List.copyOf(files);
        Objects.requireNonNull(diff, "diff");
        Objects.requireNonNull(message, "message");
        keys = List.copyOf(keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignedMergePrepareAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("preparation", this.preparation);
        document.put("address", this.address);
        document.put("branch", this.branch);
        document.put("branchCommit", this.branchCommit);
        document.put("commit", this.commit);
        document.put("commits", Shapes.each(this.commits, each1 -> each1.toDocument()));
        document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
        document.put("diff", this.diff);
        document.put("message", this.message);
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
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
                .preparation(this.preparation)
                .address(this.address)
                .branch(this.branch)
                .branchCommit(this.branchCommit)
                .commit(this.commit)
                .commits(this.commits)
                .files(this.files)
                .diff(this.diff)
                .message(this.message)
                .keys(this.keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignedMergePrepareAnswer[preparation, address, branch, branchCommit, commit,"
                   + " commits, files, diff, message, keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String preparation;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable String branchCommit;
        private @Nullable String commit;
        private @Nullable List<ReviewCommit> commits;
        private @Nullable List<ReviewFile> files;
        private @Nullable String diff;
        private @Nullable String message;
        private @Nullable List<SigningKey> keys;

        private Builder() {}

        /**
         * Sets preparation.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder preparation(final String value) {
            this.preparation = value;
            return this;
        }

        /**
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
            return this;
        }

        /**
         * Sets branch.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branch(final String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets branchCommit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder branchCommit(final String value) {
            this.branchCommit = value;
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
         * Sets commits.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commits(final List<ReviewCommit> value) {
            this.commits = value;
            return this;
        }

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<ReviewFile> value) {
            this.files = value;
            return this;
        }

        /**
         * Sets diff.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder diff(final String value) {
            this.diff = value;
            return this;
        }

        /**
         * Sets message.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder message(final String value) {
            this.message = value;
            return this;
        }

        /**
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<SigningKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignedMergePrepareAnswer build() {
            return new SignedMergePrepareAnswer(
                    Objects.requireNonNull(this.preparation, "preparation"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.branchCommit, "branchCommit"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.commits, "commits"),
                    Objects.requireNonNull(this.files, "files"),
                    Objects.requireNonNull(this.diff, "diff"),
                    Objects.requireNonNull(this.message, "message"),
                    Objects.requireNonNull(this.keys, "keys"));
        }
    }
}
