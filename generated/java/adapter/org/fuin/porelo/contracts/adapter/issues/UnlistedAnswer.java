package org.fuin.porelo.contracts.adapter.issues;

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
 * The answer of Unlisted.
 *
 * @param issues The member issues.
 * @param failed The member failed.
 * @param read The member read.
 * @param continues The member continues.
 */
public record UnlistedAnswer(
        List<Issue> issues, Map<String, Failure> failed, long read, boolean continues)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UnlistedAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Issue> issues =
                                members_.required("issues", Shapes.list(Issue.SHAPE));
                        final Map<String, Failure> failed =
                                members_.required("failed", Shapes.map(Failure.SHAPE));
                        final Long read = members_.required("read", Shapes.WHOLE);
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        if (!members_.sound()
                                || issues == null
                                || failed == null
                                || read == null
                                || continues == null) {
                            return null;
                        }
                        return new UnlistedAnswer(issues, failed, read, continues);
                    });

    /** Refuses a missing member and copies the lists. */
    public UnlistedAnswer {
        issues = List.copyOf(issues);
        failed = Shapes.copy(failed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UnlistedAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("failed", Shapes.eachValue(this.failed, each1 -> each1.toDocument()));
        document.put("read", this.read);
        document.put("continues", this.continues);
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
                .issues(this.issues)
                .failed(this.failed)
                .read(this.read)
                .continues(this.continues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UnlistedAnswer[issues, failed, read, continues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Issue> issues;
        private @Nullable Map<String, Failure> failed;
        private @Nullable Long read;
        private @Nullable Boolean continues;

        private Builder() {}

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<Issue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets failed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder failed(final Map<String, Failure> value) {
            this.failed = value;
            return this;
        }

        /**
         * Sets read.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder read(final long value) {
            this.read = value;
            return this;
        }

        /**
         * Sets continues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder continues(final boolean value) {
            this.continues = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UnlistedAnswer build() {
            return new UnlistedAnswer(
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.failed, "failed"),
                    Objects.requireNonNull(this.read, "read"),
                    Objects.requireNonNull(this.continues, "continues"));
        }
    }
}
