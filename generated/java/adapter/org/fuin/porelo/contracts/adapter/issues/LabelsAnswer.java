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
 * The answer of Labels.
 *
 * @param labels The member labels.
 */
public record LabelsAnswer(List<Label> labels) implements WireRecord {

    /** How it is read. */
    public static final Shape<LabelsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Label> labels =
                                members_.required("labels", Shapes.list(Label.SHAPE));
                        if (!members_.sound() || labels == null) {
                            return null;
                        }
                        return new LabelsAnswer(labels);
                    });

    /** Refuses a missing member and copies the lists. */
    public LabelsAnswer {
        labels = List.copyOf(labels);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LabelsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("labels", Shapes.each(this.labels, each1 -> each1.toDocument()));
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
        return new Builder().labels(this.labels);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LabelsAnswer[labels]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Label> labels;

        private Builder() {}

        /**
         * Sets labels.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder labels(final List<Label> value) {
            this.labels = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LabelsAnswer build() {
            return new LabelsAnswer(Objects.requireNonNull(this.labels, "labels"));
        }
    }
}
