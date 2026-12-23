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
 * The request of SignedMergeMake: what the person was shown, and the key they chose.
 *
 * @param preparation As SignedMergePrepare answered it.
 * @param commit SignedMergePrepareAnswer.commit, as shown to the person.
 * @param branchCommit SignedMergePrepareAnswer.branchCommit, as shown to the person.
 * @param fingerprint The chosen key's fingerprint, one of those the preparation answered.
 */
public record SignedMergeMakeRequest(
        String preparation, String commit, String branchCommit, String fingerprint)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SignedMergeMakeRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String preparation = members_.required("preparation", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final String branchCommit = members_.required("branchCommit", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        if (!members_.sound()
                                || preparation == null
                                || commit == null
                                || branchCommit == null
                                || fingerprint == null) {
                            return null;
                        }
                        return new SignedMergeMakeRequest(
                                preparation, commit, branchCommit, fingerprint);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignedMergeMakeRequest {
        Objects.requireNonNull(preparation, "preparation");
        Objects.requireNonNull(commit, "commit");
        Objects.requireNonNull(branchCommit, "branchCommit");
        Objects.requireNonNull(fingerprint, "fingerprint");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignedMergeMakeRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("preparation", this.preparation);
        document.put("commit", this.commit);
        document.put("branchCommit", this.branchCommit);
        document.put("fingerprint", this.fingerprint);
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
                .commit(this.commit)
                .branchCommit(this.branchCommit)
                .fingerprint(this.fingerprint);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignedMergeMakeRequest[preparation, commit, branchCommit, fingerprint]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String preparation;
        private @Nullable String commit;
        private @Nullable String branchCommit;
        private @Nullable String fingerprint;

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
         * Sets fingerprint.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder fingerprint(final String value) {
            this.fingerprint = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignedMergeMakeRequest build() {
            return new SignedMergeMakeRequest(
                    Objects.requireNonNull(this.preparation, "preparation"),
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.branchCommit, "branchCommit"),
                    Objects.requireNonNull(this.fingerprint, "fingerprint"));
        }
    }
}
