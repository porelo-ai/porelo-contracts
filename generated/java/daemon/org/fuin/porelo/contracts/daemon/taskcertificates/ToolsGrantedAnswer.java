package org.fuin.porelo.contracts.daemon.taskcertificates;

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
 * The answer of ToolsGranted.
 *
 * @param granted Those of the operations asked that the task may call now, as they were asked, in
 *     their order.
 */
public record ToolsGrantedAnswer(List<ToolOperation> granted) implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolsGrantedAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ToolOperation> granted =
                                members_.required("granted", Shapes.list(ToolOperation.SHAPE));
                        if (!members_.sound() || granted == null) {
                            return null;
                        }
                        return new ToolsGrantedAnswer(granted);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolsGrantedAnswer {
        granted = List.copyOf(granted);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolsGrantedAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("granted", Shapes.each(this.granted, each1 -> each1.toDocument()));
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
        return new Builder().granted(this.granted);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolsGrantedAnswer[granted]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ToolOperation> granted;

        private Builder() {}

        /**
         * Sets granted.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder granted(final List<ToolOperation> value) {
            this.granted = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolsGrantedAnswer build() {
            return new ToolsGrantedAnswer(Objects.requireNonNull(this.granted, "granted"));
        }
    }
}
