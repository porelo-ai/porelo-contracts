package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a task's work landed, copied unchanged from Porelo's task row; the planner never derives
 * one of these names. A reader's order names the commit and the remote-tracking name, read after
 * `git fetch origin`.
 *
 * @param branch A Git ref name of 1 to 255 characters (Unicode code points), letters beyond ASCII
 *     included, without "..", control characters, spaces, line or paragraph separators or any of
 *     ~^:?*[\, not starting with - or /, not ending with / or .lock.
 * @param ref The ref Porelo serves the work under, a RefName starting with refs/.
 * @param remote The remote-tracking name a reader sees after a plain git fetch, such as
 *     origin/landed/t/b.
 * @param commit The landed commit, 40 or 64 lowercase hex digits.
 */
public record Landing(String branch, String ref, String remote, String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Landing> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String ref = members_.required("ref", Shapes.TEXT);
                        final String remote = members_.required("remote", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        if (!members_.sound()
                                || branch == null
                                || ref == null
                                || remote == null
                                || commit == null) {
                            return null;
                        }
                        return new Landing(branch, ref, remote, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public Landing {
        Objects.requireNonNull(branch, "branch");
        Objects.requireNonNull(ref, "ref");
        Objects.requireNonNull(remote, "remote");
        Objects.requireNonNull(commit, "commit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Landing> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("branch", this.branch);
        document.put("ref", this.ref);
        document.put("remote", this.remote);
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
                .branch(this.branch)
                .ref(this.ref)
                .remote(this.remote)
                .commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Landing[branch, ref, remote, commit]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param branch As {@link Landing#branch}.
     * @param ref As {@link Landing#ref}.
     * @param remote As {@link Landing#remote}.
     * @param commit As {@link Landing#commit}.
     */
    public record Draft(
            @Nullable String branch,
            @Nullable String ref,
            @Nullable String remote,
            @Nullable String commit) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("branch", Shapes.TEXT),
                                        members_.required("ref", Shapes.TEXT),
                                        members_.required("remote", Shapes.TEXT),
                                        members_.required("commit", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "Landing.Draft[branch, ref, remote, commit]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String branch;
        private @Nullable String ref;
        private @Nullable String remote;
        private @Nullable String commit;

        private Builder() {}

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
         * Sets ref.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ref(final String value) {
            this.ref = value;
            return this;
        }

        /**
         * Sets remote.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder remote(final String value) {
            this.remote = value;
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
        public Landing build() {
            return new Landing(
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.ref, "ref"),
                    Objects.requireNonNull(this.remote, "remote"),
                    Objects.requireNonNull(this.commit, "commit"));
        }
    }
}
