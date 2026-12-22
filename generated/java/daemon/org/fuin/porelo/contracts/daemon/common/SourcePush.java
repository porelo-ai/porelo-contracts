package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What one source got from a release of the task's work.
 *
 * @param directory The member directory.
 * @param address The member address.
 * @param branch The branch at the source.
 * @param state pushed: branch holds the task's work, put there by this release or an earlier one of
 *     the same work. unchanged: the task changed nothing in the directory, so no branch was made.
 *     refused: nothing went, and detail says why. uncertain: a push was sent and its end is not
 *     known. Releasing again is safe: no push is forced, and work that did land answers pushed.
 * @param commit The commit split out, and when it was pushed (ISO-8601 UTC), both of the push that
 *     put it there; "" unless pushed.
 * @param at The member at.
 * @param detail For a person; "" when there is nothing to say.
 */
public record SourcePush(
        String directory,
        String address,
        String branch,
        String state,
        String commit,
        String at,
        String detail)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SourcePush> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.required("directory", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || directory == null
                                || address == null
                                || branch == null
                                || state == null
                                || commit == null
                                || at == null
                                || detail == null) {
                            return null;
                        }
                        return new SourcePush(
                                directory, address, branch, state, commit, at, detail);
                    });

    /** Refuses a missing member and copies the lists. */
    public SourcePush {
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(detail, "detail");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SourcePush> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        document.put("address", this.address);
        document.put("branch", this.branch);
        document.put("state", this.state);
        document.put("commit", this.commit);
        document.put("at", this.at);
        document.put("detail", this.detail);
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
                .directory(this.directory)
                .address(this.address)
                .branch(this.branch)
                .state(this.state)
                .commit(this.commit)
                .at(this.at)
                .detail(this.detail);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SourcePush[directory, address, branch, state, commit, at, detail]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable String state;
        private @Nullable String commit;
        private @Nullable String at;
        private @Nullable String detail;

        private Builder() {}

        /**
         * Sets directory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder directory(final String value) {
            this.directory = value;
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
         * Sets at.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder at(final String value) {
            this.at = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SourcePush build() {
            return new SourcePush(
                    Objects.requireNonNull(this.directory, "directory"),
                    Objects.requireNonNull(this.address, "address"),
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.state, "state"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.at, "at"),
                    Objects.requireNonNull(this.detail, "detail"));
        }
    }
}
