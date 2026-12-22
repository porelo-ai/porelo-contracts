package org.fuin.porelo.contracts.daemon.taskreports;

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
 * @param seq The member seq.
 */
public record ReportAnswer(long seq) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReportAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long seq = members_.required("seq", Shapes.WHOLE);
                        if (!members_.sound() || seq == null) {
                            return null;
                        }
                        return new ReportAnswer(seq);
                    });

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
        document.put("seq", this.seq);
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
        return new Builder().seq(this.seq);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReportAnswer[seq]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long seq;

        private Builder() {}

        /**
         * Sets seq.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seq(final long value) {
            this.seq = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReportAnswer build() {
            return new ReportAnswer(Objects.requireNonNull(this.seq, "seq"));
        }
    }
}
