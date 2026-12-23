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
 * The answer of SignedMergeMake: the merge stands on the branch.
 *
 * @param merge The full commit of the merge.
 * @param branch The member branch.
 */
public record SignedMergeMakeAnswer(String merge, String branch) implements WireRecord {

    /** How it is read. */
    public static final Shape<SignedMergeMakeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String merge = members_.required("merge", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        if (!members_.sound() || merge == null || branch == null) {
                            return null;
                        }
                        return new SignedMergeMakeAnswer(merge, branch);
                    });

    /** Refuses a missing member and copies the lists. */
    public SignedMergeMakeAnswer {
        Objects.requireNonNull(merge, "merge");
        Objects.requireNonNull(branch, "branch");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SignedMergeMakeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("merge", this.merge);
        document.put("branch", this.branch);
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
        return new Builder().merge(this.merge).branch(this.branch);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SignedMergeMakeAnswer[merge, branch]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String merge;
        private @Nullable String branch;

        private Builder() {}

        /**
         * Sets merge.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder merge(final String value) {
            this.merge = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SignedMergeMakeAnswer build() {
            return new SignedMergeMakeAnswer(
                    Objects.requireNonNull(this.merge, "merge"),
                    Objects.requireNonNull(this.branch, "branch"));
        }
    }
}
