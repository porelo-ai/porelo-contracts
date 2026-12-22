package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Process.
 *
 * @param pid Its process id; under systemd, the unit's MainPID.
 * @param executable Where /proc/self/exe points. Ends in " (deleted)" once the file it started from
 *     was replaced.
 */
public record ProcessAnswer(long pid, String executable) implements WireRecord {

    /** How it is read. */
    public static final Shape<ProcessAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long pid = members_.required("pid", Shapes.WHOLE);
                        final String executable = members_.required("executable", Shapes.TEXT);
                        if (!members_.sound() || pid == null || executable == null) {
                            return null;
                        }
                        return new ProcessAnswer(pid, executable);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProcessAnswer {
        Objects.requireNonNull(executable, "executable");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProcessAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("pid", this.pid);
        document.put("executable", this.executable);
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
        return new Builder().pid(this.pid).executable(this.executable);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProcessAnswer[pid, executable]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long pid;
        private @Nullable String executable;

        private Builder() {}

        /**
         * Sets pid.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pid(final long value) {
            this.pid = value;
            return this;
        }

        /**
         * Sets executable.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder executable(final String value) {
            this.executable = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProcessAnswer build() {
            return new ProcessAnswer(
                    Objects.requireNonNull(this.pid, "pid"),
                    Objects.requireNonNull(this.executable, "executable"));
        }
    }
}
