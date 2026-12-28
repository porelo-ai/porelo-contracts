package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of HeldItemFile.
 *
 * @param task The member task.
 * @param id The member id.
 */
public record HeldItemFileRequest(String task, String id) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemFileRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || task == null || id == null) {
                            return null;
                        }
                        return new HeldItemFileRequest(task, id);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldItemFileRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemFileRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("id", this.id);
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
        return new Builder().task(this.task).id(this.id);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemFileRequest[task, id]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String id;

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
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemFileRequest build() {
            return new HeldItemFileRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.id, "id"));
        }
    }
}
