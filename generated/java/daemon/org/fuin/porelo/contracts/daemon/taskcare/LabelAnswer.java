package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Label.
 *
 * @param outcome LABELLED the caption was written down CLEARED the caption was removed NOT_A_TASK
 *     no such task, or its state directory is gone NOT_RECORDED it exists but recorded nothing
 *     about itself - started by an older Porelo FAILED the profile could not be written
 * @param label What the task's caption is now. "" after CLEARED, and "" for every outcome that
 *     changed nothing.
 */
public record LabelAnswer(String outcome, String label) implements WireRecord {

    /** How it is read. */
    public static final Shape<LabelAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String label = members_.required("label", Shapes.TEXT);
                        if (!members_.sound() || outcome == null || label == null) {
                            return null;
                        }
                        return new LabelAnswer(outcome, label);
                    });

    /** Refuses a missing member and copies the lists. */
    public LabelAnswer {
        Objects.requireNonNull(outcome, "outcome");
        Objects.requireNonNull(label, "label");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LabelAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("label", this.label);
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
        return new Builder().outcome(this.outcome).label(this.label);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LabelAnswer[outcome, label]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String label;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets label.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder label(final String value) {
            this.label = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LabelAnswer build() {
            return new LabelAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.label, "label"));
        }
    }
}
