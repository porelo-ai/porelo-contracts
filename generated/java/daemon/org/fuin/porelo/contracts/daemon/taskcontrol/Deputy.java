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
 * The account's deputy. state is NONE (the account has none), LIVE (its task runs) or DOWN (it has
 * one and its task does not run); task names the deputy's task where state is LIVE or DOWN.
 *
 * @param state The member state.
 * @param task The member task.
 */
public record Deputy(String state, @Nullable String task) implements WireRecord {

    /** How it is read. */
    public static final Shape<Deputy> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String state = members_.required("state", Shapes.TEXT);
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound() || state == null) {
                            return null;
                        }
                        return new Deputy(state, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public Deputy {
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Deputy> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("state", this.state);
        if (this.task != null) {
            document.put("task", this.task);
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
        return new Builder().state(this.state).task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Deputy[state, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String state;
        private @Nullable String task;

        private Builder() {}

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable String value) {
            this.task = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Deputy build() {
            return new Deputy(Objects.requireNonNull(this.state, "state"), this.task);
        }
    }
}
