package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where the next page of Records starts: given by the daemon, passed back whole, never made by a
 * client.
 *
 * @param asOf When the first page was read, ISO-8601: no later page answers a record started after
 *     it.
 * @param startedAt The startedAt and task of the first record the next page answers, which together
 *     name it.
 * @param task The member task.
 */
public record RecordsFrom(String asOf, String startedAt, String task) implements WireRecord {

    /** How it is read. */
    public static final Shape<RecordsFrom> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String asOf = members_.required("asOf", Shapes.TEXT);
                        final String startedAt = members_.required("startedAt", Shapes.TEXT);
                        final String task = members_.required("task", Shapes.TEXT);
                        if (!members_.sound()
                                || asOf == null
                                || startedAt == null
                                || task == null) {
                            return null;
                        }
                        return new RecordsFrom(asOf, startedAt, task);
                    });

    /** Refuses a missing member and copies the lists. */
    public RecordsFrom {
        Objects.requireNonNull(asOf, "asOf");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RecordsFrom> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("asOf", this.asOf);
        document.put("startedAt", this.startedAt);
        document.put("task", this.task);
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
        return new Builder().asOf(this.asOf).startedAt(this.startedAt).task(this.task);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RecordsFrom[asOf, startedAt, task]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String asOf;
        private @Nullable String startedAt;
        private @Nullable String task;

        private Builder() {}

        /**
         * Sets asOf.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder asOf(final String value) {
            this.asOf = value;
            return this;
        }

        /**
         * Sets startedAt.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder startedAt(final String value) {
            this.startedAt = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RecordsFrom build() {
            return new RecordsFrom(
                    Objects.requireNonNull(this.asOf, "asOf"),
                    Objects.requireNonNull(this.startedAt, "startedAt"),
                    Objects.requireNonNull(this.task, "task"));
        }
    }
}
