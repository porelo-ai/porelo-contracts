package org.fuin.porelo.contracts.adapter.ecosystem;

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
 * The answer of Detect.
 *
 * @param findings The member findings.
 * @param unplaced The member unplaced.
 */
public record DetectAnswer(List<Finding> findings, List<Unplaced> unplaced) implements WireRecord {

    /** How it is read. */
    public static final Shape<DetectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Finding> findings =
                                members_.required("findings", Shapes.list(Finding.SHAPE));
                        final List<Unplaced> unplaced =
                                members_.required("unplaced", Shapes.list(Unplaced.SHAPE));
                        if (!members_.sound() || findings == null || unplaced == null) {
                            return null;
                        }
                        return new DetectAnswer(findings, unplaced);
                    });

    /** Refuses a missing member and copies the lists. */
    public DetectAnswer {
        findings = List.copyOf(findings);
        unplaced = List.copyOf(unplaced);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DetectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        document.put("unplaced", Shapes.each(this.unplaced, each1 -> each1.toDocument()));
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
        return new Builder().findings(this.findings).unplaced(this.unplaced);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DetectAnswer[findings, unplaced]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Finding> findings;
        private @Nullable List<Unplaced> unplaced;

        private Builder() {}

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets unplaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unplaced(final List<Unplaced> value) {
            this.unplaced = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DetectAnswer build() {
            return new DetectAnswer(
                    Objects.requireNonNull(this.findings, "findings"),
                    Objects.requireNonNull(this.unplaced, "unplaced"));
        }
    }
}
