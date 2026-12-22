package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of SetClearance.
 *
 * @param task The member task.
 * @param mode prompt, allow, deny or off.
 * @param dryRun Says what would happen and changes nothing.
 */
public record SetClearanceRequest(String task, String mode, @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SetClearanceRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || task == null || mode == null) {
                            return null;
                        }
                        return new SetClearanceRequest(task, mode, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetClearanceRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(mode, "mode");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetClearanceRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("mode", this.mode);
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
        return new Builder().task(this.task).mode(this.mode).dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetClearanceRequest[task, mode, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String mode;
        private @Nullable Boolean dryRun;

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
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetClearanceRequest build() {
            return new SetClearanceRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.mode, "mode"),
                    this.dryRun);
        }
    }
}
