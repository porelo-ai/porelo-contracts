package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What a task on one repository may consume, resolved.
 *
 * <p>What a task may consume is the project's alone, so the three '...From' fields say "project" -
 * which covers BOTH a value the project file wrote and Porelo's own default, which this side cannot
 * tell apart today. Do not render "project" as "written by hand".
 *
 * @param memory Memory limit, or "" for no limit.
 * @param cpus CPU limit, or "" for no limit.
 * @param pids Process limit.
 * @param memoryFrom The member memoryFrom.
 * @param cpusFrom The member cpusFrom.
 * @param pidsFrom The member pidsFrom.
 */
public record ResolvedLimits(
        String memory, String cpus, long pids, String memoryFrom, String cpusFrom, String pidsFrom)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ResolvedLimits> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String memory = members_.required("memory", Shapes.TEXT);
                        final String cpus = members_.required("cpus", Shapes.TEXT);
                        final Long pids = members_.required("pids", Shapes.WHOLE);
                        final String memoryFrom = members_.required("memoryFrom", Shapes.TEXT);
                        final String cpusFrom = members_.required("cpusFrom", Shapes.TEXT);
                        final String pidsFrom = members_.required("pidsFrom", Shapes.TEXT);
                        if (!members_.sound()
                                || memory == null
                                || cpus == null
                                || pids == null
                                || memoryFrom == null
                                || cpusFrom == null
                                || pidsFrom == null) {
                            return null;
                        }
                        return new ResolvedLimits(
                                memory, cpus, pids, memoryFrom, cpusFrom, pidsFrom);
                    });

    /** Refuses a missing member and copies the lists. */
    public ResolvedLimits {
        Objects.requireNonNull(memory, "memory");
        Objects.requireNonNull(cpus, "cpus");
        Objects.requireNonNull(memoryFrom, "memoryFrom");
        Objects.requireNonNull(cpusFrom, "cpusFrom");
        Objects.requireNonNull(pidsFrom, "pidsFrom");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ResolvedLimits> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("memory", this.memory);
        document.put("cpus", this.cpus);
        document.put("pids", this.pids);
        document.put("memoryFrom", this.memoryFrom);
        document.put("cpusFrom", this.cpusFrom);
        document.put("pidsFrom", this.pidsFrom);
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
        return new Builder()
                .memory(this.memory)
                .cpus(this.cpus)
                .pids(this.pids)
                .memoryFrom(this.memoryFrom)
                .cpusFrom(this.cpusFrom)
                .pidsFrom(this.pidsFrom);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ResolvedLimits[memory, cpus, pids, memoryFrom, cpusFrom, pidsFrom]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String memory;
        private @Nullable String cpus;
        private @Nullable Long pids;
        private @Nullable String memoryFrom;
        private @Nullable String cpusFrom;
        private @Nullable String pidsFrom;

        private Builder() {}

        /**
         * Sets memory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder memory(final String value) {
            this.memory = value;
            return this;
        }

        /**
         * Sets cpus.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cpus(final String value) {
            this.cpus = value;
            return this;
        }

        /**
         * Sets pids.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pids(final long value) {
            this.pids = value;
            return this;
        }

        /**
         * Sets memoryFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder memoryFrom(final String value) {
            this.memoryFrom = value;
            return this;
        }

        /**
         * Sets cpusFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cpusFrom(final String value) {
            this.cpusFrom = value;
            return this;
        }

        /**
         * Sets pidsFrom.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pidsFrom(final String value) {
            this.pidsFrom = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ResolvedLimits build() {
            return new ResolvedLimits(
                    Objects.requireNonNull(this.memory, "memory"),
                    Objects.requireNonNull(this.cpus, "cpus"),
                    Objects.requireNonNull(this.pids, "pids"),
                    Objects.requireNonNull(this.memoryFrom, "memoryFrom"),
                    Objects.requireNonNull(this.cpusFrom, "cpusFrom"),
                    Objects.requireNonNull(this.pidsFrom, "pidsFrom"));
        }
    }
}
