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
 * The request of Show.
 *
 * @param task The member task.
 * @param path The member path.
 */
public record ShowRequest(String task, String path) implements WireRecord {

    /** How it is read. */
    public static final Shape<ShowRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        if (!members_.sound() || task == null || path == null) {
                            return null;
                        }
                        return new ShowRequest(task, path);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShowRequest {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(path, "path");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShowRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("path", this.path);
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
        return new Builder().task(this.task).path(this.path);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShowRequest[task, path]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String path;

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
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShowRequest build() {
            return new ShowRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.path, "path"));
        }
    }
}
