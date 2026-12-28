package org.fuin.porelo.contracts.daemon.setup;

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
 * What is on a machine, as --inspect prints it. What cannot be read is left out, and never told as
 * absent.
 *
 * @param v The version of a document's form: 1.
 * @param system The operating system, from /etc/os-release.
 * @param supported Whether Porelo can be set up on this system.
 * @param systemd Whether systemd is the running init.
 * @param processors How many processors it has.
 * @param memory Its memory in bytes.
 * @param freeDisk The free disk in bytes where the accounts' homes lie.
 * @param porelo The Porelo installed; absent where none is, or where the package manager could not
 *     be asked.
 * @param accounts The accounts Porelo runs for; empty where it runs for none. Absent where they
 *     cannot be read whole, which is never read as none.
 */
public record InspectAnswer(
        long v,
        OperatingSystem system,
        boolean supported,
        boolean systemd,
        @Nullable Long processors,
        @Nullable Long memory,
        @Nullable Long freeDisk,
        @Nullable InstalledPorelo porelo,
        @Nullable List<SetUpAccount> accounts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InspectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final OperatingSystem system =
                                members_.required("system", OperatingSystem.SHAPE);
                        final Boolean supported = members_.required("supported", Shapes.TRUTH);
                        final Boolean systemd = members_.required("systemd", Shapes.TRUTH);
                        final Long processors = members_.optional("processors", Shapes.WHOLE);
                        final Long memory = members_.optional("memory", Shapes.WHOLE);
                        final Long freeDisk = members_.optional("freeDisk", Shapes.WHOLE);
                        final InstalledPorelo porelo =
                                members_.optional("porelo", InstalledPorelo.SHAPE);
                        final List<SetUpAccount> accounts =
                                members_.optional("accounts", Shapes.list(SetUpAccount.SHAPE));
                        if (!members_.sound()
                                || v == null
                                || system == null
                                || supported == null
                                || systemd == null) {
                            return null;
                        }
                        return new InspectAnswer(
                                v,
                                system,
                                supported,
                                systemd,
                                processors,
                                memory,
                                freeDisk,
                                porelo,
                                accounts);
                    });

    /** Refuses a missing member and copies the lists. */
    public InspectAnswer {
        Objects.requireNonNull(system, "system");
        accounts = accounts == null ? null : List.copyOf(accounts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InspectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("system", this.system.toDocument());
        document.put("supported", this.supported);
        document.put("systemd", this.systemd);
        if (this.processors != null) {
            document.put("processors", this.processors);
        }
        if (this.memory != null) {
            document.put("memory", this.memory);
        }
        if (this.freeDisk != null) {
            document.put("freeDisk", this.freeDisk);
        }
        if (this.porelo != null) {
            document.put("porelo", this.porelo.toDocument());
        }
        if (this.accounts != null) {
            document.put("accounts", Shapes.each(this.accounts, each1 -> each1.toDocument()));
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
        return new Builder()
                .v(this.v)
                .system(this.system)
                .supported(this.supported)
                .systemd(this.systemd)
                .processors(this.processors)
                .memory(this.memory)
                .freeDisk(this.freeDisk)
                .porelo(this.porelo)
                .accounts(this.accounts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InspectAnswer[v, system, supported, systemd, processors, memory, freeDisk, porelo,"
                   + " accounts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable OperatingSystem system;
        private @Nullable Boolean supported;
        private @Nullable Boolean systemd;
        private @Nullable Long processors;
        private @Nullable Long memory;
        private @Nullable Long freeDisk;
        private @Nullable InstalledPorelo porelo;
        private @Nullable List<SetUpAccount> accounts;

        private Builder() {}

        /**
         * Sets v.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder v(final long value) {
            this.v = value;
            return this;
        }

        /**
         * Sets system.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder system(final OperatingSystem value) {
            this.system = value;
            return this;
        }

        /**
         * Sets supported.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder supported(final boolean value) {
            this.supported = value;
            return this;
        }

        /**
         * Sets systemd.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder systemd(final boolean value) {
            this.systemd = value;
            return this;
        }

        /**
         * Sets processors.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder processors(final @Nullable Long value) {
            this.processors = value;
            return this;
        }

        /**
         * Sets memory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder memory(final @Nullable Long value) {
            this.memory = value;
            return this;
        }

        /**
         * Sets freeDisk.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder freeDisk(final @Nullable Long value) {
            this.freeDisk = value;
            return this;
        }

        /**
         * Sets porelo.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder porelo(final @Nullable InstalledPorelo value) {
            this.porelo = value;
            return this;
        }

        /**
         * Sets accounts.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder accounts(final @Nullable List<SetUpAccount> value) {
            this.accounts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InspectAnswer build() {
            return new InspectAnswer(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.system, "system"),
                    Objects.requireNonNull(this.supported, "supported"),
                    Objects.requireNonNull(this.systemd, "systemd"),
                    this.processors,
                    this.memory,
                    this.freeDisk,
                    this.porelo,
                    this.accounts);
        }
    }
}
