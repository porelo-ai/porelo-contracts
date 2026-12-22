package org.fuin.porelo.contracts.daemon.clearance;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Report.
 *
 * @param verdict What was decided.
 */
public record ReportAnswer(String verdict) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReportAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String verdict = members_.required("verdict", Shapes.TEXT);
                        if (!members_.sound() || verdict == null) {
                            return null;
                        }
                        return new ReportAnswer(verdict);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReportAnswer {
        Objects.requireNonNull(verdict, "verdict");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReportAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("verdict", this.verdict);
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
        return new Builder().verdict(this.verdict);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReportAnswer[verdict]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String verdict;

        private Builder() {}

        /**
         * Sets verdict.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder verdict(final String value) {
            this.verdict = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReportAnswer build() {
            return new ReportAnswer(Objects.requireNonNull(this.verdict, "verdict"));
        }
    }
}
