package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Reach.
 *
 * @param task Container name, from Task.name. Default: this machine, for no task in particular. A
 *     task that does not exist is NoSuchTask.
 */
public record ReachRequest(@Nullable String task) implements WireRecord {

    /** How it is read. */
    public static final Shape<ReachRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.optional("task", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new ReachRequest(task);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReachRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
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
        return new Builder().task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReachRequest[task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;

        private Builder() {}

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
        public ReachRequest build() {
            return new ReachRequest(this.task);
        }
    }
}
