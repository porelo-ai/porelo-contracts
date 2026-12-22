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
 * The answer of Merge.
 *
 * @param mergeCommit The member mergeCommit.
 */
public record MergeAnswer(String mergeCommit) implements WireRecord {

    /** How it is read. */
    public static final Shape<MergeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String mergeCommit = members_.required("mergeCommit", Shapes.TEXT);
                        if (!members_.sound() || mergeCommit == null) {
                            return null;
                        }
                        return new MergeAnswer(mergeCommit);
                    });

    /** Refuses a missing member and copies the lists. */
    public MergeAnswer {
        Objects.requireNonNull(mergeCommit, "mergeCommit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MergeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("mergeCommit", this.mergeCommit);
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
        return new Builder().mergeCommit(this.mergeCommit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MergeAnswer[mergeCommit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String mergeCommit;

        private Builder() {}

        /**
         * Sets mergeCommit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mergeCommit(final String value) {
            this.mergeCommit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MergeAnswer build() {
            return new MergeAnswer(Objects.requireNonNull(this.mergeCommit, "mergeCommit"));
        }
    }
}
