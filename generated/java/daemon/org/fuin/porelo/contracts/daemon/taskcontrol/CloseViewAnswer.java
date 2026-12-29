package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of CloseView.
 *
 * @param closed True when a view was open and is closed; false when none was open or the task has
 *     none.
 */
public record CloseViewAnswer(boolean closed) implements WireRecord {

    /** How it is read. */
    public static final Shape<CloseViewAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean closed = members_.required("closed", Shapes.TRUTH);
                        if (!members_.sound() || closed == null) {
                            return null;
                        }
                        return new CloseViewAnswer(closed);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CloseViewAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("closed", this.closed);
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
        return new Builder().closed(this.closed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CloseViewAnswer[closed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean closed;

        private Builder() {}

        /**
         * Sets closed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder closed(final boolean value) {
            this.closed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CloseViewAnswer build() {
            return new CloseViewAnswer(Objects.requireNonNull(this.closed, "closed"));
        }
    }
}
