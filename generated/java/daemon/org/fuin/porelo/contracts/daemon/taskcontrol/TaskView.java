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
 * The view of a task's virtual screen, which a person opens with a command on the task's machine
 * and no call opens.
 *
 * @param open Whether a view is open, whoever opened it and wherever: what holds now, never what
 *     was recorded, so it is right after a killed command and after a restart of the daemon too.
 */
public record TaskView(boolean open) implements WireRecord {

    /** How it is read. */
    public static final Shape<TaskView> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean open = members_.required("open", Shapes.TRUTH);
                        if (!members_.sound() || open == null) {
                            return null;
                        }
                        return new TaskView(open);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TaskView> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("open", this.open);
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
        return new Builder().open(this.open);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TaskView[open]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean open;

        private Builder() {}

        /**
         * Sets open.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder open(final boolean value) {
            this.open = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TaskView build() {
            return new TaskView(Objects.requireNonNull(this.open, "open"));
        }
    }
}
