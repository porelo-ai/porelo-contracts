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
 * Where a task's reviewed work landed.
 *
 * @param branch The branch it was forwarded to, such as porelo/shell.
 * @param ref The ref a reading task fetches it by, refs/porelo/landed/&lt;task&gt;/&lt;branch&gt;.
 * @param remote What a reading task's clone holds it as after git fetch,
 *     origin/landed/&lt;task&gt;/&lt;branch&gt;: the name its order gives, copied unchanged.
 * @param commit The commit forwarded there.
 */
public record Landed(String branch, String ref, String remote, String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Landed> SHAPE =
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
                        return new Landed(branch, ref, remote, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public Landed {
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
    public static Reading<Landed> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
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
        return "Landed[branch, ref, remote, commit]";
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
        public Landed build() {
            return new Landed(
                    Objects.requireNonNull(this.branch, "branch"),
                    Objects.requireNonNull(this.ref, "ref"),
                    Objects.requireNonNull(this.remote, "remote"),
                    Objects.requireNonNull(this.commit, "commit"));
        }
    }
}
