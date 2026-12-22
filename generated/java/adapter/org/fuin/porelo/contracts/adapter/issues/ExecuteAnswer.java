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
 * The answer of Execute.
 *
 * @param results The member results.
 * @param continues The member continues.
 */
public record ExecuteAnswer(List<BatchResult> results, boolean continues) implements WireRecord {

    /** How it is read. */
    public static final Shape<ExecuteAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<BatchResult> results =
                                members_.required("results", Shapes.list(BatchResult.SHAPE));
                        final Boolean continues = members_.required("continues", Shapes.TRUTH);
                        if (!members_.sound() || results == null || continues == null) {
                            return null;
                        }
                        return new ExecuteAnswer(results, continues);
                    });

    /** Refuses a missing member and copies the lists. */
    public ExecuteAnswer {
        results = List.copyOf(results);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ExecuteAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("results", Shapes.each(this.results, each1 -> each1.toDocument()));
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
        return new Builder().results(this.results).continues(this.continues);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ExecuteAnswer[results, continues]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<BatchResult> results;
        private @Nullable Boolean continues;

        private Builder() {}

        /**
         * Sets results.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder results(final List<BatchResult> value) {
            this.results = value;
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
        public ExecuteAnswer build() {
            return new ExecuteAnswer(
                    Objects.requireNonNull(this.results, "results"),
                    Objects.requireNonNull(this.continues, "continues"));
        }
    }
}
