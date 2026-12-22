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
 * The answer of WholeBoard.
 *
 * @param issues The member issues.
 * @param read The member read.
 * @param continues The member continues.
 * @param token The member token.
 */
public record WholeBoardAnswer(
        List<Issue> issues, long read, boolean continues, @Nullable String token)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WholeBoardAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Issue> issues =
                                members_.required("issues", Shapes.list(Issue.SHAPE));
                        final Long read = members_.required("read", Shapes.WHOLE);
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        final String token = members_.optional("token", Shapes.TEXT);
                        if (!members_.sound()
                                || issues == null
                                || read == null
                                || continues == null) {
                            return null;
                        }
                        return new WholeBoardAnswer(issues, read, continues, token);
                    });

    /** Refuses a missing member and copies the lists. */
    public WholeBoardAnswer {
        issues = List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<WholeBoardAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("read", this.read);
        document.put("continues", this.continues);
        if (this.token != null) {
            document.put("token", this.token);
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
                .issues(this.issues)
                .read(this.read)
                .continues(this.continues)
                .token(this.token);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "WholeBoardAnswer[issues, read, continues, token]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Issue> issues;
        private @Nullable Long read;
        private @Nullable Boolean continues;
        private @Nullable String token;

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
         * Sets token.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder token(final @Nullable String value) {
            this.token = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public WholeBoardAnswer build() {
            return new WholeBoardAnswer(
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.read, "read"),
                    Objects.requireNonNull(this.continues, "continues"),
                    this.token);
        }
    }
}
