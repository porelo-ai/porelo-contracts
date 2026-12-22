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
 * The request of Remove.
 *
 * @param task Container name.
 * @param rescue Push what it holds into the gate's mirror before removing it.
 * @param force Remove it anyway: stops it if it is running, and discards work that never reached
 *     the gate. One flag for both refusals, deliberately - it is the "I mean it" answer, and
 *     splitting it would invite passing whichever one happens to unblock this run without reading
 *     the other.
 */
public record RemoveRequest(String task, @Nullable Boolean rescue, @Nullable Boolean force)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Boolean rescue = members_.optional("rescue", Shapes.TRUTH);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new RemoveRequest(task, rescue, force);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveRequest {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.rescue != null) {
            document.put("rescue", this.rescue);
        }
        if (this.force != null) {
            document.put("force", this.force);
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
        return new Builder().task(this.task).rescue(this.rescue).force(this.force);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveRequest[task, rescue, force]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable Boolean rescue;
        private @Nullable Boolean force;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets rescue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rescue(final @Nullable Boolean value) {
            this.rescue = value;
            return this;
        }

        /**
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveRequest build() {
            return new RemoveRequest(
                    Objects.requireNonNull(this.task, "task"), this.rescue, this.force);
        }
    }
}
