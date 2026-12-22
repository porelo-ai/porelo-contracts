package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Doctor.
 *
 * @param probes The member probes.
 * @param ready False when anything is MISSING. Not a summary a client should re-derive: this is the
 *     same rule the CLI exits non-zero on, so the two cannot come to different conclusions about
 *     one machine. DEGRADED and UNKNOWN leave this true. The machine runs tasks, and the probes say
 *     how well.
 */
public record DoctorAnswer(List<Probe> probes, boolean ready) implements WireRecord {

    /** How it is read. */
    public static final Shape<DoctorAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Probe> probes =
                                members_.required("probes", Shapes.list(Probe.SHAPE));
                        final Boolean ready = members_.required("ready", Shapes.TRUTH);
                        if (!members_.sound() || probes == null || ready == null) {
                            return null;
                        }
                        return new DoctorAnswer(probes, ready);
                    });

    /** Refuses a missing member and copies the lists. */
    public DoctorAnswer {
        probes = List.copyOf(probes);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DoctorAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("probes", Shapes.each(this.probes, each1 -> each1.toDocument()));
        document.put("ready", this.ready);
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
        return new Builder().probes(this.probes).ready(this.ready);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DoctorAnswer[probes, ready]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Probe> probes;
        private @Nullable Boolean ready;

        private Builder() {}

        /**
         * Sets probes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder probes(final List<Probe> value) {
            this.probes = value;
            return this;
        }

        /**
         * Sets ready.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ready(final boolean value) {
            this.ready = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DoctorAnswer build() {
            return new DoctorAnswer(
                    Objects.requireNonNull(this.probes, "probes"),
                    Objects.requireNonNull(this.ready, "ready"));
        }
    }
}
